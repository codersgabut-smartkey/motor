package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.sarama.motor.R
import com.example.WifiMotorApp
import com.example.data.WifiMotorRepository
import com.example.network.DiscoveredHost
import com.example.network.MotorCommandResult
import com.example.network.NetworkValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean

enum class DiscoveryPhase {
    IDLE,
    WAITING_NETWORK,
    MONITORING_MDNS,
    SCANNING_ARP,
    SCANNING_SUBNET,
    CONNECTED
}

@Immutable
data class DiscoveryServiceState(
    val isRunning: Boolean = false,
    val phase: DiscoveryPhase = DiscoveryPhase.IDLE,
    val statusText: String = "Pencarian otomatis latar belakang nonaktif",
    val lastDiscoveredIp: String? = null,
    val lastDiscoveredPort: Int = 80,
    val lastDiscoveryMethod: String? = null,
    val lastVerifiedAtMs: Long = 0L,
    val scanCycleCount: Int = 0
)

/**
 * Background Foreground Service that continuously discovers the motorcycle's ESP8266/ESP32 IP
 * on the local WiFi or phone Hotspot network using:
 *  1. Continuous mDNS (`NsdManager` + `WifiManager.MulticastLock`) for `_sarama._tcp.` & `_http._tcp.`
 *  2. ARP / Neighbor table scanning (`/proc/net/arp` + `ip neigh show`, prioritizing Espressif MACs)
 *  3. Throttled local `/24` subnet sweep fallback when ARP is restricted by SELinux on Android 11+
 *
 * Whenever a live module is verified, its IP is automatically persisted to DataStore & Room
 * and the WebSocket link is opened for zero-touch connection.
 */
class MotorDiscoveryService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mdnsCollectorJob: Job? = null
    private var discoveryLoopJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val mdnsCandidates = Channel<DiscoveredHost>(capacity = Channel.BUFFERED)
    private val wakeSignal = Channel<Unit>(capacity = Channel.CONFLATED)
    private val pendingForceScan = AtomicBoolean(false)

    @Volatile
    private var lastVerifiedIp: String? = null

    @Volatile
    private var lastVerifiedPort: Int = 80

    @Volatile
    private var isModuleReachable: Boolean = false

    @Volatile
    private var lastSubnetSweepAtMs: Long = 0L

    @Volatile
    private var lastObservedPrefix: String? = null

    private val repository: WifiMotorRepository
        get() = (application as WifiMotorApp).repository

    override fun onBind(intent: Intent?): IBinder? = null

    private fun signalWake(forceFullScan: Boolean = false) {
        if (forceFullScan) {
            pendingForceScan.set(true)
            lastSubnetSweepAtMs = 0L
        }
        wakeSignal.trySend(Unit)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                persistDisabledAndStop()
                return START_NOT_STICKY
            }
            ACTION_SCAN_NOW -> {
                isStartPendingOrRunning.set(true)
                ensureForegroundStarted()
                startEnginesIfNeeded()
                signalWake(forceFullScan = true)
                return START_STICKY
            }
        }

        isStartPendingOrRunning.set(true)
        ensureForegroundStarted()
        startEnginesIfNeeded()
        signalWake(forceFullScan = false)
        return START_STICKY
    }

    private fun ensureForegroundStarted() {
        createNotificationChannel()
        val notification = buildNotification(
            contentText = _state.value.statusText.takeIf { _state.value.isRunning }
                ?: getString(R.string.notif_discovery_scanning)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startEnginesIfNeeded() {
        if (!_state.value.isRunning) {
            updateState(
                isRunning = true,
                phase = DiscoveryPhase.MONITORING_MDNS,
                statusText = "Memantau koneksi untuk perangkat motor..."
            )
        }

        registerNetworkCallbackIfNeeded()

        if (mdnsCollectorJob?.isActive != true) {
            mdnsCollectorJob = serviceScope.launch {
                while (isActive) {
                    repository.observeMdnsModules()
                        .catch { /* Retry cleanly on transient NsdManager restart */ }
                        .collect { host ->
                            mdnsCandidates.trySend(host)
                            signalWake(forceFullScan = false)
                        }
                    delay(5_000L)
                }
            }
        }

        if (discoveryLoopJob?.isActive != true) {
            discoveryLoopJob = serviceScope.launch {
                runContinuousDiscoveryLoop()
            }
        }
    }

    private fun registerNetworkCallbackIfNeeded() {
        if (networkCallback != null) return
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                com.example.network.LocalSubnetBinder.invalidateCache()
                signalWake(forceFullScan = false)
            }

            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                com.example.network.LocalSubnetBinder.invalidateCache()
                signalWake(forceFullScan = false)
            }

            override fun onLost(network: Network) {
                com.example.network.LocalSubnetBinder.invalidateCache()
                val activeIp = lastVerifiedIp
                if (activeIp.isNullOrBlank() || !repository.isWebSocketConnectedTo(activeIp)) {
                    isModuleReachable = false
                }
                signalWake(forceFullScan = false)
            }
        }
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        runCatching {
            cm.registerNetworkCallback(request, callback)
            networkCallback = callback
        }
    }

    private suspend fun runContinuousDiscoveryLoop() {
        while (serviceScope.isActive) {
            val forceFullScan = pendingForceScan.getAndSet(false)
            // Consume any queued wake signal so we don't double-fire immediately
            wakeSignal.tryReceive()

            val settings = runCatching { repository.getSettingsOnce() }.getOrNull()
            if (settings != null && !settings.backgroundDiscoveryEnabled) {
                stopSelf()
                return
            }

            val snapshot = repository.inspectLocalNetwork()
            val hasLocalLan = snapshot.isHotspotActive ||
                snapshot.isWifiConnected ||
                snapshot.allLocalSubnets.isNotEmpty()

            if (!hasLocalLan) {
                isModuleReachable = false
                lastObservedPrefix = null
                updateState(
                    isRunning = true,
                    phase = DiscoveryPhase.WAITING_NETWORK,
                    statusText = "Menunggu WiFi lokal / Hotspot HP aktif..."
                )
                waitUntilNextCycle(OFFLINE_WAIT_MS)
                continue
            }

            val currentPrefix = snapshot.subnetPrefix ?: snapshot.allLocalSubnets.firstOrNull()
            val prefixChanged = currentPrefix != null && currentPrefix != lastObservedPrefix
            if (prefixChanged) {
                lastObservedPrefix = currentPrefix
                val activeIp = lastVerifiedIp ?: settings?.activeIp
                val stillOnAnyLocalSubnet = !activeIp.isNullOrBlank() &&
                    snapshot.allLocalSubnets.any { activeIp.startsWith("$it.") }
                if (!stillOnAnyLocalSubnet || activeIp.isNullOrBlank() || !repository.isWebSocketConnectedTo(activeIp)) {
                    isModuleReachable = false
                }
            }

            val activeIp = lastVerifiedIp ?: settings?.activeIp
            val activePort = settings?.activePort?.takeIf { NetworkValidator.isValidPort(it) } ?: lastVerifiedPort
            val activeIpOnLocalSubnet = !activeIp.isNullOrBlank() && (
                currentPrefix == null ||
                    activeIp.startsWith("$currentPrefix.") ||
                    snapshot.allLocalSubnets.any { activeIp.startsWith("$it.") }
                )

            // Fast path: if already connected via WebSocket on an active local subnet, skip HTTP polling & state churn
            if (!forceFullScan &&
                activeIpOnLocalSubnet &&
                !activeIp.isNullOrBlank() &&
                repository.isWebSocketConnectedTo(activeIp)
            ) {
                isModuleReachable = true
                lastVerifiedIp = activeIp
                lastVerifiedPort = activePort
                if (_state.value.phase != DiscoveryPhase.CONNECTED ||
                    _state.value.lastDiscoveredIp != activeIp ||
                    _state.value.lastDiscoveredPort != activePort
                ) {
                    updateState(
                        isRunning = true,
                        phase = DiscoveryPhase.CONNECTED,
                        statusText = "Terhubung ke perangkat motor",
                        lastDiscoveredIp = activeIp,
                        lastDiscoveredPort = activePort
                    )
                }
                waitUntilNextCycle(ONLINE_HEALTH_INTERVAL_MS)
                continue
            }

            // Fallback path: if already reachable via HTTP on this subnet, gently check health every 15s
            if (isModuleReachable &&
                !forceFullScan &&
                !activeIp.isNullOrBlank() &&
                (currentPrefix == null || activeIp.startsWith("$currentPrefix."))
            ) {
                val health = repository.verifyModuleStatus(activeIp, activePort, timeoutMs = 1100, isBackgroundPoll = true)
                if (health is MotorCommandResult.Success) {
                    val activeSerial = repository.getSelectedMotorOnce()?.serialNumber?.takeIf { it.isNotBlank() }
                        ?: settings?.deviceSerial.orEmpty()
                    if (activeSerial.trim().length >= 6 && !repository.isWebSocketConnectedTo(activeIp)) {
                        repository.connectWebSocket(ip = activeIp, serialNumber = activeSerial.trim())
                    }
                    if (_state.value.phase != DiscoveryPhase.CONNECTED ||
                        _state.value.lastDiscoveredIp != activeIp ||
                        _state.value.lastDiscoveredPort != activePort
                    ) {
                        updateState(
                            isRunning = true,
                            phase = DiscoveryPhase.CONNECTED,
                            statusText = "Terhubung ke perangkat motor",
                            lastDiscoveredIp = activeIp,
                            lastDiscoveredPort = activePort
                        )
                    }
                    waitUntilNextCycle(ONLINE_HEALTH_INTERVAL_MS)
                    continue
                } else if (health is MotorCommandResult.Failure && health.message.startsWith("Lewati sinkron latar")) {
                    waitUntilNextCycle(ONLINE_HEALTH_INTERVAL_MS)
                    continue
                } else {
                    isModuleReachable = false
                }
            }

            // Discovery Cycle: 1) mDNS -> 2) ARP Table -> 3) Saved IP -> 4) Throttled Subnet Sweep
            val found = executeDiscoveryCycle(
                snapshot = snapshot,
                savedActiveIp = settings?.activeIp.orEmpty(),
                lastConnectedIp = settings?.lastConnectedIp.orEmpty(),
                port = activePort,
                forceSubnetSweep = forceFullScan || prefixChanged
            )

            val waitMs = if (found) ONLINE_HEALTH_INTERVAL_MS else OFFLINE_RETRY_INTERVAL_MS
            waitUntilNextCycle(waitMs)
        }
    }

    private suspend fun waitUntilNextCycle(delayMs: Long) {
        withTimeoutOrNull(delayMs) {
            wakeSignal.receive()
        }
    }

    private suspend fun executeDiscoveryCycle(
        snapshot: com.example.network.LocalNetworkSnapshot,
        savedActiveIp: String,
        lastConnectedIp: String,
        port: Int,
        forceSubnetSweep: Boolean
    ): Boolean {
        _state.update { it.copy(scanCycleCount = it.scanCycleCount + 1) }

        // Phase 1: Active UDP Broadcast discovery (< 200ms across dynamic Android Hotspot subnets)
        updateState(
            isRunning = true,
            phase = DiscoveryPhase.MONITORING_MDNS,
            statusText = "Mencari perangkat motor otomatis..."
        )
        val udpCandidates = repository.discoverUdpModules(
            snapshot = snapshot,
            timeoutMs = 550L,
            stopOnFirst = false
        )
        for (candidate in udpCandidates) {
            if (verifyAndPersistCandidate(candidate.ip, candidate.port, "Otomatis")) {
                return true
            }
        }

        // Phase 2: Instant mDNS candidates from live NsdManager stream + quick one-shot check
        val mdnsQueue = mutableListOf<DiscoveredHost>()
        while (true) {
            val next = mdnsCandidates.tryReceive().getOrNull() ?: break
            mdnsQueue.add(next)
        }
        if (mdnsQueue.isEmpty()) {
            repository.discoverMdnsModule(timeoutMs = 700L)?.let { mdnsQueue.add(it) }
        }
        for (candidate in mdnsQueue.distinctBy { it.ip }) {
            if (udpCandidates.any { it.ip == candidate.ip }) continue
            if (verifyAndPersistCandidate(candidate.ip, candidate.port, "Otomatis")) {
                return true
            }
        }

        // Phase 2: ARP / Neighbor table scan (Espressif MACs sorted first!)
        updateState(
            isRunning = true,
            phase = DiscoveryPhase.SCANNING_ARP,
            statusText = "Memeriksa perangkat terhubung (${snapshot.arpCandidateIps.size} perangkat)..."
        )
        val arpCandidates = snapshot.arpCandidateIps
            .filter { NetworkValidator.isPrivateLanIp(it) && !snapshot.ownIps.contains(it) }
            .distinct()

        for (candidateIp in arpCandidates) {
            val open = repository.probeSingleHost(candidateIp, port, timeoutMs = 400)
            if (open != null && verifyAndPersistCandidate(candidateIp, port, "Jaringan Lokal")) {
                return true
            }
        }

        // Phase 3: Check saved last-connected / active IP if it belongs to a live local subnet
        val liveSubnets = buildList {
            snapshot.subnetPrefix?.let { add(it) }
            addAll(snapshot.allLocalSubnets)
        }.distinct()

        val savedCandidates = listOf(lastConnectedIp, savedActiveIp)
            .filter { ip ->
                ip.isNotBlank() &&
                    NetworkValidator.isPrivateLanIp(ip) &&
                    !snapshot.ownIps.contains(ip) &&
                    !arpCandidates.contains(ip) &&
                    (liveSubnets.isEmpty() || liveSubnets.any { ip.startsWith("$it.") })
            }
            .distinct()

        for (candidateIp in savedCandidates) {
            val open = repository.probeSingleHost(candidateIp, port, timeoutMs = 450)
            if (open != null && verifyAndPersistCandidate(candidateIp, port, "Koneksi Tersimpan")) {
                return true
            }
        }

        // Phase 4: Throttled local /24 subnet sweep fallback (for Android 11+ devices restricting ARP)
        val now = System.currentTimeMillis()
        val canSweepSubnet = forceSubnetSweep || (now - lastSubnetSweepAtMs >= SUBNET_SWEEP_COOLDOWN_MS)
        if (canSweepSubnet && liveSubnets.isNotEmpty()) {
            lastSubnetSweepAtMs = now
            for (prefix in liveSubnets) {
                updateState(
                    isRunning = true,
                    phase = DiscoveryPhase.SCANNING_SUBNET,
                    statusText = "Mencari perangkat motor di Hotspot HP..."
                )
                val tested = mutableSetOf<String>()
                var matched = false
                try {
                    repository.scanSubnet(
                        subnetPrefix = prefix,
                        port = port,
                        excludeIps = snapshot.ownIps,
                        priorityIps = arpCandidates + savedCandidates,
                        lastConnectedIp = lastConnectedIp
                    ).collect { progress ->
                        for (host in progress.discoveredHosts) {
                            if (!tested.add(host.ip)) continue
                            if (verifyAndPersistCandidate(host.ip, host.port, "Pindai Jaringan")) {
                                matched = true
                                throw ModuleFoundStopScanException()
                            }
                        }
                    }
                } catch (_: ModuleFoundStopScanException) {
                    // Found immediately; exit sweep early
                }
                if (matched) return true
            }
        }

        updateState(
            isRunning = true,
            phase = DiscoveryPhase.MONITORING_MDNS,
            statusText = "Siaga • menunggu perangkat motor menyala"
        )
        return false
    }

    private suspend fun verifyAndPersistCandidate(
        ip: String,
        port: Int,
        method: String
    ): Boolean {
        val currentSettings = repository.getSettingsOnce()
        val activeSerial = repository.getSelectedMotorOnce()?.serialNumber?.takeIf { it.isNotBlank() }
            ?: currentSettings.deviceSerial
        if (activeSerial.trim().length < 6) {
            updateState(
                isRunning = true,
                phase = DiscoveryPhase.MONITORING_MDNS,
                statusText = "Atur Kode Perangkat agar bisa tersambung"
            )
            return false
        }

        val result = repository.verifyModuleStatus(ip, port, timeoutMs = 1100, isBackgroundPoll = true)
        if (result is MotorCommandResult.Failure) {
            if (result.statusCode == 401 || result.statusCode == 404) {
                isModuleReachable = false
                updateState(
                    isRunning = true,
                    phase = DiscoveryPhase.MONITORING_MDNS,
                    statusText = "Kode Perangkat di aplikasi tidak cocok dengan perangkat motor"
                )
            } else if (result.statusCode == 429) {
                isModuleReachable = false
                updateState(
                    isRunning = true,
                    phase = DiscoveryPhase.MONITORING_MDNS,
                    statusText = "Perangkat mengunci sementara (terlalu banyak salah Kode)"
                )
            }
            return false
        }

        val ipChanged = currentSettings.activeIp != ip || currentSettings.activePort != port
        if (ipChanged) {
            repository.updateActiveIpAndPort(ip, port)
        }
        repository.connectWebSocket(
            ip = ip,
            serialNumber = activeSerial
        )

        lastVerifiedIp = ip
        lastVerifiedPort = port
        isModuleReachable = true

        val verifiedNow = System.currentTimeMillis()
        val statusMsg = "Terhubung ke perangkat motor"
        updateState(
            isRunning = true,
            phase = DiscoveryPhase.CONNECTED,
            statusText = statusMsg,
            lastDiscoveredIp = ip,
            lastDiscoveredPort = port,
            lastDiscoveryMethod = method,
            lastVerifiedAtMs = verifiedNow
        )
        return true
    }

    private fun updateState(
        isRunning: Boolean,
        phase: DiscoveryPhase,
        statusText: String,
        lastDiscoveredIp: String? = _state.value.lastDiscoveredIp,
        lastDiscoveredPort: Int = _state.value.lastDiscoveredPort,
        lastDiscoveryMethod: String? = _state.value.lastDiscoveryMethod,
        lastVerifiedAtMs: Long = _state.value.lastVerifiedAtMs
    ) {
        val prevText = _state.value.statusText
        _state.update {
            it.copy(
                isRunning = isRunning,
                phase = phase,
                statusText = statusText,
                lastDiscoveredIp = lastDiscoveredIp,
                lastDiscoveredPort = lastDiscoveredPort,
                lastDiscoveryMethod = lastDiscoveryMethod,
                lastVerifiedAtMs = lastVerifiedAtMs
            )
        }
        if (isRunning && prevText != statusText) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.notify(NOTIFICATION_ID, buildNotification(statusText))
        }
    }

    private fun persistDisabledAndStop() {
        isStartPendingOrRunning.set(false)
        val app = application as WifiMotorApp
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { app.repository.updateBackgroundDiscoveryEnabled(false) }
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(contentText: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val scanNowIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, MotorDiscoveryService::class.java).apply { action = ACTION_SCAN_NOW },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            12,
            Intent(this, MotorDiscoveryService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle(getString(R.string.notif_discovery_title))
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.action_scan_now), scanNowIntent)
            .addAction(0, getString(R.string.action_stop_service), stopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_discovery),
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        isStartPendingOrRunning.set(false)
        networkCallback?.let { cb ->
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            runCatching { cm?.unregisterNetworkCallback(cb) }
        }
        networkCallback = null
        mdnsCollectorJob?.cancel()
        discoveryLoopJob?.cancel()
        mdnsCandidates.close()
        wakeSignal.close()
        serviceScope.cancel()
        _state.update {
            it.copy(
                isRunning = false,
                phase = DiscoveryPhase.IDLE,
                statusText = "Pencarian otomatis latar belakang nonaktif"
            )
        }
        super.onDestroy()
    }

    private class ModuleFoundStopScanException : RuntimeException()

    companion object {
        const val CHANNEL_ID = "sarama_motor_discovery_channel"
        const val NOTIFICATION_ID = 2049
        const val ACTION_START = "com.example.action.START_MOTOR_DISCOVERY"
        const val ACTION_SCAN_NOW = "com.example.action.SCAN_MOTOR_DISCOVERY_NOW"
        const val ACTION_STOP = "com.example.action.STOP_MOTOR_DISCOVERY"

        private const val ONLINE_HEALTH_INTERVAL_MS = 15_000L
        private const val OFFLINE_RETRY_INTERVAL_MS = 6_000L
        private const val OFFLINE_WAIT_MS = 8_000L
        private const val SUBNET_SWEEP_COOLDOWN_MS = 20_000L

        private val isStartPendingOrRunning = AtomicBoolean(false)
        private val _state = MutableStateFlow(DiscoveryServiceState())
        val state: StateFlow<DiscoveryServiceState> = _state.asStateFlow()

        val isRunning: Boolean
            get() = _state.value.isRunning

        fun start(context: Context) {
            isStartPendingOrRunning.set(true)
            val intent = Intent(context, MotorDiscoveryService::class.java).apply {
                action = ACTION_START
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun triggerScanNow(context: Context) {
            isStartPendingOrRunning.set(true)
            val intent = Intent(context, MotorDiscoveryService::class.java).apply {
                action = ACTION_SCAN_NOW
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            val wasActiveOrPending = isStartPendingOrRunning.getAndSet(false) || isRunning
            if (!wasActiveOrPending) return
            val intent = Intent(context, MotorDiscoveryService::class.java)
            if (!isRunning) {
                runCatching { context.stopService(intent) }
            } else {
                intent.action = ACTION_STOP
                runCatching {
                    context.startService(intent)
                }.onFailure {
                    runCatching { context.stopService(Intent(context, MotorDiscoveryService::class.java)) }
                }
            }
        }
    }
}

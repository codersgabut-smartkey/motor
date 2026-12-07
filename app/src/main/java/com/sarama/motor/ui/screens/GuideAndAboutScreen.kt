package com.sarama.motor.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.BuildConfig
import com.sarama.motor.R
import com.sarama.motor.data.rememberBundledDrawableBitmap
import com.sarama.motor.network.ApkInstallLaunchResult
import com.sarama.motor.network.ApkUpdateInstaller
import com.sarama.motor.network.GitHubReleaseChecker
import com.sarama.motor.network.ReleaseCheckResult
import com.sarama.motor.ui.components.SaramaPageHeader
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.WifiMotorUiState
import kotlinx.coroutines.launch
import java.io.File

private val GuideHeroShape = RoundedCornerShape(24.dp)
private val GuideStepShape = RoundedCornerShape(20.dp)
private val SupportRowShape = RoundedCornerShape(16.dp)

private data class GuideStep(
    val id: String,
    val number: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val icon: ImageVector
)

private data class ReleaseCheckDisplay(
    val boxBg: Color,
    val statusColor: Color,
    val statusTitle: String,
    val statusDetail: String,
    val openUrl: String?
)

private val usageGuideSteps = listOf(
    GuideStep(
        id = "hotspot",
        number = "01",
        title = "Pasangkan Unit Baru & Hotspot HP",
        summary = "Hubungkan perangkat motor ke Hotspot HP dengan cepat tanpa kabel",
        icon = Icons.Filled.WifiTethering,
        points = listOf(
            "Untuk unit baru atau ganti HP: sambungkan WiFi HP ke \"SmartKey_Setup_XXXX\" menggunakan sandi yang tertera pada stiker perangkat. Mode Pengaturan Awal otomatis menutup demi keamanan jika tidak digunakan selama 10 menit.",
            "Buka menu Jaringan → Pasangkan Perangkat / Ganti HP, lalu ketuk Cek Perangkat — Kode Perangkat akan otomatis terisi di layar (bisa Anda ubah sesuai keinginan).",
            "Masukkan Nama & Sandi Hotspot HP lalu simpan. Untuk pemakaian harian berikutnya, cukup nyalakan Hotspot HP dan tunggu 3–5 detik hingga motor terhubung otomatis."
        )
    ),
    GuideStep(
        id = "autoscan",
        number = "02",
        title = "Pencarian Otomatis",
        summary = "Temukan perangkat motor secara instan tanpa pengaturan manual",
        icon = Icons.Filled.Radar,
        points = listOf(
            "Ketuk Cari Motor di halaman utama atau menu Jaringan untuk menghubungkan perangkat di Hotspot HP Anda secara instan.",
            "Pencarian otomatis latar belakang juga akan langsung menyambungkan aplikasi begitu Hotspot HP aktif di dekat motor."
        )
    ),
    GuideStep(
        id = "serial",
        number = "03",
        title = "Kode Perangkat & Keamanan",
        summary = "Terdeteksi otomatis saat pemasangan awal dan terkunci rapat untuk pemilik",
        icon = Icons.Filled.Key,
        points = listOf(
            "Setiap unit memiliki Kode Perangkat unik yang langsung terbaca otomatis saat pemasangan awal, atau dapat Anda ganti sendiri saat menyimpan Hotspot.",
            "Begitu motor terhubung ke Hotspot HP, Kode Perangkat disembunyikan dan melindungi seluruh kendali — jika salah dimasukkan berulang kali, akses otomatis terkunci sementara selama 20 detik."
        )
    ),
    GuideStep(
        id = "control",
        number = "04",
        title = "Kendali Harian & Fitur Utama",
        summary = "Semua tombol penting, Goyang HP & pengaman anti-salah tekan",
        icon = Icons.Filled.PowerSettingsNew,
        points = listOf(
            "Kontak, Starter, Mode Aman & Mode Normal tersedia di layar utama; setiap tombol ditekan memberi getar lembut di HP dan bunyi penanda langsung dari motor.",
            "Pengaman Anti-Salah Tekan aktif di semua mode: bila kontak sudah menyala atau mesin sudah hidup, perintah berulang otomatis dicegah agar kelistrikan dan starter motor tetap awet.",
            "Goyang HP: goyangkan ponsel 2x cepat (anti-jalan berlubang) untuk menyalakan motor saat mati atau mematikan saat hidup. Otomatis nonaktif saat Mode Stang aktif dan dapat diatur di Setelan → Koneksi.",
            "Otomatis Dekat: saat Mode Normal & HP terhubung, cukup mendekat ke motor agar kontak menyala lalu mesin distarter otomatis; saat menjauh mesin mati otomatis.",
            "Starter Fisik 3x Klik (Khusus Mode Aman): saat parkir di Mode Aman, tekan tombol starter stang 3x cepat untuk menyalakan kontak (HP pemilik wajib dekat motor; jika tidak ada HP ditolak dengan 3x bunyi pendek). Tekan lagi 1x untuk menyalakan mesin. Saat mesin hidup, tekan tombol starter 3x cepat untuk mematikan mesin dan mengunci kembali Mode Aman. Di Mode Normal, tombol starter bekerja penuh seperti standar pabrik.",
            "Remote Fisik 4 Tombol: Tombol 1 = Kunci Mode Aman (1x tekan) atau Mode Hemat Daya (tahan 2–3 detik saat kontak mati), Tombol 2 = Buka Kunci Mode Normal (1x tekan) atau Bangunkan Koneksi HP dari Mode Hemat (tahan 2–3 detik), Tombol 3 = Cari Motor (1x tekan untuk bunyi penanda), dan Tombol 4 = Nyalakan/Matikan Mesin (tahan 2–3 detik) atau Atur Ulang Koneksi Ganti HP (3x cepat tanpa bunyi + tahan tombol ke-4 ±2,5 detik).",
            "Arti Bunyi Penanda Motor: 1x Pendek = Mode Aman / Kontak / Starter / Jok, 2x Pendek = Mode Normal / Kontak Nyala dari 3x Klik / HP Terhubung / Remote Tersimpan, 3x Pendek = 3x Klik Ditolak (HP tidak dekat) / Pembaruan Selesai / Masuk Mode Hemat, 1x Panjang = Mesin Dimatikan dari 3x Klik / Koneksi Terputus / Bangun dari Mode Hemat, 3x3 Pendek = Cari Motor, 4x Pendek = Siap Ganti HP / Hotspot.",
            "Keempat tombol remote fisik dapat didaftarkan langsung lewat menu Setelan → Daftarkan 4 Tombol Remote tanpa kabel."
        )
    ),
    GuideStep(
        id = "safety",
        number = "05",
        title = "Ganti HP, Mode Aman & Hemat Aki",
        summary = "Atur ulang koneksi lewat Remote Fisik, penguncian parkir & hemat daya otomatis",
        icon = Icons.Filled.BatterySaver,
        points = listOf(
            "Ganti HP / Ganti Hotspot: dilakukan khusus lewat Tombol 4 Remote Fisik (pastikan Mode Normal & kontak mati) dengan menekan 3x cepat tanpa bunyi lalu tekan & tahan tombol ke-4 (±2,5 detik) hingga terdengar 4x bunyi pendek agar jaringan SmartKey_Setup_XXXX aktif kembali.",
            "Mode Aman mengunci starter dan melindungi kunci kontak fisik dengan alarm saat motor ditinggal parkir.",
            "Mode Hemat Daya: dapat diaktifkan lewat tombol Hemat di aplikasi, menahan Tombol 1 Remote Fisik selama 2–3 detik saat kontak mati, atau aktif otomatis setelah 12 jam parkir tanpa koneksi HP. Selama Mode Hemat, seluruh tombol remote fisik dan kunci kontak tetap bekerja normal.",
            "Bangun dari Mode Hemat Daya: tahan Tombol 2 Remote Fisik selama 2–3 detik hingga terdengar 1x bunyi panjang agar koneksi HP aktif kembali."
        )
    )
)

private val carUsageGuideSteps = listOf(
    GuideStep(
        id = "hotspot",
        number = "01",
        title = "Pasangkan Unit AUTORA PRO & Hotspot HP",
        summary = "Hubungkan unit AUTORA PRO ke Hotspot HP atau BLE 5.0 dengan cepat",
        icon = Icons.Filled.WifiTethering,
        points = listOf(
            "Untuk unit baru atau ganti HP: sambungkan WiFi HP ke \"SmartKey_Setup_XXXX\" menggunakan sandi pada stiker modul. Mode Pengaturan Awal otomatis menutup setelah 10 menit demi keamanan.",
            "Buka menu Jaringan → Pasangkan Perangkat / Ganti HP, lalu ketuk Cek Perangkat agar Kode Perangkat otomatis terisi.",
            "Simpan Nama & Sandi Hotspot HP. Untuk pemakaian harian, nyalakan Hotspot HP atau Bluetooth (BLE 5.0) agar AUTORA PRO langsung terhubung otomatis."
        )
    ),
    GuideStep(
        id = "autoscan",
        number = "02",
        title = "Pencarian Otomatis & Hybrid BLE 5.0",
        summary = "Deteksi perangkat mobil otomatis melalui WiFi Hotspot maupun BLE jarak dekat",
        icon = Icons.Filled.Radar,
        points = listOf(
            "Ketuk Cari & Sambungkan Mobil di menu Jaringan untuk mendeteksi modul AUTORA PRO secara instan.",
            "Saat berada di dekat mobil, koneksi real-time WebSocket dan BLE 5.0 menjaga respon tombol tetap cepat dan stabil."
        )
    ),
    GuideStep(
        id = "serial",
        number = "03",
        title = "Kode Perangkat & Proteksi Pemilik",
        summary = "Setiap modul mobil dilindungi kode unik dan penguncian akses otomatis",
        icon = Icons.Filled.Key,
        points = listOf(
            "Setiap unit AUTORA PRO memiliki Kode Perangkat unik yang wajib cocok antara aplikasi dan perangkat kendaraan.",
            "Begitu tersambung, kode disembunyikan secara otomatis. Percobaan akses salah berulang akan mengunci akses sementara demi keamanan kendaraan."
        )
    ),
    GuideStep(
        id = "control",
        number = "04",
        title = "Kendali Harian Mobil (AUTORA PRO)",
        summary = "Kunci Sentral, Kontak, AC & Audio, Hidup/Mati Mesin, Hazard & Sirine",
        icon = Icons.Filled.PowerSettingsNew,
        points = listOf(
            "Kunci Sentral: gunakan tombol Kunci Pintu dan Buka Pintu untuk mengunci/membuka seluruh pintu mobil dengan indikator sein.",
            "AC & Audio (ACC) dan Kontak: nyalakan kelistrikan kabin (ACC) atau kontak utama secara terpisah langsung dari kokpit.",
            "Hidup/Mati Mesin & Interlock Rem: pastikan kondisi parkir aman; perintah darurat/matikan (Kontak Mati, Mesin Mati, Mode Aman, Sirine Mati) menembus antrean instan 0 ms tanpa jeda.",
            "Lampu Hazard & Sirine Mobil: bantu pencarian mobil di area parkir luas atau tanda bahaya darurat."
        )
    ),
    GuideStep(
        id = "safety",
        number = "05",
        title = "Sensor Pintu/Rem, Mode Aman & Hemat Aki 12V",
        summary = "Proteksi kabin aktif saat parkir & manajemen daya standby aki mobil",
        icon = Icons.Filled.BatterySaver,
        points = listOf(
            "Mode Aman mengaktifkan proteksi alarm terhadap pembukaan pintu paksa, injakan rem, maupun getaran bodi saat mobil ditinggal parkir.",
            "Peredam klik cepat (anti-rapid-click 320 ms UI / 350 ms firmware) mencegah relay HKE 12V bergetar atau memicu bunyi error saat tombol ditekan berulang kali.",
            "Mode Hemat Daya menjaga konsumsi arus standby aki 12V tetap minimal saat mobil diparkir dalam waktu lama."
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideAndAboutScreen(
    modifier: Modifier = Modifier,
    uiState: WifiMotorUiState? = null,
    onOpenWifiProvisioning: (() -> Unit)? = null,
    onStartOtaUpdate: (ByteArray, String) -> Unit = { _, _ -> },
    onResetOtaState: () -> Unit = {},
    onSuppressNextBackgroundLock: () -> Unit = {},
    onVerifyOwnerPin: ((String, (Boolean) -> Unit) -> Unit)? = null,
    onVerifyOwnerPattern: ((String, (Boolean) -> Unit) -> Unit)? = null
) {
    val isCar = uiState?.isCarMode == true
    val activeGuideSteps = remember(isCar) { if (isCar) carUsageGuideSteps else usageGuideSteps }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var expandedStepId by remember { mutableStateOf("hotspot") }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var releaseCheckResult by remember { mutableStateOf<ReleaseCheckResult?>(null) }
    var isDownloadingApk by remember { mutableStateOf(false) }
    var apkDownloadProgress by remember { mutableIntStateOf(0) }
    var downloadedApkFile by remember { mutableStateOf<File?>(null) }
    var needsInstallPermission by remember { mutableStateOf(false) }
    var apkDownloadError by remember { mutableStateOf<String?>(null) }
    var showOtaDialog by remember { mutableStateOf(false) }
    var showOtaAuthGate by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val otaHistoryPrefs = remember(context) {
        context.getSharedPreferences("sarama_ota_history", Context.MODE_PRIVATE)
    }
    val connectedVariant = uiState?.resolvedConnectedOtaVariant
    val installedFwReleaseTag = remember(connectedVariant, uiState?.otaState?.succeeded, showOtaDialog) {
        connectedVariant?.let { otaHistoryPrefs.getString("installed_release_tag_${it.name}", null) }
    }

    fun requestOpenOtaDialog() {
        val settings = uiState?.settings
        val hasAppLock = settings?.hasAnyAppLockCredential == true
        val allowFingerprint = settings?.fingerprintUnlockEnabled == true &&
            com.sarama.motor.network.BiometricAuthHelper.isBiometricOrDeviceCredentialAvailable(context)
        when {
            hasAppLock && allowFingerprint -> {
                com.sarama.motor.network.BiometricAuthHelper.authenticate(
                    context = context,
                    title = "Verifikasi Pembaruan Perangkat",
                    subtitle = "Konfirmasi pemilik sebelum memperbarui firmware perangkat",
                    mode = com.sarama.motor.network.BiometricPromptMode.FINGERPRINT,
                    negativeButtonText = "Pakai Kunci Aplikasi",
                    onNegativeButton = { showOtaAuthGate = true },
                    onSuccess = {
                        onResetOtaState()
                        showOtaDialog = true
                    },
                    onError = { showOtaAuthGate = true }
                )
            }
            hasAppLock -> showOtaAuthGate = true
            else -> {
                onResetOtaState()
                showOtaDialog = true
            }
        }
    }

    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    val cardBorder = androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.34f else 0.52f)
    )
    val creatorName = "Ahmad Nurdin (SaramaByteCraft)"
    val creatorEmail = "codersgabut@gmail.com"
    val whatsappUrl = "https://wa.me/62811361414"
    val telegramUrl = "https://t.me/SaramaByteCraft"

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "guide_header") {
                SaramaPageHeader(
                    title = if (selectedTab == 1) "Tentang" else "Panduan",
                    subtitle = when {
                        selectedTab == 1 && isCar -> "Informasi aplikasi AUTORA PRO, pembaruan & layanan resmi."
                        selectedTab == 1 -> "Informasi aplikasi Bikora SmartKey, pembaruan & layanan resmi."
                        isCar -> "Langkah cepat pemasangan AUTORA PRO mobil & dukungan resmi."
                        else -> "Langkah cepat pemasangan SmartKey motor & dukungan resmi."
                    },
                    isCarMode = isCar,
                    isConnected = uiState?.isModuleConnected
                )
            }

            item(key = "guide_tabs") {
                    val tabs = listOf("Panduan", "Tentang")
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("segmented_guide_about_tabs")
                    ) {
                        tabs.forEachIndexed { index, label ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                modifier = Modifier.testTag("tab_guide_about_$index")
                            ) {
                                Text(label, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item(key = "guide_hero_header") {
                            val heroTint = MaterialTheme.colorScheme.primaryContainer
                            val heroBrush = remember(heroTint) {
                                Brush.horizontalGradient(
                                    listOf(
                                        heroTint.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            }
                            Surface(
                                shape = GuideHeroShape,
                                color = cardBg,
                                tonalElevation = if (isDark) 1.dp else 0.dp,
                                shadowElevation = if (isDark) 0.dp else 1.5.dp,
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(heroBrush)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = if (isCar) "PANDUAN MOBIL" else "PANDUAN MOTOR",
                                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                        val hotspotBadgeTint = if (isDark) StatusOnline else StatusOnlineLight
                                        Surface(
                                            color = hotspotBadgeTint.copy(alpha = 0.16f),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = if (isCar) "WIFI + BLE 5.0" else "HOTSPOT HP",
                                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = hotspotBadgeTint,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isCar) "Mulai Cepat AUTORA PRO" else "Mulai Cepat Bikora SmartKey",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isCar) {
                                            "Ikuti 5 langkah ringkas berikut dari pemasangan awal unit AUTORA PRO hingga kendali Kunci Sentral, AC, dan Hidup/Mati Mesin harian."
                                        } else {
                                            "Ikuti 5 langkah ringkas berikut dari pemasangan pertama unit baru hingga kendali harian lewat Hotspot HP."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (onOpenWifiProvisioning != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FilledTonalButton(
                                            onClick = onOpenWifiProvisioning,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("btn_guide_open_wifi_provisioning")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.WifiTethering,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Pasangkan Perangkat Baru / Ganti HP")
                                        }
                                    }
                                }
                            }
                        }

                        activeGuideSteps.forEach { step ->
                            item(key = "guide_step_${step.id}") {
                                val isExpanded = expandedStepId == step.id
                                PremiumGuideStepCard(
                                    step = step,
                                    isExpanded = isExpanded,
                                    onToggle = {
                                        expandedStepId = if (isExpanded) "" else step.id
                                    }
                                )
                            }
                        }

                    }

                    1 -> {
                        item(key = "creator_hero_panel") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardBg,
                                tonalElevation = if (isDark) 1.dp else 0.dp,
                                shadowElevation = if (isDark) 0.dp else 1.dp,
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val creatorIconBitmap by rememberBundledDrawableBitmap(
                                        resId = R.drawable.img_bikora_icon_1795961064828,
                                        maxDimension = 256
                                    )
                                    if (creatorIconBitmap != null) {
                                        Image(
                                            bitmap = creatorIconBitmap!!,
                                            contentDescription = "Ikon Bikora SmartKey",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = com.sarama.motor.ui.components.SaramaDesignTokens.filledVehicleIcon(isCar),
                                                contentDescription = "Ikon Bikora SmartKey",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        com.sarama.motor.ui.components.AnimatedSaramaBrandTitle(
                                            text = if (isCar) "AUTORA PRO SMARTKEY" else "BIKORA SMARTKEY",
                                            style = MaterialTheme.typography.titleMedium,
                                            baseColor = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Start
                                        )
                                        Text(
                                            text = if (isCar) {
                                                "Kendali Kunci Mobil Pintar • v${BuildConfig.VERSION_NAME}"
                                            } else {
                                                "Kendali Kunci Motor Pintar • v${BuildConfig.VERSION_NAME}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = creatorName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "creator_info_panel") {
                            val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
                            val isModuleConn = uiState?.isModuleConnected == true
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardBg,
                                tonalElevation = if (isDark) 1.dp else 0.dp,
                                shadowElevation = if (isDark) 0.dp else 1.dp,
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "VERSI & PEMBARUAN",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    val liveFwVer = uiState?.espHandshakeConfig?.firmwareVersion?.takeIf { it.isNotBlank() }
                                    val effectiveFwVer = GitHubReleaseChecker.resolveEffectiveFirmwareReleaseVersion(
                                        moduleFirmwareVersion = liveFwVer,
                                        installedReleaseTag = installedFwReleaseTag
                                    )
                                    val fwDisplayValue = GitHubReleaseChecker.formatFirmwareDisplayVersion(
                                        moduleFirmwareVersion = liveFwVer,
                                        installedReleaseTag = installedFwReleaseTag
                                    ) ?: if (isModuleConn) "Terhubung" else "Terputus"
                                    val fwSubLabel = when {
                                        connectedVariant != null -> connectedVariant.productSeries
                                        isModuleConn -> "Perangkat aktif"
                                        else -> "Belum terhubung"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.28f)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.primary)
                                                    )
                                                    Text(
                                                        text = "Versi Aplikasi",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "v${BuildConfig.VERSION_NAME}",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Aplikasi Android",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isModuleConn) {
                                                    onlineTint.copy(alpha = if (isDark) 0.45f else 0.40f)
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                }
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { requestOpenOtaDialog() }
                                                .testTag("tile_ota_firmware_update")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isModuleConn) onlineTint else MaterialTheme.colorScheme.outline)
                                                    )
                                                    Text(
                                                        text = "Versi Modul",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = fwDisplayValue,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isModuleConn) {
                                                        MaterialTheme.colorScheme.onSurface
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = fwSubLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isModuleConn) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            if (!isCheckingUpdate && !isDownloadingApk) {
                                                isCheckingUpdate = true
                                                releaseCheckResult = null
                                                downloadedApkFile = null
                                                needsInstallPermission = false
                                                apkDownloadError = null
                                                apkDownloadProgress = 0
                                                coroutineScope.launch {
                                                    releaseCheckResult = GitHubReleaseChecker.checkLatestRelease(
                                                        BuildConfig.VERSION_NAME
                                                    )
                                                    isCheckingUpdate = false
                                                }
                                            }
                                        },
                                        enabled = !isCheckingUpdate && !isDownloadingApk,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_check_github_update")
                                    ) {
                                        if (isCheckingUpdate) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isCheckingUpdate) "Memeriksa Pembaruan..." else "Periksa Pembaruan",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    releaseCheckResult?.let { result ->
                                        val okAccent = if (isDark) StatusOnline else StatusOnlineLight
                                        val infoAccent = if (isDark) StatusInfo else StatusInfoLight
                                        val latestRelease = when (result) {
                                            is ReleaseCheckResult.UpdateAvailable -> result.release
                                            is ReleaseCheckResult.UpToDate -> result.release
                                            is ReleaseCheckResult.Error -> null
                                        }
                                        val updateApkUrl = (result as? ReleaseCheckResult.UpdateAvailable)
                                            ?.release?.apkDownloadUrl
                                            ?.takeIf { ApkUpdateInstaller.isTrustedApkDownloadUrl(it) }
                                        val updateApkName = (result as? ReleaseCheckResult.UpdateAvailable)
                                            ?.release?.apkAssetName
                                        val fwAssetForConnected = if (latestRelease != null && connectedVariant != null) {
                                            latestRelease.firmwareFor(connectedVariant)
                                        } else {
                                            null
                                        }
                                        val isFwUpToDate = latestRelease != null &&
                                            !effectiveFwVer.isNullOrBlank() &&
                                            !GitHubReleaseChecker.isNewerVersion(latestRelease.normalizedVersion, effectiveFwVer)
                                        val display = when (result) {
                                            is ReleaseCheckResult.UpdateAvailable -> {
                                                ReleaseCheckDisplay(
                                                    boxBg = infoAccent.copy(alpha = 0.12f),
                                                    statusColor = infoAccent,
                                                    statusTitle = "Pembaruan Aplikasi Tersedia (v${result.release.normalizedVersion})",
                                                    statusDetail = "Versi baru v${result.release.normalizedVersion} siap diunduh (saat ini v${BuildConfig.VERSION_NAME}).",
                                                    openUrl = result.release.releaseUrl
                                                )
                                            }
                                            is ReleaseCheckResult.UpToDate -> {
                                                ReleaseCheckDisplay(
                                                    boxBg = okAccent.copy(alpha = 0.12f),
                                                    statusColor = okAccent,
                                                    statusTitle = "Aplikasi Sudah Versi Terbaru",
                                                    statusDetail = "Aplikasi sudah menggunakan versi terbaru (v${BuildConfig.VERSION_NAME}).",
                                                    openUrl = result.release.releaseUrl
                                                )
                                            }
                                            is ReleaseCheckResult.Error -> {
                                                ReleaseCheckDisplay(
                                                    boxBg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                                    statusColor = MaterialTheme.colorScheme.error,
                                                    statusTitle = "Gagal Memeriksa Pembaruan",
                                                    statusDetail = result.message,
                                                    openUrl = null
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(display.boxBg)
                                                .padding(12.dp)
                                                .testTag("card_github_update_result"),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = display.statusTitle,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = display.statusColor
                                            )
                                            Text(
                                                text = display.statusDetail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isDownloadingApk) {
                                                LinearProgressIndicator(
                                                    progress = { (apkDownloadProgress / 100f).coerceIn(0f, 1f) },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                )
                                                Text(
                                                    text = "Mengunduh pembaruan... $apkDownloadProgress%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            apkDownloadError?.let { errMsg ->
                                                Text(
                                                    text = errMsg,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                            if (needsInstallPermission) {
                                                Text(
                                                    text = "Aktifkan izin \"Izinkan dari sumber ini\" untuk Bikora, lalu kembali dan ketuk Pasang Sekarang.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        if (!ApkUpdateInstaller.openUnknownSourcesSettings(context)) {
                                                            Toast.makeText(
                                                                context,
                                                                "Buka Setelan HP → Aplikasi → Bikora → Pasang aplikasi tidak dikenal.",
                                                                Toast.LENGTH_LONG
                                                            ).show()
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_open_install_permission")
                                                ) {
                                                    Text("Buka Izin Pemasangan", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                            if (updateApkUrl != null) {
                                                val cachedReady = downloadedApkFile?.takeIf { it.exists() && it.length() > 0L }
                                                FilledTonalButton(
                                                    onClick = {
                                                        if (cachedReady != null) {
                                                            when (val launch = ApkUpdateInstaller.launchApkInstaller(context, cachedReady)) {
                                                                is ApkInstallLaunchResult.Launched -> {
                                                                    needsInstallPermission = false
                                                                    apkDownloadError = null
                                                                }
                                                                is ApkInstallLaunchResult.NeedsInstallPermission -> {
                                                                    needsInstallPermission = true
                                                                    apkDownloadError = null
                                                                }
                                                                is ApkInstallLaunchResult.Error -> {
                                                                    apkDownloadError = launch.message
                                                                }
                                                            }
                                                        } else if (!isDownloadingApk) {
                                                            isDownloadingApk = true
                                                            apkDownloadProgress = 0
                                                            apkDownloadError = null
                                                            needsInstallPermission = false
                                                            coroutineScope.launch {
                                                                val dlResult = ApkUpdateInstaller.downloadApk(
                                                                    context = context,
                                                                    downloadUrl = updateApkUrl,
                                                                    fileName = updateApkName,
                                                                    userAgentVersion = BuildConfig.VERSION_NAME,
                                                                    onProgress = { pct -> apkDownloadProgress = pct }
                                                                )
                                                                isDownloadingApk = false
                                                                dlResult.onSuccess { file ->
                                                                    downloadedApkFile = file
                                                                    when (val launch = ApkUpdateInstaller.launchApkInstaller(context, file)) {
                                                                        is ApkInstallLaunchResult.Launched -> {
                                                                            needsInstallPermission = false
                                                                        }
                                                                        is ApkInstallLaunchResult.NeedsInstallPermission -> {
                                                                            needsInstallPermission = true
                                                                        }
                                                                        is ApkInstallLaunchResult.Error -> {
                                                                            apkDownloadError = launch.message
                                                                        }
                                                                    }
                                                                }.onFailure { err ->
                                                                    apkDownloadError = err.message
                                                                        ?: "Gagal mengunduh pembaruan. Pastikan koneksi internet aktif."
                                                                }
                                                            }
                                                        }
                                                    },
                                                    enabled = !isDownloadingApk,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_download_install_apk")
                                                ) {
                                                    Text(
                                                        text = when {
                                                            isDownloadingApk -> "Mengunduh... $apkDownloadProgress%"
                                                            cachedReady != null -> "Pasang Sekarang"
                                                            else -> "Unduh & Pasang Aplikasi"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                }
                                            }
                                            if (latestRelease != null) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                                val fwStatusTitle = when {
                                                    connectedVariant == null -> "Modul Perangkat (Belum Terhubung)"
                                                    isFwUpToDate -> "Modul Sudah Versi Terbaru (${latestRelease.tagName})"
                                                    fwAssetForConnected != null -> "Pembaruan Modul Tersedia (${latestRelease.tagName})"
                                                    else -> "Pembaruan Belum Tersedia untuk ${connectedVariant.productSeries}"
                                                }
                                                val fwStatusColor = when {
                                                    connectedVariant == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    isFwUpToDate -> okAccent
                                                    fwAssetForConnected != null -> infoAccent
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                                Text(
                                                    text = fwStatusTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fwStatusColor
                                                )
                                                Text(
                                                    text = when {
                                                        connectedVariant == null -> "Hubungkan perangkat agar aplikasi mencocokkan pembaruan khusus seri modul Anda secara otomatis."
                                                        isFwUpToDate -> "Modul ${connectedVariant.displayLabel} sudah menggunakan versi terbaru (${latestRelease.tagName})."
                                                        fwAssetForConnected != null -> "Siap diperbarui untuk ${connectedVariant.displayLabel}."
                                                        else -> "Rilis ${latestRelease.tagName} belum menyertakan pembaruan untuk seri modul ini."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (connectedVariant != null && fwAssetForConnected != null && !isFwUpToDate) {
                                                    FilledTonalButton(
                                                        onClick = { requestOpenOtaDialog() },
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("btn_update_firmware_unified")
                                                    ) {
                                                        Text(
                                                            text = "Perbarui Modul (${latestRelease.tagName})",
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "creator_support_panel") {
                            val waAccent = if (isDark) StatusOnline else StatusOnlineLight
                            val tgAccent = if (isDark) StatusInfo else StatusInfoLight
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardBg,
                                tonalElevation = if (isDark) 1.dp else 0.dp,
                                shadowElevation = if (isDark) 0.dp else 1.dp,
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SupportAgent,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "LAYANAN & KONTAK RESMI",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = waAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                waAccent.copy(alpha = if (isDark) 0.42f else 0.35f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    openExternalSupportUrl(
                                                        context = context,
                                                        url = whatsappUrl,
                                                        channelName = "WhatsApp"
                                                    )
                                                }
                                                .minimumInteractiveComponentSize()
                                                .testTag("btn_creator_whatsapp")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = "WhatsApp",
                                                    tint = waAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "WhatsApp",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = "Bantuan cepat",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = waAccent,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = tgAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                tgAccent.copy(alpha = if (isDark) 0.42f else 0.35f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    openExternalSupportUrl(
                                                        context = context,
                                                        url = telegramUrl,
                                                        channelName = "Telegram"
                                                    )
                                                }
                                                .minimumInteractiveComponentSize()
                                                .testTag("btn_creator_telegram")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                                    contentDescription = "Telegram",
                                                    tint = tgAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Telegram",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = "Dukungan resmi",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = tgAccent,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    CreatorDetailRow(
                                        icon = Icons.Filled.Email,
                                        label = "Surel Kontak",
                                        value = creatorEmail,
                                        monospace = true,
                                        testTagName = "btn_creator_email",
                                        onClick = {
                                            openEmailClient(
                                                context = context,
                                                email = creatorEmail
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "guide_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
        }
    }

    if (showOtaDialog && uiState != null) {
        if (uiState.otaState.succeeded) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(1500L)
                onResetOtaState()
                showOtaDialog = false
            }
        }
        OtaFirmwareDialog(
            isModuleConnected = uiState.isModuleConnected,
            ignitionOn = uiState.ignitionOn,
            lockModeAman = uiState.lockModeAman,
            activeIp = uiState.selectedMotor?.ipAddress ?: uiState.settings.activeIp,
            otaState = uiState.otaState,
            connectedVariant = uiState.resolvedConnectedOtaVariant,
            currentFirmwareVersion = uiState.espHandshakeConfig?.firmwareVersion,
            onStartOtaUpdate = onStartOtaUpdate,
            onSuppressNextBackgroundLock = onSuppressNextBackgroundLock,
            onDismiss = {
                if (!uiState.otaState.isUploading) {
                    onResetOtaState()
                    showOtaDialog = false
                }
            }
        )
    }

    if (showOtaAuthGate && uiState != null) {
        OwnerSecurityAuthGateDialog(
            featureName = "Pembaruan Perangkat",
            actionButtonLabel = "Lanjutkan",
            expectedPin = uiState.settings.appPin,
            expectedPattern = uiState.settings.appPattern,
            preferredLockMethod = uiState.settings.effectivePrimaryLockMethod,
            failedAttempts = uiState.lockFailedAttempts,
            lockoutUntilElapsedMs = uiState.lockoutUntilElapsedMs,
            onVerifyPin = onVerifyOwnerPin,
            onVerifyPattern = onVerifyOwnerPattern,
            onVerified = {
                showOtaAuthGate = false
                onResetOtaState()
                showOtaDialog = true
            },
            onOpenPinSettings = { showOtaAuthGate = false },
            onDismiss = { showOtaAuthGate = false }
        )
    }
}

@Composable
private fun PremiumGuideStepCard(
    step: GuideStep,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue = if (isExpanded) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "guide_card_${step.id}"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (isExpanded) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        label = "guide_badge_${step.id}"
    )

    Surface(
        shape = GuideStepShape,
        color = cardColor,
        tonalElevation = if (isExpanded) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(GuideStepShape)
            .clickable(onClick = onToggle)
            .testTag("guide_step_${step.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = if (isExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = step.number,
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = step.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Tutup panduan" else "Buka panduan",
                    tint = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    step.points.forEach { point ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(14.dp)
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    monospace: Boolean = false,
    testTagName: String? = null,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .let { base ->
            if (onClick != null) {
                base
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 6.dp)
            } else {
                base
            }
        }
        .let { base ->
            if (testTagName != null) base.testTag(testTagName) else base
        }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (onClick != null) "Buka $label" else null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = if (monospace) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Kirim email",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun openExternalSupportUrl(
    context: Context,
    url: String,
    channelName: String
) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(
            context,
            "Tidak dapat membuka $channelName di perangkat ini.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun openEmailClient(
    context: Context,
    email: String
) {
    runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(
            context,
            "Tidak ditemukan aplikasi email di perangkat ini.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

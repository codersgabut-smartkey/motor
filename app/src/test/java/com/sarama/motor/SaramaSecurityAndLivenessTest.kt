package com.sarama.motor

import com.sarama.motor.data.LocalCryptoHelper
import com.sarama.motor.network.FaceLivenessTracker
import com.sarama.motor.network.FaceRecognitionEngine
import com.sarama.motor.network.MotorHttpClient
import com.sarama.motor.network.MotorWebSocketClient
import com.sarama.motor.network.WsModuleEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaramaSecurityAndLivenessTest {

    @Test
    fun `LocalCryptoHelper hashes PIN and Pattern with unique salts and verifies accurately`() {
        val hash1 = LocalCryptoHelper.hashPinIfNeeded("1357")
        val hash2 = LocalCryptoHelper.hashPinIfNeeded("1357")

        assertTrue(LocalCryptoHelper.isHashedSecret(hash1))
        assertTrue(LocalCryptoHelper.isHashedSecret(hash2))
        assertNotEquals("Salted hashes must not be identical", hash1, hash2)
        assertTrue(LocalCryptoHelper.isValidStoredPin(hash1))
        assertTrue(LocalCryptoHelper.verifySecret("1357", hash1))
        assertTrue(LocalCryptoHelper.verifySecret("1357", hash2))
        assertFalse(LocalCryptoHelper.verifySecret("1358", hash1))
        // Idempotent when already hashed
        assertEquals(hash1, LocalCryptoHelper.hashPinIfNeeded(hash1))

        val patHash = LocalCryptoHelper.hashPatternIfNeeded("0-1-2-5-8")
        assertTrue(LocalCryptoHelper.isHashedSecret(patHash))
        assertTrue(LocalCryptoHelper.isValidStoredPattern(patHash))
        assertTrue(LocalCryptoHelper.verifySecret("0-1-2-5-8", patHash))
        assertFalse(LocalCryptoHelper.verifySecret("0-1-2-5-7", patHash))
        assertEquals(patHash, LocalCryptoHelper.hashPatternIfNeeded(patHash))
    }

    @Test
    fun `LocalCryptoHelper preserves legacy plaintext verification and safe at-rest fallback`() {
        assertTrue(LocalCryptoHelper.isValidStoredPin("4321"))
        assertTrue(LocalCryptoHelper.verifySecret("4321", "4321"))
        assertFalse(LocalCryptoHelper.verifySecret("0000", "4321"))

        assertTrue(LocalCryptoHelper.isValidStoredPattern("0-3-6-7"))
        assertTrue(LocalCryptoHelper.verifySecret("0-3-6-7", "0-3-6-7"))
        assertFalse(LocalCryptoHelper.verifySecret("0-3-6-8", "0-3-6-7"))

        // Plaintext serial/template safely round-trips even on pure JVM without AndroidKeyStore
        val encrypted = LocalCryptoHelper.encryptAtRest("SRM7A9C4E12")
        assertEquals("SRM7A9C4E12", LocalCryptoHelper.decryptAtRest(encrypted))
        assertEquals("", LocalCryptoHelper.encryptAtRest(""))
        assertEquals("", LocalCryptoHelper.decryptAtRest(""))
    }

    @Test
    fun `FaceLivenessTracker rejects static printed photos and confirms blink or head turn`() {
        // 1. Static photo (eyes always open, constant head yaw) -> never confirms liveness
        val photoTracker = FaceLivenessTracker()
        repeat(20) {
            assertFalse(
                photoTracker.observeFrame(
                    leftEyeOpenProb = 0.92f,
                    rightEyeOpenProb = 0.90f,
                    headEulerAngleY = 1.5f
                )
            )
        }
        assertFalse(photoTracker.isLivenessConfirmed)

        // 2. Natural blink (open -> closed -> open) -> confirms liveness
        val blinkTracker = FaceLivenessTracker()
        assertFalse(blinkTracker.observeFrame(0.90f, 0.88f, 0f))
        assertFalse(blinkTracker.observeFrame(0.10f, 0.12f, 0f))
        assertTrue(blinkTracker.observeFrame(0.86f, 0.89f, 0f))
        assertTrue(blinkTracker.isLivenessConfirmed)

        // Reset clears confirmation cleanly
        blinkTracker.reset()
        assertFalse(blinkTracker.isLivenessConfirmed)

        // 3. Natural subtle head yaw movement (>= 10 deg span) while eyes open -> confirms liveness
        val yawTracker = FaceLivenessTracker()
        assertFalse(yawTracker.observeFrame(0.85f, 0.85f, -5.0f))
        assertFalse(yawTracker.observeFrame(0.85f, 0.85f, 0.0f))
        assertTrue(yawTracker.observeFrame(0.85f, 0.85f, 6.0f))
        assertTrue(yawTracker.isLivenessConfirmed)
    }

    @Test
    fun `FaceRecognitionEngine computes normalized descriptor and round-trips templates`() {
        val size = 32
        val grayA = FloatArray(size * size) { idx ->
            val x = idx % size
            val y = idx / size
            ((x * 7 + y * 5) % 255).toFloat()
        }
        val grayB = FloatArray(size * size) { idx ->
            val x = idx % size
            val y = idx / size
            (((size - x) * 11 + y * 3) % 255).toFloat()
        }

        val embA = FaceRecognitionEngine.computeDescriptor(grayA, size)
        val embB = FaceRecognitionEngine.computeDescriptor(grayB, size)
        assertEquals(FaceRecognitionEngine.EMBEDDING_DIM, embA.size)
        assertEquals(1.0f, FaceRecognitionEngine.cosineSimilarity(embA, embA), 0.001f)
        assertTrue(FaceRecognitionEngine.cosineSimilarity(embA, embB) < 0.95f)

        val serialized = FaceRecognitionEngine.serializeTemplates(listOf(embA, embA))
        val restored = FaceRecognitionEngine.deserializeTemplates(serialized)
        assertEquals(3, restored.size) // centroid + 2 samples
        assertTrue(FaceRecognitionEngine.matchScore(embA, restored) > 0.99f)
    }

    @Test
    fun `MotorHttpClient computeMd5Hex matches RFC 1321 test vectors`() {
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", MotorHttpClient.computeMd5Hex(ByteArray(0)))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", MotorHttpClient.computeMd5Hex("abc".toByteArray()))
        val sampleBin = byteArrayOf(0xE9.toByte(), 0x01, 0x02, 0x03)
        assertEquals(32, MotorHttpClient.computeMd5Hex(sampleBin).length)
    }

    @Test
    fun `MotorWebSocketClient HMAC-SHA256 challenge auth verifies without sending plaintext serial`() = runBlocking {
        // Known HMAC-SHA256 vector (uppercase key normalization matches firmware)
        val hmacUpper = MotorWebSocketClient.computeHmacSha256Hex("SRM7A9C4E12", "0123456789abcdef0123456789abcdef")
        val hmacLower = MotorWebSocketClient.computeHmacSha256Hex("srm7a9c4e12", "0123456789abcdef0123456789abcdef")
        assertEquals(64, hmacUpper.length)
        assertEquals(hmacUpper, hmacLower)

        val sentFrames = mutableListOf<String>()
        lateinit var capturedListener: WebSocketListener
        val fakeSocket = object : WebSocket {
            override fun request(): Request = Request.Builder().url("http://192.168.43.100:81/").build()
            override fun queueSize(): Long = 0L
            override fun send(text: String): Boolean {
                sentFrames.add(text)
                return true
            }
            override fun send(bytes: ByteString): Boolean = true
            override fun close(code: Int, reason: String?): Boolean = true
            override fun cancel() {}
        }

        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val wsClient = MotorWebSocketClient(
                scope = testScope,
                socketOpener = { _, listener ->
                    capturedListener = listener
                    fakeSocket
                }
            )
            val connectedDeferred = kotlinx.coroutines.CompletableDeferred<WsModuleEvent.Connected>()
            val collector = launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                val ev = wsClient.events.first { it is WsModuleEvent.Connected } as WsModuleEvent.Connected
                connectedDeferred.complete(ev)
            }

            wsClient.connect(ip = "192.168.43.100", wsPort = 81, serialNumber = "SRM7A9C4E12")
            val dummyResponse = Response.Builder()
                .request(fakeSocket.request())
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(101)
                .message("Switching Protocols")
                .build()
            capturedListener.onOpen(fakeSocket, dummyResponse)

            // Firmware v5.4 pushes a random challenge nonce immediately upon WS connect
            val nonce = "0123456789abcdef0123456789abcdef"
            capturedListener.onMessage(
                fakeSocket,
                """{"type":"challenge","alg":"hmac-sha256","nonce":"$nonce"}"""
            )

            assertEquals(1, sentFrames.size)
            assertEquals("auth:$hmacUpper", sentFrames.first())
            assertFalse(sentFrames.first().contains("SRM7A9C4E12"))

            // Firmware verifies HMAC and replies with status push
            capturedListener.onMessage(
                fakeSocket,
                """{"type":"status","wsAck":true,"device":"Sarama_SmartKey","code":"00010","alert":false,"kontak":false,"engineOn":false,"modeAman":false,"remot":true,"autoStart":false,"silent":false,"rssi":-55,"rssiThreshold":-65}"""
            )

            val connected = withTimeout(2_000L) { connectedDeferred.await() }
            assertEquals("192.168.43.100", connected.ip)
            collector.cancel()

            // Subsequent commands must NOT include plaintext serial prefix
            val cmdJob = launch {
                wsClient.sendCommandAndAwaitStatus(
                    ip = "192.168.43.100",
                    wsPort = 81,
                    serialNumber = "SRM7A9C4E12",
                    encodedCommand = "s1on",
                    timeoutMs = 1_500L
                )
            }
            // Wait briefly for command frame to be sent
            var waits = 0
            while (sentFrames.size < 2 && waits++ < 50) {
                kotlinx.coroutines.delay(10L)
            }
            assertEquals(2, sentFrames.size)
            assertEquals("s1on|1", sentFrames[1])
            assertFalse(sentFrames[1].contains("SRM7A9C4E12"))

            capturedListener.onMessage(
                fakeSocket,
                """{"type":"status","wsAck":true,"device":"Sarama_SmartKey","code":"10010","ackId":"1"}"""
            )
            cmdJob.join()
            wsClient.disconnect()
        } finally {
            testScope.cancel()
        }
    }

    @Test
    fun `MenuLayoutStyle supports Classic plus 3 new layouts and maps 4-tab vs 5-tab destinations`() {
        assertEquals(4, com.sarama.motor.data.MenuLayoutStyle.entries.size)
        assertEquals(com.sarama.motor.data.MenuLayoutStyle.CLASSIC, com.sarama.motor.data.MenuLayoutStyle.fromStored(null))
        assertEquals(com.sarama.motor.data.MenuLayoutStyle.CLASSIC, com.sarama.motor.data.MenuLayoutStyle.fromStored("UNKNOWN"))
        assertEquals(com.sarama.motor.data.MenuLayoutStyle.MODERN_COMPACT, com.sarama.motor.data.MenuLayoutStyle.fromStored("MODERN_COMPACT"))
        assertEquals(com.sarama.motor.data.MenuLayoutStyle.SPORT_HUD, com.sarama.motor.data.MenuLayoutStyle.fromStored("SPORT_HUD"))
        assertEquals(com.sarama.motor.data.MenuLayoutStyle.MINIMAL_ZEN, com.sarama.motor.data.MenuLayoutStyle.fromStored("MINIMAL_ZEN"))

        assertEquals(5, com.sarama.motor.ui.navigation.destinationsForMenuLayout(com.sarama.motor.data.MenuLayoutStyle.CLASSIC).size)
        assertEquals(4, com.sarama.motor.ui.navigation.destinationsForMenuLayout(com.sarama.motor.data.MenuLayoutStyle.MODERN_COMPACT).size)
        assertEquals(4, com.sarama.motor.ui.navigation.destinationsForMenuLayout(com.sarama.motor.data.MenuLayoutStyle.SPORT_HUD).size)
        assertEquals(4, com.sarama.motor.ui.navigation.destinationsForMenuLayout(com.sarama.motor.data.MenuLayoutStyle.MINIMAL_ZEN).size)
    }
}

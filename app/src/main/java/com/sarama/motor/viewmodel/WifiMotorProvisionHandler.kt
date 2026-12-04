package com.sarama.motor.viewmodel

import androidx.lifecycle.viewModelScope
import com.sarama.motor.data.WifiMotorRepository
import com.sarama.motor.network.ProvisionResult
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun WifiMotorViewModel.performDetectSetupApModule() {
    val current = transientState.value.hotspotProvisionState
    if (current.isCheckingSetupAp || current.isSubmitting) return

    viewModelScope.launch {
        transientState.update {
            it.copy(
                hotspotProvisionState = it.hotspotProvisionState.copy(
                    isCheckingSetupAp = true,
                    statusMessage = "Mencari perangkat motor...",
                    isError = false,
                    completedProvision = false
                )
            )
        }
        val res = repository.fetchSetupApInfo(WifiMotorRepository.DEFAULT_SETUP_AP_IP, 80)
        res.fold(
            onSuccess = { info ->
                val detectedSn = info.deviceSerial.trim()
                val snDisplay = when {
                    detectedSn.length >= 6 -> " • Kode Perangkat: $detectedSn (Otomatis Terisi)"
                    info.serialHint.isNotBlank() -> " • Kode: ${info.serialHint}"
                    else -> ""
                }
                val msg = if (info.setupMode) {
                    "Perangkat ditemukan (${info.apSsid.ifBlank { "Mode Pemasangan" }}$snDisplay)"
                } else {
                    "Perangkat merespons di mode normal$snDisplay"
                }
                if (detectedSn.length >= 6 && uiState.value.settings.deviceSerial.isBlank()) {
                    repository.updateDeviceSerial(detectedSn)
                }
                transientState.update {
                    it.copy(
                        hotspotProvisionState = HotspotProvisionUiState(
                            isCheckingSetupAp = false,
                            setupApDetected = true,
                            detectedApInfo = info,
                            statusMessage = msg,
                            isError = false,
                            completedProvision = false
                        )
                    )
                }
            },
            onFailure = { err ->
                transientState.update {
                    it.copy(
                        hotspotProvisionState = it.hotspotProvisionState.copy(
                            isCheckingSetupAp = false,
                            setupApDetected = false,
                            detectedApInfo = null,
                            statusMessage = err.message
                                ?: "Perangkat belum ditemukan. Pastikan WiFi HP tersambung ke SmartKey_Setup_XXXX.",
                            isError = true,
                            completedProvision = false
                        )
                    )
                }
            }
        )
    }
}

internal fun WifiMotorViewModel.performProvisionModuleHotspot(
    serialNumber: String,
    ssid: String,
    password: String
) {
    val current = transientState.value.hotspotProvisionState
    if (current.isSubmitting) return

    val cleanSerial = serialNumber.trim()
    val cleanSsid = ssid.trim()
    val cleanPass = password.replace("\r", "").replace("\n", "")

    if (cleanSerial.length < 6) {
        transientState.update {
            it.copy(
                hotspotProvisionState = it.hotspotProvisionState.copy(
                    statusMessage = "Kode Perangkat wajib diisi minimal 6 karakter.",
                    isError = true,
                    completedProvision = false
                )
            )
        }
        return
    }
    if (cleanSsid.isEmpty() || cleanSsid.toByteArray(Charsets.UTF_8).size > 32) {
        transientState.update {
            it.copy(
                hotspotProvisionState = it.hotspotProvisionState.copy(
                    statusMessage = "Nama Hotspot HP wajib diisi (maksimal 32 karakter).",
                    isError = true,
                    completedProvision = false
                )
            )
        }
        return
    }
    val passLen = cleanPass.toByteArray(Charsets.UTF_8).size
    if (passLen in 1..7 || passLen > 63) {
        transientState.update {
            it.copy(
                hotspotProvisionState = it.hotspotProvisionState.copy(
                    statusMessage = "Sandi Hotspot minimal 8 karakter (atau kosongkan jika Hotspot tanpa sandi).",
                    isError = true,
                    completedProvision = false
                )
            )
        }
        return
    }

    viewModelScope.launch {
        transientState.update {
            it.copy(
                hotspotProvisionState = it.hotspotProvisionState.copy(
                    isSubmitting = true,
                    statusMessage = "Mengirim pengaturan Hotspot ke perangkat...",
                    isError = false,
                    completedProvision = false
                )
            )
        }
        val targetIp = current.detectedApInfo?.apIp?.takeIf { it.isNotBlank() }
            ?: WifiMotorRepository.DEFAULT_SETUP_AP_IP
        val authSerial = current.detectedApInfo?.deviceSerial?.trim()
            ?.takeIf { it.length >= 6 }
            ?: cleanSerial
        val result = repository.provisionModuleWifi(
            ip = targetIp,
            port = 80,
            serialNumber = cleanSerial,
            ssid = cleanSsid,
            password = cleanPass,
            authSerial = authSerial
        )
        when (result) {
            is ProvisionResult.Success -> {
                repository.updateDeviceSerial(cleanSerial)
                repository.updateFirstRunSetupCompleted(true)
                repository.updateAutoIpMode(true)
                transientState.update {
                    it.copy(
                        hotspotProvisionState = HotspotProvisionUiState(
                            isSubmitting = false,
                            setupApDetected = false,
                            detectedApInfo = null,
                            statusMessage = result.message,
                            isError = false,
                            completedProvision = true
                        )
                    )
                }
                emitCommandFeedback(
                    message = "Hotspot tersimpan. Nyalakan Hotspot HP lalu ketuk Cari Motor.",
                    isError = false
                )
            }
            is ProvisionResult.Failure -> {
                transientState.update {
                    it.copy(
                        hotspotProvisionState = it.hotspotProvisionState.copy(
                            isSubmitting = false,
                            statusMessage = result.message,
                            isError = true,
                            completedProvision = false
                        )
                    )
                }
            }
        }
    }
}

internal fun WifiMotorViewModel.performClearHotspotProvisionMessage() {
    transientState.update {
        it.copy(
            hotspotProvisionState = it.hotspotProvisionState.copy(
                statusMessage = null,
                isError = false,
                completedProvision = false
            )
        )
    }
}

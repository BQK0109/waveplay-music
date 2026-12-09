package com.waveplay.music.service

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EqPreset(
    val id: String,
    val labelVi: String,
    val labelEn: String,
    val bandsDb: List<Int>, // 5 bands in dB (-10..+10)
    val bassStrength: Int   // 0..1000
)

data class EqState(
    val enabled: Boolean = true,
    val activePresetId: String = "normal",
    val bandsDb: List<Int> = listOf(0, 0, 0, 0, 0),
    val bassStrength: Int = 0
)

object AudioEffectsManager {

    val PRESETS = listOf(
        EqPreset("normal", "Bình thường", "Normal", listOf(0, 0, 0, 0, 0), 0),
        EqPreset("chill", "Lo-fi / Chill", "Lo-fi / Chill", listOf(3, 2, -1, 1, -2), 350),
        EqPreset("bass", "Tăng Bass", "Bass Boost", listOf(7, 4, 0, 1, 2), 800),
        EqPreset("acoustic", "Acoustic", "Acoustic", listOf(2, 1, 2, 3, 2), 200),
        EqPreset("pop", "Pop", "Pop", listOf(2, 3, 1, 2, 3), 300),
        EqPreset("podcast", "Podcast / Vocal", "Podcast / Vocal", listOf(-2, 1, 5, 4, 1), 0)
    )

    val BAND_LABELS = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

    private val _state = MutableStateFlow(EqState())
    val state: StateFlow<EqState> = _state.asStateFlow()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var currentSessionId: Int = 0

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        release()
        currentSessionId = audioSessionId

        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = _state.value.enabled
            }
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = _state.value.enabled && _state.value.bassStrength > 0
            }
        }
        applyCurrentSettings()
    }

    fun setEnabled(enabled: Boolean) {
        _state.update { it.copy(enabled = enabled) }
        applyCurrentSettings()
    }

    fun applyPreset(presetId: String) {
        val preset = PRESETS.firstOrNull { it.id == presetId } ?: return
        _state.update {
            it.copy(
                enabled = true,
                activePresetId = preset.id,
                bandsDb = preset.bandsDb,
                bassStrength = preset.bassStrength
            )
        }
        applyCurrentSettings()
    }

    fun setBandLevel(bandIndex: Int, levelDb: Int) {
        if (bandIndex !in 0..4) return
        val clamped = levelDb.coerceIn(-10, 10)
        _state.update { current ->
            val updated = current.bandsDb.toMutableList()
            updated[bandIndex] = clamped
            current.copy(
                enabled = true,
                activePresetId = "custom",
                bandsDb = updated
            )
        }
        applyCurrentSettings()
    }

    fun setBassStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.update {
            it.copy(
                enabled = true,
                activePresetId = "custom",
                bassStrength = clamped
            )
        }
        applyCurrentSettings()
    }

    private fun applyCurrentSettings() {
        val current = _state.value
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = current.enabled
                val numBands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range[0].toInt()
                val maxLevel = range[1].toInt()
                for (i in 0 until minOf(numBands, current.bandsDb.size)) {
                    val millibels = (current.bandsDb[i] * 100).coerceIn(minLevel, maxLevel)
                    eq.setBandLevel(i.toShort(), millibels.toShort())
                }
            }
        }
        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = current.enabled && current.bassStrength > 0
                if (bb.strengthSupported) {
                    bb.setStrength(current.bassStrength.toShort())
                }
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        currentSessionId = 0
    }
}

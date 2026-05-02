package com.sonicai.app.data.model

/**
 * Equalizer preset enum with predefined band values.
 * Each band level is in milliBels relative to center (0 = flat).
 * Bands: [60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz]
 */
enum class EqPreset(
    val displayName: String,
    val bandLevels: IntArray,  // millibels, e.g. 600 = +6dB
    val bassBoostStrength: Short = 0,  // 0-1000
    val virtualizerStrength: Short = 0  // 0-1000
) {
    FLAT(
        displayName = "Flat",
        bandLevels = intArrayOf(0, 0, 0, 0, 0)
    ),
    BASS_BOOST(
        displayName = "Bass Boost",
        bandLevels = intArrayOf(700, 500, 0, -200, -300),
        bassBoostStrength = 600
    ),
    PARTY(
        displayName = "Party",
        bandLevels = intArrayOf(500, 300, 0, 300, 500),
        virtualizerStrength = 700
    ),
    GAMING(
        displayName = "Gaming",
        bandLevels = intArrayOf(400, 0, 0, 400, 600),
        bassBoostStrength = 300,
        virtualizerStrength = 500
    ),
    MOVIE(
        displayName = "Movie",
        bandLevels = intArrayOf(300, 200, 0, 300, 500),
        virtualizerStrength = 800
    ),
    VOCAL(
        displayName = "Vocal",
        bandLevels = intArrayOf(-300, -100, 400, 300, -100)
    ),
    CUSTOM(
        displayName = "Custom",
        bandLevels = intArrayOf(0, 0, 0, 0, 0)
    );

    companion object {
        /** Returns preset by display name or CUSTOM */
        fun fromName(name: String) = values().find { it.displayName == name } ?: CUSTOM
    }
}

/**
 * State model for the equalizer, holding all current band values and effect strengths.
 */
data class EqualizerState(
    val bandLevels: IntArray = IntArray(5) { 0 },  // millibels
    val preset: EqPreset = EqPreset.FLAT,
    val bassBoostStrength: Short = 0,
    val virtualizerStrength: Short = 0,
    val loudnessGain: Int = 0,  // millibels
    val isEnabled: Boolean = true
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EqualizerState) return false
        return bandLevels.contentEquals(other.bandLevels) &&
                preset == other.preset &&
                bassBoostStrength == other.bassBoostStrength &&
                virtualizerStrength == other.virtualizerStrength &&
                loudnessGain == other.loudnessGain &&
                isEnabled == other.isEnabled
    }

    override fun hashCode(): Int {
        var result = bandLevels.contentHashCode()
        result = 31 * result + preset.hashCode()
        result = 31 * result + bassBoostStrength
        result = 31 * result + virtualizerStrength
        result = 31 * result + loudnessGain
        result = 31 * result + isEnabled.hashCode()
        return result
    }
}

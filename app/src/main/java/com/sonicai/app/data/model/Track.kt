package com.sonicai.app.data.model

import android.net.Uri

/**
 * Represents a music track from the device's local storage.
 *
 * @param id        MediaStore ID
 * @param title     Song title
 * @param artist    Artist name
 * @param album     Album name
 * @param duration  Duration in milliseconds
 * @param uri       Content URI for playback
 * @param albumArtUri Content URI for album artwork (may be null)
 * @param size      File size in bytes
 */
data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,          // milliseconds
    val uri: Uri,
    val albumArtUri: Uri? = null,
    val size: Long = 0L
) {
    /** Formatted duration as MM:SS */
    val durationFormatted: String get() {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }

    /** Short display title, truncated for cards */
    val shortTitle: String get() = if (title.length > 25) title.take(22) + "..." else title
}

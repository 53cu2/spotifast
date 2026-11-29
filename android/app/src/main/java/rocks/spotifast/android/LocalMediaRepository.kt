package rocks.spotifast.android

import android.content.ContentResolver
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
) {
    val mediaItem: MediaItem
        get() = MediaItem.Builder()
            .setUri(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI.buildUpon().appendPath(id.toString()).build())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .build(),
            )
            .build()
}

/** Reads only audio the user has explicitly allowed Spotifast to access. */
class LocalMediaRepository(private val resolver: ContentResolver) {
    fun tracks(): List<LocalTrack> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val order = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        return resolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            order,
        )?.use { cursor ->
            val id = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val title = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artist = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val album = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val duration = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        LocalTrack(
                            id = cursor.getLong(id),
                            title = cursor.getString(title).orEmpty().ifBlank { "Unknown title" },
                            artist = cursor.getString(artist).orEmpty().ifBlank { "Unknown artist" },
                            album = cursor.getString(album).orEmpty(),
                            durationMs = cursor.getLong(duration),
                        ),
                    )
                }
            }
        }.orEmpty()
    }
}

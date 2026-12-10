package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ThumbnailExtractor {
    suspend fun readMediaDurationMs(context: Context, uri: Uri, isImage: Boolean): Long =
        withContext(Dispatchers.IO) {
            if (isImage) return@withContext 5000L
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                durStr?.toLongOrNull()?.coerceAtLeast(1000L) ?: 8000L
            } catch (_: Exception) {
                8000L
            } finally {
                runCatching { retriever.release() }
            }
        }

    suspend fun extractFilmstrip(
        context: Context,
        uriString: String,
        trimStartMs: Long,
        trimEndMs: Long,
        count: Int = 5
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, Uri.parse(uriString))
            val span = (trimEndMs - trimStartMs).coerceAtLeast(500L)
            (0 until count).mapNotNull { idx ->
                val tUs = (trimStartMs + (span * idx) / count.coerceAtLeast(1)) * 1000L
                retriever.getFrameAtTime(tUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                    val targetH = 96
                    val targetW = ((raw.width.toFloat() / raw.height.coerceAtLeast(1)) * targetH)
                        .toInt()
                        .coerceIn(64, 180)
                    Bitmap.createScaledBitmap(raw, targetW, targetH, true)
                }
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            runCatching { retriever.release() }
        }
    }
}

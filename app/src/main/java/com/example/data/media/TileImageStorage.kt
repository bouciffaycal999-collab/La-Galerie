package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class TileImageStorage(private val context: Context) {

    private val tilesDir: File
        get() = File(context.filesDir, "cropped_tiles").apply { if (!exists()) mkdirs() }

    private val albumsDir: File
        get() = File(context.filesDir, "model_albums").apply { if (!exists()) mkdirs() }

    suspend fun decodeUriToBitmap(uri: Uri, maxEdgePx: Int = 2048): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        decoder.isMutableRequired = true
                        val maxSide = maxOf(info.size.width, info.size.height)
                        if (maxSide > maxEdgePx) {
                            val scale = maxEdgePx.toFloat() / maxSide.toFloat()
                            decoder.setTargetSize(
                                (info.size.width * scale).toInt().coerceAtLeast(1),
                                (info.size.height * scale).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOpts)
                    }
                    var sampleSize = 1
                    val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                    while (maxDim / sampleSize > maxEdgePx) {
                        sampleSize *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    } ?: return@runCatching null

                    val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                        ExifInterface(stream).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    } ?: ExifInterface.ORIENTATION_NORMAL

                    rotateBitmapByExif(raw, orientation)
                }
            }.getOrNull()
        }

    suspend fun saveCroppedTilePng(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val file = File(tilesDir, "tile_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    }

    suspend fun saveAlbumPhotoFromUri(uri: Uri, maxEdgePx: Int = 2048): String? =
        withContext(Dispatchers.IO) {
            val decoded = decodeUriToBitmap(uri, maxEdgePx) ?: return@withContext null
            val file = File(albumsDir, "album_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            if (!decoded.isRecycled) decoded.recycle()
            file.absolutePath
        }

    suspend fun saveAlbumBitmap(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val file = File(albumsDir, "album_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    }

    suspend fun deleteImageIfOwned(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            val rootPath = context.filesDir.canonicalPath
            if (file.exists() && file.canonicalPath.startsWith(rootPath)) {
                file.delete()
            }
        }
    }

    private fun rotateBitmapByExif(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap && !bitmap.isRecycled) {
            bitmap.recycle()
        }
        return rotated
    }
}

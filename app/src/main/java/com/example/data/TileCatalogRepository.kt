package com.example.data

import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.data.local.TileAlbumPhotoEntity
import com.example.data.local.TileCatalogDao
import com.example.data.local.TileModelEntity
import com.example.data.local.TileModelWithAlbum
import com.example.data.media.TileImageStorage
import kotlinx.coroutines.flow.Flow

class TileCatalogRepository(
    private val dao: TileCatalogDao,
    private val imageStorage: TileImageStorage
) {
    val allAttributes: Flow<List<FilterAttributeEntity>> = dao.observeAllAttributes()

    val allTileModels: Flow<List<TileModelWithAlbum>> = dao.observeAllTileModelsWithAlbums()

    fun observeTileModel(modelId: Long): Flow<TileModelWithAlbum?> =
        dao.observeTileModelWithAlbum(modelId)

    suspend fun addAttribute(
        category: FilterCategory,
        rawName: String,
        colorHex: Long? = null
    ): Boolean {
        val cleaned = rawName.trim()
        if (cleaned.isBlank()) return false
        if (dao.countAttributeByName(category, cleaned) > 0) return false

        val parsedRatio = if (category == FilterCategory.DIMENSION) {
            parseDimensionPair(cleaned)
        } else null

        dao.insertAttribute(
            FilterAttributeEntity(
                category = category,
                name = cleaned,
                colorHex = if (category == FilterCategory.COLOR) colorHex else null,
                aspectWidth = parsedRatio?.first,
                aspectHeight = parsedRatio?.second
            )
        )
        return true
    }

    suspend fun deleteAttribute(id: Long) {
        dao.deleteAttributeById(id)
    }

    suspend fun createTileModel(
        name: String,
        dimension: String,
        color: String,
        factory: String,
        finition: String,
        croppedTilePath: String,
        aspectRatio: Float,
        zIndexOrder: Int,
        extraAlbumPaths: List<String> = emptyList()
    ): Long {
        val cleanName = name.trim().ifBlank { "Untitled Model" }
        val cleanDim = dimension.trim()
        val cleanColor = color.trim()
        val cleanFactory = factory.trim()
        val cleanFinition = finition.trim()

        // Ensure every specification entered for a model also appears dynamically in the filter list
        if (cleanDim.isNotEmpty()) addAttribute(FilterCategory.DIMENSION, cleanDim)
        if (cleanColor.isNotEmpty()) addAttribute(FilterCategory.COLOR, cleanColor)
        if (cleanFactory.isNotEmpty()) addAttribute(FilterCategory.FACTORY, cleanFactory)
        if (cleanFinition.isNotEmpty()) addAttribute(FilterCategory.FINITION, cleanFinition)

        val modelId = dao.insertTileModel(
            TileModelEntity(
                name = cleanName,
                dimension = cleanDim,
                color = cleanColor,
                factory = cleanFactory,
                finition = cleanFinition,
                croppedTilePath = croppedTilePath,
                aspectRatio = aspectRatio,
                zIndexOrder = zIndexOrder
            )
        )

        // First album photo is the exact cropped tile sample itself
        dao.insertAlbumPhoto(
            TileAlbumPhotoEntity(
                tileModelId = modelId,
                imagePath = croppedTilePath,
                caption = "Original Sample",
                isCroppedSample = true,
                zIndexOrder = zIndexOrder,
                sortOrder = 0
            )
        )

        extraAlbumPaths.forEachIndexed { index, path ->
            dao.insertAlbumPhoto(
                TileAlbumPhotoEntity(
                    tileModelId = modelId,
                    imagePath = path,
                    caption = "View ${index + 2}",
                    isCroppedSample = false,
                    zIndexOrder = zIndexOrder,
                    sortOrder = index + 1
                )
            )
        }
        return modelId
    }

    suspend fun addPhotosToAlbum(modelId: Long, imagePaths: List<String>, isCropped: Boolean = false) {
        val existing = dao.getAlbumPhotosForModel(modelId)
        var order = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        imagePaths.forEach { path ->
            dao.insertAlbumPhoto(
                TileAlbumPhotoEntity(
                    tileModelId = modelId,
                    imagePath = path,
                    caption = if (isCropped) "Cropped Sample" else "Showroom View",
                    isCroppedSample = isCropped,
                    sortOrder = order++
                )
            )
        }
    }

    suspend fun deleteAlbumPhoto(photo: TileAlbumPhotoEntity) {
        dao.deleteAlbumPhotoById(photo.id)
        if (!photo.isCroppedSample) {
            imageStorage.deleteImageIfOwned(photo.imagePath)
        }
    }

    suspend fun updateTileZIndex(modelId: Long, newZIndex: Int) {
        dao.updateTileZIndex(modelId, newZIndex)
    }

    suspend fun deleteTileModel(item: TileModelWithAlbum) {
        dao.deleteTileModelById(item.model.id)
        imageStorage.deleteImageIfOwned(item.model.croppedTilePath)
        item.albumPhotos.forEach { photo ->
            imageStorage.deleteImageIfOwned(photo.imagePath)
        }
    }

    companion object {
        private val DIMENSION_REGEX = Regex("""(\d+(?:[.,]\d+)?)\s*[x×*]\s*(\d+(?:[.,]\d+)?)""", RegexOption.IGNORE_CASE)

        fun parseDimensionPair(text: String): Pair<Float, Float>? {
            val match = DIMENSION_REGEX.find(text) ?: return null
            val w = match.groupValues[1].replace(',', '.').toFloatOrNull() ?: return null
            val h = match.groupValues[2].replace(',', '.').toFloatOrNull() ?: return null
            if (w <= 0f || h <= 0f) return null
            return w to h
        }

        fun parseAspectRatio(text: String): Float? {
            val (w, h) = parseDimensionPair(text) ?: return null
            return (w / h).coerceIn(0.15f, 6.0f)
        }
    }
}

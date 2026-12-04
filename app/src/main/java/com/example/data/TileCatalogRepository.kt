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
        colorHex: Long?,
        factory: String,
        finitions: List<String>,
        croppedTilePath: String,
        aspectRatio: Float,
        zIndexOrder: Int,
        extraAlbumPaths: List<String> = emptyList()
    ): Long {
        val cleanDim = dimension.trim()
        val cleanColor = color.trim()
        val cleanFactory = factory.trim()
        val cleanFinitions = finitions.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(3)
        val joinedFinition = cleanFinitions.joinToString(" • ")

        val cleanName = name.trim().ifBlank {
            listOf(cleanFactory, cleanDim, cleanColor).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Tile Model" }
        }

        // Auto-sync every specification entered in the wizard so it appears immediately in future proposals & gallery filters
        if (cleanDim.isNotEmpty()) addAttribute(FilterCategory.DIMENSION, cleanDim)
        if (cleanColor.isNotEmpty()) addAttribute(FilterCategory.COLOR, cleanColor, colorHex)
        if (cleanFactory.isNotEmpty()) addAttribute(FilterCategory.FACTORY, cleanFactory)
        cleanFinitions.forEach { fin ->
            addAttribute(FilterCategory.FINITION, fin)
        }

        val modelId = dao.insertTileModel(
            TileModelEntity(
                name = cleanName,
                dimension = cleanDim,
                color = cleanColor,
                factory = cleanFactory,
                finition = joinedFinition,
                finitions = cleanFinitions,
                croppedTilePath = croppedTilePath,
                aspectRatio = aspectRatio,
                zIndexOrder = zIndexOrder
            )
        )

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
                    caption = if (isCropped) "Cropped Sample" else "Product Photo",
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

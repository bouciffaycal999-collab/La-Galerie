package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TileCatalogRepository
import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.data.local.TileAlbumPhotoEntity
import com.example.data.local.TileModelWithAlbum
import com.example.data.media.NormalizedCornerQuad
import com.example.data.media.OverlapCorner
import com.example.data.media.TileImageStorage
import com.example.data.media.TilePerspectiveCropper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FilterSelection(
    val activeCategory: FilterCategory = FilterCategory.DIMENSION,
    val selectedDimension: String? = null,
    val selectedColor: String? = null,
    val selectedFactory: String? = null,
    val selectedFinition: String? = null
) {
    fun selectedValueFor(category: FilterCategory): String? = when (category) {
        FilterCategory.DIMENSION -> selectedDimension
        FilterCategory.COLOR -> selectedColor
        FilterCategory.FACTORY -> selectedFactory
        FilterCategory.FINITION -> selectedFinition
    }

    val hasAnyFilter: Boolean
        get() = selectedDimension != null ||
            selectedColor != null ||
            selectedFactory != null ||
            selectedFinition != null
}

data class VisualizerLayer(
    val instanceId: Long,
    val tileModel: TileModelWithAlbum,
    val zIndex: Int,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1f
)

data class CropSessionState(
    val sourceBitmap: Bitmap? = null,
    val croppedPreview: Bitmap? = null,
    val quad: NormalizedCornerQuad = NormalizedCornerQuad(),
    val occludedCorner: OverlapCorner = OverlapCorner.NONE,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

class TileShowroomViewModel(
    private val repository: TileCatalogRepository,
    private val imageStorage: TileImageStorage
) : ViewModel() {

    private val _filterSelection = MutableStateFlow(FilterSelection())
    val filterSelection: StateFlow<FilterSelection> = _filterSelection.asStateFlow()

    private val _isPresentationMode = MutableStateFlow(false)
    val isPresentationMode: StateFlow<Boolean> = _isPresentationMode.asStateFlow()

    val attributes: StateFlow<List<FilterAttributeEntity>> = repository.allAttributes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTileModels: StateFlow<List<TileModelWithAlbum>> = repository.allTileModels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTileModels: StateFlow<List<TileModelWithAlbum>> = combine(
        allTileModels,
        _filterSelection
    ) { models, filter ->
        models.filter { item ->
            val m = item.model
            (filter.selectedDimension == null || m.dimension.equals(filter.selectedDimension, ignoreCase = true)) &&
                (filter.selectedColor == null || m.color.equals(filter.selectedColor, ignoreCase = true)) &&
                (filter.selectedFactory == null || m.factory.equals(filter.selectedFactory, ignoreCase = true)) &&
                (filter.selectedFinition == null || m.finition.equals(filter.selectedFinition, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _cropSession = MutableStateFlow(CropSessionState())
    val cropSession: StateFlow<CropSessionState> = _cropSession.asStateFlow()

    private val _visualizerLayers = MutableStateFlow<List<VisualizerLayer>>(emptyList())
    val visualizerLayers: StateFlow<List<VisualizerLayer>> = _visualizerLayers.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<Long?>(null)
    val selectedLayerId: StateFlow<Long?> = _selectedLayerId.asStateFlow()

    private val _soloActiveTile = MutableStateFlow(true)
    val soloActiveTile: StateFlow<Boolean> = _soloActiveTile.asStateFlow()

    private var nextLayerInstanceId = 1L

    fun observeTileModel(modelId: Long) = repository.observeTileModel(modelId)

    fun setPresentationMode(enabled: Boolean) {
        _isPresentationMode.value = enabled
    }

    fun selectFilterCategory(category: FilterCategory) {
        _filterSelection.update { it.copy(activeCategory = category) }
    }

    fun toggleFilterValue(category: FilterCategory, value: String) {
        _filterSelection.update { current ->
            when (category) {
                FilterCategory.DIMENSION -> current.copy(
                    selectedDimension = if (current.selectedDimension == value) null else value
                )
                FilterCategory.COLOR -> current.copy(
                    selectedColor = if (current.selectedColor == value) null else value
                )
                FilterCategory.FACTORY -> current.copy(
                    selectedFactory = if (current.selectedFactory == value) null else value
                )
                FilterCategory.FINITION -> current.copy(
                    selectedFinition = if (current.selectedFinition == value) null else value
                )
            }
        }
    }

    fun clearAllFilters() {
        _filterSelection.update {
            it.copy(
                selectedDimension = null,
                selectedColor = null,
                selectedFactory = null,
                selectedFinition = null
            )
        }
    }

    fun addStockAttribute(category: FilterCategory, name: String, colorHex: Long? = null) {
        viewModelScope.launch {
            repository.addAttribute(category, name, colorHex)
        }
    }

    fun deleteStockAttribute(id: Long) {
        viewModelScope.launch {
            repository.deleteAttribute(id)
        }
    }

    fun loadSourcePhotoForCrop(uri: Uri) {
        viewModelScope.launch {
            _cropSession.update { it.copy(isProcessing = true, errorMessage = null) }
            val bitmap = imageStorage.decodeUriToBitmap(uri, maxEdgePx = 2048)
            if (bitmap == null) {
                _cropSession.update {
                    it.copy(isProcessing = false, errorMessage = "Unable to decode selected photo.")
                }
            } else {
                _cropSession.value = CropSessionState(
                    sourceBitmap = bitmap,
                    croppedPreview = null,
                    quad = NormalizedCornerQuad(),
                    occludedCorner = OverlapCorner.NONE,
                    isProcessing = false
                )
            }
        }
    }

    fun updateCropQuad(quad: NormalizedCornerQuad) {
        _cropSession.update { it.copy(quad = quad, croppedPreview = null) }
    }

    fun resetCropQuad() {
        _cropSession.update {
            it.copy(
                quad = NormalizedCornerQuad(
                    topLeft = 0.08f to 0.08f,
                    topRight = 0.92f to 0.08f,
                    bottomRight = 0.92f to 0.92f,
                    bottomLeft = 0.08f to 0.92f
                ),
                occludedCorner = OverlapCorner.NONE,
                croppedPreview = null
            )
        }
    }

    fun setOccludedCorner(corner: OverlapCorner) {
        _cropSession.update { it.copy(occludedCorner = corner, croppedPreview = null) }
    }

    fun generateCroppedPreview(dimensionLabel: String) {
        val session = _cropSession.value
        val source = session.sourceBitmap ?: return
        viewModelScope.launch {
            _cropSession.update { it.copy(isProcessing = true) }
            val targetRatio = TileCatalogRepository.parseAspectRatio(dimensionLabel)
            val warped = withContext(Dispatchers.Default) {
                TilePerspectiveCropper.warpTileQuad(
                    source = source,
                    quad = session.quad,
                    targetAspectRatio = targetRatio,
                    occludedCorner = session.occludedCorner
                )
            }
            _cropSession.update { it.copy(croppedPreview = warped, isProcessing = false) }
        }
    }

    fun clearCropPreview() {
        _cropSession.update { it.copy(croppedPreview = null) }
    }

    fun clearCropSession() {
        _cropSession.value = CropSessionState()
    }

    fun saveCroppedTileModel(
        name: String,
        dimension: String,
        color: String,
        factory: String,
        finition: String,
        zIndexOrder: Int,
        extraAlbumUris: List<Uri>,
        onSaved: (Long) -> Unit
    ) {
        val session = _cropSession.value
        val source = session.sourceBitmap ?: return
        viewModelScope.launch {
            _cropSession.update { it.copy(isProcessing = true) }
            val targetRatio = TileCatalogRepository.parseAspectRatio(dimension)
            val finalBitmap = session.croppedPreview ?: withContext(Dispatchers.Default) {
                TilePerspectiveCropper.warpTileQuad(
                    source = source,
                    quad = session.quad,
                    targetAspectRatio = targetRatio,
                    occludedCorner = session.occludedCorner
                )
            }
            val tilePath = imageStorage.saveCroppedTilePng(finalBitmap)
            val extraPaths = extraAlbumUris.mapNotNull { uri ->
                imageStorage.saveAlbumPhotoFromUri(uri)
            }
            val computedAspect = finalBitmap.width.toFloat() / finalBitmap.height.toFloat().coerceAtLeast(1f)
            val modelId = repository.createTileModel(
                name = name,
                dimension = dimension,
                color = color,
                factory = factory,
                finition = finition,
                croppedTilePath = tilePath,
                aspectRatio = targetRatio ?: computedAspect,
                zIndexOrder = zIndexOrder,
                extraAlbumPaths = extraPaths
            )
            _cropSession.value = CropSessionState()
            onSaved(modelId)
        }
    }

    fun cropAndAppendToModelAlbum(modelId: Long, dimensionLabel: String, onComplete: () -> Unit) {
        val session = _cropSession.value
        val source = session.sourceBitmap ?: return
        viewModelScope.launch {
            _cropSession.update { it.copy(isProcessing = true) }
            val targetRatio = TileCatalogRepository.parseAspectRatio(dimensionLabel)
            val warped = session.croppedPreview ?: withContext(Dispatchers.Default) {
                TilePerspectiveCropper.warpTileQuad(
                    source = source,
                    quad = session.quad,
                    targetAspectRatio = targetRatio,
                    occludedCorner = session.occludedCorner
                )
            }
            val savedPath = imageStorage.saveAlbumBitmap(warped)
            repository.addPhotosToAlbum(modelId, listOf(savedPath), isCropped = true)
            _cropSession.value = CropSessionState()
            onComplete()
        }
    }

    fun addRawPhotosToModelAlbum(modelId: Long, uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val savedPaths = uris.mapNotNull { imageStorage.saveAlbumPhotoFromUri(it) }
            if (savedPaths.isNotEmpty()) {
                repository.addPhotosToAlbum(modelId, savedPaths, isCropped = false)
            }
        }
    }

    fun deleteAlbumPhoto(photo: TileAlbumPhotoEntity) {
        viewModelScope.launch {
            repository.deleteAlbumPhoto(photo)
        }
    }

    fun deleteTileModel(item: TileModelWithAlbum) {
        viewModelScope.launch {
            repository.deleteTileModel(item)
            _visualizerLayers.update { list -> list.filterNot { it.tileModel.model.id == item.model.id } }
        }
    }

    // --- 3D Visualizer & Z-Index Layer Hierarchy ---

    fun openTileInVisualizer(item: TileModelWithAlbum) {
        val id = nextLayerInstanceId++
        _visualizerLayers.value = listOf(
            VisualizerLayer(
                instanceId = id,
                tileModel = item,
                zIndex = item.model.zIndexOrder.coerceAtLeast(1),
                offsetX = 0f,
                offsetY = 0f,
                scale = 1f
            )
        )
        _selectedLayerId.value = id
        _soloActiveTile.value = true
    }

    fun addOverlayLayerToVisualizer(item: TileModelWithAlbum) {
        val current = _visualizerLayers.value
        val topZ = (current.maxOfOrNull { it.zIndex } ?: 0) + 1
        val id = nextLayerInstanceId++
        val offsetStep = (current.size % 4) * 32f
        val newLayer = VisualizerLayer(
            instanceId = id,
            tileModel = item,
            zIndex = topZ,
            offsetX = offsetStep,
            offsetY = offsetStep,
            scale = 0.85f
        )
        _visualizerLayers.value = current + newLayer
        _selectedLayerId.value = id
        _soloActiveTile.value = false
    }

    fun selectVisualizerLayer(instanceId: Long) {
        _selectedLayerId.value = instanceId
    }

    fun setSoloActiveTile(solo: Boolean) {
        _soloActiveTile.value = solo
    }

    fun moveLayerZIndex(instanceId: Long, delta: Int) {
        _visualizerLayers.update { layers ->
            val sorted = layers.sortedBy { it.zIndex }.toMutableList()
            val idx = sorted.indexOfFirst { it.instanceId == instanceId }
            if (idx == -1) return@update layers
            val targetIdx = (idx + delta).coerceIn(0, sorted.lastIndex)
            if (idx == targetIdx) return@update layers
            val item = sorted.removeAt(idx)
            sorted.add(targetIdx, item)
            sorted.mapIndexed { newZ, layer -> layer.copy(zIndex = newZ + 1) }
        }
    }

    fun bringLayerToFront(instanceId: Long) {
        _visualizerLayers.update { layers ->
            val maxZ = layers.maxOfOrNull { it.zIndex } ?: 1
            layers.map {
                if (it.instanceId == instanceId) it.copy(zIndex = maxZ + 1) else it
            }.sortedBy { it.zIndex }.mapIndexed { i, l -> l.copy(zIndex = i + 1) }
        }
    }

    fun dragLayer(instanceId: Long, dx: Float, dy: Float) {
        _visualizerLayers.update { layers ->
            layers.map {
                if (it.instanceId == instanceId) {
                    it.copy(
                        offsetX = (it.offsetX + dx).coerceIn(-400f, 400f),
                        offsetY = (it.offsetY + dy).coerceIn(-500f, 500f)
                    )
                } else it
            }
        }
    }

    fun scaleLayer(instanceId: Long, scale: Float) {
        _visualizerLayers.update { layers ->
            layers.map {
                if (it.instanceId == instanceId) {
                    it.copy(scale = scale.coerceIn(0.35f, 1.8f))
                } else it
            }
        }
    }

    fun removeVisualizerLayer(instanceId: Long) {
        _visualizerLayers.update { layers ->
            val remaining = layers.filterNot { it.instanceId == instanceId }
            if (_selectedLayerId.value == instanceId) {
                _selectedLayerId.value = remaining.maxByOrNull { it.zIndex }?.instanceId
            }
            remaining
        }
    }

    class Factory(
        private val repository: TileCatalogRepository,
        private val imageStorage: TileImageStorage
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TileShowroomViewModel(repository, imageStorage) as T
        }
    }
}

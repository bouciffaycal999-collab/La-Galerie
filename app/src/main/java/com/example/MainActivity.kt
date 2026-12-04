package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TileCatalogRepository
import com.example.data.local.TileAtelierDatabase
import com.example.data.media.TileImageStorage
import com.example.ui.TileShowroomViewModel
import com.example.ui.cropper.TileCropperScreen
import com.example.ui.gallery.ModelAlbumVisualizerScreen
import com.example.ui.gallery.ShowroomGalleryScreen
import com.example.ui.stock.AddTileWizardScreen
import com.example.ui.stock.StockManagerScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StoneGray
import com.example.ui.theme.TileAtelierTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.visualizer.ZIndexVisualizerScreen

private enum class MainTab {
    GALLERY,
    VISUALIZER,
    STOCK
}

private sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object AddTileWizard : ActiveOverlay
    data class ModelAlbum(val modelId: Long) : ActiveOverlay
    data class CropForWizard(val dimensionHint: String) : ActiveOverlay
    data class CropForAlbum(val modelId: Long, val dimensionHint: String) : ActiveOverlay
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TileAtelierTheme {
                TileAtelierApp()
            }
        }
    }
}

@Composable
fun TileAtelierApp() {
    val context = LocalContext.current.applicationContext
    val viewModel: TileShowroomViewModel = viewModel(
        factory = remember(context) {
            val db = TileAtelierDatabase.getInstance(context)
            val storage = TileImageStorage(context)
            val repo = TileCatalogRepository(db.tileCatalogDao(), storage)
            TileShowroomViewModel.Factory(repo, storage)
        }
    )

    val attributes by viewModel.attributes.collectAsStateWithLifecycle()
    val allModels by viewModel.allTileModels.collectAsStateWithLifecycle()
    val filteredModels by viewModel.filteredTileModels.collectAsStateWithLifecycle()
    val filterSelection by viewModel.filterSelection.collectAsStateWithLifecycle()
    val isPresentationMode by viewModel.isPresentationMode.collectAsStateWithLifecycle()
    val cropSession by viewModel.cropSession.collectAsStateWithLifecycle()
    val wizardDraft by viewModel.wizardDraft.collectAsStateWithLifecycle()
    val visualizerLayers by viewModel.visualizerLayers.collectAsStateWithLifecycle()
    val selectedLayerId by viewModel.selectedLayerId.collectAsStateWithLifecycle()
    val soloActiveTile by viewModel.soloActiveTile.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.GALLERY) }
    var overlay by remember { mutableStateOf<ActiveOverlay>(ActiveOverlay.None) }

    when (val activeOverlay = overlay) {
        is ActiveOverlay.CropForWizard -> {
            BackHandler {
                overlay = ActiveOverlay.AddTileWizard
            }
            TileCropperScreen(
                cropSession = cropSession,
                dimensionHint = activeOverlay.dimensionHint,
                onUpdateQuad = viewModel::updateCropQuad,
                onResetQuad = viewModel::resetCropQuad,
                onSelectOccludedCorner = viewModel::setOccludedCorner,
                onGeneratePreview = { viewModel.generateCroppedPreview(activeOverlay.dimensionHint) },
                onClearPreview = viewModel::clearCropPreview,
                onConfirmCrop = {
                    if (cropSession.croppedPreview != null) {
                        overlay = ActiveOverlay.AddTileWizard
                    } else {
                        viewModel.generateCroppedPreview(activeOverlay.dimensionHint) {
                            overlay = ActiveOverlay.AddTileWizard
                        }
                    }
                },
                onBack = {
                    overlay = ActiveOverlay.AddTileWizard
                }
            )
            return
        }

        is ActiveOverlay.AddTileWizard -> {
            AddTileWizardScreen(
                draft = wizardDraft,
                cropSession = cropSession,
                attributes = attributes,
                onSetStep = viewModel::setWizardStep,
                onPickPhotoForCrop = { uri ->
                    viewModel.loadSourcePhotoForCrop(uri) {
                        overlay = ActiveOverlay.CropForWizard(wizardDraft.dimension)
                    }
                },
                onReopenCropper = {
                    viewModel.clearCropPreview()
                    overlay = ActiveOverlay.CropForWizard(wizardDraft.dimension)
                },
                onAddExtraAlbumUris = viewModel::addWizardExtraAlbumUris,
                onSelectFactory = viewModel::setWizardFactory,
                onSelectDimension = viewModel::setWizardDimension,
                onToggleFinition = viewModel::toggleWizardFinition,
                onAddNewFinition = viewModel::addNewWizardFinition,
                onSelectColor = viewModel::setWizardColor,
                onUpdateModelName = viewModel::setWizardModelName,
                onSaveArticle = {
                    viewModel.saveWizardTileModel {
                        overlay = ActiveOverlay.None
                        currentTab = MainTab.GALLERY
                    }
                },
                onClose = {
                    viewModel.resetWizard()
                    overlay = ActiveOverlay.None
                }
            )
            return
        }

        is ActiveOverlay.CropForAlbum -> {
            BackHandler {
                overlay = ActiveOverlay.ModelAlbum(activeOverlay.modelId)
            }
            TileCropperScreen(
                cropSession = cropSession,
                dimensionHint = activeOverlay.dimensionHint,
                onUpdateQuad = viewModel::updateCropQuad,
                onResetQuad = viewModel::resetCropQuad,
                onSelectOccludedCorner = viewModel::setOccludedCorner,
                onGeneratePreview = { viewModel.generateCroppedPreview(activeOverlay.dimensionHint) },
                onClearPreview = viewModel::clearCropPreview,
                onConfirmCrop = {
                    viewModel.cropAndAppendToModelAlbum(
                        modelId = activeOverlay.modelId,
                        dimensionLabel = activeOverlay.dimensionHint
                    ) {
                        overlay = ActiveOverlay.ModelAlbum(activeOverlay.modelId)
                    }
                },
                onBack = {
                    overlay = ActiveOverlay.ModelAlbum(activeOverlay.modelId)
                }
            )
            return
        }

        is ActiveOverlay.ModelAlbum -> {
            val observedModel by viewModel.observeTileModel(activeOverlay.modelId)
                .collectAsStateWithLifecycle(initialValue = null)
            val model = observedModel ?: allModels.find { it.model.id == activeOverlay.modelId }
            if (model != null) {
                ModelAlbumVisualizerScreen(
                    item = model,
                    onAddAlbumPhotos = { uris ->
                        viewModel.addRawPhotosToModelAlbum(model.model.id, uris)
                    },
                    onCropPhotoIntoAlbum = { uri ->
                        viewModel.loadSourcePhotoForCrop(uri) {
                            overlay = ActiveOverlay.CropForAlbum(
                                modelId = model.model.id,
                                dimensionHint = model.model.dimension
                            )
                        }
                    },
                    onDeleteAlbumPhoto = viewModel::deleteAlbumPhoto,
                    onOpenZIndexStudio = {
                        viewModel.openTileInVisualizer(model)
                        overlay = ActiveOverlay.None
                        currentTab = MainTab.VISUALIZER
                    },
                    onBack = { overlay = ActiveOverlay.None }
                )
                return
            } else {
                overlay = ActiveOverlay.None
            }
        }

        ActiveOverlay.None -> Unit
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!isPresentationMode) {
                NavigationBar(
                    containerColor = ObsidianSurface,
                    contentColor = WarmIvory,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentTab == MainTab.GALLERY,
                        onClick = { currentTab = MainTab.GALLERY },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.GALLERY) Icons.Filled.Collections else Icons.Outlined.Collections,
                                contentDescription = stringResource(R.string.nav_gallery)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_gallery)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianOnGold,
                            selectedTextColor = ChampagneGold,
                            indicatorColor = ChampagneGold,
                            unselectedIconColor = StoneGray,
                            unselectedTextColor = StoneGray
                        ),
                        modifier = Modifier.testTag("nav_tab_gallery")
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.VISUALIZER,
                        onClick = {
                            if (visualizerLayers.isEmpty() && filteredModels.isNotEmpty()) {
                                viewModel.openTileInVisualizer(filteredModels.first())
                            }
                            currentTab = MainTab.VISUALIZER
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.VISUALIZER) Icons.Filled.Layers else Icons.Outlined.Layers,
                                contentDescription = stringResource(R.string.nav_visualizer)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_visualizer)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianOnGold,
                            selectedTextColor = ChampagneGold,
                            indicatorColor = ChampagneGold,
                            unselectedIconColor = StoneGray,
                            unselectedTextColor = StoneGray
                        ),
                        modifier = Modifier.testTag("nav_tab_visualizer")
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.STOCK,
                        onClick = { currentTab = MainTab.STOCK },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.STOCK) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2,
                                contentDescription = stringResource(R.string.nav_stock)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_stock)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianOnGold,
                            selectedTextColor = ChampagneGold,
                            indicatorColor = ChampagneGold,
                            unselectedIconColor = StoneGray,
                            unselectedTextColor = StoneGray
                        ),
                        modifier = Modifier.testTag("nav_tab_stock")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.GALLERY -> {
                    ShowroomGalleryScreen(
                        models = filteredModels,
                        totalModelsCount = allModels.size,
                        attributes = attributes,
                        filterSelection = filterSelection,
                        isPresentationMode = isPresentationMode,
                        onTogglePresentationMode = viewModel::setPresentationMode,
                        onSelectFilterCategory = viewModel::selectFilterCategory,
                        onToggleFilterValue = viewModel::toggleFilterValue,
                        onClearFilters = viewModel::clearAllFilters,
                        onOpenModelAlbum = { model ->
                            overlay = ActiveOverlay.ModelAlbum(model.model.id)
                        },
                        onOpenIn3DVisualizer = { model ->
                            viewModel.openTileInVisualizer(model)
                            currentTab = MainTab.VISUALIZER
                        },
                        onQuickAddTile = {
                            viewModel.resetWizard()
                            overlay = ActiveOverlay.AddTileWizard
                        },
                        onGoToStock = {
                            currentTab = MainTab.STOCK
                        }
                    )
                }

                MainTab.VISUALIZER -> {
                    BackHandler {
                        currentTab = MainTab.GALLERY
                    }
                    ZIndexVisualizerScreen(
                        layers = visualizerLayers,
                        selectedLayerId = selectedLayerId,
                        soloActiveTile = soloActiveTile,
                        availableModels = allModels,
                        onToggleSolo = viewModel::setSoloActiveTile,
                        onSelectLayer = viewModel::selectVisualizerLayer,
                        onAddLayer = viewModel::addOverlayLayerToVisualizer,
                        onMoveZIndex = viewModel::moveLayerZIndex,
                        onBringToFront = viewModel::bringLayerToFront,
                        onDragLayer = viewModel::dragLayer,
                        onScaleLayer = viewModel::scaleLayer,
                        onRemoveLayer = viewModel::removeVisualizerLayer,
                        onGoToStock = {
                            viewModel.resetWizard()
                            overlay = ActiveOverlay.AddTileWizard
                        }
                    )
                }

                MainTab.STOCK -> {
                    BackHandler {
                        currentTab = MainTab.GALLERY
                    }
                    StockManagerScreen(
                        attributes = attributes,
                        models = allModels,
                        onStartAddTileWizard = {
                            viewModel.resetWizard()
                            overlay = ActiveOverlay.AddTileWizard
                        },
                        onAddAttribute = viewModel::addStockAttribute,
                        onDeleteAttribute = viewModel::deleteStockAttribute,
                        onOpenModelAlbum = { model ->
                            overlay = ActiveOverlay.ModelAlbum(model.model.id)
                        },
                        onAddPhotosToModelAlbum = viewModel::addRawPhotosToModelAlbum,
                        onDeleteTileModel = viewModel::deleteTileModel
                    )
                }
            }
        }
    }
}

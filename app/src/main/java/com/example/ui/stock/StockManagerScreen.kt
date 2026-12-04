package com.example.ui.stock

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.data.local.TileModelWithAlbum
import com.example.ui.CropSessionState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory
import java.io.File

private val SWATCH_COLORS = listOf(
    0xFFF4F1EA, // Alabaster
    0xFFD9CFC1, // Travertine Beige
    0xFFA89984, // Greige
    0xFF7B766E, // Concrete Ash
    0xFF2D2E32, // Anthracite
    0xFF151618, // Nero Obsidian
    0xFFC2745A, // Terracotta
    0xFF6B8A7A, // Sage Stone
    0xFF4A647D  // Slate Blue
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StockManagerScreen(
    attributes: List<FilterAttributeEntity>,
    models: List<TileModelWithAlbum>,
    cropSession: CropSessionState,
    showCreateSheet: Boolean,
    onOpenCreateSheet: () -> Unit,
    onDismissCreateSheet: () -> Unit,
    onAddAttribute: (FilterCategory, String, Long?) -> Unit,
    onDeleteAttribute: (Long) -> Unit,
    onPickPhotoForNewTileCrop: (Uri, String) -> Unit,
    onSaveTileModel: (
        name: String,
        dimension: String,
        color: String,
        factory: String,
        finition: String,
        zIndexOrder: Int,
        extraAlbumUris: List<Uri>
    ) -> Unit,
    onOpenModelAlbum: (TileModelWithAlbum) -> Unit,
    onAddPhotosToModelAlbum: (Long, List<Uri>) -> Unit,
    onDeleteTileModel: (TileModelWithAlbum) -> Unit
) {
    var activeCategory by remember { mutableStateOf(FilterCategory.DIMENSION) }
    var newAttributeText by remember { mutableStateOf("") }
    var selectedSwatch by remember { mutableStateOf(SWATCH_COLORS.first()) }

    var pendingAlbumModelId by remember { mutableStateOf<Long?>(null) }
    val albumMultiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(12)
    ) { uris ->
        val targetId = pendingAlbumModelId
        if (targetId != null && uris.isNotEmpty()) {
            onAddPhotosToModelAlbum(targetId, uris)
        }
        pendingAlbumModelId = null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CATALOG INVENTORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Stock & Filters",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory
                    )
                }

                Button(
                    onClick = onOpenCreateSheet,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianOnGold
                    ),
                    modifier = Modifier
                        .height(46.dp)
                        .testTag("stock_add_tile_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Tile")
                }
            }
        }

        // Stock Filter Attributes Builder (Dimension, Color, Factory, Finition -> syncs directly to Gallery filters)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Filter Attributes (Auto-Synced to Gallery)",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Spacer(Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FilterCategory.entries) { category ->
                            val selected = activeCategory == category
                            Surface(
                                onClick = { activeCategory = category },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selected) ChampagneGold else ObsidianHairline
                                ),
                                modifier = Modifier.testTag("stock_attr_tab_${category.name.lowercase()}")
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) ObsidianOnGold else WarmIvory,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newAttributeText,
                            onValueChange = { newAttributeText = it },
                            singleLine = true,
                            placeholder = {
                                val hint = when (activeCategory) {
                                    FilterCategory.DIMENSION -> "e.g. 60x120 cm"
                                    FilterCategory.COLOR -> "e.g. Calacatta Ivory"
                                    FilterCategory.FACTORY -> "e.g. Porcelanosa"
                                    FilterCategory.FINITION -> "e.g. Matte Satin"
                                }
                                Text(hint, color = StoneGray)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WarmIvory,
                                unfocusedTextColor = WarmIvory,
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = ObsidianHairline,
                                cursorColor = ChampagneGold,
                                focusedContainerColor = ObsidianSurfaceElevated,
                                unfocusedContainerColor = ObsidianSurfaceElevated
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stock_attr_input")
                        )

                        Button(
                            onClick = {
                                val trimmed = newAttributeText.trim()
                                if (trimmed.isNotEmpty()) {
                                    onAddAttribute(
                                        activeCategory,
                                        trimmed,
                                        if (activeCategory == FilterCategory.COLOR) selectedSwatch else null
                                    )
                                    newAttributeText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianOnGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("stock_attr_add_button")
                        ) {
                            Text("Add")
                        }
                    }

                    if (activeCategory == FilterCategory.COLOR) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(SWATCH_COLORS) { hex ->
                                val isChosen = selectedSwatch == hex
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (isChosen) 2.5.dp else 1.dp,
                                            color = if (isChosen) ChampagneGold else ObsidianHairline,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedSwatch = hex }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    val categoryAttrs = attributes.filter { it.category == activeCategory }
                    if (categoryAttrs.isEmpty()) {
                        Text(
                            text = "No ${activeCategory.label.lowercase()}s added yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneGray
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categoryAttrs.forEach { attr ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (attr.category == FilterCategory.COLOR && attr.colorHex != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(attr.colorHex))
                                            )
                                        }
                                        Text(
                                            text = attr.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = WarmIvory
                                        )
                                        IconButton(
                                            onClick = { onDeleteAttribute(attr.id) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Delete ${attr.name}",
                                                tint = StoneGray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Models in Stock (${models.size})",
                style = MaterialTheme.typography.titleLarge,
                color = WarmIvory,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))
        }

        if (models.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Tile Models Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tap New Tile to pick a photo from your device gallery, crop the exact tile sample, and build its album.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StoneGray
                        )
                    }
                }
            }
        } else {
            items(models, key = { it.model.id }) { item ->
                StockModelRowCard(
                    item = item,
                    onOpenAlbum = { onOpenModelAlbum(item) },
                    onAddAlbumPhotos = {
                        pendingAlbumModelId = item.model.id
                        albumMultiPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onDelete = { onDeleteTileModel(item) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissCreateSheet,
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = WarmIvory
        ) {
            CreateTileModelSheetContent(
                attributes = attributes,
                cropSession = cropSession,
                onPickPhotoForCrop = onPickPhotoForNewTileCrop,
                onSave = onSaveTileModel,
                onCancel = onDismissCreateSheet
            )
        }
    }
}

@Composable
private fun StockModelRowCard(
    item: TileModelWithAlbum,
    onOpenAlbum: () -> Unit,
    onAddAlbumPhotos: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val model = item.model
    Surface(
        onClick = onOpenAlbum,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("stock_model_card_${model.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = File(model.croppedTilePath),
                contentDescription = model.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                val specs = listOf(model.dimension, model.color, model.factory, model.finition)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                Text(
                    text = specs.ifBlank { "No specifications" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = StoneGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${item.albumPhotos.size} album photo(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onAddAlbumPhotos) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Add photos to album",
                        tint = ChampagneGold
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete model",
                        tint = CrimsonError.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateTileModelSheetContent(
    attributes: List<FilterAttributeEntity>,
    cropSession: CropSessionState,
    onPickPhotoForCrop: (Uri, String) -> Unit,
    onSave: (
        name: String,
        dimension: String,
        color: String,
        factory: String,
        finition: String,
        zIndexOrder: Int,
        extraAlbumUris: List<Uri>
    ) -> Unit,
    onCancel: () -> Unit
) {
    var modelName by remember { mutableStateOf("") }
    var dimensionInput by remember { mutableStateOf("") }
    var colorInput by remember { mutableStateOf("") }
    var factoryInput by remember { mutableStateOf("") }
    var finitionInput by remember { mutableStateOf("") }
    var zIndexOrder by remember { mutableIntStateOf(1) }
    val extraAlbumUris = remember { mutableStateListOf<Uri>() }

    val primaryPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhotoForCrop(uri, dimensionInput)
        }
    }

    val extraAlbumPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            extraAlbumUris.addAll(uris)
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = WarmIvory,
        unfocusedTextColor = WarmIvory,
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = ObsidianHairline,
        cursorColor = ChampagneGold,
        focusedContainerColor = ObsidianSurfaceElevated,
        unfocusedContainerColor = ObsidianSurfaceElevated,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = StoneGray
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = "New Tile Model",
            style = MaterialTheme.typography.headlineMedium,
            color = WarmIvory
        )
        Text(
            text = "Crop the exact tile from your gallery photo & link stock filters (no price/commission).",
            style = MaterialTheme.typography.bodyMedium,
            color = StoneGray
        )

        Spacer(Modifier.height(14.dp))

        // Cropped Tile Preview / Pick Photo CTA
        val previewBmp = cropSession.croppedPreview ?: cropSession.sourceBitmap
        Surface(
            onClick = {
                primaryPhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            shape = RoundedCornerShape(14.dp),
            color = ObsidianSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (previewBmp != null) ChampagneGold else ObsidianHairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .testTag("sheet_pick_crop_photo_button")
        ) {
            if (previewBmp != null) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Cropped tile preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianBg.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Crop, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                            Text("Re-Crop Photo", style = MaterialTheme.typography.labelSmall, color = WarmIvory)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Crop,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Pick Photo & Precision Crop Tile",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmIvory
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = modelName,
            onValueChange = { modelName = it },
            label = { Text("Model Name") },
            placeholder = { Text("e.g. Calacatta Imperiale", color = StoneGray) },
            singleLine = true,
            colors = textFieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sheet_model_name_input")
        )

        Spacer(Modifier.height(10.dp))

        AttributeSelectorField(
            label = "Dimension",
            placeholder = "e.g. 60x120 cm",
            value = dimensionInput,
            onValueChange = { dimensionInput = it },
            suggestions = attributes.filter { it.category == FilterCategory.DIMENSION },
            colors = textFieldColors
        )

        Spacer(Modifier.height(10.dp))

        AttributeSelectorField(
            label = "Color",
            placeholder = "e.g. Ivory Vein",
            value = colorInput,
            onValueChange = { colorInput = it },
            suggestions = attributes.filter { it.category == FilterCategory.COLOR },
            colors = textFieldColors
        )

        Spacer(Modifier.height(10.dp))

        AttributeSelectorField(
            label = "Factory",
            placeholder = "e.g. Marazzi",
            value = factoryInput,
            onValueChange = { factoryInput = it },
            suggestions = attributes.filter { it.category == FilterCategory.FACTORY },
            colors = textFieldColors
        )

        Spacer(Modifier.height(10.dp))

        AttributeSelectorField(
            label = "Finition",
            placeholder = "e.g. Matte / Polished",
            value = finitionInput,
            onValueChange = { finitionInput = it },
            suggestions = attributes.filter { it.category == FilterCategory.FINITION },
            colors = textFieldColors
        )

        Spacer(Modifier.height(12.dp))

        // Add additional photos directly to this model's album
        OutlinedButton(
            onClick = {
                extraAlbumPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (extraAlbumUris.isEmpty()) "Add Extra Album Photos (Optional)" else "${extraAlbumUris.size} Extra Photo(s) Queued"
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StoneGray),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    onSave(
                        modelName,
                        dimensionInput,
                        colorInput,
                        factoryInput,
                        finitionInput,
                        zIndexOrder,
                        extraAlbumUris.toList()
                    )
                },
                enabled = cropSession.sourceBitmap != null && !cropSession.isProcessing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianOnGold
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("sheet_save_tile_button")
            ) {
                Text("Save to Showroom")
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttributeSelectorField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<FilterAttributeEntity>,
    colors: androidx.compose.material3.TextFieldColors
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder, color = StoneGray) },
            singleLine = true,
            colors = colors,
            modifier = Modifier.fillMaxWidth()
        )
        if (suggestions.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestions.forEach { attr ->
                    val selected = value.equals(attr.name, ignoreCase = true)
                    Surface(
                        onClick = { onValueChange(attr.name) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) ChampagneGold.copy(alpha = 0.22f) else ObsidianSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) ChampagneGold else ObsidianHairline
                        )
                    ) {
                        Text(
                            text = attr.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ChampagneGold else StoneGray,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

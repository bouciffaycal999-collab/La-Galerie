package com.example.ui.stock

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.data.local.TileModelWithAlbum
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
    0xFFF4F1EA,
    0xFFD9CFC1,
    0xFFA89984,
    0xFF7B766E,
    0xFF2D2E32,
    0xFF151618,
    0xFFC2745A,
    0xFF6B8A7A,
    0xFF4A647D
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StockManagerScreen(
    attributes: List<FilterAttributeEntity>,
    models: List<TileModelWithAlbum>,
    onStartAddTileWizard: () -> Unit,
    onAddAttribute: (FilterCategory, String, Long?) -> Unit,
    onDeleteAttribute: (Long) -> Unit,
    onOpenModelAlbum: (TileModelWithAlbum) -> Unit,
    onAddPhotosToModelAlbum: (Long, List<Uri>) -> Unit,
    onDeleteTileModel: (TileModelWithAlbum) -> Unit
) {
    var activeCategory by remember { mutableStateOf(FilterCategory.FACTORY) }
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
                    onClick = onStartAddTileWizard,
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

        // Stock Filter Attributes Builder (Factory, Dimension, Finition, Color -> auto-proposed & synced to Gallery)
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
                        items(
                            listOf(
                                FilterCategory.FACTORY,
                                FilterCategory.DIMENSION,
                                FilterCategory.FINITION,
                                FilterCategory.COLOR
                            )
                        ) { category ->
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
                                    FilterCategory.FACTORY -> "e.g. BCRAM"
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
                    onClick = onStartAddTileWizard,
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
                            text = "Tap New Tile to start the step-by-step guide: Crop photo → Factory → Dimension → Finition (up to 3) → Color.",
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
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBg)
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
                val finitionsStr = model.effectiveFinitions().joinToString(", ")
                val specs = listOf(model.factory, model.dimension, finitionsStr, model.color)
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
                        text = "${item.albumPhotos.size} photo(s)",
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

package com.example.ui.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.data.local.TileModelWithAlbum
import com.example.ui.FilterSelection
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory
import java.io.File

@Composable
fun ShowroomGalleryScreen(
    models: List<TileModelWithAlbum>,
    totalModelsCount: Int,
    attributes: List<FilterAttributeEntity>,
    filterSelection: FilterSelection,
    isPresentationMode: Boolean,
    onTogglePresentationMode: (Boolean) -> Unit,
    onSelectFilterCategory: (FilterCategory) -> Unit,
    onToggleFilterValue: (FilterCategory, String) -> Unit,
    onClearFilters: () -> Unit,
    onOpenModelAlbum: (TileModelWithAlbum) -> Unit,
    onOpenIn3DVisualizer: (TileModelWithAlbum) -> Unit,
    onQuickAddTile: () -> Unit,
    onGoToStock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090A0C),
                        ObsidianBg,
                        Color(0xFF101216)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.maxDimension * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.maxDimension * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AnimatedVisibility(
                visible = !isPresentationMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TILE ATELIER",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Text(
                                text = "Showroom Gallery",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmIvory
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = onQuickAddTile,
                                shape = CircleShape,
                                color = ChampagneGold,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("gallery_quick_add_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Tile Article",
                                        tint = ObsidianOnGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = { onTogglePresentationMode(true) },
                                shape = RoundedCornerShape(50),
                                color = ObsidianSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                                modifier = Modifier.testTag("presentation_mode_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fullscreen,
                                        contentDescription = stringResource(R.string.presentation_mode),
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.presentation_mode),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmIvory
                                    )
                                }
                            }
                        }
                    }

                    // 4-Category Scrollable Filter Tabs: Dimension, Color, Factory, Finition
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(FilterCategory.entries) { category ->
                            val isActiveTab = filterSelection.activeCategory == category
                            val hasSelected = filterSelection.selectedValueFor(category) != null
                            Surface(
                                onClick = { onSelectFilterCategory(category) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActiveTab) ChampagneGold else ObsidianSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    when {
                                        isActiveTab -> ChampagneGold
                                        hasSelected -> ChampagneGold.copy(alpha = 0.7f)
                                        else -> ObsidianHairline
                                    }
                                ),
                                modifier = Modifier.testTag("filter_tab_${category.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isActiveTab) ObsidianOnGold else WarmIvory
                                    )
                                    if (hasSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isActiveTab) ObsidianOnGold else ChampagneGold)
                                        )
                                    }
                                }
                            }
                        }

                        if (filterSelection.hasAnyFilter) {
                            item {
                                Surface(
                                    onClick = onClearFilters,
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianSurface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                                    modifier = Modifier.testTag("clear_filters_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear filters",
                                            tint = StoneGray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StoneGray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val activeValues = attributes.filter { it.category == filterSelection.activeCategory }
                    val selectedForCategory = filterSelection.selectedValueFor(filterSelection.activeCategory)

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                    ) {
                        if (activeValues.isEmpty()) {
                            item {
                                Surface(
                                    onClick = onGoToStock,
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianSurface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Add ${filterSelection.activeCategory.label} in Stock",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = StoneGray
                                        )
                                    }
                                }
                            }
                        } else {
                            items(activeValues, key = { it.id }) { attr ->
                                val isSelected = selectedForCategory.equals(attr.name, ignoreCase = true)
                                Surface(
                                    onClick = { onToggleFilterValue(attr.category, attr.name) },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) ChampagneGold.copy(alpha = 0.22f) else ObsidianSurface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) ChampagneGold else ObsidianHairline
                                    ),
                                    modifier = Modifier.testTag("filter_value_${attr.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (attr.category == FilterCategory.COLOR && attr.colorHex != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(11.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(attr.colorHex))
                                                    .border(0.5.dp, WarmIvory.copy(alpha = 0.4f), CircleShape)
                                            )
                                        }
                                        Text(
                                            text = attr.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isSelected) ChampagneGold else WarmIvory
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Multi-Article Showcase Grid ("little cases" — zero unwanted zoom, multiple tiles visible)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (models.isEmpty()) {
                    EmptyShowroomState(
                        hasStock = totalModelsCount > 0,
                        onClearFilters = onClearFilters,
                        onQuickAddTile = onQuickAddTile
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 154.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = if (isPresentationMode) 18.dp else 4.dp,
                            bottom = 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("gallery_cases_grid")
                    ) {
                        items(models, key = { it.model.id }) { item ->
                            TileCaseCard(
                                item = item,
                                isPresentationMode = isPresentationMode,
                                onClick = { onOpenModelAlbum(item) },
                                onOpen3D = { onOpenIn3DVisualizer(item) }
                            )
                        }
                    }
                }
            }
        }

        if (isPresentationMode) {
            Surface(
                onClick = { onTogglePresentationMode(false) },
                shape = RoundedCornerShape(50),
                color = ObsidianSurfaceElevated.copy(alpha = 0.85f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .testTag("exit_presentation_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = stringResource(R.string.exit_presentation_mode),
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.exit_presentation_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun TileCaseCard(
    item: TileModelWithAlbum,
    isPresentationMode: Boolean,
    onClick: () -> Unit,
    onOpen3D: () -> Unit
) {
    val model = item.model
    val finitionsText = model.effectiveFinitions().joinToString(" • ")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_tile_card_${model.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Un-zoomed full sample display inside dark luxury case
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFF0A0B0D))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = File(model.croppedTilePath),
                    contentDescription = model.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                )

                if (item.albumPhotos.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianBg.copy(alpha = 0.82f),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, ObsidianHairline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Album photos",
                                tint = ChampagneGold,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${item.albumPhotos.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmIvory
                            )
                        }
                    }
                }

                if (!isPresentationMode) {
                    IconButton(
                        onClick = onOpen3D,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianSurfaceElevated.copy(alpha = 0.9f))
                            .border(0.8.dp, ChampagneGold.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ViewInAr,
                            contentDescription = "Open 3D Visualizer",
                            tint = ChampagneGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Minimal clean spec label (NO price, NO commission)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val primarySpecs = listOf(model.dimension, model.factory)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                if (primarySpecs.isNotBlank()) {
                    Text(
                        text = primarySpecs,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (finitionsText.isNotBlank()) {
                    Text(
                        text = finitionsText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StoneGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyShowroomState(
    hasStock: Boolean,
    onClearFilters: () -> Unit,
    onQuickAddTile: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = if (hasStock) "No Tiles Match Filter" else stringResource(R.string.empty_gallery_title),
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (hasStock) {
                    "Adjust or reset your Dimension, Color, Factory, or Finition filters."
                } else {
                    "Tap New Tile to start the step-by-step guide and build your dark showroom."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = StoneGray,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = if (hasStock) onClearFilters else onQuickAddTile,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianOnGold
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_gallery_action_button")
            ) {
                Text(if (hasStock) "Reset Filters" else "Add First Tile")
            }
        }
    }
}

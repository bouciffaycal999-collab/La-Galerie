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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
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
import kotlin.math.absoluteValue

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
        // Subtle architectural radial floor spotlight behind the carousel
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.54f),
                    radius = size.maxDimension * 0.48f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.54f),
                radius = size.maxDimension * 0.48f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header & Dynamic Filter Bar (hidden in Client Presentation Mode for pure persuasion)
            AnimatedVisibility(
                visible = !isPresentationMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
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

                        Surface(
                            onClick = { onTogglePresentationMode(true) },
                            shape = RoundedCornerShape(50),
                            color = ObsidianSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                            modifier = Modifier.testTag("presentation_mode_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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

                    // 4-Category Filter Tabs: Dimension, Color, Factory, Finition
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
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
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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

                    Spacer(Modifier.height(10.dp))

                    // Scrollable dynamic attribute values added from Stock
                    val activeValues = attributes.filter { it.category == filterSelection.activeCategory }
                    val selectedForCategory = filterSelection.selectedValueFor(filterSelection.activeCategory)

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        if (activeValues.isEmpty()) {
                            item {
                                Surface(
                                    onClick = onGoToStock,
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianSurface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        ObsidianHairline
                                    )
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
                }
            }

            // Main 3D Perspective Side-by-Side Photo Gallery
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (models.isEmpty()) {
                    EmptyShowroomState(
                        hasStock = totalModelsCount > 0,
                        onClearFilters = onClearFilters,
                        onGoToStock = onGoToStock
                    )
                } else {
                    val pagerState = rememberPagerState(pageCount = { models.size })
                    val density = LocalDensity.current.density

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 46.dp),
                            pageSpacing = 14.dp,
                            beyondViewportPageCount = 2,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("gallery_3d_pager")
                        ) { page ->
                            val item = models[page]
                            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                            // 3D pop-up coverflow transform: center card pops up, neighbors tilt in depth
                            val scale = lerp(0.84f, 1.03f, 1f - absOffset)
                            val rotY = (pageOffset * -15f).coerceIn(-18f, 18f)
                            val alphaVal = lerp(0.52f, 1f, 1f - absOffset)
                            val liftY = lerp(18f, 0f, 1f - absOffset)

                            Tile3DPerspectiveCard(
                                item = item,
                                isFocused = absOffset < 0.25f,
                                isPresentationMode = isPresentationMode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 18.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        rotationY = rotY
                                        alpha = alphaVal
                                        translationY = liftY
                                        cameraDistance = 12f * density
                                    }
                                    .testTag("gallery_tile_card_${item.model.id}"),
                                onClick = { onOpenModelAlbum(item) },
                                onOpen3D = { onOpenIn3DVisualizer(item) }
                            )
                        }

                        // Minimalist slide index dots
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (isPresentationMode) 28.dp else 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            models.forEachIndexed { idx, _ ->
                                val isSelected = idx == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(4.dp)
                                        .width(if (isSelected) 20.dp else 6.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSelected) ChampagneGold else ObsidianHairline)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Exit button when in Client Presentation Mode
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
private fun Tile3DPerspectiveCard(
    item: TileModelWithAlbum,
    isFocused: Boolean,
    isPresentationMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onOpen3D: () -> Unit
) {
    val model = item.model
    val borderColor = if (isFocused) ChampagneGold.copy(alpha = 0.72f) else ObsidianHairline

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        tonalElevation = if (isFocused) 12.dp else 2.dp,
        shadowElevation = if (isFocused) 24.dp else 4.dp,
        border = androidx.compose.foundation.BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Pure tile visual centerpiece — minimal chrome, maximum visual impact
            AsyncImage(
                model = File(model.croppedTilePath),
                contentDescription = model.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom subtle gradient for crisp legibility without intruding on the tile surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Minimal spec bar at bottom (NO price, NO commission)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    val specSummary = listOf(model.dimension, model.finition, model.factory)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  ")
                    if (specSummary.isNotBlank()) {
                        Text(
                            text = specSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isPresentationMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (item.albumPhotos.size > 1) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianSurfaceElevated.copy(alpha = 0.85f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = "Album count",
                                        tint = WarmIvory,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${item.albumPhotos.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmIvory
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onOpen3D,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ChampagneGold)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ViewInAr,
                                contentDescription = "Open 3D Visualizer",
                                tint = ObsidianOnGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyShowroomState(
    hasStock: Boolean,
    onClearFilters: () -> Unit,
    onGoToStock: () -> Unit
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
                stringResource(R.string.empty_gallery_subtitle)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = StoneGray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = if (hasStock) onClearFilters else onGoToStock,
            colors = ButtonDefaults.buttonColors(
                containerColor = ChampagneGold,
                contentColor = ObsidianOnGold
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("empty_gallery_action_button")
        ) {
            Text(if (hasStock) "Reset Filters" else stringResource(R.string.action_go_to_stock))
        }
    }
}

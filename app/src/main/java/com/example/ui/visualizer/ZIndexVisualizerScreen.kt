package com.example.ui.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Filter1
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TileModelWithAlbum
import com.example.ui.VisualizerLayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ZIndexVisualizerScreen(
    layers: List<VisualizerLayer>,
    selectedLayerId: Long?,
    soloActiveTile: Boolean,
    availableModels: List<TileModelWithAlbum>,
    onToggleSolo: (Boolean) -> Unit,
    onSelectLayer: (Long) -> Unit,
    onAddLayer: (TileModelWithAlbum) -> Unit,
    onMoveZIndex: (Long, Int) -> Unit,
    onBringToFront: (Long) -> Unit,
    onDragLayer: (Long, Float, Float) -> Unit,
    onScaleLayer: (Long, Float) -> Unit,
    onRemoveLayer: (Long) -> Unit,
    onGoToStock: () -> Unit
) {
    var tiltAngle by remember { mutableFloatStateOf(22f) }
    var showAddTray by remember { mutableStateOf(false) }

    val sortedLayers = remember(layers) { layers.sortedBy { it.zIndex } }
    val activeLayer = sortedLayers.find { it.instanceId == selectedLayerId } ?: sortedLayers.lastOrNull()

    val displayedLayers = remember(sortedLayers, activeLayer, soloActiveTile) {
        if (soloActiveTile && activeLayer != null) {
            listOf(activeLayer)
        } else {
            sortedLayers
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF090A0C), ObsidianBg))
            )
            .statusBarsPadding()
    ) {
        // Header + Solo vs Z-Index Stack toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Z-INDEX COMPOSITOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
                Text(
                    text = "3D Layer Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    Surface(
                        onClick = { onToggleSolo(true) },
                        shape = RoundedCornerShape(50),
                        color = if (soloActiveTile) ChampagneGold else Color.Transparent,
                        modifier = Modifier.testTag("studio_solo_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Filter1,
                                contentDescription = stringResource(R.string.visualizer_solo_tile),
                                tint = if (soloActiveTile) ObsidianOnGold else StoneGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.visualizer_solo_tile),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (soloActiveTile) ObsidianOnGold else StoneGray
                            )
                        }
                    }
                    Surface(
                        onClick = { onToggleSolo(false) },
                        shape = RoundedCornerShape(50),
                        color = if (!soloActiveTile) ChampagneGold else Color.Transparent,
                        modifier = Modifier.testTag("studio_stack_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = stringResource(R.string.visualizer_z_layers),
                                tint = if (!soloActiveTile) ObsidianOnGold else StoneGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.visualizer_z_layers),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!soloActiveTile) ObsidianOnGold else StoneGray
                            )
                        }
                    }
                }
            }
        }

        // 3D Perspective Stage with strict zIndex layering
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Architectural grid backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 36.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(
                        color = ObsidianHairline.copy(alpha = 0.28f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 0.75.dp.toPx()
                    )
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = ObsidianHairline.copy(alpha = 0.28f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.75.dp.toPx()
                    )
                    y += step
                }
            }

            if (displayedLayers.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (availableModels.isEmpty()) {
                            "Add a tile sample in Stock first"
                        } else {
                            "Layer tiles in 3D Z-Index hierarchy"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val first = availableModels.firstOrNull()
                            if (first != null) onAddLayer(first) else onGoToStock()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianOnGold
                        )
                    ) {
                        Text(if (availableModels.isEmpty()) "Open Stock" else "Place First Tile")
                    }
                }
            } else {
                val density = LocalDensity.current.density
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    displayedLayers.forEach { layer ->
                        val isSelected = layer.instanceId == activeLayer?.instanceId
                        val tileAspect = layer.tileModel.model.aspectRatio.coerceIn(0.35f, 2.5f)
                        val elevDp = (layer.zIndex * 6).dp

                        Surface(
                            modifier = Modifier
                                .zIndex(layer.zIndex.toFloat())
                                .offset {
                                    if (soloActiveTile) IntOffset.Zero
                                    else IntOffset(
                                        layer.offsetX.roundToInt(),
                                        layer.offsetY.roundToInt()
                                    )
                                }
                                .graphicsLayer {
                                    scaleX = if (soloActiveTile) 1.04f else layer.scale
                                    scaleY = if (soloActiveTile) 1.04f else layer.scale
                                    rotationX = tiltAngle
                                    cameraDistance = 14f * density
                                }
                                .width(230.dp)
                                .aspectRatio(tileAspect)
                                .pointerInput(layer.instanceId, soloActiveTile) {
                                    if (!soloActiveTile) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            onSelectLayer(layer.instanceId)
                                            onDragLayer(layer.instanceId, dragAmount.x, dragAmount.y)
                                        }
                                    }
                                }
                                .clickable { onSelectLayer(layer.instanceId) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianSurface,
                            shadowElevation = elevDp,
                            tonalElevation = elevDp,
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected && !soloActiveTile) 2.dp else 1.dp,
                                color = if (isSelected) ChampagneGold else ObsidianHairline
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = File(layer.tileModel.model.croppedTilePath),
                                    contentDescription = layer.tileModel.model.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Z-index badge when comparing stacked layers
                                if (!soloActiveTile) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ObsidianBg.copy(alpha = 0.86f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (isSelected) ChampagneGold else ObsidianHairline
                                        ),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = "Z${layer.zIndex} • ${layer.tileModel.model.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) ChampagneGold else WarmIvory,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Layer Hierarchy & Z-Index Inspector Panel
        Surface(
            color = ObsidianSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Active layer Z-Index controls + 3D perspective angle
                if (activeLayer != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeLayer.tileModel.model.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (soloActiveTile) {
                                    "Solo Presentation (1 active tile)"
                                } else {
                                    "Layer Z-Index: ${activeLayer.zIndex} of ${sortedLayers.size}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }

                        if (!soloActiveTile) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { onMoveZIndex(activeLayer.instanceId, -1) },
                                    modifier = Modifier.testTag("z_send_backward_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = "Send backward in z-index",
                                        tint = WarmIvory
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveZIndex(activeLayer.instanceId, 1) },
                                    modifier = Modifier.testTag("z_bring_forward_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Bring forward in z-index",
                                        tint = ChampagneGold
                                    )
                                }
                                IconButton(
                                    onClick = { onBringToFront(activeLayer.instanceId) },
                                    modifier = Modifier.testTag("z_bring_front_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerticalAlignTop,
                                        contentDescription = "Bring to front",
                                        tint = ChampagneGold
                                    )
                                }
                                if (sortedLayers.size > 1) {
                                    IconButton(
                                        onClick = { onRemoveLayer(activeLayer.instanceId) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove layer",
                                            tint = StoneGray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("3D Tilt", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                        Slider(
                            value = tiltAngle,
                            onValueChange = { tiltAngle = it },
                            valueRange = 0f..52f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = ChampagneGold,
                                activeTrackColor = ChampagneGold,
                                inactiveTrackColor = ObsidianHairline
                            )
                        )
                        if (!soloActiveTile) {
                            Text("Size", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                            Slider(
                                value = activeLayer.scale,
                                onValueChange = { onScaleLayer(activeLayer.instanceId, it) },
                                valueRange = 0.45f..1.55f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = WarmIvory,
                                    activeTrackColor = WarmIvory,
                                    inactiveTrackColor = ObsidianHairline
                                )
                            )
                        }
                    }
                }

                // Layer stack tray + Add Overlay Tile button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showAddTray = !showAddTray },
                        shape = RoundedCornerShape(10.dp),
                        color = ChampagneGold,
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("studio_add_layer_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add tile layer",
                                tint = ObsidianOnGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Stack Tile",
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianOnGold
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(sortedLayers.reversed(), key = { it.instanceId }) { layer ->
                            val selected = layer.instanceId == activeLayer?.instanceId
                            Surface(
                                onClick = { onSelectLayer(layer.instanceId) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) ChampagneGold.copy(alpha = 0.2f) else ObsidianSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selected) ChampagneGold else ObsidianHairline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Z${layer.zIndex}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = layer.tileModel.model.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAddTray && availableModels.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(availableModels, key = { it.model.id }) { candidate ->
                            Surface(
                                onClick = {
                                    onAddLayer(candidate)
                                    showAddTray = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                                modifier = Modifier.width(86.dp)
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    AsyncImage(
                                        model = File(candidate.model.croppedTilePath),
                                        contentDescription = candidate.model.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = candidate.model.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

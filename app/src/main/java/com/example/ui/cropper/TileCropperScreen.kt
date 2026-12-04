package com.example.ui.cropper

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.media.NormalizedCornerQuad
import com.example.data.media.OverlapCorner
import com.example.ui.CropSessionState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TileCropperScreen(
    cropSession: CropSessionState,
    dimensionHint: String,
    onUpdateQuad: (NormalizedCornerQuad) -> Unit,
    onResetQuad: () -> Unit,
    onSelectOccludedCorner: (OverlapCorner) -> Unit,
    onGeneratePreview: () -> Unit,
    onClearPreview: () -> Unit,
    onConfirmCrop: () -> Unit,
    onBack: () -> Unit
) {
    var activeHandleIndex by remember { mutableIntStateOf(-1) }
    var dragTouchPoint by remember { mutableStateOf<Offset?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimal dark top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("cropper_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = WarmIvory
                    )
                }
                Column {
                    Text(
                        text = "Precision Tile Crop",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                    Text(
                        text = if (dimensionHint.isNotBlank()) "Proportion: $dimensionHint" else "Drag 4 corners to tile edges",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                }
            }
            IconButton(
                onClick = onResetQuad,
                modifier = Modifier.testTag("cropper_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset corners",
                    tint = StoneGray
                )
            }
        }

        val sourceBitmap = cropSession.sourceBitmap
        if (sourceBitmap == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (cropSession.isProcessing) {
                    CircularProgressIndicator(color = ChampagneGold)
                } else {
                    Text(
                        text = cropSession.errorMessage ?: "Select a tile photo from gallery.",
                        color = StoneGray,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            return
        }

        val previewBitmap = cropSession.croppedPreview

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (previewBitmap != null) {
                // Exact 100%-fidelity warped tile preview
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "EXACT PERSPECTIVE RESULT",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurface,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Cropped tile exact sample",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${previewBitmap.width} × ${previewBitmap.height} px • 100% original sample texture",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray
                    )
                }
            } else {
                // Interactive 4-corner perspective quad overlay with precision zoom loupe
                InteractivePerspectiveQuadCanvas(
                    bitmap = sourceBitmap,
                    quad = cropSession.quad,
                    activeHandleIndex = activeHandleIndex,
                    dragTouchPoint = dragTouchPoint,
                    onActiveHandleChange = { index, offset ->
                        activeHandleIndex = index
                        dragTouchPoint = offset
                    },
                    onQuadChange = onUpdateQuad
                )
            }

            if (cropSession.isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ChampagneGold)
                }
            }
        }

        // Single-Tile Overlap Isolation Strip (if another tile overlaps a corner in the sample photo)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LayersClear,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Overlapping tile corner isolation (optional)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmIvory
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val options = listOf(
                    OverlapCorner.NONE to "Pure",
                    OverlapCorner.TOP_LEFT to "TL",
                    OverlapCorner.TOP_RIGHT to "TR",
                    OverlapCorner.BOTTOM_RIGHT to "BR",
                    OverlapCorner.BOTTOM_LEFT to "BL"
                )
                options.forEach { (corner, label) ->
                    FilterChip(
                        selected = cropSession.occludedCorner == corner,
                        onClick = { onSelectOccludedCorner(corner) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianOnGold,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = StoneGray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = cropSession.occludedCorner == corner,
                            borderColor = ObsidianHairline,
                            selectedBorderColor = ChampagneGold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (previewBitmap == null) {
                    OutlinedButton(
                        onClick = onGeneratePreview,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("cropper_preview_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold)
                    ) {
                        Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Preview Exact Cut")
                    }
                } else {
                    OutlinedButton(
                        onClick = onClearPreview,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("cropper_adjust_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                    ) {
                        Text("Adjust Corners")
                    }
                }

                Button(
                    onClick = onConfirmCrop,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cropper_confirm_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianOnGold
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use Exact Tile")
                }
            }
        }
    }
}

@Composable
private fun InteractivePerspectiveQuadCanvas(
    bitmap: Bitmap,
    quad: NormalizedCornerQuad,
    activeHandleIndex: Int,
    dragTouchPoint: Offset?,
    onActiveHandleChange: (Int, Offset?) -> Unit,
    onQuadChange: (NormalizedCornerQuad) -> Unit
) {
    val imageAspect = (bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f))
        .coerceIn(0.35f, 2.5f)
    val density = LocalDensity.current
    val hitRadiusPx = with(density) { 44.dp.toPx() }
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface),
        contentAlignment = Alignment.Center
    ) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val containerAspect = boxW / boxH.coerceAtLeast(1f)
        val (imgW, imgH) = if (imageAspect > containerAspect) {
            boxW to (boxW / imageAspect)
        } else {
            (boxH * imageAspect) to boxH
        }
        val imgLeft = (boxW - imgW) / 2f
        val imgTop = (boxH - imgH) / 2f

        fun toCanvas(pt: Pair<Float, Float>): Offset =
            Offset(imgLeft + pt.first * imgW, imgTop + pt.second * imgH)

        fun toNorm(offset: Offset): Pair<Float, Float> =
            ((offset.x - imgLeft) / imgW).coerceIn(0f, 1f) to
                ((offset.y - imgTop) / imgH).coerceIn(0f, 1f)

        var currentQuad by remember(quad) { mutableStateOf(quad) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(imgW, imgH) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val pts = listOf(
                                toCanvas(currentQuad.topLeft),
                                toCanvas(currentQuad.topRight),
                                toCanvas(currentQuad.bottomRight),
                                toCanvas(currentQuad.bottomLeft)
                            )
                            val nearest = pts.withIndex().minByOrNull { (_, p) ->
                                hypot(p.x - startOffset.x, p.y - startOffset.y)
                            }
                            if (nearest != null && hypot(
                                    nearest.value.x - startOffset.x,
                                    nearest.value.y - startOffset.y
                                ) <= hitRadiusPx
                            ) {
                                onActiveHandleChange(nearest.index, startOffset)
                            } else {
                                onActiveHandleChange(-1, null)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            if (activeHandleIndex in 0..3) {
                                change.consume()
                                val currentPts = listOf(
                                    currentQuad.topLeft,
                                    currentQuad.topRight,
                                    currentQuad.bottomRight,
                                    currentQuad.bottomLeft
                                )
                                val oldCanvas = toCanvas(currentPts[activeHandleIndex])
                                val newCanvas = Offset(
                                    (oldCanvas.x + dragAmount.x).coerceIn(imgLeft, imgLeft + imgW),
                                    (oldCanvas.y + dragAmount.y).coerceIn(imgTop, imgTop + imgH)
                                )
                                val newNorm = toNorm(newCanvas)
                                val updated = when (activeHandleIndex) {
                                    0 -> currentQuad.copy(topLeft = newNorm)
                                    1 -> currentQuad.copy(topRight = newNorm)
                                    2 -> currentQuad.copy(bottomRight = newNorm)
                                    else -> currentQuad.copy(bottomLeft = newNorm)
                                }
                                currentQuad = updated
                                onActiveHandleChange(activeHandleIndex, newCanvas)
                                onQuadChange(updated)
                            }
                        },
                        onDragEnd = {
                            onActiveHandleChange(-1, null)
                        },
                        onDragCancel = {
                            onActiveHandleChange(-1, null)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawImage(
                    image = imageBitmap,
                    dstOffset = IntOffset(imgLeft.roundToInt(), imgTop.roundToInt()),
                    dstSize = IntSize(imgW.roundToInt(), imgH.roundToInt())
                )

                val p0 = toCanvas(currentQuad.topLeft)
                val p1 = toCanvas(currentQuad.topRight)
                val p2 = toCanvas(currentQuad.bottomRight)
                val p3 = toCanvas(currentQuad.bottomLeft)

                // Darken outside the tile quad
                val fullRect = Path().apply {
                    addRect(androidx.compose.ui.geometry.Rect(imgLeft, imgTop, imgLeft + imgW, imgTop + imgH))
                }
                val quadPath = Path().apply {
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                val outerMask = Path().apply {
                    op(fullRect, quadPath, androidx.compose.ui.graphics.PathOperation.Difference)
                }
                drawPath(outerMask, Color.Black.copy(alpha = 0.58f))

                // Subtle 3x3 internal architectural alignment grid inside quad
                for (i in 1..2) {
                    val t = i / 3f
                    val topPt = Offset(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t)
                    val botPt = Offset(p3.x + (p2.x - p3.x) * t, p3.y + (p2.y - p3.y) * t)
                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.35f),
                        start = topPt,
                        end = botPt,
                        strokeWidth = 1.dp.toPx()
                    )
                    val leftPt = Offset(p0.x + (p3.x - p0.x) * t, p0.y + (p3.y - p0.y) * t)
                    val rightPt = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.35f),
                        start = leftPt,
                        end = rightPt,
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Quad perimeter
                drawPath(
                    path = quadPath,
                    color = ChampagneGold,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Corner handles
                listOf(p0, p1, p2, p3).forEachIndexed { idx, pt ->
                    val isActive = idx == activeHandleIndex
                    val outerRadius = if (isActive) 18.dp.toPx() else 14.dp.toPx()
                    drawCircle(
                        color = ObsidianBg.copy(alpha = 0.85f),
                        radius = outerRadius,
                        center = pt
                    )
                    drawCircle(
                        color = if (isActive) Color(0xFFF5DDA6) else ChampagneGold,
                        radius = outerRadius,
                        center = pt,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = WarmIvory,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                }

                // Precision zoom loupe in top corner when dragging
                if (activeHandleIndex in 0..3 && dragTouchPoint != null) {
                    val normPt = when (activeHandleIndex) {
                        0 -> currentQuad.topLeft
                        1 -> currentQuad.topRight
                        2 -> currentQuad.bottomRight
                        else -> currentQuad.bottomLeft
                    }
                    val loupeSize = 112.dp.toPx()
                    val loupeMargin = 16.dp.toPx()
                    val loupeOnRight = normPt.first < 0.5f
                    val loupeLeft = if (loupeOnRight) size.width - loupeSize - loupeMargin else loupeMargin
                    val loupeTop = loupeMargin

                    val srcCenterX = (normPt.first * bitmap.width).roundToInt()
                    val srcCenterY = (normPt.second * bitmap.height).roundToInt()
                    val srcCropHalf = (minOf(bitmap.width, bitmap.height) * 0.08f).roundToInt().coerceAtLeast(32)
                    val srcX = (srcCenterX - srcCropHalf).coerceIn(0, (bitmap.width - srcCropHalf * 2).coerceAtLeast(0))
                    val srcY = (srcCenterY - srcCropHalf).coerceIn(0, (bitmap.height - srcCropHalf * 2).coerceAtLeast(0))
                    val srcW = (srcCropHalf * 2).coerceAtMost(bitmap.width - srcX).coerceAtLeast(1)
                    val srcH = (srcCropHalf * 2).coerceAtMost(bitmap.height - srcY).coerceAtLeast(1)

                    drawImage(
                        image = imageBitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcW, srcH),
                        dstOffset = IntOffset(loupeLeft.roundToInt(), loupeTop.roundToInt()),
                        dstSize = IntSize(loupeSize.roundToInt(), loupeSize.roundToInt())
                    )
                    drawRect(
                        color = ChampagneGold,
                        topLeft = Offset(loupeLeft, loupeTop),
                        size = androidx.compose.ui.geometry.Size(loupeSize, loupeSize),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Crosshair
                    val cx = loupeLeft + loupeSize / 2f
                    val cy = loupeTop + loupeSize / 2f
                    drawLine(
                        color = ChampagneGold,
                        start = Offset(cx - 14.dp.toPx(), cy),
                        end = Offset(cx + 14.dp.toPx(), cy),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawLine(
                        color = ChampagneGold,
                        start = Offset(cx, cy - 14.dp.toPx()),
                        end = Offset(cx, cy + 14.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }
        }
    }
}

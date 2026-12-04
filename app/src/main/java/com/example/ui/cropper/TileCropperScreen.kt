package com.example.ui.cropper

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Transform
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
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
    var isRectangleLocked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar with mode switch (Rectangle vs 4-Corner Perspective)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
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
                        text = "Crop Tile Sample",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                    Text(
                        text = if (dimensionHint.isNotBlank()) "Ratio: $dimensionHint" else "Drag corners or box",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = {
                        isRectangleLocked = !isRectangleLocked
                        if (isRectangleLocked) {
                            val minX = minOf(cropSession.quad.topLeft.first, cropSession.quad.bottomLeft.first)
                            val maxX = maxOf(cropSession.quad.topRight.first, cropSession.quad.bottomRight.first)
                            val minY = minOf(cropSession.quad.topLeft.second, cropSession.quad.topRight.second)
                            val maxY = maxOf(cropSession.quad.bottomLeft.second, cropSession.quad.bottomRight.second)
                            onUpdateQuad(
                                NormalizedCornerQuad(
                                    topLeft = minX to minY,
                                    topRight = maxX to minY,
                                    bottomRight = maxX to maxY,
                                    bottomLeft = minX to maxY
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isRectangleLocked) ChampagneGold else ObsidianSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isRectangleLocked) Icons.Default.CropFree else Icons.Default.Transform,
                            contentDescription = "Toggle crop mode",
                            tint = if (isRectangleLocked) ObsidianOnGold else ChampagneGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isRectangleLocked) "Rect" else "Perspective",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isRectangleLocked) ObsidianOnGold else WarmIvory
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
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (previewBitmap != null) {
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
                        text = "${previewBitmap.width} × ${previewBitmap.height} px • 100% original sample",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray
                    )
                }
            } else {
                InteractivePerspectiveQuadCanvas(
                    bitmap = sourceBitmap,
                    quad = cropSession.quad,
                    isRectangleLocked = isRectangleLocked,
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 16.dp, vertical = 10.dp)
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
                    text = "Corner overlap isolation (if stacked tile)",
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
                        enabled = !cropSession.isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("cropper_preview_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold)
                    ) {
                        Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Preview Cut")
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
                        Text("Adjust Frame")
                    }
                }

                Button(
                    onClick = onConfirmCrop,
                    enabled = !cropSession.isProcessing,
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
    isRectangleLocked: Boolean,
    onQuadChange: (NormalizedCornerQuad) -> Unit
) {
    val imageAspect = (bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f))
        .coerceIn(0.25f, 3.0f)
    val density = LocalDensity.current
    val hitRadiusPx = with(density) { 56.dp.toPx() }
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

    val latestOnQuadChange by rememberUpdatedState(onQuadChange)
    val latestIsRectLocked by rememberUpdatedState(isRectangleLocked)

    var localQuad by remember(quad) { mutableStateOf(quad) }
    // -1 = none, 0..3 = corners, 99 = drag entire frame
    var activeTarget by remember { mutableIntStateOf(-1) }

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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(imgW, imgH) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val pts = listOf(
                                toCanvas(localQuad.topLeft),
                                toCanvas(localQuad.topRight),
                                toCanvas(localQuad.bottomRight),
                                toCanvas(localQuad.bottomLeft)
                            )
                            val nearest = pts.withIndex().minByOrNull { (_, p) ->
                                hypot(p.x - startOffset.x, p.y - startOffset.y)
                            }
                            activeTarget = if (nearest != null && hypot(
                                    nearest.value.x - startOffset.x,
                                    nearest.value.y - startOffset.y
                                ) <= hitRadiusPx
                            ) {
                                nearest.index
                            } else {
                                // Check if user touched inside bounding box to pan the whole frame
                                val minX = pts.minOf { it.x }
                                val maxX = pts.maxOf { it.x }
                                val minY = pts.minOf { it.y }
                                val maxY = pts.maxOf { it.y }
                                if (startOffset.x in minX..maxX && startOffset.y in minY..maxY) 99 else -1
                            }
                        },
                        onDrag = { change, dragAmount ->
                            if (activeTarget == -1) return@detectDragGestures
                            change.consume()

                            if (activeTarget == 99) {
                                val dx = dragAmount.x / imgW
                                val dy = dragAmount.y / imgH
                                val pts = listOf(
                                    localQuad.topLeft,
                                    localQuad.topRight,
                                    localQuad.bottomRight,
                                    localQuad.bottomLeft
                                )
                                val minX = pts.minOf { it.first }
                                val maxX = pts.maxOf { it.first }
                                val minY = pts.minOf { it.second }
                                val maxY = pts.maxOf { it.second }
                                val clampedDx = dx.coerceIn(-minX, 1f - maxX)
                                val clampedDy = dy.coerceIn(-minY, 1f - maxY)
                                val shifted = NormalizedCornerQuad(
                                    topLeft = (localQuad.topLeft.first + clampedDx) to (localQuad.topLeft.second + clampedDy),
                                    topRight = (localQuad.topRight.first + clampedDx) to (localQuad.topRight.second + clampedDy),
                                    bottomRight = (localQuad.bottomRight.first + clampedDx) to (localQuad.bottomRight.second + clampedDy),
                                    bottomLeft = (localQuad.bottomLeft.first + clampedDx) to (localQuad.bottomLeft.second + clampedDy)
                                )
                                localQuad = shifted
                                latestOnQuadChange(shifted)
                                return@detectDragGestures
                            }

                            val currentPts = listOf(
                                localQuad.topLeft,
                                localQuad.topRight,
                                localQuad.bottomRight,
                                localQuad.bottomLeft
                            )
                            val oldCanvas = toCanvas(currentPts[activeTarget])
                            val newCanvas = Offset(
                                (oldCanvas.x + dragAmount.x).coerceIn(imgLeft, imgLeft + imgW),
                                (oldCanvas.y + dragAmount.y).coerceIn(imgTop, imgTop + imgH)
                            )
                            val (nx, ny) = toNorm(newCanvas)

                            val updated = if (latestIsRectLocked) {
                                val minGap = 0.08f
                                when (activeTarget) {
                                    0 -> {
                                        val cx = nx.coerceAtMost(localQuad.topRight.first - minGap)
                                        val cy = ny.coerceAtMost(localQuad.bottomLeft.second - minGap)
                                        localQuad.copy(
                                            topLeft = cx to cy,
                                            topRight = localQuad.topRight.first to cy,
                                            bottomLeft = cx to localQuad.bottomLeft.second
                                        )
                                    }
                                    1 -> {
                                        val cx = nx.coerceAtLeast(localQuad.topLeft.first + minGap)
                                        val cy = ny.coerceAtMost(localQuad.bottomRight.second - minGap)
                                        localQuad.copy(
                                            topRight = cx to cy,
                                            topLeft = localQuad.topLeft.first to cy,
                                            bottomRight = cx to localQuad.bottomRight.second
                                        )
                                    }
                                    2 -> {
                                        val cx = nx.coerceAtLeast(localQuad.bottomLeft.first + minGap)
                                        val cy = ny.coerceAtLeast(localQuad.topRight.second + minGap)
                                        localQuad.copy(
                                            bottomRight = cx to cy,
                                            topRight = cx to localQuad.topRight.second,
                                            bottomLeft = localQuad.bottomLeft.first to cy
                                        )
                                    }
                                    else -> {
                                        val cx = nx.coerceAtMost(localQuad.bottomRight.first - minGap)
                                        val cy = ny.coerceAtLeast(localQuad.topLeft.second + minGap)
                                        localQuad.copy(
                                            bottomLeft = cx to cy,
                                            topLeft = cx to localQuad.topLeft.second,
                                            bottomRight = localQuad.bottomRight.first to cy
                                        )
                                    }
                                }
                            } else {
                                when (activeTarget) {
                                    0 -> localQuad.copy(topLeft = nx to ny)
                                    1 -> localQuad.copy(topRight = nx to ny)
                                    2 -> localQuad.copy(bottomRight = nx to ny)
                                    else -> localQuad.copy(bottomLeft = nx to ny)
                                }
                            }

                            localQuad = updated
                            latestOnQuadChange(updated)
                        },
                        onDragEnd = { activeTarget = -1 },
                        onDragCancel = { activeTarget = -1 }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawImage(
                    image = imageBitmap,
                    dstOffset = IntOffset(imgLeft.roundToInt(), imgTop.roundToInt()),
                    dstSize = IntSize(imgW.roundToInt(), imgH.roundToInt())
                )

                val p0 = toCanvas(localQuad.topLeft)
                val p1 = toCanvas(localQuad.topRight)
                val p2 = toCanvas(localQuad.bottomRight)
                val p3 = toCanvas(localQuad.bottomLeft)

                val fullRect = Path().apply {
                    addRect(Rect(imgLeft, imgTop, imgLeft + imgW, imgTop + imgH))
                }
                val quadPath = Path().apply {
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                val outerMask = Path().apply {
                    op(fullRect, quadPath, PathOperation.Difference)
                }
                drawPath(outerMask, Color.Black.copy(alpha = 0.58f))

                for (i in 1..2) {
                    val t = i / 3f
                    val topPt = Offset(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t)
                    val botPt = Offset(p3.x + (p2.x - p3.x) * t, p3.y + (p2.y - p3.y) * t)
                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.4f),
                        start = topPt,
                        end = botPt,
                        strokeWidth = 1.dp.toPx()
                    )
                    val leftPt = Offset(p0.x + (p3.x - p0.x) * t, p0.y + (p3.y - p0.y) * t)
                    val rightPt = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.4f),
                        start = leftPt,
                        end = rightPt,
                        strokeWidth = 1.dp.toPx()
                    )
                }

                drawPath(
                    path = quadPath,
                    color = ChampagneGold,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )

                listOf(p0, p1, p2, p3).forEachIndexed { idx, pt ->
                    val isActive = idx == activeTarget
                    val outerRadius = if (isActive) 20.dp.toPx() else 15.dp.toPx()
                    drawCircle(
                        color = ObsidianBg.copy(alpha = 0.88f),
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
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                }

                // Precision zoom loupe when dragging any corner handle
                if (activeTarget in 0..3) {
                    val normPt = when (activeTarget) {
                        0 -> localQuad.topLeft
                        1 -> localQuad.topRight
                        2 -> localQuad.bottomRight
                        else -> localQuad.bottomLeft
                    }
                    val loupeSize = 112.dp.toPx()
                    val loupeMargin = 14.dp.toPx()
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

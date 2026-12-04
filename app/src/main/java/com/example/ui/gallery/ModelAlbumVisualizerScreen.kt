package com.example.ui.gallery

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.ViewInAr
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import com.example.data.local.TileAlbumPhotoEntity
import com.example.data.local.TileModelWithAlbum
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
import kotlin.math.roundToInt

private enum class ModelViewMode {
    ALBUM_SCROLL,
    SURFACE_3D
}

@Composable
fun ModelAlbumVisualizerScreen(
    item: TileModelWithAlbum,
    onAddAlbumPhotos: (List<Uri>) -> Unit,
    onCropPhotoIntoAlbum: (Uri) -> Unit,
    onDeleteAlbumPhoto: (TileAlbumPhotoEntity) -> Unit,
    onOpenZIndexStudio: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var viewMode by remember { mutableStateOf(ModelViewMode.ALBUM_SCROLL) }
    var pureCleanMode by remember { mutableStateOf(false) }

    // 3D Surface Visualizer parameters
    var gridColumns by remember { mutableIntStateOf(3) }
    var tiltDegrees by remember { mutableFloatStateOf(36f) }
    var groutDp by remember { mutableFloatStateOf(3f) }
    var groutColorIndex by remember { mutableIntStateOf(0) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(12)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddAlbumPhotos(uris)
        }
    }

    val singleCropPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCropPhotoIntoAlbum(uri)
        }
    }

    val photos = remember(item.albumPhotos, item.model.croppedTilePath) {
        if (item.albumPhotos.isEmpty()) {
            listOf(
                TileAlbumPhotoEntity(
                    id = -1L,
                    tileModelId = item.model.id,
                    imagePath = item.model.croppedTilePath,
                    caption = "Original Sample",
                    isCroppedSample = true
                )
            )
        } else {
            item.albumPhotos.sortedBy { it.sortOrder }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pureCleanMode = !pureCleanMode
            }
    ) {
        when (viewMode) {
            ModelViewMode.ALBUM_SCROLL -> {
                val pagerState = rememberPagerState(pageCount = { photos.size })
                val density = LocalDensity.current.density

                Box(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(
                            horizontal = if (pureCleanMode) 0.dp else 20.dp
                        ),
                        pageSpacing = if (pureCleanMode) 0.dp else 12.dp,
                        beyondViewportPageCount = 2,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("model_album_pager")
                    ) { page ->
                        val photo = photos[page]
                        val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                        val scale = if (pureCleanMode) 1f else lerp(0.88f, 1f, 1f - absOffset)
                        val rotY = if (pureCleanMode) 0f else (pageOffset * -10f).coerceIn(-14f, 14f)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = if (pureCleanMode) 0.dp else 88.dp,
                                    bottom = if (pureCleanMode) 0.dp else 118.dp
                                )
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationY = rotY
                                    cameraDistance = 14f * density
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = File(photo.imagePath),
                                contentDescription = photo.caption.ifBlank { item.model.name },
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(if (pureCleanMode) 0.dp else 18.dp))
                            )
                        }
                    }

                    // Page indicator pills
                    if (photos.size > 1 && !pureCleanMode) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 84.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            photos.forEachIndexed { idx, _ ->
                                val active = idx == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .height(4.dp)
                                        .width(if (active) 22.dp else 6.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (active) ChampagneGold else ObsidianHairline)
                                )
                            }
                        }
                    }

                    // Delete non-primary album photo button (only in edit/controls visible mode)
                    val currentPhoto = photos.getOrNull(pagerState.currentPage)
                    if (!pureCleanMode && currentPhoto != null && !currentPhoto.isCroppedSample && currentPhoto.id > 0) {
                        IconButton(
                            onClick = { onDeleteAlbumPhoto(currentPhoto) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .statusBarsPadding()
                                .padding(top = 64.dp, end = 16.dp)
                                .clip(CircleShape)
                                .background(ObsidianSurfaceElevated.copy(alpha = 0.8f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove photo from album",
                                tint = StoneGray
                            )
                        }
                    }
                }
            }

            ModelViewMode.SURFACE_3D -> {
                val groutColors = listOf(
                    Color(0xFF1A1B1E), // Charcoal Grout
                    Color(0xFF56534C), // Concrete Stone
                    Color(0xFF9E9281), // Warm Sand
                    Color(0xFF0A0A0B)  // Seamless Dark
                )
                val tileBitmap = remember(item.model.croppedTilePath) {
                    runCatching {
                        BitmapFactory.decodeFile(item.model.croppedTilePath)?.asImageBitmap()
                    }.getOrNull()
                }
                val density = LocalDensity.current.density

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF191B20), ObsidianBg)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (tileBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(420.dp)
                                .graphicsLayer {
                                    rotationX = tiltDegrees
                                    cameraDistance = 14f * density
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val groutColor = groutColors[groutColorIndex]
                                drawRect(color = groutColor)

                                val groutPx = groutDp.dp.toPx()
                                val cols = gridColumns.coerceIn(1, 7)
                                val cellW = (size.width - groutPx * (cols + 1)) / cols
                                val tileAspect = item.model.aspectRatio.coerceIn(0.25f, 4f)
                                val cellH = (cellW / tileAspect).coerceAtLeast(16f)
                                val rows = ((size.height - groutPx) / (cellH + groutPx)).toInt() + 2

                                for (r in 0 until rows) {
                                    for (c in 0 until cols) {
                                        val left = groutPx + c * (cellW + groutPx)
                                        val top = groutPx + r * (cellH + groutPx)
                                        drawImage(
                                            image = tileBitmap,
                                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                                            dstSize = IntSize(cellW.roundToInt().coerceAtLeast(1), cellH.roundToInt().coerceAtLeast(1))
                                        )
                                    }
                                }

                                // Subtle architectural studio sheen
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.08f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.22f)
                                        ),
                                        start = Offset.Zero,
                                        end = Offset(size.width, size.height)
                                    ),
                                    size = Size(size.width, size.height)
                                )
                            }
                        }
                    }

                    // Compact dark controls at bottom for 3D Visualizer
                    if (!pureCleanMode) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianSurface.copy(alpha = 0.92f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 78.dp)
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "3D Angle ${tiltDegrees.roundToInt()}°  •  Grid ${gridColumns}×",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        groutColors.forEachIndexed { idx, color ->
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                                    .border(
                                                        width = if (groutColorIndex == idx) 2.dp else 1.dp,
                                                        color = if (groutColorIndex == idx) ChampagneGold else ObsidianHairline,
                                                        shape = CircleShape
                                                    )
                                                    .clickable { groutColorIndex = idx }
                                            )
                                        }
                                    }
                                }
                                Slider(
                                    value = tiltDegrees,
                                    onValueChange = { tiltDegrees = it },
                                    valueRange = 0f..58f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = ChampagneGold,
                                        activeTrackColor = ChampagneGold,
                                        inactiveTrackColor = ObsidianHairline
                                    )
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Scale", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                                    Slider(
                                        value = gridColumns.toFloat(),
                                        onValueChange = { gridColumns = it.roundToInt() },
                                        valueRange = 1f..6f,
                                        steps = 4,
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = WarmIvory,
                                            activeTrackColor = WarmIvory,
                                            inactiveTrackColor = ObsidianHairline
                                        )
                                    )
                                    Text("Grout", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                                    Slider(
                                        value = groutDp,
                                        onValueChange = { groutDp = it },
                                        valueRange = 0f..8f,
                                        modifier = Modifier.weight(0.8f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = StoneGray,
                                            activeTrackColor = StoneGray,
                                            inactiveTrackColor = ObsidianHairline
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Translucent Top Overlay (toggles cleanly off on tap for 100% pure visualizer look)
        AnimatedVisibility(
            visible = !pureCleanMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(ObsidianBg.copy(alpha = 0.92f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("album_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Gallery",
                            tint = WarmIvory
                        )
                    }
                    Column {
                        Text(
                            text = item.model.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val finitionsStr = item.model.effectiveFinitions().joinToString(" / ")
                        val specs = listOf(
                            item.model.dimension,
                            item.model.color,
                            item.model.factory,
                            finitionsStr
                        ).filter { it.isNotBlank() }.joinToString(" • ")
                        Text(
                            text = specs,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Album / 3D Surface mode toggle
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        val isAlbum = viewMode == ModelViewMode.ALBUM_SCROLL
                        Surface(
                            onClick = { viewMode = ModelViewMode.ALBUM_SCROLL },
                            shape = RoundedCornerShape(50),
                            color = if (isAlbum) ChampagneGold else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Album",
                                    tint = if (isAlbum) ObsidianOnGold else StoneGray,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Album",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isAlbum) ObsidianOnGold else StoneGray
                                )
                            }
                        }
                        Surface(
                            onClick = { viewMode = ModelViewMode.SURFACE_3D },
                            shape = RoundedCornerShape(50),
                            color = if (!isAlbum) ChampagneGold else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ViewInAr,
                                    contentDescription = "3D Surface",
                                    tint = if (!isAlbum) ObsidianOnGold else StoneGray,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "3D",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (!isAlbum) ObsidianOnGold else StoneGray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Translucent Bottom Action Bar (Add photos to this model's album / Crop / Z-Index Studio)
        AnimatedVisibility(
            visible = !pureCleanMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.94f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        multiPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("album_add_photos_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Add album photos",
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Add Photos",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmIvory,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = {
                        singleCropPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("album_crop_sample_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Crop,
                            contentDescription = "Crop into album",
                            tint = WarmIvory,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Crop Cut",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmIvory,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onOpenZIndexStudio,
                    shape = RoundedCornerShape(12.dp),
                    color = ChampagneGold,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("album_z_studio_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "Z-Index Stack",
                            tint = ObsidianOnGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Z-Layer",
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

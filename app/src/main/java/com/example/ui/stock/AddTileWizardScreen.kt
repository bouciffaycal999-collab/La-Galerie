package com.example.ui.stock

import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FilterAttributeEntity
import com.example.data.local.FilterCategory
import com.example.ui.AddTileWizardDraft
import com.example.ui.CropSessionState
import com.example.ui.WizardStep
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.ObsidianOnGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory

private val WIZARD_SWATCHES = listOf(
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
fun AddTileWizardScreen(
    draft: AddTileWizardDraft,
    cropSession: CropSessionState,
    attributes: List<FilterAttributeEntity>,
    onSetStep: (WizardStep) -> Unit,
    onPickPhotoForCrop: (Uri) -> Unit,
    onReopenCropper: () -> Unit,
    onAddExtraAlbumUris: (List<Uri>) -> Unit,
    onSelectFactory: (String) -> Unit,
    onSelectDimension: (String) -> Unit,
    onToggleFinition: (String) -> Unit,
    onAddNewFinition: (String) -> Unit,
    onSelectColor: (String, Long?) -> Unit,
    onUpdateModelName: (String) -> Unit,
    onSaveArticle: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler {
        val prev = WizardStep.entries.getOrNull(draft.step.ordinal - 1)
        if (prev != null) onSetStep(prev) else onClose()
    }

    val primaryPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhotoForCrop(uri)
    }

    val extraAlbumPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) onAddExtraAlbumUris(uris)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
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
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header + Progress Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val prev = WizardStep.entries.getOrNull(draft.step.ordinal - 1)
                        if (prev != null) onSetStep(prev) else onClose()
                    },
                    modifier = Modifier.testTag("wizard_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = WarmIvory
                    )
                }
                Column {
                    Text(
                        text = "STEP ${draft.step.stepNumber} OF ${WizardStep.entries.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = draft.step.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory
                    )
                }
            }

            Surface(
                onClick = onClose,
                shape = RoundedCornerShape(50),
                color = ObsidianSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline)
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = StoneGray,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { draft.step.stepNumber.toFloat() / WizardStep.entries.size.toFloat() },
            color = ChampagneGold,
            trackColor = ObsidianHairline,
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
        )

        // Live selection breadcrumb pills (clickable to jump back to any step)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(WizardStep.entries) { step ->
                val active = draft.step == step
                val label = when (step) {
                    WizardStep.PHOTO_AND_CROP -> if (cropSession.sourceBitmap != null) "Photo ✓" else "1. Photo"
                    WizardStep.FACTORY -> draft.factory.ifBlank { "2. Factory" }
                    WizardStep.DIMENSION -> draft.dimension.ifBlank { "3. Dimension" }
                    WizardStep.FINITION -> if (draft.finitions.isEmpty()) "4. Finition" else draft.finitions.joinToString("+")
                    WizardStep.COLOR_AND_SAVE -> draft.color.ifBlank { "5. Color" }
                }
                Surface(
                    onClick = { onSetStep(step) },
                    shape = RoundedCornerShape(50),
                    color = if (active) ChampagneGold else ObsidianSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (active) ChampagneGold else ObsidianHairline
                    )
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) ObsidianOnGold else WarmIvory,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Step Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            when (draft.step) {
                WizardStep.PHOTO_AND_CROP -> {
                    Text(
                        text = "Pick your tile sample photo and crop it cleanly.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = StoneGray
                    )
                    Spacer(Modifier.height(14.dp))

                    val previewBmp = cropSession.croppedPreview ?: cropSession.sourceBitmap
                    Surface(
                        onClick = {
                            if (previewBmp == null) {
                                primaryPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                onReopenCropper()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (previewBmp != null) ChampagneGold else ObsidianHairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .testTag("wizard_pick_crop_card")
                    ) {
                        if (previewBmp != null) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    bitmap = previewBmp.asImageBitmap(),
                                    contentDescription = "Cropped tile sample",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianBg.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.Crop, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                        Text("Adjust Crop", style = MaterialTheme.typography.labelMedium, color = WarmIvory)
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
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Pick Photo & Crop Tile",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmIvory
                                )
                                Text(
                                    text = "From device gallery (offline)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StoneGray
                                )
                            }
                        }
                    }

                    if (previewBmp != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    primaryPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Change Photo")
                            }
                            OutlinedButton(
                                onClick = {
                                    extraAlbumPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (draft.extraAlbumUris.isEmpty()) "+ Album Photos"
                                    else "${draft.extraAlbumUris.size} Extra"
                                )
                            }
                        }
                    }
                }

                WizardStep.FACTORY -> {
                    val knownFactories = attributes.filter { it.category == FilterCategory.FACTORY }
                    var newFactoryText by remember { mutableStateOf("") }

                    Text(
                        text = if (knownFactories.isNotEmpty()) {
                            "Choose a known factory or add a new one:"
                        } else {
                            "Enter your first factory (it will be proposed automatically next time):"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = StoneGray
                    )
                    Spacer(Modifier.height(14.dp))

                    if (knownFactories.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            knownFactories.forEach { attr ->
                                val selected = draft.factory.equals(attr.name, ignoreCase = true)
                                Surface(
                                    onClick = { onSelectFactory(attr.name) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) ChampagneGold else ObsidianHairline
                                    ),
                                    modifier = Modifier.testTag("wizard_factory_chip_${attr.id}")
                                ) {
                                    Text(
                                        text = attr.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) ObsidianOnGold else WarmIvory,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    Text(
                        text = "New / Autre Factory",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newFactoryText,
                            onValueChange = { newFactoryText = it },
                            placeholder = { Text("e.g. BCRAM", color = StoneGray) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_new_factory_input")
                        )
                        Button(
                            onClick = {
                                if (newFactoryText.isNotBlank()) {
                                    onSelectFactory(newFactoryText)
                                }
                            },
                            enabled = newFactoryText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianOnGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("wizard_new_factory_add")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Use")
                        }
                    }
                }

                WizardStep.DIMENSION -> {
                    val knownDimensions = attributes.filter { it.category == FilterCategory.DIMENSION }
                    var newDimText by remember { mutableStateOf("") }

                    Text(
                        text = if (knownDimensions.isNotEmpty()) {
                            "Choose a known dimension or add a new one:"
                        } else {
                            "Add a dimension (saved for future articles & filters):"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = StoneGray
                    )
                    Spacer(Modifier.height(14.dp))

                    if (knownDimensions.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            knownDimensions.forEach { attr ->
                                val selected = draft.dimension.equals(attr.name, ignoreCase = true)
                                Surface(
                                    onClick = { onSelectDimension(attr.name) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) ChampagneGold else ObsidianHairline
                                    ),
                                    modifier = Modifier.testTag("wizard_dim_chip_${attr.id}")
                                ) {
                                    Text(
                                        text = attr.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) ObsidianOnGold else WarmIvory,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    Text(
                        text = "New / Autre Dimension",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newDimText,
                            onValueChange = { newDimText = it },
                            placeholder = { Text("e.g. 60x120 cm", color = StoneGray) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_new_dim_input")
                        )
                        Button(
                            onClick = {
                                if (newDimText.isNotBlank()) {
                                    onSelectDimension(newDimText)
                                }
                            },
                            enabled = newDimText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianOnGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("wizard_new_dim_add")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Use")
                        }
                    }
                }

                WizardStep.FINITION -> {
                    val knownFinitions = attributes.filter { it.category == FilterCategory.FINITION }
                    var newFinitionText by remember { mutableStateOf("") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select up to 3 finitions:",
                            style = MaterialTheme.typography.bodyLarge,
                            color = StoneGray
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "${draft.finitions.size} / 3",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    if (knownFinitions.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            knownFinitions.forEach { attr ->
                                val selected = draft.finitions.any { it.equals(attr.name, ignoreCase = true) }
                                Surface(
                                    onClick = { onToggleFinition(attr.name) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) ChampagneGold else ObsidianHairline
                                    ),
                                    modifier = Modifier.testTag("wizard_fin_chip_${attr.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = ObsidianOnGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = attr.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) ObsidianOnGold else WarmIvory
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    Text(
                        text = "New / Autre Finition",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newFinitionText,
                            onValueChange = { newFinitionText = it },
                            placeholder = { Text("e.g. Matte, Rectified, R11", color = StoneGray) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_new_fin_input")
                        )
                        Button(
                            onClick = {
                                if (newFinitionText.isNotBlank()) {
                                    onAddNewFinition(newFinitionText)
                                    newFinitionText = ""
                                }
                            },
                            enabled = newFinitionText.isNotBlank() && draft.finitions.size < 3,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianOnGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("wizard_new_fin_add")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }

                WizardStep.COLOR_AND_SAVE -> {
                    val knownColors = attributes.filter { it.category == FilterCategory.COLOR }
                    var newColorText by remember { mutableStateOf("") }
                    var selectedSwatch by remember { mutableStateOf(WIZARD_SWATCHES.first()) }

                    Text(
                        text = if (knownColors.isNotEmpty()) {
                            "Choose a known color or add a new one:"
                        } else {
                            "Add a color (saved for future proposals & filters):"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = StoneGray
                    )
                    Spacer(Modifier.height(12.dp))

                    if (knownColors.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            knownColors.forEach { attr ->
                                val selected = draft.color.equals(attr.name, ignoreCase = true)
                                Surface(
                                    onClick = { onSelectColor(attr.name, attr.colorHex) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) ChampagneGold else ObsidianHairline
                                    ),
                                    modifier = Modifier.testTag("wizard_color_chip_${attr.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (attr.colorHex != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(13.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(attr.colorHex))
                                                    .border(0.8.dp, WarmIvory.copy(alpha = 0.5f), CircleShape)
                                            )
                                        }
                                        Text(
                                            text = attr.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) ObsidianOnGold else WarmIvory
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }

                    Text(
                        text = "New Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(WIZARD_SWATCHES) { hex ->
                            val chosen = selectedSwatch == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (chosen) 2.5.dp else 1.dp,
                                        color = if (chosen) ChampagneGold else ObsidianHairline,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedSwatch = hex }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newColorText,
                            onValueChange = { newColorText = it },
                            placeholder = { Text("e.g. Ivory Vein", color = StoneGray) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wizard_new_color_input")
                        )
                        Button(
                            onClick = {
                                if (newColorText.isNotBlank()) {
                                    onSelectColor(newColorText, selectedSwatch)
                                    newColorText = ""
                                }
                            },
                            enabled = newColorText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianOnGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("wizard_new_color_add")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Use")
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = draft.modelName,
                        onValueChange = onUpdateModelName,
                        label = { Text("Article / Model Name (Optional)") },
                        placeholder = {
                            val autoHint = listOf(draft.factory, draft.dimension, draft.color)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")
                            Text(autoHint.ifBlank { "e.g. Calacatta Luxe" }, color = StoneGray)
                        },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wizard_model_name_input")
                    )

                    Spacer(Modifier.height(10.dp))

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
                            if (draft.extraAlbumUris.isEmpty()) "Add Extra Product Photos to Album"
                            else "${draft.extraAlbumUris.size} Extra Album Photo(s) Ready"
                        )
                    }
                }
            }
        }

        // Sticky Bottom Navigation Bar for Wizard
        Surface(
            color = ObsidianSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (draft.step != WizardStep.COLOR_AND_SAVE) {
                    val canAdvance = when (draft.step) {
                        WizardStep.PHOTO_AND_CROP -> cropSession.sourceBitmap != null
                        WizardStep.FACTORY -> true
                        WizardStep.DIMENSION -> true
                        WizardStep.FINITION -> true
                        WizardStep.COLOR_AND_SAVE -> true
                    }
                    Button(
                        onClick = {
                            val next = WizardStep.entries.getOrNull(draft.step.ordinal + 1)
                            if (next != null) onSetStep(next)
                        },
                        enabled = canAdvance,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianOnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wizard_next_button")
                    ) {
                        Text(
                            when (draft.step) {
                                WizardStep.PHOTO_AND_CROP -> "Next: Choose Factory"
                                WizardStep.FACTORY -> "Next: Choose Dimension"
                                WizardStep.DIMENSION -> "Next: Choose Finition"
                                WizardStep.FINITION -> "Next: Choose Color"
                                WizardStep.COLOR_AND_SAVE -> "Save"
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onSaveArticle,
                        enabled = cropSession.sourceBitmap != null && !draft.isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianOnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wizard_save_button")
                    ) {
                        if (draft.isSaving) {
                            CircularProgressIndicator(
                                color = ObsidianOnGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Article to Showroom")
                        }
                    }
                }
            }
        }
    }
}

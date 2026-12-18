package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.UserEntity
import com.example.ui.UploadDraftState
import com.example.ui.model.SHORTS_CATEGORIES
import com.example.ui.model.formatDuration
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftSilver
import com.example.ui.theme.SunsetAmber
import java.io.File

@Composable
fun UploadScreen(
    currentUser: UserEntity?,
    draft: UploadDraftState,
    onVideoPicked: (android.net.Uri) -> Unit,
    onTitleChange: (String) -> Unit,
    onCaptionChange: (String) -> Unit,
    onHashtagsChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAudioChange: (String) -> Unit,
    onPublish: () -> Unit,
    onGoToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onVideoPicked(uri)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssBlack)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter
    ) {
        if (currentUser == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 460.dp)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(SlateSurface)
                        .border(1.5.dp, ElectricCoral.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ElectricCoral,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Sign in to Upload",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Create your creator profile to publish vertical videos directly from your phone gallery.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedZinc,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onGoToAuth,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_signin_prompt_button")
                ) {
                    Text(
                        text = "Sign In or Create Account",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Create Short",
                    style = MaterialTheme.typography.headlineLarge,
                    color = CrispWhite
                )
                Text(
                    text = "Pick a video from your gallery, add details, and share it straight to your feed. Videos stay saved on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedZinc
                )

                // Gallery picker preview card
                val selectedMeta = draft.selectedMeta
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (selectedMeta != null) Modifier.aspectRatio(9f / 10f)
                            else Modifier.height(220.dp)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(SlateSurface)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(ElectricCoral.copy(alpha = 0.7f), SunsetAmber.copy(alpha = 0.4f))
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                        .testTag("pick_gallery_video_card"),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        draft.isImporting -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = ElectricCoral)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Preparing your video…", color = SoftSilver)
                            }
                        }
                        selectedMeta != null -> {
                            val thumb = selectedMeta.localThumbnailPath
                            if (!thumb.isNullOrBlank() && File(thumb).exists()) {
                                AsyncImage(
                                    model = File(thumb),
                                    contentDescription = "Selected video preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.VideoFile,
                                        contentDescription = null,
                                        tint = ElectricCoral,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Video ready to publish", color = CrispWhite)
                                }
                            }
                            // Duration & change badge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                        )
                                    )
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GlassPillDark)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Duration ${formatDuration(selectedMeta.durationMs)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CrispWhite
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Change video", color = CrispWhite)
                                }
                            }
                        }
                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(ElectricCoral, SunsetAmber))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudUpload,
                                        contentDescription = "Select video from gallery",
                                        tint = CrispWhite,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Select video from gallery",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "MP4, MOV or WebM • Vertical 9:16 recommended",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedZinc
                                )
                            }
                        }
                    }
                }

                // Error banner
                draft.errorMessage?.let { err ->
                    Surface(
                        color = ErrorContainerDark,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            color = ErrorRose,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GraphiteSurface,
                    unfocusedContainerColor = SlateSurface,
                    focusedBorderColor = ElectricCoral,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = CrispWhite,
                    unfocusedTextColor = CrispWhite,
                    cursorColor = ElectricCoral
                )

                OutlinedTextField(
                    value = draft.title,
                    onValueChange = onTitleChange,
                    label = { Text("Title *", color = SoftSilver) },
                    placeholder = { Text("Give your Short a catchy hook", color = MutedZinc) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_title_input")
                )

                OutlinedTextField(
                    value = draft.caption,
                    onValueChange = onCaptionChange,
                    label = { Text("Caption", color = SoftSilver) },
                    placeholder = { Text("Share the story behind this clip...", color = MutedZinc) },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_caption_input")
                )

                OutlinedTextField(
                    value = draft.hashtags,
                    onValueChange = onHashtagsChange,
                    label = { Text("Hashtags", color = SoftSilver) },
                    placeholder = { Text("#cinema #travel #shorts", color = MutedZinc) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_hashtags_input")
                )

                OutlinedTextField(
                    value = draft.audioTitle,
                    onValueChange = onAudioChange,
                    label = { Text("Audio label", color = SoftSilver) },
                    placeholder = { Text("Original Sound - ${currentUser.displayName}", color = MutedZinc) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = SoftSilver
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_audio_input")
                )

                Column {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftSilver
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SHORTS_CATEGORIES.filter { it != "All" }) { cat ->
                            val selected = cat == draft.category
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCoral,
                                    selectedLabelColor = CrispWhite,
                                    containerColor = SlateSurface,
                                    labelColor = SoftSilver
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HairlineBorder,
                                    selectedBorderColor = ElectricCoral
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onPublish,
                    enabled = !draft.isPublishing && !draft.isImporting,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("publish_short_button")
                ) {
                    if (draft.isPublishing) {
                        CircularProgressIndicator(
                            color = CrispWhite,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Publishing…")
                    } else {
                        Text(
                            text = "Publish Short",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.UserEntity
import com.example.ui.AuthUiState
import com.example.ui.components.CreatorAvatarCircle
import com.example.ui.model.ShortVideoUi
import com.example.ui.model.UserProfileStats
import com.example.ui.model.formatCompactCount
import com.example.ui.model.initialsOf
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftSilver
import com.example.ui.theme.SunsetAmber

@Composable
fun ProfileScreen(
    currentUser: UserEntity?,
    authState: AuthUiState,
    stats: UserProfileStats,
    myVideos: List<ShortVideoUi>,
    likedVideos: List<ShortVideoUi>,
    savedVideos: List<ShortVideoUi>,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String, String) -> Unit,
    onClearAuthError: () -> Unit,
    onSignOut: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onDeleteVideo: (ShortVideoUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssBlack)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter
    ) {
        if (currentUser == null) {
            AuthCardView(
                authState = authState,
                onSignIn = onSignIn,
                onSignUp = onSignUp,
                onClearError = onClearAuthError
            )
        } else {
            SignedInProfileView(
                user = currentUser,
                stats = stats,
                myVideos = myVideos,
                likedVideos = likedVideos,
                savedVideos = savedVideos,
                onSignOut = onSignOut,
                onUpdateProfile = onUpdateProfile,
                onOpenVideo = onOpenVideo,
                onDeleteVideo = onDeleteVideo
            )
        }
    }
}

@Composable
private fun AuthCardView(
    authState: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String, String) -> Unit,
    onClearError: () -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(true) }
    var displayName by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = GraphiteSurface,
        unfocusedContainerColor = SlateSurface,
        focusedBorderColor = ElectricCoral,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = CrispWhite,
        unfocusedTextColor = CrispWhite,
        cursorColor = ElectricCoral
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 480.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(ElectricCoral, SunsetAmber))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Ytube logo",
                tint = CrispWhite,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Ytube",
            style = MaterialTheme.typography.headlineLarge,
            color = CrispWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Create, like, comment & build your creator profile. Accounts stay stored securely on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedZinc,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))
        // Toggle row: Sign In / Create Account
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SlateSurface)
                .padding(4.dp)
        ) {
            AuthToggleTab(
                label = "Create Account",
                selected = isSignUpMode,
                tag = "auth_tab_signup",
                onClick = {
                    isSignUpMode = true
                    onClearError()
                },
                modifier = Modifier.weight(1f)
            )
            AuthToggleTab(
                label = "Sign In",
                selected = !isSignUpMode,
                tag = "auth_tab_signin",
                onClick = {
                    isSignUpMode = false
                    onClearError()
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        authState.errorMessage?.let { msg ->
            Surface(
                color = ErrorContainerDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = msg,
                    color = ErrorRose,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isSignUpMode) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display name", color = SoftSilver) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_name_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it },
                label = { Text("Creator handle", color = SoftSilver) },
                prefix = { Text("@", color = MutedZinc) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_handle_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address", color = SoftSilver) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_email_input")
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = SoftSilver) },
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = MutedZinc
                    )
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_password_input")
        )

        if (isSignUpMode) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio (optional)", color = SoftSilver) },
                placeholder = { Text("Tell viewers what you create", color = MutedZinc) },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_bio_input")
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = {
                if (isSignUpMode) {
                    onSignUp(displayName, handle, email, password, bio)
                } else {
                    onSignIn(email, password)
                }
            },
            enabled = !authState.isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("auth_submit_button")
        ) {
            if (authState.isLoading) {
                CircularProgressIndicator(
                    color = CrispWhite,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = if (isSignUpMode) "Create Account" else "Sign In",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AuthToggleTab(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (selected) ElectricCoral else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CrispWhite else MutedZinc,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SignedInProfileView(
    user: UserEntity,
    stats: UserProfileStats,
    myVideos: List<ShortVideoUi>,
    likedVideos: List<ShortVideoUi>,
    savedVideos: List<ShortVideoUi>,
    onSignOut: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onOpenVideo: (String) -> Unit,
    onDeleteVideo: (ShortVideoUi) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }

    val displayedVideos = when (selectedTabIndex) {
        0 -> myVideos
        1 -> likedVideos
        else -> savedVideos
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "@${user.handle}",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("profile_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = SoftSilver
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    CreatorAvatarCircle(
                        initials = initialsOf(user.displayName),
                        colorHex = user.avatarColorHex,
                        sizeDp = 86,
                        ringColor = ElectricCoral
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    if (user.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = user.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedZinc,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SlateSurface)
                            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatColumn(formatCompactCount(stats.postCount), "Shorts")
                        ProfileStatColumn(formatCompactCount(stats.followerCount), "Followers")
                        ProfileStatColumn(formatCompactCount(stats.followingCount), "Following")
                        ProfileStatColumn(formatCompactCount(stats.totalLikesReceived), "Likes")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = CrispWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile", color = CrispWhite)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent,
                        contentColor = CrispWhite,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = ElectricCoral,
                                height = 2.5.dp
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            text = { Text("Videos") },
                            icon = { Icon(Icons.Filled.VideoLibrary, contentDescription = null) },
                            modifier = Modifier.testTag("profile_tab_videos")
                        )
                        Tab(
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            text = { Text("Liked") },
                            icon = { Icon(Icons.Filled.FavoriteBorder, contentDescription = null) },
                            modifier = Modifier.testTag("profile_tab_liked")
                        )
                        Tab(
                            selected = selectedTabIndex == 2,
                            onClick = { selectedTabIndex = 2 },
                            text = { Text("Saved") },
                            icon = { Icon(Icons.Filled.BookmarkBorder, contentDescription = null) },
                            modifier = Modifier.testTag("profile_tab_saved")
                        )
                    }
                }
            }

            if (displayedVideos.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val message = when (selectedTabIndex) {
                            0 -> "You haven't uploaded any shorts yet."
                            1 -> "Tap the heart on any short to see it here."
                            else -> "Bookmark shorts to watch again anytime."
                        }
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedZinc,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(displayedVideos, key = { "${selectedTabIndex}_${it.id}" }) { video ->
                    Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                        ShortGridCard(
                            video = video,
                            onClick = { onOpenVideo(video.id) }
                        )
                        if (selectedTabIndex == 0 && video.isOwnedByCurrentUser) {
                            IconButton(
                                onClick = { onDeleteVideo(video) },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(GlassPillDark)
                                    .testTag("delete_video_${video.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete video",
                                    tint = ErrorRose,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameDraft by remember(user) { mutableStateOf(user.displayName) }
        var bioDraft by remember(user) { mutableStateOf(user.bio) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Edit Profile", color = CrispWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioDraft,
                        onValueChange = { bioDraft = it },
                        label = { Text("Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameDraft, bioDraft)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = SoftSilver)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = CrispWhite,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedZinc
        )
    }
}

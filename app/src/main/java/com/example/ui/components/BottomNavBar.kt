package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.model.AppTab
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricCoralGlow
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SunsetAmber

@Composable
fun ShortsBottomNavBar(
    selectedTab: AppTab,
    isOnImmersiveFeed: Boolean,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isOnImmersiveFeed) {
        AbyssBlack.copy(alpha = 0.88f)
    } else {
        ObsidianSurface.copy(alpha = 0.96f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.75.dp)
                .background(HairlineBorder)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                label = "Home",
                icon = if (selectedTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                selected = selectedTab == AppTab.HOME,
                tag = "nav_home",
                onClick = { onSelectTab(AppTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = "Search",
                icon = if (selectedTab == AppTab.SEARCH) Icons.Filled.Search else Icons.Outlined.Search,
                selected = selectedTab == AppTab.SEARCH,
                tag = "nav_search",
                onClick = { onSelectTab(AppTab.SEARCH) },
                modifier = Modifier.weight(1f)
            )
            UploadNavButton(
                selected = selectedTab == AppTab.UPLOAD,
                onClick = { onSelectTab(AppTab.UPLOAD) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = "Profile",
                icon = if (selectedTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                selected = selectedTab == AppTab.PROFILE,
                tag = "nav_profile",
                onClick = { onSelectTab(AppTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) CrispWhite else MutedZinc
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, color = ElectricCoralGlow),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
private fun UploadNavButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, color = ElectricCoral),
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("nav_upload"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ElectricCoral, SunsetAmber)
                        )
                    )
                    .then(
                        if (selected) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = CrispWhite,
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Upload short",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Upload",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) CrispWhite else MutedZinc,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun CreatorAvatarCircle(
    initials: String,
    colorHex: Long,
    sizeDp: Int = 44,
    modifier: Modifier = Modifier,
    ringColor: Color? = null
) {
    val base = Color(colorHex)
    val outerModifier = if (ringColor != null) {
        modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(2.dp, ringColor, CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
    } else {
        modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
    }
    Box(
        modifier = outerModifier.background(
            Brush.linearGradient(
                colors = listOf(base, base.copy(alpha = 0.65f))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = if (sizeDp >= 64) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelLarge,
            color = CrispWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

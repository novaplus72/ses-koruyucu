package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNeumorphicColors

enum class MainTab {
    CONTROL,
    SETTINGS,
}

@Composable
fun NeuBottomNavBar(
    selectedTab: MainTab,
    missingPermissionsCount: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current

    // Dış çerçeve porselen kabartma, iç kanalı yumuşak oyulmuş yüzen dock
    Box(
        modifier = modifier
            .neuRaised(
                cornerRadius = 30.dp,
                elevation = 8.dp,
                blurRadius = 18.dp,
                surfaceColor = neu.surfaceElevated,
            )
            .padding(6.dp)
            .neuPressed(
                cornerRadius = 24.dp,
                depth = 3.dp,
                blurRadius = 7.dp,
                surfaceColor = androidx.compose.ui.graphics.lerp(
                    neu.surfaceRecessed,
                    neu.canvas,
                    0.45f,
                ),
            )
            .padding(5.dp)
            .testTag("bottom_nav_bar"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NeuDockTabPill(
                label = stringResource(R.string.nav_tab_control),
                icon = Icons.Rounded.Tune,
                selected = selectedTab == MainTab.CONTROL,
                gradStart = neu.primaryGradStart,
                gradEnd = neu.primaryGradEnd,
                showWarningDot = false,
                onClick = { onSelectTab(MainTab.CONTROL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_control"),
            )
            NeuDockTabPill(
                label = stringResource(R.string.nav_tab_settings),
                icon = Icons.Rounded.Settings,
                selected = selectedTab == MainTab.SETTINGS,
                gradStart = neu.mediaAccent,
                gradEnd = neu.primaryGradEnd,
                showWarningDot = missingPermissionsCount > 0,
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_settings"),
            )
        }
    }
}

@Composable
fun NeuSideNavigationRail(
    selectedTab: MainTab,
    missingPermissionsCount: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .width(176.dp)
            .neuRaised(
                cornerRadius = 26.dp,
                elevation = 7.dp,
                blurRadius = 16.dp,
            )
            .padding(8.dp)
            .neuPressed(
                cornerRadius = 20.dp,
                depth = 3.dp,
                blurRadius = 6.dp,
                surfaceColor = androidx.compose.ui.graphics.lerp(
                    neu.surfaceRecessed,
                    neu.canvas,
                    0.45f,
                ),
            )
            .padding(6.dp)
            .testTag("side_nav_rail"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NeuDockTabPill(
                label = stringResource(R.string.nav_tab_control),
                icon = Icons.Rounded.Tune,
                selected = selectedTab == MainTab.CONTROL,
                gradStart = neu.primaryGradStart,
                gradEnd = neu.primaryGradEnd,
                showWarningDot = false,
                onClick = { onSelectTab(MainTab.CONTROL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_tab_control"),
            )
            NeuDockTabPill(
                label = stringResource(R.string.nav_tab_settings),
                icon = Icons.Rounded.Settings,
                selected = selectedTab == MainTab.SETTINGS,
                gradStart = neu.mediaAccent,
                gradEnd = neu.primaryGradEnd,
                showWarningDot = missingPermissionsCount > 0,
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_tab_settings"),
            )
        }
    }
}

@Composable
private fun NeuDockTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    gradStart: Color,
    gradEnd: Color,
    showWarningDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pillShape = RoundedCornerShape(20.dp)
    val containerModifier = when {
        selected -> Modifier
            .neuRaised(
                cornerRadius = 20.dp,
                elevation = 5.dp,
                blurRadius = 12.dp,
                surfaceColor = neu.surfaceElevated,
                accentBorder = gradEnd,
            )
            .clip(pillShape)

        isPressed -> Modifier
            .neuPressed(
                cornerRadius = 20.dp,
                depth = 2.dp,
                blurRadius = 4.dp,
            )
            .clip(pillShape)

        else -> Modifier.clip(pillShape)
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(containerModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = gradStart),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .neuRaised(
                            cornerRadius = 12.dp,
                            elevation = 3.dp,
                            blurRadius = 7.dp,
                            surfaceColor = gradEnd,
                            accentBorder = gradEnd,
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(gradStart, gradEnd))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(11.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(9.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    if (showWarningDot) {
                        NeuStatusLed(
                            color = neu.warningAccent,
                            size = 7.dp,
                        )
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(gradStart, gradEnd))),
                    )
                }
            }
        }
    }
}

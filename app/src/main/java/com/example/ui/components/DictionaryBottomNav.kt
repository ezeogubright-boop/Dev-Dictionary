package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.TextSecondary

@Composable
fun DictionaryBottomNav(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    // Elegant, seamless bottom bar with uniform rounded top and zero irregular borderlines
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = null // Explicitly zero borderlines
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding() // Safely pads for system nav bar without squishing icons
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp) // Guaranteed generous height for icons and labels
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Add Word
                NavItem(
                    icon = Icons.Outlined.Add,
                    label = "Add Word",
                    selected = currentScreen is Screen.AddWord,
                    onClick = { onNavigate(Screen.AddWord) },
                    testTag = "nav_add_word"
                )

                // 2. Saved
                NavItem(
                    icon = Icons.Outlined.BookmarkBorder,
                    label = "Saved",
                    selected = currentScreen is Screen.Saved,
                    onClick = { onNavigate(Screen.Saved) },
                    testTag = "nav_saved"
                )

                // 3. Center Raised Home Button (Perfect geometric circle with balanced elevation)
                CenterHomeButton(
                    selected = currentScreen is Screen.Home,
                    onClick = { onNavigate(Screen.Home) }
                )

                // 4. History
                NavItem(
                    icon = Icons.Outlined.History,
                    label = "History",
                    selected = currentScreen is Screen.History,
                    onClick = { onNavigate(Screen.History) },
                    testTag = "nav_history"
                )

                // 5. Scanner
                NavItem(
                    icon = Icons.Outlined.CameraAlt,
                    label = "Scanner",
                    selected = currentScreen is Screen.Scanner,
                    onClick = { onNavigate(Screen.Scanner) },
                    testTag = "nav_scanner"
                )
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth interactive scale spring animation on touch
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else if (selected) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navItemScale"
    )

    val iconColor by animateColorAsState(
        targetValue = if (selected) PrimaryGreen else TextSecondary.copy(alpha = 0.65f),
        label = "navIconColor"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = iconColor,
                lineHeight = 13.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.CenterHomeButton(
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "homeButtonScale"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(52.dp) // Exact symmetrical square with CircleShape produces flawless circle
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (selected) 6.dp else 2.dp,
                    shape = CircleShape,
                    spotColor = PrimaryGreen.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(PrimaryGreen)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag("nav_home_center"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Home,
                contentDescription = "Home",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

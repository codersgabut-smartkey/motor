package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.HapticHelper
import com.example.ui.navigation.WifiMotorRoutes
import com.example.ui.navigation.topLevelDestinations
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerLight
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusOnlineLight
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBright
import com.example.ui.theme.StatusWarningContainerDark
import com.example.ui.theme.StatusWarningContainerLight
import com.example.ui.theme.StatusWarningLight
import com.example.ui.theme.StatusWarningOnLight
import com.example.ui.theme.isCockpitDarkTheme
import com.example.viewmodel.CommandFeedbackToast
import kotlinx.coroutines.delay

@Composable
internal fun OverlayPermissionDialog(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Izin Kontrol Melayang",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = "Untuk menampilkan tombol cepat Hidup / Mati Motor di atas aplikasi lain, izinkan opsi \"Tampilkan di atas aplikasi lain\" untuk Bikora SmartKey.",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_grant_overlay")
            ) {
                Text("Buka Setelan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Nanti")
            }
        }
    )
}

@Composable
internal fun AutoReconnectTopStatusBar(
    visible: Boolean,
    attempt: Int,
    onRetryNow: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val bannerBg = if (isDark) StatusWarningContainerDark else StatusWarningContainerLight
    val bannerText = if (isDark) StatusWarningBright else StatusWarningOnLight
    val bannerAccent = if (isDark) StatusWarning else StatusWarningLight

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Surface(
            color = bannerBg,
            contentColor = bannerText,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("banner_auto_reconnect_status")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        strokeWidth = 2.dp,
                        color = bannerAccent
                    )
                    Text(
                        text = if (attempt > 0) {
                            "Menyambung ulang perangkat (#$attempt)..."
                        } else {
                            "Menyambung ulang perangkat motor..."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = bannerText,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRetryNow,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_global_reconnect_now")
                    ) {
                        Text(
                            text = "Coba",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = bannerAccent
                        )
                    }
                }
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = bannerAccent,
                    trackColor = bannerAccent.copy(alpha = 0.24f)
                )
            }
        }
    }
}

@Composable
internal fun CockpitFloatingNavBar(
    currentRoute: String,
    isModuleConnected: Boolean,
    isAutoReconnecting: Boolean,
    isSerialConfigured: Boolean,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val navSurfaceColor = MaterialTheme.colorScheme.surfaceContainer

    Surface(
        color = navSurfaceColor,
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("floating_cockpit_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            topLevelDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                val onItemClick = remember(onNavigate, dest.route, context) {
                    {
                        HapticHelper.vibrateTick(context, strong = false)
                        onNavigate(dest.route)
                    }
                }
                val interactionSource = remember { MutableInteractionSource() }
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    label = "nav_pill_${dest.route}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                    label = "nav_icon_${dest.route}"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                    label = "nav_label_${dest.route}"
                )
                val iconScaleState = animateFloatAsState(
                    targetValue = if (selected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_scale_${dest.route}"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true),
                            onClick = onItemClick
                        )
                        .padding(vertical = 4.dp)
                        .testTag(dest.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(pillColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                val s = iconScaleState.value
                                scaleX = s
                                scaleY = s
                            }
                        ) {
                            NavIconWithStatusDot(
                                route = dest.route,
                                icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = iconTint,
                                isModuleConnected = isModuleConnected,
                                isAutoReconnecting = isAutoReconnecting,
                                isSerialConfigured = isSerialConfigured,
                                isDark = isDark
                            )
                        }
                    }
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp
                        ),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = labelColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun CockpitTopNavBar(
    currentRoute: String,
    isModuleConnected: Boolean,
    isAutoReconnecting: Boolean,
    isSerialConfigured: Boolean,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val navSurfaceColor = MaterialTheme.colorScheme.surfaceContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("top_cockpit_nav_bar"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = navSurfaceColor,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 3.dp,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                topLevelDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val onItemClick = remember(onNavigate, dest.route, context) {
                        {
                            HapticHelper.vibrateTick(context, strong = false)
                            onNavigate(dest.route)
                        }
                    }
                    val interactionSource = remember { MutableInteractionSource() }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        label = "top_nav_pill_${dest.route}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(160, easing = FastOutSlowInEasing),
                        label = "top_nav_icon_${dest.route}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(160, easing = FastOutSlowInEasing),
                        label = "top_nav_label_${dest.route}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                onClick = onItemClick
                            )
                            .padding(vertical = 3.dp)
                            .testTag(dest.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(28.dp)
                                .clip(CircleShape)
                                .background(pillColor),
                            contentAlignment = Alignment.Center
                        ) {
                            NavIconWithStatusDot(
                                route = dest.route,
                                icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = iconTint,
                                isModuleConnected = isModuleConnected,
                                isAutoReconnecting = isAutoReconnecting,
                                isSerialConfigured = isSerialConfigured,
                                isDark = isDark
                            )
                        }
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                lineHeight = 13.sp
                            ),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CockpitSideNavRail(
    currentRoute: String,
    isModuleConnected: Boolean,
    isAutoReconnecting: Boolean,
    isSerialConfigured: Boolean,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 3.dp,
        modifier = Modifier
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp)
            .widthIn(min = 72.dp, max = 80.dp)
            .testTag("side_cockpit_nav_rail")
    ) {
        NavigationRail(
            containerColor = Color.Transparent,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
        Spacer(modifier = Modifier.weight(1f))
        topLevelDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
                selected = selected,
                onClick = {
                    HapticHelper.vibrateTick(context, strong = false)
                    onNavigate(dest.route)
                },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                icon = {
                    NavIconWithStatusDot(
                        route = dest.route,
                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        isModuleConnected = isModuleConnected,
                        isAutoReconnecting = isAutoReconnecting,
                        isSerialConfigured = isSerialConfigured,
                        isDark = isDark
                    )
                },
                label = {
                    Text(
                        text = dest.label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(dest.testTag)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun CommandFeedbackToastOverlay(
    feedback: CommandFeedbackToast?,
    onDismiss: () -> Unit,
    onScanIp: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(feedback?.nonce) {
        if (feedback != null) {
            delay(3400L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = feedback != null,
        enter = slideInVertically(
            initialOffsetY = { fullHeight -> -(fullHeight + 36) },
            animationSpec = tween(200, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(180)) + expandVertically(expandFrom = Alignment.Top),
        exit = slideOutVertically(
            targetOffsetY = { fullHeight -> -(fullHeight + 36) },
            animationSpec = tween(180, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(160)) + shrinkVertically(shrinkTowards = Alignment.Top),
        modifier = modifier
    ) {
        val current = feedback ?: return@AnimatedVisibility
        val isDark = isCockpitDarkTheme()
        val accent = if (current.isError) {
            if (isDark) StatusWarningBright else StatusWarningLight
        } else {
            if (isDark) StatusOnline else StatusOnlineLight
        }
        val containerColor = if (current.isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val contentColor = if (current.isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        val shape = RoundedCornerShape(20.dp)
        Surface(
            shape = shape,
            color = containerColor,
            tonalElevation = 6.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clip(shape)
                .clickable(onClick = onDismiss)
                .testTag("toast_command_feedback")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = if (current.isError) Icons.Filled.Info else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (current.isError) MaterialTheme.colorScheme.error else accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                if (current.showScanAction) {
                    TextButton(
                        onClick = onScanIp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_toast_scan_ip")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Radar,
                            contentDescription = "Cari Perangkat Motor",
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = " Cari Motor",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun NavIconWithStatusDot(
    route: String,
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    isModuleConnected: Boolean,
    isAutoReconnecting: Boolean,
    isSerialConfigured: Boolean,
    isDark: Boolean = isCockpitDarkTheme()
) {
    val dotColor: Color? = when (route) {
        WifiMotorRoutes.ROUTE_NETWORK -> when {
            isAutoReconnecting -> if (isDark) StatusWarning else StatusWarningLight
            isModuleConnected -> if (isDark) StatusOnline else StatusOnlineLight
            else -> if (isDark) StatusDanger else StatusDangerLight
        }
        WifiMotorRoutes.ROUTE_SETTINGS -> if (!isSerialConfigured) {
            if (isDark) StatusWarning else StatusWarningLight
        } else {
            null
        }
        else -> null
    }
    val shouldPulse = route == WifiMotorRoutes.ROUTE_NETWORK && isAutoReconnecting
    val pulseAlphaState = if (shouldPulse) {
        val transition = rememberInfiniteTransition(label = "nav_dot_pulse")
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "nav_dot_alpha"
        )
    } else {
        null
    }

    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-2).dp)
                    .size(7.dp)
                    .graphicsLayer { alpha = pulseAlphaState?.value ?: 1f }
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.2.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            )
        }
    }
}

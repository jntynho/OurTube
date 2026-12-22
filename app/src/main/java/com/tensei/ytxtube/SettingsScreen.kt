package com.tensei.ytxtube

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class SettingsPage {
    MAIN,
    APPEARANCE,
    PLAYBACK,
    STORAGE,
    LANGUAGE,
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onSignedOut: () -> Unit,
    onAccountSwitched: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onCheckUpdate: () -> Unit = {},
) {
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile = Account.profile

    var currentPage by remember { mutableStateOf(SettingsPage.MAIN) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateFeedback by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = currentPage != SettingsPage.MAIN && !showSignOutConfirm && updateFeedback == null) {
        currentPage = SettingsPage.MAIN
    }

    val navigateBack: () -> Unit = {
        if (currentPage != SettingsPage.MAIN) {
            currentPage = SettingsPage.MAIN
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                val forward = targetState != SettingsPage.MAIN
                if (forward) {
                    (slideInHorizontally(tween(300, easing = Motion.Emphasized)) { it / 3 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(260, easing = Motion.Emphasized)) { -it / 6 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(300, easing = Motion.Emphasized)) { -it / 5 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(260, easing = Motion.Emphasized)) { it / 3 } + fadeOut(tween(180)))
                }
            },
            label = "settingsPageTransition",
        ) { page ->
            Column(modifier = Modifier.fillMaxSize()) {
                val title = when (page) {
                    SettingsPage.MAIN -> I18n.t("settings", "Settings")
                    SettingsPage.APPEARANCE -> I18n.t("appearance_theme", "Appearance")
                    SettingsPage.PLAYBACK -> I18n.t("player_interface", "Playback & Interface")
                    SettingsPage.STORAGE -> I18n.t("storage_usage", "Storage & Cache")
                    SettingsPage.LANGUAGE -> I18n.t("language", "Language")
                }

                SettingsTopBar(title = title, onBack = navigateBack)

                when (page) {
                    SettingsPage.MAIN -> {
                        SettingsMainContent(
                            context = context,
                            profile = profile,
                            contentPadding = contentPadding,
                            onSignIn = onSignIn,
                            onRequestSignOut = { showSignOutConfirm = true },
                            onAccountSwitched = onAccountSwitched,
                            onOpenPage = { currentPage = it },
                            onCheckUpdate = {
                                if (checkingUpdate) return@SettingsMainContent
                                checkingUpdate = true
                                updateFeedback = null
                                scope.launch {
                                    val start = System.currentTimeMillis()
                                    onCheckUpdate()
                                    val elapsed = System.currentTimeMillis() - start
                                    if (elapsed < 1000) delay(1000 - elapsed)
                                    checkingUpdate = false
                                    updateFeedback = "You're on the latest version (${BuildConfig.VERSION_NAME})"
                                }
                            },
                        )
                    }
                    SettingsPage.APPEARANCE -> {
                        SettingsScrollPage(contentPadding = contentPadding) {
                            AppearanceSettingsPage(context = context)
                        }
                    }
                    SettingsPage.PLAYBACK -> {
                        SettingsScrollPage(contentPadding = contentPadding) {
                            PlaybackSettingsPage()
                        }
                    }
                    SettingsPage.STORAGE -> {
                        SettingsScrollPage(contentPadding = contentPadding) {
                            StorageSettingsPage(context = context)
                        }
                    }
                    SettingsPage.LANGUAGE -> {
                        LanguageSettingsPage(
                            context = context,
                            contentPadding = contentPadding,
                            onSelected = { currentPage = SettingsPage.MAIN },
                        )
                    }
                }
            }
        }

        // Sign out confirmation overlay
        AnimatedVisibility(
            visible = showSignOutConfirm,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            SoftScrimDialog(onDismiss = { showSignOutConfirm = false }) {
                SoftAlertCard(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    iconTint = c.error,
                    iconBg = c.error.copy(alpha = 0.13f),
                    title = I18n.t("sign_out", "Sign out?"),
                    body = "Are you sure you want to sign out from ${Account.profile?.name ?: "this account"}?",
                    primaryLabel = "Sign out",
                    primaryBg = c.error,
                    primaryFg = c.onError,
                    onPrimary = {
                        showSignOutConfirm = false
                        Account.signOut()
                        onSignedOut()
                    },
                    secondaryLabel = I18n.t("cancel", "Cancel"),
                    onSecondary = { showSignOutConfirm = false },
                )
            }
        }

        // Update check feedback overlay
        AnimatedVisibility(
            visible = checkingUpdate || updateFeedback != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            SoftScrimDialog(onDismiss = { if (!checkingUpdate) updateFeedback = null }) {
                val dark = isDarkTheme()
                val surface = if (dark) c.surfaceContainer else c.surfaceContainerLowest
                Column(
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .widthIn(max = 330.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(surface)
                        .border(0.75.dp, c.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {}
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (checkingUpdate) {
                        CircularProgressIndicator(
                            color = c.primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Checking for updates…",
                            fontFamily = RoundedHeavy,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = c.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Connecting to GitHub releases",
                            fontSize = 13.sp,
                            color = c.onSurfaceVariant,
                        )
                    } else {
                        val okGreen = if (dark) Color(0xFF30D158) else Color(0xFF28A745)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(okGreen.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Check, null, tint = okGreen, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = I18n.t("up_to_date", "Up to date"),
                            fontFamily = RoundedHeavy,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = c.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = updateFeedback.orEmpty(),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = c.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.primary)
                                .pressable { updateFeedback = null }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Done", color = c.onPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = RoundedHeavy,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            letterSpacing = (-0.45).sp,
            color = c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingsScrollPage(
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = contentPadding.calculateBottomPadding() + 36.dp),
        content = content,
    )
}

@Composable
private fun SettingsMainContent(
    context: Context,
    profile: Profile?,
    contentPadding: PaddingValues,
    onSignIn: () -> Unit,
    onRequestSignOut: () -> Unit,
    onAccountSwitched: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onCheckUpdate: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val themeModeLabel = when (ThemeSettings.mode) {
        "dark" -> I18n.t("theme_dark", "Dark")
        "light" -> I18n.t("theme_light", "Light")
        "amoled" -> I18n.t("theme_amoled", "AMOLED")
        else -> I18n.t("theme_system", "System")
    }
    val okGreen = if (dark) Color(0xFF30D158) else Color(0xFF28A745)

    SettingsScrollPage(contentPadding = contentPadding) {
        Spacer(Modifier.height(6.dp))

        SettingsProfileCard(
            profile = profile,
            onSignIn = onSignIn,
            onRequestSignOut = onRequestSignOut,
            onAccountSwitched = onAccountSwitched,
        )

        SettingsGroupLabel(I18n.t("customization", "Appearance & Glass"))
        SettingsInsetCard {
            SettingsNavRow(
                icon = Icons.Rounded.Palette,
                badgeColor = Color(0xFF007AFF),
                title = I18n.t("appearance_theme", "Appearance & Theme"),
                value = themeModeLabel,
                onClick = { onOpenPage(SettingsPage.APPEARANCE) },
            )
            SettingsInsetDivider()
            SettingsToggleRow(
                icon = Icons.Rounded.AutoAwesome,
                badgeColor = Color(0xFF32ADE6),
                title = I18n.t("liquid_glass", "Liquid Glass"),
                subtitle = if (GlassSettings.enabled) "Frosted blur & refraction on" else "Solid surfaces",
                checked = GlassSettings.enabled,
                onCheckedChange = { GlassSettings.updateEnabled(it) },
            )
        }

        SettingsGroupLabel(I18n.t("player_interface", "Preferences"))
        SettingsInsetCard {
            SettingsNavRow(
                icon = Icons.Rounded.Tune,
                badgeColor = Color(0xFFFF9500),
                title = I18n.t("general_modification", "Playback & Interface"),
                subtitle = "Gestures, quality, SponsorBlock & downloads",
                onClick = { onOpenPage(SettingsPage.PLAYBACK) },
            )
            SettingsInsetDivider()
            SettingsNavRow(
                icon = Icons.Rounded.Translate,
                badgeColor = Color(0xFF30B0C7),
                title = I18n.t("language", "Language"),
                value = LanguageSettings.currentDisplay(),
                onClick = { onOpenPage(SettingsPage.LANGUAGE) },
            )
            SettingsInsetDivider()
            SettingsNavRow(
                icon = Icons.Rounded.DataUsage,
                badgeColor = Color(0xFFAF52DE),
                title = I18n.t("storage_usage", "Storage & Cache"),
                onClick = { onOpenPage(SettingsPage.STORAGE) },
            )
        }

        SettingsGroupLabel(I18n.t("about", "About"))
        SettingsInsetCard {
            SettingsInfoRow(
                icon = Icons.Rounded.Info,
                badgeColor = Color(0xFF8E8E93),
                title = I18n.t("version", "Version"),
                subtitle = "OurTube ${BuildConfig.VERSION_NAME}",
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(okGreen.copy(alpha = if (dark) 0.16f else 0.12f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(okGreen),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = I18n.t("up_to_date", "Up to date"),
                            color = okGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                        )
                    }
                },
            )
            SettingsInsetDivider()
            SettingsNavRow(
                icon = Icons.Rounded.SystemUpdate,
                badgeColor = Color(0xFF34C759),
                title = I18n.t("check_updates", "Check for updates"),
                subtitle = I18n.t("check_updates_sub", "Install new releases from GitHub"),
                onClick = onCheckUpdate,
            )
            SettingsInsetDivider()
            SettingsNavRow(
                icon = Icons.Rounded.Code,
                badgeColor = Color(0xFF5856D6),
                title = I18n.t("open_source", "Source Code"),
                subtitle = "github.com/jntynho/OurTube",
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/jntynho/OurTube")),
                        )
                    }
                },
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "OurTube · Clean Liquid Glass Experience",
            color = c.onSurfaceVariant.copy(alpha = 0.55f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppearanceSettingsPage(context: Context) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()

    Spacer(Modifier.height(6.dp))

    SettingsGroupLabel("Visual Style")
    SettingsInsetCard {
        SettingsToggleRow(
            icon = Icons.Rounded.AutoAwesome,
            badgeColor = Color(0xFF32ADE6),
            title = I18n.t("liquid_glass", "Liquid Glass"),
            subtitle = if (GlassSettings.enabled) {
                I18n.t("liquid_glass_sub_on", "Frosted surfaces with blur and refraction")
            } else {
                I18n.t("liquid_glass_sub_off", "Solid surfaces with no translucency")
            },
            checked = GlassSettings.enabled,
            onCheckedChange = { GlassSettings.updateEnabled(it) },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.TextFields,
            badgeColor = Color(0xFF8E8E93),
            title = I18n.t("use_system_font", "System Font"),
            subtitle = I18n.t("use_system_font_sub", "Use your device's default typeface"),
            checked = ThemeSettings.useSystemFont,
            onCheckedChange = { ThemeSettings.updateUseSystemFont(it) },
        )
    }

    SettingsGroupLabel(I18n.t("theme_mode", "Theme Mode"))
    SettingsInsetCard(modifier = Modifier.padding(top = 0.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            val modes = listOf(
                "system" to I18n.t("theme_system", "System"),
                "light" to I18n.t("theme_light", "Light"),
                "dark" to I18n.t("theme_dark", "Dark"),
                "amoled" to "AMOLED",
            )
            IosSegmentedControl(
                options = modes,
                selected = ThemeSettings.mode,
                onSelect = { ThemeSettings.chooseMode(it) },
            )
        }
    }

    SettingsGroupLabel(I18n.t("color_palette", "Accent Color"))
    SettingsInsetCard {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            val choices = buildList {
                if (ThemeSettings.wallpaperAvailable) add(null to I18n.t("wallpaper_accent", "Dynamic"))
                YTX_THEMES.forEach { add(it.hex to it.name) }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                choices.forEach { (hex, name) ->
                    val selected = ThemeSettings.seed?.lowercase() == hex?.lowercase()
                    val scheme = schemeFor(context, hex, dark)
                    Column(
                        modifier = Modifier
                            .width(62.dp)
                            .pressable(pressedScale = 0.93f) { ThemeSettings.choose(hex) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) scheme.primary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(if (selected) 4.dp else 2.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(scheme.primary, scheme.primary.copy(alpha = 0.72f)),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = scheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = name,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) c.onSurface else c.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackSettingsPage() {
    val c = MaterialTheme.colorScheme
    var showVideoQualityDialog by remember { mutableStateOf(false) }
    var showShortsQualityDialog by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) {
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val path = if (docId.startsWith("primary:")) {
                File(Environment.getExternalStorageDirectory(), docId.removePrefix("primary:"))
            } else {
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "OurTube Downloads")
            }
            Downloads.setCustomDownloadDir(path)
        }
    }

    Spacer(Modifier.height(6.dp))

    SettingsGroupLabel("Controls & Display")
    SettingsInsetCard {
        SettingsToggleRow(
            icon = Icons.Rounded.SwipeVertical,
            badgeColor = Color(0xFF007AFF),
            title = I18n.t("video_gestures", "Video gestures"),
            subtitle = I18n.t("video_gestures_sub", "Swipe for brightness and volume"),
            checked = VideoGestureSettings.enabled,
            onCheckedChange = { VideoGestureSettings.set(it) },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.Speed,
            badgeColor = Color(0xFFFF9500),
            title = I18n.t("quick_player_controls", "Quick speed & quality"),
            subtitle = I18n.t("quick_player_controls_sub", "Show quick icons near fullscreen"),
            checked = PlayerControlSettings.showQuickControls,
            onCheckedChange = { PlayerControlSettings.set(it) },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.PictureInPictureAlt,
            badgeColor = Color(0xFF5856D6),
            title = I18n.t("enable_pip", "Picture-in-Picture"),
            subtitle = I18n.t("enable_pip_sub", "Keep playing in a floating window"),
            checked = PipSettings.enabled,
            onCheckedChange = { PipSettings.set(it) },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.PlayCircleOutline,
            badgeColor = Color(0xFF32ADE6),
            title = I18n.t("enable_liquid_mini_player", "Liquid Mini Player"),
            subtitle = I18n.t("enable_liquid_mini_player_sub", "Docked glass mini player bar"),
            checked = MiniPlayerSettings.useLiquidMiniPlayer,
            onCheckedChange = { MiniPlayerSettings.set(it) },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.VideoLibrary,
            badgeColor = Color(0xFFFF2D55),
            title = I18n.t("shorts_suggestions", "Shorts tab & feed"),
            subtitle = I18n.t("shorts_suggestions_sub", "Show Shorts in navigation & feed"),
            checked = ShortsSuggestionSettings.enabled,
            onCheckedChange = { ShortsSuggestionSettings.set(it) },
        )
    }

    SettingsGroupLabel(I18n.t("quality", "Video Quality"))
    SettingsInsetCard {
        SettingsNavRow(
            icon = Icons.Rounded.HighQuality,
            badgeColor = Color(0xFFFF2D55),
            title = I18n.t("video_quality", "Video Quality"),
            value = QualityPreference.videoQualityDisplay,
            onClick = { showVideoQualityDialog = true },
        )
        SettingsInsetDivider()
        SettingsNavRow(
            icon = Icons.Rounded.HighQuality,
            badgeColor = Color(0xFFFF6482),
            title = I18n.t("shorts_quality", "Shorts Quality"),
            value = QualityPreference.shortsQualityDisplay,
            onClick = { showShortsQualityDialog = true },
        )
        SettingsInsetDivider()
        SettingsToggleRow(
            icon = Icons.Rounded.AutoAwesome,
            badgeColor = Color(0xFFAF52DE),
            title = I18n.t("hdr_playback", "HDR Playback"),
            subtitle = I18n.t("hdr_playback_sub", "Use HDR when supported"),
            checked = QualityPreference.hdrEnabled,
            onCheckedChange = { QualityPreference.applyHdrEnabled(it) },
        )
    }

    SettingsGroupLabel(I18n.t("sponsorblock", "SponsorBlock"))
    SettingsInsetCard {
        SettingsToggleRow(
            icon = Icons.Rounded.Shield,
            badgeColor = Color(0xFF34C759),
            title = I18n.t("auto_skip_segments", "Skip sponsor segments"),
            subtitle = I18n.t("auto_skip_sub", "Automatically handle sponsors & intros"),
            checked = SponsorBlock.enabled,
            onCheckedChange = SponsorBlock::updateEnabled,
        )
        AnimatedVisibility(
            visible = SponsorBlock.enabled,
            enter = expandVertically(tween(240)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
        ) {
            Column {
                SponsorBlock.Category.entries.forEach { category ->
                    SettingsInsetDivider(startInset = 16.dp)
                    val current = SponsorBlock.actionFor(category)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(category.color),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = category.displayLabel,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.surfaceContainerHigh)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            SponsorBlock.Action.entries.forEach { action ->
                                val on = action == current
                                val bg by animateColorAsState(
                                    if (on) {
                                        if (isDarkTheme()) c.surfaceContainerHighest else Color.White
                                    } else Color.Transparent,
                                    tween(160),
                                    label = "sbActionBg",
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .pressable(pressedScale = 0.94f) { SponsorBlock.setAction(category, action) }
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = action.displayLabel,
                                        color = if (on) c.onSurface else c.onSurfaceVariant,
                                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    SettingsGroupLabel(I18n.t("downloads", "Downloads"))
    SettingsInsetCard {
        SettingsNavRow(
            icon = Icons.Rounded.FolderOpen,
            badgeColor = Color(0xFF0A84FF),
            title = I18n.t("select_download_folder", "Download Location"),
            subtitle = Downloads.currentDownloadDir.absolutePath,
            onClick = { showFolderDialog = true },
        )
    }

    if (showVideoQualityDialog) {
        QualitySelectionDialog(
            title = I18n.t("video_quality", "Video Quality"),
            currentMode = QualityPreference.videoQualityMode,
            currentSpecificHeight = QualityPreference.specificVideoHeight,
            onSelectMode = {
                QualityPreference.updateVideoQualityMode(it)
                showVideoQualityDialog = false
            },
            onSelectSpecific = {
                QualityPreference.setSpecificVideoQuality(it)
                showVideoQualityDialog = false
            },
            onDismiss = { showVideoQualityDialog = false },
        )
    }

    if (showShortsQualityDialog) {
        QualitySelectionDialog(
            title = I18n.t("shorts_quality", "Shorts Quality"),
            currentMode = QualityPreference.shortsQualityMode,
            currentSpecificHeight = QualityPreference.specificShortsHeight,
            onSelectMode = {
                QualityPreference.updateShortsQualityMode(it)
                showShortsQualityDialog = false
            },
            onSelectSpecific = {
                QualityPreference.setSpecificShortsQuality(it)
                showShortsQualityDialog = false
            },
            onDismiss = { showShortsQualityDialog = false },
        )
    }

    if (showFolderDialog) {
        DownloadFolderSelectionDialog(
            currentPath = Downloads.currentDownloadDir.absolutePath,
            onResetDefault = {
                Downloads.resetToDefaultDownloadDir()
                showFolderDialog = false
            },
            onSelectMusic = {
                val musicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "OurTube")
                Downloads.setCustomDownloadDir(musicDir)
                showFolderDialog = false
            },
            onCustomPick = {
                runCatching {
                    folderPicker.launch(Uri.fromFile(Downloads.currentDownloadDir))
                }.onFailure {
                    folderPicker.launch(null)
                }
                showFolderDialog = false
            },
            onDismiss = { showFolderDialog = false },
        )
    }
}

private data class StorageData(
    val deviceTotal: Long,
    val deviceUsed: Long,
    val deviceFree: Long,
    val appSize: Long,
    val cacheSize: Long,
    val downloadsSize: Long,
    val dataSize: Long,
    val totalAppUsed: Long,
)

private fun getFolderSize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var size = 0L
    dir.listFiles()?.forEach { file ->
        size += if (file.isDirectory) getFolderSize(file) else file.length()
    }
    return size
}

private fun formatStorageBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.size - 1)
    val value = bytes / Math.pow(1024.0, digitGroups.toDouble())
    return if (digitGroups >= 3) "%.1f %s".format(value, units[digitGroups])
    else "%.0f %s".format(value, units[digitGroups])
}

private var cachedStorageData: StorageData? = null

private fun fastStorageData(): StorageData = runCatching {
    val stat = StatFs(Environment.getDataDirectory().path)
    val total = stat.totalBytes
    val free = stat.availableBytes
    val used = (total - free).coerceAtLeast(0L)
    StorageData(
        deviceTotal = total,
        deviceUsed = used,
        deviceFree = free,
        appSize = cachedStorageData?.appSize ?: 18_000_000L,
        cacheSize = cachedStorageData?.cacheSize ?: 0L,
        downloadsSize = cachedStorageData?.downloadsSize ?: 0L,
        dataSize = cachedStorageData?.dataSize ?: 0L,
        totalAppUsed = cachedStorageData?.totalAppUsed ?: 18_000_000L,
    )
}.getOrDefault(
    cachedStorageData ?: StorageData(128_000_000_000L, 45_000_000_000L, 83_000_000_000L, 18_000_000L, 0L, 0L, 0L, 18_000_000L),
)

private fun calculateStorageData(context: Context): StorageData = runCatching {
    val stat = StatFs(Environment.getDataDirectory().path)
    val total = stat.totalBytes
    val free = stat.availableBytes
    val used = (total - free).coerceAtLeast(0L)
    val appSize = runCatching { File(context.packageCodePath).length() }.getOrDefault(18_000_000L)
    val cacheSize = getFolderSize(context.cacheDir) + (context.externalCacheDir?.let { getFolderSize(it) } ?: 0L)
    val downloadsSize = getFolderSize(Downloads.currentDownloadDir)
    val dataSize = getFolderSize(context.filesDir)
    StorageData(
        deviceTotal = total,
        deviceUsed = used,
        deviceFree = free,
        appSize = appSize,
        cacheSize = cacheSize,
        downloadsSize = downloadsSize,
        dataSize = dataSize,
        totalAppUsed = appSize + cacheSize + downloadsSize + dataSize,
    )
}.getOrDefault(
    StorageData(128_000_000_000L, 45_000_000_000L, 83_000_000_000L, 18_000_000L, 24_000_000L, 0L, 10_000_000L, 52_000_000L),
)

@Composable
private fun StorageSettingsPage(context: Context) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val scope = rememberCoroutineScope()
    var storageData by remember { mutableStateOf(cachedStorageData ?: fastStorageData()) }
    var isCalculating by remember { mutableStateOf(cachedStorageData == null) }
    var isClearing by remember { mutableStateOf(false) }
    var clearedNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val fresh = calculateStorageData(context)
            cachedStorageData = fresh
            withContext(Dispatchers.Main) {
                storageData = fresh
                isCalculating = false
            }
        }
    }

    val usedGb = storageData.deviceUsed / 1_000_000_000.0
    val totalGb = storageData.deviceTotal / 1_000_000_000.0
    val freeGb = storageData.deviceFree / 1_000_000_000.0
    val progress = (storageData.deviceUsed.toFloat() / storageData.deviceTotal.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)

    var animatedTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) { animatedTarget = progress }
    val animatedProgress by animateFloatAsState(
        targetValue = animatedTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "deviceStorageProgress",
    )

    Spacer(Modifier.height(6.dp))

    SettingsGroupLabel(I18n.t("device_storage", "Device Storage"))
    SettingsInsetCard {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "${"%.1f".format(usedGb)} GB",
                        fontFamily = RoundedHeavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.5).sp,
                        color = c.onSurface,
                    )
                    Text(
                        text = "${I18n.t("used_of", "used of")} ${"%.1f".format(totalGb)} GB",
                        fontSize = 13.sp,
                        color = c.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${"%.1f".format(freeGb)} GB ${I18n.t("free", "free")}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.primary,
                )
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(c.surfaceContainerHigh),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(c.primary, c.secondary, c.tertiary),
                            ),
                        ),
                )
            }
        }
    }

    SettingsGroupLabel(I18n.t("used_by_ytxtube", "Used by OurTube"))
    SettingsInsetCard {
        StorageStatRow(
            dotColor = c.primary,
            label = I18n.t("app_core_engine", "App & Core Engine"),
            sizeStr = formatStorageBytes(storageData.appSize),
        )
        SettingsInsetDivider(startInset = 36.dp)
        StorageStatRow(
            dotColor = Color(0xFFFF9500),
            label = I18n.t("stream_video_cache", "Stream & Video Cache"),
            sizeStr = if (isCalculating && storageData.cacheSize == 0L) "…" else formatStorageBytes(storageData.cacheSize),
        )
        SettingsInsetDivider(startInset = 36.dp)
        StorageStatRow(
            dotColor = Color(0xFF34C759),
            label = I18n.t("downloaded_media", "Downloaded Media"),
            sizeStr = if (isCalculating && storageData.downloadsSize == 0L) "…" else formatStorageBytes(storageData.downloadsSize),
        )
        SettingsInsetDivider(startInset = 36.dp)
        StorageStatRow(
            dotColor = Color(0xFFAF52DE),
            label = I18n.t("saved_offline_data", "Offline Data & Settings"),
            sizeStr = if (isCalculating && storageData.dataSize == 0L) "…" else formatStorageBytes(storageData.dataSize),
        )
        SettingsInsetDivider(startInset = 16.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = I18n.t("total_space", "Total Used"),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                )
                if (isCalculating) {
                    Spacer(Modifier.width(8.dp))
                    CircularProgressIndicator(
                        color = c.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = if (isCalculating && storageData.totalAppUsed <= 18_000_000L) "…" else formatStorageBytes(storageData.totalAppUsed),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = c.primary,
            )
        }
    }

    Spacer(Modifier.height(22.dp))

    val dangerFg = if (dark) Color(0xFFFF453A) else Color(0xFFD92D20)
    val dangerBg = if (dark) Color(0xFF3A1A1A) else Color(0xFFFFEBEA)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(dangerBg)
            .pressable(enabled = !isClearing) {
                isClearing = true
                scope.launch {
                    withContext(Dispatchers.IO) {
                        StreamCache.invalidateAll()
                        Downloads.deleteAllDownloadsAndWork()
                        runCatching {
                            context.cacheDir.deleteRecursively()
                            context.externalCacheDir?.deleteRecursively()
                        }
                        val fresh = calculateStorageData(context)
                        cachedStorageData = fresh
                        withContext(Dispatchers.Main) {
                            storageData = fresh
                            isClearing = false
                            clearedNotice = I18n.t("cache_cleared_notice", "Cache & downloads cleared")
                        }
                    }
                }
            }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isClearing) {
                CircularProgressIndicator(color = dangerFg, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Icon(Icons.Rounded.DeleteOutline, null, tint = dangerFg, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = clearedNotice ?: I18n.t("clear_cache_downloads", "Clear Cache & Downloads"),
                color = dangerFg,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
            )
        }
    }
}

@Composable
private fun StorageStatRow(dotColor: Color, label: String, sizeStr: String) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 14.sp, color = c.onSurface, modifier = Modifier.weight(1f))
        Text(sizeStr, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.onSurfaceVariant)
    }
}

@Composable
private fun LanguageSettingsPage(
    context: Context,
    contentPadding: PaddingValues,
    onSelected: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    var searchQuery by remember { mutableStateOf("") }
    val currentCode = LanguageSettings.currentCode
    val filteredLanguages = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            LanguageSettings.ALL_LANGUAGES
        } else {
            LanguageSettings.ALL_LANGUAGES.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.nativeName.contains(searchQuery, ignoreCase = true) ||
                    it.code.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (dark) c.surfaceContainer else c.surfaceContainerHigh)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = "Search",
                tint = c.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                textStyle = TextStyle(color = c.onSurface, fontSize = 15.sp),
                cursorBrush = SolidColor(c.primary),
                singleLine = true,
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = I18n.t("search_languages", "Search languages…"),
                            color = c.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 15.sp,
                        )
                    }
                    innerTextField()
                },
            )
            if (searchQuery.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = c.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { searchQuery = "" },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 36.dp),
        ) {
            itemsIndexed(filteredLanguages, key = { _, item -> item.code }) { index, item ->
                val isFirst = index == 0
                val isLast = index == filteredLanguages.lastIndex
                val isSelected = currentCode.equals(item.code, ignoreCase = true)
                val shape = RoundedCornerShape(
                    topStart = if (isFirst) 20.dp else 0.dp,
                    topEnd = if (isFirst) 20.dp else 0.dp,
                    bottomStart = if (isLast) 20.dp else 0.dp,
                    bottomEnd = if (isLast) 20.dp else 0.dp,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(if (dark) c.surfaceContainerLow else c.surfaceContainerLowest),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressable(pressedScale = 0.99f) {
                                LanguageSettings.choose(context, item.code)
                                onSelected()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.nativeName,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 15.5.sp,
                                color = if (isSelected) c.primary else c.onSurface,
                            )
                            Text(
                                text = if (item.code == "auto") I18n.t("follow_system", "Follow device language") else item.name,
                                fontSize = 12.5.sp,
                                color = c.onSurfaceVariant,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = c.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (!isLast) {
                        SettingsInsetDivider(startInset = 16.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsProfileCard(
    profile: Profile?,
    onSignIn: () -> Unit,
    onRequestSignOut: () -> Unit,
    onAccountSwitched: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val accounts = Account.accounts
    val activeId = Account.activeAccountId
    var expanded by remember { mutableStateOf(false) }

    SettingsInsetCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressable(pressedScale = 0.99f) {
                    if (profile == null) onSignIn() else expanded = !expanded
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = profile,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 10 }) togetherWith
                        (fadeOut(tween(150)) + slideOutVertically(tween(180)) { -it / 10 })
                },
                label = "accountProfileHeader",
            ) { current ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (current?.avatar != null) {
                        ChannelAvatar(current.avatar, current.name, size = 50)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(c.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = c.primary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    val displayName = when {
                        current?.name != null && Account.isCleanAccountName(current.name) -> current.name
                        !current?.handle.isNullOrBlank() -> current!!.handle!!
                        else -> "Sign in to OurTube"
                    }
                    val subtitleText = when {
                        current != null -> {
                            val h = current.handle
                            if (!h.isNullOrBlank() && h != displayName) h
                            else "${accounts.size} account${if (accounts.size == 1) "" else "s"}"
                        }
                        else -> "Sync subscriptions, history & playlists"
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            fontFamily = RoundedHeavy,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitleText,
                            fontSize = 13.sp,
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (profile == null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.primary)
                        .pressable(onClick = onSignIn)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text("Sign in", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.onPrimary)
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = if (expanded) "Hide accounts" else "Switch account",
                    tint = c.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = if (expanded) 90f else 0f },
                )
            }
        }

        AnimatedVisibility(
            visible = expanded && profile != null,
            enter = fadeIn(tween(180)) + expandVertically(tween(240)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
        ) {
            Column(Modifier.fillMaxWidth()) {
                SettingsInsetDivider(startInset = 16.dp)
                accounts.forEach { account ->
                    SettingsAccountRow(
                        account = account,
                        active = account.id == activeId,
                        onSwitch = {
                            if (Account.switchTo(account.id)) {
                                expanded = false
                                onAccountSwitched()
                            }
                        },
                        onRemove = if (account.id == activeId) null else {
                            { Account.removeAccount(account.id) }
                        },
                    )
                }
                SettingsInsetDivider(startInset = 56.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressable(onClick = onSignIn)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(Icons.Rounded.Add, c.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Add account", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.primary)
                }
                SettingsInsetDivider(startInset = 56.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressable(onClick = onRequestSignOut)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(Icons.AutoMirrored.Rounded.Logout, c.error)
                    Spacer(Modifier.width(12.dp))
                    Text("Sign out", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.error)
                }
            }
        }
    }
}

@Composable
private fun SettingsAccountRow(
    account: AccountSummary,
    active: Boolean,
    onSwitch: () -> Unit,
    onRemove: (() -> Unit)?,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.99f, onClick = onSwitch)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account.avatar != null) {
            ChannelAvatar(account.avatar, account.name, size = 34)
        } else {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(c.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AccountCircle, null, tint = c.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        val displayName = when {
            Account.isCleanAccountName(account.name) -> account.name
            !account.email.isNullOrBlank() -> account.email
            !account.handle.isNullOrBlank() && Account.isCleanAccountName(account.handle) -> account.handle
            else -> "Google Account"
        }
        val handleText = when {
            account.handle != null && account.handle != displayName && Account.isCleanAccountName(account.handle) -> account.handle
            account.email != null && account.email != displayName -> account.email
            else -> null
        }
        Column(Modifier.weight(1f)) {
            Text(displayName, fontWeight = FontWeight.Medium, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            handleText?.let {
                Text(it, fontSize = 12.sp, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (active) {
            Icon(Icons.Rounded.Check, "Active", tint = c.primary, modifier = Modifier.size(19.dp))
        } else if (onRemove != null) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).pressable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Close, "Remove", tint = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/* ───────────────────── Reusable Clean iOS Components ───────────────────── */

@Composable
private fun SettingsGroupLabel(title: String) {
    val c = MaterialTheme.colorScheme
    Text(
        text = title.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
        color = c.onSurfaceVariant.copy(alpha = 0.85f),
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 22.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsInsetCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (dark) c.surfaceContainerLow else c.surfaceContainerLowest)
            .border(0.75.dp, c.outlineVariant.copy(alpha = if (dark) 0.5f else 0.7f), shape),
        content = content,
    )
}

@Composable
private fun SettingsInsetDivider(startInset: Dp = 58.dp) {
    val c = MaterialTheme.colorScheme
    HorizontalDivider(
        modifier = Modifier.padding(start = startInset),
        thickness = 0.6.dp,
        color = c.outlineVariant.copy(alpha = 0.75f),
    )
}

@Composable
private fun IconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.99f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (subtitle != null) 12.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, badgeColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!value.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                color = c.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = c.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, badgeColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(subtitle, fontSize = 12.5.sp, color = c.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.995f) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = if (subtitle != null) 11.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, badgeColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    color = c.onSurfaceVariant,
                )
            }
        }
        SoftIosSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SoftIosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val trackColor by animateColorAsState(
        targetValue = if (checked) c.primary else if (dark) Color(0xFF39393D) else Color(0xFFE9E9EB),
        animationSpec = tween(200),
        label = "switchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "switchThumb",
    )
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(2.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

@Composable
private fun IosSegmentedControl(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (dark) Color(0xFF232329) else Color(0xFFEFEFF4))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { (value, label) ->
            val on = selected == value
            val bg by animateColorAsState(
                targetValue = if (on) {
                    if (dark) Color(0xFF3A3A42) else Color.White
                } else Color.Transparent,
                animationSpec = tween(180),
                label = "segBg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (on && !dark) Modifier.shadow(1.5.dp, RoundedCornerShape(9.dp)) else Modifier)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .pressable(pressedScale = 0.96f) { onSelect(value) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = 12.5.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (on) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SoftScrimDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.36f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SoftAlertCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    body: String,
    primaryLabel: String,
    primaryBg: Color,
    primaryFg: Color,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val surface = if (dark) c.surfaceContainer else c.surfaceContainerLowest
    Column(
        modifier = Modifier
            .padding(horizontal = 28.dp)
            .widthIn(max = 330.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(surface)
            .border(0.75.dp, c.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {}
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, fontFamily = RoundedHeavy, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        Text(body, fontSize = 13.5.sp, lineHeight = 19.sp, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceContainerHigh)
                    .pressable(onClick = onSecondary)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(secondaryLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = c.onSurface)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(primaryBg)
                    .pressable(onClick = onPrimary)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(primaryLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = primaryFg)
            }
        }
    }
}

@Composable
private fun QualitySelectionDialog(
    title: String,
    currentMode: PlaybackQualityMode,
    currentSpecificHeight: Int?,
    onSelectMode: (PlaybackQualityMode) -> Unit,
    onSelectSpecific: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val surface = if (dark) c.surfaceContainer else c.surfaceContainerLowest
    val specificOptions = listOf(
        2160 to "2160p · 4K UHD",
        1440 to "1440p · 2K QHD",
        1080 to "1080p · Full HD",
        720 to "720p · HD",
        480 to "480p · SD",
        360 to "360p",
        240 to "240p",
        144 to "144p",
    )
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(surface)
                .border(0.75.dp, c.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                .padding(20.dp)
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(title, fontFamily = RoundedHeavy, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = c.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(I18n.t("select_quality_sub", "Choose default playback quality"), fontSize = 13.sp, color = c.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))

            SettingsInsetCard {
                listOf(
                    PlaybackQualityMode.AUTO,
                    PlaybackQualityMode.HIGH,
                    PlaybackQualityMode.DATA_SAVER,
                ).forEachIndexed { idx, mode ->
                    if (idx > 0) SettingsInsetDivider(startInset = 16.dp)
                    val selected = mode == currentMode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressable(pressedScale = 0.99f) { onSelectMode(mode) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                mode.displayLabel,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 14.5.sp,
                                color = if (selected) c.primary else c.onSurface,
                            )
                            Text(mode.displaySubtitle, fontSize = 12.sp, color = c.onSurfaceVariant)
                        }
                        if (selected) Icon(Icons.Rounded.Check, null, tint = c.primary, modifier = Modifier.size(19.dp))
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                I18n.t("lock_resolution", "Lock resolution").uppercase(),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
            )
            SettingsInsetCard {
                specificOptions.forEachIndexed { idx, (res, label) ->
                    if (idx > 0) SettingsInsetDivider(startInset = 16.dp)
                    val isChosen = currentMode == PlaybackQualityMode.SPECIFIC && currentSpecificHeight == res
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressable(pressedScale = 0.99f) { onSelectSpecific(res) }
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            label,
                            modifier = Modifier.weight(1f),
                            fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp,
                            color = if (isChosen) c.primary else c.onSurface,
                        )
                        if (isChosen) Icon(Icons.Rounded.Check, null, tint = c.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceContainerHigh)
                    .pressable(onClick = onDismiss)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(I18n.t("cancel", "Cancel"), color = c.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }
        }
    }
}

@Composable
private fun DownloadFolderSelectionDialog(
    currentPath: String,
    onResetDefault: () -> Unit,
    onSelectMusic: () -> Unit,
    onCustomPick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val surface = if (dark) c.surfaceContainer else c.surfaceContainerLowest
    val defaultDir = Downloads.defaultDownloadDir().absolutePath
    val musicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "OurTube").absolutePath
    val isDefault = currentPath == defaultDir
    val isMusic = currentPath == musicDir
    val isCustom = !isDefault && !isMusic

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(surface)
                .border(0.75.dp, c.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                .padding(20.dp),
        ) {
            Text(I18n.t("download_location", "Download Location"), fontFamily = RoundedHeavy, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
            Spacer(Modifier.height(4.dp))
            Text(currentPath, fontSize = 12.sp, color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))

            SettingsInsetCard {
                FolderChoiceRow(
                    icon = Icons.Rounded.Download,
                    badgeColor = Color(0xFF007AFF),
                    title = "Download/OurTube Downloads",
                    subtitle = I18n.t("default_dir_sub", "Default public Downloads folder"),
                    selected = isDefault,
                    onClick = onResetDefault,
                )
                SettingsInsetDivider(startInset = 56.dp)
                FolderChoiceRow(
                    icon = Icons.Rounded.MusicNote,
                    badgeColor = Color(0xFFFF2D55),
                    title = "Music/OurTube",
                    subtitle = I18n.t("music_dir_sub", "Dedicated Music folder"),
                    selected = isMusic,
                    onClick = onSelectMusic,
                )
                SettingsInsetDivider(startInset = 56.dp)
                FolderChoiceRow(
                    icon = Icons.Rounded.Storage,
                    badgeColor = Color(0xFF8E8E93),
                    title = I18n.t("choose_custom_folder", "Choose Custom Folder…"),
                    subtitle = if (isCustom) currentPath else I18n.t("custom_dir_sub", "Pick any folder on device"),
                    selected = isCustom,
                    onClick = onCustomPick,
                )
            }

            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceContainerHigh)
                    .pressable(onClick = onDismiss)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(I18n.t("close", "Close"), color = c.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }
        }
    }
}

@Composable
private fun FolderChoiceRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.99f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, badgeColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                color = if (selected) c.primary else c.onSurface,
            )
            Text(subtitle, fontSize = 12.sp, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (selected) Icon(Icons.Rounded.Check, null, tint = c.primary, modifier = Modifier.size(18.dp))
    }
}

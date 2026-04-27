package com.syncwave.app.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.syncwave.app.ui.auth.LoginScreen
import com.syncwave.app.ui.disco.DiscoScreen
import com.syncwave.app.ui.disco.SocialFeedItem
import com.syncwave.app.ui.home.HomeScreen
import com.syncwave.app.ui.host.HostScreen
import com.syncwave.app.ui.host.HostViewModel
import com.syncwave.app.ui.join.JoinScreen
import com.syncwave.app.ui.join.JoinViewModel
import com.syncwave.app.ui.profile.ProfileScreen
import com.syncwave.app.ui.qr.QrScannerActivity
import com.syncwave.app.ui.theme.SyncColors
import com.syncwave.app.util.QrCodeGenerator
import com.syncwave.app.util.UserSessionStore

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Profile : Screen("profile")
    object Home : Screen("home")
    object Host : Screen("host")
    object Join : Screen("join")
    object Disco : Screen("disco")
}

private data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val selectedColor: Color
)

private val navItems = listOf(
    NavItem(Screen.Home, "HOME", Icons.Outlined.Home, SyncColors.BrandGold),
    NavItem(Screen.Host, "HOST", Icons.Outlined.Videocam, SyncColors.BrandGold),
    NavItem(Screen.Join, "JOIN", Icons.Outlined.Headset, SyncColors.BrandTeal),
    NavItem(Screen.Disco, "DISCO", Icons.Outlined.AutoAwesome, SyncColors.BrandGold)
)

private fun hostNearbyPermissions(): List<String> = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        add(Manifest.permission.BLUETOOTH_CONNECT)
        add(Manifest.permission.BLUETOOTH_SCAN)
        add(Manifest.permission.BLUETOOTH_ADVERTISE)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.NEARBY_WIFI_DEVICES)
    }
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
    }
}

private fun joinNearbyPermissions(): List<String> = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        add(Manifest.permission.BLUETOOTH_CONNECT)
        add(Manifest.permission.BLUETOOTH_SCAN)
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.NEARBY_WIFI_DEVICES)
    }
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    add(Manifest.permission.ACCESS_FINE_LOCATION)
}

private fun startupRuntimePermissions(): List<String> = buildList {
    add(Manifest.permission.RECORD_AUDIO)
    add(Manifest.permission.CAMERA)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
        add(Manifest.permission.READ_MEDIA_AUDIO)
    } else {
        add(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    addAll(hostNearbyPermissions())
    addAll(joinNearbyPermissions())
}.distinct()

private fun permissionLabel(permission: String): String = when (permission) {
    Manifest.permission.BLUETOOTH_CONNECT -> "Bluetooth connect"
    Manifest.permission.BLUETOOTH_SCAN -> "Bluetooth scan"
    Manifest.permission.BLUETOOTH_ADVERTISE -> "Bluetooth advertise"
    Manifest.permission.NEARBY_WIFI_DEVICES -> "Nearby Wi‑Fi devices"
    Manifest.permission.ACCESS_COARSE_LOCATION -> "Approximate location"
    Manifest.permission.ACCESS_FINE_LOCATION -> "Precise location"
    Manifest.permission.RECORD_AUDIO -> "Microphone"
    Manifest.permission.CAMERA -> "Camera"
    Manifest.permission.POST_NOTIFICATIONS -> "Notifications"
    Manifest.permission.READ_MEDIA_AUDIO -> "Audio library"
    Manifest.permission.READ_EXTERNAL_STORAGE -> "Storage"
    else -> permission
}

private fun missingPermissions(context: Context, permissions: List<String>): List<String> {
    return permissions.filter {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }
}

@Composable
private fun NearbyPermissionFlow(
    context: Context,
    permissions: List<String>,
    onGranted: () -> Unit,
    content: @Composable (requestNearbyPermissions: () -> Unit) -> Unit
) {
    var showRationale by remember { mutableStateOf(false) }
    var pendingPermissions by remember { mutableStateOf(emptyArray<String>()) }
    var showSettingsHelp by remember { mutableStateOf(false) }
    var deniedPermissions by remember { mutableStateOf(emptyArray<String>()) }

    val nearbyPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = pendingPermissions.filter { permission ->
            results[permission] != true
        }
        if (denied.isEmpty()) {
            onGranted()
        } else {
            deniedPermissions = denied.toTypedArray()
            showSettingsHelp = true
            Toast.makeText(context, "Nearby permissions are required.", Toast.LENGTH_LONG).show()
        }
    }

    val requestNearbyPermissions = {
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) {
            onGranted()
        } else {
            pendingPermissions = missing.toTypedArray()
            showRationale = true
        }
    }

    content(requestNearbyPermissions)

    if (showRationale) {
        NearbyPermissionRationaleDialog(
            permissions = pendingPermissions.toList(),
            onDismiss = {
                showRationale = false
                pendingPermissions = emptyArray()
            },
            onContinue = {
                showRationale = false
                nearbyPermissionsLauncher.launch(pendingPermissions)
            }
        )
    }

    if (showSettingsHelp) {
        NearbyPermissionSettingsDialog(
            permissions = deniedPermissions.toList(),
            onDismiss = { showSettingsHelp = false },
            onOpenSettings = {
                showSettingsHelp = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = "package:${context.packageName}".toUri()
                }
                context.startActivity(intent)
            }
        )
    }
}

@Composable
private fun NearbyPermissionRationaleDialog(
    permissions: List<String>,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Allow Nearby access?",
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SyncWave uses Nearby permissions to discover and connect to devices faster on the same room or network.",
                    color = SyncColors.TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "If you continue, Android will ask for Bluetooth and location-related permissions needed for discovery.",
                    color = SyncColors.TextTertiary,
                    fontSize = 12.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Requested permissions:",
                        color = SyncColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    permissions.forEach { permission ->
                        Text(
                            text = "- ${permissionLabel(permission)} ($permission)",
                            color = SyncColors.TextPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onContinue) {
                Text("Continue")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Not now")
            }
        }
    )
}

@Composable
private fun NearbyPermissionSettingsDialog(
    permissions: List<String>,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Permission still missing",
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Some required Nearby permissions were denied. Enable them from App Settings to use Nearby discovery.",
                    color = SyncColors.TextSecondary,
                    fontSize = 13.sp
                )
                permissions.forEach { permission ->
                    Text(
                        text = "- ${permissionLabel(permission)} ($permission)",
                        color = SyncColors.TextPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onOpenSettings) {
                Text("Open settings")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun StartupPermissionRationaleDialog(
    permissions: List<String>,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinue,
        title = {
            Text(
                text = "Allow SyncWave permissions",
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SyncWave asks these permissions now so Host, Join, Nearby, QR, and notifications work without surprise prompts later.",
                    color = SyncColors.TextSecondary,
                    fontSize = 13.sp
                )
                permissions.forEach { permission ->
                    Text(
                        text = "- ${permissionLabel(permission)} ($permission)",
                        color = SyncColors.TextPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onContinue) {
                Text("Continue")
            }
        }
    )
}

@Composable
private fun StartupPermissionSettingsDialog(
    permissions: List<String>,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Permissions still missing",
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Some app permissions are still denied. You can continue, but related features may not work until enabled.",
                    color = SyncColors.TextSecondary,
                    fontSize = 13.sp
                )
                permissions.forEach { permission ->
                    Text(
                        text = "- ${permissionLabel(permission)} ($permission)",
                        color = SyncColors.TextPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onOpenSettings) {
                Text("Open settings")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Continue anyway")
            }
        }
    )
}

@Composable
fun SyncWaveApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf(UserSessionStore.getUser(context)) }
    val startDestination = if (currentUser == null) Screen.Login.route else Screen.Home.route
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: startDestination
    val showBottomBar = currentUser != null && currentRoute != Screen.Login.route && currentRoute != Screen.Profile.route
    val userInitial = currentUser?.initials() ?: "U"
    val startupPermissions = remember { startupRuntimePermissions() }
    var startupRequestLaunched by remember { mutableStateOf(false) }
    var startupPendingPermissions by remember { mutableStateOf(emptyArray<String>()) }
    var startupDeniedPermissions by remember { mutableStateOf(emptyArray<String>()) }
    var showStartupRationale by remember { mutableStateOf(false) }
    var showStartupSettings by remember { mutableStateOf(false) }

    val startupPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = startupPendingPermissions.filter { permission ->
            results[permission] != true &&
                ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        }

        if (denied.isNotEmpty()) {
            startupDeniedPermissions = denied.toTypedArray()
            showStartupSettings = true
            Toast.makeText(context, "Some permissions are still missing.", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        if (startupRequestLaunched) return@LaunchedEffect
        val missing = missingPermissions(context, startupPermissions)
        startupRequestLaunched = true
        if (missing.isNotEmpty()) {
            startupPendingPermissions = missing.toTypedArray()
            showStartupRationale = true
        }
    }

    val onProfileClick: () -> Unit = {
        if (currentUser != null) {
            navController.navigate(Screen.Profile.route) {
                launchSingleTop = true
            }
        }
    }

    val onActionClick: () -> Unit = {
        UserSessionStore.clear(context)
        currentUser = null
        navController.navigate(Screen.Login.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateTopLevel: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SyncColors.Background)
            .navigationBarsPadding()
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) 72.dp else 0.dp),
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLogin = { profile ->
                        UserSessionStore.saveUser(context, profile)
                        currentUser = profile
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    userInitial = userInitial,
                    onProfileClick = onProfileClick,
                    onActionClick = onActionClick,
                    onHostClick = { navigateTopLevel(Screen.Host) },
                    onJoinClick = { navigateTopLevel(Screen.Join) },
                    onDiscoClick = { navigateTopLevel(Screen.Disco) }
                )
            }

            composable(Screen.Profile.route) {
                val user = currentUser
                if (user == null) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                } else {
                    ProfileScreen(
                        userName = user.displayName,
                        userEmail = user.email,
                        userInitial = user.initials(),
                        onBack = { navController.popBackStack() },
                        onLogout = onActionClick
                    )
                }
            }

            composable(Screen.Host.route) {
                HostRoute(
                    userInitial = userInitial,
                    onProfileClick = onProfileClick,
                    onActionClick = onActionClick
                )
            }

            composable(Screen.Join.route) {
                JoinRoute(
                    userInitial = userInitial,
                    onProfileClick = onProfileClick,
                    onActionClick = onActionClick
                )
            }

            composable(Screen.Disco.route) {
                DiscoRoute(
                    userInitial = userInitial,
                    onProfileClick = onProfileClick,
                    onActionClick = onActionClick
                )
            }
        }

        if (showBottomBar) {
            SyncBottomBar(
                currentRoute = currentRoute,
                onNavClick = navigateTopLevel,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(10f)
            )
        }
    }

    if (showStartupRationale) {
        StartupPermissionRationaleDialog(
            permissions = startupPendingPermissions.toList(),
            onContinue = {
                showStartupRationale = false
                startupPermissionsLauncher.launch(startupPendingPermissions)
            }
        )
    }

    if (showStartupSettings) {
        StartupPermissionSettingsDialog(
            permissions = startupDeniedPermissions.toList(),
            onDismiss = { showStartupSettings = false },
            onOpenSettings = {
                showStartupSettings = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = "package:${context.packageName}".toUri()
                }
                context.startActivity(intent)
            }
        )
    }
}

@Composable
private fun HostRoute(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val viewModel: HostViewModel = viewModel(viewModelStoreOwner = activity)
    val uiState by viewModel.uiState.collectAsState()

    val projectionManager =
        context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

    lateinit var projectionLauncher: androidx.activity.result.ActivityResultLauncher<Intent>

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "Audio recording permission is required for playback capture.", Toast.LENGTH_LONG).show()
            return@rememberLauncherForActivityResult
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (viewModel.hasProjection()) {
                viewModel.startCapture()
            } else {
                projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
            }
        }
    }

    projectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            viewModel.prepareForMediaProjection {
                val projection = projectionManager.getMediaProjection(result.resultCode, result.data!!)
                viewModel.onProjectionGranted(projection)
            }
        } else {
            Toast.makeText(context, "Screen/audio capture permission was not granted.", Toast.LENGTH_LONG).show()
        }
    }

    NearbyPermissionFlow(
        context = context,
        permissions = hostNearbyPermissions(),
        onGranted = viewModel::toggleNearby
    ) { requestNearbyPermissions ->
        HostScreen(
            userInitial = userInitial,
            onProfileClick = onProfileClick,
            onActionClick = onActionClick,
            uiState = uiState,
            onStartCapture = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    Toast.makeText(context, "Playback capture requires Android 10 or newer.", Toast.LENGTH_LONG).show()
                    return@HostScreen
                }

                if (viewModel.hasProjection()) {
                    // Already have projection, just check recording permission and start
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.startCapture()
                    } else {
                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                } else {
                    // Need both projection and recording permission
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
                    } else {
                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            onStopCapture = viewModel::stopCapture,
            onShowQr = viewModel::showQr,
            onCopyIp = viewModel::copyIp,
            onToggleNearby = requestNearbyPermissions
        )

        HostQrDialog(
            uiState = uiState,
            onToggleNearby = requestNearbyPermissions,
            onDismiss = viewModel::dismissQr
        )
    }
}

@Composable
private fun DiscoRoute(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val viewModel: HostViewModel = viewModel(viewModelStoreOwner = activity)
    val uiState by viewModel.uiState.collectAsState()

    val feedItems = remember {
        mutableStateListOf(
            SocialFeedItem("Room", "Room is live and ready for listeners.", "RM", Color(0xFF5B4FCF)),
            SocialFeedItem("System", "Share QR or Nearby to invite listeners.", "SY", Color(0xFF2E9E6B))
        )
    }

    val trackName = if (uiState.isStreaming) "Live Device Audio" else "SyncWave Session"
    val artistInfo = if (uiState.nearbyActive) {
        "Nearby Active • ${uiState.hostIp}"
    } else {
        "Session ${uiState.sessionCode} • ${uiState.hostIp}"
    }

    NearbyPermissionFlow(
        context = context,
        permissions = hostNearbyPermissions(),
        onGranted = viewModel::toggleNearby
    ) { requestNearbyPermissions ->
        DiscoScreen(
            userInitial = userInitial,
            onProfileClick = onProfileClick,
            onActionClick = onActionClick,
            trackName = trackName,
            artistInfo = artistInfo,
            listenerCount = uiState.listenerCount,
            feedItems = feedItems,
            onVibeCheck = {
                feedItems.add(
                    0,
                    SocialFeedItem(
                        "System",
                        "Vibe check sent to the room.",
                        "VC",
                        Color(0xFFAB82FF)
                    )
                )
            },
            onShare = {
                viewModel.showQr()
                feedItems.add(
                    0,
                    SocialFeedItem(
                        "System",
                        "Room share card opened.",
                        "QR",
                        Color(0xFF7A5AF8)
                    )
                )
            },
            onAddSync = requestNearbyPermissions
        )

        HostQrDialog(
            uiState = uiState,
            onToggleNearby = requestNearbyPermissions,
            onDismiss = viewModel::dismissQr
        )
    }
}

@Composable
private fun HostQrDialog(
    uiState: com.syncwave.app.ui.host.HostUiState,
    onToggleNearby: () -> Unit,
    onDismiss: () -> Unit
) {
    if (uiState.qrJson == null) return

    val bitmap = remember(uiState.qrJson) {
        QrCodeGenerator.generate(uiState.qrJson, 900).asImageBitmap()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                uiState.qrTitle,
                color = SyncColors.BrandGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    uiState.qrSubtitle,
                    color = SyncColors.TextSecondary,
                    fontSize = 13.sp
                )

                Image(
                    bitmap = bitmap,
                    contentDescription = "Session QR",
                    modifier = Modifier.size(260.dp)
                )

                Text(
                    if (uiState.nearbyActive) "Nearby host is active." else "Nearby host is off.",
                    color = SyncColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onToggleNearby,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.nearbyActive) SyncColors.ErrorRed else SyncColors.BrandGold,
                    contentColor = if (uiState.nearbyActive) Color.White else SyncColors.OnGold
                )
            ) {
                Text(if (uiState.nearbyActive) "Stop Nearby" else "Start Nearby")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun JoinRoute(
    userInitial: String,
    onProfileClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: JoinViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val json = result.data?.getStringExtra(QrScannerActivity.EXTRA_RESULT_JSON)
            if (!json.isNullOrBlank()) {
                viewModel.onQrScannedJson(json)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scannerLauncher.launch(Intent(context, QrScannerActivity::class.java))
        } else {
            Toast.makeText(context, "Camera permission is required to scan QR.", Toast.LENGTH_LONG).show()
        }
    }

    NearbyPermissionFlow(
        context = context,
        permissions = joinNearbyPermissions(),
        onGranted = viewModel::toggleNearbyDiscovery
    ) { requestNearbyPermissions ->
        JoinScreen(
            userInitial = userInitial,
            onProfileClick = onProfileClick,
            onActionClick = onActionClick,
            uiState = uiState,
            onHostIpChange = viewModel::updateHostIpInput,
            onConnect = viewModel::connect,
            onDisconnect = viewModel::disconnect,
            onScanQr = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    scannerLauncher.launch(Intent(context, QrScannerActivity::class.java))
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onToggleNearby = requestNearbyPermissions,
            onNearbySessionClick = viewModel::connectToNearbySession,
            onVolumeChange = viewModel::setVolumePercent
        )
    }
}

@Composable
private fun SyncBottomBar(
    currentRoute: String,
    onNavClick: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(SyncColors.NavBar)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEach { item ->
            NavBarItem(
                item = item,
                selected = currentRoute == item.screen.route,
                onClick = { onNavClick(item.screen) }
            )
        }
    }
}

@Composable
private fun NavBarItem(
    item: NavItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) item.selectedColor else Color.Transparent)
                .padding(horizontal = 18.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = if (selected) SyncColors.Background else SyncColors.TextTertiary,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = item.label,
            color = if (selected) item.selectedColor else SyncColors.TextTertiary,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            letterSpacing = 0.8.sp
        )
    }
}
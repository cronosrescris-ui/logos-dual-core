package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.LogosViewModel
import com.example.ui.screens.AskAiScreen
import com.example.ui.screens.CoreScreen
import com.example.ui.screens.DomainsScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.GeometryScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.LogosDualTheme
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.SymmetricCyanDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBackground

enum class LogosDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isBottomPrimary: Boolean
) {
    HUB("hub", "Hub", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, false),
    CORE("core", "Core", Icons.Rounded.Hub, Icons.Outlined.Hub, true),
    GEOMETRY("geometry", "Geometry", Icons.Rounded.Category, Icons.Outlined.Category, true),
    MEMORY("memory", "Memory", Icons.Rounded.Memory, Icons.Outlined.Memory, true),
    SECURITY("security", "Security", Icons.Rounded.Security, Icons.Outlined.Security, true),
    DOMAINS("domains", "Domains", Icons.Rounded.Widgets, Icons.Outlined.Widgets, true),
    ASK_AI("ask_ai", "Ask AI", Icons.Rounded.Forum, Icons.Outlined.Forum, false),
    EXPORT("export", "Export", Icons.Rounded.Download, Icons.Outlined.Download, false)
}

class MainActivity : ComponentActivity() {
    private val viewModel: LogosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LogosDualTheme {
                LogosDualApp(viewModel)
            }
        }
    }
}

@Composable
private fun LogosDualApp(viewModel: LogosViewModel) {
    var selectedRoute by rememberSaveable { mutableStateOf(LogosDestination.HUB.route) }
    val allDestinations = LogosDestination.entries
    val bottomDestinations = allDestinations.filter { it.isBottomPrimary }
    val platformTopDestinations = listOf(
        LogosDestination.HUB,
        LogosDestination.ASK_AI,
        LogosDestination.EXPORT
    )
    val currentDest = allDestinations.firstOrNull { it.route == selectedRoute } ?: LogosDestination.HUB

    BackHandler(enabled = currentDest != LogosDestination.HUB) {
        selectedRoute = LogosDestination.HUB.route
    }

    val coreState by viewModel.coreState.collectAsStateWithLifecycle()
    val geometryState by viewModel.geometryState.collectAsStateWithLifecycle()
    val memoryState by viewModel.memoryState.collectAsStateWithLifecycle()
    val securityState by viewModel.securityState.collectAsStateWithLifecycle()
    val domainsState by viewModel.domainsState.collectAsStateWithLifecycle()
    val askAiState by viewModel.askAiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = VoidBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!useRail) {
                    CompactPlatformTopBar(
                        destinations = platformTopDestinations,
                        currentDest = currentDest,
                        onSelect = { selectedRoute = it.route }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = SurfaceCard, tonalElevation = 0.dp) {
                        bottomDestinations.forEach { dest ->
                            val selected = dest == currentDest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedRoute = dest.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SymmetricCyan,
                                    selectedTextColor = SymmetricCyan,
                                    indicatorColor = SymmetricCyanDim,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceCard,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        allDestinations.forEach { dest ->
                            val selected = dest == currentDest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedRoute = dest.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        color = if (selected) SymmetricCyan else TextPrimary
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SymmetricCyan,
                                    indicatorColor = SymmetricCyanDim,
                                    unselectedIconColor = TextMuted
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (currentDest) {
                        LogosDestination.HUB -> HubScreen(
                            onNavigate = { route -> selectedRoute = route }
                        )
                        LogosDestination.CORE -> CoreScreen(
                            state = coreState,
                            onInputChange = viewModel::updateCoreInput,
                            onToggleForged = viewModel::toggleCoreForgedSeal,
                            onBallastChange = viewModel::updateCoreBallast,
                            onChaosChange = viewModel::updateChaosEnergy,
                            onStabilityChange = viewModel::updateStabilityInput,
                            onSelectWagon = viewModel::selectWagon,
                            onRunCycle = viewModel::runCoreCycle
                        )
                        LogosDestination.GEOMETRY -> GeometryScreen(
                            state = geometryState,
                            onSelectDiagram = viewModel::selectDiagram,
                            onOriginChange = viewModel::updateMobileOrigin,
                            onRadialChange = viewModel::updateRadial,
                            onRouteChange = viewModel::updateNodeRoute,
                            onPlasmaChange = viewModel::updatePlasma,
                            onDilationChange = viewModel::updateDilation,
                            onScaleChange = viewModel::updateScale
                        )
                        LogosDestination.MEMORY -> MemoryScreen(
                            state = memoryState,
                            onNewPacketChange = viewModel::updateNewPacket,
                            onIngest = viewModel::ingestSdhmPacket,
                            onDecay = viewModel::decaySdhm,
                            onQuarantine = viewModel::quarantineSdhm,
                            onRevive = viewModel::reviveSdhm,
                            onSearchChange = viewModel::updateSdhmSearch,
                            onClipboardChange = viewModel::updateClipboard,
                            onAppendLedger = viewModel::appendLedgerRecord,
                            onTamperLedger = viewModel::tamperLedgerRecord,
                            onDriftSig = viewModel::tamperWorkingSignature,
                            onRestoreLedger = viewModel::restoreLedger,
                            onKernelChange = viewModel::updateKernel
                        )
                        LogosDestination.SECURITY -> SecurityScreen(
                            state = securityState,
                            onSelectTab = viewModel::selectSecurityTab,
                            onPayloadChange = viewModel::updateShieldPayload,
                            onSubmitShield = viewModel::submitShieldPacket,
                            onFloodShield = viewModel::floodShieldIdentical,
                            onCyberParamsChange = viewModel::updateCyberParams,
                            onEvaluateCyber = viewModel::evaluateCyberAccess,
                            onResetCyber = viewModel::resetCyberDoor
                        )
                        LogosDestination.DOMAINS -> DomainsScreen(
                            state = domainsState,
                            onSelectTab = viewModel::selectDomainsTab,
                            onCoandaChange = viewModel::updateCoanda,
                            onMacroGridChange = viewModel::updateMacroGrid,
                            onEndroChange = viewModel::updateEndro,
                            onChannelCdrChange = viewModel::updateChannelCdr,
                            onRunTests = viewModel::runSelfTests
                        )
                        LogosDestination.ASK_AI -> AskAiScreen(
                            state = askAiState,
                            onInputChange = viewModel::updateQaInput,
                            onSendQuestion = viewModel::sendQaQuestion,
                            onToggleUseProxy = viewModel::toggleQaUseProxy,
                            onProxyUrlChange = viewModel::updateQaProxyUrl,
                            onClearHistory = viewModel::clearQaHistory
                        )
                        LogosDestination.EXPORT -> ExportScreen(
                            state = exportState,
                            onSelectFormat = viewModel::selectExportFormat,
                            onTamperPreview = viewModel::tamperExportPreview,
                            onRestorePreview = viewModel::restoreExportPreview,
                            onExpectedDigestChange = viewModel::updateExpectedDigest,
                            onVerifyIntegrity = viewModel::verifyExportIntegrity,
                            onFeedback = viewModel::setExportFeedback
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPlatformTopBar(
    destinations: List<LogosDestination>,
    currentDest: LogosDestination,
    onSelect: (LogosDestination) -> Unit
) {
    Surface(
        color = SurfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        text = "Logos Dual",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "L=0 • 10^18",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = SovereignGold,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEach { dest ->
                        val selected = dest == currentDest
                        Surface(
                            onClick = { onSelect(dest) },
                            color = if (selected) SymmetricCyanDim else SurfaceDeep,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) SymmetricCyan else HairlineBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .testTag("top_nav_${dest.route}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    tint = if (selected) SymmetricCyan else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = dest.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) SymmetricCyan else TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
        }
    }
}

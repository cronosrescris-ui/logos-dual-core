package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BlurCircular
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.GeometryEngines
import com.example.core.LogosCatalog
import com.example.core.LogosConstants
import com.example.ui.GeometryUiState
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LabeledIntSlider
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GeometryScreen(
    state: GeometryUiState,
    onSelectDiagram: (Int) -> Unit,
    onOriginChange: (Int, Int) -> Unit,
    onRadialChange: (Int, Int) -> Unit,
    onRouteChange: (Int, Int) -> Unit,
    onPlasmaChange: (Int, Int) -> Unit,
    onDilationChange: (Int) -> Unit,
    onScaleChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMotif = LogosCatalog.schematicMotifs.first { it.id == state.selectedDiagramId }
    val dilationZone = GeometryEngines.polarThresholdZone(state.dilationClass)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageBannerHeader(
                eyebrow = "X11 GEOMETRIC PRINCIPLE • 9 MOTIFS",
                title = "Schematic Index",
                subtitle = "Mobile origin O(s) in local curvature, scaling invariance 1x/10x/100x, radial routing, and plasma 4:6 confinement.",
                statusText = "50 MODULES",
                statusColor = SymmetricCyan
            )
        }

        // Interactive 9-Motif Schematic Canvas Viewer
        item {
            InstrumentCard {
                SectionHeader(
                    title = "${activeMotif.code} — ${activeMotif.title}",
                    subtitle = activeMotif.formula,
                    badge = "MOTIF ${activeMotif.id}/9",
                    badgeColor = SovereignGold,
                    icon = Icons.Rounded.AutoGraph
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LogosCatalog.schematicMotifs.forEach { motif ->
                        SelectablePill(
                            label = "D${motif.id}",
                            selected = motif.id == state.selectedDiagramId,
                            accent = SovereignGold,
                            onClick = { onSelectDiagram(motif.id) },
                            testTag = "diagram_pill_${motif.id}"
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    SchematicMotifCanvas(
                        diagramId = state.selectedDiagramId,
                        scaleFactor = state.scaleFactor,
                        dilationClass = state.dilationClass,
                        routePath = state.routePath,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    )
                }
                Text(
                    text = activeMotif.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Mobile Origin O(s) & Scaling/Dilation Controls
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Mobile Origin O(s) & Dilation",
                    subtitle = "O(s) = (K * PHI + Gamma * DELTA_ZERO) mod ONE",
                    badge = dilationZone,
                    badgeColor = when (dilationZone) {
                        "BELOW_5" -> VerifiedEmerald
                        "BELOW_9" -> SovereignGold
                        else -> AsymmetricMagenta
                    },
                    icon = Icons.Rounded.Explore
                )
                LabeledIntSlider(
                    label = "Curvature K(s)",
                    value = state.curvatureTenths,
                    range = 1..50,
                    unit = "×0.1",
                    accent = SymmetricCyan,
                    onValueChange = { onOriginChange(it, state.gammaTenths) },
                    testTag = "geo_curvature_slider"
                )
                LabeledIntSlider(
                    label = "Resonance Gamma_s",
                    value = state.gammaTenths,
                    range = 1..40,
                    unit = "×0.1",
                    accent = AsymmetricMagenta,
                    onValueChange = { onOriginChange(state.curvatureTenths, it) },
                    testTag = "geo_gamma_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile(
                        label = "Origin O(s')",
                        value = LogosConstants.formatFixed(state.mobileOrigin.origin, 5),
                        accent = SovereignGold,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Cross-Check",
                        value = if (state.mobileOrigin.crossCheckOk) "EXACT" else "DRIFT",
                        accent = if (state.mobileOrigin.crossCheckOk) VerifiedEmerald else AsymmetricMagenta,
                        subtext = "c_b=${LogosConstants.formatFixed(state.mobileOrigin.crossedConeCb, 3)}",
                        modifier = Modifier.weight(1f)
                    )
                }
                HairlineSpacer()
                LabeledIntSlider(
                    label = "Polar Dilation Class (thresholds <5 and <9)",
                    value = state.dilationClass,
                    range = 0..12,
                    accent = SovereignGold,
                    onValueChange = onDilationChange,
                    testTag = "geo_dilation_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1L, 10L, 100L).forEach { s ->
                        SelectablePill(
                            label = "Scale ${s}x",
                            selected = state.scaleFactor == s,
                            accent = SymmetricCyan,
                            onClick = { onScaleChange(s) },
                            testTag = "geo_scale_$s"
                        )
                    }
                }
                KeyValueRow(
                    "Scaling Invariance (3:5:8)",
                    if (GeometryEngines.scalingInvarianceCheck(listOf(3, 5, 8), state.scaleFactor)) "PRESERVED" else "BROKEN",
                    VerifiedEmerald
                )
            }
        }

        // Radial Address & Node Route Walker
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Radial Addressing & Node Route",
                    subtitle = "Mixed-radix 000/5/8²/9 & Glowing Network 0-9",
                    badge = state.radialAddress.address,
                    badgeColor = SymmetricCyan,
                    icon = Icons.Rounded.Route
                )
                LabeledIntSlider(
                    label = "Radial Depth (0..4)",
                    value = state.radialDepth,
                    range = 0..4,
                    accent = SymmetricCyan,
                    onValueChange = { onRadialChange(it, state.radialBranch) },
                    testTag = "geo_radial_depth_slider"
                )
                val maxBranch = when (state.radialDepth) {
                    0 -> 0
                    1 -> 4
                    2 -> 319
                    else -> 998
                }
                if (maxBranch > 0) {
                    LabeledIntSlider(
                        label = "Branch Index (capacity ${state.radialAddress.capacity})",
                        value = state.radialBranch.coerceAtMost(maxBranch),
                        range = 0..maxBranch,
                        accent = SovereignGold,
                        onValueChange = { onRadialChange(state.radialDepth, it) },
                        testTag = "geo_radial_branch_slider"
                    )
                }
                KeyValueRow("Components / Fanout", "${state.radialAddress.components} (fanout ${state.radialAddress.fanout})")
                HairlineSpacer()
                Text("Node Route Start (Diagram 7)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LogosConstants.NODE_ROUTE.forEach { n ->
                        SelectablePill(
                            label = "$n",
                            selected = state.routeStart == n,
                            accent = AsymmetricMagenta,
                            onClick = { onRouteChange(n, state.routeHops) },
                            testTag = "route_start_$n"
                        )
                    }
                }
                LabeledIntSlider(
                    label = "Hops",
                    value = state.routeHops,
                    range = 1..15,
                    accent = AsymmetricMagenta,
                    onValueChange = { onRouteChange(state.routeStart, it) },
                    testTag = "geo_route_hops_slider"
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = state.routePath.joinToString(" → "),
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Plasma-Magnetic 4:6 Confinement Coupler
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Plasma-Magnetic 4:6 Coupler",
                    subtitle = "4 upper vs 6 lower synchronization modules (autonomous vortex)",
                    badge = if (state.plasmaResonance.coherenceLocked) "LOCKED" else "UNLOCKED",
                    badgeColor = if (state.plasmaResonance.coherenceLocked) VerifiedEmerald else AsymmetricMagenta,
                    icon = Icons.Rounded.BlurCircular
                )
                LabeledIntSlider(
                    label = "Magnetic Field B (milli-units; 872 locked)",
                    value = state.plasmaFieldMilli,
                    range = 200..1500,
                    accent = SymmetricCyan,
                    onValueChange = { onPlasmaChange(it, state.plasmaPressureTenths) },
                    testTag = "geo_plasma_field_slider"
                )
                LabeledIntSlider(
                    label = "Local Plasma Pressure (×0.1 threshold)",
                    value = state.plasmaPressureTenths,
                    range = 0..60,
                    accent = AsymmetricMagenta,
                    onValueChange = { onPlasmaChange(state.plasmaFieldMilli, it) },
                    testTag = "geo_plasma_pressure_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile(
                        label = "Module Ratio",
                        value = state.plasmaResonance.ratioLabel,
                        accent = SovereignGold,
                        subtext = "No external sensors",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Drawer",
                        value = state.drawerState.drawer,
                        accent = if (state.drawerState.drawer == "CLOSING") AsymmetricMagenta else VerifiedEmerald,
                        subtext = "${state.drawerState.closurePermille}‰ closed",
                        modifier = Modifier.weight(1f)
                    )
                }
                KeyValueRow(
                    "Normalized Deviation",
                    LogosConstants.formatFixed(state.plasmaResonance.normalizedDeviation, 8),
                    if (state.plasmaResonance.coherenceLocked) VerifiedEmerald else TextMuted
                )
                Text(
                    text = "Tolerance threshold RADICAL_0 = ${LogosConstants.formatFixed(LogosConstants.RADICAL_0, 8)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun SchematicMotifCanvas(
    diagramId: Int,
    scaleFactor: Long,
    dilationClass: Int,
    routePath: List<Int>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val minDim = minOf(w, h)

        when (diagramId) {
            1 -> { // Crossed Cones & Circle O(s)
                val half = minDim * 0.42f
                val topCone = Path().apply {
                    moveTo(cx - half, cy - half)
                    lineTo(cx + half, cy - half)
                    lineTo(cx, cy)
                    close()
                }
                val botCone = Path().apply {
                    moveTo(cx - half, cy + half)
                    lineTo(cx + half, cy + half)
                    lineTo(cx, cy)
                    close()
                }
                drawPath(topCone, SymmetricCyan, style = Stroke(3f))
                drawPath(botCone, AsymmetricMagenta, style = Stroke(3f))
                drawLine(TextMuted.copy(alpha = 0.6f), Offset(cx, 6f), Offset(cx, h - 6f), strokeWidth = 1.5f)
                drawCircle(SovereignGold, radius = minDim * 0.22f, center = Offset(cx, cy), style = Stroke(3f))
                drawCircle(Color.White, radius = 5f, center = Offset(cx, cy))
            }
            2 -> { // Scaling Invariance 1x/10x/100x
                val sizes = listOf(0.18f, 0.28f, 0.40f)
                val xs = listOf(w * 0.22f, w * 0.50f, w * 0.78f)
                val activeIdx = when (scaleFactor) {
                    1L -> 0
                    10L -> 1
                    else -> 2
                }
                xs.forEachIndexed { idx, x ->
                    val r = minDim * sizes[idx]
                    val alpha = if (idx == activeIdx) 1f else 0.42f
                    val tri = Path().apply {
                        moveTo(x, cy - r)
                        lineTo(x - r, cy + r * 0.85f)
                        lineTo(x + r, cy + r * 0.85f)
                        close()
                    }
                    drawPath(tri, SovereignGold.copy(alpha = alpha), style = Stroke(2.5f))
                    drawRect(
                        SymmetricCyan.copy(alpha = alpha),
                        topLeft = Offset(x - r * 0.48f, cy - r * 0.25f),
                        size = Size(r * 0.96f, r * 0.96f),
                        style = Stroke(2.5f)
                    )
                    drawCircle(
                        AsymmetricMagenta.copy(alpha = alpha),
                        radius = r * 0.34f,
                        center = Offset(x, cy + r * 0.23f),
                        style = Stroke(2.5f)
                    )
                }
            }
            3 -> { // Funnel Probe
                val topW = minDim * 0.55f
                val funnel = Path().apply {
                    moveTo(cx - topW, cy - minDim * 0.42f)
                    lineTo(cx + topW, cy - minDim * 0.42f)
                    lineTo(cx + 12f, cy + minDim * 0.42f)
                    lineTo(cx - 12f, cy + minDim * 0.42f)
                    close()
                }
                drawPath(funnel, SymmetricCyan, style = Stroke(3f))
                for (i in 1..4) {
                    val t = i / 5f
                    val y = cy - minDim * 0.42f + t * minDim * 0.84f
                    val hw = topW * (1f - t) + 12f * t
                    drawLine(SymmetricCyan.copy(alpha = 0.4f), Offset(cx - hw, y), Offset(cx + hw, y), 1.5f)
                }
                drawLine(Color(0xFFF43F5E), Offset(cx, 6f), Offset(cx, h - 6f), strokeWidth = 3.5f)
                drawCircle(SovereignGold, radius = 12f, center = Offset(cx, cy - 10f))
            }
            4 -> { // Conical Grid Confinement (4:6)
                for (i in 0..5) {
                    val t = i / 5f
                    val y = 18f + t * (h - 46f)
                    val rw = minDim * (0.48f - t * 0.38f)
                    val rh = rw * 0.26f
                    drawOval(
                        color = if (i % 2 == 0) SymmetricCyan else AsymmetricMagenta,
                        topLeft = Offset(cx - rw, y - rh / 2f),
                        size = Size(rw * 2f, rh),
                        style = Stroke(2.2f)
                    )
                }
                drawLine(SovereignGold, Offset(cx - minDim * 0.48f, 18f), Offset(cx, h - 28f), 2f)
                drawLine(SovereignGold, Offset(cx + minDim * 0.48f, 18f), Offset(cx, h - 28f), 2f)
                drawCircle(VerifiedEmerald, radius = 6f, center = Offset(cx, h - 28f))
            }
            5 -> { // Bifurcation Funnel
                val topW = minDim * 0.56f
                val funnel = Path().apply {
                    moveTo(cx - topW, cy - minDim * 0.42f)
                    lineTo(cx + topW, cy - minDim * 0.42f)
                    lineTo(cx + 18f, cy + minDim * 0.16f)
                    lineTo(cx - 18f, cy + minDim * 0.16f)
                    close()
                }
                drawPath(funnel, AsymmetricMagenta, style = Stroke(3f))
                val zeroPts = listOf(Offset(cx - 50f, cy - 45f), Offset(cx - 18f, cy - 22f), Offset(cx - 34f, cy - 62f))
                val onePts = listOf(Offset(cx + 42f, cy - 45f), Offset(cx + 18f, cy - 20f), Offset(cx + 58f, cy - 60f))
                zeroPts.forEach { drawCircle(SymmetricCyan, 5f, it, style = Stroke(2f)) }
                onePts.forEach { drawLine(VerifiedEmerald, Offset(it.x, it.y - 6f), Offset(it.x, it.y + 6f), 2.5f) }
                drawCircle(SovereignGold, radius = minDim * 0.13f, center = Offset(cx, cy + minDim * 0.34f), style = Stroke(3f))
            }
            6 -> { // Radial Coordinate Grid
                for (ring in 1..4) {
                    val r = minDim * 0.11f * ring
                    drawCircle(SymmetricCyan.copy(alpha = 0.7f - ring * 0.1f), r, Offset(cx, cy), style = Stroke(1.8f))
                }
                for (k in 0 until 8) {
                    val ang = (k * 45.0) * PI / 180.0
                    val end = Offset(cx + cos(ang).toFloat() * minDim * 0.44f, cy + sin(ang).toFloat() * minDim * 0.44f)
                    drawLine(SymmetricCyan.copy(alpha = 0.45f), Offset(cx, cy), end, 1.5f)
                }
                drawCircle(SovereignGold, radius = minDim * 0.11f, center = Offset(cx, cy), style = Stroke(3f))
            }
            7 -> { // Glowing Node Network 0-9
                val r = minDim * 0.40f
                val coords = (0..9).map { n ->
                    val ang = (-90.0 + n * 36.0) * PI / 180.0
                    Offset(cx + cos(ang).toFloat() * r, cy + sin(ang).toFloat() * r)
                }
                // Highlight current route
                for (i in 0 until routePath.size - 1) {
                    val a = coords[routePath[i]]
                    val b = coords[routePath[i + 1]]
                    drawLine(AsymmetricMagenta.copy(alpha = 0.9f), a, b, strokeWidth = 2.8f, cap = StrokeCap.Round)
                }
                coords.forEachIndexed { idx, pt ->
                    val active = idx in routePath
                    drawCircle(SurfaceDeep, 12f, pt)
                    drawCircle(
                        if (active) SovereignGold else SymmetricCyan.copy(alpha = 0.5f),
                        12f,
                        pt,
                        style = Stroke(2.4f)
                    )
                }
            }
            8 -> { // Polar Grid Variable Dilation
                val maxR = minDim * 0.44f
                for (i in 1..5) {
                    val r = maxR * (i / 5f)
                    val col = when {
                        i == 3 -> VerifiedEmerald
                        i == 5 -> AsymmetricMagenta
                        else -> SymmetricCyan.copy(alpha = 0.5f)
                    }
                    drawCircle(col, r, Offset(cx, cy), style = Stroke(2f))
                }
                for (k in 0 until 12) {
                    val ang = k * 30.0 * PI / 180.0
                    drawLine(
                        SymmetricCyan.copy(alpha = 0.35f),
                        Offset(cx, cy),
                        Offset(cx + cos(ang).toFloat() * maxR, cy + sin(ang).toFloat() * maxR),
                        1.4f
                    )
                }
                val markerR = (maxR * (dilationClass.coerceIn(0, 12) / 12f))
                drawCircle(SovereignGold, radius = markerR, center = Offset(cx, cy), style = Stroke(3.2f))
            }
            else -> { // Diagram 9: Measurement Cross Δ0 Δ4 Δ5 Δ9
                val arm = minDim * 0.44f
                drawLine(SymmetricCyan, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 3f)
                drawLine(SymmetricCyan, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 3f)
                drawCircle(SovereignGold, radius = minDim * 0.16f, center = Offset(cx, cy), style = Stroke(3f))
                listOf(
                    Offset(cx, cy - arm), Offset(cx, cy + arm),
                    Offset(cx - arm, cy), Offset(cx + arm, cy)
                ).forEach { drawCircle(VerifiedEmerald, 6f, it) }
            }
        }
    }
}

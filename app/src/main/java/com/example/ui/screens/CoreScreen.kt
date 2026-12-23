package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LogosCatalog
import com.example.core.LogosConstants
import com.example.ui.CoreUiState
import com.example.ui.components.ConditionChipRow
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LabeledIntSlider
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.SymmetricCyanDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VoidBackground

@Composable
fun CoreScreen(
    state: CoreUiState,
    onInputChange: (String) -> Unit,
    onToggleForged: (Boolean) -> Unit,
    onBallastChange: (Int) -> Unit,
    onChaosChange: (Int) -> Unit,
    onStabilityChange: (Int) -> Unit,
    onSelectWagon: (Int) -> Unit,
    onRunCycle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cycle = state.cycleResult
    val activeStage = cycle.stages.getOrNull(state.selectedWagonIndex) ?: cycle.stages.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageBannerHeader(
                eyebrow = "AXIAL-LOGOS OMEGA • X12 GENESIS",
                title = "Logos Dual Core",
                subtitle = "Deterministic BigInteger engine at 10^18 scale. Zero floats, zero randomness, exact Unit Zero L=0.",
                statusText = if (cycle.admitted) "L0 ADMITTED" else "GATE BLOCKED",
                statusColor = if (cycle.admitted) VerifiedEmerald else BreachCrimson
            )
        }

        // Top KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "O333 Anchor",
                    value = "${cycle.signature} / 332",
                    accent = SovereignGold,
                    subtext = "Shadow: ${cycle.shadowState}",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Wagons",
                    value = "${cycle.wagons.size}",
                    accent = SymmetricCyan,
                    subtext = "${cycle.journalRecords} pulse-9",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Ballast",
                    value = "${cycle.ballast.ballast} / 64",
                    accent = if (cycle.ballast.capped) BreachCrimson else VerifiedEmerald,
                    subtext = if (cycle.ballast.capped) "OVER CAP" else "WITHIN CAP",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Seven Gyroscopic Lines Canvas & Controls
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Seven Gyroscopic Lines & The Eye",
                    subtitle = "Lines 1-3 CW (O11) vs Lines 5-7 CCW (O7) -> Line 4 (L=0)",
                    badge = "ZERO-SUM",
                    badgeColor = SovereignGold,
                    icon = Icons.Rounded.Balance
                )
                GyroscopicLinesCanvas(
                    pulse = activeStage?.wagon?.pulse ?: 4,
                    sinePm = activeStage?.sevenLines?.forceSinePermille ?: 757,
                    cosinePm = activeStage?.sevenLines?.forceCosinePermille ?: 653,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                )
                if (activeStage != null) {
                    val sl = activeStage.sevenLines
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile("CW (O11)", sl.clockwise.divide(LogosConstants.ONE).toString(), AsymmetricMagenta, modifier = Modifier.weight(1f))
                        MetricTile("CCW (O7)", sl.counter.divide(LogosConstants.ONE).toString(), SymmetricCyan, modifier = Modifier.weight(1f))
                        MetricTile("Residual", sl.residual.toString(), VerifiedEmerald, subtext = "eye+brake=0", modifier = Modifier.weight(1f))
                    }
                }
                OutlinedTextField(
                    value = state.streamInput,
                    onValueChange = onInputChange,
                    label = { Text("Input data stream (UTF-8 -> golden brackets)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SymmetricCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = SymmetricCyan,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = SymmetricCyan
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("core_stream_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Simulate forged external seal", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("Tests Path A pass / Path B EFORGEDSEAL refusal", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Switch(
                        checked = state.forgedSeal,
                        onCheckedChange = onToggleForged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidBackground,
                            checkedTrackColor = BreachCrimson
                        ),
                        modifier = Modifier.testTag("core_forged_switch")
                    )
                }
                LabeledIntSlider(
                    label = "Ballast Load (Cap = 64)",
                    value = state.ballastLoad,
                    range = 0..100,
                    accent = if (state.ballastLoad > 64) BreachCrimson else SovereignGold,
                    onValueChange = onBallastChange,
                    testTag = "core_ballast_slider"
                )
                Button(
                    onClick = onRunCycle,
                    colors = ButtonDefaults.buttonColors(containerColor = SymmetricCyan, contentColor = VoidBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("core_run_cycle_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run deterministic cycle", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Execute Deterministic Cycle", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Pulse 4-6-8-9 Wagons & Golden Brackets
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Pulse 4-6-8-9 Wagons",
                    subtitle = "Tap a wagon to inspect ((pixel)) golden brackets",
                    badge = if (cycle.stages.lastOrNull()?.wagon?.let { it.pulse == 9 && it.complete } == true) "CLOSED" else "OPEN",
                    badgeColor = if (cycle.stages.lastOrNull()?.wagon?.let { it.pulse == 9 && it.complete } == true) VerifiedEmerald else BreachCrimson,
                    icon = Icons.Rounded.Hub
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cycle.wagons.forEachIndexed { idx, w ->
                        val selected = idx == state.selectedWagonIndex
                        val accent = when (w.pulse) {
                            9 -> SovereignGold
                            8 -> VerifiedEmerald
                            6 -> AsymmetricMagenta
                            else -> SymmetricCyan
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectWagon(idx) }
                                .testTag("wagon_chip_$idx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) accent.copy(alpha = 0.2f) else SurfaceDeep,
                            border = BorderStroke(1.dp, if (selected) accent else HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "P${w.pulse}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                                Text(
                                    text = if (w.complete) "${w.values.size}/${w.pulse}" else "PART ${w.values.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (w.complete) TextSecondary else BreachCrimson
                                )
                            }
                        }
                    }
                }
                if (activeStage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceDeep,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeStage.wagon.pixels.joinToString(" "),
                                fontFamily = JetBrainsMonoFont,
                                style = MaterialTheme.typography.labelMedium,
                                color = SovereignGold
                            )
                            HairlineSpacer()
                            KeyValueRow("Hex Sector / Phase", "Sector ${activeStage.sector} / Level ${activeStage.axialChamber.level}")
                            KeyValueRow("Temporal Eye", if (activeStage.temporalEye.eyeOpen) "OPEN (Pulse 9)" else "CLOSED (Pulse ${activeStage.wagon.pulse})")
                            KeyValueRow("V16 Mapped (mod 333)", "${activeStage.v16.mapped}  (11⁴-10⁴=4641)")
                            KeyValueRow("CG1100 Anchored (mod 8)", "${activeStage.cg1100.anchored}  [${activeStage.cg1100.verdict.take(15)}...]")
                            KeyValueRow("Mirror 33 Pair", "${activeStage.mirror33.residue} + ${activeStage.mirror33.mirror} = ${activeStage.mirror33.pairSum}")
                            KeyValueRow("Reserve Operator / Fractal", "${activeStage.reserveOperator.workingDeck} • ${activeStage.fractalScale.kind}")
                            KeyValueRow("Anti-Drone Scan", "Asym ${activeStage.antiDrone.scanAsymmetry} • Vortex ${activeStage.antiDrone.vortexCapture}")
                            KeyValueRow("Genomic Stabilizer", "N=${activeStage.genomic.nucleus} B=${activeStage.genomic.blood} R=${activeStage.genomic.resonator}")
                        }
                    }
                }
            }
        }

        // Operator 13 Convergence Gate
        item {
            InstrumentCard(
                borderColor = if (cycle.gate.admitted) VerifiedEmerald.copy(alpha = 0.5f) else BreachCrimson.copy(alpha = 0.6f)
            ) {
                SectionHeader(
                    title = "Operator 13 — Convergence Gate",
                    subtitle = "Six live mandatory conditions; each fails separately by name",
                    badge = if (cycle.gate.admitted) "6 / 6 PASS" else "${6 - cycle.gate.failed.size} / 6",
                    badgeColor = if (cycle.gate.admitted) VerifiedEmerald else BreachCrimson,
                    icon = Icons.Rounded.Verified
                )
                ConditionChipRow(cycle.gate.conditions)
                HairlineSpacer()
                KeyValueRow("Dual Verdict Path A / Path B", "A=${cycle.verdict.pathA}  B=${cycle.verdict.pathB}  Forged=${cycle.verdict.forgedSeal}",
                    valueColor = if (cycle.verdict.admitted) VerifiedEmerald else BreachCrimson)
                KeyValueRow("Rectangle 7/8 Load", "base=${cycle.baseLoad} bar=${cycle.barLoad} (imb=${cycle.rectangle.imbalance})")
                KeyValueRow("Anchor Journal Tip Seal", cycle.journalTipSeal.take(24) + "…", SymmetricCyan)
            }
        }

        // Inverse Scaling & Stability Reduction
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Inverse Scaling & Phi-Torsion",
                    subtitle = "Larger chaos yields strictly smaller residual: 4641*ONE / (333 + E)",
                    icon = Icons.Rounded.Tune,
                    badge = state.stabilityResult.verdict,
                    badgeColor = if (state.stabilityResult.stable) VerifiedEmerald else AsymmetricMagenta
                )
                LabeledIntSlider(
                    label = "Chaotic Energy E",
                    value = state.chaosEnergy,
                    range = 0..10000,
                    accent = SymmetricCyan,
                    onValueChange = onChaosChange,
                    testTag = "core_chaos_slider"
                )
                KeyValueRow(
                    "Inverse Scaling Residual",
                    LogosConstants.formatFixed(state.inverseScalingResidual, 6),
                    SymmetricCyan
                )
                HairlineSpacer()
                LabeledIntSlider(
                    label = "Initial Signal Magnitude (units)",
                    value = state.stabilityInputUnits,
                    range = 1..100,
                    unit = "ONE",
                    accent = AsymmetricMagenta,
                    onValueChange = onStabilityChange,
                    testTag = "core_stability_slider"
                )
                KeyValueRow(
                    "Reduced Signal (PHI steps: ${state.stabilityResult.steps})",
                    "${LogosConstants.formatFixed(state.stabilityResult.reduced, 4)} (${state.stabilityResult.stabilityPermille}‰)",
                    if (state.stabilityResult.stable) VerifiedEmerald else AsymmetricMagenta
                )
            }
        }

        // Exact Constants Table
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Canonical 10^18 Constants",
                    subtitle = "Rectified Genesis / Shadow / Shield / SDHM values",
                    icon = Icons.Rounded.DataObject,
                    badge = "EXACT INT",
                    badgeColor = SovereignGold
                )
                LogosCatalog.constants.forEachIndexed { idx, spec ->
                    if (idx > 0) HairlineSpacer()
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(spec.name, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SovereignGold)
                            Text(spec.exactValue, style = MaterialTheme.typography.labelSmall, color = SymmetricCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(spec.role, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (spec.note.isNotEmpty()) {
                            Text(spec.note, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }

        // M0-M4 Maturity Matrix
        item {
            InstrumentCard {
                SectionHeader(
                    title = "M0–M4 Maturity Matrix",
                    subtitle = "A1 Alignment Contract — Non-Mixing Rule",
                    icon = Icons.Rounded.Shield,
                    badge = "A1 ANCHOR",
                    badgeColor = AsymmetricMagenta
                )
                LogosCatalog.maturityMatrix.forEachIndexed { idx, m ->
                    if (idx > 0) HairlineSpacer()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        StatusPill(
                            text = m.code,
                            color = when (m.code) {
                                "M0", "M1" -> VerifiedEmerald
                                "M2" -> SymmetricCyan
                                "M3" -> SovereignGold
                                else -> AsymmetricMagenta
                            }
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(m.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(m.scope, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("Forbidden: ${m.forbidden}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }

        item {
            HonestNoticeBanner(
                "All calculations run in exact BigInteger arithmetic inside this app. Physics, bio-coherence, and aerospace screens are deterministic integer specification models (M0–M2) and do not claim external hardware or clinical certification."
            )
        }
    }
}

@Composable
private fun GyroscopicLinesCanvas(
    pulse: Int,
    sinePm: Int,
    cosinePm: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDeep,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val cx = w / 2f

            // Lines 1-3 CW (Magenta, O11 triangle deviation force)
            for (i in 0 until 3) {
                val y = cy - (26f + i * 18f) * (h / 180f)
                val shift = (sinePm / 1000f) * 18f
                drawLine(
                    color = AsymmetricMagenta.copy(alpha = 0.85f - i * 0.16f),
                    start = Offset(24f, y + shift * 0.25f),
                    end = Offset(w - 24f, y - shift * 0.25f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }

            // Lines 5-7 CCW (Cyan, O7 square opposition)
            for (i in 0 until 3) {
                val y = cy + (26f + i * 18f) * (h / 180f)
                val shift = (cosinePm / 1000f) * 18f
                drawLine(
                    color = SymmetricCyan.copy(alpha = 0.85f - i * 0.16f),
                    start = Offset(24f, y - shift * 0.25f),
                    end = Offset(w - 24f, y + shift * 0.25f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }

            // Line 4: The Eye (Gold horizontal static axis)
            drawLine(
                color = SovereignGold,
                start = Offset(14f, cy),
                end = Offset(w - 14f, cy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // Unit Zero Ring L=0
            val ringRadius = (20f + (pulse * 2f)).coerceAtMost(h * 0.36f)
            drawCircle(
                color = SovereignGold.copy(alpha = 0.18f),
                radius = ringRadius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = SovereignGold,
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = VerifiedEmerald,
                radius = 6f,
                center = Offset(cx, cy)
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GeometryEngines
import com.example.core.LogosCatalog
import com.example.ui.DomainsUiState
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LabeledIntSlider
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.StatusPill
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VoidBackground
import com.example.ui.theme.WarnAmber

@Composable
internal fun CfaTabContent(
    state: DomainsUiState,
    onCoandaChange: (
        stages: Int?, alphaDeg: Int?, pattern: Int?, gapUm: Int?,
        pressureBar: Int?, viscosityCst: Int?, rolyAmp: Int?, rolyHold: Int?, rolyAngle: Int?
    ) -> Unit
) {
    val c = state.coandaResult
    val rp = state.rolySim
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "Dual-Inverted Cones & Fuel Isolation",
                subtitle = "Continuous Flow Architecture: A(z) > 0, zero dead point",
                badge = "R0=${state.chamberSnapshot.r0Mm}mm",
                badgeColor = SymmetricCyan,
                icon = Icons.Rounded.Air
            )
            DualInvertedConesCanvas(inverted = c.inverted, stages = state.stages)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("Min Area", "${state.chamberSnapshot.minAreaMm2} mm²", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("Force @10bar", "${state.chamberSnapshot.minForce10BarN} N", SovereignGold, modifier = Modifier.weight(1f))
            }
            HairlineSpacer()
            GeometryEngines.cfaFuels.forEach { fuel ->
                KeyValueRow(
                    fuel.name,
                    "${fuel.pulseEnergyKj}  •  gap ≥ ${fuel.isolationGapMs}",
                    valueColor = TextPrimary
                )
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "Inverse Coanda Heart Section",
                subtitle = "Declared integer proxy model (optimal 5 stg, 16°, 100 µm, 300 bar = 795‰)",
                badge = if (c.inverted) "SCORE ${c.scorePermille}‰" else "COLLAPSE",
                badgeColor = if (c.inverted) VerifiedEmerald else BreachCrimson,
                icon = Icons.Rounded.Air
            )
            LabeledIntSlider("Stages", state.stages, 1..5, "stg", SymmetricCyan, { onCoandaChange(it, null, null, null, null, null, null, null, null) }, "cfa_stages_slider")
            LabeledIntSlider("Cone Half-Angle α", state.alphaDeg, 2..30, "°", SymmetricCyan, { onCoandaChange(null, it, null, null, null, null, null, null, null) }, "cfa_alpha_slider")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Equal", 1 to "Ascending", 2 to "Descending").forEach { (id, label) ->
                    SelectablePill(
                        label = label,
                        selected = state.pattern == id,
                        accent = SovereignGold,
                        onClick = { onCoandaChange(null, null, id, null, null, null, null, null, null) },
                        testTag = "cfa_pattern_$id"
                    )
                }
            }
            LabeledIntSlider("Channel Gap", state.gapUm, 20..500, "µm", SovereignGold, { onCoandaChange(null, null, null, it, null, null, null, null, null) }, "cfa_gap_slider")
            LabeledIntSlider("Pressure Regime", state.pressureBar, 5..350, "bar", AsymmetricMagenta, { onCoandaChange(null, null, null, null, it, null, null, null, null) }, "cfa_pressure_slider")
            LabeledIntSlider("Viscosity", state.viscosityCst, 5..180, "cSt", SymmetricCyan, { onCoandaChange(null, null, null, null, null, it, null, null, null) }, "cfa_viscosity_slider")

            HairlineSpacer()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("Inversion", "${c.inversionIndex}‰", if (c.inverted) VerifiedEmerald else BreachCrimson, modifier = Modifier.weight(1f))
                MetricTile("Cushion", "${c.cushionUm} µm", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("Sealing", "${c.sealingPermille}‰", SovereignGold, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("Shear Red.", "${c.shearReductionPermille}‰", VerifiedEmerald, modifier = Modifier.weight(1f))
                MetricTile("Entrain.", "${c.entrainmentPermille}‰", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("L=0 Resid.", "${c.l0ResidualPermille}‰", if (c.l0ResidualPermille == 0) VerifiedEmerald else WarnAmber, modifier = Modifier.weight(1f))
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "Roly-Poly Transient Response",
                subtitle = "256 forced ticks (pulse 4-6-8-9) + 192 free return ticks",
                badge = rp.outcome,
                badgeColor = when (rp.outcome) {
                    "RETURNS" -> VerifiedEmerald
                    "BOUNDED" -> SovereignGold
                    else -> BreachCrimson
                },
                icon = Icons.Rounded.PlayArrow
            )
            RolyPolyWaveformCanvas(samples = rp.samples)
            LabeledIntSlider("Impulse Amplitude", state.rolyAmplitude, 0..210, "‰", AsymmetricMagenta, { onCoandaChange(null, null, null, null, null, null, it, null, null) }, "roly_amp_slider")
            LabeledIntSlider("Hold Ticks", state.rolyHoldTicks, 1..16, "t", SovereignGold, { onCoandaChange(null, null, null, null, null, null, null, it, null) }, "roly_hold_slider")
            LabeledIntSlider("Push Angle", state.rolyAngleDeg, 0..75, "°", SymmetricCyan, { onCoandaChange(null, null, null, null, null, null, null, null, it) }, "roly_angle_slider")
            HairlineSpacer()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("Max Tilt", "${rp.maxTiltPermille}‰", AsymmetricMagenta, modifier = Modifier.weight(1f))
                MetricTile("Pressure", "${rp.pressureMin}-${rp.pressureMax}", SovereignGold, modifier = Modifier.weight(1f))
                MetricTile("Return", rp.returnTicksAfterRelease?.let { "${it}t" } ?: "—", VerifiedEmerald, modifier = Modifier.weight(1f))
            }
            KeyValueRow(
                "Rule fingerprint unchanged",
                "${rp.fingerprintBefore == rp.fingerprintAfter} (${rp.fingerprintBefore.take(10)})",
                valueColor = if (rp.fingerprintBefore == rp.fingerprintAfter) VerifiedEmerald else BreachCrimson
            )
        }
    }
}

@Composable
internal fun MacroGridTabContent(
    state: DomainsUiState,
    onMacroGridChange: (tick: Long?, dielectricMicro: Int?, dopplerHz: Int?, altM: Int?, mirrorForged: Boolean?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "National 4-Relay Passive Mesh",
                subtitle = "Ambient forward-scatter, bistatic ellipse & fusion centroid",
                badge = if (state.fusionResult.hubActive) "HUB ACTIVE" else "GROUND MESH",
                badgeColor = if (state.fusionResult.hubActive) SovereignGold else SymmetricCyan,
                icon = Icons.Rounded.Radar
            )
            MacroGridMeshCanvas(
                relays = state.relayPulses,
                receivers = state.receiverVerdicts,
                fusion = state.fusionResult
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("Fusion Locks", "${state.fusionResult.activeLocks}/3", if (state.fusionResult.activeLocks >= 2) VerifiedEmerald else WarnAmber, modifier = Modifier.weight(1f))
                MetricTile("Ellipse b", "${state.ellipse.semiMinorM} m", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("Multimodal", "${state.multimodal.standing}/3", if (state.multimodal.confirmed) VerifiedEmerald else WarnAmber, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fusion Verdict", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                VerdictBadge(ok = state.fusionResult.activeLocks >= 2, okLabel = "TARGET LOCKED", failLabel = "INSUFFICIENT")
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "Target & Supreme-Mirror [33]",
                subtitle = "Adjust dielectric shift, micro-Doppler, altitude, or forge packet",
                badge = "TICK ${state.gridTick % 10000}",
                badgeColor = SovereignGold,
                icon = Icons.Rounded.Shield
            )
            LabeledIntSlider("Dielectric Shift", state.targetDielectricMicro, 0..60000, "µ", SymmetricCyan, { onMacroGridChange(null, it, null, null, null) }, "grid_dielectric_slider")
            LabeledIntSlider("Micro-Doppler", state.targetDopplerHz, 0..280, "Hz", AsymmetricMagenta, { onMacroGridChange(null, null, it, null, null) }, "grid_doppler_slider")
            LabeledIntSlider("Altitude", state.targetAltM, 100..5000, "m", SovereignGold, { onMacroGridChange(null, null, null, it, null) }, "grid_alt_slider")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Forge Supreme-Mirror [33] Packet", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Switch(
                    checked = state.mirrorForged,
                    onCheckedChange = { onMacroGridChange(null, null, null, null, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = BreachCrimson, checkedTrackColor = BreachCrimson.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("grid_mirror_forge_switch")
                )
            }
            HairlineSpacer()
            KeyValueRow(
                "Mirror [33] decision",
                "${state.mirrorDecision.state} (res ${state.mirrorDecision.o333Residue})",
                valueColor = if (!state.mirrorDecision.sovereigntyLock) VerifiedEmerald else BreachCrimson
            )
            KeyValueRow(
                "Multimodal 2-of-3",
                "A:${state.multimodal.acoustic} IR:${state.multimodal.infrared} Opt:${state.multimodal.optical}",
                valueColor = if (state.multimodal.confirmed) VerifiedEmerald else TextSecondary
            )
            state.relayPulses.forEach { r ->
                KeyValueRow(r.relayId, "${r.pulseWidthNs} ns • ${r.stateHex}", valueColor = SymmetricCyan)
            }
        }
    }
}

@Composable
internal fun EndroScanTabContent(
    state: DomainsUiState,
    onEndroChange: (spikeHour: Int?, spikeMicro: Int?, channel: String?) -> Unit,
    onChannelCdrChange: (Int, Int) -> Unit
) {
    val channels = listOf("cortisol", "insulin_glucose", "thyroid", "estrogen", "testosterone", "autonomic")
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "24-Tick Synthetic Circadian Stream",
                subtitle = "VCZ Protocol & C.D.R. curve (Bands A: 300/600/800 • B: 300/500/700/850‰)",
                badge = state.endroRun.trend,
                badgeColor = SymmetricCyan,
                icon = Icons.Rounded.Favorite
            )
            EndroCircadianCanvas(samples = state.endroRun.samples)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                channels.forEach { ch ->
                    SelectablePill(
                        label = ch,
                        selected = state.endroChannel == ch,
                        accent = AsymmetricMagenta,
                        onClick = { onEndroChange(null, null, ch) },
                        testTag = "endro_ch_$ch"
                    )
                }
            }
            LabeledIntSlider("Spike Hour", state.endroSpikeHour, 0..23, "h", SovereignGold, { onEndroChange(it, null, null) }, "endro_spike_hour_slider")
            LabeledIntSlider("Spike Magnitude", state.endroSpikeMicro, 0..20, "×10⁶µ", AsymmetricMagenta, { onEndroChange(null, it, null) }, "endro_spike_mag_slider")
            val peak = state.endroRun.samples.maxByOrNull { it.cdrPermille }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("Avg C.D.R.", "${state.endroRun.avgCdrPermille}‰", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("Peak C.D.R.", "${peak?.cdrPermille ?: 0}‰", AsymmetricMagenta, modifier = Modifier.weight(1f))
                MetricTile("Band B", peak?.bandB?.take(10) ?: "—", SovereignGold, modifier = Modifier.weight(1f))
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "O8 6-Channel Endocrine Combiner",
                subtitle = "Exact BigInteger formula: 1 − ∏(1 − CDRᵢ)",
                badge = "COMBINED ${state.combinedCdrPermille}‰",
                badgeColor = if (state.combinedCdrPermille < 500) VerifiedEmerald else AsymmetricMagenta,
                icon = Icons.Rounded.Favorite
            )
            channels.forEachIndexed { idx, ch ->
                val value = state.channelCdrs.getOrElse(idx) { 0 }
                LabeledIntSlider(
                    label = ch.replace("_", " ").replaceFirstChar { it.uppercase() },
                    value = value,
                    range = 0..1000,
                    unit = "‰",
                    accent = if (value < 300) VerifiedEmerald else if (value < 700) SovereignGold else BreachCrimson,
                    onValueChange = { onChannelCdrChange(idx, it) },
                    testTag = "endro_combo_$idx"
                )
            }
        }
    }
}

@Composable
internal fun RegistryAndTestsTabContent(
    state: DomainsUiState,
    onRunTests: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "Deterministic Self-Test Suite",
                subtitle = "Live Kotlin/BigInteger boundary checks across all 10 engines",
                badge = state.testReport?.let { "${it.passed}/${it.total}" } ?: "READY",
                badgeColor = if (state.testReport != null && state.testReport.failed == 0) VerifiedEmerald else SymmetricCyan,
                icon = Icons.Rounded.CheckCircle
            )
            Button(
                onClick = onRunTests,
                enabled = !state.testRunning,
                colors = ButtonDefaults.buttonColors(containerColor = SymmetricCyan, contentColor = VoidBackground),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("run_self_tests_button")
            ) {
                if (state.testRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = VoidBackground)
                    Spacer(Modifier.width(8.dp))
                    Text("Running Deterministic Checks…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run Self-Tests", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Run Deterministic Self-Tests", fontWeight = FontWeight.Bold)
                }
            }
            val report = state.testReport
            if (report != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("Total", "${report.total}", SymmetricCyan, modifier = Modifier.weight(1f))
                    MetricTile("Passed", "${report.passed}", VerifiedEmerald, modifier = Modifier.weight(1f))
                    MetricTile("Failed", "${report.failed}", if (report.failed == 0) VerifiedEmerald else BreachCrimson, modifier = Modifier.weight(1f))
                }
                HairlineSpacer()
                report.checks.groupBy { it.suite }.forEach { (suite, list) ->
                    Text(
                        text = "$suite (${list.count { it.passed }}/${list.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SovereignGold
                    )
                    list.forEach { chk ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (chk.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                                contentDescription = if (chk.passed) "Passed" else "Failed",
                                tint = if (chk.passed) VerifiedEmerald else BreachCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = chk.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (chk.passed) TextPrimary else BreachCrimson,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "Architecture Document Catalog",
                subtitle = "12 source specifications synthesized in this app",
                badge = "12 SPECS",
                badgeColor = SovereignGold,
                icon = Icons.Rounded.Description
            )
            LogosCatalog.documents.forEach { doc ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${doc.id} — ${doc.title}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            StatusPill(text = doc.tests, color = SymmetricCyan)
                        }
                        Text(
                            text = "${doc.domain} • ${doc.modules}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold
                        )
                        Text(
                            text = doc.highlight,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        InstrumentCard {
            SectionHeader(
                title = "Attribution & Licensing",
                subtitle = "Public specification vs commercial architecture license",
                badge = "CC BY-NC 4.0",
                badgeColor = SovereignGold,
                icon = Icons.Rounded.Shield
            )
            KeyValueRow("System architecture", "Cristian Popescu", valueColor = TextPrimary, monoValue = false)
            KeyValueRow("Code & audit partner", "Nova, Meta AI assistant", valueColor = SymmetricCyan, monoValue = false)
            KeyValueRow("Earlier contributions", "Gemini, DeepSeek, Microsoft Copilot", valueColor = TextSecondary, monoValue = false)
            HairlineSpacer()
            Text(
                text = "The public specification documents are shared under Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0) for non-commercial sharing and adaptation with attribution. The Logos Dual architecture, its operators, and modules remain under Cristian Popescu's separate commercial license. © 2025–2026 Cristian Popescu.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DualInvertedConesCanvas(inverted: Boolean, stages: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(SurfaceDeep, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val neckHalf = w * 0.08f
            val mouthHalf = w * 0.34f
            val topPath = Path().apply {
                moveTo(cx - mouthHalf, 8f)
                lineTo(cx + mouthHalf, 8f)
                lineTo(cx + neckHalf, h * 0.5f)
                lineTo(cx - neckHalf, h * 0.5f)
                close()
            }
            val botPath = Path().apply {
                moveTo(cx - neckHalf, h * 0.5f)
                lineTo(cx + neckHalf, h * 0.5f)
                lineTo(cx + mouthHalf, h - 8f)
                lineTo(cx - mouthHalf, h - 8f)
                close()
            }
            val coneColor = if (inverted) SymmetricCyan else BreachCrimson
            drawPath(topPath, coneColor.copy(alpha = 0.14f))
            drawPath(topPath, coneColor, style = Stroke(width = 2.5f))
            drawPath(botPath, AsymmetricMagenta.copy(alpha = 0.14f))
            drawPath(botPath, AsymmetricMagenta, style = Stroke(width = 2.5f))

            // Self-centered core jet + stage markers
            drawLine(
                color = if (inverted) VerifiedEmerald else WarnAmber,
                start = Offset(cx, h - 10f),
                end = Offset(cx, 10f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            for (s in 1..stages) {
                val y = h * (s.toFloat() / (stages + 1))
                drawCircle(color = SovereignGold, radius = 4.5f, center = Offset(cx, y))
            }
            // Neck A(z) > 0 indicator
            drawLine(
                color = SovereignGold,
                start = Offset(cx - neckHalf, h * 0.5f),
                end = Offset(cx + neckHalf, h * 0.5f),
                strokeWidth = 3f
            )
        }
        Text(
            text = if (inverted) "SELF-CENTERED JET • A(z) > 0" else "CLASSIC ADHESION RISK",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
            color = if (inverted) VerifiedEmerald else BreachCrimson,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

@Composable
private fun RolyPolyWaveformCanvas(samples: List<GeometryEngines.RolyPolySample>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(SurfaceDeep, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val midY = h / 2f
            drawLine(HairlineBorder, Offset(0f, midY), Offset(w, midY), strokeWidth = 1.5f)
            // Release marker at 256 / 448
            val relX = w * (256f / 448f)
            drawLine(
                color = AsymmetricMagenta.copy(alpha = 0.7f),
                start = Offset(relX, 0f),
                end = Offset(relX, h),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )
            if (samples.size >= 2) {
                val dispPath = Path()
                val presPath = Path()
                samples.forEachIndexed { idx, s ->
                    val x = w * (s.tick.toFloat() / 448f).coerceIn(0f, 1f)
                    val dispY = midY - (s.displacementPermille.coerceIn(-1000, 1000) / 1000f) * (h * 0.44f)
                    val presNorm = ((s.pressurePermille - 1000f) / 1000f).coerceIn(-1f, 1f)
                    val presY = midY - presNorm * (h * 0.38f)
                    if (idx == 0) {
                        dispPath.moveTo(x, dispY)
                        presPath.moveTo(x, presY)
                    } else {
                        dispPath.lineTo(x, dispY)
                        presPath.lineTo(x, presY)
                    }
                }
                drawPath(presPath, SovereignGold.copy(alpha = 0.85f), style = Stroke(width = 2.2f))
                drawPath(dispPath, SymmetricCyan, style = Stroke(width = 2.8f))
            }
        }
        Text(
            text = "CYAN: Tilt  •  GOLD: Pressure  •  DASH: Release",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = TextMuted,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

@Composable
private fun MacroGridMeshCanvas(
    relays: List<GeometryEngines.RelayPulse>,
    receivers: List<GeometryEngines.DetectionVerdict>,
    fusion: GeometryEngines.FusionResult
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .background(SurfaceDeep, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun mapX(lonPm: Int): Float = ((lonPm - 20500) / 6500f).coerceIn(0.08f, 0.92f) * w
            fun mapY(latPm: Int): Float = (1f - ((latPm - 43500) / 4700f).coerceIn(0.08f, 0.92f)) * h

            // Bistatic ellipse guide
            drawOval(
                color = SymmetricCyan.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.18f, h * 0.22f),
                size = Size(w * 0.64f, h * 0.56f),
                style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
            )

            // Relay links
            for (i in relays.indices) {
                val p1 = Offset(mapX(relays[i].lonPermille), mapY(relays[i].latPermille))
                val p2 = Offset(mapX(relays[(i + 1) % relays.size].lonPermille), mapY(relays[(i + 1) % relays.size].latPermille))
                drawLine(HairlineBorder, p1, p2, strokeWidth = 1.5f)
            }

            // Relays
            relays.forEach { r ->
                val c = Offset(mapX(r.lonPermille), mapY(r.latPermille))
                drawCircle(SymmetricCyan.copy(alpha = 0.22f), 11f, c)
                drawCircle(SymmetricCyan, 5.5f, c)
            }

            // Receivers
            receivers.forEach { rec ->
                val c = Offset(mapX(rec.lonPm), mapY(rec.latPm))
                val col = if (rec.locked) VerifiedEmerald else TextMuted
                drawCircle(col.copy(alpha = 0.2f), 10f, c)
                drawCircle(col, 4.5f, c)
            }

            // Fusion centroid
            if (fusion.latPm != null && fusion.lonPm != null) {
                val fc = Offset(mapX(fusion.lonPm), mapY(fusion.latPm))
                drawCircle(AsymmetricMagenta.copy(alpha = 0.25f), 18f, fc)
                drawCircle(SovereignGold, 6.5f, fc)
                drawCircle(AsymmetricMagenta, 14f, fc, style = Stroke(width = 2f))
            }
        }
        Text(
            text = "CYAN: Relays  •  GREEN: Locked RX  •  GOLD: Fusion",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = TextMuted,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

@Composable
private fun EndroCircadianCanvas(samples: List<GeometryEngines.EndroSample>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp)
            .background(SurfaceDeep, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Band thresholds (300, 600, 850 permille)
            listOf(0.3f to VerifiedEmerald, 0.6f to SovereignGold, 0.85f to BreachCrimson).forEach { (frac, col) ->
                val y = h - frac * h
                drawLine(
                    color = col.copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )
            }
            if (samples.size >= 2) {
                val cdrPath = Path()
                val refPath = Path()
                val maxRef = 28_000_000f
                samples.forEachIndexed { idx, s ->
                    val x = w * (idx.toFloat() / (samples.size - 1))
                    val cdrY = h - (s.cdrPermille / 1000f) * h
                    val refY = h - (s.referenceMicro / maxRef).coerceIn(0f, 1f) * h * 0.85f
                    if (idx == 0) {
                        cdrPath.moveTo(x, cdrY)
                        refPath.moveTo(x, refY)
                    } else {
                        cdrPath.lineTo(x, cdrY)
                        refPath.lineTo(x, refY)
                    }
                }
                drawPath(refPath, SymmetricCyan.copy(alpha = 0.65f), style = Stroke(width = 2f))
                drawPath(cdrPath, AsymmetricMagenta, style = Stroke(width = 3f))
            }
        }
        Text(
            text = "MAGENTA: C.D.R.  •  CYAN: Ref Trajectory  •  DASH: 300/600/850‰",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = TextMuted,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

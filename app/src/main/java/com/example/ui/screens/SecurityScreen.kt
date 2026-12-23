package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LogosConstants
import com.example.core.LogosConstants.CYBER_BALLAST_CAP
import com.example.core.LogosConstants.ONE
import com.example.core.LogosConstants.SHIELD_BALLAST_CAP
import com.example.core.MemoryAndSecurityEngines
import com.example.core.MemoryAndSecurityEngines.AccessMode
import com.example.ui.SecurityUiState
import com.example.ui.components.ConditionChipRow
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LabeledIntSlider
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.SelectablePill
import com.example.ui.components.StatusPill
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.BreachCrimsonDim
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
import com.example.ui.theme.WarnAmber
import java.math.BigInteger

@Composable
fun SecurityScreen(
    state: SecurityUiState,
    onSelectTab: (Int) -> Unit,
    onPayloadChange: (String) -> Unit,
    onSubmitShield: (Boolean) -> Unit,
    onFloodShield: (Int) -> Unit,
    onCyberParamsChange: (
        operatorId: String?,
        mode: AccessMode?,
        tick: Long?,
        clearance: Int?,
        contextText: String?,
        op12Seed: Long?
    ) -> Unit,
    onEvaluateCyber: (Boolean) -> Unit,
    onResetCyber: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageBannerHeader(
                eyebrow = "X4 SHIELD • X8 V16-CYBER / V17 / V18",
                title = "Security & Impact Converter",
                subtitle = "Halving ballast coalescing for same-data saturation floods, split-PHI dual verdicts, and domain-separated HMAC-SHA256 door access.",
                statusText = if (state.selectedTab == 0) {
                    if (state.shieldSovereignty?.locked == true) "SOVEREIGN LOCK" else "CHECK LOCK"
                } else {
                    "ESCALATION: ${state.shieldEscalationLevel}"
                },
                statusColor = if (state.selectedTab == 0) {
                    if (state.shieldSovereignty?.locked == true) VerifiedEmerald else WarnAmber
                } else {
                    escalationColor(state.shieldEscalationLevel)
                }
            )
        }

        item {
            SegmentedTabBar(
                tabs = listOf("Logos Shield (X4)", "V16-CYBER (X8)"),
                selectedIndex = state.selectedTab,
                onSelected = onSelectTab,
                accent = AsymmetricMagenta,
                tagPrefix = "security_tab"
            )
        }

        if (state.selectedTab == 0) {
            item {
                ShieldTabContent(
                    state = state,
                    onPayloadChange = onPayloadChange,
                    onSubmitShield = onSubmitShield,
                    onFloodShield = onFloodShield
                )
            }
        } else {
            item {
                CyberTabContent(
                    state = state,
                    onCyberParamsChange = onCyberParamsChange,
                    onEvaluateCyber = onEvaluateCyber,
                    onResetCyber = onResetCyber
                )
            }
        }

        item {
            HonestNoticeBanner(
                text = "M0–M2 Specification Notice: Frame seals are deterministic integrity checks (not sender authentication without a keyed secret). HMAC-SHA256 derivation is deterministic key derivation, not password hashing; security depends on high-entropy master keys. No external certification is claimed."
            )
        }
    }
}

@Composable
private fun ShieldTabContent(
    state: SecurityUiState,
    onPayloadChange: (String) -> Unit,
    onSubmitShield: (Boolean) -> Unit,
    onFloodShield: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "Impact Converter Pipeline",
                subtitle = "Square O7 → Triangle O11 → Circle O8 → Mirror O33 → Golden O333",
                badge = "DUAL PATH",
                badgeColor = SymmetricCyan,
                icon = Icons.Rounded.Shield
            )

            ShieldPipelineCanvas(
                lastStatus = state.shieldLastResult?.status ?: "IDLE",
                converted = state.shieldLastResult?.converted ?: false
            )

            OutlinedTextField(
                value = state.shieldPayload,
                onValueChange = onPayloadChange,
                label = { Text("Packet payload text") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SymmetricCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = SymmetricCyan,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shield_payload_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSubmitShield(false) },
                    enabled = !state.shieldFloodBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerifiedEmerald,
                        contentColor = VoidBackground
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shield_submit_valid_button")
                ) {
                    Text("Submit Valid", maxLines = 1, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onSubmitShield(true) },
                    enabled = !state.shieldFloodBusy,
                    border = BorderStroke(1.dp, BreachCrimson),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BreachCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shield_submit_forged_button")
                ) {
                    Text("Forge +1 Unit", maxLines = 1, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onFloodShield(100) },
                    enabled = !state.shieldFloodBusy,
                    border = BorderStroke(1.dp, SovereignGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SovereignGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shield_flood_100_button")
                ) {
                    if (state.shieldFloodBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = SovereignGold
                        )
                    } else {
                        Icon(Icons.Rounded.Bolt, contentDescription = "Flood 100", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Flood 100", maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = { onFloodShield(1000) },
                    enabled = !state.shieldFloodBusy,
                    border = BorderStroke(1.dp, AsymmetricMagenta),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AsymmetricMagenta),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shield_flood_1000_button")
                ) {
                    if (state.shieldFloodBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AsymmetricMagenta
                        )
                    } else {
                        Icon(Icons.Rounded.Bolt, contentDescription = "Flood 1000", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Flood 1,000", maxLines = 1)
                    }
                }
            }
        }

        val last = state.shieldLastResult
        if (last != null) {
            InstrumentCard(
                borderColor = if (last.converted) VerifiedEmerald.copy(alpha = 0.5f) else BreachCrimson.copy(alpha = 0.6f)
            ) {
                SectionHeader(
                    title = "Last Frame Verdict",
                    subtitle = last.reason,
                    badge = last.status,
                    badgeColor = when (last.status) {
                        "CONVERTED" -> VerifiedEmerald
                        "COALESCED" -> SovereignGold
                        else -> BreachCrimson
                    },
                    icon = if (last.converted) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning
                )

                val ballastFraction = last.totalBallast
                    .multiply(BigInteger.valueOf(1000L))
                    .divide(SHIELD_BALLAST_CAP)
                    .toInt()
                    .coerceIn(0, 1000) / 1000f

                BallastBar(
                    label = "Global Capped Ballast (cap = 1.000000)",
                    fraction = ballastFraction,
                    valueText = LogosConstants.formatFixed(last.totalBallast, 12),
                    accent = SovereignGold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile(
                        label = "Digest Count",
                        value = "${last.countForDigest}",
                        accent = SymmetricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Ledger Records",
                        value = "${last.ledgerRecords}",
                        accent = VerifiedEmerald,
                        subtext = "Bounded growth",
                        modifier = Modifier.weight(1f)
                    )
                }

                HairlineSpacer()
                KeyValueRow(
                    "Path A (standard PHI)",
                    last.pathA?.let { LogosConstants.formatFixed(it, 8) } ?: "N/A (quarantined)",
                    valueColor = if (last.pathA != null) SymmetricCyan else TextMuted
                )
                KeyValueRow(
                    "Path B (split 10⁹ PHI)",
                    last.pathB?.let { LogosConstants.formatFixed(it, 8) } ?: "N/A (quarantined)",
                    valueColor = if (last.pathB != null && last.pathA == last.pathB) VerifiedEmerald else TextMuted
                )
                KeyValueRow(
                    "Last ballast gain",
                    LogosConstants.formatFixed(last.ballastGain, 12),
                    valueColor = SovereignGold
                )
                KeyValueRow(
                    "Quandt correction",
                    last.quandtAdjusted?.let { LogosConstants.formatFixed(it, 6) } ?: "—",
                    valueColor = TextPrimary
                )
            }
        }

        val sov = state.shieldSovereignty
        if (sov != null) {
            InstrumentCard {
                SectionHeader(
                    title = "Sovereignty Lock Audit",
                    subtitle = "Computed live from chain, capacity & ballast invariants",
                    badge = if (sov.locked) "LOCKED" else "BREACH",
                    badgeColor = if (sov.locked) VerifiedEmerald else BreachCrimson,
                    icon = Icons.Rounded.Lock
                )
                ConditionChipRow(conditions = sov.checks)
                HairlineSpacer()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile("Submitted", "${sov.totalSubmitted}", SymmetricCyan, modifier = Modifier.weight(1f))
                    MetricTile("Distinct", "${sov.distinctDigests}", VerifiedEmerald, modifier = Modifier.weight(1f))
                    MetricTile("Quarantine", "${sov.quarantinedKinds}", BreachCrimson, modifier = Modifier.weight(1f))
                }
                KeyValueRow(
                    "Ledger head",
                    sov.ledgerAnchor.take(20) + "…",
                    valueColor = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CyberTabContent(
    state: SecurityUiState,
    onCyberParamsChange: (
        operatorId: String?,
        mode: AccessMode?,
        tick: Long?,
        clearance: Int?,
        contextText: String?,
        op12Seed: Long?
    ) -> Unit,
    onEvaluateCyber: (Boolean) -> Unit,
    onResetCyber: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InstrumentCard {
            SectionHeader(
                title = "Domain-Separated Root Key",
                subtitle = "KDF / MAC / AUDIT / FINGERPRINT via canonical length-prefixed HMAC-SHA256",
                badge = state.cyberDoorId,
                badgeColor = SymmetricCyan,
                icon = Icons.Rounded.Key
            )
            KeyValueRow(
                "Root fingerprint",
                state.cyberRootFingerprint.take(24) + "…",
                valueColor = SovereignGold
            )
            KeyValueRow(
                "Audit chain entries",
                "${state.cyberAuditCount}",
                valueColor = SymmetricCyan
            )
        }

        InstrumentCard {
            SectionHeader(
                title = "Door Access Request",
                subtitle = "Operator 13 Gate: C1–C6 evaluated deterministically",
                badge = state.cyberMode.zone,
                badgeColor = if (state.cyberMode.evolutive) AsymmetricMagenta else SymmetricCyan,
                icon = Icons.Rounded.Security
            )

            OutlinedTextField(
                value = state.cyberOperatorId,
                onValueChange = { onCyberParamsChange(it, null, null, null, null, null) },
                label = { Text("Operator ID") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SymmetricCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = SymmetricCyan,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_operator_input")
            )

            Text(
                text = "Operational Regime (4 Modes)",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccessMode.entries.forEach { mode ->
                    SelectablePill(
                        label = mode.name,
                        selected = state.cyberMode == mode,
                        accent = if (mode.evolutive) AsymmetricMagenta else SymmetricCyan,
                        onClick = { onCyberParamsChange(null, mode, null, null, null, null) },
                        testTag = "cyber_mode_${mode.name.lowercase()}"
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Logical Tick", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(
                        "${state.cyberTick}  (hex phase ${state.cyberTick % 6L})",
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        color = SovereignGold,
                        fontSize = 14.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SelectablePill(
                        label = "Same",
                        selected = false,
                        accent = WarnAmber,
                        onClick = { onCyberParamsChange(null, null, state.cyberTick, null, null, null) },
                        testTag = "cyber_tick_same"
                    )
                    SelectablePill(
                        label = "+1",
                        selected = false,
                        accent = SymmetricCyan,
                        onClick = { onCyberParamsChange(null, null, state.cyberTick + 1L, null, null, null) },
                        testTag = "cyber_tick_plus1"
                    )
                    SelectablePill(
                        label = "+10",
                        selected = false,
                        accent = AsymmetricMagenta,
                        onClick = { onCyberParamsChange(null, null, state.cyberTick + 10L, null, null, null) },
                        testTag = "cyber_tick_plus10"
                    )
                }
            }

            LabeledIntSlider(
                label = "Clearance Level (min required = 2)",
                value = state.cyberClearance,
                range = 0..10,
                accent = if (state.cyberClearance >= 2) VerifiedEmerald else BreachCrimson,
                onValueChange = { onCyberParamsChange(null, null, null, it, null, null) },
                testTag = "cyber_clearance_slider"
            )

            OutlinedTextField(
                value = state.cyberContextText,
                onValueChange = { onCyberParamsChange(null, null, null, null, it, null) },
                label = { Text("Context Vector (comma-separated, L=0 sum=0)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SymmetricCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = SymmetricCyan,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_context_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onEvaluateCyber(false) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerifiedEmerald,
                        contentColor = VoidBackground
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("cyber_eval_valid_button")
                ) {
                    Text("Valid KEYPWD", maxLines = 1, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onEvaluateCyber(true) },
                    border = BorderStroke(1.dp, BreachCrimson),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BreachCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("cyber_eval_wrong_button")
                ) {
                    Text("Wrong Cred", maxLines = 1, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onResetCyber,
                border = BorderStroke(1.dp, HairlineBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("cyber_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset Door State", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset Door State & Escalation")
            }
        }

        val verdict = state.cyberLastVerdict
        if (verdict != null) {
            InstrumentCard(
                borderColor = if (verdict.granted) VerifiedEmerald.copy(alpha = 0.55f) else BreachCrimson.copy(alpha = 0.6f)
            ) {
                SectionHeader(
                    title = "Access Verdict",
                    subtitle = verdict.reason,
                    badge = if (verdict.granted) "GRANTED" else "DENIED",
                    badgeColor = if (verdict.granted) VerifiedEmerald else BreachCrimson,
                    icon = if (verdict.granted) Icons.Rounded.VerifiedUser else Icons.Rounded.Lock
                )

                val allGates = listOf(
                    "C1-CREDENTIAL", "C2-MODE", "C3-CLEARANCE",
                    "C4-TICK-WINDOW", "C5-L0-RECTANGLE", "C6-NOT-SEALED"
                )
                ConditionChipRow(
                    conditions = allGates.associateWith { it !in verdict.failedConditions }
                )

                HairlineSpacer()
                KeyValueRow(
                    "KEYPWD",
                    if (verdict.granted) verdict.keyPassword.take(22) + "…" else verdict.keyPassword,
                    valueColor = if (verdict.granted) VerifiedEmerald else BreachCrimson
                )
                KeyValueRow(
                    "TOKEN",
                    if (verdict.granted) verdict.token.take(20) + "…" else verdict.token,
                    valueColor = if (verdict.granted) SymmetricCyan else BreachCrimson
                )
                KeyValueRow(
                    "MIRROR",
                    if (verdict.granted) verdict.mirrorSignature.take(22) + "…" else verdict.mirrorSignature,
                    valueColor = if (verdict.granted) SovereignGold else BreachCrimson
                )
                KeyValueRow("Constant-work count", verdict.workCount, valueColor = TextSecondary)
                KeyValueRow("Envelope HMAC", verdict.envelopeSig.take(20) + "…", valueColor = TextPrimary)
                KeyValueRow(
                    "Door ballast / phase",
                    "${verdict.ballastLevel} / $CYBER_BALLAST_CAP  •  phase ${verdict.hexPhase}",
                    valueColor = if (verdict.ballastLevel > 0) WarnAmber else VerifiedEmerald
                )
            }
        }

        // Operator 12 Seed Gate & Shadow Core Escalation
        val (sym, asym, op12Ok) = MemoryAndSecurityEngines.op12SeedGate(state.op12Seed)
        InstrumentCard {
            SectionHeader(
                title = "Operator 12 Seed Gate & Escalation",
                subtitle = "12² symmetric vs 12³ asymmetric meets iff seed mod 13 == 0",
                badge = state.shieldEscalationLevel,
                badgeColor = escalationColor(state.shieldEscalationLevel),
                icon = Icons.Rounded.Shield
            )
            LabeledIntSlider(
                label = "Test Seed Value (e.g. 26 passes, 100 fails)",
                value = state.op12Seed.toInt().coerceIn(0, 130),
                range = 0..130,
                accent = if (op12Ok) VerifiedEmerald else AsymmetricMagenta,
                onValueChange = { onCyberParamsChange(null, null, null, null, null, it.toLong()) },
                testTag = "cyber_op12_seed_slider"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("12² Sym", "$sym", SymmetricCyan, modifier = Modifier.weight(1f))
                MetricTile("12³ Asym", "$asym", AsymmetricMagenta, modifier = Modifier.weight(1f))
                MetricTile("mod 13", "${state.op12Seed % 13L}", if (op12Ok) VerifiedEmerald else BreachCrimson, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Seed gate status", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                VerdictBadge(ok = op12Ok, okLabel = "CONVERGED", failLabel = "DELTA ${asym - sym}")
            }
            HairlineSpacer()
            EscalationRow(current = state.shieldEscalationLevel)
        }
    }
}

@Composable
private fun ShieldPipelineCanvas(lastStatus: String, converted: Boolean) {
    val stages = listOf("O7\nFix", "O11\nDisperse", "O8\nIntegrate", "O33\nMirror", "O333\nSeal")
    val stageColors = listOf(SymmetricCyan, AsymmetricMagenta, VerifiedEmerald, SovereignGold, if (converted) VerifiedEmerald else BreachCrimson)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(SurfaceDeep, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h * 0.44f
            val step = w / stages.size
            for (i in 0 until stages.size - 1) {
                val x1 = step * i + step * 0.72f
                val x2 = step * (i + 1) + step * 0.28f
                drawLine(
                    color = if (converted) VerifiedEmerald.copy(alpha = 0.65f) else HairlineBorder,
                    start = Offset(x1, cy),
                    end = Offset(x2, cy),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
            stages.indices.forEach { i ->
                val cx = step * i + step * 0.5f
                drawCircle(
                    color = stageColors[i].copy(alpha = 0.16f),
                    radius = 20f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = stageColors[i],
                    radius = 20f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5f)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            stages.forEachIndexed { idx, label ->
                Text(
                    text = label.replace("\n", " "),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = stageColors[idx],
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            Text(
                text = lastStatus,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextMuted
            )
        }
    }
}

@Composable
private fun BallastBar(label: String, fraction: Float, valueText: String, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                valueText,
                fontFamily = JetBrainsMonoFont,
                fontSize = 11.sp,
                color = accent
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            drawRoundRect(
                color = SurfaceDeep,
                cornerRadius = CornerRadius(5f, 5f),
                size = size
            )
            drawRoundRect(
                color = accent,
                cornerRadius = CornerRadius(5f, 5f),
                size = Size(size.width * fraction.coerceIn(0f, 1f), size.height)
            )
            drawRoundRect(
                color = HairlineBorder,
                cornerRadius = CornerRadius(5f, 5f),
                size = size,
                style = Stroke(width = 1.5f)
            )
        }
    }
}

@Composable
private fun EscalationRow(current: String) {
    val levels = listOf("NONE", "TRIANGLE", "SQUARE", "CIRCLE")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        levels.forEach { lvl ->
            val active = lvl == current
            val color = escalationColor(lvl)
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                color = if (active) color.copy(alpha = 0.2f) else SurfaceDeep,
                border = BorderStroke(1.dp, if (active) color else HairlineBorder)
            ) {
                Text(
                    text = lvl,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp
                    ),
                    color = if (active) color else TextMuted,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun escalationColor(level: String): Color = when (level) {
    "NONE" -> VerifiedEmerald
    "TRIANGLE" -> SovereignGold
    "SQUARE" -> WarnAmber
    else -> BreachCrimson
}

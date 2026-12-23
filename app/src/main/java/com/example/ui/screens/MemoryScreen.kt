package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LogosConstants
import com.example.core.MemoryAndSecurityEngines
import com.example.ui.MemoryUiState
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LabeledIntSlider
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VoidBackground

@Composable
fun MemoryScreen(
    state: MemoryUiState,
    onNewPacketChange: (String, String, Int) -> Unit,
    onIngest: () -> Unit,
    onDecay: () -> Unit,
    onQuarantine: (String) -> Unit,
    onRevive: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onClipboardChange: (String, String) -> Unit,
    onAppendLedger: () -> Unit,
    onTamperLedger: () -> Unit,
    onDriftSig: () -> Unit,
    onRestoreLedger: () -> Unit,
    onKernelChange: (Long, Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val rouletteCount = state.sdhmPackets.count { it.zone == "ROULETTE" }
    val calendarCount = state.sdhmPackets.count { it.zone == "CALENDAR" }
    val quarantineCount = state.sdhmPackets.count { it.zone == "QUARANTINE" }
    val filtered = state.sdhmPackets.filter { p ->
        state.searchQuery.isBlank() ||
            p.id.contains(state.searchQuery, ignoreCase = true) ||
            p.address.contains(state.searchQuery, ignoreCase = true) ||
            p.payload.contains(state.searchQuery, ignoreCase = true)
    }
    val coolVol = MemoryAndSecurityEngines.cfau2CoolingVolumeMm3(150L, 175L)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageBannerHeader(
                eyebrow = "X2 SDHM • KERNEL DUAL ROUTING",
                title = "Memory & Ledger",
                subtitle = "Hierarchical Roulette / Calendar / Quarantine, Adherent Clipboard, and tamper-evident SHA-256 Anchor Journal.",
                statusText = if (state.ledgerVerification.valid) "CHAIN SEALED" else "CHAIN BROKEN",
                statusColor = if (state.ledgerVerification.valid) VerifiedEmerald else BreachCrimson
            )
        }

        // Zone Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile("Roulette", "$rouletteCount / 6", SymmetricCyan, subtext = "Active RAM", Modifier.weight(1f))
                MetricTile("Calendar", "$calendarCount", SovereignGold, subtext = "Archive", Modifier.weight(1f))
                MetricTile("Quarantine", "$quarantineCount", BreachCrimson, subtext = "Preserved", Modifier.weight(1f))
            }
        }

        // SDHM Hierarchical Memory
        item {
            InstrumentCard {
                SectionHeader(
                    title = "SDHM Hierarchical Memory",
                    subtitle = "Addresses ending in /1 are Context Locked against eviction",
                    badge = "CFA-U2 ${coolVol / 1000}cm³",
                    badgeColor = SymmetricCyan,
                    icon = Icons.Rounded.Memory
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.newPacketAddr,
                        onValueChange = { onNewPacketChange(it, state.newPacketPayload, state.newPacketPriorityTenths) },
                        label = { Text("Address (/1 locks)") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                        colors = textFieldColors(),
                        modifier = Modifier.weight(0.45f).testTag("sdhm_addr_input")
                    )
                    OutlinedTextField(
                        value = state.newPacketPayload,
                        onValueChange = { onNewPacketChange(state.newPacketAddr, it, state.newPacketPriorityTenths) },
                        label = { Text("Payload") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                        colors = textFieldColors(),
                        modifier = Modifier.weight(0.55f).testTag("sdhm_payload_input")
                    )
                }
                LabeledIntSlider(
                    label = "Priority (threshold 2.5 = 25)",
                    value = state.newPacketPriorityTenths,
                    range = 5..50,
                    unit = "×0.1",
                    accent = SovereignGold,
                    onValueChange = { onNewPacketChange(state.newPacketAddr, state.newPacketPayload, it) },
                    testTag = "sdhm_priority_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onIngest,
                        colors = ButtonDefaults.buttonColors(containerColor = SymmetricCyan, contentColor = VoidBackground),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sdhm_ingest_button")
                    ) {
                        Text("Ingest Packet", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDecay,
                        border = BorderStroke(1.dp, SovereignGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sdhm_decay_button")
                    ) {
                        Text("Decay 999/1000", color = SovereignGold, fontWeight = FontWeight.Bold)
                    }
                }
                Text(state.sdhmMessage, style = MaterialTheme.typography.labelSmall, color = SovereignGold)
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    label = { Text("Non-destructive search (prefix / keyword)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                    colors = textFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("sdhm_search_input")
                )
                filtered.forEach { pkt ->
                    val zColor = when (pkt.zone) {
                        "ROULETTE" -> SymmetricCyan
                        "CALENDAR" -> SovereignGold
                        else -> BreachCrimson
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceDeep,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${pkt.id} • ${pkt.address}${if (pkt.locked) " [LOCK]" else ""}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                StatusPill(pkt.zone, zColor)
                            }
                            Text(pkt.payload, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "P=${LogosConstants.formatFixed(pkt.priorityScaled, 2)}  #${pkt.tick}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (pkt.zone == "CALENDAR") {
                                        OutlinedButton(
                                            onClick = { onRevive(pkt.id) },
                                            border = BorderStroke(1.dp, VerifiedEmerald),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(48.dp).testTag("revive_${pkt.id}")
                                        ) {
                                            Text("Revive", color = VerifiedEmerald, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    if (pkt.zone != "QUARANTINE") {
                                        OutlinedButton(
                                            onClick = { onQuarantine(pkt.id) },
                                            border = BorderStroke(1.dp, BreachCrimson),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(48.dp).testTag("quarantine_${pkt.id}")
                                        ) {
                                            Text("Quarantine", color = BreachCrimson, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Append-Only SHA-256 Anchor Ledger + Tamper Demo
        item {
            InstrumentCard(
                borderColor = if (state.ledgerVerification.valid) VerifiedEmerald.copy(alpha = 0.45f) else BreachCrimson.copy(alpha = 0.7f)
            ) {
                SectionHeader(
                    title = "Anchor Journal — Tamper Lab",
                    subtitle = "Append-only SHA-256 chain binding O333 signature per record",
                    badge = "SIG ${state.ledgerWorkingSig}",
                    badgeColor = if (state.ledgerVerification.valid) SovereignGold else BreachCrimson,
                    icon = Icons.Rounded.Link
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, if (state.ledgerVerification.valid) VerifiedEmerald else BreachCrimson)
                ) {
                    Text(
                        text = state.ledgerVerification.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.ledgerVerification.valid) VerifiedEmerald else BreachCrimson,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAppendLedger,
                        colors = ButtonDefaults.buttonColors(containerColor = SymmetricCyan, contentColor = VoidBackground),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("ledger_append_button")
                    ) {
                        Text("Append", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onTamperLedger,
                        border = BorderStroke(1.dp, BreachCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("ledger_tamper_button")
                    ) {
                        Text("Tamper #1", color = BreachCrimson, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDriftSig,
                        border = BorderStroke(1.dp, AsymmetricMagenta),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("ledger_drift_button")
                    ) {
                        Text("Drift O333", color = AsymmetricMagenta, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onRestoreLedger,
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = VoidBackground),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("ledger_restore_button")
                    ) {
                        Text("Restore Chain", fontWeight = FontWeight.Bold)
                    }
                }
                state.ledgerRecords.forEach { rec ->
                    KeyValueRow(
                        "#${rec.index} (t=${rec.tick}) val=${rec.value}",
                        "sig=${rec.signature} • ${rec.seal.take(10)}…",
                        if (state.ledgerVerification.failingIndex == rec.index) BreachCrimson else TextSecondary
                    )
                }
            }
        }

        // Adherent Clipboard
        item {
            InstrumentCard {
                SectionHeader(
                    title = "Adherent Clipboard",
                    subtitle = "[Pstart] / [Pend] markers + keywords -> Coherent Case",
                    badge = if (state.clipboardResult.validMarkers) "FRAMED" else "INVALID",
                    badgeColor = SovereignGold,
                    icon = Icons.Rounded.ContentPaste
                )
                OutlinedTextField(
                    value = state.clipboardKeywords,
                    onValueChange = { onClipboardChange(state.clipboardText, it) },
                    label = { Text("Keywords (comma-separated)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                    colors = textFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("clip_keywords_input")
                )
                OutlinedTextField(
                    value = state.clipboardText,
                    onValueChange = { onClipboardChange(it, state.clipboardKeywords) },
                    label = { Text("Case Text") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    colors = textFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("clip_text_input")
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(state.clipboardResult.framedText, style = MaterialTheme.typography.labelSmall, color = SovereignGold)
                        Text("SHA-256: ${state.clipboardResult.seal.take(32)}…", style = MaterialTheme.typography.labelSmall, color = SymmetricCyan)
                    }
                }
            }
        }

        // Dual-Path Deterministic Kernel
        item {
            val kv = state.kernelVerdict
            InstrumentCard {
                SectionHeader(
                    title = "Dual-Path Kernel Routing",
                    subtitle = "warn = 5/100 (ROULETTE) • block = 25/100 (CALENDAR / QUARANTINE)",
                    badge = kv.zone,
                    badgeColor = when (kv.zone) {
                        "ROULETTE" -> VerifiedEmerald
                        "CALENDAR" -> SovereignGold
                        else -> BreachCrimson
                    },
                    icon = Icons.Rounded.AccountTree
                )
                LabeledIntSlider(
                    label = "Packet Value (target = ${state.kernelTarget})",
                    value = state.kernelValue.toInt(),
                    range = 60..140,
                    accent = SymmetricCyan,
                    onValueChange = { onKernelChange(it.toLong(), state.kernelTarget, state.kernelForged) },
                    testTag = "kernel_value_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Forge Path B seal", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("Path A can pass while Path B catches forgery", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Switch(
                        checked = state.kernelForged,
                        onCheckedChange = { onKernelChange(state.kernelValue, state.kernelTarget, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidBackground, checkedTrackColor = BreachCrimson),
                        modifier = Modifier.testTag("kernel_forged_switch")
                    )
                }
                HairlineSpacer()
                KeyValueRow("Path A (Distance Invariant)", kv.pathA.toString(), if (kv.pathA) VerifiedEmerald else BreachCrimson)
                KeyValueRow("Path B (Cross-Mult + Seal)", kv.pathB.toString(), if (kv.pathB) VerifiedEmerald else BreachCrimson)
                KeyValueRow("Deviation / Disposition", "${kv.deviationPpm ?: "N/A"} ppm • ${kv.disposition}")
            }
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SymmetricCyan,
    unfocusedBorderColor = HairlineBorder,
    focusedLabelColor = SymmetricCyan,
    unfocusedLabelColor = TextMuted,
    cursorColor = SymmetricCyan
)

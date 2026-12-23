package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DocumentRecord
import com.example.core.LogosCatalog
import com.example.core.LogosKnowledgeBase
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.InstrumentCard
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AsymmetricMagenta
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WarnAmber

private data class QuickJumpTarget(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun HubScreen(onNavigate: (String) -> Unit) {
    var docQuery by rememberSaveable { mutableStateOf("") }

    val quickTargets = remember {
        listOf(
            QuickJumpTarget("core", "Core Engine", "7 lines, L=0, Op12/13", Icons.Outlined.Hub, SymmetricCyan),
            QuickJumpTarget("geometry", "Geometry", "9 motifs, O(s), Plasma", Icons.Outlined.Category, SovereignGold),
            QuickJumpTarget("memory", "Memory", "SDHM, Ledger, Kernel", Icons.Outlined.Memory, SymmetricCyan),
            QuickJumpTarget("security", "Security", "Shield & V16-CYBER", Icons.Outlined.Security, AsymmetricMagenta),
            QuickJumpTarget("domains", "Domains", "CFA, Grid, Endro, Tests", Icons.Outlined.Widgets, VerifiedEmerald),
            QuickJumpTarget("ask_ai", "Ask AI", "Offline KB + HTTPS proxy", Icons.Outlined.AutoAwesome, SovereignGold),
            QuickJumpTarget("export", "Export", "JSON/MD & SHA-256 check", Icons.Outlined.Download, VerifiedEmerald)
        )
    }

    val filteredDocs = remember(docQuery) {
        val q = docQuery.trim().lowercase()
        if (q.isEmpty()) {
            LogosCatalog.documents
        } else {
            LogosCatalog.documents.filter {
                it.id.lowercase().contains(q) ||
                    it.title.lowercase().contains(q) ||
                    it.domain.lowercase().contains(q) ||
                    it.highlight.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp)
            .testTag("hub_screen_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            PageBannerHeader(
                eyebrow = "LOGOS DUAL • GITHUB PLATFORM",
                title = "Architecture Hub",
                subtitle = "Pure BigInteger 10^18 execution, SHA-256 / HMAC-SHA256 verification, and Reverse-Return-to-Null (L = 0) across all 12 source PDFs.",
                statusText = "L = 0 CONTRACT",
                statusColor = VerifiedEmerald
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("Scale", "10^18", SymmetricCyan, "Exact BigInteger", Modifier.weight(1f))
                MetricTile("Sources", "12 PDFs", SovereignGold, "X2–X12, A1, KRN", Modifier.weight(1f))
                MetricTile("Modules", "3 / 5", WarnAmber, "2 reserved", Modifier.weight(1f))
            }
        }

        item {
            InstrumentCard {
                SectionHeader(
                    title = "Platform Navigation",
                    subtitle = "Launch live deterministic engines, Q&A, or export tools",
                    badge = "7 VIEWS",
                    badgeColor = SymmetricCyan,
                    icon = Icons.Outlined.Hub
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickTargets.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { target ->
                                QuickJumpCard(
                                    target = target,
                                    onClick = { onNavigate(target.route) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Module Index (5 Named Modules)",
                subtitle = "Honest verification audit against the 12 attached PDFs",
                badge = "NO FABRICATION",
                badgeColor = SovereignGold,
                icon = Icons.Outlined.VerifiedUser
            )
        }

        items(LogosKnowledgeBase.hubModules, key = { it.id }) { mod ->
            val accent = if (mod.verifiedInSources) VerifiedEmerald else WarnAmber
            InstrumentCard(borderColor = accent.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mod.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (mod.verifiedInSources) "VERIFIED" else "RESERVED",
                        color = accent
                    )
                }
                Text(
                    text = mod.sourceRefs,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 11.sp,
                    color = SymmetricCyan
                )
                Text(
                    text = mod.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (mod.targetTabRoute != null) {
                    OutlinedButton(
                        onClick = { onNavigate(mod.targetTabRoute) },
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hub_open_${mod.id}")
                    ) {
                        Text(
                            text = "Open ${mod.targetTabRoute.replaceFirstChar { it.uppercase() }}",
                            color = accent,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open ${mod.displayName}",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Control Tables & Honest Audit",
                subtitle = "Verified source tables and reserved schema slots",
                badge = "EXACT SCHEMA",
                badgeColor = SymmetricCyan,
                icon = Icons.Outlined.TableChart
            )
        }

        items(LogosKnowledgeBase.controlTables, key = { it.id }) { table ->
            val accent = if (table.verifiedInSources) VerifiedEmerald else WarnAmber
            InstrumentCard(borderColor = accent.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = table.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (table.verifiedInSources) "VERIFIED" else "ABSENT",
                        color = accent
                    )
                }
                Text(
                    text = table.sourceRef,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                if (!table.verifiedInSources) {
                    HonestNoticeBanner(table.note)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        table.schemaColumns.forEach { col ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceDeep,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text(
                                    text = col,
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = table.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceDeep,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                table.schemaColumns.forEach { col ->
                                    Text(
                                        text = col,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SovereignGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            HairlineSpacer()
                            table.rows.forEach { row ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    row.forEach { cell ->
                                        Text(
                                            text = cell,
                                            fontFamily = JetBrainsMonoFont,
                                            fontSize = 10.sp,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            InstrumentCard {
                SectionHeader(
                    title = "Cross-PDF Constant Reconciliation",
                    subtitle = "Exact 10^18 integer values and documented PDF differences",
                    badge = "RECTIFIED",
                    badgeColor = SovereignGold,
                    icon = Icons.Outlined.VerifiedUser
                )
                LogosKnowledgeBase.constantReconciliation.forEachIndexed { idx, row ->
                    if (idx > 0) HairlineSpacer()
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.name,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SovereignGold
                            )
                            Text(
                                text = row.canonical,
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 12.sp,
                                color = SymmetricCyan
                            )
                        }
                        Text(
                            text = row.variantNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Legacy X9/X7: ${row.legacyX9X7}  •  X5: ${row.summaryX5}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        item {
            InstrumentCard {
                SectionHeader(
                    title = "Extracted Documentation (12 PDFs)",
                    subtitle = "Search source specifications by ID, domain, or keyword",
                    badge = "${filteredDocs.size} / ${LogosCatalog.documents.size}",
                    badgeColor = SymmetricCyan,
                    icon = Icons.Outlined.Article
                )
                OutlinedTextField(
                    value = docQuery,
                    onValueChange = { docQuery = it },
                    label = { Text("Filter PDFs (e.g. X2, Shield, CFA, SDHM)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search documents",
                            tint = SymmetricCyan
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SymmetricCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = SymmetricCyan,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_doc_search")
                )
                if (filteredDocs.isEmpty()) {
                    HonestNoticeBanner("No source document matches \"$docQuery\".")
                } else {
                    filteredDocs.forEach { doc ->
                        DocumentIndexRow(doc)
                    }
                }
            }
        }

        item {
            InstrumentCard(containerColor = SurfaceElevated) {
                SectionHeader(
                    title = "Attribution & Dual-Tier Licensing",
                    subtitle = "CC BY-NC 4.0 documentation + commercial architecture license",
                    badge = "© 2025–2026",
                    badgeColor = SovereignGold
                )
                Text(
                    text = "System architecture and structure: Cristian Popescu. Public documentation text is shared under CC BY-NC 4.0 (non-commercial with attribution). The Logos Dual architecture, its operators, and modules remain under Cristian Popescu's separate commercial license.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Source acknowledgements: Nova (Meta AI assistant — principal code partner in source PDFs), with earlier contributions recognized from Gemini, DeepSeek, and Microsoft Copilot. No external certification, clinical efficacy, or physical bench performance is claimed.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickJumpCard(
    target: QuickJumpTarget,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("hub_jump_${target.route}"),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDeep,
        border = BorderStroke(1.dp, target.accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(target.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = target.icon,
                    contentDescription = target.title,
                    tint = target.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = target.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = target.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DocumentIndexRow(doc: DocumentRecord) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SurfaceDeep,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(text = doc.id, color = SovereignGold)
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "${doc.domain} • ${doc.modules} • ${doc.tests}",
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                color = SymmetricCyan
            )
            Text(
                text = doc.highlight,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

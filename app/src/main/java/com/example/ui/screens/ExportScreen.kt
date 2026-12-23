package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ExportUiState
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.InstrumentCard
import com.example.ui.components.KeyValueRow
import com.example.ui.components.MetricTile
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.StatusPill
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.BreachCrimsonDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldDim
import com.example.ui.theme.VoidBackground

@Composable
fun ExportScreen(
    state: ExportUiState,
    onSelectFormat: (Int) -> Unit,
    onTamperPreview: () -> Unit,
    onRestorePreview: () -> Unit,
    onExpectedDigestChange: (String) -> Unit,
    onVerifyIntegrity: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val isJson = state.selectedFormat == 0
    val mimeType = if (isJson) "application/json" else "text/markdown"
    val defaultFileName = if (isJson) "logos_dual_bundle.json" else "logos_dual_bundle.md"
    val activeText = state.activePreviewText
    val cleanByteCount = if (isJson) state.snapshot.jsonBytes else state.snapshot.markdownBytes
    val previewExcerpt = if (activeText.length > 4200) {
        activeText.take(4200) + "\n\n... [Preview truncated; full $cleanByteCount-byte bundle is exported & hashed]"
    } else {
        activeText
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(mimeType)
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(activeText.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open output stream.")
            }.onSuccess {
                onFeedback("Saved $defaultFileName (${activeText.toByteArray(Charsets.UTF_8).size} bytes).")
            }.onFailure { err ->
                onFeedback("Save failed: ${err.message ?: "unknown error"}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp)
            .testTag("export_screen_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            PageBannerHeader(
                eyebrow = "PORTABILITY & CHECKSUMS",
                title = "Export & Integrity Verifier",
                subtitle = "Canonical JSON and Markdown exports of constants, modules, control table audit slots, maturity matrix, and source PDFs with real SHA-256 verification.",
                statusText = if (state.tampered) "TAMPER ACTIVE" else "SHA-256 SEALED",
                statusColor = if (state.tampered) BreachCrimson else VerifiedEmerald
            )
        }

        item {
            SegmentedTabBar(
                tabs = listOf("JSON Bundle", "Markdown Bundle"),
                selectedIndex = state.selectedFormat,
                onSelected = onSelectFormat,
                accent = SymmetricCyan,
                tagPrefix = "export_format_tab"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile("Bytes", "$cleanByteCount B", SymmetricCyan, if (isJson) "UTF-8 JSON" else "UTF-8 MD", Modifier.weight(1f))
                MetricTile("Artifacts", "${state.snapshot.manifest.size}", SovereignGold, "Hashed items", Modifier.weight(1f))
                MetricTile(
                    "Root Digest",
                    state.snapshot.manifestRootSha256.take(8) + "…",
                    VerifiedEmerald,
                    "SHA-256",
                    Modifier.weight(1f)
                )
            }
        }

        item {
            InstrumentCard {
                SectionHeader(
                    title = "Export Bundle Actions",
                    subtitle = "Uses Android Storage Access Framework (zero broad storage permissions)",
                    badge = if (isJson) "JSON" else "MD",
                    badgeColor = SymmetricCyan,
                    icon = Icons.Outlined.Download
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { createDocumentLauncher.launch(defaultFileName) },
                        colors = ButtonDefaults.buttonColors(containerColor = SymmetricCyan, contentColor = VoidBackground),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_save_button")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = "Save bundle", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Logos Dual Export ($defaultFileName)")
                                putExtra(Intent.EXTRA_TEXT, activeText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Share $defaultFileName"))
                                onFeedback("Opened share sheet for $defaultFileName.")
                            }.onFailure {
                                onFeedback("Unable to open share sheet.")
                            }
                        },
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_share_button")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share bundle", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share", color = TextPrimary, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText(defaultFileName, activeText))
                            onFeedback("Copied $defaultFileName to clipboard.")
                        },
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_copy_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy bundle", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", color = TextPrimary, maxLines = 1)
                    }
                }

                if (state.feedbackMessage != null) {
                    HonestNoticeBanner(state.feedbackMessage)
                }
            }
        }

        item {
            InstrumentCard(
                borderColor = if (state.integrityReport.valid) VerifiedEmerald.copy(alpha = 0.45f) else BreachCrimson.copy(alpha = 0.55f),
                containerColor = if (state.integrityReport.valid) VerifiedEmeraldDim.copy(alpha = 0.35f) else BreachCrimsonDim.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "File Integrity Verifier",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    VerdictBadge(
                        ok = state.integrityReport.valid,
                        okLabel = "VERIFIED",
                        failLabel = "MISMATCH"
                    )
                }

                Text(
                    text = state.integrityReport.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.integrityReport.valid) VerifiedEmerald else BreachCrimson
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTamperPreview,
                        border = BorderStroke(1.dp, BreachCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_tamper_button")
                    ) {
                        Icon(Icons.Outlined.BugReport, contentDescription = "Simulate tamper", tint = BreachCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tamper 1B", color = BreachCrimson, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRestorePreview,
                        border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("export_restore_button")
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = "Restore clean bundle", tint = VerifiedEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore", color = VerifiedEmerald, maxLines = 1)
                    }
                }

                OutlinedTextField(
                    value = state.expectedDigestInput,
                    onValueChange = onExpectedDigestChange,
                    label = { Text("Expected SHA-256 Digest (64 hex)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SymmetricCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = SymmetricCyan,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_expected_digest_input")
                )

                Button(
                    onClick = onVerifyIntegrity,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = VoidBackground),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("export_verify_button")
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = "Verify integrity", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Verify Integrity", fontWeight = FontWeight.Bold)
                }

                HairlineSpacer()
                KeyValueRow(
                    key = "Computed SHA-256",
                    value = state.integrityReport.computedSha256.take(24) + "…",
                    valueColor = if (state.integrityReport.valid) VerifiedEmerald else BreachCrimson
                )
                KeyValueRow(
                    key = "Expected SHA-256",
                    value = state.expectedDigestInput.trim().ifEmpty { "(empty)" }.take(24) + "…",
                    valueColor = TextSecondary
                )
            }
        }

        item {
            InstrumentCard {
                SectionHeader(
                    title = "Canonical Bundle Preview",
                    subtitle = if (state.tampered) "Modified preview (+1 byte flipped)" else "Exact UTF-8 payload",
                    badge = if (state.tampered) "MODIFIED" else "CLEAN",
                    badgeColor = if (state.tampered) BreachCrimson else VerifiedEmerald
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 260.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDeep,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = previewExcerpt,
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = TextPrimary,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                            .padding(10.dp)
                            .testTag("export_preview_text")
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Artifact SHA-256 Manifest",
                subtitle = "Root digest computed over all 6 canonical sections",
                badge = "${state.snapshot.manifest.size} ITEMS",
                badgeColor = SovereignGold,
                icon = Icons.Outlined.VerifiedUser
            )
        }

        items(state.snapshot.manifest, key = { it.id }) { artifact ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceDeep,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = artifact.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(text = "${artifact.byteLength} B", color = SymmetricCyan)
                    }
                    Text(
                        text = artifact.sha256,
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

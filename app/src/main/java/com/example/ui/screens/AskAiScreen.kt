package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LogosKnowledgeBase
import com.example.core.LogosQaProxyClient
import com.example.ui.AskAiUiState
import com.example.ui.QaMessage
import com.example.ui.components.HairlineSpacer
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.InstrumentCard
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.StatusPill
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.SymmetricCyanDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WarnAmber

@Composable
fun AskAiScreen(
    state: AskAiUiState,
    onInputChange: (String) -> Unit,
    onSendQuestion: (String?) -> Unit,
    onToggleUseProxy: (Boolean) -> Unit,
    onProxyUrlChange: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var settingsExpanded by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val urlValidation = remember(state.proxyUrl) {
        LogosQaProxyClient.validateEndpointUrl(state.proxyUrl)
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(4.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("qa_message_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PageBannerHeader(
                    eyebrow = "LOCAL DETERMINISTIC + OPTIONAL PROXY",
                    title = "Ask AI about Logos Dual",
                    subtitle = "Answers offline using exact integer token-overlap over the 12 PDFs. Zero hardcoded API keys anywhere in client code.",
                    statusText = if (state.useProxy) "HTTPS PROXY" else "OFFLINE KB",
                    statusColor = if (state.useProxy) SovereignGold else VerifiedEmerald
                )
            }

            item {
                InstrumentCard(
                    borderColor = if (state.useProxy) SovereignGold.copy(alpha = 0.5f) else HairlineBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { settingsExpanded = !settingsExpanded }
                            .testTag("qa_engine_toggle_header"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (state.useProxy) Icons.Outlined.SettingsEthernet else Icons.Outlined.CloudOff,
                                contentDescription = "Engine mode",
                                tint = if (state.useProxy) SovereignGold else VerifiedEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Engine Mode & Optional Endpoint",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (state.useProxy) "HTTPS proxy enabled with offline fallback" else "Offline local deterministic KB (default)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = if (settingsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (settingsExpanded) "Collapse settings" else "Expand settings",
                            tint = TextSecondary
                        )
                    }

                    AnimatedVisibility(visible = settingsExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HairlineSpacer()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Use Optional External HTTPS Proxy",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Falls back to local deterministic KB if unreachable or invalid.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Switch(
                                    checked = state.useProxy,
                                    onCheckedChange = onToggleUseProxy,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = SovereignGold,
                                        checkedTrackColor = SovereignGold.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier.testTag("qa_use_proxy_switch")
                                )
                            }

                            Text(
                                text = if (state.buildConfiguredEndpoint.isBlank()) {
                                    "BuildConfig.LOGOS_QA_ENDPOINT: not set (offline-first GitHub mode)"
                                } else {
                                    "BuildConfig.LOGOS_QA_ENDPOINT: configured"
                                },
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 11.sp,
                                color = SymmetricCyan
                            )

                            OutlinedTextField(
                                value = state.proxyUrl,
                                onValueChange = onProxyUrlChange,
                                label = { Text("HTTPS Proxy URL (no keys in client)") },
                                placeholder = { Text("https://your-proxy.example.com/qa") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = if (urlValidation.first) VerifiedEmerald else WarnAmber,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedLabelColor = SymmetricCyan,
                                    unfocusedLabelColor = TextMuted
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qa_proxy_url_input")
                            )

                            StatusPill(
                                text = urlValidation.second,
                                color = if (urlValidation.first) VerifiedEmerald else WarnAmber
                            )

                            HonestNoticeBanner(
                                "Security contract: zero API keys are embedded in this APK or repository. External servers must hold their own secrets and accept POST {\"question\": \"...\", \"mode\": \"logos-dual-grounded\"}."
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = "Suggested Questions",
                        subtitle = "Tap any prompt to query deterministically",
                        badge = "${LogosKnowledgeBase.suggestedQuestions.size}",
                        badgeColor = SymmetricCyan
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LogosKnowledgeBase.suggestedQuestions.forEachIndexed { idx, prompt ->
                            SelectablePill(
                                label = prompt,
                                selected = false,
                                accent = SymmetricCyan,
                                onClick = { onSendQuestion(prompt) },
                                testTag = "qa_prompt_$idx"
                            )
                        }
                    }
                }
            }

            if (state.proxyNotice != null) {
                item {
                    HonestNoticeBanner(state.proxyNotice)
                }
            }

            items(state.messages, key = { it.id }) { msg ->
                QaMessageBubble(
                    message = msg,
                    onAskRelated = { topic -> onSendQuestion(topic) }
                )
            }

            if (state.isLoading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = SovereignGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Querying HTTPS proxy (offline KB ready as fallback)...",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(6.dp)) }
        }

        // Bottom Input Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onClearHistory,
                    enabled = !state.isLoading && state.messages.size > 1,
                    modifier = Modifier.testTag("qa_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Clear conversation",
                        tint = if (state.messages.size > 1) TextSecondary else TextMuted
                    )
                }

                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = onInputChange,
                    placeholder = { Text("Ask about L=0, DELTA_ZERO, SDHM, Shield...") },
                    singleLine = true,
                    enabled = !state.isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SymmetricCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_input")
                )

                IconButton(
                    onClick = { onSendQuestion(null) },
                    enabled = !state.isLoading && state.inputText.isNotBlank(),
                    modifier = Modifier.testTag("qa_send_button")
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = SymmetricCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (state.inputText.isNotBlank()) SymmetricCyan else TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QaMessageBubble(
    message: QaMessage,
    onAskRelated: (String) -> Unit
) {
    val isUser = message.isUser
    val borderColor = when {
        isUser -> SymmetricCyan.copy(alpha = 0.45f)
        !message.matched -> WarnAmber.copy(alpha = 0.55f)
        message.mode == "HTTPS_PROXY" -> SovereignGold.copy(alpha = 0.5f)
        else -> HairlineBorder
    }
    val containerColor = when {
        isUser -> SymmetricCyanDim
        !message.matched -> SurfaceElevated
        else -> SurfaceCard
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.88f else 0.96f),
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isUser -> "YOU"
                            message.mode == "HTTPS_PROXY" -> "HTTPS PROXY"
                            !message.matched -> "ANTI-DRIFT REFUSAL"
                            else -> "LOCAL DETERMINISTIC KB"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isUser -> SymmetricCyan
                            message.mode == "HTTPS_PROXY" -> SovereignGold
                            !message.matched -> WarnAmber
                            else -> VerifiedEmerald
                        }
                    )
                    if (!isUser && message.maturity.isNotBlank()) {
                        StatusPill(text = message.maturity, color = SovereignGold)
                    }
                }

                if (!isUser && !message.matched) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "No source match",
                            tint = WarnAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "No matching entry in source PDFs — refusing to invent facts.",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarnAmber
                        )
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )

                if (!isUser && message.citations.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.citations.forEach { cite ->
                            StatusPill(text = cite, color = SymmetricCyan)
                        }
                        if (message.mode == "LOCAL_DETERMINISTIC" && message.integerScore > 0) {
                            StatusPill(text = "SCORE ${message.integerScore}", color = VerifiedEmerald)
                        }
                    }
                }

                if (!isUser && message.matchedTokens.isNotEmpty()) {
                    Text(
                        text = "Matched tokens: ${message.matchedTokens.joinToString(", ")}",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                if (!isUser && message.relatedTitles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Related topics:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            message.relatedTitles.forEachIndexed { idx, topic ->
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onAskRelated(topic) }
                                        .testTag("qa_related_${message.id}_$idx"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = SurfaceDeep,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SymmetricCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

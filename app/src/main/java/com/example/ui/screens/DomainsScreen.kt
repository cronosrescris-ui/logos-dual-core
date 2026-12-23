package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.DomainsUiState
import com.example.ui.components.HonestNoticeBanner
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.SegmentedTabBar
import com.example.ui.theme.BreachCrimson
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SymmetricCyan
import com.example.ui.theme.VerifiedEmerald

@Composable
fun DomainsScreen(
    state: DomainsUiState,
    onSelectTab: (Int) -> Unit,
    onCoandaChange: (
        stages: Int?,
        alphaDeg: Int?,
        pattern: Int?,
        gapUm: Int?,
        pressureBar: Int?,
        viscosityCst: Int?,
        rolyAmp: Int?,
        rolyHold: Int?,
        rolyAngle: Int?
    ) -> Unit,
    onMacroGridChange: (
        tick: Long?,
        dielectricMicro: Int?,
        dopplerHz: Int?,
        altM: Int?,
        mirrorForged: Boolean?
    ) -> Unit,
    onEndroChange: (spikeHour: Int?, spikeMicro: Int?, channel: String?) -> Unit,
    onChannelCdrChange: (Int, Int) -> Unit,
    onRunTests: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val (eyebrow, statusText, statusColor) = when (state.selectedTab) {
                0 -> Triple(
                    "X6 CFA • INVERSE COANDA & ROLY-POLY",
                    if (state.coandaResult.inverted) "INVERTED ${state.coandaResult.scorePermille}‰" else "ADHESION COLLAPSE",
                    if (state.coandaResult.inverted) VerifiedEmerald else BreachCrimson
                )
                1 -> Triple(
                    "X9 MACRO-GRID • PASSIVE BISTATIC MESH",
                    state.fusionResult.status.take(18),
                    if (state.fusionResult.activeLocks >= 2) VerifiedEmerald else SovereignGold
                )
                2 -> Triple(
                    "X7 ENDRO-SCAN • VCZ & C.D.R.",
                    state.endroRun.trend,
                    SymmetricCyan
                )
                else -> Triple(
                    "ECOSYSTEM REGISTRY & SELF-TESTS",
                    state.testReport?.let { "${it.passed}/${it.total} PASS" } ?: "12 DOCS",
                    if (state.testReport?.failed == 0) VerifiedEmerald else SovereignGold
                )
            }
            PageBannerHeader(
                eyebrow = eyebrow,
                title = "Applied Domains & Registry",
                subtitle = "Continuous Flow Architecture, passive bistatic Macro-Grid, circadian Endro-Scan, deterministic self-tests, and attribution.",
                statusText = statusText,
                statusColor = statusColor
            )
        }

        item {
            SegmentedTabBar(
                tabs = listOf("CFA", "Macro-Grid", "Endro-Scan", "Registry"),
                selectedIndex = state.selectedTab,
                onSelected = onSelectTab,
                accent = SovereignGold,
                tagPrefix = "domains_tab"
            )
        }

        when (state.selectedTab) {
            0 -> item { CfaTabContent(state = state, onCoandaChange = onCoandaChange) }
            1 -> item { MacroGridTabContent(state = state, onMacroGridChange = onMacroGridChange) }
            2 -> item {
                EndroScanTabContent(
                    state = state,
                    onEndroChange = onEndroChange,
                    onChannelCdrChange = onChannelCdrChange
                )
            }
            else -> item { RegistryAndTestsTabContent(state = state, onRunTests = onRunTests) }
        }

        item {
            HonestNoticeBanner(
                text = "M0–M2 Specification Notice: All domain models run exact declared integer equations. They do not claim CFD/bench-validated propulsion, real RF field detection, clinical diagnosis, or external certification. Synthetic streams are labeled as such."
            )
        }
    }
}

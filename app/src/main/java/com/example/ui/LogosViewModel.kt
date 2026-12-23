package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.GenesisOps
import com.example.core.GeometryEngines
import com.example.core.LogosConstants.ONE
import com.example.core.LogosExportBundle
import com.example.core.LogosKnowledgeBase
import com.example.core.LogosQaProxyClient
import com.example.core.MemoryAndSecurityEngines
import com.example.core.SelfTestRunner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigInteger

data class CoreUiState(
    val streamInput: String = "LOGOS_GENESIS_X3_GIROSCOPIC_DATA_STREAM_TOTAL_RECALLXX",
    val forgedSeal: Boolean = false,
    val ballastLoad: Int = 12,
    val chaosEnergy: Int = 333,
    val stabilityInputUnits: Int = 25,
    val cycleResult: GenesisOps.CycleResult = GenesisOps.GyroscopicEngine().run(
        "LOGOS_GENESIS_X3_GIROSCOPIC_DATA_STREAM_TOTAL_RECALLXX",
        ballastLoad = 12
    ),
    val selectedWagonIndex: Int = 0,
    val inverseScalingResidual: BigInteger = GenesisOps.inverseScalingResidual(BigInteger.valueOf(333L)),
    val stabilityResult: GenesisOps.StabilityResult = GenesisOps.stabilityReduction(BigInteger.valueOf(25L).multiply(ONE))
)

data class GeometryUiState(
    val selectedDiagramId: Int = 1,
    val curvatureTenths: Int = 10,
    val gammaTenths: Int = 5,
    val mobileOrigin: GeometryEngines.RecalibrationResult = run {
        val m = GeometryEngines.MobileOrigin(ONE, ONE.divide(BigInteger.valueOf(2L)))
        m.recalibrate(BigInteger.valueOf(2L).multiply(ONE), ONE.divide(BigInteger.valueOf(4L)))
    },
    val radialDepth: Int = 2,
    val radialBranch: Int = 42,
    val radialAddress: GeometryEngines.RadialAddress = GeometryEngines.radialAddress(2, 42L),
    val routeStart: Int = 0,
    val routeHops: Int = 9,
    val routePath: List<Int> = GeometryEngines.nodeRoute(0, 9),
    val plasmaFieldMilli: Int = 872,
    val plasmaPressureTenths: Int = 30,
    val plasmaResonance: GeometryEngines.PlasmaResonance = GeometryEngines.PlasmaMagneticCoupler(
        ONE, BigInteger("872000000000000000")
    ).resonance(),
    val drawerState: GeometryEngines.DrawerState = GeometryEngines.PlasmaMagneticCoupler(
        ONE, BigInteger("872000000000000000")
    ).drawerClosure(BigInteger.valueOf(3L).multiply(ONE), ONE),
    val dilationClass: Int = 4,
    val scaleFactor: Long = 10L
)

data class MemoryUiState(
    val sdhmPackets: List<MemoryAndSecurityEngines.SdhmPacket> = emptyList(),
    val sdhmMessage: String = "Context Locking active on /1 addresses.",
    val newPacketAddr: String = "1.2/1",
    val newPacketPayload: String = "Anchor telemetry",
    val newPacketPriorityTenths: Int = 30,
    val searchQuery: String = "",
    val clipboardText: String = "Deterministic state survives transport intact",
    val clipboardKeywords: String = "L=0,O333,ANCHOR",
    val clipboardResult: MemoryAndSecurityEngines.CoherentCaseResult =
        MemoryAndSecurityEngines.buildAdherentClipboard(
            "Deterministic state survives transport intact",
            "L=0,O333,ANCHOR"
        ),
    val ledgerRecords: List<GenesisOps.AnchorRecord> = emptyList(),
    val ledgerVerification: GenesisOps.VerificationResult = GenesisOps.VerificationResult(true, "Chain intact"),
    val ledgerWorkingSig: Int = 0,
    val kernelValue: Long = 105L,
    val kernelTarget: Long = 100L,
    val kernelForged: Boolean = false,
    val kernelVerdict: MemoryAndSecurityEngines.KernelVerdict =
        MemoryAndSecurityEngines.evaluateDualKernel("PKT-LIVE", "1.1", "kernel-probe", 105L, 100L)
)

data class SecurityUiState(
    val selectedTab: Int = 0, // 0 = Logos Shield, 1 = V16-CYBER
    // Shield
    val shieldPayload: String = "same-data-saturation-packet",
    val shieldLastResult: MemoryAndSecurityEngines.ShieldSubmitResult? = null,
    val shieldSovereignty: MemoryAndSecurityEngines.ShieldSovereigntyState? = null,
    val shieldFloodBusy: Boolean = false,
    // V16-CYBER
    val cyberDoorId: String = "DOOR-01",
    val cyberOperatorId: String = "OP-01",
    val cyberMode: MemoryAndSecurityEngines.AccessMode = MemoryAndSecurityEngines.AccessMode.UNISON_EVOLUTIV,
    val cyberTick: Long = 100L,
    val cyberClearance: Int = 3,
    val cyberContextText: String = "10,-6,-4",
    val cyberRootFingerprint: String = "",
    val cyberLastVerdict: MemoryAndSecurityEngines.CyberAccessVerdict? = null,
    val cyberAuditCount: Int = 0,
    val op12Seed: Long = 26L,
    val shieldEscalationLevel: String = "NONE"
)

data class DomainsUiState(
    val selectedTab: Int = 0, // 0 = CFA, 1 = Macro-Grid, 2 = Endro-Scan, 3 = Registry & Tests
    // CFA & Inverse Coanda
    val stages: Int = 5,
    val alphaDeg: Int = 16,
    val pattern: Int = 0,
    val gapUm: Int = 100,
    val pressureBar: Int = 300,
    val viscosityCst: Int = 55,
    val coandaResult: GeometryEngines.InverseCoandaResult = GeometryEngines.inverseCoandaEvaluate(),
    val rolyAmplitude: Int = 80,
    val rolyHoldTicks: Int = 4,
    val rolyAngleDeg: Int = 45,
    val rolySim: GeometryEngines.RolyPolySimulation = GeometryEngines.simulateRolyPoly(
        GeometryEngines.inverseCoandaEvaluate(), 80, 4, 45
    ),
    val chamberSnapshot: GeometryEngines.CfaChamberSnapshot = GeometryEngines.evaluateCfaChamber(),
    // Macro-Grid
    val gridTick: Long = 982374910234L,
    val targetDielectricMicro: Int = 42_000,
    val targetDopplerHz: Int = 52,
    val targetAltM: Int = 3000,
    val relayPulses: List<GeometryEngines.RelayPulse> = emptyList(),
    val receiverVerdicts: List<GeometryEngines.DetectionVerdict> = emptyList(),
    val fusionResult: GeometryEngines.FusionResult = GeometryEngines.FusionResult("IDLE", 0, null, null, true),
    val ellipse: GeometryEngines.BistaticEllipse = GeometryEngines.bistaticEllipse(10000L, 18000L),
    val mirrorForged: Boolean = false,
    val mirrorDecision: GeometryEngines.MirrorDecision = GeometryEngines.supremeMirrorCheck("RELAY-RO-NORD", 982374910234L, "packet", false),
    val multimodal: GeometryEngines.MultimodalResult = GeometryEngines.multimodalConfirmation(720, 680, 410),
    // Endro-Scan
    val endroChannel: String = "cortisol",
    val endroSpikeHour: Int = 10,
    val endroSpikeMicro: Int = 6,
    val endroRun: GeometryEngines.EndroRun = GeometryEngines.runEndroCircadian(),
    val channelCdrs: List<Int> = listOf(180, 240, 120, 95, 160, 210),
    val combinedCdrPermille: Int = 0,
    // Tests
    val testRunning: Boolean = false,
    val testReport: SelfTestRunner.TestReport? = null
)

data class QaMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val matched: Boolean = true,
    val mode: String = "LOCAL_DETERMINISTIC",
    val citations: List<String> = emptyList(),
    val integerScore: Int = 0,
    val matchedTokens: List<String> = emptyList(),
    val relatedTitles: List<String> = emptyList(),
    val maturity: String = ""
)

data class AskAiUiState(
    val inputText: String = "",
    val messages: List<QaMessage> = emptyList(),
    val isLoading: Boolean = false,
    val useProxy: Boolean = false,
    val buildConfiguredEndpoint: String = "",
    val proxyUrl: String = "",
    val proxyNotice: String? = null
)

data class ExportUiState(
    val snapshot: LogosExportBundle.ExportSnapshot,
    val selectedFormat: Int = 0, // 0 = JSON, 1 = Markdown
    val activePreviewText: String,
    val tampered: Boolean = false,
    val expectedDigestInput: String,
    val integrityReport: LogosExportBundle.IntegrityReport,
    val feedbackMessage: String? = null
)

class LogosViewModel : ViewModel() {
    private val sdhm = MemoryAndSecurityEngines.SdhmMemory(capacity = 6)
    private val anchorJournal = GenesisOps.AnchorJournal()
    private val shieldEngine = MemoryAndSecurityEngines.LogosShield(capacity = 256)
    private val cyberMasterKey = MemoryAndSecurityEngines.CyberMasterKey(
        "logos-dual-deterministic-master-key-material-2026"
    )
    private val doorNode = MemoryAndSecurityEngines.DoorNode("DOOR-01", cyberMasterKey)
    private val mobileOriginModel = GeometryEngines.MobileOrigin(ONE, ONE.divide(BigInteger.valueOf(2L)))
    private var packetCounter = 104

    private val _coreState = MutableStateFlow(CoreUiState())
    val coreState: StateFlow<CoreUiState> = _coreState.asStateFlow()

    private val _geometryState = MutableStateFlow(GeometryUiState())
    val geometryState: StateFlow<GeometryUiState> = _geometryState.asStateFlow()

    private val _memoryState = MutableStateFlow(MemoryUiState())
    val memoryState: StateFlow<MemoryUiState> = _memoryState.asStateFlow()

    private val _securityState = MutableStateFlow(
        SecurityUiState(cyberRootFingerprint = cyberMasterKey.rootFingerprint)
    )
    val securityState: StateFlow<SecurityUiState> = _securityState.asStateFlow()

    private val _domainsState = MutableStateFlow(DomainsUiState())
    val domainsState: StateFlow<DomainsUiState> = _domainsState.asStateFlow()

    // --- Platform Hub / Ask AI / Export state ---
    private var qaMessageId = 2L
    private val exportSnapshot = LogosExportBundle.buildSnapshot()
    private val buildProxyEndpoint = LogosQaProxyClient.configuredBuildEndpoint()

    private val welcomeQaMessage = QaMessage(
        id = 1L,
        isUser = false,
        text = "Offline deterministic Q&A over all 12 attached Logos Dual PDFs (integer token-overlap scoring, zero exposed API keys, explicit refusal when absent). You may optionally configure an external HTTPS proxy endpoint in the Proxy Settings panel above.",
        matched = true,
        mode = "LOCAL_DETERMINISTIC",
        citations = listOf("A1", "X2", "X12"),
        maturity = "M0"
    )

    private val _askAiState = MutableStateFlow(
        AskAiUiState(
            messages = listOf(welcomeQaMessage),
            useProxy = buildProxyEndpoint.isNotBlank(),
            buildConfiguredEndpoint = buildProxyEndpoint,
            proxyUrl = buildProxyEndpoint
        )
    )
    val askAiState: StateFlow<AskAiUiState> = _askAiState.asStateFlow()

    private val _exportState = MutableStateFlow(
        ExportUiState(
            snapshot = exportSnapshot,
            selectedFormat = 0,
            activePreviewText = exportSnapshot.jsonText,
            tampered = false,
            expectedDigestInput = exportSnapshot.jsonSha256,
            integrityReport = LogosExportBundle.verifyText(exportSnapshot.jsonText, exportSnapshot.jsonSha256)
        )
    )
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    init {
        // Seed initial SDHM packets (authentic demo structure)
        sdhm.ingest("PKT-101", "1.1/1", "Quantum origin anchor", 40)
        sdhm.ingest("PKT-102", "1.1/2", "Periodic frame telemetry", 28)
        sdhm.ingest("PKT-103", "2.1", "Background historical record", 15)
        syncSdhm()

        // Seed initial AnchorJournal records
        anchorJournal.append(BigInteger.valueOf(110L), 0L, "pulse9", true)
        anchorJournal.append(BigInteger.valueOf(220L), 4L, "pulse9", false)
        anchorJournal.append(BigInteger.valueOf(333L), 9L, "pulse9", true)
        syncLedger()

        // Initial Shield probe
        val initFrame = shieldEngine.makeFrame(_securityState.value.shieldPayload.toByteArray(Charsets.UTF_8))
        val initRes = shieldEngine.submit(initFrame, 0L)
        _securityState.update {
            it.copy(shieldLastResult = initRes, shieldSovereignty = shieldEngine.sovereigntyVerify())
        }

        // Initial Macro-Grid evaluation & Endro-Scan O8 combination
        refreshMacroGrid()
        recalcCombinedCdr()
    }

    // --- Core actions ---
    fun updateCoreInput(text: String) {
        _coreState.update { it.copy(streamInput = text) }
    }

    fun toggleCoreForgedSeal(forged: Boolean) {
        _coreState.update { it.copy(forgedSeal = forged) }
        runCoreCycle()
    }

    fun updateCoreBallast(load: Int) {
        _coreState.update { it.copy(ballastLoad = load) }
        runCoreCycle()
    }

    fun updateChaosEnergy(energy: Int) {
        val e = energy.coerceIn(0, 10000)
        _coreState.update {
            it.copy(
                chaosEnergy = e,
                inverseScalingResidual = GenesisOps.inverseScalingResidual(BigInteger.valueOf(e.toLong()))
            )
        }
    }

    fun updateStabilityInput(units: Int) {
        val u = units.coerceIn(1, 100)
        _coreState.update {
            it.copy(
                stabilityInputUnits = u,
                stabilityResult = GenesisOps.stabilityReduction(BigInteger.valueOf(u.toLong()).multiply(ONE))
            )
        }
    }

    fun selectWagon(index: Int) {
        _coreState.update {
            it.copy(selectedWagonIndex = index.coerceIn(0, (it.cycleResult.wagons.size - 1).coerceAtLeast(0)))
        }
    }

    fun runCoreCycle() {
        val s = _coreState.value
        val safeText = s.streamInput.ifBlank { "LOGOS" }
        val res = GenesisOps.GyroscopicEngine().run(
            data = safeText,
            forgedSeal = s.forgedSeal,
            ballastLoad = s.ballastLoad
        )
        _coreState.update {
            it.copy(
                cycleResult = res,
                selectedWagonIndex = it.selectedWagonIndex.coerceIn(0, (res.wagons.size - 1).coerceAtLeast(0))
            )
        }
    }

    // --- Geometry actions ---
    fun selectDiagram(id: Int) {
        _geometryState.update { it.copy(selectedDiagramId = id.coerceIn(1, 9)) }
    }

    fun updateMobileOrigin(kTenths: Int, gammaTenths: Int) {
        val k = BigInteger.valueOf(kTenths.toLong()).multiply(ONE).divide(BigInteger.TEN)
        val g = BigInteger.valueOf(gammaTenths.toLong()).multiply(ONE).divide(BigInteger.TEN)
        val moved = mobileOriginModel.recalibrate(k, g)
        _geometryState.update {
            it.copy(curvatureTenths = kTenths, gammaTenths = gammaTenths, mobileOrigin = moved)
        }
    }

    fun updateRadial(depth: Int, branch: Int) {
        val d = depth.coerceIn(0, 4)
        val maxCap = when (d) {
            0 -> 1
            1 -> 5
            2 -> 320
            else -> 999
        }
        val b = branch.coerceIn(0, maxCap - 1)
        _geometryState.update {
            it.copy(
                radialDepth = d,
                radialBranch = b,
                radialAddress = GeometryEngines.radialAddress(d, b.toLong())
            )
        }
    }

    fun updateNodeRoute(start: Int, hops: Int) {
        val h = hops.coerceIn(1, 15)
        _geometryState.update {
            it.copy(
                routeStart = start,
                routeHops = h,
                routePath = GeometryEngines.nodeRoute(start, h)
            )
        }
    }

    fun updatePlasma(fieldMilli: Int, pressureTenths: Int) {
        val fBi = BigInteger.valueOf(fieldMilli.toLong()).multiply(ONE).divide(BigInteger.valueOf(1000L))
        val pBi = BigInteger.valueOf(pressureTenths.toLong()).multiply(ONE).divide(BigInteger.TEN)
        val coupler = GeometryEngines.PlasmaMagneticCoupler(ONE, fBi.coerceAtLeast(BigInteger.ONE))
        _geometryState.update {
            it.copy(
                plasmaFieldMilli = fieldMilli,
                plasmaPressureTenths = pressureTenths,
                plasmaResonance = coupler.resonance(),
                drawerState = coupler.drawerClosure(pBi, ONE)
            )
        }
    }

    fun updateDilation(cls: Int) {
        _geometryState.update { it.copy(dilationClass = cls.coerceIn(0, 12)) }
    }

    fun updateScale(scale: Long) {
        _geometryState.update { it.copy(scaleFactor = scale) }
    }

    // --- Memory actions ---
    private fun syncSdhm() {
        _memoryState.update {
            it.copy(sdhmPackets = sdhm.ledger.toList())
        }
    }

    private fun syncLedger() {
        _memoryState.update {
            it.copy(
                ledgerRecords = anchorJournal.records.map { r -> r.copy() },
                ledgerVerification = anchorJournal.verifyChainDetailed(),
                ledgerWorkingSig = anchorJournal.signature
            )
        }
    }

    fun updateNewPacket(addr: String, payload: String, priorityTenths: Int) {
        _memoryState.update {
            it.copy(newPacketAddr = addr, newPacketPayload = payload, newPacketPriorityTenths = priorityTenths)
        }
    }

    fun ingestSdhmPacket() {
        val s = _memoryState.value
        val id = "PKT-$packetCounter"
        packetCounter += 1
        val pkt = sdhm.ingest(id, s.newPacketAddr.ifBlank { "1.1" }, s.newPacketPayload.ifBlank { "entry" }, s.newPacketPriorityTenths)
        syncSdhm()
        _memoryState.update {
            it.copy(sdhmMessage = "Ingested ${pkt.id} -> ${pkt.zone}${if (pkt.locked) " (LOCKED /1)" else ""}")
        }
    }

    fun decaySdhm() {
        sdhm.applyDecayPass()
        syncSdhm()
        _memoryState.update { it.copy(sdhmMessage = "Applied 999/1000 priority decay pass to unlocked packets.") }
    }

    fun quarantineSdhm(id: String) {
        val ok = sdhm.quarantinePacket(id)
        syncSdhm()
        _memoryState.update {
            it.copy(sdhmMessage = if (ok) "Quarantined $id (preserved in ledger)." else "Could not quarantine $id.")
        }
    }

    fun reviveSdhm(id: String) {
        val msg = sdhm.revive(id)
        syncSdhm()
        _memoryState.update { it.copy(sdhmMessage = msg) }
    }

    fun updateSdhmSearch(query: String) {
        _memoryState.update { it.copy(searchQuery = query) }
    }

    fun updateClipboard(text: String, keywords: String) {
        _memoryState.update {
            it.copy(
                clipboardText = text,
                clipboardKeywords = keywords,
                clipboardResult = MemoryAndSecurityEngines.buildAdherentClipboard(text, keywords)
            )
        }
    }

    fun appendLedgerRecord() {
        val last = anchorJournal.records.lastOrNull()
        val nextTick = (last?.tick ?: 0L) + 4L
        val nextVal = BigInteger.valueOf((anchorJournal.records.size + 1) * 111L)
        anchorJournal.append(nextVal, nextTick, "pulse9", false)
        syncLedger()
    }

    fun tamperLedgerRecord() {
        if (anchorJournal.records.size >= 2) {
            anchorJournal.records[1].value = anchorJournal.records[1].value.add(BigInteger.ONE)
            syncLedger()
        }
    }

    fun tamperWorkingSignature() {
        anchorJournal.driftWorkingSignature()
        syncLedger()
    }

    fun restoreLedger() {
        if (anchorJournal.records.size >= 2) {
            anchorJournal.records[1].value = BigInteger.valueOf(220L)
        }
        anchorJournal.restoreWorkingSignature()
        syncLedger()
    }

    fun updateKernel(value: Long, target: Long, forged: Boolean) {
        val safeTarget = target.coerceAtLeast(1L)
        _memoryState.update {
            it.copy(
                kernelValue = value,
                kernelTarget = safeTarget,
                kernelForged = forged,
                kernelVerdict = MemoryAndSecurityEngines.evaluateDualKernel(
                    "PKT-LIVE", "1.1", "kernel-probe", value, safeTarget, forged
                )
            )
        }
    }

    // --- Security actions ---
    fun selectSecurityTab(index: Int) {
        _securityState.update { it.copy(selectedTab = index.coerceIn(0, 1)) }
    }

    fun updateShieldPayload(text: String) {
        _securityState.update { it.copy(shieldPayload = text) }
    }

    fun submitShieldPacket(forged: Boolean) {
        val payload = _securityState.value.shieldPayload.ifBlank { "packet" }.toByteArray(Charsets.UTF_8)
        val conv = shieldEngine.computeConversion(payload)
        val frame = if (forged) {
            shieldEngine.makeFrame(payload, conv.coherencePathA.add(BigInteger.ONE))
        } else {
            shieldEngine.makeFrame(payload)
        }
        val tick = shieldEngine.totalSubmitted.toLong()
        val res = shieldEngine.submit(frame, tick)
        _securityState.update {
            it.copy(shieldLastResult = res, shieldSovereignty = shieldEngine.sovereigntyVerify())
        }
    }

    fun floodShieldIdentical(count: Int) {
        if (_securityState.value.shieldFloodBusy) return
        val payload = _securityState.value.shieldPayload.ifBlank { "packet" }.toByteArray(Charsets.UTF_8)
        _securityState.update { it.copy(shieldFloodBusy = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val frame = shieldEngine.makeFrame(payload)
            var lastRes: MemoryAndSecurityEngines.ShieldSubmitResult? = null
            val startTick = shieldEngine.totalSubmitted.toLong()
            for (i in 0 until count) {
                lastRes = shieldEngine.submit(frame, startTick + i)
            }
            val sov = shieldEngine.sovereigntyVerify()
            _securityState.update {
                it.copy(shieldLastResult = lastRes, shieldSovereignty = sov, shieldFloodBusy = false)
            }
        }
    }

    fun updateCyberParams(
        operatorId: String? = null,
        mode: MemoryAndSecurityEngines.AccessMode? = null,
        tick: Long? = null,
        clearance: Int? = null,
        contextText: String? = null,
        op12Seed: Long? = null
    ) {
        _securityState.update { s ->
            s.copy(
                cyberOperatorId = operatorId ?: s.cyberOperatorId,
                cyberMode = mode ?: s.cyberMode,
                cyberTick = tick ?: s.cyberTick,
                cyberClearance = clearance ?: s.cyberClearance,
                cyberContextText = contextText ?: s.cyberContextText,
                op12Seed = op12Seed ?: s.op12Seed
            )
        }
    }

    fun evaluateCyberAccess(wrongCredential: Boolean = false) {
        val s = _securityState.value
        val ctx = s.cyberContextText.split(",").mapNotNull { it.trim().toIntOrNull() }
            .ifEmpty { listOf(10, -6, -4) }
        val op = s.cyberOperatorId.ifBlank { "OP-01" }.filter { it.isLetterOrDigit() || it in "._-" }.ifBlank { "OP-01" }
        val realPwd = cyberMasterKey.deriveDoorPassword(s.cyberDoorId, op, s.cyberMode, s.cyberTick)
        val presented = if (wrongCredential) "X" + realPwd.drop(1) else realPwd
        val verdict = doorNode.evaluateAccess(op, s.cyberMode, s.cyberTick, s.cyberClearance, ctx, presented)
        val nextShield = if (!verdict.granted) {
            MemoryAndSecurityEngines.escalateShield(s.shieldEscalationLevel)
        } else {
            s.shieldEscalationLevel
        }
        _securityState.update {
            it.copy(
                cyberLastVerdict = verdict,
                cyberAuditCount = doorNode.auditChain.size,
                shieldEscalationLevel = nextShield
            )
        }
    }

    fun resetCyberDoor() {
        doorNode.resetState()
        _securityState.update {
            it.copy(
                cyberLastVerdict = null,
                shieldEscalationLevel = "NONE",
                cyberTick = 100L
            )
        }
    }

    // --- Domains actions ---
    fun selectDomainsTab(index: Int) {
        _domainsState.update { it.copy(selectedTab = index.coerceIn(0, 3)) }
    }

    fun updateCoanda(
        stages: Int? = null,
        alphaDeg: Int? = null,
        pattern: Int? = null,
        gapUm: Int? = null,
        pressureBar: Int? = null,
        viscosityCst: Int? = null,
        rolyAmp: Int? = null,
        rolyHold: Int? = null,
        rolyAngle: Int? = null
    ) {
        _domainsState.update { s ->
            val st = stages ?: s.stages
            val al = alphaDeg ?: s.alphaDeg
            val pt = pattern ?: s.pattern
            val gp = gapUm ?: s.gapUm
            val pr = pressureBar ?: s.pressureBar
            val vi = viscosityCst ?: s.viscosityCst
            val ra = rolyAmp ?: s.rolyAmplitude
            val rh = rolyHold ?: s.rolyHoldTicks
            val rAn = rolyAngle ?: s.rolyAngleDeg
            val coanda = GeometryEngines.inverseCoandaEvaluate(
                stages = st, alphaDeg = al, pattern = pt, gapUm = gp,
                pressureBar = pr, viscosityCst = vi
            )
            val roly = GeometryEngines.simulateRolyPoly(coanda, ra, rh, rAn)
            s.copy(
                stages = st, alphaDeg = al, pattern = pt, gapUm = gp,
                pressureBar = pr, viscosityCst = vi, coandaResult = coanda,
                rolyAmplitude = ra, rolyHoldTicks = rh, rolyAngleDeg = rAn, rolySim = roly
            )
        }
    }

    fun updateMacroGrid(
        tick: Long? = null,
        dielectricMicro: Int? = null,
        dopplerHz: Int? = null,
        altM: Int? = null,
        mirrorForged: Boolean? = null
    ) {
        _domainsState.update { s ->
            s.copy(
                gridTick = tick ?: s.gridTick,
                targetDielectricMicro = dielectricMicro ?: s.targetDielectricMicro,
                targetDopplerHz = dopplerHz ?: s.targetDopplerHz,
                targetAltM = altM ?: s.targetAltM,
                mirrorForged = mirrorForged ?: s.mirrorForged
            )
        }
        refreshMacroGrid()
    }

    private fun refreshMacroGrid() {
        val s = _domainsState.value
        val relays = listOf(
            Triple("RELAY-RO-NORD", "North / Frontier", 47651 to 23585),
            Triple("RELAY-RO-VEST", "West / Frontier", 46186 to 21312),
            Triple("RELAY-RO-EST", "Capital / Coord", 44426 to 26102),
            Triple("RELAY-RO-SUD", "South / Frontier", 43900 to 24500)
        ).map { (id, region, coord) ->
            GeometryEngines.DeterministicChaosEngine(id).emitPulse(id, region, coord.first, coord.second, s.gridTick)
        }

        val receivers = listOf(
            GeometryEngines.evaluateMacroReceiver("REC-FRONT-01", 46500, 22000, s.targetDielectricMicro, s.targetDopplerHz),
            GeometryEngines.evaluateMacroReceiver("REC-INT-02", 45500, 24000, (s.targetDielectricMicro * 3) / 4, s.targetDopplerHz),
            GeometryEngines.evaluateMacroReceiver("REC-SOUTH-03", 44900, 25400, 4_000, 1)
        )
        val fusion = GeometryEngines.fuseMacroLocks(receivers, 2, s.targetAltM)
        val mirror = GeometryEngines.supremeMirrorCheck("RELAY-RO-NORD", s.gridTick, "macro-packet", s.mirrorForged)
        val el = GeometryEngines.bistaticEllipse(10_000L, (10_000L + (s.targetAltM * 2L)).coerceAtLeast(10_000L))
        val mm = GeometryEngines.multimodalConfirmation(
            if (s.targetDopplerHz in 15..250) 720 else 300,
            if (s.targetDielectricMicro >= 10_000) 680 else 250,
            410
        )
        _domainsState.update {
            it.copy(
                relayPulses = relays,
                receiverVerdicts = receivers,
                fusionResult = fusion,
                mirrorDecision = mirror,
                ellipse = el,
                multimodal = mm
            )
        }
    }

    fun updateEndro(spikeHour: Int? = null, spikeMicro: Int? = null, channel: String? = null) {
        _domainsState.update { s ->
            val sh = spikeHour ?: s.endroSpikeHour
            val sm = spikeMicro ?: s.endroSpikeMicro
            val ch = channel ?: s.endroChannel
            s.copy(
                endroChannel = ch,
                endroSpikeHour = sh,
                endroSpikeMicro = sm,
                endroRun = GeometryEngines.runEndroCircadian(ch, sh, sm.toLong() * 1_000_000L)
            )
        }
    }

    fun updateChannelCdr(index: Int, permille: Int) {
        _domainsState.update { s ->
            val updated = s.channelCdrs.toMutableList()
            if (index in updated.indices) updated[index] = permille.coerceIn(0, 1000)
            s.copy(channelCdrs = updated)
        }
        recalcCombinedCdr()
    }

    private fun recalcCombinedCdr() {
        val cdrs = _domainsState.value.channelCdrs.map {
            BigInteger.valueOf(it.toLong()).multiply(ONE).divide(BigInteger.valueOf(1000L))
        }
        val combined = GeometryEngines.combineChannelsCdr(cdrs)
        val pm = combined.multiply(BigInteger.valueOf(1000L)).divide(ONE).toInt().coerceIn(0, 1000)
        _domainsState.update { it.copy(combinedCdrPermille = pm) }
    }

    fun runSelfTests() {
        if (_domainsState.value.testRunning) return
        _domainsState.update { it.copy(testRunning = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val report = SelfTestRunner.runAll()
            _domainsState.update { it.copy(testRunning = false, testReport = report) }
        }
    }

    // --- Ask AI actions ---
    fun updateQaInput(text: String) {
        _askAiState.update { it.copy(inputText = text) }
    }

    fun toggleQaUseProxy(enabled: Boolean) {
        _askAiState.update { s ->
            val notice = if (enabled) {
                val (ok, msg) = LogosQaProxyClient.validateEndpointUrl(s.proxyUrl)
                if (ok) null else msg
            } else {
                null
            }
            s.copy(useProxy = enabled, proxyNotice = notice)
        }
    }

    fun updateQaProxyUrl(url: String) {
        _askAiState.update { it.copy(proxyUrl = url, proxyNotice = null) }
    }

    fun clearQaHistory() {
        qaMessageId = 2L
        _askAiState.update {
            it.copy(
                inputText = "",
                messages = listOf(welcomeQaMessage),
                isLoading = false,
                proxyNotice = null
            )
        }
    }

    fun sendQaQuestion(overridePrompt: String? = null) {
        val current = _askAiState.value
        val question = (overridePrompt ?: current.inputText).trim()
        if (question.isEmpty() || current.isLoading) return

        val userMsg = QaMessage(
            id = qaMessageId++,
            isUser = true,
            text = question
        )
        _askAiState.update {
            it.copy(
                inputText = if (overridePrompt == null) "" else it.inputText,
                messages = it.messages + userMsg,
                proxyNotice = null
            )
        }

        val proxyUrl = current.proxyUrl.trim()
        val (validProxy, validationMsg) = LogosQaProxyClient.validateEndpointUrl(proxyUrl)
        if (current.useProxy && validProxy) {
            _askAiState.update { it.copy(isLoading = true) }
            viewModelScope.launch {
                when (val result = LogosQaProxyClient.queryProxy(proxyUrl, question)) {
                    is LogosQaProxyClient.ProxyResult.Success -> {
                        val reply = QaMessage(
                            id = qaMessageId++,
                            isUser = false,
                            text = result.answer,
                            matched = true,
                            mode = "HTTPS_PROXY",
                            citations = result.citations
                        )
                        _askAiState.update {
                            it.copy(messages = it.messages + reply, isLoading = false)
                        }
                    }
                    is LogosQaProxyClient.ProxyResult.Failure -> {
                        val fallback = LogosKnowledgeBase.askLocal(question)
                        val reply = QaMessage(
                            id = qaMessageId++,
                            isUser = false,
                            text = fallback.answer,
                            matched = fallback.matched,
                            mode = fallback.mode,
                            citations = fallback.citations,
                            integerScore = fallback.integerScore,
                            matchedTokens = fallback.matchedTokens,
                            relatedTitles = fallback.relatedTitles,
                            maturity = fallback.maturity
                        )
                        _askAiState.update {
                            it.copy(
                                messages = it.messages + reply,
                                isLoading = false,
                                proxyNotice = "${result.reason} Answered via offline deterministic KB."
                            )
                        }
                    }
                }
            }
        } else {
            val local = LogosKnowledgeBase.askLocal(question)
            val reply = QaMessage(
                id = qaMessageId++,
                isUser = false,
                text = local.answer,
                matched = local.matched,
                mode = local.mode,
                citations = local.citations,
                integerScore = local.integerScore,
                matchedTokens = local.matchedTokens,
                relatedTitles = local.relatedTitles,
                maturity = local.maturity
            )
            _askAiState.update {
                it.copy(
                    messages = it.messages + reply,
                    proxyNotice = if (current.useProxy && !validProxy) "$validationMsg Answered via offline deterministic KB." else null
                )
            }
        }
    }

    // --- Export / Portability & SHA-256 Integrity actions ---
    fun selectExportFormat(index: Int) {
        val fmt = index.coerceIn(0, 1)
        val cleanText = if (fmt == 0) exportSnapshot.jsonText else exportSnapshot.markdownText
        val expected = if (fmt == 0) exportSnapshot.jsonSha256 else exportSnapshot.markdownSha256
        _exportState.update {
            it.copy(
                selectedFormat = fmt,
                activePreviewText = cleanText,
                tampered = false,
                expectedDigestInput = expected,
                integrityReport = LogosExportBundle.verifyText(cleanText, expected),
                feedbackMessage = null
            )
        }
    }

    fun tamperExportPreview() {
        _exportState.update { s ->
            val modified = LogosExportBundle.tamperOneByte(s.activePreviewText)
            s.copy(
                activePreviewText = modified,
                tampered = true,
                integrityReport = LogosExportBundle.verifyText(modified, s.expectedDigestInput),
                feedbackMessage = "Simulated 1-byte tamper on active preview."
            )
        }
    }

    fun restoreExportPreview() {
        _exportState.update { s ->
            val cleanText = if (s.selectedFormat == 0) exportSnapshot.jsonText else exportSnapshot.markdownText
            val canonicalDigest = if (s.selectedFormat == 0) exportSnapshot.jsonSha256 else exportSnapshot.markdownSha256
            s.copy(
                activePreviewText = cleanText,
                tampered = false,
                expectedDigestInput = canonicalDigest,
                integrityReport = LogosExportBundle.verifyText(cleanText, canonicalDigest),
                feedbackMessage = "Restored canonical export bundle and digest."
            )
        }
    }

    fun updateExpectedDigest(digest: String) {
        _exportState.update { s ->
            s.copy(
                expectedDigestInput = digest,
                integrityReport = LogosExportBundle.verifyText(s.activePreviewText, digest)
            )
        }
    }

    fun verifyExportIntegrity() {
        _exportState.update { s ->
            val report = LogosExportBundle.verifyText(s.activePreviewText, s.expectedDigestInput)
            s.copy(
                integrityReport = report,
                feedbackMessage = if (report.valid) "SHA-256 verification passed." else "SHA-256 mismatch or invalid digest."
            )
        }
    }

    fun setExportFeedback(message: String) {
        _exportState.update { it.copy(feedbackMessage = message) }
    }
}

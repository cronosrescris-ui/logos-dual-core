package com.example.core

import com.example.core.LogosConstants.ASYM_FOURTH
import com.example.core.LogosConstants.DELTA_ZERO
import com.example.core.LogosConstants.O11
import com.example.core.LogosConstants.O333
import com.example.core.LogosConstants.O7
import com.example.core.LogosConstants.O8
import com.example.core.LogosConstants.ONE
import com.example.core.LogosConstants.PHI
import com.example.core.LogosConstants.RADICAL_0
import com.example.core.LogosConstants.SYM_FOURTH
import com.example.core.LogosConstants.ZERO
import com.example.core.LogosConstants.canon
import com.example.core.LogosConstants.mulFixFloor
import com.example.core.LogosConstants.sealOf
import java.math.BigInteger

/**
 * On-device executable deterministic self-test suite spanning all Logos Dual subsystems.
 * Mirrors the exact boundary checks from X12, X11, A1 (IN-01/IN-02), X9, X8, X7, X6, X4, X2, and Kernel.
 */
object SelfTestRunner {
    data class TestCheck(val suite: String, val name: String, val passed: Boolean, val detail: String)

    data class TestReport(
        val total: Int,
        val passed: Int,
        val failed: Int,
        val checks: List<TestCheck>
    )

    fun runAll(): TestReport {
        val checks = mutableListOf<TestCheck>()
        fun assertCheck(suite: String, name: String, cond: Boolean, detail: String = "") {
            checks.add(TestCheck(suite, name, cond, if (cond) (detail.ifEmpty { "PASS" }) else "FAIL: $detail"))
        }

        // --- Constants & Bounds ---
        assertCheck("Constants", "PHI exact at 10^18", PHI == BigInteger("1618033988749894848"))
        assertCheck("Constants", "DELTA_ZERO exact floor(phi^-12)", DELTA_ZERO == BigInteger("3105620015141858"))
        val radLower = RADICAL_0.multiply(RADICAL_0) <= DELTA_ZERO.multiply(ONE)
        val radUpper = RADICAL_0.add(BigInteger.ONE).let { it.multiply(it) } > DELTA_ZERO.multiply(ONE)
        assertCheck("Constants", "RADICAL_0 exact isqrt bounds", radLower && radUpper)
        assertCheck("Constants", "Canonical length-prefixed collision resistance",
            sealOf("ab", "c") != sealOf("a", "bc") && sealOf(1, 23) != sealOf(12, 3))
        assertCheck("Constants", "Division by zero refused by name", runCatching {
            LogosConstants.divFixFloor(ONE, ZERO)
        }.isFailure)

        // --- X12 Genesis Engine ---
        val g1 = GenesisOps.GyroscopicEngine()
        val r1 = g1.run("LOGOS_GENESIS_X3_GIROSCOPIC_DATA_STREAM_TOTAL_RECALLXX")
        assertCheck("X12 Genesis", "Full pipeline admitted on pulse 9 closure", r1.admitted && r1.journalRecords == 2)
        val g2 = GenesisOps.GyroscopicEngine()
        val r2 = g2.run("LOGOS_GENESIS_X3_GIROSCOPIC_DATA_STREAM_TOTAL_RECALLXX")
        assertCheck("X12 Genesis", "Determinism identical replay", r1.signature == r2.signature && r1.shadowState == r2.shadowState)

        val sl = GenesisOps.sevenLines(listOf(10, 20, 30), 9)
        assertCheck("X12 Genesis", "Seven lines zero-sum brake exact", sl.clockwise.divide(ONE).toInt() == 660 && sl.counter.divide(ONE).toInt() == 420 && sl.residual == ZERO)
        val v16 = GenesisOps.v16Collision(BigInteger.valueOf(11L))
        assertCheck("X12 Genesis", "V16 11^4 vs 10^4 diff 4641", v16.asym == ASYM_FOURTH && v16.sym == SYM_FOURTH && v16.force == 4641)
        val m33 = GenesisOps.mirror33(BigInteger.TEN)
        assertCheck("X12 Genesis", "Mirror 33 complement pair sum 33", m33.pairSum == 33)
        val rBadSeal = GenesisOps.GyroscopicEngine().run("ABCDEFGHIJKLMNOPQRSTUV", externalValue = BigInteger.valueOf(5L).multiply(ONE), forgedSeal = true)
        assertCheck("X12 Genesis", "Forged seal fails dual_paths_agree", !rBadSeal.admitted && "dual_paths_agree" in rBadSeal.gate.failed)
        val rPartial = GenesisOps.GyroscopicEngine().run("LOGOS_GENESIS_X3_GIROSCOPIC_DATA_STREAM_TOTAL_RECALL")
        assertCheck("X12 Genesis", "Partial pulse-9 wagon fails pulse_closed", !rPartial.admitted && "pulse_closed" in rPartial.gate.failed)
        val rBallast = GenesisOps.GyroscopicEngine().run("ABCDEFGHIJKLMNOPQRSTUV", ballastLoad = 100)
        assertCheck("X12 Genesis", "Ballast > 64 fails ballast_within_cap", !rBallast.admitted && "ballast_within_cap" in rBallast.gate.failed)
        val isr0 = GenesisOps.inverseScalingResidual(ZERO)
        val isr1 = GenesisOps.inverseScalingResidual(BigInteger.valueOf(1000L))
        assertCheck("X12 Genesis", "Inverse scaling decays monotonically", isr0 > isr1 && isr1 >= ZERO)
        val j = GenesisOps.AnchorJournal()
        j.append(BigInteger.valueOf(11L), 0L)
        j.append(BigInteger.valueOf(22L), 1L)
        j.records[1].signature = (j.records[1].signature + 1) % 333
        assertCheck("X12 Genesis", "AnchorJournal names O333 signature mismatch",
            j.verifyChainDetailed().message.contains("O333 signature mismatch at record 1"))

        // --- X11 Geometry ---
        val orig = GeometryEngines.MobileOrigin(ONE, ONE.divide(BigInteger.valueOf(2L)))
        val moved = orig.recalibrate(BigInteger.valueOf(2L).multiply(ONE), ONE.divide(BigInteger.valueOf(4L)))
        assertCheck("X11 Geometry", "MobileOrigin cross-multiplication invariant", moved.crossCheckOk)
        assertCheck("X11 Geometry", "Scaling invariance 1x/10x/100x",
            GeometryEngines.scalingInvarianceCheck(listOf(3, 5, 8), 10) &&
                GeometryEngines.scalingInvarianceCheck(listOf(3, 5, 8), 100))
        val rad2 = GeometryEngines.radialAddress(2, 319)
        assertCheck("X11 Geometry", "Radial depth 2 mixed-radix top [4, 63]", rad2.components == listOf(4, 63) && rad2.capacity == 320L)
        assertCheck("X11 Geometry", "Node route loop closes on 0", GeometryEngines.nodeRoute(0, 10).last() == 0)
        val plasma = GeometryEngines.PlasmaMagneticCoupler(ONE, BigInteger("87200000000000000")).resonance()
        assertCheck("X11 Geometry", "Plasma 4:6 coherence locked", plasma.coherenceLocked && plasma.ratioLabel == "4:6")

        // --- X4 Logos Shield ---
        val shield = MemoryAndSecurityEngines.LogosShield()
        val payload = "same-data-saturation-packet".toByteArray(Charsets.UTF_8)
        val frame = shield.makeFrame(payload)
        val first = shield.submit(frame, 0L)
        var last = first
        for (t in 1L..200L) last = shield.submit(frame, t)
        val forgedFrame = shield.makeFrame(payload, (first.coherence ?: ZERO).add(BigInteger.ONE))
        val badRes = shield.submit(forgedFrame, 201L)
        val sov = shield.sovereigntyVerify()
        assertCheck("X4 Shield", "Path A == Path B on valid frame", first.converted && first.pathA == first.pathB)
        assertCheck("X4 Shield", "200 repeats coalesce with halving ballast < cap", last.status == "COALESCED" && last.totalBallast <= ONE && last.ledgerRecords < 100)
        assertCheck("X4 Shield", "1-unit forged coherence quarantined", badRes.status == "QUARANTINED")
        assertCheck("X4 Shield", "Sovereignty Lock holds after flood + forgery", sov.locked)

        // --- X8 V16-CYBER ---
        val key = MemoryAndSecurityEngines.CyberMasterKey("generated-master-secret-material-0123456789abcdef")
        val door = MemoryAndSecurityEngines.DoorNode("DOOR-01", key)
        val cred = key.deriveDoorPassword("DOOR-01", "OP-01", MemoryAndSecurityEngines.AccessMode.UNISON_EVOLUTIV, 100L)
        val okV = door.evaluateAccess("OP-01", MemoryAndSecurityEngines.AccessMode.UNISON_EVOLUTIV, 100L, 3, listOf(10, -6, -4), cred)
        val replayV = door.evaluateAccess("OP-01", MemoryAndSecurityEngines.AccessMode.UNISON_EVOLUTIV, 100L, 3, listOf(10, -6, -4), cred)
        val crossDoor = key.checkKeyAsPassword(cred, "DOOR-02", "OP-01", MemoryAndSecurityEngines.AccessMode.UNISON_EVOLUTIV, 100L).first
        assertCheck("X8 V16-CYBER", "Valid KEYPWD grants on 6/6 conditions", okV.granted && okV.keyPassword.startsWith("KEYPWD-"))
        assertCheck("X8 V16-CYBER", "Replay blocked with redacted material", !replayV.granted && replayV.keyPassword == "REDACTED-DENIED" && "C4-TICK-WINDOW" in replayV.failedConditions)
        assertCheck("X8 V16-CYBER", "Cross-door credential refused", !crossDoor)
        assertCheck("X8 V16-CYBER", "Op12 seed gate passes at 26, fails at 100",
            MemoryAndSecurityEngines.op12SeedGate(26L).third && !MemoryAndSecurityEngines.op12SeedGate(100L).third)

        // --- Dual-Path Kernel & SDHM ---
        val kPass = MemoryAndSecurityEngines.evaluateDualKernel("P1", "1.1", "ok", 105L, 100L)
        val kWarn = MemoryAndSecurityEngines.evaluateDualKernel("P2", "1.1", "warn", 106L, 100L)
        val kBlock = MemoryAndSecurityEngines.evaluateDualKernel("P3", "1.1", "bad", 126L, 100L)
        val kForge = MemoryAndSecurityEngines.evaluateDualKernel("P4", "1.1", "forge", 100L, 100L, forgedSeal = true)
        assertCheck("Kernel", "Exact warn boundary 105->ROULETTE, 106->CALENDAR", kPass.zone == "ROULETTE" && kWarn.zone == "CALENDAR")
        assertCheck("Kernel", "Exact block & forged seal -> QUARANTINE", kBlock.zone == "QUARANTINE" && kForge.pathA && !kForge.pathB && kForge.zone == "QUARANTINE")
        assertCheck("SDHM X2", "CFA-U2 volume positive (3,092,505 mm³)", MemoryAndSecurityEngines.cfau2CoolingVolumeMm3(150L, 175L) in 3_090_000L..3_095_000L)

        // --- X6 CFA / Inverse Coanda / Roly-Poly ---
        val opt = GeometryEngines.inverseCoandaEvaluate()
        assertCheck("X6 CFA", "Optimal 5-stage 16° 100µm score == 795 permille", opt.inverted && opt.scorePermille == 795 && opt.l0ResidualPermille == 0)
        val weak = GeometryEngines.inverseCoandaEvaluate(stages = 1, alphaDeg = 2, gapUm = 20, pressureBar = 5, densityKgM3 = 700, viscosityCst = 180, honeycombPermille = 0, membranePermille = 0, microchannelPermille = 1000)
        assertCheck("X6 CFA", "Weak geometry collapses to classic adhesion", !weak.inverted)
        val rp = GeometryEngines.simulateRolyPoly(opt, amplitude = 80, holdTicks = 4, angleDeg = 45)
        assertCheck("X6 CFA", "Roly-poly returns to L=0 with fixed rules", rp.outcome == "RETURNS" && rp.fingerprintBefore == rp.fingerprintAfter)

        // --- X9 Macro-Grid ---
        val ce = GeometryEngines.DeterministicChaosEngine("RELAY-RO-NORD")
        assertCheck("X9 Macro-Grid", "O(1) chaos tick determinism", ce.stateAtTick(123456L) == ce.stateAtTick(123456L))
        val el = GeometryEngines.bistaticEllipse(10000L, 20000L)
        assertCheck("X9 Macro-Grid", "Bistatic ellipse stands with semi-minor > 0", el.stands && el.semiMinorM > ZERO)
        val mm = GeometryEngines.multimodalConfirmation(700, 650, 200)
        assertCheck("X9 Macro-Grid", "Multimodal 2-of-3 confirms", mm.confirmed && mm.standing == 2)

        // --- X7 Endro-Scan ---
        val endro = GeometryEngines.runEndroCircadian()
        assertCheck("X7 Endro-Scan", "24-tick circadian synthetic stream computed", endro.samples.size == 24)
        val combined = GeometryEngines.combineChannelsCdr(listOf(ONE.divide(BigInteger.valueOf(2L)), ONE.divide(BigInteger.valueOf(2L))))
        assertCheck("X7 Endro-Scan", "O8 two halves combine to 3/4", combined == BigInteger.valueOf(3L).multiply(ONE).divide(BigInteger.valueOf(4L)))
        assertCheck("X7 Endro-Scan", "Band A & B edges exact at 300/600/850",
            GeometryEngines.bandA(299) == "COHERENT" && GeometryEngines.bandA(300) == "DEVIATION_PRESENT" &&
                GeometryEngines.bandB(850) == "SYSTEM_LIMIT")

        // --- Hub Q&A KB, Export Bundle & Proxy Guard ---
        val qa1 = LogosKnowledgeBase.askLocal("What is DELTA_ZERO?")
        val qa2 = LogosKnowledgeBase.askLocal("What is DELTA_ZERO?")
        val qaMiss = LogosKnowledgeBase.askLocal("zzzznonexistenttermqwerty")
        assertCheck("Platform KB", "Deterministic local Q&A identical replay with citation",
            qa1.matched && qa1 == qa2 && "X12" in qa1.citations && qa1.integerScore > 0)
        assertCheck("Platform KB", "Zero-match query refuses honestly (no hallucination)",
            !qaMiss.matched && qaMiss.integerScore == 0)

        val exp1 = LogosExportBundle.buildSnapshot()
        val exp2 = LogosExportBundle.buildSnapshot()
        assertCheck("Export", "JSON & Markdown SHA-256 identical across rebuilds",
            exp1.jsonSha256 == exp2.jsonSha256 && exp1.markdownSha256 == exp2.markdownSha256 &&
                exp1.manifestRootSha256 == exp2.manifestRootSha256)
        val tamperedJson = LogosExportBundle.tamperOneByte(exp1.jsonText)
        assertCheck("Export", "1-byte tamper detected by SHA-256 verifier",
            LogosExportBundle.verifyText(exp1.jsonText, exp1.jsonSha256).valid &&
                !LogosExportBundle.verifyText(tamperedJson, exp1.jsonSha256).valid)
        assertCheck("Proxy Guard", "Accepts HTTPS proxy URL, rejects HTTP & blank",
            LogosQaProxyClient.validateEndpointUrl("https://proxy.example.com/qa").first &&
                !LogosQaProxyClient.validateEndpointUrl("http://insecure.example.com/qa").first &&
                !LogosQaProxyClient.validateEndpointUrl("").first)

        val passed = checks.count { it.passed }
        return TestReport(checks.size, passed, checks.size - passed, checks)
    }
}

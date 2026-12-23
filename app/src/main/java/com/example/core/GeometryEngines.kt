package com.example.core

import com.example.core.LogosConstants.ASYM_SQ
import com.example.core.LogosConstants.BIG_ONE
import com.example.core.LogosConstants.COS_PERMILLE
import com.example.core.LogosConstants.DELTA_ZERO
import com.example.core.LogosConstants.MASK_64
import com.example.core.LogosConstants.NODE_ROUTE
import com.example.core.LogosConstants.O333
import com.example.core.LogosConstants.ONE
import com.example.core.LogosConstants.PHI
import com.example.core.LogosConstants.PI_SCALED
import com.example.core.LogosConstants.RADICAL_0
import com.example.core.LogosConstants.ROLY_PULSE_PATTERN
import com.example.core.LogosConstants.SIN_PERMILLE
import com.example.core.LogosConstants.SYM_SQ
import com.example.core.LogosConstants.TAN_PERMILLE
import com.example.core.LogosConstants.VAR_AXIS_BASE
import com.example.core.LogosConstants.ZERO
import com.example.core.LogosConstants.divFixFloor
import com.example.core.LogosConstants.floorDiv
import com.example.core.LogosConstants.floorMod
import com.example.core.LogosConstants.gcd
import com.example.core.LogosConstants.isqrt
import com.example.core.LogosConstants.mulFixFloor
import com.example.core.LogosConstants.saturationFix
import com.example.core.LogosConstants.sealOf
import com.example.core.LogosConstants.sha256Hex
import com.example.core.LogosConstants.sqrtFix
import com.example.core.LogosConstants.truncDiv
import java.math.BigInteger

/**
 * X11 Geometric Principle & Schematic Index engines, plus domain engines for:
 * - X9 MACRO-GRID Distributed Passive Bistatic Architecture
 * - X6 CFA Dual-Inverted Cone, Pulsed Isolation, Inverse Coanda & Roly-Poly Transient
 * - X7 Endro-Scan VCZ Protocol, C.D.R. Bands A & B, and O8 Endocrine Combiner
 */
object GeometryEngines {

    // ------------------------------------------------------------------------
    // X11: Mobile Origin O(s), Limit Regimes, Funnel Probe, Radial, Plasma 4:6
    // ------------------------------------------------------------------------
    data class RecalibrationResult(
        val origin: BigInteger,
        val previous: BigInteger,
        val scaleRatio: BigInteger,
        val ratioNum: BigInteger,
        val ratioDen: BigInteger,
        val crossCheckOk: Boolean,
        val crossedConeCb: BigInteger
    )

    class MobileOrigin(var curvature: BigInteger, var gamma: BigInteger) {
        var origin: BigInteger = compute(curvature, gamma)
            private set
        val history = mutableListOf(origin)

        fun recalibrate(newK: BigInteger, newGamma: BigInteger): RecalibrationResult {
            val prev = origin
            curvature = newK
            gamma = newGamma
            origin = compute(newK, newGamma)
            history.add(origin)
            val ratio = if (prev != ZERO) divFixFloor(origin, prev) else ONE
            val (num, den) = if (prev == ZERO) {
                origin to BIG_ONE
            } else {
                val g = gcd(origin, prev).let { if (it == ZERO) BIG_ONE else it }
                origin.divide(g) to prev.divide(g)
            }
            val crossOk = origin.multiply(den) == num.multiply(prev)
            val cb = floorMod(origin.subtract(prev).abs(), ONE)
            return RecalibrationResult(origin, prev, ratio, num, den, crossOk, cb)
        }

        companion object {
            fun compute(k: BigInteger, gamma: BigInteger): BigInteger =
                floorMod(mulFixFloor(k, PHI).add(mulFixFloor(gamma, DELTA_ZERO)), ONE)

            fun internalReference(
                residualGradient: BigInteger,
                tracePrevious: BigInteger,
                ruleOffset: BigInteger
            ): BigInteger = floorMod(
                mulFixFloor(residualGradient, PHI)
                    .add(mulFixFloor(tracePrevious, RADICAL_0))
                    .add(ruleOffset),
                ONE
            )
        }
    }

    fun funnelForm(x: BigInteger): BigInteger {
        if (x.signum() < 0) throw LogosError("EINVAL", "funnel argument must be non-negative")
        val inner = floorDiv(x, BigInteger.valueOf(2L)).add(mulFixFloor(x, x))
        return isqrt(inner.multiply(ONE))
    }

    fun polarThresholdZone(dilationClass: Int): String = when {
        dilationClass < 5 -> "BELOW_5"
        dilationClass < 9 -> "BELOW_9"
        else -> "BEYOND_9"
    }

    fun nodeRoute(start: Int, hops: Int): List<Int> {
        val idx = NODE_ROUTE.indexOf(start)
        if (idx < 0) throw LogosError("EINVAL", "start node must be in 0..9")
        if (hops < 0) throw LogosError("EINVAL", "hops must be non-negative")
        return (0..hops).map { k -> NODE_ROUTE[(idx + k) % NODE_ROUTE.size] }
    }

    data class RadialAddress(
        val address: String,
        val components: List<Int>,
        val capacity: Long,
        val depth: Int,
        val fanout: Int,
        val radialMarker: Int = 5
    )

    fun radialAddress(depth: Int, branch: Long): RadialAddress {
        if (depth !in 0..8) throw LogosError("EINVAL", "radial depth must be in 0..8")
        if (branch < 0L) throw LogosError("EINVAL", "branch must be non-negative")
        val fanouts = (0 until depth).map { level -> if (level == 0) 5 else 64 }
        var capacity = 1L
        for (f in fanouts) {
            if (capacity > Long.MAX_VALUE / f) {
                capacity = Long.MAX_VALUE
            } else {
                capacity *= f
            }
        }
        if (branch >= capacity) throw LogosError("EINVAL", "branch outside radial capacity")
        val comps = mutableListOf<Int>()
        var rem = branch
        for (f in fanouts) {
            comps.add((rem % f).toInt())
            rem /= f
        }
        val addr = if (depth == 0) "000" else comps.joinToString(".")
        return RadialAddress(addr, comps, capacity, depth, fanouts.lastOrNull() ?: 1)
    }

    data class ProbeReport(
        val xResidue: BigInteger,
        val observable: BigInteger,
        val deviation: BigInteger,
        val funnel: BigInteger,
        val coherent: Boolean
    )

    class QuantumProbe {
        var xTrace: BigInteger = ZERO
            private set
        var steps: Int = 0
            private set

        fun advanceX(velocity: BigInteger, curvature: BigInteger, dt: BigInteger): BigInteger {
            if (dt.signum() <= 0) throw LogosError("EINVAL", "dt must be positive")
            xTrace = floorMod(xTrace.add(mulFixFloor(mulFixFloor(velocity, curvature), dt)), ONE)
            steps += 1
            return xTrace
        }

        fun probeY(headCoupling: BigInteger): ProbeReport {
            val observable = mulFixFloor(headCoupling, xTrace)
            val deviation = observable.subtract(xTrace).abs()
            return ProbeReport(xTrace, observable, deviation, funnelForm(xTrace), deviation <= DELTA_ZERO)
        }
    }

    data class PlasmaResonance(
        val omegaPSq: BigInteger,
        val omegaCForm: BigInteger,
        val ratio: BigInteger,
        val normalizedDeviation: BigInteger,
        val coherenceLocked: Boolean,
        val intersectionL0: Boolean,
        val upperModules: Int = 4,
        val lowerModules: Int = 6,
        val ratioLabel: String = "4:6"
    )

    data class DrawerState(val closureFraction: BigInteger, val closurePermille: Int, val drawer: String)

    class PlasmaMagneticCoupler(val plasmaDensity: BigInteger, val magneticField: BigInteger) {
        fun resonance(): PlasmaResonance {
            val wp2 = mulFixFloor(plasmaDensity, PHI)
            val oc = mulFixFloor(magneticField, RADICAL_0)
            val ratio = divFixFloor(wp2, oc)
            val norm = divFixFloor(ratio.subtract(O333).abs(), O333)
            return PlasmaResonance(
                omegaPSq = wp2,
                omegaCForm = oc,
                ratio = ratio,
                normalizedDeviation = norm,
                coherenceLocked = norm <= RADICAL_0,
                intersectionL0 = (norm == ZERO)
            )
        }

        fun drawerClosure(localPressure: BigInteger, threshold: BigInteger): DrawerState {
            if (threshold.signum() <= 0) throw LogosError("EINVAL", "threshold must be positive")
            val frac = divFixFloor(localPressure, localPressure.add(threshold))
            val permille = floorDiv(frac.multiply(BigInteger.valueOf(1000L)), ONE).toInt().coerceIn(0, 1000)
            return DrawerState(frac, permille, if (frac > ONE.divide(BigInteger.valueOf(2L))) "CLOSING" else "OPENING")
        }
    }

    fun scalingInvarianceCheck(proportions: List<Long>, scale: Long): Boolean {
        if (scale != 1L && scale != 10L && scale != 100L) return false
        val scaled = proportions.map { it * scale }
        return scaled.map { it / scale } == proportions
    }

    fun variableDilation(amplitude: BigInteger): BigInteger =
        divFixFloor(amplitude, BigInteger.valueOf(VAR_AXIS_BASE.toLong()).multiply(ONE))

    fun limitRegimeCheck(left: BigInteger, right: BigInteger): Triple<BigInteger, BigInteger, String> {
        val delta = left.subtract(right)
        val symState = if (delta == ZERO) "SYMMETRIC_10^2 ($SYM_SQ)" else "TRANSITION_REQUIRED"
        val asymNorm = divFixFloor(delta, BigInteger.valueOf(ASYM_SQ.toLong()).multiply(ONE))
        return Triple(delta, asymNorm, symState)
    }

    // ------------------------------------------------------------------------
    // X9: MACRO-GRID Distributed Passive Bistatic Architecture
    // ------------------------------------------------------------------------
    fun seedFromText(text: String): BigInteger {
        var seed = ZERO
        val k9973 = BigInteger.valueOf(9973L)
        val k131 = BigInteger.valueOf(131L)
        val k17 = BigInteger.valueOf(17L)
        for (b in text.toByteArray(Charsets.UTF_8)) {
            seed = seed.multiply(k9973)
                .add(BigInteger.valueOf((b.toInt() and 0xFF).toLong()).multiply(k131))
                .add(k17)
                .and(MASK_64)
        }
        return seed
    }

    data class RelayPulse(
        val relayId: String,
        val region: String,
        val latPermille: Int, // 44000..48000 (44.000..48.000 deg)
        val lonPermille: Int, // 20000..27000
        val tick: Long,
        val pulseWidthNs: Int,
        val freqOffsetMhz: Int,
        val powerUnits: Int,
        val stateHex: String
    )

    class DeterministicChaosEngine(relayId: String) {
        private val baseState: BigInteger =
            seedFromText(relayId).multiply(ONE).add(DELTA_ZERO).and(MASK_64)

        fun stateAtTick(tick: Long): BigInteger {
            val t = BigInteger.valueOf(tick)
            return baseState.add(t.multiply(PHI)).add(t.multiply(t).multiply(DELTA_ZERO)).and(MASK_64)
        }

        fun emitPulse(relayId: String, region: String, latPm: Int, lonPm: Int, tick: Long): RelayPulse {
            val state = stateAtTick(tick)
            val width = state.mod(BigInteger.valueOf(1050L)).toInt() + 50
            val freqOff = state.divide(BigInteger.valueOf(7L)).mod(BigInteger.valueOf(50L)).toInt()
            val pwr = state.divide(BigInteger.valueOf(13L)).mod(BigInteger.valueOf(100L)).toInt()
            val hex = "0x" + state.toString(16).padStart(16, '0').take(12)
            return RelayPulse(relayId, region, latPm, lonPm, tick, width, freqOff, pwr, hex)
        }
    }

    data class DetectionVerdict(
        val nodeId: String,
        val latPm: Int,
        val lonPm: Int,
        val dielectricMicro: Int,
        val dopplerHz: Int,
        val status: String,
        val action: String,
        val locked: Boolean
    )

    fun evaluateMacroReceiver(
        nodeId: String,
        latPm: Int,
        lonPm: Int,
        dielectricMicro: Int,
        dopplerHz: Int,
        thresholdMicro: Int = 10_000, // 0.010
        dopplerMin: Int = 15,
        dopplerMax: Int = 250
    ): DetectionVerdict = when {
        dopplerHz < 3 && dielectricMicro >= thresholdMicro ->
            DetectionVerdict(nodeId, latPm, lonPm, dielectricMicro, dopplerHz, "CLUTTER_NEUTRALIZED", "SELF_BLOCK_ENGAGED", false)
        dielectricMicro < thresholdMicro ->
            DetectionVerdict(nodeId, latPm, lonPm, dielectricMicro, dopplerHz, "GRID_CLEAR", "DISCARD_NOISE", false)
        dopplerHz in dopplerMin..dopplerMax ->
            DetectionVerdict(nodeId, latPm, lonPm, dielectricMicro, dopplerHz, "COMPOSITE_DRONE_LOCKED_MACRO", "LOCK_GEOMETRIC_INVARIANT", true)
        else ->
            DetectionVerdict(nodeId, latPm, lonPm, dielectricMicro, dopplerHz, "ANOMALY_REVIEW", "INSPECT", false)
    }

    data class FusionResult(
        val status: String,
        val activeLocks: Int,
        val latPm: Int?,
        val lonPm: Int?,
        val hubActive: Boolean
    )

    fun fuseMacroLocks(verdicts: List<DetectionVerdict>, required: Int = 2, targetAltM: Int = 3000): FusionResult {
        val locks = verdicts.filter { it.locked }
        return if (locks.size >= required) {
            FusionResult(
                status = "MACRO_TARGET_POSITION_LOCKED",
                activeLocks = locks.size,
                latPm = locks.sumOf { it.latPm } / locks.size,
                lonPm = locks.sumOf { it.lonPm } / locks.size,
                hubActive = targetAltM >= 3000
            )
        } else {
            FusionResult(
                status = "INSUFFICIENT_MULTI_NODE_LOCKS",
                activeLocks = locks.size,
                latPm = null,
                lonPm = null,
                hubActive = targetAltM >= 3000
            )
        }
    }

    data class MultimodalResult(
        val acoustic: Boolean,
        val infrared: Boolean,
        val optical: Boolean,
        val standing: Int,
        val confirmed: Boolean
    )

    fun multimodalConfirmation(acoustic: Int, infrared: Int, optical: Int, threshold: Int = 600): MultimodalResult {
        val a = acoustic >= threshold
        val ir = infrared >= threshold
        val o = optical >= threshold
        val s = (if (a) 1 else 0) + (if (ir) 1 else 0) + (if (o) 1 else 0)
        return MultimodalResult(a, ir, o, s, s >= 2)
    }

    data class BistaticEllipse(
        val baselineM: BigInteger,
        val semiMajorM: BigInteger,
        val semiMinorM: BigInteger,
        val stands: Boolean,
        val forwardScatter: Boolean
    )

    fun bistaticEllipse(baselineMeters: Long, pathSumMeters: Long): BistaticEllipse {
        val b = BigInteger.valueOf(baselineMeters).multiply(ONE)
        val p = BigInteger.valueOf(pathSumMeters).multiply(ONE)
        val a = p.divide(BigInteger.valueOf(2L))
        val c = b.divide(BigInteger.valueOf(2L))
        val stands = a >= c
        val minor = if (stands) {
            sqrtFix(mulFixFloor(a, a).subtract(mulFixFloor(c, c)))
        } else ZERO
        return BistaticEllipse(
            baselineM = BigInteger.valueOf(baselineMeters),
            semiMajorM = a.divide(ONE),
            semiMinorM = minor.divide(ONE),
            stands = stands,
            forwardScatter = (p == b)
        )
    }

    data class MirrorDecision(val state: String, val sovereigntyLock: Boolean, val o333Residue: Int, val seal: String)

    fun supremeMirrorCheck(nodeId: String, tick: Long, payload: String, forged: Boolean): MirrorDecision {
        val expected = sealOf("GDIN", nodeId, tick, payload)
        val residue = floorMod(seedFromText(payload).multiply(ONE), O333).divide(ONE).toInt()
        return if (!forged) {
            MirrorDecision("CLEAN_EGRESS", false, residue, expected.take(16))
        } else {
            MirrorDecision("ISOLATION_CHAMBER", true, residue, "FORGED")
        }
    }

    // ------------------------------------------------------------------------
    // X6: CFA Dual-Inverted Cones, Pulsed Isolation, Inverse Coanda, Roly-Poly
    // ------------------------------------------------------------------------
    data class CfaFuelSpec(val name: String, val pulseEnergyKj: String, val isolationGapMs: String)

    val cfaFuels = listOf(
        CfaFuelSpec("Hydrogen (H2)", "72.0 kJ", "2.4 ms"),
        CfaFuelSpec("Ammonia (NH3)", "11.1 kJ", "30.0 ms"),
        CfaFuelSpec("Jet Fuel", "25.8 kJ", "9.9 ms")
    )

    data class CfaChamberSnapshot(
        val r0Mm: Int,
        val alphaPermille: Int,
        val heightMm: Int,
        val minAreaMm2: BigInteger,
        val minForce10BarN: BigInteger,
        val areaPositiveEverywhere: Boolean
    )

    fun evaluateCfaChamber(r0Mm: Int = 50, alphaPermille: Int = 100, heightMm: Int = 500): CfaChamberSnapshot {
        val r0 = BigInteger.valueOf(r0Mm.toLong()).multiply(ONE).divide(BigInteger.valueOf(1000L))
        val minAreaM2 = mulFixFloor(PI_SCALED, mulFixFloor(r0, r0))
        val minAreaMm2 = minAreaM2.multiply(BigInteger.valueOf(1_000_000L)).divide(ONE)
        val deltaP10Bar = BigInteger.valueOf(1_000_000L).multiply(ONE) // 10 bar in Pa
        val minForce = mulFixFloor(minAreaM2, deltaP10Bar).divide(ONE)
        return CfaChamberSnapshot(r0Mm, alphaPermille, heightMm, minAreaMm2, minForce, minAreaM2 > ZERO)
    }

    data class InverseCoandaResult(
        val stages: Int,
        val alphaDeg: Int,
        val pattern: Int, // 0=equal, 1=ascending, 2=descending
        val gapUm: Int,
        val pressureBar: Int,
        val viscosityCst: Int,
        val densityKgM3: Int,
        val honeycombPermille: Int,
        val membranePermille: Int,
        val microchannelPermille: Int,
        val inversionIndex: Int,
        val inverted: Boolean,
        val cushionRatioPermille: Int,
        val cushionUm: Int,
        val shearReductionPermille: Int,
        val sealingPermille: Int,
        val entrainmentPermille: Int,
        val stabilityPermille: Int,
        val l0ResidualPermille: Int,
        val scorePermille: Int
    )

    fun inverseCoandaEvaluate(
        stages: Int = 5,
        alphaDeg: Int = 16,
        pattern: Int = 0,
        gapUm: Int = 100,
        pressureBar: Int = 300,
        densityKgM3: Int = 1100,
        viscosityCst: Int = 55,
        honeycombPermille: Int = 1000,
        membranePermille: Int = 1000,
        microchannelPermille: Int = 0,
        radiusMm: Int = 50,
        asymmetryPermille: Int = 0
    ): InverseCoandaResult {
        val alphaClamped = alphaDeg.coerceIn(0, 30)
        val turn = stages * TAN_PERMILLE[alphaClamped]
        val geomTurn = (1000 * turn) / (turn + 420)
        val gapFactor = (1000 * gapUm) / (gapUm + 140)
        val patternAdj = when (pattern) {
            1 -> 45
            2 -> -35
            else -> 0
        }
        val radiusAdj = (50 - radiusMm) / 2
        val inversion = (geomTurn * 65) / 100 +
            (gapFactor * 25) / 100 +
            patternAdj + radiusAdj - 430 +
            honeycombPermille / 10 +
            membranePermille / 20 -
            microchannelPermille / 25 +
            (pressureBar / 4).coerceAtMost(80) -
            viscosityCst / 4

        val cushionRatio = if (inversion <= 0) {
            (40 + inversion / 10).coerceAtLeast(0)
        } else {
            180 + (620 * inversion) / (inversion + 260)
        }
        val cushionUm = (gapUm * cushionRatio) / 1000
        val viscOpt = (120 - kotlin.math.abs(viscosityCst - 55)).coerceAtLeast(0)
        val shear = ((cushionRatio * 78) / 100 + viscOpt + honeycombPermille / 12 - (pressureBar / 5).coerceAtMost(90))
            .coerceIn(0, 1000)
        val barrier = 180 + stages * 85 + (microchannelPermille * 35) / 100 +
            (membranePermille * 25) / 100 + (pressureBar / 2).coerceAtMost(180)
        val leakRaw = (gapUm.toLong() * gapUm * gapUm / (viscosityCst.coerceAtLeast(1).toLong() * 50L)).toInt()
        val sealing = (1000 * barrier) / (barrier + leakRaw / 10 + 1)
        val entrainment = (
            420 + stages * 45 + ((pressureBar * 2) / 3).coerceAtMost(220) +
                (densityKgM3 - 700) / 5 + honeycombPermille / 15 - membranePermille / 20 -
                kotlin.math.abs(alphaClamped - 16) * 18 - kotlin.math.abs(gapUm - 200) / 2
            ).coerceIn(0, 1000)
        val stability = (
            520 + (honeycombPermille * 28) / 100 + (membranePermille * 18) / 100 +
                viscosityCst.coerceAtMost(150) + gapFactor / 5 - (pressureBar * 55) / 100 -
                (alphaClamped - 20).coerceAtLeast(0) * 12 - stages * 8
            ).coerceIn(0, 1000)
        val areaMin = 1000 - stages * alphaClamped * 4 - gapUm / 5 - asymmetryPermille / 2
        val l0Residual = (when (pattern) {
            1 -> 55
            2 -> 70
            else -> 0
        }) + asymmetryPermille
        val complexity = stages * 12 + honeycombPermille / 18 + membranePermille / 22 +
            microchannelPermille / 25 + viscosityCst / 3
        val invScore = (500 + inversion).coerceIn(0, 1000)
        val score = if (areaMin <= 0) {
            -1
        } else {
            ((sealing * 300 + shear * 250 + entrainment * 200 + stability * 200 + invScore * 100) / 1050) -
                complexity / 4 - l0Residual / 2
        }
        return InverseCoandaResult(
            stages, alphaClamped, pattern, gapUm, pressureBar, viscosityCst, densityKgM3,
            honeycombPermille, membranePermille, microchannelPermille,
            inversion, inversion > 0, cushionRatio, cushionUm, shear, sealing,
            entrainment, stability, l0Residual, score
        )
    }

    data class RolyPolySample(val tick: Int, val displacementPermille: Int, val pressurePermille: Int)

    data class RolyPolySimulation(
        val outcome: String,
        val maxTiltPermille: Int,
        val overshootPermille: Int,
        val returnTicksAfterRelease: Int?,
        val pressureMin: Int,
        val pressureMax: Int,
        val fingerprintBefore: String,
        val fingerprintAfter: String,
        val samples: List<RolyPolySample>
    )

    fun simulateRolyPoly(
        coanda: InverseCoandaResult,
        amplitude: Int = 80,
        holdTicks: Int = 4,
        angleDeg: Int = 45,
        forceTicks: Int = 256,
        totalTicks: Int = 448
    ): RolyPolySimulation {
        val stiffness = (coanda.inversionIndex.coerceAtLeast(0) * 32) / 100 + coanda.cushionRatioPermille / 25
        val damping = 18 + (coanda.shearReductionPermille * 5) / 100
        val conduction = 40 + coanda.entrainmentPermille / 10
        val sealing = coanda.sealingPermille
        val fp = sha256Hex("stiff=$stiffness|damp=$damping|cond=$conduction|seal=$sealing").take(16)

        val samples = mutableListOf<RolyPolySample>()
        if (coanda.inversionIndex <= 0) {
            return RolyPolySimulation("COLLAPSE", 0, 0, null, 1000, 1000, fp, fp, emptyList())
        }

        val nearestAngle = SIN_PERMILLE.keys.minByOrNull { kotlin.math.abs(it - angleDeg) } ?: 45
        val sinA = SIN_PERMILLE.getValue(nearestAngle).toLong()
        val cosA = COS_PERMILLE.getValue(nearestAngle).toLong()

        var x = 0L
        var v = 0L
        var pRel = 1000L
        var pMin = 1000L
        var pMax = 1000L
        var maxAbsX = 0L
        var overshoot = 0L
        var settleTick: Int? = null
        var collapsed = false

        for (tick in 0 until totalTicks) {
            val lateral: Long
            val axial: Long
            if (tick < forceTicks) {
                val step = ROLY_PULSE_PATTERN[(tick / holdTicks.coerceAtLeast(1)) % ROLY_PULSE_PATTERN.size]
                val impulse = (amplitude.toLong() * step) / 9L
                lateral = (impulse * sinA) / 1000L
                axial = (impulse * cosA) / 1000L
            } else {
                lateral = 0L
                axial = 0L
            }
            val target = 1000L + (kotlin.math.abs(x) / 1000L) * sealing / 4000L
            pRel += ((target - pRel) * conduction) / 1000L + axial
            if (x * v > 0L) pRel += (kotlin.math.abs(v) / 1000L) * sealing / 3000L
            if (pRel < pMin) pMin = pRel
            if (pRel > pMax) pMax = pRel
            val pf = pRel.coerceIn(400L, 1800L)
            val stiffEff = (stiffness * pf) / 1000L
            val accel = lateral * 1000L - (stiffEff * x) / 1000L - (damping * v) / 1000L
            v += accel
            x += v
            val absX = kotlin.math.abs(x)
            if (absX > maxAbsX) maxAbsX = absX
            if (tick >= forceTicks) {
                if (absX > overshoot) overshoot = absX
                if (absX <= 5_000L && kotlin.math.abs(v) <= 3_000L) {
                    if (settleTick == null) settleTick = tick
                } else {
                    settleTick = null
                }
            }
            if (tick % 4 == 0) {
                samples.add(RolyPolySample(tick, (x / 1000L).toInt(), pRel.toInt()))
            }
            if (absX >= 1_000_000L || pRel <= 250L || pRel >= 2500L) {
                collapsed = true
                break
            }
        }
        val outcome = when {
            collapsed -> "COLLAPSE"
            settleTick != null -> "RETURNS"
            else -> "BOUNDED"
        }
        return RolyPolySimulation(
            outcome = outcome,
            maxTiltPermille = (maxAbsX / 1000L).toInt(),
            overshootPermille = (overshoot / 1000L).toInt(),
            returnTicksAfterRelease = settleTick?.let { it - forceTicks },
            pressureMin = pMin.toInt(),
            pressureMax = pMax.toInt(),
            fingerprintBefore = fp,
            fingerprintAfter = fp,
            samples = samples
        )
    }

    // ------------------------------------------------------------------------
    // X7: Endro-Scan VCZ Protocol, C.D.R. Bands A & B, O8 Multi-Channel
    // ------------------------------------------------------------------------
    const val DEFAULT_E_MAX = 250L
    const val MICRO = 1_000_000L

    fun bandA(cdrPermille: Int): String = when {
        cdrPermille < 300 -> "COHERENT"
        cdrPermille < 600 -> "DEVIATION_PRESENT"
        cdrPermille < 800 -> "DEVIATION_HIGH"
        else -> "DEVIATION_CRITICAL"
    }

    fun bandB(cdrPermille: Int): String = when {
        cdrPermille < 300 -> "SYSTEM_COHERENT"
        cdrPermille < 500 -> "EARLY_DEVIATION"
        cdrPermille < 700 -> "SIGNIFICANT_DEVIATION"
        cdrPermille < 850 -> "CRITICAL_STATE"
        else -> "SYSTEM_LIMIT"
    }

    fun cdrFromEffort(effort: Long, eMax: Long = DEFAULT_E_MAX): BigInteger {
        if (eMax <= 0L) throw LogosError("EINVAL", "eMax must be positive")
        val e = BigInteger.valueOf(effort.coerceAtLeast(0L))
        val m = BigInteger.valueOf(eMax)
        return e.multiply(ONE).divide(e.add(m))
    }

    /** O8 multi-channel combination: 1 - prod(1 - cdr_i) in exact BigInteger scale 10^18. */
    fun combineChannelsCdr(cdrs: List<BigInteger>): BigInteger {
        if (cdrs.isEmpty()) throw LogosError("EINVAL", "at least one channel C.D.R. required")
        var remaining = ONE
        for (cdr in cdrs) {
            val comp = ONE.subtract(cdr.coerceIn(ZERO, ONE))
            remaining = truncDiv(remaining.multiply(comp), ONE)
        }
        return ONE.subtract(remaining)
    }

    data class EndroSample(
        val tick: Int,
        val referenceMicro: Long,
        val observedMicro: Long,
        val deviationMicro: Long,
        val fieldRms: Long,
        val noiseSmooth: Long,
        val effort: Long,
        val cdrScaled: BigInteger,
        val cdrPermille: Int,
        val bandA: String,
        val bandB: String,
        val verdict: String
    )

    data class EndroRun(
        val channel: String,
        val samples: List<EndroSample>,
        val trend: String,
        val avgCdrPermille: Int
    )

    fun runEndroCircadian(
        channel: String = "cortisol",
        spikeHour: Int = 10,
        spikeMagnitudeMicro: Long = 6_000_000L,
        eMax: Long = DEFAULT_E_MAX
    ): EndroRun {
        val samples = mutableListOf<EndroSample>()
        var sumSq = BigInteger.ZERO
        var lastDev = 0L
        var zSmooth = 0L
        for (h in 0 until 24) {
            val ref = when (h) {
                in 6..8 -> 20_000_000L
                in 20..22 -> 5_000_000L
                else -> 10_000_000L
            }
            val baseOffset = (((h * 37) % 11) - 5) * 200_000L
            val offset = if (h == spikeHour) spikeMagnitudeMicro else baseOffset
            val obs = ref + offset
            val dev = obs - ref
            val devBi = BigInteger.valueOf(dev)
            sumSq = sumSq.add(devBi.multiply(devBi))
            val field = isqrt(sumSq.divide(BigInteger.valueOf((h + 1).toLong()))).toLong()
            val zRaw = if (h == 0) 0L else dev - lastDev
            zSmooth = (7L * zSmooth + 3L * zRaw) / 10L
            val base = kotlin.math.max(kotlin.math.abs(ref), MICRO)
            val effort = (field * 1000L) / base + (kotlin.math.abs(zSmooth) * 1000L) / base
            val cdr = cdrFromEffort(effort, eMax)
            val cdrPm = cdr.multiply(BigInteger.valueOf(1000L)).divide(ONE).toInt().coerceIn(0, 1000)
            val gap = kotlin.math.abs(dev)
            val verdictBase = kotlin.math.max(kotlin.math.abs(ref), MICRO)
            val verdict = when {
                gap * 10L < verdictBase -> "COHERENT"
                gap * 10L < verdictBase * 3L -> "DEVIATION_DETECTED"
                else -> "DEVIATION_CRITICAL"
            }
            samples.add(
                EndroSample(
                    h, ref, obs, dev, field, zSmooth, effort, cdr, cdrPm,
                    bandA(cdrPm), bandB(cdrPm), verdict
                )
            )
            lastDev = dev
        }
        val window = samples.takeLast(5)
        val delta = window.last().cdrScaled.subtract(window.first().cdrScaled)
        val rate = truncDiv(delta, BigInteger.valueOf(5L))
        val negFast = ONE.divide(BigInteger.valueOf(100L)).negate()
        val negSlow = ONE.divide(BigInteger.valueOf(1000L)).negate()
        val posSlow = ONE.divide(BigInteger.valueOf(1000L))
        val posFast = ONE.divide(BigInteger.valueOf(100L))
        val trend = when {
            rate < negFast -> "RETURNING_FAST"
            rate < negSlow -> "RETURNING"
            rate <= posSlow -> "STABLE"
            rate <= posFast -> "DEPARTING"
            else -> "DEPARTING_FAST"
        }
        val avgPm = samples.sumOf { it.cdrPermille } / samples.size
        return EndroRun(channel, samples, trend, avgPm)
    }
}

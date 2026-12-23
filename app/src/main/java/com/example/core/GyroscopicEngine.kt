package com.example.core

import com.example.core.LogosConstants.ASYM_FOURTH
import com.example.core.LogosConstants.BIG_ONE
import com.example.core.LogosConstants.DELTA_ZERO
import com.example.core.LogosConstants.FRACTAL_MAX_LEVEL
import com.example.core.LogosConstants.GENESIS_BALLAST_CAP
import com.example.core.LogosConstants.MAX_ABS
import com.example.core.LogosConstants.O11
import com.example.core.LogosConstants.O333_INT
import com.example.core.LogosConstants.O7
import com.example.core.LogosConstants.O8
import com.example.core.LogosConstants.ONE
import com.example.core.LogosConstants.PHI
import com.example.core.LogosConstants.PULSE_CYCLE
import com.example.core.LogosConstants.PULSE_FORCE_TABLE
import com.example.core.LogosConstants.RECTANGLE_BAR
import com.example.core.LogosConstants.RECTANGLE_BASE
import com.example.core.LogosConstants.RECTANGLE_LIMIT
import com.example.core.LogosConstants.SYM_FOURTH
import com.example.core.LogosConstants.ZERO
import com.example.core.LogosConstants.floorDiv
import com.example.core.LogosConstants.floorMod
import com.example.core.LogosConstants.sealOf
import java.math.BigInteger
import java.nio.charset.StandardCharsets

/**
 * Genesis X12 — Punishment of Forgetting (Logos Dual X-Giroscopic)
 * Exact integer implementation of the seven gyroscopic lines, pulse 4-6-8-9 wagons,
 * bounded O333 anchor signature, append-only SHA-256 AnchorJournal, V16 collision,
 * CG1100, Mirror 33, inverse scaling, 3 tolerance layers, StreamErrorPolicy,
 * FixedRuleRegister, reserve operators 12..333, fractal scales, ParallelShadow,
 * ZombieRectifier, RouletteCalendar, priority decay, CFA-U2 cooling, Operator 12,
 * Rectangle 7/8, capped ballast 64, Operator 13 gate, UHAL sync, anti-drone stage,
 * genomic stabilizer, and temporal eye.
 */
object GenesisOps {
    private val O333_BIG: BigInteger = BigInteger.valueOf(O333_INT.toLong())
    private val O33_BIG: BigInteger = BigInteger.valueOf(33L)
    private val O8_BIG: BigInteger = BigInteger.valueOf(8L)
    private val O31_BIG: BigInteger = BigInteger.valueOf(31L)
    private val O7_BIG: BigInteger = BigInteger.valueOf(7L)
    private val O11_BIG: BigInteger = BigInteger.valueOf(11L)

    fun o333Signature(previous: Int, value: BigInteger): Int {
        if (previous !in 0 until O333_INT) {
            throw LogosError("EINVAL", "previous O333 signature outside 0..332")
        }
        val prev = BigInteger.valueOf(previous.toLong())
        val valMod = floorMod(value, O333_BIG)
        val next = floorMod(
            prev.multiply(O31_BIG).add(valMod.multiply(O7_BIG)).add(O11_BIG),
            O333_BIG
        )
        return next.toInt()
    }

    data class AnchorRecord(
        val index: Int,
        var value: BigInteger,
        var tick: Long,
        var source: String,
        var pinned: Boolean,
        var signature: Int,
        var prev: String,
        var seal: String
    )

    data class VerificationResult(
        val valid: Boolean,
        val message: String,
        val failingIndex: Int? = null
    )

    class AnchorJournal {
        val records = mutableListOf<AnchorRecord>()
        var signature: Int = floorMod(DELTA_ZERO, O333_BIG).toInt()
            private set

        fun append(
            value: BigInteger,
            tick: Long,
            source: String = "pulse9",
            pinned: Boolean = false
        ): AnchorRecord {
            if (tick < 0L) throw LogosError("EINVAL", "tick must be non-negative")
            if (source.isEmpty()) throw LogosError("EINVAL", "source required")
            if (records.isNotEmpty() && tick < records.last().tick) {
                throw LogosError("EINVAL", "tick must not move backwards")
            }
            val prev = if (records.isNotEmpty()) records.last().seal else "GENESIS"
            signature = o333Signature(signature, value)
            val index = records.size
            val seal = sealOf(prev, index, value, tick, source, pinned, signature)
            val rec = AnchorRecord(index, value, tick, source, pinned, signature, prev, seal)
            records.add(rec)
            return rec.copy()
        }

        fun verifyChainDetailed(): VerificationResult {
            var prev = "GENESIS"
            var sig = floorMod(DELTA_ZERO, O333_BIG).toInt()
            var lastTick: Long? = null
            for (i in records.indices) {
                val r = records[i]
                if (lastTick != null && r.tick < lastTick) {
                    return VerificationResult(false, "journal tick moved backwards at record $i", i)
                }
                lastTick = r.tick
                sig = o333Signature(sig, r.value)
                if (r.signature != sig) {
                    return VerificationResult(false, "O333 signature mismatch at record $i", i)
                }
                val expected = sealOf(prev, i, r.value, r.tick, r.source, r.pinned, sig)
                if (r.index != i || r.prev != prev || r.seal != expected) {
                    return VerificationResult(false, "journal chain broken at record $i", i)
                }
                prev = r.seal
            }
            if (signature != sig) {
                return VerificationResult(false, "working O333 signature drifted from journal tip")
            }
            return VerificationResult(true, "Chain sealed & intact (${records.size} records)")
        }

        fun verifyChain(): Boolean = verifyChainDetailed().valid

        fun driftWorkingSignature() {
            signature = (signature + 1) % O333_INT
        }

        fun restoreWorkingSignature() {
            var sig = floorMod(DELTA_ZERO, O333_BIG).toInt()
            for (r in records) {
                sig = o333Signature(sig, r.value)
            }
            signature = sig
        }
    }

    data class SevenLinesResult(
        val pulse: Int,
        val mass: BigInteger,
        val clockwise: BigInteger,
        val counter: BigInteger,
        val eye: BigInteger,
        val brake: BigInteger,
        val residual: BigInteger,
        val forceSinePermille: Int,
        val forceCosinePermille: Int,
        val forceDifferencePermille: Int,
        val engraved: Boolean
    )

    fun sevenLines(values: List<Int>, pulse: Int): SevenLinesResult {
        if (values.isEmpty()) throw LogosError("EINVAL", "values must not be empty")
        if (pulse !in PULSE_CYCLE) throw LogosError("EINVAL", "pulse outside 4-6-8-9")
        val mass = values.fold(ZERO) { acc, v -> acc.add(BigInteger.valueOf(v.toLong())) }
        val clockwise = mass.multiply(O11)
        val counter = mass.multiply(O7)
        val eye = clockwise.subtract(counter)
        val brake = eye.negate()
        val (sinePm, cosinePm) = PULSE_FORCE_TABLE.getValue(pulse)
        return SevenLinesResult(
            pulse = pulse,
            mass = mass,
            clockwise = clockwise,
            counter = counter,
            eye = eye,
            brake = brake,
            residual = eye.add(brake),
            forceSinePermille = sinePm,
            forceCosinePermille = cosinePm,
            forceDifferencePermille = sinePm - cosinePm,
            engraved = (pulse == 9)
        )
    }

    data class PulseWagon(
        val step: Int,
        val pulse: Int,
        val pixels: List<String>,
        val values: List<Int>,
        val complete: Boolean
    )

    fun pulseWagons(text: String): List<PulseWagon> {
        val raw = text.toByteArray(StandardCharsets.UTF_8)
        if (raw.isEmpty()) throw LogosError("EINVAL", "data must not be empty")
        val wagons = mutableListOf<PulseWagon>()
        var idx = 0
        var step = 0
        while (idx < raw.size) {
            val pulse = PULSE_CYCLE[step % 4]
            val end = (idx + pulse).coerceAtMost(raw.size)
            val chunk = (idx until end).map { raw[it].toInt() and 0xFF }
            wagons.add(
                PulseWagon(
                    step = step,
                    pulse = pulse,
                    pixels = chunk.map { "(($it))" },
                    values = chunk,
                    complete = (chunk.size == pulse)
                )
            )
            idx += pulse
            step += 1
        }
        return wagons
    }

    data class V16Result(
        val asym: Int,
        val sym: Int,
        val force: Int,
        val mapped: Int
    )

    fun v16Collision(value: BigInteger): V16Result {
        val force = ASYM_FOURTH - SYM_FOURTH // 4641
        val mapped = floorMod(value.multiply(BigInteger.valueOf(force.toLong())), O333_BIG).toInt()
        return V16Result(ASYM_FOURTH, SYM_FOURTH, force, mapped)
    }

    data class Cg1100Result(
        val expanded: BigInteger,
        val fixedPoint: Int,
        val anchored: Int,
        val finitePowerMod8: Int,
        val verdict: String
    )

    fun cg1100(value: BigInteger): Cg1100Result {
        val base = value.abs().add(BigInteger.valueOf(1100L))
        val expanded = base.multiply(base)
        val anchored = floorMod(expanded, O8_BIG).toInt()
        val finitePower = BigInteger.valueOf(1100L).pow(5)
        val mod8 = floorMod(finitePower, O8_BIG).toInt()
        return Cg1100Result(expanded, 8, anchored, mod8, "FINITE_QUANTITY_ANCHORED_IN_PIXEL")
    }

    data class Mirror33Result(
        val residue: Int,
        val mirror: Int,
        val pairSum: Int,
        val multipleOf33: Boolean
    )

    fun mirror33(value: BigInteger): Mirror33Result {
        val residue = floorMod(value, O33_BIG).toInt()
        val mirror = floorMod(value.negate(), O33_BIG).toInt()
        return Mirror33Result(residue, mirror, residue + mirror, residue == 0)
    }

    fun regeneration(g: BigInteger, t: Long, d: BigInteger): BigInteger =
        g.add(TWO_BI.multiply(BigInteger.valueOf(t)).multiply(d))

    private val TWO_BI = BigInteger.valueOf(2L)

    fun hexagonalRespiration(tick: Long): Int = ((tick % 6L) + 1L).toInt()

    data class AxialChamberResult(val level: Int, val collapsed: BigInteger)

    fun axialChamber(value: BigInteger): AxialChamberResult {
        val nine = BigInteger.valueOf(9L)
        val level = floorMod(value.abs(), nine).toInt() + 1
        val collapsed = if (value.signum() >= 0) value.divide(nine) else value.negate().divide(nine).negate()
        return AxialChamberResult(level, collapsed)
    }

    fun makeFrame(value: BigInteger): String = "[Pstart]$value[Pend]"

    fun externalSealFor(value: BigInteger): String = sealOf("external", makeFrame(value))

    fun pathA(value: BigInteger): Boolean =
        value.abs().multiply(BigInteger.valueOf(1000L)) <= BigInteger.valueOf(8000L).multiply(ONE)

    fun pathB(value: BigInteger, frame: String, externalSeal: String): Boolean {
        if (frame != makeFrame(value)) throw LogosError("EFORGEDSEAL", "frame does not carry the value")
        if (externalSeal != sealOf("external", frame)) throw LogosError("EFORGEDSEAL", "EFORGEDSEAL")
        return value.abs() <= O8
    }

    data class DualVerdictResult(
        val pathA: Boolean,
        val pathB: Boolean,
        val forgedSeal: Boolean,
        val admitted: Boolean
    )

    fun dualVerdict(value: BigInteger, frame: String, externalSeal: String): DualVerdictResult {
        val a = pathA(value)
        var forged = false
        val b = try {
            pathB(value, frame, externalSeal)
        } catch (_: LogosError) {
            forged = true
            false
        }
        return DualVerdictResult(a, b, forged, a && b && !forged)
    }

    data class ToleranceResult(val layer: Int, val action: String)

    fun toleranceLayer(deviationPermille: Int, consecutiveFailures: Int): ToleranceResult = when {
        deviationPermille <= 10 -> ToleranceResult(1, "process")
        deviationPermille <= 100 && consecutiveFailures < 3 -> ToleranceResult(2, "process_with_warning")
        else -> ToleranceResult(3, "EPERM")
    }

    data class StreamPolicyResult(
        val layer: Int,
        val action: String,
        val consecutiveFailures: Int,
        val attackDetected: Boolean
    )

    class StreamErrorPolicy {
        var consecutiveFailures: Int = 0
            private set

        fun evaluate(deviationPermille: Int): StreamPolicyResult {
            val res = toleranceLayer(deviationPermille, consecutiveFailures)
            consecutiveFailures = if (res.action == "EPERM") consecutiveFailures + 1 else 0
            return StreamPolicyResult(res.layer, res.action, consecutiveFailures, consecutiveFailures >= 5)
        }
    }

    data class FractalScaleResult(val level: Int, val base: BigInteger, val squared: BigInteger, val kind: String)

    fun fractalScale(level: Int): FractalScaleResult {
        if (level !in 0..FRACTAL_MAX_LEVEL) throw LogosError("EINVAL", "fractal level outside 0..$FRACTAL_MAX_LEVEL")
        val base = O333_BIG.pow(level + 1)
        return FractalScaleResult(level, base, base.multiply(base), if (level % 2 == 0) "symmetric" else "asymmetric")
    }

    data class ReserveOperatorResult(val operator: Int, val workingDeck: String, val parity: String)

    fun reserveOperator(n: Int): ReserveOperatorResult {
        if (n !in 12..333) throw LogosError("EINVAL", "operator outside 12..333")
        return ReserveOperatorResult(n, "deck-$n", if (n % 2 == 0) "symmetric" else "asymmetric")
    }

    fun inverseScalingResidual(chaos: BigInteger): BigInteger {
        if (chaos.signum() < 0) throw LogosError("EINVAL", "chaos energy must be non-negative")
        return floorDiv(
            BigInteger.valueOf((ASYM_FOURTH - SYM_FOURTH).toLong()).multiply(ONE),
            O333_BIG.add(chaos)
        )
    }

    data class SovereigntyResult(val residual: BigInteger, val atUnitZero: Boolean, val verdict: String)

    fun sovereigntyGate(residual: BigInteger): SovereigntyResult =
        SovereigntyResult(residual, residual == ZERO, if (residual == ZERO) "L_ZERO" else "EPERM")

    data class StabilityResult(
        val reduced: BigInteger,
        val steps: Int,
        val stable: Boolean,
        val stabilityPermille: Int,
        val verdict: String
    )

    fun stabilityReduction(signalInput: BigInteger): StabilityResult {
        var signal = signalInput
        var steps = 0
        while (signal > O7) {
            signal = floorDiv(signal.multiply(ONE), PHI)
            steps += 1
            if (steps > 1000) break
        }
        val lower = O11.divide(TWO_BI)
        val stable = signal >= lower && signal <= O7
        val permille = floorDiv(signal.multiply(BigInteger.valueOf(1000L)), O7).toInt().coerceIn(0, 1000)
        return StabilityResult(signal, steps, stable, permille, if (stable) "STABLE" else "ENTROPY_DETECTED")
    }

    data class Operator12Result(val square: Int, val cube: Int, val passes: Boolean)

    fun operator12(coherenceNum: Long, coherenceDen: Long): Operator12Result {
        if (coherenceDen <= 0L) throw LogosError("EDIVZERO", "denominator must be positive")
        return Operator12Result(144, 1728, coherenceNum * 10L >= 9L * coherenceDen)
    }

    data class RectangleResult(val imbalance: Long, val contained: Boolean)

    fun rectangle(baseLoad: Long, barLoad: Long): RectangleResult {
        val imbalance = kotlin.math.abs(baseLoad * RECTANGLE_BAR - barLoad * RECTANGLE_BASE)
        return RectangleResult(imbalance, imbalance <= RECTANGLE_LIMIT * 10L)
    }

    data class BallastResult(val ballast: Int, val capped: Boolean)

    fun cappedBallast(load: Int, cap: Int = GENESIS_BALLAST_CAP): BallastResult {
        if (load < 0) throw LogosError("EINVAL", "ballast load must be non-negative")
        return BallastResult(load.coerceAtMost(cap), load > cap)
    }

    data class Operator13Result(val admitted: Boolean, val failed: List<String>, val conditions: Map<String, Boolean>)

    fun operator13(conditions: Map<String, Boolean>): Operator13Result {
        val names = listOf(
            "origin_anchored",
            "dual_paths_agree",
            "rectangle_contained",
            "ballast_within_cap",
            "journal_sealed",
            "pulse_closed"
        )
        val failed = names.filter { conditions[it] != true }
        return Operator13Result(failed.isEmpty(), failed, names.associateWith { conditions[it] == true })
    }

    fun priorityDecay(priority: Long, ticks: Int, halfLifeTicks: Int = 24): Long {
        if (halfLifeTicks <= 0) throw LogosError("EINVAL", "half-life must be positive")
        val shifts = (ticks / halfLifeTicks).coerceAtMost(62)
        return priority ushr shifts
    }

    fun coolingVolumePermille(diameter: Long, length: Long): Long =
        (diameter * diameter * length * 1000L) / 4L

    data class AntiDroneResult(
        val scanAsymmetry: Int,
        val vortexCapture: Int,
        val harmonicInjection: Int,
        val captured: Boolean
    )

    fun antiDroneStage(values: List<Int>, pulse: Int): AntiDroneResult {
        val evenSum = values.filterIndexed { i, _ -> i % 2 == 0 }.sum()
        val oddSum = values.filterIndexed { i, _ -> i % 2 == 1 }.sum()
        val scan = kotlin.math.abs(evenSum - oddSum)
        val vortex = (scan * 11) % O333_INT
        val injection = (vortex * pulse) % O333_INT
        return AntiDroneResult(scan, vortex, injection, scan > 0)
    }

    data class GenomicStabilizerResult(
        val nucleus: Int,
        val blood: Int,
        val resonator: Int,
        val shield: BallastResult
    )

    fun genomicStabilizer(values: List<Int>): GenomicStabilizerResult {
        val mass = values.sum()
        val absMass = values.sumOf { kotlin.math.abs(it) }
        val evenSum = values.filterIndexed { i, _ -> i % 2 == 0 }.sum()
        val oddSum = values.filterIndexed { i, _ -> i % 2 == 1 }.sum()
        val dev = kotlin.math.abs(evenSum - oddSum)
        return GenomicStabilizerResult(
            nucleus = Math.floorMod(mass, O333_INT),
            blood = Math.floorMod(absMass, O333_INT),
            resonator = Math.floorMod(mass * 11, O333_INT),
            shield = cappedBallast(dev)
        )
    }

    data class TemporalEyeResult(val sector: Int, val phase: Int, val eyeOpen: Boolean)

    fun temporalEye(tick: Long, pulse: Int): TemporalEyeResult =
        TemporalEyeResult(hexagonalRespiration(tick), (tick % 9L).toInt() + 1, pulse == 9)

    data class StageSnapshot(
        val tick: Long,
        val wagon: PulseWagon,
        val sevenLines: SevenLinesResult,
        val sector: Int,
        val shadowState: Int,
        val v16: V16Result,
        val cg1100: Cg1100Result,
        val mirror33: Mirror33Result,
        val regeneration: BigInteger,
        val axialChamber: AxialChamberResult,
        val inverseScalingResidual: BigInteger,
        val sovereignty: SovereigntyResult,
        val stability: StabilityResult,
        val streamPolicy: StreamPolicyResult,
        val priority: Long,
        val coolingPermille: Long,
        val operator12: Operator12Result,
        val reserveOperator: ReserveOperatorResult,
        val fractalScale: FractalScaleResult,
        val antiDrone: AntiDroneResult,
        val genomic: GenomicStabilizerResult,
        val temporalEye: TemporalEyeResult,
        val zombieRectified: Boolean
    )

    data class CycleResult(
        val input: String,
        val wagons: List<PulseWagon>,
        val stages: List<StageSnapshot>,
        val verdict: DualVerdictResult,
        val rectangle: RectangleResult,
        val baseLoad: Long,
        val barLoad: Long,
        val ballast: BallastResult,
        val gate: Operator13Result,
        val signature: Int,
        val shadowState: Int,
        val journalRecords: Int,
        val journalTipSeal: String,
        val zombieStrikes: Int,
        val admitted: Boolean
    )

    class ParallelShadow {
        var state: Int = 0
            private set

        fun observe(value: BigInteger): Int {
            state = o333Signature(state, value)
            return state
        }
    }

    class ZombieRectifier {
        var strikes: Int = 0
            private set
        private val spentFor = mutableSetOf<String>()

        fun rectify(anomalyId: String, eye: BigInteger): Pair<Boolean, BigInteger> {
            if (anomalyId in spentFor) return false to ZERO
            spentFor.add(anomalyId)
            strikes += 1
            return true to eye.negate()
        }
    }

    class GyroscopicEngine {
        val journal = AnchorJournal()
        val shadow = ParallelShadow()
        val zombie = ZombieRectifier()
        val policy = StreamErrorPolicy()
        var tick: Long = 0L
            private set

        fun run(
            data: String,
            externalValue: BigInteger? = null,
            forgedSeal: Boolean = false,
            ballastLoad: Int = 0
        ): CycleResult {
            val wagons = pulseWagons(data)
            val stages = mutableListOf<StageSnapshot>()
            val engravedMasses = mutableListOf<BigInteger>()
            var baseSum = 0L
            var barSum = 0L

            for (w in wagons) {
                val t = tick
                val sl = sevenLines(w.values, w.pulse)
                val sector = hexagonalRespiration(t)
                val sh = shadow.observe(sl.mass)
                val v16 = v16Collision(sl.mass)
                val cg = cg1100(sl.mass.abs())
                val m33 = mirror33(sl.mass)
                val reg = regeneration(sl.mass, t, BigInteger.valueOf(sector.toLong()))
                val ac = axialChamber(sl.mass)
                val isr = inverseScalingResidual(sl.eye.abs())
                val sov = sovereigntyGate(sl.residual)
                val stab = stabilityReduction(floorDiv(sl.eye.abs().multiply(ONE), BigInteger.valueOf(1024L)))
                val devPm = kotlin.math.abs(sl.forceDifferencePermille) / 10
                val sp = policy.evaluate(devPm)
                val zRect = if (sl.eye != ZERO) zombie.rectify("eye-$t", sl.eye).first else false
                if (sl.engraved) {
                    journal.append(sl.mass, t, source = "pulse9", pinned = true)
                    engravedMasses.add(sl.mass)
                }
                val pri = priorityDecay(1024L, t.toInt())
                val cool = coolingVolumePermille((ac.level + 3).toLong(), w.pulse.toLong())
                val op12 = operator12(if (sl.residual == ZERO) 9L else 0L, 10L)
                val rop = reserveOperator(12 + (t % 322L).toInt())
                val fsc = fractalScale(sector - 1)
                val ad = antiDroneStage(w.values, w.pulse)
                val gs = genomicStabilizer(w.values)
                val te = temporalEye(t, w.pulse)

                if (w.pulse == 4 || w.pulse == 8) baseSum += sl.mass.toLong()
                else barSum += sl.mass.toLong()

                stages.add(
                    StageSnapshot(
                        t, w, sl, sector, sh, v16, cg, m33, reg, ac, isr, sov, stab, sp,
                        pri, cool, op12, rop, fsc, ad, gs, te, zRect
                    )
                )
                tick += 1L
            }

            val lastMass = stages.last().sevenLines.mass
            val value = externalValue ?: floorDiv(lastMass.multiply(ONE), BigInteger.valueOf(1000L))
            val frame = makeFrame(value)
            val seal = if (forgedSeal) "0".repeat(64) else externalSealFor(value)
            val verdict = dualVerdict(value, frame, seal)

            val total = baseSum + barSum
            val baseLoad = if (total > 0L) (baseSum * RECTANGLE_BASE) / total else 0L
            val barLoad = if (total > 0L) (barSum * RECTANGLE_BAR) / total else 0L
            val rect = rectangle(baseLoad, barLoad)
            val ballast = cappedBallast(ballastLoad)

            var anchor = floorMod(DELTA_ZERO, O333_BIG).toInt()
            for (m in engravedMasses) anchor = o333Signature(anchor, m)
            val rawEyeSum = wagons.fold(ZERO) { acc, w ->
                val wm = w.values.fold(ZERO) { a, b -> a.add(BigInteger.valueOf(b.toLong())) }
                acc.add(wm.multiply(O11.subtract(O7)))
            }
            val stageEyeSum = stages.fold(ZERO) { acc, s -> acc.add(s.sevenLines.eye) }
            val lastWagon = stages.last().wagon

            val conditions = linkedMapOf(
                "origin_anchored" to (anchor == journal.signature && rawEyeSum == stageEyeSum),
                "dual_paths_agree" to verdict.admitted,
                "rectangle_contained" to rect.contained,
                "ballast_within_cap" to !ballast.capped,
                "journal_sealed" to journal.verifyChain(),
                "pulse_closed" to (lastWagon.pulse == 9 && lastWagon.complete)
            )
            val gate = operator13(conditions)
            val tipSeal = journal.records.lastOrNull()?.seal ?: "GENESIS"
            return CycleResult(
                input = data,
                wagons = wagons,
                stages = stages,
                verdict = verdict,
                rectangle = rect,
                baseLoad = baseLoad,
                barLoad = barLoad,
                ballast = ballast,
                gate = gate,
                signature = journal.signature,
                shadowState = shadow.state,
                journalRecords = journal.records.size,
                journalTipSeal = tipSeal,
                zombieStrikes = zombie.strikes,
                admitted = gate.admitted
            )
        }
    }

    /** Ensure input respects MAX_ABS guard if called directly. */
    fun checkAbsEnvelope(value: BigInteger) {
        if (value.abs() > MAX_ABS) throw LogosError("EINVAL", "value above declared MAX_ABS envelope")
    }
}

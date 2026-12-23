package com.example.core

import com.example.core.LogosConstants.CYBER_BALLAST_CAP
import com.example.core.LogosConstants.DELTA_ZERO
import com.example.core.LogosConstants.O11
import com.example.core.LogosConstants.O33
import com.example.core.LogosConstants.O333
import com.example.core.LogosConstants.O7
import com.example.core.LogosConstants.O8
import com.example.core.LogosConstants.ONE
import com.example.core.LogosConstants.PHI
import com.example.core.LogosConstants.RADICAL_0_SHIELD
import com.example.core.LogosConstants.SHIELD_BALLAST_CAP
import com.example.core.LogosConstants.SHIELD_BALLAST_UNIT
import com.example.core.LogosConstants.TWO
import com.example.core.LogosConstants.ZERO
import com.example.core.LogosConstants.canon
import com.example.core.LogosConstants.constantTimeEquals
import com.example.core.LogosConstants.hexToBytes
import com.example.core.LogosConstants.hmacSha256Bytes
import com.example.core.LogosConstants.hmacSha256Hex
import com.example.core.LogosConstants.mulFixTrunc
import com.example.core.LogosConstants.sha256Bytes
import com.example.core.LogosConstants.sha256Hex
import com.example.core.LogosConstants.toHex
import com.example.core.LogosConstants.truncDiv
import java.math.BigInteger
import java.nio.charset.StandardCharsets

/**
 * - X2 SDHM Hierarchical Memory (Roulette / Calendar / Quarantine, /1 locking, 999/1000 decay, Adherent Clipboard)
 * - Dual-Path Deterministic Kernel (Path A distance vs Path B cross-multiplied envelope + seal)
 * - X4 Logos Shield (Impact Converter, halving ballast flood defense, Sovereignty Lock)
 * - X8 V16-CYBER / V17-INDUSTRIAL / V18-UNIFIED (Domain-separated HMAC-SHA256, KEYPWD-<64 hex>, C1-C6 gate)
 */
object MemoryAndSecurityEngines {

    // ------------------------------------------------------------------------
    // X2: SDHM Hierarchical Memory & Adherent Clipboard
    // ------------------------------------------------------------------------
    data class SdhmPacket(
        val id: String,
        val address: String,
        val payload: String,
        val priorityScaled: BigInteger,
        val locked: Boolean,
        var zone: String, // ROULETTE, CALENDAR, QUARANTINE
        val tick: Long,
        val seal: String
    )

    class SdhmMemory(
        val capacity: Int = 6,
        val thresholdScaled: BigInteger = BigInteger.valueOf(25L).multiply(ONE).divide(BigInteger.TEN) // 2.5 * ONE
    ) {
        val roulette = linkedMapOf<String, SdhmPacket>()
        val calendar = linkedMapOf<String, SdhmPacket>()
        val quarantine = linkedMapOf<String, SdhmPacket>()
        val ledger = mutableListOf<SdhmPacket>()
        var tick: Long = 0L
            private set

        fun ingest(id: String, address: String, payload: String, priorityTenths: Int): SdhmPacket {
            if (ledger.any { it.id == id }) throw LogosError("EINVAL", "duplicate packet id: $id")
            val locked = address.endsWith("/1")
            val priority = BigInteger.valueOf(priorityTenths.toLong()).multiply(ONE).divide(BigInteger.TEN)
            val prev = ledger.lastOrNull()?.seal ?: "SDHM_GENESIS"
            tick += 1L
            val seal = sha256Hex(canon(prev, id, address, payload, priority, locked, tick))
            val zone = if (locked || priority >= thresholdScaled) "ROULETTE" else "CALENDAR"
            val pkt = SdhmPacket(id, address, payload, priority, locked, zone, tick, seal)
            ledger.add(pkt)
            if (zone == "ROULETTE") {
                if (roulette.size >= capacity) {
                    val weakest = roulette.values.filter { !it.locked }.minByOrNull { it.priorityScaled }
                    if (weakest != null) {
                        roulette.remove(weakest.id)
                        weakest.zone = "CALENDAR"
                        calendar[weakest.id] = weakest
                    } else {
                        pkt.zone = "CALENDAR"
                        calendar[id] = pkt
                        return pkt
                    }
                }
                roulette[id] = pkt
            } else {
                calendar[id] = pkt
            }
            return pkt
        }

        fun applyDecayPass() {
            val k999 = BigInteger.valueOf(999L)
            val k1000 = BigInteger.valueOf(1000L)
            val demote = mutableListOf<SdhmPacket>()
            for (pkt in roulette.values) {
                if (!pkt.locked) {
                    val decayed = pkt.priorityScaled.multiply(k999).divide(k1000)
                    val updated = pkt.copy(priorityScaled = decayed)
                    roulette[pkt.id] = updated
                    if (decayed < thresholdScaled) demote.add(updated)
                }
            }
            for (d in demote) {
                roulette.remove(d.id)
                d.zone = "CALENDAR"
                calendar[d.id] = d
            }
        }

        fun quarantinePacket(id: String): Boolean {
            val pkt = roulette.remove(id) ?: calendar.remove(id) ?: return false
            pkt.zone = "QUARANTINE"
            quarantine[id] = pkt
            return true
        }

        fun revive(id: String): String {
            val pkt = calendar[id] ?: return "Packet not in Calendar"
            if (roulette.size >= capacity) return "ECAPACITY: Roulette full (${roulette.size}/$capacity)"
            calendar.remove(id)
            pkt.zone = "ROULETTE"
            roulette[id] = pkt
            return "Revived $id into Roulette"
        }

        fun contextualSearch(prefix: String, keyword: String): List<SdhmPacket> = ledger.filter { p ->
            (prefix.isEmpty() || p.address.startsWith(prefix)) &&
                (keyword.isEmpty() || p.payload.contains(keyword, ignoreCase = true) ||
                    p.id.contains(keyword, ignoreCase = true))
        }
    }

    data class CoherentCaseResult(
        val keywords: List<String>,
        val framedText: String,
        val seal: String,
        val validMarkers: Boolean
    )

    fun buildAdherentClipboard(rawText: String, keywords: String): CoherentCaseResult {
        val kwList = keywords.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val framed = "[Pstart]${kwList.joinToString(",")}|$rawText[Pend]"
        val valid = framed.startsWith("[Pstart]") && framed.endsWith("[Pend]")
        return CoherentCaseResult(kwList, framed, sha256Hex(framed), valid)
    }

    fun cfau2CoolingVolumeMm3(diameterMm: Long = 150L, lengthMm: Long = 175L): Long {
        // V = pi * (D/2)^2 * Lb using scaled PI / 10^18
        val dSqLb = BigInteger.valueOf(diameterMm * diameterMm * lengthMm)
        return LogosConstants.PI_SCALED.multiply(dSqLb)
            .divide(BigInteger.valueOf(4L).multiply(ONE)).toLong()
    }

    // ------------------------------------------------------------------------
    // Dual-Path Deterministic Kernel (warn=5/100, block=25/100)
    // ------------------------------------------------------------------------
    data class KernelVerdict(
        val packetId: String,
        val value: BigInteger,
        val target: BigInteger,
        val pathA: Boolean,
        val pathB: Boolean,
        val withinWarn: Boolean,
        val deviationPpm: Long?,
        val zone: String,
        val disposition: String,
        val seal: String
    )

    fun evaluateDualKernel(
        packetId: String,
        address: String,
        payload: String,
        valueWhole: Long,
        targetWhole: Long,
        forgedSeal: Boolean = false
    ): KernelVerdict {
        val value = BigInteger.valueOf(valueWhole).multiply(ONE)
        val target = BigInteger.valueOf(targetWhole).multiply(ONE)
        val warnNum = BigInteger.valueOf(5L)
        val blockNum = BigInteger.valueOf(25L)
        val den = BigInteger.valueOf(100L)

        // Path A: integer subtraction distance invariant
        val pathA = value > ZERO && target > ZERO &&
            value.subtract(target).abs().multiply(den) <= target.multiply(blockNum)

        // Path B: cross-multiplied ratio envelope + SHA-256 seal (no subtraction/division)
        val lower = den.subtract(blockNum).multiply(target)
        val upper = den.add(blockNum).multiply(target)
        val inEnvelope = value > ZERO && target > ZERO &&
            lower <= den.multiply(value) && den.multiply(value) <= upper
        val expectedSeal = sha256Hex("<PSTART>|$packetId|$address|$payload|$value|$target|<PEND>")
        val presentedSeal = if (forgedSeal) "f".repeat(64) else expectedSeal
        val pathB = inEnvelope && (presentedSeal == expectedSeal)

        val withinWarn = value > ZERO && target > ZERO &&
            value.subtract(target).abs().multiply(den) <= target.multiply(warnNum)
        val ppm = if (target > ZERO) {
            value.subtract(target).abs().multiply(BigInteger.valueOf(1_000_000L)).divide(target).toLong()
        } else null

        val (zone, disp) = when {
            !(pathA && pathB) -> "QUARANTINE" to if (pathA && !pathB) "FORGED_SEAL_QUARANTINED" else "OUT_OF_ENVELOPE"
            withinWarn -> "ROULETTE" to "ACCEPTED"
            else -> "CALENDAR" to "WARNING_ACCEPTED"
        }
        return KernelVerdict(packetId, value, target, pathA, pathB, withinWarn, ppm, zone, disp, expectedSeal)
    }

    // ------------------------------------------------------------------------
    // X4: Logos Shield — The Impact Converter
    // ------------------------------------------------------------------------
    data class ShieldConversion(
        val impact: BigInteger,
        val fixedO7: BigInteger,
        val dispersedO11: BigInteger,
        val integratedO8: BigInteger,
        val mirroredO33: BigInteger,
        val coherencePathA: BigInteger,
        val coherencePathB: BigInteger
    )

    data class ShieldSubmitResult(
        val status: String,
        val reason: String,
        val converted: Boolean,
        val coherence: BigInteger?,
        val pathA: BigInteger?,
        val pathB: BigInteger?,
        val countForDigest: Int,
        val ballastGain: BigInteger,
        val totalBallast: BigInteger,
        val quandtAdjusted: BigInteger?,
        val ledgerRecords: Int
    )

    data class ShieldSovereigntyState(
        val locked: Boolean,
        val ballast: BigInteger,
        val distinctDigests: Int,
        val quarantinedKinds: Int,
        val totalSubmitted: Int,
        val ledgerRecords: Int,
        val ledgerAnchor: String,
        val checks: Map<String, Boolean>
    )

    class LogosShield(val capacity: Int = 256) {
        private data class DigestEntry(var count: Int = 0, var ballast: BigInteger = ZERO, var firstTick: Long = 0L, var lastTick: Long = 0L)
        data class ShieldLedgerEntry(val seq: Int, val status: String, val value: BigInteger, val detail: String, val prevHash: String, val hash: String)

        private val registry = linkedMapOf<String, DigestEntry>()
        private val quarantine = linkedMapOf<String, Int>()
        val ledger = mutableListOf<ShieldLedgerEntry>()
        var ballast: BigInteger = ZERO
            private set
        var totalSubmitted: Int = 0
            private set
        private var lastTick: Long = -1L
        var ledgerAnchor: String = "0".repeat(64)
            private set

        private fun engrave(status: String, value: BigInteger, detail: String) {
            val seq = ledger.size + 1
            val canonical = "[Pstart]|$seq|$status|$value|$detail|$ledgerAnchor|[Pend]"
            val hash = sha256Hex(canonical)
            ledger.add(ShieldLedgerEntry(seq, status, value, detail, ledgerAnchor, hash))
            ledgerAnchor = hash
        }

        fun verifyLedger(): Boolean {
            var prev = "0".repeat(64)
            for ((idx, e) in ledger.withIndex()) {
                if (e.seq != idx + 1 || e.prevHash != prev) return false
                val expect = sha256Hex("[Pstart]|${e.seq}|${e.status}|${e.value}|${e.detail}|$prev|[Pend]")
                if (e.hash != expect) return false
                prev = e.hash
            }
            return prev == ledgerAnchor
        }

        private fun rawFromPayload(payload: ByteArray): BigInteger {
            val hash = sha256Bytes(payload)
            var out = ZERO
            for (i in 0 until 8) {
                out = out.shiftLeft(8).add(BigInteger.valueOf((hash[i].toInt() and 0xFF).toLong()))
            }
            return out
        }

        fun computeConversion(payload: ByteArray): ShieldConversion {
            val raw = rawFromPayload(payload)
            val impact = raw.mod(O7)
            val fixed = mulFixTrunc(impact, O7)
            val dispersed = truncDiv(fixed, O11)
            val integrated = dispersed.mod(O8)
            val mirrored = O33.subtract(integrated)
            val pathA = mulFixTrunc(mirrored, PHI).mod(O333)

            // Independent Path B: split PHI into high/low 10^9 halves
            val impactB = raw.subtract(raw.divide(O7).multiply(O7))
            val fixedB = impactB.multiply(BigInteger.valueOf(7L))
            val dispersedB = fixedB.multiply(ONE).divide(O11)
            val integratedB = dispersedB.subtract(dispersedB.divide(O8).multiply(O8))
            val mirroredB = O33.subtract(integratedB)
            val ten9 = BigInteger.valueOf(1_000_000_000L)
            val hi = PHI.divide(ten9)
            val lo = PHI.remainder(ten9)
            val prod = mirroredB.multiply(hi).multiply(ten9).add(mirroredB.multiply(lo)).divide(ONE)
            val pathB = prod.subtract(prod.divide(O333).multiply(O333))
            return ShieldConversion(impact, fixed, dispersed, integrated, mirrored, pathA, pathB)
        }

        fun computeSeal(payload: ByteArray, coherence: BigInteger): String {
            val payloadHex = sha256Hex(payload)
            return sha256Hex("[Pstart]|$payloadHex|$coherence|[Pend]")
        }

        fun makeFrame(payload: ByteArray, coherenceOverride: BigInteger? = null): String {
            val coh = coherenceOverride ?: computeConversion(payload).coherencePathA
            val seal = computeSeal(payload, coh)
            return "[Pstart]|${payload.toHex()}|$coh|$seal|[Pend]"
        }

        fun ballastGain(repeatIndex: Int): BigInteger {
            val shift = (repeatIndex - 1).coerceIn(0, 62)
            return SHIELD_BALLAST_UNIT.shiftRight(shift)
        }

        fun quandtCorrect(pressure: BigInteger, dt: Long): BigInteger {
            val correction = truncDiv(
                mulFixTrunc(RADICAL_0_SHIELD, pressure.subtract(O7)),
                BigInteger.valueOf(dt.coerceAtLeast(1L))
            )
            return O7.subtract(correction)
        }

        private fun quarantineFrame(frame: String, reason: String): ShieldSubmitResult {
            val key = sha256Hex(frame)
            val seen = quarantine[key] ?: 0
            if (seen == 0 && quarantine.size < capacity) {
                quarantine[key] = 1
                engrave("QUARANTINED", ZERO, "reason=$reason;digest=${key.take(16)}")
            } else if (seen > 0) {
                quarantine[key] = seen + 1
            }
            return ShieldSubmitResult(
                "QUARANTINED", reason, false, null, null, null, seen + 1, ZERO, ballast, null, ledger.size
            )
        }

        fun submit(frame: String, tick: Long): ShieldSubmitResult {
            val dt = if (lastTick >= 0L) (tick - lastTick).coerceAtLeast(1L) else 1L
            lastTick = tick
            totalSubmitted += 1

            val parts = frame.split("|")
            if (parts.size != 5 || parts[0] != "[Pstart]" || parts[4] != "[Pend]") {
                return quarantineFrame(frame, "frame markers missing or wrong")
            }
            val payload = try {
                hexToBytes(parts[1])
            } catch (_: LogosError) {
                return quarantineFrame(frame, "payload hex malformed")
            }
            val claimed = parts[2].toBigIntegerOrNull()
                ?: return quarantineFrame(frame, "coherence field malformed")
            val seal = parts[3]
            if (seal.length != 64 || !seal.all { it in "0123456789abcdef" }) {
                return quarantineFrame(frame, "seal field malformed")
            }

            val conv = computeConversion(payload)
            val sealOk = seal == computeSeal(payload, claimed)
            val envOk = claimed >= ZERO && claimed < O333
            if (!(conv.coherencePathA == conv.coherencePathB && conv.coherencePathB == claimed && sealOk && envOk)) {
                val reason = when {
                    !envOk -> "claimed coherence outside envelope"
                    !sealOk -> "external seal mismatch (forged or corrupted)"
                    else -> "dual verdict disagreement"
                }
                return quarantineFrame(frame, reason)
            }

            val digest = sha256Hex(payload)
            var entry = registry[digest]
            if (entry == null) {
                if (registry.size >= capacity) {
                    engrave("CAPACITY", ZERO, "digest=${digest.take(16)};full=$capacity")
                    return ShieldSubmitResult(
                        "CAPACITY_FULL", "registry at capacity; nothing evicted",
                        false, null, conv.coherencePathA, conv.coherencePathB, 0, ZERO, ballast, null, ledger.size
                    )
                }
                entry = DigestEntry(0, ZERO, tick, tick)
                registry[digest] = entry
                engrave("ANCHORED", claimed, "digest=${digest.take(16)};tick=$tick")
            }
            entry.count += 1
            entry.lastTick = tick
            var gain = ZERO
            if (entry.count > 1) {
                val rawGain = ballastGain(entry.count - 1)
                gain = rawGain.min(SHIELD_BALLAST_CAP.subtract(ballast))
                if (gain > ZERO) {
                    ballast = ballast.add(gain)
                    entry.ballast = entry.ballast.add(gain)
                    engrave("BALLAST", gain, "digest=${digest.take(16)};repeat=${entry.count - 1}")
                }
            }
            val pressure = BigInteger.valueOf(entry.count.toLong()).multiply(ONE).divide(BigInteger.valueOf(16L)).min(O7)
            val quandt = quandtCorrect(pressure, dt)
            return ShieldSubmitResult(
                status = if (entry.count == 1) "CONVERTED" else "COALESCED",
                reason = if (entry.count == 1) "Anchored and converted" else "Coalesced repeat #${entry.count - 1}",
                converted = true,
                coherence = claimed,
                pathA = conv.coherencePathA,
                pathB = conv.coherencePathB,
                countForDigest = entry.count,
                ballastGain = gain,
                totalBallast = ballast,
                quandtAdjusted = quandt,
                ledgerRecords = ledger.size
            )
        }

        fun sovereigntyVerify(): ShieldSovereigntyState {
            val ballastSum = registry.values.fold(ZERO) { acc, e -> acc.add(e.ballast) }
            val checks = linkedMapOf(
                "ledger_intact" to verifyLedger(),
                "ballast_within_cap" to (ballast >= ZERO && ballast <= SHIELD_BALLAST_CAP),
                "registry_within_capacity" to (registry.size <= capacity),
                "quarantine_within_capacity" to (quarantine.size <= capacity),
                "counts_positive" to registry.values.all { it.count >= 1 },
                "ballast_accounted" to (ballastSum == ballast)
            )
            return ShieldSovereigntyState(
                checks.values.all { it },
                ballast,
                registry.size,
                quarantine.size,
                totalSubmitted,
                ledger.size,
                ledgerAnchor,
                checks
            )
        }
    }

    // ------------------------------------------------------------------------
    // X8: V16-CYBER / V17-INDUSTRIAL / V18-UNIFIED Door Access
    // ------------------------------------------------------------------------
    enum class AccessMode(val evolutive: Boolean, val unison: Boolean, val zone: String) {
        SEPARAT_STATIC(false, false, "CALENDAR"),
        SEPARAT_EVOLUTIV(true, false, "ROULETTE"),
        UNISON_STATIC(false, true, "CALENDAR"),
        UNISON_EVOLUTIV(true, true, "ROULETTE")
    }

    class CyberMasterKey(masterSecret: String) {
        private val secretBytes = masterSecret.toByteArray(StandardCharsets.UTF_8)
        private val domainKeys: Map<String, ByteArray>
        private val doorCache = mutableMapOf<Pair<String, String>, ByteArray>()

        init {
            if (secretBytes.size < 32) throw LogosError("EINVAL", "master secret below 32 bytes")
            domainKeys = listOf("KDF", "MAC", "AUDIT", "FINGERPRINT").associateWith { domain ->
                hmacSha256Bytes(secretBytes, canon("AXIAL-LOGOS", "DOMAIN", domain))
            }
        }

        val rootFingerprint: String =
            hmacSha256Hex(domainKeys.getValue("FINGERPRINT"), canon("ROOT-FINGERPRINT"))

        private fun doorDomainKey(domain: String, doorId: String): ByteArray =
            doorCache.getOrPut(domain to doorId) {
                hmacSha256Bytes(domainKeys.getValue(domain), canon("DOOR", doorId))
            }

        private fun effectiveTick(mode: AccessMode, tick: Long): Long = if (mode.evolutive) tick else 0L

        private fun derive(kind: String, doorId: String, operatorId: String, mode: AccessMode, tick: Long): String {
            val dk = doorDomainKey("KDF", doorId)
            val msg = canon(kind, doorId, operatorId, mode.name, effectiveTick(mode, tick))
            return hmacSha256Hex(dk, msg)
        }

        fun deriveDoorPassword(doorId: String, operatorId: String, mode: AccessMode, tick: Long): String =
            "KEYPWD-" + derive("KEYPWD", doorId, operatorId, mode, tick)

        fun issueCredentials(doorId: String, operatorId: String, mode: AccessMode, tick: Long): Triple<String, String, String> {
            val token = derive("TOKEN", doorId, operatorId, mode, tick)
            val pwd = deriveDoorPassword(doorId, operatorId, mode, tick)
            val mirror = "MIRROR-" + derive("MIRROR", doorId, operatorId, mode, tick)
            return Triple(token, pwd, mirror)
        }

        /** Constant-work credential check: always 2 SHA-256 hashes, 1 constant-time compare, 1 length compare. */
        fun checkKeyAsPassword(
            presented: String,
            doorId: String,
            operatorId: String,
            mode: AccessMode,
            tick: Long
        ): Pair<Boolean, String> {
            val expected = deriveDoorPassword(doorId, operatorId, mode, tick)
            val presBytes = presented.toByteArray(StandardCharsets.UTF_8)
            val expBytes = expected.toByteArray(StandardCharsets.UTF_8)
            val dPres = sha256Bytes(presBytes)
            val dExp = sha256Bytes(expBytes)
            val match = constantTimeEquals(dPres, dExp) && (presBytes.size == expBytes.size)
            return match to "sha256=2, compare_digest=1, length_compare=1"
        }

        fun signEnvelope(doorId: String, targetNodeId: String, payloadCanonical: String): String {
            val mk = doorDomainKey("MAC", doorId)
            return hmacSha256Hex(mk, canon("ENVELOPE", rootFingerprint, doorId, targetNodeId, payloadCanonical))
        }
    }

    data class CyberAccessVerdict(
        val doorId: String,
        val operatorId: String,
        val tick: Long,
        val mode: AccessMode,
        val granted: Boolean,
        val token: String,
        val keyPassword: String,
        val mirrorSignature: String,
        val reason: String,
        val failedConditions: List<String>,
        val workCount: String,
        val envelopeSig: String,
        val ballastLevel: Int,
        val hexPhase: Int
    )

    class DoorNode(
        val doorId: String,
        val masterKey: CyberMasterKey,
        val allowedModes: Set<AccessMode> = AccessMode.entries.toSet(),
        val minSecurityLevel: Int = 2,
        val maxTickDrift: Long = 5L,
        val flappingWindow: Int = 3,
        val flappingSpan: Long = 2L
    ) {
        private val lastAcceptedTick = mutableMapOf<Pair<String, AccessMode>, Long>()
        private val flappingRings = mutableMapOf<Pair<String, AccessMode>, ArrayDeque<Long>>()
        private val ballast = mutableMapOf<String, Int>()
        val auditChain = mutableListOf<String>()
        private var auditHead = sha256Hex(canon("AXIAL-LOGOS", "AUDIT-GENESIS", "V17"))

        fun evaluateAccess(
            operatorId: String,
            mode: AccessMode,
            tick: Long,
            clearanceLevel: Int,
            contextVector: List<Int>,
            presentedPassword: String
        ): CyberAccessVerdict {
            val failures = mutableListOf<String>()
            // C1: constant-work credential check first
            val (credOk, workCount) = masterKey.checkKeyAsPassword(presentedPassword, doorId, operatorId, mode, tick)
            if (!credOk) failures.add("C1-CREDENTIAL")
            // C2: mode
            if (mode !in allowedModes) failures.add("C2-MODE")
            // C3: clearance
            if (clearanceLevel < minSecurityLevel) failures.add("C3-CLEARANCE")
            // C4: tick window (evolutive modes only)
            if (mode.evolutive) {
                val prev = lastAcceptedTick[operatorId to mode]
                if (prev != null && (tick <= prev || tick - prev > maxTickDrift)) {
                    failures.add("C4-TICK-WINDOW")
                }
            }
            // C5: Rectangle 7/8 containment + pure L=0
            val l0Ok = contextVector.isNotEmpty() && contextVector.sum() == 0
            val pos = contextVector.filter { it > 0 }.sum()
            val neg = -contextVector.filter { it < 0 }.sum()
            val larger = maxOf(pos, neg)
            val rectOk = larger > 0 && 8 * kotlin.math.abs(pos - neg) <= 7 * larger
            if (!(l0Ok && rectOk)) failures.add("C5-L0-RECTANGLE")
            // C6: flapping ring + ballast cap (released at hex phase 0)
            val ringKey = operatorId to mode
            val ring = flappingRings.getOrPut(ringKey) { ArrayDeque() }
            if (ring.size == flappingWindow) ring.removeFirst()
            ring.addLast(tick)
            val flapping = ring.size == flappingWindow && (ring.last() - ring.first() <= flappingSpan)
            val curBallast = ballast[operatorId] ?: 0
            val hexPhase = (tick % 6L).toInt()
            val sealed = curBallast >= CYBER_BALLAST_CAP && hexPhase != 0
            if (flapping || sealed) failures.add("C6-NOT-SEALED")

            val verdict = if (failures.isNotEmpty()) {
                val nextB = (curBallast + 1).coerceAtMost(CYBER_BALLAST_CAP)
                ballast[operatorId] = nextB
                val reason = "DENIED gates: ${failures.joinToString(", ")}"
                val envSig = masterKey.signEnvelope(doorId, "NODE-TARGET-A", "$operatorId|$tick|DENIED")
                CyberAccessVerdict(
                    doorId, operatorId, tick, mode, false,
                    "REDACTED-DENIED", "REDACTED-DENIED", "REDACTED-DENIED",
                    reason, failures, workCount, envSig, nextB, hexPhase
                )
            } else {
                if (mode.evolutive) lastAcceptedTick[ringKey] = tick
                ballast[operatorId] = 0
                val (token, pwd, mirror) = masterKey.issueCredentials(doorId, operatorId, mode, tick)
                val reason = "GRANTED L=0 COHERENT zone=${mode.zone} phase=$hexPhase"
                val envSig = masterKey.signEnvelope(doorId, "NODE-TARGET-A", "$operatorId|$tick|GRANTED")
                CyberAccessVerdict(
                    doorId, operatorId, tick, mode, true,
                    token, pwd, mirror, reason, emptyList(), workCount, envSig, 0, hexPhase
                )
            }
            auditHead = sha256Hex(canon("AUDIT-ENTRY", auditChain.size, auditHead, operatorId, tick, verdict.granted, verdict.reason))
            auditChain.add(auditHead)
            return verdict
        }

        fun resetState() {
            lastAcceptedTick.clear()
            flappingRings.clear()
            ballast.clear()
        }
    }

    /** V18 Operator 12 seed-dependent gate: meets iff seed % 13 == 0. */
    fun op12SeedGate(seed: Long): Triple<Long, Long, Boolean> {
        val sym = seed * 144L
        val asym = (seed * 1728L) / 12L + (seed % 13L) * 12L
        val delta = asym - sym
        return Triple(sym, asym, delta == 0L)
    }

    /** Shadow Core escalation path: NONE -> TRIANGLE -> SQUARE -> CIRCLE. */
    fun escalateShield(current: String): String = when (current) {
        "NONE" -> "TRIANGLE"
        "TRIANGLE" -> "SQUARE"
        else -> "CIRCLE"
    }
}

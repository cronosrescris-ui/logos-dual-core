package com.example.core

import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Exact integer constants, fixed-point 10^18 arithmetic, canonical encoding,
 * cryptographic seal helpers, and ecosystem metadata for Logos Dual / AXIAL-LOGOS OMEGA.
 *
 * All decision logic operates purely on arbitrary-precision integers (BigInteger).
 * No floats, randomness, or wall-clock timestamps enter any state transition.
 */
object LogosConstants {
    val ZERO: BigInteger = BigInteger.ZERO
    val BIG_ONE: BigInteger = BigInteger.ONE
    val TWO: BigInteger = BigInteger.valueOf(2L)
    val TEN: BigInteger = BigInteger.TEN
    val HUNDRED: BigInteger = BigInteger.valueOf(100L)
    val THOUSAND: BigInteger = BigInteger.valueOf(1000L)

    // Fixed-point continuum at 10^18 scale
    val ONE: BigInteger = BigInteger("1000000000000000000")
    val PHI: BigInteger = BigInteger("1618033988749894848")
    // Canonical floor(phi^-12 * 10^18) used across Genesis, X11, X8, X4, X3, X2
    val DELTA_ZERO: BigInteger = BigInteger("3105620015141858")
    // Legacy value appearing in X9/X7 source tables (noted transparently in UI)
    val DELTA_ZERO_LEGACY: BigInteger = BigInteger("3139209939524")
    // Genesis/X11/CFA: isqrt(DELTA_ZERO * ONE)
    val RADICAL_0: BigInteger = BigInteger("55728090000841209")
    // Shield/Shadow/SDHM: floor(sqrt(phi^-12) * 10^18)
    val RADICAL_0_SHIELD: BigInteger = BigInteger("55728090000841214")
    val PI_SCALED: BigInteger = BigInteger("3141592653589793238")

    // Geometric Operators
    val O7_INT = 7
    val O8_INT = 8
    val O11_INT = 11
    val O33_INT = 33
    val O333_INT = 333
    val O7: BigInteger = BigInteger.valueOf(7L).multiply(ONE)
    val O8: BigInteger = BigInteger.valueOf(8L).multiply(ONE)
    val O11: BigInteger = BigInteger.valueOf(11L).multiply(ONE)
    val O33: BigInteger = BigInteger.valueOf(33L).multiply(ONE)
    val O333: BigInteger = BigInteger.valueOf(333L).multiply(ONE)

    // Regime Bases & V16 Collision
    const val SYM_BASE = 10
    const val ASYM_BASE = 11
    const val VAR_AXIS_BASE = 16 // 4^2
    const val SYM_SQ = 100       // 10^2
    const val ASYM_SQ = 121      // 11^2
    const val SYM_FOURTH = 10000 // 10^4
    const val ASYM_FOURTH = 14641 // 11^4
    const val V16_DIFF = 4641    // 11^4 - 10^4

    // Pulse cycle 4-6-8-9 and integer permille force table (|sin|, |cos|)
    val PULSE_CYCLE = listOf(4, 6, 8, 9)
    val PULSE_FORCE_TABLE = mapOf(
        4 to (757 to 653),
        6 to (279 to 960),
        8 to (989 to 146),
        9 to (412 to 911)
    )

    // Rectangle 7/8 & Ballast Caps
    const val RECTANGLE_BASE = 7
    const val RECTANGLE_BAR = 8
    const val RECTANGLE_LIMIT = 2
    const val GENESIS_BALLAST_CAP = 64
    const val CYBER_BALLAST_CAP = 16
    val SHIELD_BALLAST_CAP: BigInteger = ONE
    val SHIELD_BALLAST_UNIT: BigInteger = ONE.divide(TWO)

    // Limits & Envelopes
    val MAX_ABS: BigInteger = BigInteger.valueOf(1_000_000L)
    const val MAX_INPUT = 1024
    const val FRACTAL_MAX_LEVEL = 12
    val MASK_64: BigInteger = BIG_ONE.shiftLeft(64).subtract(BIG_ONE)

    // X11 Node Route (Diagram 7)
    val NODE_ROUTE = listOf(0, 9, 5, 1, 2, 4, 6, 8, 3, 7)

    // CFA Inverse Coanda integer tan(alpha)*1000 table (0..30 deg)
    val TAN_PERMILLE = intArrayOf(
        0, 17, 35, 52, 70, 87, 105, 123, 141, 158, 176, 194,
        213, 231, 249, 268, 287, 306, 325, 344, 364, 384, 404,
        424, 445, 466, 488, 510, 532, 554, 577
    )

    // Roly-poly sin/cos permille tables (0..90 deg in 15 deg steps)
    val SIN_PERMILLE = mapOf(
        0 to 0, 15 to 259, 30 to 500, 45 to 707, 60 to 866, 75 to 966, 90 to 1000
    )
    val COS_PERMILLE = mapOf(
        0 to 1000, 15 to 966, 30 to 866, 45 to 707, 60 to 500, 75 to 259, 90 to 0
    )

    // Pulse forcing pattern for roly-poly transient model
    val ROLY_PULSE_PATTERN = intArrayOf(4, -6, 8, -9, 6, -4, -8, 9)

    // Hexagonal respiration phase names
    val HEX_PHASE_NAMES = listOf(
        "intake", "compression", "pulse", "expansion", "exhaust", "recovery"
    )

    // Exact Python-style floor division for BigInteger
    fun floorDiv(a: BigInteger, b: BigInteger): BigInteger {
        if (b == ZERO) throw LogosError("EDIVZERO", "Division by zero refused by name")
        val qr = a.divideAndRemainder(b)
        val q = qr[0]
        val r = qr[1]
        return if (r != ZERO && (a.signum() != b.signum())) q.subtract(BIG_ONE) else q
    }

    // Exact Python-style floor modulo for BigInteger (result shares sign of divisor)
    fun floorMod(a: BigInteger, b: BigInteger): BigInteger {
        if (b == ZERO) throw LogosError("EDIVZERO", "Modulo by zero refused by name")
        return a.subtract(floorDiv(a, b).multiply(b))
    }

    // Truncated division toward zero (used in Shield / Endro-Scan)
    fun truncDiv(a: BigInteger, b: BigInteger): BigInteger {
        if (b == ZERO) throw LogosError("EDIVZERO", "Division by zero refused by name")
        return a.divide(b)
    }

    fun mulFixFloor(a: BigInteger, b: BigInteger): BigInteger = floorDiv(a.multiply(b), ONE)

    fun divFixFloor(a: BigInteger, b: BigInteger): BigInteger {
        if (b == ZERO) throw LogosError("EDIVZERO", "Fixed-point division by zero")
        return floorDiv(a.multiply(ONE), b)
    }

    fun mulFixTrunc(a: BigInteger, b: BigInteger): BigInteger = truncDiv(a.multiply(b), ONE)

    fun divFixTrunc(a: BigInteger, b: BigInteger): BigInteger {
        if (b == ZERO) throw LogosError("EDIVZERO", "Fixed-point division by zero")
        return truncDiv(a.multiply(ONE), b)
    }

    fun saturationFix(x: BigInteger): BigInteger {
        if (x == ZERO) return ZERO
        return divFixFloor(x, ONE.add(x.abs()))
    }

    fun powerFix(base: BigInteger, exp: Int): BigInteger {
        if (exp < -64 || exp > 64) throw LogosError("EINVAL", "Exponent outside [-64, 64]")
        if (exp == 0) return ONE
        if (exp < 0) return divFixFloor(ONE, powerFix(base, -exp))
        var result = ONE
        var factor = base
        var e = exp
        while (e > 0) {
            if ((e and 1) == 1) result = mulFixFloor(result, factor)
            e = e shr 1
            if (e > 0) factor = mulFixFloor(factor, factor)
        }
        return result
    }

    // Exact integer floor square root via Newton iteration
    fun isqrt(n: BigInteger): BigInteger {
        if (n.signum() < 0) throw LogosError("EINVAL", "Square root of negative integer undefined")
        if (n < TWO) return n
        var x = BIG_ONE.shiftLeft((n.bitLength() + 1) / 2)
        while (true) {
            val y = x.add(n.divide(x)).shiftRight(1)
            if (y >= x) return x
            x = y
        }
    }

    fun sqrtFix(x: BigInteger): BigInteger {
        if (x.signum() < 0) throw LogosError("EINVAL", "Square root of negative value undefined")
        return if (x == ZERO) ZERO else isqrt(x.multiply(ONE))
    }

    fun gcd(a: BigInteger, b: BigInteger): BigInteger = a.abs().gcd(b.abs())

    fun clamp(value: BigInteger, lo: BigInteger, hi: BigInteger): BigInteger {
        if (lo > hi) throw LogosError("EINVAL", "Empty clamp interval")
        return when {
            value < lo -> lo
            value > hi -> hi
            else -> value
        }
    }

    fun clampLong(value: Long, lo: Long, hi: Long): Long =
        if (value < lo) lo else if (value > hi) hi else value

    /** Format a 10^18-scaled BigInteger as exact decimal text without floats. */
    fun formatFixed(value: BigInteger, decimals: Int = 6): String {
        val sign = if (value.signum() < 0) "-" else ""
        val absVal = value.abs()
        val whole = absVal.divide(ONE)
        if (decimals <= 0) return "$sign$whole"
        val frac = absVal.remainder(ONE).toString().padStart(18, '0')
        val shown = frac.take(decimals.coerceAtMost(18))
        return "$sign$whole.$shown"
    }

    /** Parse exact decimal string to 10^18-scaled BigInteger (no floating-point conversion). */
    fun parseFixed(text: String): BigInteger {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) throw LogosError("EINVAL", "Decimal text is empty")
        val sign = if (trimmed.startsWith("-")) BigInteger.ONE.negate() else BigInteger.ONE
        val body = if (trimmed.startsWith("-") || trimmed.startsWith("+")) trimmed.substring(1) else trimmed
        val parts = body.split(".")
        if (parts.size > 2) throw LogosError("EINVAL", "Decimal text carries multiple points")
        val whole = parts[0].ifEmpty { "0" }
        val frac = if (parts.size == 2) parts[1] else ""
        if (!whole.all { it.isDigit() } || !frac.all { it.isDigit() }) {
            throw LogosError("EINVAL", "Decimal text is not numeric")
        }
        if (frac.length > 18) throw LogosError("EINVAL", "Decimal text exceeds 18 places")
        val fracPadded = frac.padEnd(18, '0')
        return sign.multiply(BigInteger(whole).multiply(ONE).add(BigInteger(fracPadded)))
    }

    /**
     * Length-prefixed canonical encoding: each field is emitted as an 8-byte big-endian
     * length prefix followed by its UTF-8/raw bytes so boundaries can never collide.
     */
    fun canon(vararg parts: Any): ByteArray {
        val chunks = parts.map { part ->
            when (part) {
                is ByteArray -> part
                is String -> part.toByteArray(StandardCharsets.UTF_8)
                is BigInteger -> part.toString().toByteArray(StandardCharsets.US_ASCII)
                is Int -> part.toString().toByteArray(StandardCharsets.US_ASCII)
                is Long -> part.toString().toByteArray(StandardCharsets.US_ASCII)
                is Boolean -> (if (part) "True" else "False").toByteArray(StandardCharsets.US_ASCII)
                else -> part.toString().toByteArray(StandardCharsets.UTF_8)
            }
        }
        val totalSize = chunks.sumOf { 8 + it.size }
        val buffer = ByteBuffer.allocate(totalSize)
        for (chunk in chunks) {
            buffer.putLong(chunk.size.toLong())
            buffer.put(chunk)
        }
        return buffer.array()
    }

    fun sha256Bytes(data: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(data)

    fun sha256Hex(data: ByteArray): String = sha256Bytes(data).toHex()

    fun sha256Hex(text: String): String = sha256Hex(text.toByteArray(StandardCharsets.UTF_8))

    fun sealOf(vararg parts: Any): String = sha256Hex(canon(*parts))

    fun hmacSha256Bytes(key: ByteArray, data: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(data)
    }

    fun hmacSha256Hex(key: ByteArray, data: ByteArray): String = hmacSha256Bytes(key, data).toHex()

    fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean = MessageDigest.isEqual(a, b)

    fun ByteArray.toHex(): String {
        val chars = "0123456789abcdef"
        val out = CharArray(size * 2)
        for (i in indices) {
            val v = this[i].toInt() and 0xFF
            out[i * 2] = chars[v ushr 4]
            out[i * 2 + 1] = chars[v and 0x0F]
        }
        return String(out)
    }

    fun hexToBytes(hex: String): ByteArray {
        if (hex.length % 2 != 0 || hex.isEmpty()) throw LogosError("EINVAL", "Malformed hex string")
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = hex[i * 2].digitToIntOrNull(16) ?: throw LogosError("EINVAL", "Invalid hex char")
            val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: throw LogosError("EINVAL", "Invalid hex char")
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}

class LogosError(val code: String, message: String) : RuntimeException("[$code] $message")

data class ConstantSpec(
    val name: String,
    val exactValue: String,
    val role: String,
    val note: String = ""
)

data class MaturityLevel(
    val code: String,
    val title: String,
    val scope: String,
    val permittedClaim: String,
    val forbidden: String
)

data class SchematicMotif(
    val id: Int,
    val code: String,
    val title: String,
    val formula: String,
    val role: String
)

data class DocumentRecord(
    val id: String,
    val title: String,
    val domain: String,
    val modules: String,
    val tests: String,
    val highlight: String
)

object LogosCatalog {
    val constants = listOf(
        ConstantSpec("ONE", "10^18", "Fixed-point continuum unit for all decision-bearing math"),
        ConstantSpec("PHI", "1618033988749894848", "Scaled golden ratio for torsion & spiral modulation"),
        ConstantSpec(
            "DELTA_ZERO",
            "3105620015141858",
            "Exact floor(phi^-12 * 10^18) entropy anchor",
            "Legacy X9/X7 documents listed 3139209939524; rectified here per Genesis/CFA/Shield/SDHM."
        ),
        ConstantSpec(
            "RADICAL_0",
            "55728090000841209",
            "Exact isqrt(DELTA_ZERO * ONE) live anchor point",
            "Shield/Shadow/SDHM floor(phi^-6 * 10^18) variant = 55728090000841214."
        ),
        ConstantSpec("O7 / O8 / O11", "7 / 8 / 11 * ONE", "Square (fix), Circle (anchor), Triangle (deviation)"),
        ConstantSpec("O33 / O333", "33 / 333 * ONE", "Asymmetric mirror / Golden scale dual verdict"),
        ConstantSpec("V16", "11^4 = 14641 vs 10^4 = 10000", "Asymmetric collision difference = 4641"),
        ConstantSpec("PULSE_4_6_8_9", "(4, 6, 8, 9)", "Ingest / Group / Sync / Engrave cadence"),
        ConstantSpec("RECTANGLE_7_8", "base 7 / bar 8", "Flank containment (imbalance limit 2)"),
        ConstantSpec("OPERATOR_12", "12^2 = 144 vs 12^3 = 1728", "Symmetric vs asymmetric duality check"),
        ConstantSpec("OPERATOR_13", "6 live conditions", "Convergence gate declared by Nova")
    )

    val maturityMatrix = listOf(
        MaturityLevel(
            "M0", "Specification",
            "Invariants (10^18, L=0), ordering, ledger, refusals",
            "Defined as a structural rule or admission contract.",
            "Presenting as physical proof or measured performance."
        ),
        MaturityLevel(
            "M1", "Formal / Code",
            "Arithmetic, seals/hashes, boundary tests, determinism",
            "Holds across tested cases and invariants.",
            "Generalizing to unobserved real environments."
        ),
        MaturityLevel(
            "M2", "Coupled Model",
            "Cross-layer linkage (Kernel <-> SDHM <-> Shield) in simulation",
            "Flow and isolation behave coherently in the current model.",
            "Claiming identical empirical guarantees across all domains."
        ),
        MaturityLevel(
            "M3", "Bench Validated",
            "Real measurements, friction, seals, pressure, signals",
            "Confirmed on stand under conditions X with limits Y.",
            "Hiding deviations, drift, or test conditions."
        ),
        MaturityLevel(
            "M4", "Hypothesis",
            "IRU / V7-8, extreme extrapolations",
            "Theoretical framework / open working hypothesis.",
            "Mixing with verified facts as proven."
        )
    )

    val schematicMotifs = listOf(
        SchematicMotif(1, "Diagram 1", "Crossed Cones & Circle", "x = g(x)+2+0 | E = g(x)+2+0", "Dynamic recalibration of mobile origin O(s) across transition zone c_b."),
        SchematicMotif(2, "Diagram 2", "Scaling Invariance", "1x / 10x / 100x", "Triangle : Square : Circle proportions survive regime dilation unchanged."),
        SchematicMotif(3, "Diagram 3", "Funnel Probe", "F = sqrt(x/2 + x^2)", "Probe head y reads trajectory residue x without resetting global state."),
        SchematicMotif(4, "Diagram 4", "Conical Grid Confinement", "4:6 Asymmetric Vortex", "Oscillatory spectrum rings narrowing into Unit Zero intersection L=0."),
        SchematicMotif(5, "Diagram 5", "Bifurcation Funnel", "0 / 1 -> RADICAL_0 -> L=0", "Multitude of Zeros & Ones converging toward coherent equilibrium."),
        SchematicMotif(6, "Diagram 6", "Radial Coordinate Grid", "000 / radial 5 / 8^2 / 9", "Mixed-radix fractal addressing: fan-out 5 at level 1, 64 deeper (320 at depth 2)."),
        SchematicMotif(7, "Diagram 7", "Glowing Node Network", "0-9-5-1-2-4-6-8-3-7", "Closed routing topology of branches and loops with full traceability."),
        SchematicMotif(8, "Diagram 8", "Polar Grid Dilation", "10^2 vs 11^2 (<5, <9)", "Variable dilation thresholds separating symmetric equilibrium and transition."),
        SchematicMotif(9, "Diagram 9", "Measurement Cross", "Δ0 Δ4 Δ5 Δ9", "Fixed-point cross anchoring internal reference O_loc when external refs drop.")
    )

    val documents = listOf(
        DocumentRecord("X12", "Punishment of Forgetting — X-Giroscopic (Genesis)", "Core", "48 modules", "394 checks", "7 gyroscopic lines, pulse 4-6-8-9, O333 anchor journal, 10.87B mass correlation."),
        DocumentRecord("X11", "Geometric Principle and Schematic Index", "Geometry", "50 modules", "153 checks", "9 schematic motifs, Mobile Origin O(s), QuantumProbe, Plasma 4:6, radial routing."),
        DocumentRecord("A1", "Complete Architecture Anchor & Stress Test", "Contract", "M0–M4", "IN-01/IN-02", "Reverse-Return-to-Null spine lock, float & deletion rejection rules, X2–X9 map."),
        DocumentRecord("X9", "MACRO-GRID Distributed Architecture", "Defense / RF", "50 modules", "137 checks", "O(1) chaos relay mesh, bistatic ellipses, 2.47B point sweep, Supreme-Mirror [33]."),
        DocumentRecord("X8", "V16-CYBER / V17-INDUSTRIAL / V18-UNIFIED", "Security", "4 regimes", "95 checks", "Domain-separated HMAC-SHA256 keys, KEYPWD-<64 hex>, C1–C6 gate, flapping ring."),
        DocumentRecord("X7", "Endro-Scan: Coherent Control & Measurement", "Bio-Metrics", "37 modules", "141 checks", "VCZ protocol, C.D.R. saturation, Bands A/B, O8 6-channel endocrine combiner."),
        DocumentRecord("X6", "CFA Engine and Server", "Aerospace", "30 functions", "147 checks", "Dual-inverted cones A(z)>0, Inverse Coanda (2.63B sweep), roly-poly (970K seqs)."),
        DocumentRecord("X5", "Executive Summary: AXIAL-LOGOS OMEGA", "Overview", "17 modules", "Determinism", "Consolidated architecture, rectified history, licensing & public links."),
        DocumentRecord("X4", "Logos Shield: The Impact Converter", "Cyber Defense", "Converter", "1,067 checks", "O7->O11->O8->O33->O333 pipeline, halving ballast flood defense, Sovereignty Lock."),
        DocumentRecord("X3", "Shadow Core Specification (Variant B)", "Core", "Consolidated", "161 checks", "Operator 12/13, Rectangle 7/8, dual verdict P9_a/P9_b, hexagonal respiration."),
        DocumentRecord("X2", "SDHM & CFA-U2 Integrated Architecture", "Memory", "Hierarchical", "48 checks", "Roulette/Calendar, /1 Context Locking, 999/1000 decay, Adherent Clipboard, thermal."),
        DocumentRecord("KRN", "Deterministic Kernel and Dual Routing", "Kernel", "3 zones", "33 checks", "Path A distance vs Path B cross-multiplied envelope + seal, replay/quarantine.")
    )
}

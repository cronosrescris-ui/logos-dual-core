package com.example.core

/**
 * Structured Hub module catalog, control table audit slots, cross-PDF constant reconciliation,
 * and offline deterministic local Q&A knowledge base.
 *
 * Zero floats, zero probabilities, zero randomness, zero wall-clock dependencies:
 * search scoring uses exact integer token-overlap counts with deterministic tie-breaking.
 */
object LogosKnowledgeBase {

    data class HubModuleEntry(
        val id: String,
        val displayName: String,
        val status: String,
        val verifiedInSources: Boolean,
        val sourceRefs: String,
        val summary: String,
        val targetTabRoute: String? = null
    )

    data class ControlTableSlot(
        val id: String,
        val title: String,
        val status: String,
        val verifiedInSources: Boolean,
        val sourceRef: String,
        val schemaColumns: List<String>,
        val rows: List<List<String>>,
        val note: String
    )

    data class ConstantReconciliationRow(
        val name: String,
        val canonical: String,
        val variantNote: String,
        val legacyX9X7: String,
        val summaryX5: String
    )

    data class KnowledgeEntry(
        val id: String,
        val topic: String,
        val title: String,
        val keywords: List<String>,
        val answer: String,
        val citations: List<String>,
        val maturity: String
    )

    data class QaResponse(
        val query: String,
        val matched: Boolean,
        val mode: String,
        val answer: String,
        val citations: List<String>,
        val integerScore: Int,
        val matchedTokens: List<String>,
        val relatedTitles: List<String>,
        val maturity: String
    )

    val hubModules: List<HubModuleEntry> = listOf(
        HubModuleEntry(
            id = "logos_scan",
            displayName = "Logos Scan",
            status = "RESERVED / NOT IN SOURCES",
            verifiedInSources = false,
            sourceRefs = "Closest: X7 (ENDRO-SCAN), X12 (anti_drone_stage)",
            summary = "No standalone PDF or module titled \"Logos Scan\" appears in the 12 attached source documents. Closest implemented scanners are ENDRO-SCAN (X7) and asymmetric topological scan (X12). No data has been fabricated.",
            targetTabRoute = "domains"
        ),
        HubModuleEntry(
            id = "endro_scan",
            displayName = "Logos Dual Endro Scan",
            status = "VERIFIED IN X7",
            verifiedInSources = true,
            sourceRefs = "X7 (40 pp, 37 modules, 141 checks)",
            summary = "Coherent control & continuous physiological measurement: VCZ protocol, C.D.R. saturation, Bands A/B, O8 6-channel combiner, and 2,684,354,560-variant roly-poly correlation sweep.",
            targetTabRoute = "domains"
        ),
        HubModuleEntry(
            id = "shadow_core",
            displayName = "Logos Dual Shadow Core",
            status = "VERIFIED IN X3",
            verifiedInSources = true,
            sourceRefs = "X3 (28 pp, Variant B, 161 checks)",
            summary = "Parallel audit and Operator 12/13 convergence gate with Rectangle 7/8 containment, dual verdict P9_a / P9_b, base-2^32 limb multiplication, hexagonal respiration, and Macro-Grid PCL Core.",
            targetTabRoute = "core"
        ),
        HubModuleEntry(
            id = "sdhm",
            displayName = "Logos Dual SDHM",
            status = "VERIFIED IN X2",
            verifiedInSources = true,
            sourceRefs = "X2 (22 pp, 48 checks)",
            summary = "Dynamic & Hierarchical Memory: Roulette (default cap 50), Calendar archive, /1 Context Locking, 999/1000 integer decay, Adherent Clipboard ([Pstart]...[Pend]), CFA-U2 thermal layer (3,092,505 mm³), and Zombie Corrector.",
            targetTabRoute = "memory"
        ),
        HubModuleEntry(
            id = "logos_2_to_1",
            displayName = "Logos 2 la 1",
            status = "RESERVED / NOT IN SOURCES",
            verifiedInSources = false,
            sourceRefs = "Closest: KRN, X12, X4, X3 Dual Verdict (2 paths -> 1 verdict)",
            summary = "No standalone PDF or module titled \"Logos 2 la 1\" (2-to-1) appears in the 12 attached source documents. Closest implemented pattern is Dual Verdict convergence (Path A + Path B -> single admission verdict). No data has been fabricated.",
            targetTabRoute = "memory"
        )
    )

    val controlTables: List<ControlTableSlot> = listOf(
        ControlTableSlot(
            id = "linguistic_control",
            title = "Linguistic Control Table",
            status = "NOT IN ATTACHED SOURCES",
            verifiedInSources = false,
            sourceRef = "Reserved schema slot — absent from X2–X12, A1, KRN",
            schemaColumns = listOf("token_key", "operator_code", "pulse_phase", "l0_rule", "source_ref"),
            rows = emptyList(),
            note = "Audited across all 12 attached PDFs: no linguistic mapping or control table was found. Schema slot is declared cleanly with zero fabricated rows."
        ),
        ControlTableSlot(
            id = "compositional_musical_control",
            title = "Compositional / Musical Control Table",
            status = "NOT IN ATTACHED SOURCES",
            verifiedInSources = false,
            sourceRef = "Reserved schema slot — absent from X2–X12, A1, KRN",
            schemaColumns = listOf("interval_ratio", "pulse_phase", "hex_sector", "o33_mirror", "source_ref"),
            rows = emptyList(),
            note = "Audited across all 12 attached PDFs: no compositional or musical control table was found. Schema slot is declared cleanly with zero fabricated rows."
        ),
        ControlTableSlot(
            id = "pulse_force_table",
            title = "Pulse 4-6-8-9 Force Table (Permille)",
            status = "VERIFIED IN X12",
            verifiedInSources = true,
            sourceRef = "X12 Genesis — Section 2 & Reference Code",
            schemaColumns = listOf("Pulse", "Role", "|sin| permille", "|cos| permille"),
            rows = listOf(
                listOf("4", "Ingestion", "757", "653"),
                listOf("6", "Grouping", "279", "960"),
                listOf("8", "Synchronization", "989", "146"),
                listOf("9", "Engraving (L=0)", "412", "911")
            ),
            note = "Declared integer permille table replacing runtime trigonometry so decisions never depend on floating-point sin/cos implementations."
        ),
        ControlTableSlot(
            id = "cdr_bands_table",
            title = "Endro-Scan C.D.R. Threshold Bands",
            status = "VERIFIED IN X7",
            verifiedInSources = true,
            sourceRef = "X7 Endro-Scan — Section 6.1",
            schemaColumns = listOf("C.D.R. Range", "Variant A", "Variant B"),
            rows = listOf(
                listOf("0.00 – 0.30", "COHERENT", "SYSTEM_COHERENT"),
                listOf("0.30 – 0.50", "DEVIATION_PRESENT", "EARLY_DEVIATION"),
                listOf("0.50 – 0.60", "DEVIATION_PRESENT", "SIGNIFICANT_DEVIATION"),
                listOf("0.60 – 0.70", "DEVIATION_HIGH", "SIGNIFICANT_DEVIATION"),
                listOf("0.70 – 0.80", "DEVIATION_HIGH", "CRITICAL_STATE"),
                listOf("0.80 – 0.85", "DEVIATION_CRITICAL", "CRITICAL_STATE"),
                listOf("0.85 – 1.00", "DEVIATION_CRITICAL", "SYSTEM_LIMIT")
            ),
            note = "Exact integer thresholds at 10^18 scale. Edges belong to the upper band."
        )
    )

    val constantReconciliation: List<ConstantReconciliationRow> = listOf(
        ConstantReconciliationRow(
            name = "ONE",
            canonical = "10^18",
            variantNote = "Identical across all PDFs",
            legacyX9X7 = "10^18",
            summaryX5 = "10^18"
        ),
        ConstantReconciliationRow(
            name = "PHI",
            canonical = "1618033988749894848",
            variantNote = "Identical across all PDFs",
            legacyX9X7 = "1618033988749894848",
            summaryX5 = "1618033988749894848"
        ),
        ConstantReconciliationRow(
            name = "DELTA_ZERO",
            canonical = "3105620015141858",
            variantNote = "floor(phi^-12 * 10^18)",
            legacyX9X7 = "3139209939524",
            summaryX5 = "118033988749894848"
        ),
        ConstantReconciliationRow(
            name = "RADICAL_0",
            canonical = "55728090000841209",
            variantNote = "X3/X4/X2: 55728090000841214 (+5)",
            legacyX9X7 = "X7: 1771781572182 / X9: 1771781572182079",
            summaryX5 = "1414213562373095048"
        ),
        ConstantReconciliationRow(
            name = "PI_SCALED",
            canonical = "3141592653589793238",
            variantNote = "floor(pi * 10^18)",
            legacyX9X7 = "X9: 3141592653589793238",
            summaryX5 = "Not listed"
        )
    )

    val suggestedQuestions: List<String> = listOf(
        "What is DELTA_ZERO and why do PDFs differ?",
        "How does Reverse-Return-to-Null (L=0) work?",
        "Explain SDHM Roulette, Calendar, and /1 locking",
        "Are Logos Scan or Logos 2 la 1 in the PDFs?",
        "What about linguistic or musical control tables?",
        "How does Operator 13 convergence gate decide?",
        "How does Logos Shield stop flood attacks?",
        "What license covers Logos Dual?"
    )

    val entries: List<KnowledgeEntry> = listOf(
        KnowledgeEntry(
            id = "kb_l0",
            topic = "Core Rule",
            title = "Reverse-Return-to-Null (L = 0)",
            keywords = listOf("reverse", "return", "null", "zero", "l=0", "l0", "unit", "convergence", "refusal", "eperm", "radical"),
            answer = "Reverse-Return-to-Null requires every cycle to depart from the origin anchor (RADICAL_0), run its deterministic integer operators at scale 10^18, and close back at exact L = 0. There is no silent rounding or auto-repair: any residual other than exact 0 triggers a named refusal (-EPERM / EFORGEDSEAL / EDIVZERO / EINVAL). Declared tolerance bands live separately from L = 0.",
            citations = listOf("A1", "X12", "X3", "X2"),
            maturity = "M0/M1"
        ),
        KnowledgeEntry(
            id = "kb_constants",
            topic = "Constants",
            title = "DELTA_ZERO, RADICAL_0, and Cross-PDF Discrepancies",
            keywords = listOf("delta", "delta_zero", "radical", "radical_0", "phi", "one", "scale", "10^18", "discrepancy", "differ", "legacy", "variant", "constant", "constants", "pi"),
            answer = "Canonical rectified values (X12, X11, A1, X8, X6, X4, X3, X2): ONE = 10^18, PHI = 1618033988749894848, DELTA_ZERO = 3105620015141858 (floor(phi^-12 * 10^18)). For RADICAL_0, X12/X11/X6 use isqrt(DELTA_ZERO * ONE) = 55728090000841209, while X3/X4/X2 use floor(phi^-6 * 10^18) = 55728090000841214 (an exact difference of +5 scaled units). Legacy tables in X9/X7 list DELTA_ZERO = 3139209939524, and archive summary X5 lists DELTA_ZERO = 118033988749894848 (phi - 1.5) and RADICAL_0 = 1414213562373095048 (sqrt(2)).",
            citations = listOf("X12", "X3", "X4", "X2", "X9", "X7", "X5"),
            maturity = "M0/M1"
        ),
        KnowledgeEntry(
            id = "kb_determinism",
            topic = "Doctrine",
            title = "Strict Integer Discipline (No Float, No Bool, No Averages)",
            keywords = listOf("float", "floating", "bool", "boolean", "average", "statistical", "statistics", "random", "clock", "time", "deterministic", "biginteger", "integer"),
            answer = "Every decision path uses exact integer arithmetic (BigInteger at scale 10^18 in this app). Floats, booleans coerced to integers, probabilities, statistical averages, randomness, and wall-clock timestamps are excluded from state decisions. Stress test IN-01 demonstrates rejecting 0.30000000000000004 (float) until reformulated as integer 300000000000000000.",
            citations = listOf("A1", "X12", "X2", "KRN"),
            maturity = "M0/M1"
        ),
        KnowledgeEntry(
            id = "kb_sdhm",
            topic = "Memory",
            title = "SDHM: Roulette, Calendar, /1 Context Locking & CFA-U2",
            keywords = listOf("sdhm", "memory", "roulette", "calendar", "lock", "locking", "context", "decay", "999", "1000", "clipboard", "pstart", "pend", "cfau2", "cfa-u2", "thermal", "volume", "zombie"),
            answer = "In X2, SDHM separates active memory (Roulette, default capacity 50) from the chronological archive (Calendar). Fractal addresses ending in /1 carry Context Locking: they stay in Roulette, are exempt from decay, and cannot be evicted. Unlocked priority decays by exact integer ratio 999/1000 per logical tick (threshold 2.5 * 10^18). Adherent Clipboard validates strict [Pstart]...[Pend] markers. CFA-U2 models a thermal buffer (D=150 mm, Lb=175 mm, alpha=116/100, volume 3,092,505 mm³). Every 6th tick executes hexagonal respiration.",
            citations = listOf("X2"),
            maturity = "M1/M2"
        ),
        KnowledgeEntry(
            id = "kb_shadow_core",
            topic = "Core",
            title = "Shadow Core (Variant B) & Operator 12 / 13",
            keywords = listOf("shadow", "operator", "op12", "op13", "operator12", "operator13", "convergence", "gate", "rectangle", "7/8", "dual", "verdict", "p9", "p9_a", "p9_b", "nova"),
            answer = "X3 (Shadow Core Specification, Variant B, 161 boundary tests) pairs parallel state auditing with Operator 12 (12^2 = 144 symmetric vs 12^3 = 1728 asymmetric), Rectangle 7/8 containment, and Operator 13 (Convergence Gate declared by Nova) checking 6 live mandatory conditions. Any single failed condition refuses admission by name instead of merging into a silent score.",
            citations = listOf("X3", "X12", "X8", "A1"),
            maturity = "M1"
        ),
        KnowledgeEntry(
            id = "kb_genesis",
            topic = "Core",
            title = "X12 Genesis: Seven Gyroscopic Lines & Pulse 4-6-8-9",
            keywords = listOf("genesis", "x12", "gyroscopic", "seven", "lines", "eye", "pulse", "4-6-8-9", "wagon", "pixel", "mirror", "33", "o33", "o333", "cg1100", "v16", "14641", "10000"),
            answer = "Lines 1-3 apply clockwise triangle deviation force (weighted by O11); lines 5-7 apply counter-clockwise square opposition (weighted by O7); line 4 (the Eye) measures the difference and applies its exact negation so residual = 0 by construction. Data moves in pulse 4-6-8-9 wagons ((pixel)) golden brackets, engraving only on a complete pulse-9 wagon. V16 collides 11^4 (14641) against 10^4 (10000), difference 4641.",
            citations = listOf("X12"),
            maturity = "M1"
        ),
        KnowledgeEntry(
            id = "kb_missing_modules",
            topic = "Audit",
            title = "Honest Audit: Logos Scan & Logos 2 la 1",
            keywords = listOf("scan", "logos scan", "2 la 1", "two to one", "2-to-1", "2to1", "missing", "absent", "reserved", "found", "pdf", "pdfs"),
            answer = "Strict audit across all 12 attached PDFs: neither a standalone module named \"Logos Scan\" nor one named \"Logos 2 la 1\" exists in the source documents. Closest present mechanisms are ENDRO-SCAN (X7) / anti_drone_stage (X12) for scanning, and the Dual Verdict (Path A + Path B -> 1 admission verdict) in KRN/X12/X4/X3 for 2-to-1 convergence. No missing module specs have been fabricated.",
            citations = listOf("X7", "X12", "KRN", "X4", "X3"),
            maturity = "M0"
        ),
        KnowledgeEntry(
            id = "kb_missing_tables",
            topic = "Audit",
            title = "Honest Audit: Linguistic & Compositional/Musical Control Tables",
            keywords = listOf("linguistic", "language", "compositional", "musical", "music", "control", "table", "tables", "harmony", "chord", "grammar", "word"),
            answer = "Strict audit across all 12 attached PDFs: neither a linguistic control table nor a compositional/musical control table is present in the attached source PDFs. Empty schema slots are declared transparently in the Hub and Export bundle so you can verify absence without any fabricated rows. The tables that ARE verified in the PDFs are the Pulse 4-6-8-9 integer force table (X12) and the C.D.R. Bands A/B table (X7).",
            citations = listOf("X12", "X7"),
            maturity = "M0"
        ),
        KnowledgeEntry(
            id = "kb_shield",
            topic = "Security",
            title = "Logos Shield (X4): Impact Converter & Flood Defense",
            keywords = listOf("shield", "x4", "flood", "attack", "ddos", "ballast", "coalesce", "quarantine", "quandt", "sovereignty", "converter"),
            answer = "Logos Shield is an impact converter, not a blocking firewall. Incoming frames run through O7 (fix) -> O11 (disperse) -> O8 (integrate) -> O33 (mirror) -> O333 (dual verdict Path A == Path B). Identical repeated packets coalesce into a counter and add ballast on a halving schedule (1/2, 1/4, 1/8, ...) capped below 1.0 so floods cannot farm influence or grow the ledger unboundedly. Forged frames are quarantined without deletion.",
            citations = listOf("X4"),
            maturity = "M1"
        ),
        KnowledgeEntry(
            id = "kb_cyber",
            topic = "Security",
            title = "V16-CYBER (X8): HMAC-SHA256 Key-as-Password",
            keywords = listOf("cyber", "v16-cyber", "x8", "hmac", "sha256", "keypwd", "password", "door", "replay", "flapping", "constant", "work", "canon", "serialization"),
            answer = "X8 derives domain-separated 256-bit keys (KDF, MAC, AUDIT, FINGERPRINT) from a 32+ byte master secret via HMAC-SHA256 and canonical length-prefixed encoding. Credentials have the form KEYPWD-<64 hex>, bound to (door, operator, mode, effective_tick). Verification uses constant-work SHA-256 + MessageDigest.isEqual. Denied verdicts mask token/mirror/key-password as REDACTED-DENIED. Evolutive regimes reject replayed ticks; flapping rings trigger C6 lockdown.",
            citations = listOf("X8"),
            maturity = "M1"
        ),
        KnowledgeEntry(
            id = "kb_cfa",
            topic = "Aerospace",
            title = "CFA Engine (X6): Dual-Inverted Cones, Inverse Coanda & Roly-Poly",
            keywords = listOf("cfa", "x6", "cone", "cones", "coanda", "inverse", "roly", "poly", "roly-poly", "propulsion", "aerospace", "stage", "pressure", "300", "795"),
            answer = "X6 replaces crankshaft dead points with dual-inverted cones (A(z) > 0 everywhere) and 3-stroke pulsed isolation. The Inverse Coanda integer sweep evaluated 2,630,880,000 variants, reaching optimal score 795 permille at 5 stages, 16 deg half-angle, 100 um gap, 300 bar, 55 cSt. The roly-poly transient model swept 970,200 fluctuating sequences (517,713 return to L=0 with fixed rules). Note: physical friction, cavitation, leakage, and combustion kinetics remain M3 bench quantities.",
            citations = listOf("X6"),
            maturity = "M1/M2 (M3 pending)"
        ),
        KnowledgeEntry(
            id = "kb_macro_grid",
            topic = "Defense / RF",
            title = "MACRO-GRID (X9): Passive Bistatic Mesh & Supreme-Mirror [33]",
            keywords = listOf("macro", "macro-grid", "grid", "x9", "radar", "bistatic", "relay", "ellipse", "doppler", "dielectric", "supreme", "mirror", "33", "drone", "gdin"),
            answer = "X9 models a distributed passive bistatic mesh over ambient FM/DVB-T2/GSM illuminators. Relays synchronize deterministically without a central server using an O(1) tick-indexed chaos formula. Receivers flag low-altitude composite targets via dielectric shift (>= 0.008–0.012) and micro-Doppler (15–250 Hz), fusing via bistatic ellipses and an aerial focal hub (>= 3,000 m). GDIN Supreme-Mirror [33] routes unsealed frames into an isolation chamber.",
            citations = listOf("X9"),
            maturity = "M1/M2 (M3 pending)"
        ),
        KnowledgeEntry(
            id = "kb_endro",
            topic = "Bio-Metrics",
            title = "Endro-Scan (X7): VCZ Protocol & C.D.R.",
            keywords = listOf("endro", "endro-scan", "x7", "vcz", "cdr", "c.d.r.", "bio", "cortisol", "endocrine", "hormone", "wearable", "bands", "vibration"),
            answer = "X7 computes continuous deviation from a personal reference trajectory (Absolute Naturalness) using integer streams: Vibration V (reference), Field C (integer RMS deviation), Noise Z (smoothed derivative 3/10 new + 7/10 held). C.D.R. saturates control effort via E / (E + E_Max) onto [0, 1]. Six endocrine channels combine on O8 as 1 - product(1 - CDR_i). Scope note: diagnosis, treatment, and clinical efficacy are explicitly outside specification.",
            citations = listOf("X7"),
            maturity = "M1/M2 (no clinical claims)"
        ),
        KnowledgeEntry(
            id = "kb_journal",
            topic = "Ledger",
            title = "Punishment of Forgetting & Append-Only SHA-256 Ledger",
            keywords = listOf("ledger", "journal", "anchor", "chain", "sha256", "sha-256", "tamper", "delete", "deletion", "in-02", "forgetting", "punishment", "tombstone", "o(n)"),
            answer = "The Punishment of Forgetting forbids silent deletion of historical records. Working signatures stay bounded (e.g., O333 in 0..332), while full history lives in an append-only SHA-256 hash-chained journal (O(n) storage, O(n) verification — stated honestly, not claimed as O(1) memory). Stress test IN-02 rejects DELETE_RANGE and reformulates it as APPEND_TOMBSTONE_MASK affecting active context only.",
            citations = listOf("X12", "A1", "X2", "X4", "X8", "KRN"),
            maturity = "M0/M1"
        ),
        KnowledgeEntry(
            id = "kb_kernel",
            topic = "Kernel",
            title = "Deterministic Kernel & Dual Routing (KRN)",
            keywords = listOf("krn", "kernel", "path a", "path b", "routing", "zone", "zones", "revive", "warn", "block", "105", "125", "forged"),
            answer = "KRN routes packets into ROULETTE (<= 5% warn), CALENDAR (<= 25% block), or QUARANTINE (> 25% or disagreement) using two independent checks: Path A (integer subtraction distance) and Path B (cross-multiplied ratio envelope + <PSTART>/<PEND> frame + SHA-256 seal). Forged seals pass Path A and fail Path B, forcing quarantine without erasing history.",
            citations = listOf("KRN"),
            maturity = "M1"
        ),
        KnowledgeEntry(
            id = "kb_geometry",
            topic = "Geometry",
            title = "X11 Schematic Motifs, Mobile Origin O(s) & Plasma 4:6",
            keywords = listOf("x11", "geometry", "motif", "motifs", "diagram", "diagrams", "origin", "o(s)", "radial", "route", "plasma", "confinement", "scaling", "polar"),
            answer = "X11 defines 9 invariant schematic motifs sharing a mobile origin O(s) = (mulFix(K, PHI) + mulFix(Gamma, DELTA_ZERO)) mod ONE, scaling invariance at 1x/10x/100x, mixed-radix radial addressing (fan-out 5 then 64 = 320 at depth 2), node route 0-9-5-1-2-4-6-8-3-7, and an asymmetric 4:6 plasma confinement coupler model. All empirical plasma claims remain unvalidated beyond the declared integer model.",
            citations = listOf("X11"),
            maturity = "M0/M1 (M4 for physics extrapolation)"
        ),
        KnowledgeEntry(
            id = "kb_license",
            topic = "Licensing",
            title = "Dual-Tier Licensing & Attribution",
            keywords = listOf("license", "licence", "commercial", "cc", "cc-by-nc", "cristian", "popescu", "author", "credit", "nova", "gemini", "deepseek", "copilot", "attribution", "github"),
            answer = "Public documentation text is licensed under Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0). The Logos Dual architecture, its operators, and modules remain under a separate commercial license from Cristian Popescu (© 2025–2026). Principal code partner in source documents: Nova (Meta AI assistant). Earlier contributions acknowledged: Gemini, DeepSeek, Microsoft Copilot.",
            citations = listOf("X12", "X11", "A1", "X9", "X8", "X7", "X6", "X5", "X4", "X3", "X2"),
            maturity = "M0"
        ),
        KnowledgeEntry(
            id = "kb_maturity",
            topic = "Honesty",
            title = "Maturity Matrix (M0–M4) & Known Limits",
            keywords = listOf("maturity", "m0", "m1", "m2", "m3", "m4", "matrix", "limit", "limits", "honest", "bench", "certification", "certified", "proof"),
            answer = "Logos Dual enforces a non-mixing maturity matrix: M0 Specification (contracts/rules), M1 Formal/Code (integer math, hashes, boundary tests), M2 Coupled Model (simulations), M3 Bench Validated (real physical measurements), M4 Hypothesis (theoretical limits like IRU/V7-8). No external certification, clinical efficacy, or measured hardware performance is claimed by the attached documents.",
            citations = listOf("A1", "X5", "X6", "X7", "X8", "X9"),
            maturity = "M0"
        )
    )

    private val stopWords = setOf(
        "the", "and", "for", "that", "this", "with", "from", "what", "when", "where",
        "which", "does", "have", "about", "into", "your", "are", "how", "why", "can",
        "you", "tell", "show", "give", "all", "its", "not", "but", "was", "were"
    )

    private fun tokenize(text: String): List<String> {
        val cleaned = buildString {
            for (ch in text.lowercase()) {
                when {
                    ch.isLetterOrDigit() || ch == '_' || ch == '=' || ch == '-' || ch == '/' || ch == '^' -> append(ch)
                    else -> append(' ')
                }
            }
        }
        return cleaned
            .split(' ')
            .filter { it.length >= 2 && it !in stopWords }
            .distinct()
    }

    /**
     * Pure deterministic integer token-overlap search over the local Logos Dual knowledge base.
     * No floats, no probabilities, no randomness. Exact zero-match returns an explicit refusal.
     */
    fun askLocal(query: String): QaResponse {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return QaResponse(
                query = "",
                matched = false,
                mode = "LOCAL_DETERMINISTIC",
                answer = "Enter a question about Logos Dual constants, modules, operators, security, control tables, or licensing.",
                citations = emptyList(),
                integerScore = 0,
                matchedTokens = emptyList(),
                relatedTitles = emptyList(),
                maturity = "M0"
            )
        }

        val qTokens = tokenize(trimmed)
        if (qTokens.isEmpty()) {
            return QaResponse(
                query = trimmed,
                matched = false,
                mode = "LOCAL_DETERMINISTIC",
                answer = "No searchable technical terms detected. Try asking about DELTA_ZERO, L=0, SDHM, Shadow Core, Logos Shield, Endro-Scan, or control tables.",
                citations = emptyList(),
                integerScore = 0,
                matchedTokens = emptyList(),
                relatedTitles = emptyList(),
                maturity = "M0"
            )
        }

        data class ScoredEntry(val entry: KnowledgeEntry, val score: Int, val hits: List<String>, val order: Int)

        val scored = entries.mapIndexed { idx, entry ->
            val keywordSet = entry.keywords.map { it.lowercase() }.toSet()
            val titleTokens = tokenize(entry.title).toSet()
            val bodyTokens = tokenize(entry.answer).toSet()
            val citationTokens = entry.citations.map { it.lowercase() }.toSet()

            var score = 0
            val hits = mutableListOf<String>()
            for (tok in qTokens) {
                var matchedTok = false
                if (tok in keywordSet) { score += 5; matchedTok = true }
                if (tok in titleTokens) { score += 4; matchedTok = true }
                if (tok in citationTokens) { score += 6; matchedTok = true }
                if (tok in bodyTokens) { score += 2; matchedTok = true }
                if (!matchedTok && tok.length >= 4 && keywordSet.any { it.length >= 4 && (it.contains(tok) || tok.contains(it)) }) {
                    score += 3
                    matchedTok = true
                }
                if (matchedTok) hits.add(tok)
            }
            ScoredEntry(entry, score, hits.distinct(), idx)
        }.filter { it.score > 0 }
            .sortedWith(compareByDescending<ScoredEntry> { it.score }.thenBy { it.order })

        if (scored.isEmpty()) {
            return QaResponse(
                query = trimmed,
                matched = false,
                mode = "LOCAL_DETERMINISTIC",
                answer = "No matching entry found in the 12 attached Logos Dual source PDFs for \"$trimmed\". Under the anti-drift rule (A1 §1.4), this offline engine refuses to invent claims absent from the source documents.",
                citations = listOf("A1"),
                integerScore = 0,
                matchedTokens = emptyList(),
                relatedTitles = emptyList(),
                maturity = "M0"
            )
        }

        val top = scored.first()
        val related = scored.drop(1).take(2).map { it.entry.title }
        return QaResponse(
            query = trimmed,
            matched = true,
            mode = "LOCAL_DETERMINISTIC",
            answer = top.entry.answer,
            citations = top.entry.citations,
            integerScore = top.score,
            matchedTokens = top.hits,
            relatedTitles = related,
            maturity = top.entry.maturity
        )
    }
}

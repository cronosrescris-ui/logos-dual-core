package com.example.core

import com.example.core.LogosConstants.sha256Hex



/**
 * Deterministic canonical JSON and Markdown exporter for Logos Dual rules, constants,
 * Hub module index, control table audit slots, maturity matrix, and source document catalog,
 * paired with a real SHA-256 integrity verifier.
 */
object LogosExportBundle {

    data class ManifestArtifact(
        val id: String,
        val title: String,
        val byteLength: Int,
        val sha256: String
    )

    data class IntegrityReport(
        val valid: Boolean,
        val computedSha256: String,
        val expectedSha256: String,
        val message: String
    )

    data class ExportSnapshot(
        val jsonText: String,
        val jsonSha256: String,
        val jsonBytes: Int,
        val markdownText: String,
        val markdownSha256: String,
        val markdownBytes: Int,
        val manifest: List<ManifestArtifact>,
        val manifestRootSha256: String
    )

    private fun jsonQuote(value: String): String = buildString { append(34.toChar()); for (ch in value) { if (ch.code == 34 || ch.code == 92) { append(92.toChar()); append(ch) } else if (ch.code == 10) { append(92.toChar()); append('n') } else if (ch.code == 13) { append(92.toChar()); append('r') } else if (ch.code == 9) { append(92.toChar()); append('t') } else if (ch.code < 0x20) { append(92.toChar()); append('u'); append(ch.code.toString(16).padStart(4, '0')) } else append(ch) }; append(34.toChar()) }; private fun buildConstantsJson(): String = buildString {
        append("[\n")
        LogosCatalog.constants.forEachIndexed { idx, c ->
            append("    {\"name\": ${jsonQuote(c.name)}, \"exact_value\": ${jsonQuote(c.exactValue)}, \"role\": ${jsonQuote(c.role)}, \"note\": ${jsonQuote(c.note)}}")
            if (idx < LogosCatalog.constants.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    private fun buildHubModulesJson(): String = buildString {
        append("[\n")
        LogosKnowledgeBase.hubModules.forEachIndexed { idx, m ->
            append("    {\"id\": ${jsonQuote(m.id)}, \"name\": ${jsonQuote(m.displayName)}, \"status\": ${jsonQuote(m.status)}, \"verified_in_sources\": ${if (m.verifiedInSources) 1 else 0}, \"source_refs\": ${jsonQuote(m.sourceRefs)}, \"summary\": ${jsonQuote(m.summary)}}")
            if (idx < LogosKnowledgeBase.hubModules.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    private fun buildControlTablesJson(): String = buildString {
        append("[\n")
        LogosKnowledgeBase.controlTables.forEachIndexed { idx, t ->
            val cols = t.schemaColumns.joinToString(prefix = "[", postfix = "]") { jsonQuote(it) }
            val rowsArr = t.rows.joinToString(prefix = "[", postfix = "]") { row -> row.joinToString(prefix = "[", postfix = "]") { jsonQuote(it) } }
            
            append("    {\"id\": ${jsonQuote(t.id)}, \"title\": ${jsonQuote(t.title)}, \"status\": ${jsonQuote(t.status)}, \"verified_in_sources\": ${if (t.verifiedInSources) 1 else 0}, \"source_ref\": ${jsonQuote(t.sourceRef)}, \"schema_columns\": $cols, \"rows\": $rowsArr, \"note\": ${jsonQuote(t.note)}}")
            if (idx < LogosKnowledgeBase.controlTables.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    private fun buildMaturityJson(): String = buildString {
        append("[\n")
        LogosCatalog.maturityMatrix.forEachIndexed { idx, m ->
            append("    {\"code\": ${jsonQuote(m.code)}, \"title\": ${jsonQuote(m.title)}, \"scope\": ${jsonQuote(m.scope)}, \"permitted_claim\": ${jsonQuote(m.permittedClaim)}, \"forbidden\": ${jsonQuote(m.forbidden)}}")
            if (idx < LogosCatalog.maturityMatrix.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    private fun buildDocumentsJson(): String = buildString {
        append("[\n")
        LogosCatalog.documents.forEachIndexed { idx, d ->
            append("    {\"id\": ${jsonQuote(d.id)}, \"title\": ${jsonQuote(d.title)}, \"domain\": ${jsonQuote(d.domain)}, \"modules\": ${jsonQuote(d.modules)}, \"tests\": ${jsonQuote(d.tests)}, \"highlight\": ${jsonQuote(d.highlight)}}")
            if (idx < LogosCatalog.documents.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    private fun buildReconciliationJson(): String = buildString {
        append("[\n")
        LogosKnowledgeBase.constantReconciliation.forEachIndexed { idx, r ->
            append("    {\"name\": ${jsonQuote(r.name)}, \"canonical\": ${jsonQuote(r.canonical)}, \"variant_note\": ${jsonQuote(r.variantNote)}, \"legacy_x9_x7\": ${jsonQuote(r.legacyX9X7)}, \"summary_x5\": ${jsonQuote(r.summaryX5)}}")
            if (idx < LogosKnowledgeBase.constantReconciliation.lastIndex) append(",")
            append("\n")
        }
        append("  ]")
    }

    fun buildSnapshot(): ExportSnapshot {
        val constantsJson = buildConstantsJson()
        val hubModulesJson = buildHubModulesJson()
        val controlTablesJson = buildControlTablesJson()
        val maturityJson = buildMaturityJson()
        val documentsJson = buildDocumentsJson()
        val reconciliationJson = buildReconciliationJson()

        val manifest = listOf(
            ManifestArtifact("constants", "Core 10^18 Constants", constantsJson.toByteArray(Charsets.UTF_8).size, sha256Hex(constantsJson)),
            ManifestArtifact("constant_reconciliation", "Cross-PDF Reconciliation", reconciliationJson.toByteArray(Charsets.UTF_8).size, sha256Hex(reconciliationJson)),
            ManifestArtifact("hub_modules", "Hub Module Index (5 Named)", hubModulesJson.toByteArray(Charsets.UTF_8).size, sha256Hex(hubModulesJson)),
            ManifestArtifact("control_tables", "Control Tables & Audit Slots", controlTablesJson.toByteArray(Charsets.UTF_8).size, sha256Hex(controlTablesJson)),
            ManifestArtifact("maturity_matrix", "Maturity Matrix (M0–M4)", maturityJson.toByteArray(Charsets.UTF_8).size, sha256Hex(maturityJson)),
            ManifestArtifact("documents_index", "12 Source PDFs Index", documentsJson.toByteArray(Charsets.UTF_8).size, sha256Hex(documentsJson))
        )

        val rootDigestInput = manifest.joinToString("|") { "${it.id}:${it.sha256}" }
        val manifestRootSha256 = sha256Hex(rootDigestInput)

        val jsonText = buildString {
            append("{\n")
            append("  \"schema\": \"logos-dual-export-v1\",\n")
            append("  \"scale_integer\": \"1000000000000000000\",\n")
            append("  \"reference_axis\": \"L=0\",\n")
            append("  \"author\": \"Cristian Popescu\",\n")
            append("  \"documentation_license\": \"CC BY-NC 4.0\",\n")
            append("  \"architecture_license\": \"Separate commercial license from Cristian Popescu\",\n")
            append("  \"manifest_root_sha256\": ${jsonQuote(manifestRootSha256)},\n")
            append("  \"constants\": $constantsJson,\n")
            append("  \"constant_reconciliation\": $reconciliationJson,\n")
            append("  \"hub_modules\": $hubModulesJson,\n")
            append("  \"control_tables\": $controlTablesJson,\n")
            append("  \"maturity_matrix\": $maturityJson,\n")
            append("  \"documents_index\": $documentsJson\n")
            append("}\n")
        }

        val markdownText = buildString {
            append("# Logos Dual — Deterministic Rules & Tables Bundle\n\n")
            append("- **Scale:** `10^18` (`1000000000000000000`, pure integer)\n")
            append("- **Reference Axis:** `L = 0` (Reverse-Return-to-Null)\n")
            append("- **Author:** Cristian Popescu (`© 2025–2026`)\n")
            append("- **Documentation License:** CC BY-NC 4.0 (architecture under separate commercial license)\n")
            append("- **Manifest Root SHA-256:** `$manifestRootSha256`\n\n")

            append("## 1. Hub Module Index\n\n")
            append("| Module | Status | Source Reference |\n")
            append("| --- | --- | --- |\n")
            for (m in LogosKnowledgeBase.hubModules) {
                append("| ${m.displayName} | ${m.status} | ${m.sourceRefs} |\n")
            }

            append("\n## 2. Core Constants (`ONE = 10^18`)\n\n")
            append("| Name | Exact Value | Role |\n")
            append("| --- | --- | --- |\n")
            for (c in LogosCatalog.constants) {
                append("| `${c.name}` | `${c.exactValue}` | ${c.role} |\n")
            }

            append("\n## 3. Cross-PDF Constant Reconciliation\n\n")
            append("| Constant | Canonical | Variant Note | Legacy X9/X7 | Archive X5 |\n")
            append("| --- | --- | --- | --- | --- |\n")
            for (r in LogosKnowledgeBase.constantReconciliation) {
                append("| `${r.name}` | `${r.canonical}` | ${r.variantNote} | ${r.legacyX9X7} | ${r.summaryX5} |\n")
            }

            append("\n## 4. Control Tables\n\n")
            for (t in LogosKnowledgeBase.controlTables) {
                append("### ${t.title} — *${t.status}*\n\n")
                append("${t.note}\n\n")
                append("| ${t.schemaColumns.joinToString(" | ")} |\n")
                append("| ${t.schemaColumns.joinToString(" | ") { "---" }} |\n")
                if (t.rows.isEmpty()) {
                    append("| ${t.schemaColumns.joinToString(" | ") { "*(reserved)*" }} |\n")
                } else {
                    for (row in t.rows) {
                        append("| ${row.joinToString(" | ")} |\n")
                    }
                }
                append("\n")
            }

            append("## 5. Maturity Matrix (M0–M4)\n\n")
            append("| Code | Title | Scope | Permitted Claim |\n")
            append("| --- | --- | --- | --- |\n")
            for (m in LogosCatalog.maturityMatrix) {
                append("| **${m.code}** | ${m.title} | ${m.scope} | ${m.permittedClaim} |\n")
            }

            append("\n## 6. Source Documents (12 PDFs)\n\n")
            append("| ID | Title | Domain | Scope | Checks |\n")
            append("| --- | --- | --- | --- | --- |\n")
            for (d in LogosCatalog.documents) {
                append("| **${d.id}** | ${d.title} | ${d.domain} | ${d.modules} | ${d.tests} |\n")
            }

            append("\n## 7. Artifact SHA-256 Manifest\n\n")
            append("| Artifact | Bytes | SHA-256 |\n")
            append("| --- | --- | --- |\n")
            for (a in manifest) {
                append("| `${a.id}` | ${a.byteLength} | `${a.sha256}` |\n")
            }
        }

        val jsonBytes = jsonText.toByteArray(Charsets.UTF_8)
        val mdBytes = markdownText.toByteArray(Charsets.UTF_8)
        return ExportSnapshot(
            jsonText = jsonText,
            jsonSha256 = sha256Hex(jsonBytes),
            jsonBytes = jsonBytes.size,
            markdownText = markdownText,
            markdownSha256 = sha256Hex(mdBytes),
            markdownBytes = mdBytes.size,
            manifest = manifest,
            manifestRootSha256 = manifestRootSha256
        )
    }

    fun verifyText(content: String, expectedSha256: String): IntegrityReport {
        val computed = sha256Hex(content.toByteArray(Charsets.UTF_8))
        val cleanExpected = expectedSha256.trim().lowercase()
        return when {
            cleanExpected.isEmpty() -> IntegrityReport(
                valid = false,
                computedSha256 = computed,
                expectedSha256 = "",
                message = "No expected SHA-256 digest provided."
            )
            cleanExpected.length != 64 || !cleanExpected.all { it in '0'..'9' || it in 'a'..'f' } -> IntegrityReport(
                valid = false,
                computedSha256 = computed,
                expectedSha256 = cleanExpected,
                message = "Expected digest must be 64 lowercase hexadecimal characters."
            )
            LogosConstants.constantTimeEquals(
                computed.toByteArray(Charsets.US_ASCII),
                cleanExpected.toByteArray(Charsets.US_ASCII)
            ) -> IntegrityReport(
                valid = true,
                computedSha256 = computed,
                expectedSha256 = cleanExpected,
                message = "INTEGRITY VERIFIED — exact 256-bit SHA-256 match."
            )
            else -> IntegrityReport(
                valid = false,
                computedSha256 = computed,
                expectedSha256 = cleanExpected,
                message = "TAMPER DETECTED — SHA-256 digest mismatch."
            )
        }
    }

    fun tamperOneByte(content: String): String {
        if (content.isEmpty()) return "X"
        val last = content.last()
        val flipped = if (last == 'X') 'Y' else 'X'
        return content.dropLast(1) + flipped
    }
}

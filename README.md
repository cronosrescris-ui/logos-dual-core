# Logos Dual — Deterministic Architecture & Showcase Platform

> *Entropy is a choice. Coherence is a mathematical necessity.*

An Android / Jetpack Compose showcase and verification platform for the **Logos Dual / AXIAL-LOGOS OMEGA** deterministic architecture. All decision-bearing arithmetic runs strictly on arbitrary-precision integers (`BigInteger`) at fixed-point scale `10^18`, with real **SHA-256** and **HMAC-SHA256** verification, canonical length-prefixed serialization, and the **Reverse-Return-to-Null (`L = 0`)** rule — no floating-point decisions, no boolean-as-number coercion, no statistical averages, no randomness, and no wall-clock time inside engine state.

---

## What Is Included

| Section | Purpose |
| --- | --- |
| **Hub** | Landing showcase with the module index (`Logos Scan`, `Logos Dual Endro Scan`, `Logos Dual Shadow Core`, `Logos Dual SDHM`, `Logos 2 la 1` — honestly marked against the 12 attached source PDFs), control tables audit (linguistic & compositional/musical), cross-PDF constant reconciliation, and documentation cards for all 12 source documents. |
| **Core** | Live `X12` Genesis 7-gyroscopic-line engine, pulse `4-6-8-9` wagon chunking, `V16` collision (`11^4 vs 10^4`), `CG1100`, Mirror 33, inverse scaling, `phi`-torsion stability reduction, and Operator 13 convergence gate. |
| **Geometry** | All 9 `X11` schematic motifs, Mobile Origin `O(s)` recalibration, mixed-radix radial addressing, node route `0-9-5-1-2-4-6-8-3-7`, plasma `4:6` confinement coupler, polar dilation thresholds, and scaling invariance (`1x / 10x / 100x`). |
| **Memory** | `X2` SDHM hierarchical memory (`Roulette` / `Calendar` / `/1` Context Locking, `999/1000` integer decay), Adherent Clipboard (`[Pstart]...[Pend]`), append-only `AnchorJournal` with live tamper/drift detection, and `KRN` Dual-Path Kernel. |
| **Security** | `X4` Logos Shield impact converter (`O7 -> O11 -> O8 -> O33 -> O333` with halving ballast flood defense & Sovereignty Lock) and `X8` `V16-CYBER` domain-separated HMAC-SHA256 access control (`KEYPWD-<64 hex>`, `C1–C6` gate, constant-work check). |
| **Domains** | `X6` CFA dual-inverted cones, Inverse Coanda & roly-poly transient model; `X9` Macro-Grid distributed `O(1)` relay mesh, bistatic ellipse & Supreme-Mirror `[33]`; `X7` Endro-Scan VCZ / C.D.R. & `O8` 6-channel combiner; plus an on-device executable self-test suite. |
| **Ask AI** | Offline-first **deterministic local knowledge-base Q&A** over all 12 documents, constants, operators, and honesty boundaries (zero API keys needed). Also supports an **optional HTTPS external proxy endpoint** configured via `LOGOS_QA_ENDPOINT` or user input — never hardcoding an API key in client code. |
| **Export** | Export the complete deterministic rules/tables/documentation bundle as canonical **JSON** or **Markdown** (save via Android SAF or share sheet — zero broad storage permissions), with a live **SHA-256 file integrity verifier** and 1-byte tamper detection demo. |

---

## Quick Start (Local Android Build)

### Prerequisites
- JDK 11 or 17
- Android SDK (`compileSdk 37`, `minSdk 24`) with `ANDROID_SDK_ROOT` configured
- Gradle wrapper (included or auto-provisioned)

### Build & Test Commands

```bash
# Run local JVM unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug
```

> **Note:** Do not create or commit `local.properties` in CI containers where `ANDROID_SDK_ROOT` is already set. Never commit signing keystores or `.env` files containing credentials.

---

## Optional External Q&A Proxy Setup (Zero Client Keys)

By default, **Ask AI about Logos Dual** runs **100% offline** using the deterministic local knowledge base (`LogosKnowledgeBase.kt`).

To connect an optional external HTTPS backend proxy without ever exposing an API key inside the Android APK or GitHub repository:

1. Copy `.env.example` to `.env` (which is git-ignored).
2. Uncomment and set `LOGOS_QA_ENDPOINT` to your own HTTPS proxy URL:
   ```dotenv
   LOGOS_QA_ENDPOINT=https://your-proxy.example.com/qa
   ```
3. Your proxy should accept a JSON `POST` body:
   ```json
   {
     "question": "What is DELTA_ZERO?",
     "mode": "logos-dual-grounded"
   }
   ```
   and return JSON containing an `"answer"` string (and optional `"citations"` string array):
   ```json
   {
     "answer": "...",
     "citations": ["X12", "X11", "X2"]
   }
   ```
4. If the endpoint is empty, non-HTTPS, or unreachable, the app transparently remains in (or falls back to) **Offline Local Deterministic** mode.

---

## Repository Structure

```text
.
├── README.md                          # Project overview, build & proxy setup
├── ARCHITECTURE.md                    # Math contract, cross-PDF constant matrix, M0-M4
├── LICENSE                            # Dual-tier CC BY-NC 4.0 / commercial notice
├── .env.example                       # Optional LOGOS_QA_ENDPOINT placeholder (no keys)
├── .github/workflows/android-ci.yml   # Automated test & debug build workflow
├── docs/
│   ├── MODULES_INDEX.md               # Honest audit of 5 named modules + 12 source PDFs
│   └── RULES_AND_SPEC.md              # Constants, operators, control tables & stress tests
├── app/
│   └── src/main/java/com/example/
│       ├── MainActivity.kt            # Adaptive NavigationBar / NavigationRail shell
│       ├── core/                      # Pure BigInteger engines, KB, export, proxy client
│       └── ui/                        # ViewModel, theme, components, all 8 screens
└── metadata.json                      # Platform display metadata
```

---

## Attribution & Licensing

- **System architecture & structure:** Cristian Popescu (`© 2025–2026 Cristian Popescu`)
- **Code, structuring, audit, verification & rectification (source documents):** Nova, Meta AI assistant (principal code partner)
- **Earlier contributions acknowledged:** Gemini, DeepSeek, Microsoft Copilot
- **Public documentation licence:** Creative Commons Attribution-NonCommercial 4.0 International (**CC BY-NC 4.0**) for documentation and public text only.
- **Architecture licence:** The Logos Dual architecture, its operators, and modules remain under a separate commercial licence from **Cristian Popescu**. See [`LICENSE`](./LICENSE) for full terms.
- **No external certification claimed:** As stated in `A1`, `X2`, `X3`, `X4`, `X6`, `X7`, `X8`, and `X9`, physical, clinical, cryptographic, and hardware performance claims beyond the declared integer models require independent bench validation.

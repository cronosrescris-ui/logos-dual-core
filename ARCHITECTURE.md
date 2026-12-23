# Logos Dual — Architecture Specification

## 1. Core Doctrine & Execution Contract

Logos Dual / AXIAL-LOGOS OMEGA enforces one deterministic rule system across every module:

1. **Single Numeric Domain (`ONE = 10^18`):** All decision-bearing values are exact arbitrary-precision integers (`java.math.BigInteger` in Android/Kotlin) scaled by `10^18`. No floating-point arithmetic, no booleans coerced to numbers, no statistical averages, no pseudo-random draws, and no wall-clock timestamps participate in state decisions.
2. **Reverse-Return-to-Null (`L = 0`):** Every cycle departs from the reference origin under the `RADICAL_0` anchor, traverses its domain operators, and must return cleanly to exact `L = 0`. Failed convergence raises an explicit named refusal (`EPERM`, `EFORGEDSEAL`, `EDIVZERO`, `EINVAL`, `ECAPACITY`) instead of silent rounding or repair.
3. **Punishment of Forgetting (Append-Only Hash Chain):** Memory separates bounded active working state (`Roulette` / `O333` signature in `0..332`) from an immutable append-only archive (`Calendar` / `AnchorJournal`). Records migrate or receive tombstone masks in active context; history is never silently deleted.
4. **Canonical Length-Prefixed Serialization:** Every field entering a SHA-256 or HMAC-SHA256 digest is encoded as an 8-byte big-endian byte length followed by its UTF-8/raw bytes so adjacent fields (such as `"ab" + "c"` vs `"a" + "bc"`) can never collide.
5. **Dual Independent Verification:** Admission requires two independent paths to agree (`Path A` vs `Path B` + external seal), preventing forged seals or single-path manipulation from passing silently.

---

## 2. Cross-PDF Constant Reconciliation Table

Source PDFs across the Logos Dual archive contain **three documented constant variants**. All values are reported verbatim here so auditors and developers can verify every module without ambiguity:

| Constant | Canonical (`X12`, `X11`, `A1`, `X8`, `X6`, `X4`, `X3`, `X2`) | Variant Note (`X3`, `X4`, `X2`) | Legacy (`X9`, `X7` tables) | Archive Summary (`X5`) |
| --- | --- | --- | --- | --- |
| `ONE` | `10^18` | `10^18` | `10^18` | `10^18` |
| `PHI` | `1618033988749894848` | `1618033988749894848` | `1618033988749894848` | `1618033988749894848` |
| `DELTA_ZERO` | `3105620015141858` (`floor(phi^-12 * 10^18)`) | `3105620015141858` | `3139209939524` | `118033988749894848` (`phi - 1.5`) |
| `RADICAL_0` | `55728090000841209` (`isqrt(DELTA_ZERO * ONE)`) | `55728090000841214` (`floor(phi^-6 * 10^18)`, +5 units) | `X7`: `1771781572182` / `X9`: `1771781572182079` | `1414213562373095048` (`sqrt(2)`) |
| `PI_SCALED` | `3141592653589793238` | `3141592653589793238` | `X9`: `3141592653589793238` | — |

> This application uses the canonical rectified constants (`DELTA_ZERO = 3105620015141858`, `RADICAL_0 = 55728090000841209`) in its primary engine and explicitly documents the `+5` `RADICAL_0` variant (`55728090000841214`) as well as the legacy `X9`/`X7` and `X5` table values.

---

## 3. Application Layers

```text
app/src/main/java/com/example/
├── core/
│   ├── LogosConstants.kt           # 10^18 BigInteger primitives, canon(), SHA-256/HMAC, catalog
│   ├── GyroscopicEngine.kt         # X12 7-line gyroscopic pipeline, AnchorJournal, Op12/13
│   ├── GeometryEngines.kt          # X11 MobileOrigin/Plasma, X6 CFA/Coanda/Roly-Poly, X9, X7
│   ├── MemoryAndSecurityEngines.kt # X2 SDHM/CFA-U2, KRN Dual-Path, X4 Shield, X8 V16-CYBER
│   ├── SelfTestRunner.kt           # Executable on-device deterministic boundary test suite
│   ├── LogosKnowledgeBase.kt       # Offline deterministic Q&A engine (pure integer scoring)
│   ├── LogosExportBundle.kt        # Canonical JSON/Markdown bundle export + SHA-256 verifier
│   └── LogosQaProxyClient.kt       # Optional HTTPS-only external Q&A proxy (no client keys)
├── ui/
│   ├── LogosViewModel.kt           # StateFlow coordinator for all 8 screens
│   ├── components/                 # Reusable M3 precision instrumentation components
│   ├── theme/                      # Color palette, local fonts (Space Grotesk, Inter, JB Mono)
│   └── screens/                    # Hub, Core, Geometry, Memory, Security, Domains, AskAi, Export
└── MainActivity.kt                 # Edge-to-edge scaffold with adaptive NavigationBar / Rail
```

---

## 4. Maturity Matrix (`M0`–`M4`, Non-Mixing Rule)

| Level | Title | Scope | Permitted Claim | Strictly Forbidden |
| --- | --- | --- | --- | --- |
| **M0** | Specification | Invariants (`10^18`, `L=0`), ordering, ledger, refusals | Defined as a structural rule or admission contract. | Presenting as physical proof or measured performance. |
| **M1** | Formal / Code | Arithmetic, seals/hashes, boundary tests, determinism | Holds across tested cases and invariants. | Generalizing to unobserved real environments. |
| **M2** | Coupled Model | Cross-layer linkage (`Kernel <-> SDHM <-> Shield`) in simulation | Flow and isolation behave coherently in the current model. | Claiming identical empirical guarantees across all domains. |
| **M3** | Bench Validated | Real measurements, friction, seals, pressure, signals | Confirmed on stand under conditions X with limits Y. | Hiding deviations, drift, or test conditions. |
| **M4** | Hypothesis | IRU / V7–8, extreme extrapolations | Theoretical framework / open working hypothesis. | Mixing with verified facts as proven. |

---

## 5. Offline Q&A & Portability Architecture

- **Deterministic Local Search (`LogosKnowledgeBase`):** Tokenizes user queries and knowledge entries into lowercase alphanumeric words, filters common stopwords, and scores matches using **exact integer token-overlap counts** (no embeddings, no floats, no randomness, no probabilities). Ties break deterministically by entry order. Queries with zero token hits return an explicit refusal instead of hallucinating.
- **Optional External Proxy (`LogosQaProxyClient`):** Only accepts valid `https://` URLs (rejects `http://`, blank strings, and malformed hosts). Contains zero hardcoded API keys. Reads `LOGOS_QA_ENDPOINT` only if provided at build time via `.env` or entered explicitly by the user at runtime.
- **Export & Integrity Verifier (`LogosExportBundle`):** Produces canonical deterministic JSON and Markdown representations of all constants, named modules, control table audit slots, M0–M4 rules, and the 12-document index. Every individual artifact and full bundle text is sealed with SHA-256 and verified byte-for-byte inside the app. Uses Android Storage Access Framework (`CreateDocument`) and `ACTION_SEND` — zero broad storage permissions required.

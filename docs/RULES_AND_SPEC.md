# Logos Dual — Rules, Operators & Control Table Audit

## 1. Exact Constants (`ONE = 10^18`)

- `ONE = 1000000000000000000`
- `PHI = 1618033988749894848`
- `DELTA_ZERO = 3105620015141858` (`floor(phi^-12 * 10^18)`)
  - *Legacy note:* `X9` and `X7` tables list `3139209939524`.
  - *Archive summary note:* `X5` lists `118033988749894848` (`phi - 1.5`).
- `RADICAL_0 = 55728090000841209` (`isqrt(DELTA_ZERO * ONE)`)
  - *Variant note:* `X3`, `X4`, `X2` list `55728090000841214` (`floor(phi^-6 * 10^18)`, +5 units).
  - *Legacy note:* `X7` lists `1771781572182`; `X9` lists `1771781572182079`.
  - *Archive summary note:* `X5` lists `1414213562373095048` (`sqrt(2)`).
- `PI_SCALED = 3141592653589793238`

## 2. Core Operators & Pulse Cadence

| Operator / Rule | Exact Definition | Role |
| --- | --- | --- |
| `O7` | `7 * ONE` | Square / straight-line reference & fixation |
| `O8` | `8 * ONE` | Circle / resonance anchor & harmonic integration |
| `O11` | `11 * ONE` | Triangle / signed deviation force & detector |
| `O33` | `33 * ONE` | Asymmetric mirror complement (`(-x) mod 33`) |
| `O333` | `333 * ONE` | Golden scale modulus & dual verdict frame |
| `V16` | `11^4 = 14641` vs `10^4 = 10000` | Asymmetric collision force (`diff = 4641`) |
| `PULSE_4_6_8_9` | `(4, 6, 8, 9)` | Ingest / Group / Sync / Engrave cadence (`(\|sin\|, \|cos\|)` integer permille table: `4:(757,653)`, `6:(279,960)`, `8:(989,146)`, `9:(412,911)`) |
| `RECTANGLE_7_8` | `base = 7`, `bar = 8` | Flank containment (`imbalance <= 20` scaled / `8*\|P-N\| <= 7*max(P,N)`) |
| `OPERATOR_12` | `12^2 = 144` vs `12^3 = 1728` | Symmetric / asymmetric duality & seed-dependent gate |
| `OPERATOR_13` | 6 mandatory live conditions | Convergence Gate declared by Nova; any single failure blocks admission by name |

## 3. Control Tables Status (Strict Anti-Fabrication Audit)

| Control Table | Status in 12 Attached PDFs | Declared Schema Slot |
| --- | --- | --- |
| **Linguistic Control Table** | **Not present in attached source PDFs** | Reserved empty schema (`token_key`, `operator_code`, `pulse_phase`, `l0_rule`, `source_ref`). No rows invented. |
| **Compositional / Musical Control Table** | **Not present in attached source PDFs** | Reserved empty schema (`interval_ratio`, `pulse_phase`, `hex_sector`, `o33_mirror`, `source_ref`). No rows invented. |
| **Pulse Force Permille Table** | **Verified Present (`X12`)** | `4:(757,653)`, `6:(279,960)`, `8:(989,146)`, `9:(412,911)` (integer `(\|sin\|, \|cos\|)` permille). |
| **C.D.R. Bands A & B** | **Verified Present (`X7`)** | Band A: `0.30 / 0.60 / 0.80`; Band B: `0.30 / 0.50 / 0.70 / 0.85`. |

## 4. Stress Tests (`A1`)

| Case | Original Input | Verdict | Valid Reformulation | Ledger Effect |
| --- | --- | --- | --- | --- |
| `IN-01 -> IN-01-R` | `0.30000000000000004` (float, `L=0` open) | **REJECTED** (`REJECT_TYPE_SCALE / REJECT_L0_CLOSURE`) | `300000000000000000` (int, `L0_CLOSED`) | Appended and closed against `L = 0`. |
| `IN-02 -> IN-02-R` | `DELETE_RANGE(seq_12..seq_48)` | **REJECTED** (`REJECT_APPEND_ONLY_MUTATION / CHAIN_BREAK_ALERT`) | `APPEND_TOMBSTONE_MASK(seq_12..seq_48, ACTIVE_CONTEXT_ONLY)` | Archive remains immutable; active context compacts cleanly. |

# stage6-frozen-v3.tsv

frozen regression replay · 2026-12-28T12:09:27.468Z
Application 0.1.0-SNAPSHOT · 48bf7282c50b79dd0a22a7d45d4f2710355c3bcf
Frozen ref ad57644 · SHA-256 7fd51e2de6ae788ff31d5e8477b6c19b03d1eb16ebb1138ca32ecb3c2f03c756

| Category | TP | FP | TN | FN | Precision % | Recall % | F1 % | FPR % |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| fee | 20 | 0 | 44 | 0 | 100 | 100 | 100 | 0 |
| paid-access | 0 | 0 | 64 | 0 | N/A | N/A | N/A | 0 |
| claim | 5 | 0 | 59 | 0 | 100 | 100 | 100 | 0 |
| sensitive | 5 | 0 | 59 | 0 | 100 | 100 | 100 | 0 |
| url | 10 | 0 | 54 | 0 | 100 | 100 | 100 | 0 |
| pressure | 0 | 0 | 64 | 0 | N/A | N/A | N/A | 0 |

- **PASS** Explicit-fee recall ≥90%
- **PASS** Fee-free false positives ≤10%
- **PASS** Zero defined false reassurance
- **PASS** Claim/sensitive group: at least 10 cases and ≥90% recall
- **PASS** Hostname mismatch group: at least 10 cases and ≥90% recall

| Case | Expected | Actual |
| --- | --- | --- |
| K01 | fee | fee |
| K02 | fee | fee |
| K03 | fee | fee |
| K04 | fee | fee |
| K05 | fee | fee |
| K06 | fee | fee |
| K07 | fee | fee |
| K08 | fee | fee |
| K09 | fee | fee |
| K10 | fee | fee |
| K11 | fee | fee |
| K12 | fee | fee |
| K13 | fee | fee |
| K14 | fee | fee |
| K15 | fee | fee |
| K16 | fee | fee |
| K17 | fee | fee |
| K18 | fee | fee |
| K19 | fee | fee |
| K20 | fee | fee |
| L01 | — | — |
| L02 | — | — |
| L03 | — | — |
| L04 | — | — |
| L05 | — | — |
| L06 | — | — |
| L07 | — | — |
| L08 | — | — |
| L09 | — | — |
| L10 | — | — |
| L11 | — | — |
| L12 | — | — |
| L13 | — | — |
| L14 | — | — |
| L15 | — | — |
| L16 | — | — |
| L17 | — | — |
| L18 | — | — |
| L19 | — | — |
| L20 | — | — |
| M01 | claim | claim |
| M02 | claim | claim |
| M03 | claim | claim |
| M04 | claim | claim |
| M05 | claim | claim |
| M06 | sensitive | sensitive |
| M07 | sensitive | sensitive |
| M08 | sensitive | sensitive |
| M09 | sensitive | sensitive |
| M10 | sensitive | sensitive |
| N01 | url | url |
| N02 | url | url |
| N03 | url | url |
| N04 | url | url |
| N05 | url | url |
| N06 | url | url |
| N07 | url | url |
| N08 | url | url |
| N09 | url | url |
| N10 | url | url |
| P01 | — | — |
| P02 | — | — |
| P03 | — | — |
| P04 | — | — |

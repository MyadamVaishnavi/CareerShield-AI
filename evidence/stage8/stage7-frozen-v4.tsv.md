# stage7-frozen-v4.tsv

frozen regression replay · 2026-12-28T12:09:27.646Z
Application 0.1.0-SNAPSHOT · 48bf7282c50b79dd0a22a7d45d4f2710355c3bcf
Frozen ref 7d6154c · SHA-256 2dc36ed3408e1be5fb6a92d7e9522ffc0874e2fea7814d3b68ec652b87c52454

| Category | TP | FP | TN | FN | Precision % | Recall % | F1 % | FPR % |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| fee | 2 | 1 | 21 | 0 | 66.67 | 100 | 80 | 4.55 |
| paid-access | 4 | 0 | 17 | 3 | 100 | 57.14 | 72.73 | 0 |
| claim | 3 | 0 | 20 | 1 | 100 | 75 | 85.71 | 0 |
| sensitive | 0 | 0 | 24 | 0 | N/A | N/A | N/A | 0 |
| url | 0 | 0 | 24 | 0 | N/A | N/A | N/A | 0 |
| pressure | 1 | 0 | 19 | 4 | 100 | 20 | 33.33 | 0 |

- **NOT_ASSESSED** Explicit-fee recall ≥90%
- **PASS** Fee-free false positives ≤10%
- **PASS** Zero defined false reassurance
- **NOT_ASSESSED** Claim/sensitive group: at least 10 cases and ≥90% recall
- **NOT_ASSESSED** Hostname mismatch group: at least 10 cases and ≥90% recall

| Case | Expected | Actual |
| --- | --- | --- |
| S01 | paid-access | paid-access |
| S02 | paid-access | paid-access |
| S03 | paid-access | fee |
| S04 | paid-access | — |
| S05 | claim, paid-access | claim, paid-access |
| S06 | paid-access | — |
| S07 | fee, pressure | fee |
| S08 | pressure | pressure |
| S09 | pressure | — |
| S10 | pressure | — |
| S11 | — | — |
| S12 | — | — |
| S13 | — | — |
| S14 | — | — |
| S15 | — | — |
| S16 | — | — |
| S17 | — | — |
| S18 | claim | — |
| S19 | claim | claim |
| S20 | claim | claim |
| S21 | — | — |
| S22 | — | — |
| S23 | fee, pressure | fee |
| S24 | paid-access | paid-access |

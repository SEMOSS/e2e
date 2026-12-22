# E2E code coverage results

Coverage of the application code reached by one full run of the e2e suite (`./mvnw test`, all group suites),
measured as described in [../README.md](../README.md).

| | |
|---|---|
| Run | 2026-12-22, 34.5 minutes, local Tomcat 11 (Windows) |
| e2e | `major-overhaul-2` at `7ae5d41e` |
| Semoss | `dev` at `d9149a639` (2026-11-20) |
| Monolith | `dev` at `43d91d98` (2026-11-19) |
| semoss-ui | `dev` at `49c45ecbf` (2026-11-20), `packages/client` |
| Tests | 253 run: 107 passed, 8 failed, 46 errors, 92 skipped |

Failed and skipped tests still count the code they reached before stopping, so these numbers are a floor.
Most errors came from what this server lacks: no working LLM behind the model catalog (all playground
chat tests), app templates missing from the Template Catalog (most template tests skipped themselves),
and no BI app, Terminal app or cloud function backends.

## Summary

| Code | Lines | Branches | Methods / functions |
|---|---|---|---|
| **Backend**: Semoss + Monolith (`prerna.*`, JaCoCo) | **13.2%** (41,794 / 315,935) | 8.8% (12,905 / 146,062) | 17.7% (6,442 / 36,354) |
| **Frontend**: semoss-ui client and libs (Istanbul) | **38.7%** (16,786 / 43,329) | 28.8% (8,942 / 31,008) | 31.0% (3,868 / 12,482) |

## Backend lines by package

| Package | Covered | Total | % |
|---|---|---|---|
| `prerna.reactor` | 10,002 | 100,062 | 10.0% |
| `prerna.engine` | 4,414 | 37,751 | 11.7% |
| `prerna.util` | 4,435 | 27,055 | 16.4% |
| `prerna.collaboration` | 7 | 23,755 | 0.0% |
| `prerna.auth` | 7,297 | 23,189 | 31.5% |
| `prerna.sablecc2` (Pixel language) | 5,202 | 21,510 | 24.2% |
| `prerna.query` | 2,554 | 14,631 | 17.5% |
| `prerna.io` | 29 | 14,296 | 0.2% |
| `prerna.semoss` | 1,234 | 11,857 | 10.4% |
| `prerna.ds` | 1,027 | 7,247 | 14.2% |
| `prerna.om` | 821 | 3,715 | 22.1% |
| `prerna.cluster` | 74 | 2,967 | 2.5% |
| `prerna.web` | 583 | 2,885 | 20.2% |
| `prerna.usertracking` | 498 | 2,679 | 18.6% |

## Frontend lines by folder

| Folder | Covered | Total | % |
|---|---|---|---|
| `packages/client/src/components` | 8,616 | 22,651 | 38.0% |
| `packages/client/src/features` | 1,511 | 4,582 | 33.0% |
| `libs/shared/src` | 1,710 | 4,577 | 37.4% |
| `packages/client/src/pages` | 2,049 | 4,128 | 49.6% |
| `libs/workbench/src` | 917 | 1,820 | 50.4% |
| `packages/client/src/stores` | 356 | 1,539 | 23.1% |
| `packages/client/src/api` | 667 | 1,510 | 44.2% |
| `libs/panels/src` | 303 | 1,193 | 25.4% |
| `packages/client/src/utility` | 169 | 464 | 36.4% |
| `libs/utility/src` | 191 | 446 | 42.8% |
| `packages/client/src/hooks` | 206 | 282 | 73.0% |

## Files

- [backend/jacoco.csv](backend/jacoco.csv): JaCoCo counters for every `prerna.*` class (lines, branches,
  instructions, methods, complexity).
- [frontend/lcov.info](frontend/lcov.info): Istanbul coverage for every semoss-ui source file, in lcov format,
  with paths relative to the semoss-ui repo root. IDE coverage views and most coverage tools can load it.

The browsable HTML reports (about 220 MB, with a copy of every source file) are not committed: regenerate them
with `coverage/backend-coverage.ps1 report` and `coverage/ui-coverage.ps1 report` after a measured run.

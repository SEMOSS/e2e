# E2E code coverage results

Coverage of the application code reached by a full run of the e2e suite (`./mvnw test`, all group suites) plus a
second run of the documentation suite, merged into one result. Measured as described in [../README.md](../README.md).

| | |
|---|---|
| Runs | 2026-12-22, local Tomcat 11 (Windows): full suite (34.5 minutes), then `DocumentationGroupSuite` alone |
| e2e | `major-overhaul-2` at `7ae5d41e` |
| Semoss | `dev` at `d9149a639` (2026-11-20) |
| Monolith | `dev` at `43d91d98` (2026-11-19) |
| semoss-ui | `dev` at `49c45ecbf` (2026-11-20), `packages/client` |
| Full suite | 253 run: 107 passed, 8 failed, 46 errors, 92 skipped (includes the 28 documentation tests, all skipped) |
| Documentation run | 31 run: 23 passed, 4 failed, 4 errors, 0 skipped |

In the full suite the documentation tests skip themselves because the server version equals `current_version`.
The second run set the environment variable `current_version=coverage-docs-run` so they ran; `.env.defaults` was
not changed. They added little (13.2% → 13.3% backend lines, 38.7% → 40.4% frontend lines), since they walk
pages the other tests already reach.

Failed and skipped tests still count the code they reached before stopping, so these numbers are a floor.
Most errors came from what this server lacks: no working LLM behind the model catalog (all playground
chat tests), app templates missing from the Template Catalog (most template tests skipped themselves),
and no BI app, Terminal app or cloud function backends.

## Summary

| Code | Lines | Branches | Methods / functions |
|---|---|---|---|
| **Backend**: Semoss + Monolith (`prerna.*`, JaCoCo) | **13.3%** (42,057 / 315,935) | 8.9% (13,004 / 146,062) | 17.8% (6,480 / 36,354) |
| **Frontend**: semoss-ui client and libs (Istanbul) | **40.4%** (17,500 / 43,329) | 30.0% (9,298 / 31,008) | 32.8% (4,090 / 12,482) |

## Backend lines by package

| Package | Covered | Total | % |
|---|---|---|---|
| `prerna.reactor` | 10,093 | 100,062 | 10.1% |
| `prerna.engine` | 4,524 | 37,751 | 12.0% |
| `prerna.util` | 4,472 | 27,055 | 16.5% |
| `prerna.collaboration` | 7 | 23,755 | 0.0% |
| `prerna.auth` | 7,302 | 23,189 | 31.5% |
| `prerna.sablecc2` (Pixel language) | 5,204 | 21,510 | 24.2% |
| `prerna.query` | 2,554 | 14,631 | 17.5% |
| `prerna.io` | 29 | 14,296 | 0.2% |
| `prerna.semoss` | 1,234 | 11,857 | 10.4% |
| `prerna.ds` | 1,036 | 7,247 | 14.3% |
| `prerna.om` | 825 | 3,715 | 22.2% |
| `prerna.cluster` | 74 | 2,967 | 2.5% |
| `prerna.web` | 583 | 2,885 | 20.2% |
| `prerna.usertracking` | 498 | 2,679 | 18.6% |

## Frontend lines by folder

| Folder | Covered | Total | % |
|---|---|---|---|
| `packages/client/src/components` | 9,310 | 22,651 | 41.1% |
| `packages/client/src/features` | 1,511 | 4,582 | 33.0% |
| `libs/shared/src` | 1,714 | 4,577 | 37.4% |
| `packages/client/src/pages` | 2,053 | 4,128 | 49.7% |
| `libs/workbench/src` | 920 | 1,820 | 50.5% |
| `packages/client/src/stores` | 360 | 1,539 | 23.4% |
| `packages/client/src/api` | 667 | 1,510 | 44.2% |
| `libs/panels/src` | 304 | 1,193 | 25.5% |
| `packages/client/src/utility` | 173 | 464 | 37.3% |
| `libs/utility/src` | 191 | 446 | 42.8% |
| `packages/client/src/hooks` | 206 | 282 | 73.0% |

## Files

- [backend/jacoco.csv](backend/jacoco.csv): JaCoCo counters for every `prerna.*` class (lines, branches,
  instructions, methods, complexity).
- [frontend/lcov.info](frontend/lcov.info): Istanbul coverage for every semoss-ui source file, in lcov format,
  with paths relative to the semoss-ui repo root. IDE coverage views and most coverage tools can load it.

The browsable HTML reports (about 220 MB, with a copy of every source file) are not committed: regenerate them
with `coverage/backend-coverage.ps1 report` and `coverage/ui-coverage.ps1 report` after a measured run.

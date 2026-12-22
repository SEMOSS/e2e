# Code coverage from the e2e tests

Measures how much of the application the e2e tests exercise:

| Code | Repo | Tool | Report |
|------|------|------|--------|
| Backend (`prerna.*`) | Semoss + Monolith | JaCoCo agent inside Tomcat | `target/backend-coverage/report/html/index.html` |
| Frontend (`packages/client`, `libs/*`) | semoss-ui | Istanbul (`vite-plugin-istanbul`) | `target/ui-coverage/report/index.html` |

Only code the tests drive is counted: anything else that happens on the server or in the browser while
measuring (someone clicking around, another test run) counts too, so measure on a server nobody else uses.

The scripts assume the local layout (`C:\workspace\...`, Tomcat 11 on port 9090); every path is a parameter
(`Get-Help .\coverage\backend-coverage.ps1 -Detailed`). Windows blocks unsigned scripts by default, so run
them with `powershell -ExecutionPolicy Bypass -File ...` as below (this affects only that one command).

## One-time setup

1. **JaCoCo**: `C:\workspace\tools\jacoco\jacocoagent.jar` and `jacococli.jar` (JaCoCo 0.8.16, from Maven Central:
   `org.jacoco:org.jacoco.agent:<v>:jar:runtime` and `org.jacoco:org.jacoco.cli:<v>:jar:nodeps`).
2. **Tomcat**: `bin\setenv.bat` adds the agent when the variable `SEMOSS_COVERAGE` is `true`:
   ```bat
   if /i "%SEMOSS_COVERAGE%"=="true" (
     set "CATALINA_OPTS=%CATALINA_OPTS% -javaagent:C:\workspace\tools\jacoco\jacocoagent.jar=output=tcpserver,address=127.0.0.1,port=6300,includes=prerna.*"
   )
   ```
   The agent keeps its counters in memory and serves them on 127.0.0.1:6300, so a run is measured without
   restarting Tomcat (reset before, dump after).
3. **semoss-ui**: `packages/client` has the dev dependency `vite-plugin-istanbul`, and its `vite.config.ts`
   adds the plugin only when `SEMOSS_UI_COVERAGE=true`. A normal build is unchanged.

## Measuring a run

```powershell
# 1. Start Tomcat with the agent (in its own window; stop it with Ctrl+C)
$env:SEMOSS_COVERAGE='true'; C:\workspace\tools\apache-tomcat-11.0.27\bin\catalina.bat run

# 2. Build the UI with coverage counters (about a minute), then clear old data
powershell -ExecutionPolicy Bypass -File .\coverage\ui-coverage.ps1 build
powershell -ExecutionPolicy Bypass -File .\coverage\ui-coverage.ps1 clean
powershell -ExecutionPolicy Bypass -File .\coverage\backend-coverage.ps1 reset

# 3. Run the e2e tests with UI_COVERAGE=true (or put UI_COVERAGE=true in .env.local)
$env:UI_COVERAGE='true'; .\mvnw test

# 4. Collect and report
powershell -ExecutionPolicy Bypass -File .\coverage\backend-coverage.ps1 dump
powershell -ExecutionPolicy Bypass -File .\coverage\backend-coverage.ps1 report
powershell -ExecutionPolicy Bypass -File .\coverage\ui-coverage.ps1 report

# 5. When done measuring: normal UI build again, and Tomcat without the agent
powershell -ExecutionPolicy Bypass -File .\coverage\ui-coverage.ps1 build-normal
```

Any subset of tests works the same way (`.\mvnw test -Dtest=HomePageTests`, a group suite, the IDE).

## How it works

- **Backend**: the JaCoCo agent records every `prerna.*` line Tomcat runs. `dump` copies the counters to
  `target/backend-coverage/jacoco.exec`; `report` matches them against the classes deployed in Tomcat
  (`webapps/Monolith/WEB-INF/classes` and the `prerna` classes in `WEB-INF/lib/semoss-*-shaded-dependencies.jar`)
  and the sources in `C:\workspace\Semoss\src` and `C:\workspace\Monolith\src`. Rebuild and redeploy before
  measuring if those checkouts changed, or the highlighted source lines will not match.
- **Frontend**: the instrumented build keeps counters in `window.__coverage__`. With `UI_COVERAGE=true` the e2e
  framework (`aicore.framework.UiCoverage`) saves them as JSON in `target/ui-coverage/.nyc_output` when a test's
  pages close, when helper code closes a popup tab, and (best effort) when a full page load replaces a document.
  `report` merges them with `nyc` and maps them back to the TypeScript sources.
- Reports also come as `jacoco.xml` / `jacoco.csv` and `lcov.info`, for CI or tools such as SonarQube.

## Limits

- Python that Semoss runs (`py/`) and the other UI packages (playground, terminal, ...) are not measured.
- Counters of a document replaced by a full page load are saved during unload, which the browser may cut short;
  such a page's coverage can be missing. Single-page navigation inside the app is not affected.
- The instrumented UI is bigger and slower: never deploy it anywhere real.

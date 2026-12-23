<#
.SYNOPSIS
  Istanbul code coverage of semoss-ui (the client app) from an e2e run.

.DESCRIPTION
    build        - build the client with Istanbul counters (SEMOSS_UI_COVERAGE=true) into the dist Tomcat serves
    build-normal - rebuild the client without them (do this when you are done measuring)
    clean        - delete the collected counters (run before the e2e tests)
    report       - merge the counters the tests saved and build HTML, lcov and text-summary reports

  The e2e tests save the counters only when UI_COVERAGE=true (in .env.local or the environment); they land in
  target\ui-coverage\.nyc_output, one JSON file per browser page.

.EXAMPLE
  .\coverage\ui-coverage.ps1 build
  .\coverage\ui-coverage.ps1 clean
  $env:UI_COVERAGE='true'; mvn test ...
  .\coverage\ui-coverage.ps1 report
#>
param(
	[Parameter(Mandatory = $true, Position = 0)]
	[ValidateSet('build', 'build-normal', 'clean', 'report')]
	[string]$Action,

	[string]$UiRepo = 'C:\workspace\tools\apache-tomcat-11.0.27\webapps\SemossWeb',
	[string]$OutDir = ''
)

$ErrorActionPreference = 'Stop'

# Windows PowerShell 5.1 leaves $PSScriptRoot empty in param defaults, so the default is set here
if (-not $OutDir) { $OutDir = Join-Path $PSScriptRoot '..\target\ui-coverage' }

New-Item -ItemType Directory -Force $OutDir | Out-Null
$OutDir  = (Resolve-Path $OutDir).Path
$nycData = Join-Path $OutDir '.nyc_output'

function Invoke-ClientBuild([bool]$instrumented) {
	$previous = $env:SEMOSS_UI_COVERAGE
	$env:SEMOSS_UI_COVERAGE = if ($instrumented) { 'true' } else { '' }
	try {
		Push-Location (Join-Path $UiRepo 'packages\client')
		pnpm run build:dev
		if ($LASTEXITCODE -ne 0) { throw "Client build failed (exit $LASTEXITCODE)" }
	} finally {
		Pop-Location
		$env:SEMOSS_UI_COVERAGE = $previous
	}
}

switch ($Action) {
	'build' {
		Invoke-ClientBuild $true
		Write-Host "Instrumented client built. Reload the browser; run the tests with UI_COVERAGE=true."
	}
	'build-normal' {
		Invoke-ClientBuild $false
		Write-Host "Normal client built (no coverage counters)."
	}
	'clean' {
		Remove-Item $nycData -Recurse -Force -ErrorAction SilentlyContinue
		Write-Host "Collected UI coverage deleted."
	}
	'report' {
		$files = @(Get-ChildItem $nycData -Filter '*.json' -ErrorAction SilentlyContinue)
		if ($files.Count -eq 0) { throw "No coverage in $nycData. Was the client built with 'build' and the tests run with UI_COVERAGE=true?" }
		$report = Join-Path $OutDir 'report'
		Remove-Item $report -Recurse -Force -ErrorAction SilentlyContinue
		# --cwd: the counters hold paths relative to the UI repo, where the sources are read from
		npx --yes nyc@17 report --cwd $UiRepo --temp-dir $nycData --report-dir $report `
			--exclude-after-remap=false --reporter=html --reporter=lcov --reporter=text-summary
		if ($LASTEXITCODE -ne 0) { throw "nyc report failed (exit $LASTEXITCODE)" }
		Write-Host "Report ($($files.Count) page snapshots merged): $(Join-Path $report 'index.html')"
	}
}

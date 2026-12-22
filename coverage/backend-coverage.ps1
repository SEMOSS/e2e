<#
.SYNOPSIS
  JaCoCo code coverage of Semoss + Monolith (the prerna.* classes running in Tomcat) from an e2e run.

.DESCRIPTION
  Tomcat must be started with the JaCoCo agent in tcpserver mode (SEMOSS_COVERAGE=true, see README.md).
    reset  - zero the agent's counters (run right before the e2e tests)
    dump   - fetch the counters into <OutDir>\jacoco.exec (run right after the e2e tests)
    report - build HTML, XML and CSV reports from that .exec file into <OutDir>\report

  The report uses the classes actually deployed in Tomcat (Monolith's WEB-INF\classes and the prerna classes in
  WEB-INF\lib\semoss-*-shaded-dependencies.jar), so it always matches what ran, and the sources of the Semoss
  and Monolith checkouts. If those checkouts have moved on since the deploy, line highlighting may be off.

.EXAMPLE
  .\coverage\backend-coverage.ps1 reset
  mvn test ...
  .\coverage\backend-coverage.ps1 dump
  .\coverage\backend-coverage.ps1 report
#>
param(
	[Parameter(Mandatory = $true, Position = 0)]
	[ValidateSet('reset', 'dump', 'report')]
	[string]$Action,

	[string]$JacocoDir    = 'C:\workspace\tools\jacoco',
	[string]$TomcatDir    = 'C:\workspace\tools\apache-tomcat-11.0.27',
	[string]$SemossSrc    = 'C:\workspace\Semoss\src',
	[string]$MonolithSrc  = 'C:\workspace\Monolith\src',
	[string]$AgentAddress = '127.0.0.1',
	[int]   $AgentPort    = 6300,
	[string]$OutDir       = ''
)

$ErrorActionPreference = 'Stop'

# Windows PowerShell 5.1 leaves $PSScriptRoot empty in param defaults, so the default is set here
if (-not $OutDir) { $OutDir = Join-Path $PSScriptRoot '..\target\backend-coverage' }

$cli = Join-Path $JacocoDir 'jacococli.jar'
if (-not (Test-Path $cli)) { throw "JaCoCo CLI not found at $cli (see coverage/README.md, step 1)" }

$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' } else { 'java' }
New-Item -ItemType Directory -Force $OutDir | Out-Null
$OutDir = (Resolve-Path $OutDir).Path
$exec   = Join-Path $OutDir 'jacoco.exec'

function Invoke-Jacoco([string[]]$cliArgs) {
	& $java -jar $cli @cliArgs
	if ($LASTEXITCODE -ne 0) {
		$hint = if ($cliArgs[0] -eq 'dump') { ' Is Tomcat running with SEMOSS_COVERAGE=true?' } else { '' }
		throw "jacococli $($cliArgs[0]) failed (exit $LASTEXITCODE).$hint"
	}
}

switch ($Action) {
	'reset' {
		# --reset after a dump zeroes the counters; the dumped data goes to a throwaway file
		$scratch = Join-Path $OutDir 'discarded-before-reset.exec'
		Invoke-Jacoco @('dump', '--address', $AgentAddress, '--port', "$AgentPort", '--destfile', $scratch, '--reset', '--quiet')
		Remove-Item $scratch -ErrorAction SilentlyContinue
		Write-Host "Coverage counters reset. Run the e2e tests, then: backend-coverage.ps1 dump"
	}
	'dump' {
		# no --append: each dump replaces the previous one, so a report reflects one run
		Remove-Item $exec -ErrorAction SilentlyContinue
		Invoke-Jacoco @('dump', '--address', $AgentAddress, '--port', "$AgentPort", '--destfile', $exec)
		Write-Host "Coverage written to $exec. Next: backend-coverage.ps1 report"
	}
	'report' {
		if (-not (Test-Path $exec)) { throw "No $exec yet: run backend-coverage.ps1 dump first" }

		$webInf          = Join-Path $TomcatDir 'webapps\Monolith\WEB-INF'
		$monolithClasses = Join-Path $webInf 'classes'
		$semossJar       = Get-ChildItem (Join-Path $webInf 'lib') -Filter 'semoss-*-shaded-dependencies.jar' | Select-Object -First 1
		if (-not $semossJar) { throw "No semoss-*-shaded-dependencies.jar in $webInf\lib" }

		# only the prerna classes of the shaded jar: the rest are third-party libraries
		$semossClasses = Join-Path $OutDir 'classes\semoss'
		Remove-Item $semossClasses -Recurse -Force -ErrorAction SilentlyContinue
		New-Item -ItemType Directory -Force $semossClasses | Out-Null
		Add-Type -AssemblyName System.IO.Compression.FileSystem
		$zip = [System.IO.Compression.ZipFile]::OpenRead($semossJar.FullName)
		try {
			foreach ($entry in $zip.Entries) {
				if ($entry.FullName -like 'prerna/*.class') {
					$target = Join-Path $semossClasses $entry.FullName
					New-Item -ItemType Directory -Force (Split-Path $target) | Out-Null
					[System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $target, $true)
				}
			}
		} finally {
			$zip.Dispose()
		}

		$report = Join-Path $OutDir 'report'
		Remove-Item $report -Recurse -Force -ErrorAction SilentlyContinue
		New-Item -ItemType Directory -Force $report | Out-Null
		Invoke-Jacoco @('report', $exec,
			'--classfiles', $monolithClasses, '--classfiles', $semossClasses,
			'--sourcefiles', $SemossSrc, '--sourcefiles', $MonolithSrc,
			'--name', 'Semoss + Monolith coverage from the e2e tests',
			'--html', (Join-Path $report 'html'),
			'--xml',  (Join-Path $report 'jacoco.xml'),
			'--csv',  (Join-Path $report 'jacoco.csv'))
		Write-Host "Report: $(Join-Path $report 'html\index.html')"
	}
}

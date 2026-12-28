param([switch]$OfflineMaven)
$ErrorActionPreference = 'Stop'
$run = Join-Path 'target/automation' ('release-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $run | Out-Null
$commands = [System.Collections.Generic.List[object]]::new()

function Invoke-Recorded([string]$program, [string[]]$arguments) {
    $started = [datetime]::UtcNow.ToString('o')
    $execution = Get-Command $program -ErrorAction SilentlyContinue
    $code = 2
    if ($execution) {
        & $program @arguments | Out-Host
        $code = $LASTEXITCODE
    }
    $commands.Add([ordered]@{ program = $program; arguments = $arguments; startedUtc = $started; exitCode = $code })
    return $code
}

$wrapper = if ($IsWindows) { '.\mvnw.cmd' } else { './mvnw' }
$maven = @('--batch-mode', '--no-transfer-progress', 'clean', 'verify')
if ($OfflineMaven) { $maven = @('--offline') + $maven }
$checks = [ordered]@{}
$checks.maven = Invoke-Recorded $wrapper $maven
$tests = [ordered]@{ count = 0; failures = 0; errors = 0; skipped = 0 }
foreach ($file in Get-ChildItem target/surefire-reports -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue) {
    $suite = ([xml](Get-Content $file -Raw)).testsuite
    $tests.count += [int]$suite.tests
    foreach ($name in @('failures','errors','skipped')) { $tests[$name] += [int]$suite.$name }
}
Write-Output "JUnit: $($tests.count) tests, $($tests.failures) failures, $($tests.errors) errors, $($tests.skipped) skipped."

$jar = 'target/careershield-ai-0.1.0-SNAPSHOT.jar'
$hash = $null
$evaluationReady = $false
$screenshots = @()
$dependencyChecked = $false
if ($checks.maven -eq 0 -and $tests.count -gt 0 -and (Test-Path $jar)) {
    $hash = (Get-FileHash $jar).Hash.ToLowerInvariant()
    $checks.productionSmoke = Invoke-Recorded 'node' @('scripts/release-smoke.mjs')
    if ($IsWindows) {
        $previous = $env:SPRING_PROFILES_ACTIVE
        $env:SPRING_PROFILES_ACTIVE = 'prod'
        try { $checks.browserSmoke = Invoke-Recorded 'node' @('scripts/ui-smoke.mjs') }
        finally { $env:SPRING_PROFILES_ACTIVE = $previous }
    } else { $checks.browserSmoke = 2 }
    if ($checks.browserSmoke -eq 0) {
        $screenshots = @('ui-desktop.png','ui-mobile.png')
        foreach ($name in $screenshots) { Copy-Item "target/browser-evidence/$name" $run }
    }
    $checks.evaluation = Invoke-Recorded 'node' @('scripts/evaluate.mjs')
    if ($checks.evaluation -eq 0) {
        # Maven clean removes transient target/evaluation-* outputs before this run.
        $reports = @(Get-ChildItem target -Directory -Filter 'evaluation-*')
        if ($reports.Count -eq 1) {
            $v3 = Get-Content (Join-Path $reports[0].FullName 'stage6-frozen-v3.tsv.json') -Raw | ConvertFrom-Json
            $v4 = Get-Content (Join-Path $reports[0].FullName 'stage7-frozen-v4.tsv.json') -Raw | ConvertFrom-Json
            Copy-Item $reports[0].FullName (Join-Path $run 'evaluation') -Recurse
            $evaluationReady = $v3.jarSha256 -eq $hash -and $v4.jarSha256 -eq $hash -and
                @($v3.gates | Where-Object status -ne 'PASS').Count -eq 0 -and
                @($v4.gates | Where-Object status -eq 'FAIL').Count -eq 0
        }
    }
    $checks.security = Invoke-Recorded 'pwsh' @('-NoProfile','-File','scripts/security-check.ps1','-OutputPath',(Join-Path $run 'security.json'))
    if (Test-Path target/stage5-dependency-audit.json) {
        Copy-Item target/stage5-dependency-audit.json (Join-Path $run 'dependencies.json')
        $dependencyChecked = $true
    }
}

$commit = git rev-parse HEAD
if ($LASTEXITCODE) { throw 'Could not resolve Git revision.' }
$changes = git status --porcelain --untracked-files=normal
if ($LASTEXITCODE) { throw 'Could not verify Git worktree.' }
$workingTreeDirty = @($changes).Count -gt 0
$allLocalPassed = !$workingTreeDirty -and $hash -and $evaluationReady -and $checks.Values -notcontains 1 -and
    @($checks.Values | Where-Object { $_ -ne 0 }).Count -eq 0
$status = if ($allLocalPassed) { 'LOCAL_CHECKS_PASSED_PUBLIC_GATES_OPEN' } else { 'INCOMPLETE_LOCAL_VERIFICATION' }
$record = [ordered]@{
    status = $status; commit = $commit; workingTreeDirty = $workingTreeDirty; recordedUtc = [datetime]::UtcNow.ToString('o')
    artifact = 'careershield-ai-0.1.0-SNAPSHOT.jar'; jarSha256 = $hash; tests = $tests
    checks = $checks; frozenAcceptancePassed = $evaluationReady; screenshots = $screenshots
    dependencyReportPresent = $dependencyChecked; commands = $commands
    openGates = @('Paid-access and pressure coverage', 'Real-user validation', 'Docker and ingress verification',
        'Automated employer source eligibility', 'Hosted AI approval', 'Public release approval')
}
$record | ConvertTo-Json -Depth 8 | Set-Content (Join-Path $run 'release-verification.json') -Encoding utf8NoBOM
$securityJson = Join-Path $run 'security.json'
$security = if (Test-Path $securityJson) { Get-Content $securityJson -Raw | ConvertFrom-Json }
if ($hash -and !$workingTreeDirty -and $security.checks.credentials -eq 'PASS' -and
    $security.checks.sensitiveFiles -eq 'PASS') {
    $contents = New-Item -ItemType Directory (Join-Path $run 'bundle')
    foreach ($entry in @($jar, 'README.md','AGENTS.md','RELEASE-NOTES.md','DEPLOYMENT-GUIDE.md','AUTOMATION.md',
        'CAREERSHIELD-DESIGN.md','TEST-REPORT.md','REVIEW-REPORT.md','FUTURE-SCOPE.md',
        'Dockerfile','.dockerignore','render.yaml','.mvn','mvnw','mvnw.cmd','pom.xml','src')) {
        Copy-Item -LiteralPath $entry -Destination $contents.FullName -Recurse
    }
    foreach ($entry in @('release-verification.json','security.json','dependencies.json','evaluation') + $screenshots) {
        $source = Join-Path $run $entry
        if (Test-Path $source) { Copy-Item $source $contents.FullName -Recurse }
    }
    "$hash  careershield-ai-0.1.0-SNAPSHOT.jar" | Set-Content (Join-Path $contents.FullName 'jar.sha256')
    $zip = Join-Path $run 'careershield-ai-stage8-candidate.zip'
    [IO.Compression.ZipFile]::CreateFromDirectory($contents.FullName, [IO.Path]::GetFullPath($zip))
    $zipHash = (Get-FileHash $zip).Hash.ToLowerInvariant()
    "$zipHash  careershield-ai-stage8-candidate.zip" | Set-Content "$zip.sha256"
}
Write-Output "$status ($run)"
if (!$allLocalPassed) { exit 1 }

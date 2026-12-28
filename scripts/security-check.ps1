param([string]$OutputPath = 'target/security-result.json')
$ErrorActionPreference = 'Stop'
$checks = [ordered]@{}
$existing = git ls-files --cached --others --exclude-standard
if ($LASTEXITCODE -ne 0) { throw 'Cannot inventory tracked files.' }
$sourceFiles = Get-ChildItem src -Recurse -File -Force | ForEach-Object { $_.Name }
$blocked = @(($existing + $sourceFiles) | Where-Object {
    $_ -match '(^|/)(\.env($|\.(?!example$))|id_rsa$|credentials\.json$)|\.(pem|pfx|jks|key)$'
})
$checks.sensitiveFiles = if ($blocked.Count) { 'FAIL' } else { 'PASS' }

$production = Get-Content src/main/resources/application-prod.properties
$defaults = Get-Content src/main/resources/application.properties
$required = @('careershield.ai.enabled=false','careershield.ai.deployment-approved=false',
    'server.servlet.session.cookie.secure=true','server.forward-headers-strategy=none',
    'server.error.include-stacktrace=never')
$missing = @($required | Where-Object { $production -notcontains $_ })
$checks.productionDefaults = if ($missing.Count -or
    $defaults -notcontains 'server.tomcat.accesslog.enabled=false' -or
    $defaults -notcontains 'spring.mvc.log-request-details=false') { 'FAIL' } else { 'PASS' }

if (Get-Command gitleaks -ErrorAction SilentlyContinue) {
    # Suppress scanner output that could contain repository contributor metadata.
    gitleaks git --redact=100 --no-banner --exit-code 23 '--log-opts=--all HEAD' . *> $null
    $history = $LASTEXITCODE
    $changes = git diff --no-ext-diff HEAD --
    $working = 2
    if ($LASTEXITCODE -eq 0) {
        if ($changes) {
            $changes | gitleaks stdin --redact=100 --no-banner --exit-code 23 *> $null
            $working = $LASTEXITCODE
        } else { $working = 0 }
    }
    $checks.credentials = if (23 -in @($history,$working)) { 'FAIL' }
        elseif ($history -ne 0 -or $working -ne 0) { 'UNAVAILABLE' } else { 'PASS' }
} else {
    $checks.credentials = 'UNAVAILABLE'
}

$runtime = 'target/stage5-dependency-audit.json'
$scanStarted = [datetime]::UtcNow
pwsh -NoProfile -File scripts/stage5-dependency-audit.ps1
if ($LASTEXITCODE -ne 0 -or !(Test-Path $runtime) -or (Get-Item $runtime).LastWriteTimeUtc -lt $scanStarted) {
    $checks.runtimeDependencies = 'UNAVAILABLE'
} else {
    $report = Get-Content $runtime -Raw | ConvertFrom-Json
    $checks.runtimeDependencies = if (@($report.findings | Where-Object { $_.ids.Count }).Count) { 'FAIL' }
        elseif (@($report.findings).Count) { 'UNAVAILABLE' } else { 'PASS' }
}

$result = [ordered]@{ evaluatedUtc = [datetime]::UtcNow.ToString('o'); checks = $checks }
$json = $result | ConvertTo-Json -Depth 5
$json | Set-Content -LiteralPath $OutputPath -Encoding utf8NoBOM
$json
if ($checks.Values -contains 'FAIL') { exit 1 }
if ($checks.Values -contains 'UNAVAILABLE') { exit 2 }

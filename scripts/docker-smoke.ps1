$ErrorActionPreference = 'Stop'
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Output 'UNAVAILABLE: Docker CLI is not installed.'
    exit 2
}
docker info --format '{{.ServerVersion}}'
if ($LASTEXITCODE) { Write-Output 'UNAVAILABLE: Docker engine is not reachable.'; exit 2 }
$image = 'careershield-ai:stage8-smoke'
docker build --tag $image .
if ($LASTEXITCODE) { exit 1 }
$id = docker run --detach --rm --publish '127.0.0.1::8080' --memory 512m $image
if ($LASTEXITCODE -or $id -notmatch '^[a-f0-9]{64}$') { throw 'Docker did not report a container ID.' }
try {
    $mapping = docker port $id 8080/tcp
    if ($LASTEXITCODE -or $mapping -notmatch '^127\.0\.0\.1:(\d+)$') { throw 'No loopback port mapping.' }
    $origin = 'http://127.0.0.1:' + $Matches[1]
    $ready = $false
    for ($attempt = 0; $attempt -lt 90 -and !$ready; $attempt++) {
        try { $ready = (Invoke-WebRequest "$origin/healthz" -TimeoutSec 2).Content -ceq 'ok' }
        catch { Start-Sleep -Milliseconds 500 }
    }
    if (!$ready) { throw 'Container health endpoint did not become ready.' }
    if (!(Invoke-WebRequest "$origin/" -TimeoutSec 5).Content.Contains('CareerShield AI')) { throw 'Landing page missing.' }
    $marker = 'STAGE8_FICTIONAL_LOG_MARKER_192'
    $body = @{ messageText = "$marker. You must pay the interview fee to attend." } | ConvertTo-Json
    $report = Invoke-WebRequest "$origin/api/v1/checks" -Method Post -ContentType application/json -Body $body -TimeoutSec 5
    if (!$report.Content.Contains('PAY-001') -or $report.Headers['Cache-Control'] -notcontains 'no-store') {
        throw 'Expected REST result or privacy header missing.'
    }
    $logs = docker logs $id 2>&1
    if ($LASTEXITCODE -or ($logs -join ' ').Contains($marker)) { throw 'Container log privacy check failed.' }
    docker stats --no-stream --format '{{.MemUsage}}' $id
    if ($LASTEXITCODE) { throw 'Container resource measurement failed.' }
} finally {
    docker stop --time 30 $id | Out-Null
    if ($LASTEXITCODE) { throw 'Owned smoke container did not stop cleanly.' }
}

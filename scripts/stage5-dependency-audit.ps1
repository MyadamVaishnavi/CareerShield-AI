$ErrorActionPreference = 'Stop'

$wrapper = if ($IsWindows) { '.\mvnw.cmd' } else { './mvnw' }
& $wrapper --batch-mode --no-transfer-progress org.apache.maven.plugins:maven-dependency-plugin:3.7.0:list '-DincludeScope=runtime' '-DoutputFile=target/stage5-runtime-deps.txt'
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$coordinates = @(
    Get-Content -LiteralPath target/stage5-runtime-deps.txt | ForEach-Object {
        if ($_ -match '^\s+([\w.-]+):([\w.-]+):jar:(?:[\w.-]+:)?([\w.+-]+):(compile|runtime)\b') {
            [pscustomobject]@{ name = "$($Matches[1]):$($Matches[2])"; version = $Matches[3] }
        }
    } | Sort-Object name,version -Unique
)
if ($coordinates.Count -eq 0) { throw 'No resolved runtime coordinates were found.' }
$queries = @($coordinates | ForEach-Object { @{ package = @{ name = $_.name; ecosystem = 'Maven' }; version = $_.version } })
@{ queries = $queries } | ConvertTo-Json -Depth 6 -Compress | Set-Content -Encoding utf8NoBOM target/stage5-osv-query.json
$status = curl --silent --show-error --max-time 25 --max-filesize 2097152 --header 'Content-Type: application/json' --data-binary '@target/stage5-osv-query.json' --output target/stage5-osv-response.json --write-out '%{http_code}' https://api.osv.dev/v1/querybatch
$curlExit = $LASTEXITCODE
"Runtime coordinates: $($coordinates.Count); OSV HTTP status: $status; curl exit: $curlExit"
if ($curlExit -ne 0 -or $status -ne '200') { exit 1 }

$response = Get-Content -Raw -LiteralPath target/stage5-osv-response.json | ConvertFrom-Json
if ($response.results.Count -ne $coordinates.Count) { throw 'Unexpected OSV batch result count.' }
$findings = @(
    for ($i = 0; $i -lt $coordinates.Count; $i++) {
        $entry = $response.results[$i]
        if ($entry.vulns -or $entry.next_page_token) {
            [pscustomobject]@{
                name = $coordinates[$i].name
                version = $coordinates[$i].version
                ids = @($entry.vulns | ForEach-Object { $_.id })
                paginated = [bool]$entry.next_page_token
            }
        }
    }
)
$report = [pscustomobject]@{
    retrievedUtc = [DateTimeOffset]::UtcNow.ToString('o')
    packageCount = $coordinates.Count
    packages = $coordinates
    findings = $findings
}
$report | ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8NoBOM target/stage5-dependency-audit.json
$findings | ConvertTo-Json -Depth 4
"Runtime coordinates with advisory matches or additional pages: $($findings.Count)"

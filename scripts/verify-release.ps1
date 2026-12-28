param([Parameter(Mandatory)][string]$Zip)
$ErrorActionPreference = 'Stop'
$expected = ((Get-Content "$Zip.sha256" -Raw).Trim() -split '\s+')[0]
if ($expected -notmatch '^[a-fA-F0-9]{64}$' -or (Get-FileHash $Zip).Hash -ne $expected) { throw 'ZIP SHA-256 mismatch.' }
$archive = [IO.Compression.ZipFile]::OpenRead([IO.Path]::GetFullPath($Zip))
try {
    $record = [IO.StreamReader]::new($archive.GetEntry('release-verification.json').Open())
    try { $verification = $record.ReadToEnd() | ConvertFrom-Json } finally { $record.Dispose() }
    $jar = $archive.GetEntry($verification.artifact).Open()
    try { $actual = (Get-FileHash -InputStream $jar).Hash } finally { $jar.Dispose() }
    if ($actual -ne $verification.jarSha256) { throw 'Bundled JAR SHA-256 mismatch.' }
    Write-Output "ZIP and JAR checksums verified. Recorded status: $($verification.status)"
    if ($verification.status -ne 'LOCAL_CHECKS_PASSED_PUBLIC_GATES_OPEN') { exit 1 }
} finally { $archive.Dispose() }

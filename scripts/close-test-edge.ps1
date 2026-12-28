param([Parameter(Mandatory)][string]$Profile)
$ErrorActionPreference = 'Stop'
if ((Split-Path $Profile -Leaf) -notmatch '^careershield-edge-[a-zA-Z0-9]+$') {
    throw 'Refusing cleanup of an unrecognized Edge profile.'
}
$pattern = '(?:^|\s)--user-data-dir=(?:"' + [regex]::Escape($Profile) +
    '"|' + [regex]::Escape($Profile) + ')(?=\s|$)'
$owned = @(Get-CimInstance Win32_Process -Filter "Name='msedge.exe'" |
    Where-Object { $_.CommandLine -match $pattern -and $_.CommandLine -notmatch '(?:^|\s)--type=' })
foreach ($browser in $owned) {
    $fresh = Get-CimInstance Win32_Process -Filter "ProcessId=$($browser.ProcessId)"
    if ($fresh.Name -eq 'msedge.exe' -and $fresh.CreationDate -eq $browser.CreationDate -and
        $fresh.CommandLine -match $pattern -and $fresh.CommandLine -notmatch '(?:^|\s)--type=') {
        Stop-Process -Id $fresh.ProcessId
    }
}
"Scoped Edge cleanup checked $($owned.Count) browser process(es)."

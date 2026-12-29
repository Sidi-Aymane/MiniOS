$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Force -Path bin | Out-Null
    $sourcesMiniOS = @((Get-ChildItem -Recurse -LiteralPath src -Filter *.java).FullName)
    & javac -encoding UTF-8 -Xlint:unchecked -d bin $sourcesMiniOS
    if ($LASTEXITCODE -ne 0) { throw 'La compilation a échoué.' }
    New-Item -ItemType Directory -Force -Path bin/minios/vue/images | Out-Null
    Copy-Item -LiteralPath 'OS logo/MiniOS minimalist logo.png' -Destination bin/minios/vue/images/minios.png -Force
    Write-Host 'Compilation MiniOS OK.'
} finally {
    Pop-Location
}

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & "$PSScriptRoot/compiler.ps1"
    & java -cp bin minios.Main
    if ($LASTEXITCODE -ne 0) { throw 'Le lancement a échoué.' }
} finally {
    Pop-Location
}

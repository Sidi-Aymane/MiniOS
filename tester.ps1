param([switch]$AvecInterface)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & "$PSScriptRoot/compiler.ps1"
    New-Item -ItemType Directory -Force -Path bin-tests | Out-Null
    $testsMiniOS = @((Get-ChildItem -Recurse -LiteralPath tests -Filter *.java).FullName)
    & javac -encoding UTF-8 -Xlint:unchecked -cp bin -d bin-tests $testsMiniOS
    if ($LASTEXITCODE -ne 0) { throw 'La compilation des tests a échoué.' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp 'bin;bin-tests' minios.modele.TestMiniOS
    if ($LASTEXITCODE -ne 0) { throw 'Échec des tests du modèle.' }
    New-Item -ItemType Directory -Force -Path tmp/tests | Out-Null
    $journalTestMiniOS = Join-Path $PSScriptRoot ('tmp/tests/redemarrage-' + [guid]::NewGuid().ToString() + '.txt')
    try {
        & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp 'bin;bin-tests' minios.TestPersistance ecrire $journalTestMiniOS
        if ($LASTEXITCODE -ne 0) { throw 'Échec de la sauvegarde dans la première JVM.' }
        & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp 'bin;bin-tests' minios.TestPersistance relire $journalTestMiniOS
        if ($LASTEXITCODE -ne 0) { throw 'Échec de la lecture dans la deuxième JVM.' }
    } finally {
        if (Test-Path -LiteralPath $journalTestMiniOS) {
            Remove-Item -LiteralPath $journalTestMiniOS
        }
    }
    if ($AvecInterface) {
        & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp 'bin;bin-tests' minios.TestInterface
        if ($LASTEXITCODE -ne 0) { throw 'Échec des tests Swing.' }
    }
    Write-Host 'Tous les tests demandes sont OK.'
} finally {
    Pop-Location
}

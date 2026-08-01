$projectRoot = Split-Path -Parent $PSScriptRoot

& (Join-Path $PSScriptRoot "compile.ps1") -IncludeTests
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& java -ea -cp (Join-Path $projectRoot "out") test.AllTests
exit $LASTEXITCODE

$projectRoot = Split-Path -Parent $PSScriptRoot

& (Join-Path $PSScriptRoot "compile.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Push-Location $projectRoot
try {
    & java -cp "out" app.App "data"
    exit $LASTEXITCODE
} finally {
    Pop-Location
}

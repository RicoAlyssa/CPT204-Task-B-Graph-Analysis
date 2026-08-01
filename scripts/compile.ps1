param(
    [switch]$IncludeTests
)

$projectRoot = Split-Path -Parent $PSScriptRoot
$outputDirectory = Join-Path $projectRoot "out"

if (Test-Path -LiteralPath $outputDirectory) {
    $resolvedOutput = (Resolve-Path -LiteralPath $outputDirectory).Path
    $expectedOutput = [System.IO.Path]::GetFullPath(
        (Join-Path $projectRoot "out")
    )
    if ($resolvedOutput -ne $expectedOutput) {
        throw "Refusing to remove unexpected output directory: $resolvedOutput"
    }
    Remove-Item -LiteralPath $resolvedOutput -Recurse -Force
}

New-Item -ItemType Directory -Path $outputDirectory | Out-Null

$sourceFiles = @(
    Get-ChildItem -Path (Join-Path $projectRoot "src") `
        -Recurse -Filter "*.java" -ErrorAction SilentlyContinue |
        ForEach-Object FullName
)

if ($IncludeTests) {
    $sourceFiles += @(
        Get-ChildItem -Path (Join-Path $projectRoot "test") `
            -Recurse -Filter "*.java" -ErrorAction SilentlyContinue |
            ForEach-Object FullName
    )
}

if ($sourceFiles.Count -eq 0) {
    throw "No Java source files were found."
}

& javac -encoding UTF-8 -d $outputDirectory $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE"
}

Write-Output "Compiled $($sourceFiles.Count) Java source files."

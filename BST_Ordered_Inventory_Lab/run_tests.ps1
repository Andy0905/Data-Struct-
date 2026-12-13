param(
    [switch]$SkipDemo
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$out = Join-Path $root "out"

if (Test-Path $out) {
    Remove-Item -Recurse -Force $out
}
New-Item -ItemType Directory -Path $out | Out-Null

$sourceFiles = Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java | ForEach-Object FullName
$testFiles = Get-ChildItem (Join-Path $root "test") -Recurse -Filter *.java | ForEach-Object FullName
$allFiles = @($sourceFiles) + @($testFiles)

Write-Host "Compiling..." -ForegroundColor Cyan
& javac -d $out $allFiles
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

Write-Host ""
Write-Host "Running student-authored tests..." -ForegroundColor Cyan
& java -cp $out test.StudentAuthoredTest
if ($LASTEXITCODE -ne 0) {
    throw "Student-authored tests failed."
}

Write-Host ""
Write-Host "Running acceptance tests..." -ForegroundColor Cyan
& java -cp $out test.LabTestRunner
if ($LASTEXITCODE -ne 0) {
    throw "Acceptance tests failed."
}

Write-Host ""
Write-Host "Running randomized property check..." -ForegroundColor Cyan
& java -cp $out test.RandomizedPropertyTest
if ($LASTEXITCODE -ne 0) {
    throw "Randomized property check failed."
}

if (-not $SkipDemo) {
    Write-Host ""
    Write-Host "Running inventory demo..." -ForegroundColor Cyan
    & java -cp $out inventory.InventoryLabMain
    if ($LASTEXITCODE -ne 0) {
        throw "Demo failed."
    }
}

Write-Host ""
Write-Host "All checks passed." -ForegroundColor Green

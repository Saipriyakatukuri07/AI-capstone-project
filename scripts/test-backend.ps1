# Runs the full build with all tests and prints a surefire summary.
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
mvn -f "$repo\backend\pom.xml" clean verify
$code = $LASTEXITCODE
$reports = Get-ChildItem "$repo\backend\target\surefire-reports\*.txt" -ErrorAction SilentlyContinue
if ($reports) { $reports | Get-Content | Select-String 'Tests run:' }
exit $code

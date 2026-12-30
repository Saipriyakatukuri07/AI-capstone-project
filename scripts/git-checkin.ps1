# Mechanical git steps from slide 12 (step 9). Does not force-push.
# Usage: scripts\git-checkin.ps1 -Message "Implement Spring Boot API for e-commerce" [-Remote <url>]
param(
    [string]$Message = 'Implement Spring Boot API for e-commerce',
    [string]$Remote
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
Set-Location $repo

if (-not (Test-Path .git)) { git init -b main }
if ($Remote -and -not (git remote 2>$null | Select-String '^origin$')) { git remote add origin $Remote }

$branch = 'feature/api-implementation'
if ((git rev-parse --abbrev-ref HEAD 2>$null) -ne $branch) {
    git checkout -b $branch 2>$null
    if ($LASTEXITCODE -ne 0) { git checkout $branch }
}
git add .
git status --short
git commit -m $Message
if (git remote 2>$null | Select-String '^origin$') { git push -u origin $branch }
else { Write-Host 'No remote set. Re-run with -Remote <github-url> or use gh repo create.' }

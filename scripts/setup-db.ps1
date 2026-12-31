# Creates the bookworm role and database in a locally installed PostgreSQL (idempotent).
# Usage: scripts\setup-db.ps1 [-SuperPassword <postgres user password>] [-Port 5432]
param(
    [string]$SuperPassword = 'postgres',
    [int]$Port = 5432
)
$ErrorActionPreference = 'Stop'

$psql = (Get-Command psql -ErrorAction SilentlyContinue).Source
if (-not $psql) {
    $psql = Get-ChildItem 'C:\Program Files\PostgreSQL\*\bin\psql.exe' -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $psql) { throw 'psql not found. Install PostgreSQL 16+ first (https://www.postgresql.org/download/windows/).' }

$env:PGPASSWORD = $SuperPassword
$q = @('-h', 'localhost', '-p', $Port, '-U', 'postgres', '-tAc')

if (-not (& $psql @q "SELECT 1 FROM pg_roles WHERE rolname='bookworm'")) {
    & $psql -h localhost -p $Port -U postgres -c "CREATE ROLE bookworm LOGIN PASSWORD 'bookworm'"
}
# bookworm = app database, bookworm_test = wiped and re-migrated by `mvn verify`
foreach ($db in 'bookworm', 'bookworm_test') {
    if (-not (& $psql @q "SELECT 1 FROM pg_database WHERE datname='$db'")) {
        & $psql -h localhost -p $Port -U postgres -c "CREATE DATABASE $db OWNER bookworm"
    }
}
Write-Host "Ready: jdbc:postgresql://localhost:$Port/bookworm (+ bookworm_test)  user=bookworm password=bookworm"

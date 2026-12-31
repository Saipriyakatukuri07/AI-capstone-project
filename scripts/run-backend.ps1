# Builds and runs the Spring Boot backend. Swagger UI: http://localhost:8080/api/v1/swagger-ui.html
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
mvn -f "$repo\backend\pom.xml" clean install -DskipTests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
mvn -f "$repo\backend\pom.xml" spring-boot:run

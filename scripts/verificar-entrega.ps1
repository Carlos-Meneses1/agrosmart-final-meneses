$ErrorActionPreference = 'Stop'

Write-Host "=== Java ===" -ForegroundColor Cyan
java -version

Write-Host "`n=== Docker ===" -ForegroundColor Cyan
docker --version
docker info | Select-Object -First 12

Write-Host "`n=== Compilación y pruebas ===" -ForegroundColor Cyan
.\mvnw.cmd test

Write-Host "`n=== Prohibiciones en src/main/java ===" -ForegroundColor Cyan
$bloqueos = Get-ChildItem src/main/java -Recurse -Filter *.java |
    Select-String -Pattern '\.block\(|blockFirst\(|blockLast\(|toStream\('
if ($bloqueos) {
    $bloqueos
    throw 'Se encontraron operaciones bloqueantes prohibidas.'
}
Write-Host 'OK: no se encontraron block(), blockFirst(), blockLast() ni toStream().' -ForegroundColor Green

$starterMvc = Select-String -Path pom.xml -Pattern '<artifactId>spring-boot-starter-web</artifactId>|spring-boot-starter-webmvc'
if ($starterMvc) {
    $starterMvc
    throw 'Se encontró un starter MVC prohibido.'
}
Write-Host 'OK: el pom usa WebFlux y no incluye Spring Web MVC.' -ForegroundColor Green

Write-Host "`n=== Semilla ===" -ForegroundColor Cyan
Select-String -Path src/main/resources/application-prod.properties -Pattern 'server.port=8174'
Select-String -Path src/main/java/ec/edu/espe/agrosmart/entity/ProductoEntity.java -Pattern 'tbl_productos_base_74'

Write-Host "`n=== Git ===" -ForegroundColor Cyan
git status --short
git branch -a
git log --oneline --graph --all -n 30

param(
    [int]$Puerto = 8174
)

$ErrorActionPreference = 'Stop'
$base = "http://localhost:$Puerto"

Write-Host "`n[1/4] Productos comercializables" -ForegroundColor Cyan
curl.exe "$base/api/productos"

Write-Host "`n`n[2/4] Producto con id 1" -ForegroundColor Cyan
curl.exe "$base/api/productos/1"

Write-Host "`n`n[3/4] Id inexistente: debe mostrar HTTP 404" -ForegroundColor Cyan
curl.exe -i "$base/api/productos/9999"

Write-Host "`n`n[4/4] Publicidad IA o mensaje de respaldo" -ForegroundColor Cyan
curl.exe "$base/api/agrosmart/publicidad?producto=Banano%20organico%20Cavendish&audiencia=supermercados%20mayoristas"

Write-Host "`n"

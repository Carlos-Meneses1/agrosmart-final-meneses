$ErrorActionPreference = 'Continue'
$destino = 'docs/evidencias/logs'
New-Item -ItemType Directory -Force -Path $destino | Out-Null

Write-Host 'Guardando salidas de apoyo. Además debes tomar las capturas PNG indicadas.'

docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "\d tbl_productos_base_74" |
    Tee-Object -FilePath "$destino/02_esquema.txt"

docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "SELECT * FROM tbl_productos_base_74;" |
    Tee-Object -FilePath "$destino/03_productos.txt"

curl.exe "http://localhost:8174/api/productos" |
    Tee-Object -FilePath "$destino/04_curl_productos.txt"

curl.exe -i "http://localhost:8174/api/productos/9999" |
    Tee-Object -FilePath "$destino/06_curl_404.txt"

curl.exe "http://localhost:8174/api/agrosmart/publicidad?producto=Banano%20organico%20Cavendish&audiencia=supermercados%20mayoristas" |
    Tee-Object -FilePath "$destino/07_curl_publicidad.txt"

.\mvnw.cmd test 2>&1 | Tee-Object -FilePath "$destino/08_pruebas.txt"
git log --oneline --graph --all | Tee-Object -FilePath "$destino/09_git_log.txt"
git log --format='%h | %ad | %cd | %s' --date=iso | Tee-Object -FilePath "$destino/10_git_fechas.txt"

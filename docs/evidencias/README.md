# Evidencias obligatorias

Inserta aquí capturas **reales** tomadas durante la ejecución. No reemplaces las capturas por imágenes fabricadas ni por resultados escritos manualmente.

| Archivo recomendado | Qué debe verse completo |
|---|---|
| `01_arranque_prod_puerto_8174.png` | Terminal con perfil `prod`, Netty y puerto `8174`. |
| `02_psql_esquema_tbl_productos_base_74.png` | `\d tbl_productos_base_74`, columnas, PK, `numeric(10,2)` y `unique`. |
| `03_psql_cinco_productos_banano.png` | `SELECT *` con 5 filas: 3 válidas y 2 inválidas. |
| `04_curl_productos.png` | GET `/api/productos` con 3 productos. |
| `05_curl_producto_1.png` | GET `/api/productos/1`. |
| `06_curl_9999_404.png` | Cabeceras y cuerpo del HTTP 404. |
| `07_curl_publicidad.png` | Texto real de IA o respuesta de respaldo controlada. |
| `08_pruebas_verdes.png` | Resumen Maven: fallos 0 y errores 0. |
| `09_git_log_grafico.png` | `git log --oneline --graph --all`. |
| `10_git_log_fechas.png` | author date, committer date y mensajes semánticos. |
| `11_ramas.png` | `git branch -a`. |

## Reglas para cada captura

1. Maximiza la terminal y deja visible el comando ejecutado.
2. No recortes el puerto, nombre de tabla, conteo, código HTTP ni resumen de pruebas.
3. Usa `curl.exe`, no Postman.
4. Copia las imágenes a esta carpeta y haz `git add docs/evidencias` en la Fase 8.

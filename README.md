# AgroSmart — Plataforma reactiva de comercialización agrícola

Proyecto individual de **Carlos Vicente Meneses Morales** para Programación Avanzada, ESPE.

## 1. Semilla personal

| Dato | Valor |
|---|---|
| Cédula | `1725542474` |
| NN | `74` |
| Tabla JPA | `tbl_productos_base_74` |
| Puerto `prod` | `8174` |
| Categoría | `Banano` |
| Audiencia de IA | `supermercados mayoristas` |
| Base de datos | `agrosmart_db` |

La tabla contiene cinco productos Banano: tres comercializables, uno inválido por precio cero y uno inválido por no tener correos.

## 2. Arquitectura

```text
HTTP / Netty
    ↓
AgroSmartController                   Mono / Flux
    ↓
ProductoService / PublicidadService  Reactor
    ├── boundedElastic → JPA/Hibernate → PostgreSQL
    └── boundedElastic → AgroSmartAIService → proveedor de IA
```

`ProductoEntity` es mutable porque Hibernate requiere constructor vacío y materialización del estado. `Producto` es el modelo inmutable que sale hacia la API; contiene atributos `private final`, no tiene setters y realiza copias defensivas de entrada y de salida.

## 3. Requisitos

- Java 21.
- Git.
- Docker Desktop en ejecución.
- Conexión a internet durante la primera compilación para descargar Maven y dependencias.

## 4. Ejecución en Windows

```powershell
java -version
docker --version
docker info
.\mvnw.cmd -DskipTests package
.\mvnw.cmd spring-boot:run
```

La aplicación debe mostrar el perfil `prod` activo y quedar disponible en `http://localhost:8174`. Docker Compose crea `agrosmart_db` y Spring Boot inyecta la conexión; no se declara `spring.datasource.*` cuando se utiliza esta opción.

## 5. Verificación de PostgreSQL

En otra terminal:

```powershell
docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "\d tbl_productos_base_74"
docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "SELECT * FROM tbl_productos_base_74;"
docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "SELECT COUNT(*) FROM tbl_productos_base_74;"
```

El conteo esperado es `5`. Hibernate debe mostrar `numeric(10,2)` para `precio_usd`, llave primaria `IDENTITY` y restricción única para `nombre_producto`.

## 6. API reactiva

| Método | Ruta | Retorno |
|---|---|---|
| GET | `/api/productos` | `Flux<Producto>` con los 3 válidos |
| GET | `/api/productos/{id}` | `Mono<Producto>` o HTTP 404 |
| GET | `/api/agrosmart/publicidad` | `Mono<String>` en texto plano |

Pruebas obligatorias de terminal:

```powershell
curl.exe http://localhost:8174/api/productos
curl.exe http://localhost:8174/api/productos/1
curl.exe -i http://localhost:8174/api/productos/9999
curl.exe "http://localhost:8174/api/agrosmart/publicidad?producto=Banano%20organico%20Cavendish&audiencia=supermercados%20mayoristas"
```

La primera respuesta debe contener tres productos con el nombre en mayúsculas. El tercer comando debe responder `HTTP/1.1 404 Not Found`. La publicidad puede ser una frase real o el mensaje de respaldo si el proveedor demo devuelve cuota, timeout o falta de red; ese comportamiento está controlado con `onErrorResume`.

## 7. Operadores Reactor utilizados

| Operador | Aplicación concreta |
|---|---|
| `Mono.fromCallable` | Difiere `repository.findAll()`, `repository.findById()` y la llamada de IA hasta la suscripción. |
| `subscribeOn(boundedElastic())` | Aleja JDBC y la llamada HTTP bloqueante del event loop de Netty. |
| `flatMapMany` | Convierte la lista devuelta por JPA en un `Flux<ProductoEntity>`. |
| `map` | Convierte entidad a dominio y crea otra instancia con nombre en mayúsculas. |
| `filter` | Aplica `precioUsd > 0` y lista de correos no vacía. |
| `doOnNext` | Registra id y nombre sin transformar el elemento. |
| `defaultIfEmpty` | Emite un producto genérico cuando no queda ningún comercializable. |
| `switchIfEmpty` | Convierte la ausencia de un id en `ProductoNoEncontradoException`. |
| `timeout` | Limita la espera del proveedor de IA a 30 segundos. |
| `onErrorResume` | Devuelve texto de respaldo sin propagar el fallo externo. |

## 8. Pruebas unitarias

```powershell
.\mvnw.cmd test
```

Las pruebas son unitarias y no dependen de PostgreSQL ni de internet. Cubren getters, las dos copias defensivas, `Predicate`, `Function`, mapper, tres escenarios del flujo y los caminos exitoso/fallido de IA.

## 9. Verificaciones de restricciones

```powershell
Get-ChildItem src/main/java -Recurse -Filter *.java | Select-String -Pattern '\.block\(|blockFirst\(|blockLast\(|toStream\('
Select-String -Path pom.xml -Pattern 'spring-boot-starter-web</artifactId>|spring-boot-starter-webmvc'
```

Ambos comandos deben terminar sin coincidencias.

## 10. Evidencias

Guardar las capturas reales dentro de `docs/evidencias/` con los nombres descritos en su archivo `README.md`. No se usa Postman; todas las pruebas funcionales se muestran con `curl.exe`.

## 11. Defensa

El guion se encuentra en `docs/defensa/GUION_DEFENSA_5_MINUTOS.md`. Después de grabar, agregar el enlace accesible en `IDENTIDAD.md`, comprobarlo en incógnito y realizar el commit de cierre.

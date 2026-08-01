# 🧭 DECISIONES.md — Bitácora de diseño

> Completar los bloques marcados como **PENDIENTE** con salidas reales de terminal antes del commit documental. Las explicaciones están ancladas a este proyecto y pueden ajustarse para reflejar lo observado durante la ejecución.

## Datos

- **Nombre:** Carlos Vicente Meneses Morales
- **Cédula:** 1725542474
- **NN:** 74
- **Categoría:** Banano
- **Tabla:** `tbl_productos_base_74`
- **Puerto:** `8174`

---

## Fase 0 — Identidad y arranque

Elegí Maven con Java 21 porque el proyecto del semestre ya se trabajó con esta combinación y el wrapper permite ejecutar la misma versión de Maven desde Windows. Separé `IDENTIDAD.md` en el primer commit y añadí el proyecto Spring Boot en el segundo; así el inicio queda fechado antes de incorporar el código. En el `pom.xml` incluí WebFlux, JPA, PostgreSQL, Docker Compose, Validation, LangChain4j, JUnit 5 y `reactor-test`, sin incluir Spring Web MVC.

---

## Fase 1 — Configuración y perfiles

### 1.1 ¿Qué archivo activa el perfil `prod` y qué línea exacta lo hace?

El archivo `src/main/resources/application.properties` activa el perfil con:

```properties
spring.profiles.active=prod
```

En `application-prod.properties` fijé `server.port=8174` y `spring.jpa.hibernate.ddl-auto=update`.

### 1.2 Línea real del log de arranque

```text
PENDIENTE: pegar aquí la línea que muestre “The following 1 profile is active: prod” y la línea de Netty con el puerto 8174.
```

### 1.3 ¿Qué habría pasado con `ddl-auto=create-drop`?

`create-drop` habría eliminado `tbl_productos_base_74` al cerrar la aplicación; en cada arranque se perderían los cinco productos y se reiniciaría el esquema. Elegí `update` para conservar la tabla y permitir que la siembra idempotente detecte los datos existentes.

### 1.4 Opción de PostgreSQL

Elegí `compose.yaml`. Docker crea `agrosmart_db` con usuario `agrosmart`, y Spring Boot Docker Compose Support inyecta la conexión. Esto evita depender de una instalación local con credenciales distintas y hace reproducible la evidencia.

---

## Fase 2 — Persistencia con JPA/Hibernate

### 2.1 Nombre exacto de la tabla

Mi tabla es `tbl_productos_base_74`. El sufijo `74` corresponde a los dos últimos dígitos de mi cédula; la categoría Banano no forma parte del nombre.

### 2.2 Salida de `psql \d`

```text
PENDIENTE: pegar la salida real de:
docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "\d tbl_productos_base_74"
```

La restricción única debe aparecer asociada a `nombre_producto`, mientras que el límite de 120 se origina en `@Column(length = 120, unique = true)` de `ProductoEntity`. `precio_usd` debe verse como `numeric(10,2)`.

### 2.3 ¿Por qué `BigDecimal`?

Usé `BigDecimal` porque representa importes decimales sin los errores binarios acumulativos de `double`. La anotación `precision = 10, scale = 2` se traduce a `numeric(10,2)` en PostgreSQL y conserva dos decimales de precio.

### 2.4 Siembra idempotente

En `DatosInicialesConfig` consulto `repository.count() == 0` antes de `saveAll`. Sin esta condición, el segundo arranque intentaría insertar nuevamente nombres idénticos y PostgreSQL rechazaría la operación por la restricción `unique` de `nombre_producto`.

---

## Fase 3 — Modelo inmutable y lógica funcional

### 3.1 ¿Por qué `ProductoEntity` y `Producto`?

`ProductoEntity` pertenece al ORM: tiene constructor vacío, setters y campos que Hibernate materializa. `Producto` representa el dominio expuesto por la API; es `final`, sus campos son `private final` y no tiene setters. Separarlas evita que los requisitos del ORM rompan la inmutabilidad del dominio.

### 3.2 Copias defensivas exactas

Entrada, `Producto.java` línea 28:

```java
this.correosNotificacion = new ArrayList<>(
        Objects.requireNonNull(correosNotificacion, "La lista de correos es obligatoria"));
```

Salida, línea 50:

```java
return Collections.unmodifiableList(new ArrayList<>(correosNotificacion));
```

### 3.3 ¿Por qué no basta la copia del getter?

Sin la copia del constructor, quien conserva la lista original podría añadir o quitar correos después de crear el producto. Aunque el getter devolviera una copia, el estado interno ya habría quedado enlazado a una referencia externa. La copia de entrada cierra ese acceso; la de salida evita otro acceso desde el getter.

### 3.4 `A_MAYUSCULAS`

La `Function<Producto, Producto>` construye un `new Producto(...)` con el nombre en mayúsculas y reutiliza únicamente valores inmutables o copias del original. La prueba verifica `assertNotSame` y que el nombre del objeto original no cambia.

---

## Fase 4 — Servicio reactivo y aislamiento del bloqueo

### 4.1 Método completo

```java
public Flux<Producto> obtenerProductosComercializables() {
    return Mono.fromCallable(repository::findAll)
            .subscribeOn(Schedulers.boundedElastic())
            .flatMapMany(Flux::fromIterable)
            .map(ProductoMapper::toDominio)
            .map(ProductoFilters.A_MAYUSCULAS)
            .filter(ProductoFilters.IS_VALID)
            .doOnNext(ProductoFilters.LOG_PRODUCTO)
            .defaultIfEmpty(PRODUCTO_GENERICO);
}
```

En el archivo real, `fromCallable` comienza en la línea 34, `boundedElastic` aparece desde la línea 36, `defaultIfEmpty` en la 48 y `switchIfEmpty` en la 59.

### 4.2 ¿Qué pasa si retiro `boundedElastic`?

`JpaRepository` usa Hibernate y JDBC bloqueantes. Sin `subscribeOn(Schedulers.boundedElastic())`, una suscripción originada por WebFlux puede ejecutar `findAll()` o `findById()` en un hilo `reactor-http-nio-*`; mientras espera a PostgreSQL, ese hilo del event loop no procesa otras solicitudes. El resultado sería menor capacidad concurrente y latencia creciente para toda la API.

```text
Verifiqué en ProductoService que repository.findAll() y repository.findById(id) están encapsulados en Mono.fromCallable(...) y se ejecutan mediante Schedulers.boundedElastic(). También confirmé que no existen block(), blockFirst(), blockLast() ni toStream() en src/main/java.
```

### 4.3 ¿Por qué `fromCallable` y no `Mono.just(repository.findAll())`?

`Mono.just(repository.findAll())` ejecutaría `findAll()` antes de construir el `Mono`, de forma inmediata y en el hilo llamante. `fromCallable` encapsula la operación y la difiere hasta la suscripción; por eso `subscribeOn` puede moverla a `boundedElastic`.

### 4.4 `defaultIfEmpty` y `switchIfEmpty`

Uso `defaultIfEmpty` en el listado porque un catálogo sin productos válidos sigue siendo un flujo normal y emito `PRODUCTO_GENERICO`. Uso `switchIfEmpty` en `buscarPorId` porque la ausencia del recurso debe cambiar a un publisher de error; `ProductoNoEncontradoException` luego se traduce a HTTP 404.

### 4.5 ¿Por qué `doOnNext` no transforma?

`doOnNext` recibe el elemento para un efecto lateral de trazabilidad y devuelve el mismo flujo. La transformación ocurre en `map`; por eso `LOG_PRODUCTO` registra id y nombre, pero no reemplaza el objeto emitido.

---

## Fase 5 — Módulo de IA con LangChain4j

### 5.1 Interfaz completa

```java
@AiService
public interface AgroSmartAIService {
    @UserMessage("""
            Redacta una frase publicitaria de máximo 100 caracteres para vender \
            {{producto}} dirigido a {{audiencia}}.""")
    String generarPublicidad(@V("producto") String producto,
                             @V("audiencia") String audiencia);
}
```

### 5.2 Función de `@V`

`@V("producto")` enlaza el parámetro Java con `{{producto}}` en el prompt; `@V("audiencia")` enlaza con `{{audiencia}}`. Si retiro la anotación, LangChain4j no tiene el contrato explícito exigido para sustituir ambas variables.

### 5.3 Configuración del modelo

La configuración está en `application-prod.properties`: `api-key=demo`, `model-name=gpt-4o-mini`, timeout de 30 segundos y logs de petición/respuesta. El starter crea el modelo y la implementación de `@AiService`, de modo que no declaré un `@Bean` de producción.

### 5.4 ¿Por qué la IA también usa `boundedElastic`?

El método de la interfaz devuelve `String`; internamente espera una respuesta HTTP de forma bloqueante. Aunque no acceda a PostgreSQL, la espera de red también ocuparía el event loop si la llamara directamente. `PublicidadService` la envuelve en `Mono.fromCallable`, la mueve a `boundedElastic`, aplica `timeout` y recupera fallos con `onErrorResume`.

### 5.5 Fallo real del proveedor

```text
En esta fase todavía no existía el endpoint HTTP de publicidad; verifiqué la compilación de `AgroSmartAIService` y `PublicidadService`, además de la presencia de `Mono.fromCallable`, `boundedElastic`, `timeout` y `onErrorResume`. La salida real del proveedor se registrará en la Fase 6 después de ejecutar el `curl` correspondiente.
```

---

## Fase 6 — API reactiva con WebFlux

### 6.1 Salida real de los cuatro `curl`

```text
PENDIENTE: pegar o resumir las cuatro salidas reales conservando:
1) tres productos válidos;
2) producto id 1;
3) HTTP 404 para 9999;
4) texto de publicidad o respaldo.
```

### 6.2 Conversión a HTTP 404

`buscarPorId` emite `ProductoNoEncontradoException`. `GlobalExceptionHandler`, anotado con `@RestControllerAdvice`, captura esa excepción y devuelve `ResponseEntity` con `HttpStatus.NOT_FOUND` y un `ApiError` que incluye el código `PRODUCTO_NO_ENCONTRADO`.

### 6.3 ¿Qué ocurriría con `List<Producto>`?

Una firma con `List` puede compilar en un controlador Spring, pero obligaría a materializar todos los elementos antes de responder y rompería el contrato reactivo exigido. Si se obtuviera esa lista con `block()`, además se bloquearía el hilo. Mi controlador devuelve directamente `Flux<Producto>` y `Mono<Producto>`.

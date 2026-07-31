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

## Fase 3 ΓÇö Modelo inmutable y l├│gica funcional

### 3.1 ┬┐Por qu├⌐ `ProductoEntity` y `Producto`?

`ProductoEntity` pertenece al ORM: tiene constructor vac├¡o, setters y campos que Hibernate materializa. `Producto` representa el dominio expuesto por la API; es `final`, sus campos son `private final` y no tiene setters. Separarlas evita que los requisitos del ORM rompan la inmutabilidad del dominio.

### 3.2 Copias defensivas exactas

Entrada, `Producto.java` l├¡nea 28:

```java
this.correosNotificacion = new ArrayList<>(
        Objects.requireNonNull(correosNotificacion, "La lista de correos es obligatoria"));
```

Salida, l├¡nea 50:

```java
return Collections.unmodifiableList(new ArrayList<>(correosNotificacion));
```

### 3.3 ┬┐Por qu├⌐ no basta la copia del getter?

Sin la copia del constructor, quien conserva la lista original podr├¡a a├▒adir o quitar correos despu├⌐s de crear el producto. Aunque el getter devolviera una copia, el estado interno ya habr├¡a quedado enlazado a una referencia externa. La copia de entrada cierra ese acceso; la de salida evita otro acceso desde el getter.

### 3.4 `A_MAYUSCULAS`

La `Function<Producto, Producto>` construye un `new Producto(...)` con el nombre en may├║sculas y reutiliza ├║nicamente valores inmutables o copias del original. La prueba verifica `assertNotSame` y que el nombre del objeto original no cambia.

---

> Las fases siguientes se completar├ín en sus ramas correspondientes; no se anticipan salidas que todav├¡a no se han ejecutado.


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
Starting AgroSmartApplication using Java 21.0.11 with PID 23696 (C:\Users\pc\Downloads\MediTrack-repositorio-completo\agrosmart-final-meneses\target\classes started by pc in C:\Users\pc\Downloads\MediTrack-repositorio-completo\agrosmart-final-meneses)
The following 1 profile is active: "prod"
Netty started on port 8174 (http)
Started AgroSmartApplication in 13.411 seconds (process running for 14.291)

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

> Las fases siguientes se completarán en sus ramas correspondientes; no se anticipan salidas que todavía no se han ejecutado.

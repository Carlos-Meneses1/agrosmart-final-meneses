# Guion de defensa oral — máximo 5 minutos

## 0:00–0:25 — Identificación

- Activa cámara y comparte la pantalla.
- Muestra tu cédula unos segundos.
- Di: “Soy Carlos Vicente Meneses Morales, cédula terminada en `74`. Mi semilla usa la tabla `tbl_productos_base_74`, el puerto `8174` y la categoría `Banano`”.

## 0:25–0:55 — Historial

Ejecuta:

```powershell
git log --oneline --graph --all
git branch -a
```

Señala el commit separado de `IDENTIDAD.md`, las ramas por fase y los mensajes semánticos. No ocultes fechas ni merge commits.

## 0:55–1:35 — Arranque y base

Con Docker Desktop abierto, ejecuta o muestra la terminal donde está corriendo:

```powershell
.\mvnw.cmd spring-boot:run
```

Señala el perfil `prod` y el puerto `8174`. En otra terminal muestra:

```powershell
docker exec agrosmart-postgres psql -U agrosmart -d agrosmart_db -c "SELECT COUNT(*) FROM tbl_productos_base_74;"
```

El resultado debe ser `5`.

## 1:35–2:25 — Cuatro curl en vivo

```powershell
curl.exe http://localhost:8174/api/productos
curl.exe http://localhost:8174/api/productos/1
curl.exe -i http://localhost:8174/api/productos/9999
curl.exe "http://localhost:8174/api/agrosmart/publicidad?producto=Banano%20organico%20Cavendish&audiencia=supermercados%20mayoristas"
```

Indica: tres válidos, consulta individual, 404 y texto de IA/respaldo.

## 2:25–3:20 — Pregunta 1: boundedElastic

Abre `ProductoService.java` y señala `Mono.fromCallable(repository::findAll)` junto con `.subscribeOn(Schedulers.boundedElastic())`.

Respuesta sugerida:

> “`ProductoRepository` extiende `JpaRepository`, por lo que Hibernate termina usando JDBC bloqueante. En `obtenerProductosComercializables` difiero `findAll()` con `fromCallable` y traslado esa suscripción a `boundedElastic`. Si retiro `subscribeOn`, la consulta puede ejecutarse en `reactor-http-nio-*`, uno de los pocos hilos del event loop de Netty; mientras JDBC espera, ese hilo deja de atender otras solicitudes y la latencia de toda la API aumenta. Hago lo mismo con `findById` y con la llamada HTTP de LangChain4j”.

## 3:20–4:00 — Pregunta 2: defaultIfEmpty vs switchIfEmpty

Señala ambos operadores en `ProductoService`.

Respuesta sugerida:

> “Uso `defaultIfEmpty(PRODUCTO_GENERICO)` al final del listado porque un catálogo sin elementos válidos sigue siendo una respuesta normal y quiero emitir un valor de respaldo. En `buscarPorId`, un vacío representa que el recurso solicitado no existe; por eso `switchIfEmpty` cambia el flujo a `Mono.error(new ProductoNoEncontradoException(id))`. El `GlobalExceptionHandler` traduce ese error a HTTP 404. No son intercambiables porque uno entrega un dato y el otro cambia a otro publisher, en este caso uno de error”.

## 4:00–4:35 — Pregunta 3: copias defensivas

Abre `Producto.java` y señala constructor y getter.

Respuesta sugerida:

> “La copia del getter evita que quien recibe la lista modifique mi estado desde la salida, pero no protege la entrada. Sin la copia del constructor, el código que creó el producto conservaría la referencia original y podría agregar correos después, alterando el objeto sin usar ningún método suyo. Por eso copio al entrar y, al salir, genero otra copia inmodificable”.

## 4:35–5:00 — Pruebas y cierre

Ejecuta o muestra:

```powershell
.\mvnw.cmd test
```

Señala fallos 0 y errores 0. Termina indicando que el enlace del video está en `IDENTIDAD.md` y que fue verificado en incógnito.

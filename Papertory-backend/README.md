# Papertory (Backend Spring Boot)

Sistema de gestión de inventario para material promocional y *merchandising* basado en las especificaciones de `main.pdf` y el esquema PostgreSQL de `scripts/create.sql`, estructurado bajo el patrón **Fachada + DAO**.

---

## 1. Stack tecnológico y requisitos

- **Java**: 21 LTS (instalado en `/usr/lib/jvm/java-21-openjdk`)
- **Framework**: Spring Boot `3.5.16` (Web, Data JPA / Hibernate 6, Security, Validation)
- **Base de datos**: PostgreSQL 16+ (probado en PostgreSQL 18.7)
- **Autenticación**: JWT *stateless* (JJWT `0.12.7`) + BCrypt + RBAC (`admin`, `operador`)
- **Gestor de dependencias**: Maven (`mvn`)

> [!IMPORTANT]
> En el sistema, el `java` por defecto del `PATH` puede ser Java 8 y `.idea/misc.xml` apunta a `openjdk-26`.
> Para compilar y ejecutar el proyecto desde terminal usa siempre `JAVA_HOME=/usr/lib/jvm/java-21-openjdk`, y en IntelliJ IDEA selecciona **SDK 21** en *File → Project Structure → Project*.

---

## 2. Arquitectura del proyecto (Fachada + DAO)

Paquete raíz: `org.marcesoft.backend.papertory`

```text
src/main/java/org/marcesoft/backend/papertory/
├── PapertoryApplication.java          # Arranque Spring Boot
├── config/                            # SeguridadConfig, JwtPropiedades
├── seguridad/                         # JwtServicio, FiltroAutenticacionJwt, UsuarioPrincipal, UserDetailsService
├── modelo/                            # Entidades JPA y enumerados PostgreSQL
│   └── enums/                         # RolUsuario, TipoProducto, TipoMovimiento, ColorMerchandising, UserTypes
├── dao/                               # Interfaces DAO (sin acoplamiento a JPA); InformeDAO para consultas agregadas
│   └── impl/                          # Implementaciones JPA (@Repository + EntityManager)
├── dto/                               # Records DTO de entrada/salida con validación Jakarta
├── controlador/                       # Controladores REST + ManejadorGlobalExcepciones (ProblemDetail)
├── excepcion/                         # Jerarquía PapertoryExcepcion (400/401/404/409 semánticos)
└── fachada/                           # Interfaces de negocio (Fachada*)
    └── impl/                          # Servicios @Service, @Transactional y @PreAuthorize
```

### Reglas críticas del dominio y de PostgreSQL

1. **Enumerados nativos PostgreSQL (`usuario_rol`, `producto_tipo`, `movimiento_tipo`)**:
   Mapeados mediante subclases de `AbstractPostgresEnumType` para respetar el tipo `ENUM` nativo en `ddl-auto: validate`.
2. **Herencia de `Producto` (`MaterialPromocional` y `Merchandising`)**:
   Mapeada con `InheritanceType.JOINED`. En `create.sql`, `producto.tipo_producto` es inmutable y los triggers `CONSTRAINT TRIGGER ... DEFERRABLE INITIALLY DEFERRED` validan al hacer `COMMIT` que cada producto tenga exactamente una fila en su subtabla.
3. **Stock calculado (`v_existencia_stock`)**:
   `cantidad_actual` no se almacena. Se consulta mediante la entidad inmutable de solo lectura `ExistenciaStock` sobre la vista `v_existencia_stock`. En `ExistenciaDAOImpl` se fuerza `flush()` antes de leer la vista para reflejar cambios dentro de la misma transacción.
4. **Concurrencia e inmutabilidad en `Movimiento`**:
   - Los movimientos son inmutables (`UPDATE` y `DELETE` bloqueados por trigger en PostgreSQL). Los errores se compensan con `ajuste_entrada` / `ajuste_salida` (`FachadaMovimiento.registrarAjusteSobreMovimiento` hereda automáticamente la existencia y el evento del movimiento original).
   - `FachadaMovimientoImpl` ejecuta los registros bajo `@Transactional(isolation = Isolation.READ_COMMITTED)` y bloquea la existencia con `SELECT ... FOR UPDATE` (`LockModeType.PESSIMISTIC_WRITE`), en coherencia con el trigger `trg_movimiento_validar_insercion`.
5. **Baja de usuarios**:
   `FachadaUsuario.eliminarOAnonimizar(id)` elimina físicamente el usuario si no tiene movimientos, o lo desactiva y anonimiza (`activo = false`, `Usuario anonimizado <id>`, `anonimizado+<id>@invalid.example`, hash aleatorio) si posee historial.

---

## 3. Bases de datos y configuración

El proyecto utiliza dos bases de datos PostgreSQL creadas con `scripts/create.sql`:

- **`papertory`**: base de datos principal (`src/main/resources/application.yml`).
- **`papertory_test`**: base de datos exclusiva para pruebas de integración y concurrencia (`src/test/resources/application-test.yml`), ya que `existencia` y `movimiento` prohíben el `DELETE` por trigger y el rol `papertory_app` no tiene permiso `TRUNCATE`.

### Credenciales y variables de entorno (`application.yml`)

Los secretos no están en el repositorio. Se leen de un fichero `.env` en la carpeta del backend (`Papertory-backend/`)
(ignorado por git) o de variables de entorno del sistema, que tienen prioridad:

```bash
cp .env.example .env   # y rellenar PAPERTORY_DB_PASSWORD y PAPERTORY_JWT_SECRETO
```

| Propiedad / Variable | Valor por defecto | Descripción |
|---|---|---|
| `PAPERTORY_DB_URL` | `jdbc:postgresql://localhost:5432/papertory` | URL JDBC de PostgreSQL |
| `PAPERTORY_DB_USER` | `papertory_app` | Usuario de aplicación |
| `PAPERTORY_DB_PASSWORD` | *(obligatoria)* | Contraseña del rol `papertory_app` (también la usan los tests) |
| `PAPERTORY_JWT_SECRETO` | *(obligatoria)* | Clave HMAC-SHA256 en Base64 (mín. 256 bits): `openssl rand -base64 32` |
| `PAPERTORY_JWT_EXPIRACION_MS` | `86400000` (24h) | Duración del token JWT |
| `PAPERTORY_ADMIN_CORREO` / `PAPERTORY_ADMIN_CONTRASENA` | *(vacío)* | Primer administrador; solo se crea si no hay usuarios |

### Cómo reiniciar `papertory_test` desde cero (si fuese necesario)

```bash
psql -h localhost -U postgres -c "DROP DATABASE IF EXISTS papertory_test;"
psql -h localhost -U postgres -c "CREATE DATABASE papertory_test;"
psql -h localhost -U postgres -d papertory_test -f scripts/create.sql
```

---

## 4. Cómo compilar, probar y arrancar

### Compilar

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn test-compile
```

### Ejecutar todas las pruebas (integración + aceptación de concurrencia)

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn test
```

Pruebas incluidas en `src/test/java/org/marcesoft/backend/papertory/`:
- `PapertoryIntegracionTest`: valida `ddl-auto: validate`, catálogo (`MaterialPromocional` y `Merchandising`), existencias, fecha de apertura única, movimientos, ajustes con herencia de evento, anonimización, JWT y RBAC (`@WithMockUser`).
- `ApiRestIntegracionTest`: API REST extremo a extremo con MockMvc y JWT real (login, 401/403/400/404/409, RBAC admin/operador, flujo recepción → salida → ajuste → devolución, anonimización, cambio de la contraseña propia).
- `CatalogoApiIntegracionTest`: edición, listados con filtros (VAT, tipo, código, rango de fechas de eventos) y borrado de proveedores, localizaciones, eventos y productos, incluido el 409 si tienen existencias o movimientos asociados.
- `IdiomaApiIntegracionTest`: los errores en castellano, gallego e inglés según `Accept-Language` (login, 404 con argumentos, validación, 401 y 403).
- `MensajesTest`: los tres `messages*.properties` tienen las mismas claves y huecos.
- `InformeApiIntegracionTest`: informes de stock, stock bajo, localizaciones, movimientos por período y consumo por evento sobre un escenario conocido.
- `ConcurrenciaStockAceptacionTest`: verifica la prueba de aceptación de `main.pdf` (saldo inicial `10`, dos salidas concurrentes de `7` y `5` → exactamente una tiene éxito y otra falla con `ConflictoEstadoExcepcion`, dejando saldo `3` o `5`).

### Ejecutar una prueba concreta

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn -Dtest=ConcurrenciaStockAceptacionTest test
```

### Arrancar la aplicación

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080/api`.

### Arrancar con Docker

`compose.yaml` levanta PostgreSQL 18 (con el esquema de `scripts/create.sql`) y el backend:

```bash
cp .env.example .env   # rellenar PAPERTORY_DB_PASSWORD, PAPERTORY_JWT_SECRETO y PAPERTORY_POSTGRES_PASSWORD
docker compose up --build -d
docker compose logs -f app
```

- La API queda en `http://localhost:8080/api`; PostgreSQL se publica en `127.0.0.1:5433` para no chocar con uno local en `5432`.
- El esquema y la contraseña de `papertory_app` solo se aplican la primera vez, con el volumen `pgdata` vacío. Para empezar de cero: `docker compose down -v`.
- La imagen se construye sin ejecutar las pruebas, que siguen necesitando `papertory_test` (ver arriba).

---

## 5. API REST

Todas las rutas salvo `POST /api/auth/login` (y `/actuator/health`) requieren la cabecera
`Authorization: Bearer <token>`. Los errores se devuelven como `application/problem+json` (RFC 9457);
los de validación incluyen la propiedad `errores` (campo → mensaje).

Los textos de error (`title`, `detail` y `errores`) salen en el idioma de la cabecera `Accept-Language`:
castellano (por defecto, también para idiomas no admitidos), gallego (`gl`) o inglés (`en`), en
`src/main/resources/messages.properties`, `messages_gl.properties` y `messages_en.properties`. Las excepciones
de dominio llevan la clave del mensaje y sus argumentos (`new ConflictoEstadoExcepcion("producto.con-existencias")`),
y las anotaciones de validación la clave entre llaves (`message = "{validacion.nombre.obligatorio}"`).

| Código | Causa |
|---|---|
| `400` | Validación (`@Valid`), `ReglaNegocioExcepcion`, parámetro mal formado o filtros combinados |
| `401` | Sin token, token inválido/caducado, usuario inactivo o credenciales incorrectas |
| `403` | El rol no tiene permiso (`@PreAuthorize` en las fachadas) |
| `404` | `RecursoNoEncontradoExcepcion` |
| `409` | `ConflictoEstadoExcepcion` (duplicados, saldo insuficiente, borrado con dependencias) |

| Recurso | Endpoints | Escritura |
|---|---|---|
| Autenticación | `POST /api/auth/login` | pública |
| Usuarios | `GET /api/usuarios[?soloActivos=true]`, `GET /yo`, `PUT /yo/contrasena`, `GET /{id}`, `GET /{id}/movimientos`, `POST`, `PUT /{id}`, `DELETE /{id}` (borra o anonimiza) | admin (`/yo` y `/yo/contrasena`: cualquiera) |
| Proveedores | `GET /api/proveedores[?vatid=]`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` | admin |
| Localizaciones | `GET /api/localizaciones`, `GET /{id}`, `GET /{id}/existencias`, `POST`, `PUT /{id}`, `DELETE /{id}` | admin |
| Eventos | `GET /api/eventos[?desde=&hasta=]`, `GET /{id}`, `GET /{id}/movimientos`, `POST`, `PUT /{id}`, `DELETE /{id}` | admin |
| Productos | `GET /api/productos[?tipo=\|soloActivos=\|codigo=]`, `GET /{id}`, `GET /{id}/existencias`, `GET /{id}/stock`, `POST /material-promocional`, `POST /merchandising`, `PUT /material-promocional/{id}`, `PUT /merchandising/{id}`, `PATCH /{id}/activo`, `DELETE /{id}` | admin |
| Existencias | `GET /api/existencias[?idProducto=\|idLocalizacion=]`, `GET /{id}`, `GET /{id}/movimientos`, `POST` (recepción), `PATCH /{id}/apertura` | admin y operador |
| Movimientos | `GET /api/movimientos[?idExistencia=\|idEvento=\|idUsuario=]`, `GET /{id}`, `POST`, `POST /ajustes` | admin y operador |
| Informes | `GET /api/informes/stock[?tipo=&soloActivos=]`, `GET /stock-bajo?umbral=N`, `GET /localizaciones`, `GET /movimientos[?desde=&hasta=]`, `GET /eventos[?desde=&hasta=]`, `GET /eventos/{id}` | solo lectura (admin y operador) |

### Informes de inventario

Calculados en PostgreSQL a partir de `v_existencia_stock` y `movimiento` (`InformeDAO` → `FachadaInforme`):

- **`/stock`**: stock actual de cada producto (también los que tienen 0), con desglose por localización y número de lotes con saldo.
- **`/stock-bajo?umbral=N`**: productos activos con stock total ≤ N, de menor a mayor; candidatos a reposición.
- **`/localizaciones`**: qué hay en cada localización y cuántas unidades suma.
- **`/movimientos`**: unidades por tipo (`salidas`, `devoluciones`, `perdidas`, `ajustesEntrada`, `ajustesSalida`) y `variacionNeta` por producto en el período (por la fecha del movimiento).
- **`/eventos`**: lo mismo por evento, con `consumoNeto` = salidas + pérdidas + ajustes de salida − devoluciones − ajustes de entrada.

Existencias y movimientos no tienen `PUT` ni `DELETE` (son inmutables). El usuario de un movimiento
se toma siempre del token. Los enumerados viajan por su nombre Java (`SALIDA`, `AJUSTE_ENTRADA`,
`MERCHANDISING`, `VERDE`, `OPERADOR`...).

Ejemplo:

```bash
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"correo":"admin@example.org","contrasena":"..."}' | jq -r .token)
curl -s localhost:8080/api/existencias -H "Authorization: Bearer $TOKEN"
```

---

## 6. Cómo avanzar el proyecto

### Primer usuario `admin`
`FachadaUsuario.crear(...)` exige `ROLE_ADMIN`. Para el primer arranque, define en `.env`
`PAPERTORY_ADMIN_CORREO` y `PAPERTORY_ADMIN_CONTRASENA` (mín. 8 caracteres): `InicializadorAdministrador`
crea el administrador solo si la tabla `usuario` está vacía. Después, borra la contraseña del `.env`.

### Cómo añadir o modificar una funcionalidad (guía rápida)
1. **Entidad/Modelo (`modelo/`)**: ajusta la entidad y comprueba que `scripts/create.sql` coincide (Hibernate `ddl-auto: validate` fallará al arrancar si hay discrepancias).
2. **DAO (`dao/` + `dao/impl/`)**: añade el método en la interfaz DAO e impleméntalo con `EntityManager` en `dao/impl/`. Nunca expongas `EntityManager` fuera de `dao/impl/`.
3. **DTOs (`dto/`)**: define o actualiza los `record` de entrada (con anotaciones `jakarta.validation`) y salida.
4. **Fachada (`fachada/` + `fachada/impl/`)**: encapsula la transacción (`@Transactional`), las reglas de negocio y el control RBAC (`@PreAuthorize`).
5. **Controlador (`controlador/`)**: delega exclusivamente en la fachada; sin lógica de negocio ni acceso a DAOs.
   Los mensajes de error nuevos van en los tres `messages*.properties` (`MensajesTest` comprueba que no falte ninguno).
6. **Pruebas (`src/test/...`)**: añade casos en `PapertoryIntegracionTest` o una nueva clase `*Test` usando sufijos únicos (`UUID`) para no colisionar con restricciones `UNIQUE` en `papertory_test`.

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
├── dao/                               # Interfaces DAO (sin acoplamiento a JPA)
│   └── impl/                          # Implementaciones JPA (@Repository + EntityManager)
├── dto/                               # Records DTO de entrada/salida con validación Jakarta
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

Los secretos no están en el repositorio. Se leen de un fichero `.env` en la raíz del proyecto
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
- `ConcurrenciaStockAceptacionTest`: verifica la prueba de aceptación de `main.pdf` (saldo inicial `10`, dos salidas concurrentes de `7` y `5` → exactamente una tiene éxito y otra falla con `ConflictoEstadoExcepcion`, dejando saldo `3` o `5`).

### Ejecutar una prueba concreta

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn -Dtest=ConcurrenciaStockAceptacionTest test
```

### Arrancar la aplicación

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn spring-boot:run
```

*(Nota: actualmente no hay controladores REST expuestos todavía; el contexto arranca en el puerto `8080` con la capa de seguridad JWT, DAOs y Fachadas listas.)*

---

## 5. Cómo avanzar el proyecto (próximos pasos recomendados)

### Paso 1: Crear el primer usuario `admin` (seed inicial)
`FachadaUsuario.crear(...)` exige `ROLE_ADMIN`. Para poder autenticarte inicialmente al probar la API REST, crea un inicializador opcional (por ejemplo un `CommandLineRunner` bajo perfil `dev` o cuando `usuarioDAO.listarTodos().isEmpty()`) que inserte un administrador usando `PasswordEncoder` (BCrypt), o insértalo manualmente en PostgreSQL con un hash BCrypt válido.

### Paso 2: Añadir la capa Web / Controladores REST
Crear el paquete `org.marcesoft.backend.papertory.controlador` (o `web`) delegando exclusivamente en las interfaces `Fachada*`:
- `AutenticacionControlador` (`/api/auth/login` → `FachadaAutenticacion.autenticar(...)`, ya permitido sin token en `SeguridadConfig`)
- `UsuarioControlador` (`/api/usuarios` → `FachadaUsuario`)
- `ProductoControlador` (`/api/productos` → `FachadaProducto`)
- `ProveedorControlador` (`/api/proveedores` → `FachadaProveedor`)
- `LocalizacionControlador` (`/api/localizaciones` → `FachadaLocalizacion`)
- `EventoControlador` (`/api/eventos` → `FachadaEvento`)
- `ExistenciaControlador` (`/api/existencias` → `FachadaExistencia`)
- `MovimientoControlador` (`/api/movimientos` → `FachadaMovimiento`, extrayendo el `idUsuario` desde `@AuthenticationPrincipal UsuarioPrincipal`)

### Paso 3: Manejador global de excepciones REST (`@RestControllerAdvice`)
Mapear las excepciones de `excepcion/` y validación a códigos HTTP estándar:
- `RecursoNoEncontradoExcepcion` → `404 Not Found`
- `ConflictoEstadoExcepcion` → `409 Conflict`
- `ReglaNegocioExcepcion` / `MethodArgumentNotValidException` → `400 Bad Request`
- `AutenticacionExcepcion` → `401 Unauthorized`
- `AccessDeniedException` → `403 Forbidden`

### Paso 4: Cómo añadir o modificar una funcionalidad (guía rápida)
1. **Entidad/Modelo (`modelo/`)**: ajusta la entidad y comprueba que `scripts/create.sql` coincide (Hibernate `ddl-auto: validate` fallará al arrancar si hay discrepancias).
2. **DAO (`dao/` + `dao/impl/`)**: añade el método en la interfaz DAO e impleméntalo con `EntityManager` en `dao/impl/`. Nunca expongas `EntityManager` fuera de `dao/impl/`.
3. **DTOs (`dto/`)**: define o actualiza los `record` de entrada (con anotaciones `jakarta.validation`) y salida.
4. **Fachada (`fachada/` + `fachada/impl/`)**: encapsula la transacción (`@Transactional`), las reglas de negocio y el control RBAC (`@PreAuthorize`).
5. **Pruebas (`src/test/...`)**: añade casos en `PapertoryIntegracionTest` o una nueva clase `*Test` usando sufijos únicos (`UUID`) para no colisionar con restricciones `UNIQUE` en `papertory_test`.

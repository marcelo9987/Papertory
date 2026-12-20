# Despliegue gratuito: Neon + Render + Vercel

| Pieza | Servicio | Plan gratuito |
|---|---|---|
| PostgreSQL | [Neon](https://neon.com) | ~0,5 GB; se suspende a los 5 min sin uso y despierta en segundos |
| Backend (Spring Boot) | [Render](https://render.com), servicio web Docker | 512 MB; **se duerme a los 15 min sin uso** y tarda ~1 min en despertar |
| Front (Next.js) | [Vercel](https://vercel.com), plan Hobby | Solo uso no comercial |

Dirección pública: **https://www.papertory.eu** (ver [4. Dominio propio](#4-dominio-propio-papertoryeu)).

El navegador solo habla con Vercel: Next reenvía `/api/*` al backend de Render (`rewrites` en
`Papertory-frontend/next.config.ts`), así que no hace falta CORS. Vercel espera al backend hasta 120 s; el front
espera 100 s y, si una petición tarda más de 4 s, muestra el aviso "el servidor se está poniendo en marcha"
(`components/AvisoServidor`). El login despierta el backend al abrirse (`/api/salud` → `/actuator/health`).

Los valores secretos de este documento están en `Papertory-backend/.env.neon` (ignorado por git). Nunca se
suben al repositorio.

## 1. Base de datos en Neon

1. Proyecto en la región **AWS Frankfurt** (`eu-central-1`), solo Postgres (sin Auth, Storage, etc.).
2. Crear el esquema con `scripts/create.sql` tal cual, con la conexión **directa** (sin `-pooler`) del
   propietario (`neondb_owner`), cambiando antes la contraseña de `papertory_app` por una aleatoria:

   ```bash
   cd Papertory-backend
   set -a; . ./.env.neon; set +a
   sed "s/'cambiar_en_produccion'/'$PAPERTORY_DB_PASSWORD'/" scripts/create.sql \
     | psql "$NEON_URL" -v ON_ERROR_STOP=1 -q
   ```

   Resultado esperado: 9 tablas, 1 vista, 9 triggers, 3 tipos enumerados y el rol `papertory_app`.
3. URL para el backend: `jdbc:postgresql://<host-directo>/neondb?sslmode=require`. No usar el host `-pooler`
   (PgBouncer en modo transacción no se lleva bien con Hibernate y su pool).

## 2. Backend en Render

*New → Web Service*, desde el repositorio de GitHub:

| Campo | Valor |
|---|---|
| Root Directory | `Papertory-backend` |
| Runtime / Language | Docker (usa el `Dockerfile`) |
| Region | Frankfurt (la misma que Neon) |
| Instance Type | Free |
| Health Check Path | `/actuator/health` |

Variables de entorno (*Environment*), con los valores de `.env.neon`:

| Variable | Para qué |
|---|---|
| `PAPERTORY_DB_URL` | JDBC de Neon con `sslmode=require` |
| `PAPERTORY_DB_USER` | `papertory_app` |
| `PAPERTORY_DB_PASSWORD` | Contraseña de `papertory_app` |
| `PAPERTORY_JWT_SECRETO` | Clave HMAC en Base64 (distinta de la de local) |
| `PAPERTORY_ADMIN_CORREO` / `PAPERTORY_ADMIN_CONTRASENA` | Primer administrador; solo se usa si no hay usuarios |
| `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1` (que la JVM quepa en 512 MB y arranque antes) |

`PORT` no hace falta: Render la define y el backend la usa (`server.port: ${PORT:8080}`).
Probado en local con `-XX:MaxRAM=512m`: arranca en ~10 s y la JVM ocupa ~350 MB.
En Render la CPU gratuita es muy poca: el primer arranque tardó 104 s. `-XX:TieredStopAtLevel=1` (solo el compilador
rápido C1) lo reduce a la mitad (medido en local con `--cpus 0.2`: 185 s → 90 s), a costa de algo de rendimiento
sostenido que en esta aplicación no se nota.

Tras el primer arranque: entrar con el administrador, cambiar su contraseña en **/perfil** (y, si se quiere, el
correo en **/usuarios**) y **borrar `PAPERTORY_ADMIN_CONTRASENA` de Render**.

## 3. Front en Vercel

*Add New → Project*, desde el mismo repositorio:

| Campo | Valor |
|---|---|
| Root Directory | `Papertory-frontend` |
| Framework Preset | Next.js |
| Variable `PAPERTORY_API_URL` | La URL de Render, p. ej. `https://papertory-backend.onrender.com` (sin `/` final) |
| Variable `PAPERTORY_GATOS_HTTP` | Opcional: `false` para quitar los gatos de http.cat |

Las dos variables se leen al compilar: si se cambian, hay que volver a desplegar.

## 4. Dominio propio: papertory.eu

La aplicación se sirve en **https://www.papertory.eu**. `https://papertory.eu` redirige allí (308), y
`https://papertory.vercel.app` sigue funcionando.

El dominio está registrado en [Dinahosting](https://dinahosting.com), que también gestiona el DNS. En Vercel
(*Settings → Domains*) se añaden `papertory.eu` y `www.papertory.eu`, con `www` como principal, y en el DNS de
Dinahosting se crean los registros que indica Vercel en esa página: un **A** para `papertory.eu` y un **CNAME** para
`www`. En `www` no puede quedar ningún otro registro, como el A de redirección que Dinahosting pone por defecto.

Vercel emite y renueva solo el certificado HTTPS cuando el DNS es correcto; mientras tanto, HTTPS falla aunque HTTP
ya responda. Para comprobar el DNS sin cachés intermedias: `dig www.papertory.eu @1.1.1.1`.

El dominio no cambia nada en el backend ni en el CORS: el navegador sigue hablando solo con Vercel.

## 5. Después

- Cada `git push` a `main` vuelve a desplegar el backend (Render) y el front (Vercel).
- Los cambios del esquema **no** se aplican solos: hay que lanzarlos a mano contra Neon (y Hibernate
  `ddl-auto: validate` impide arrancar si el esquema no coincide con las entidades).
- La contraseña de `neondb_owner` puede regenerarse en el panel de Neon (*Roles*); después, actualizar
  `NEON_URL` en `.env.neon`. No afecta a la aplicación, que usa `papertory_app`.
- MCP de Neon (si se instaló para el paso 1): `claude mcp remove neon` y retirar la autorización en la cuenta
  de Neon.

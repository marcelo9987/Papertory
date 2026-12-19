# Papertory (Frontend Next.js)

Interfaz web de Papertory sobre la API REST de `Papertory-backend/`.

- **Next.js 16** (App Router, `src/`), React 19 con React Compiler, TypeScript.
- **axios** para la API; CSS propio (sin frameworks).
- Sesión con el JWT del backend guardado en `localStorage`.

## Arrancar en desarrollo

Primero arranca el backend (ver `../Papertory-backend/README.md`), en `http://localhost:8080`. Después:

```bash
npm install
npm run dev
```

La aplicación queda en `http://localhost:3000`.

Next reenvía las peticiones a `/api/*` al backend (`rewrites` en `next.config.ts`), así que el navegador
solo habla con el front y no hace falta CORS. Si el backend está en otra URL:

```bash
PAPERTORY_API_URL=http://otro-host:8080 npm run dev
```

Los errores fuera de las ventanas modales muestran el gato de [http.cat](https://http.cat) de su código HTTP.
Para quitarlos (por ejemplo, en un equipo sin internet o en una demo seria):

```bash
PAPERTORY_GATOS_HTTP=false npm run dev
```

> En `npm run build` estas variables se fijan al compilar: defínelas antes del build. También se pueden poner
> en un fichero `.env.local` en esta carpeta (ignorado por git); con `next dev`, hay que reiniciarlo tras cambiarlo.

## Estructura

```text
src/
├── app/
│   ├── login/                 # Inicio de sesión (pública)
│   ├── not-found.tsx          # Página 404 para rutas que no existen
│   └── (panel)/               # Pantallas con sesión: layout con menú y redirección al login
│       ├── page.tsx           # Inicio: resumen y stock bajo
│       ├── productos/         # Listado, detalle, alta y edición (alta/edición: solo admin)
│       ├── existencias/       # Lotes, recepción de mercancía y fecha de apertura
│       ├── movimientos/       # Listado, registro y corrección con ajustes
│       ├── informes/          # Stock, localizaciones, movimientos por período y por evento
│       ├── proveedores/       # Gestión en ventana modal (solo admin)
│       ├── localizaciones/    #   "
│       ├── eventos/           #   "
│       └── usuarios/          #   "
├── components/                # Menu, ProductoForm, TablaMovimientos, Dialogo (ventana modal común), *Dialogo,
│                              # MensajeError (errores con su gato de http.cat)...
├── context/AuthContext.tsx    # Sesión: login, logout, rol
├── lib/
│   ├── api/                   # Una función por endpoint del backend
│   ├── sesion.ts              # Lectura/escritura de la sesión en localStorage
│   ├── errores.ts             # Traduce los ProblemDetail del backend a mensajes
│   ├── formato.ts             # Fechas, números y nombres de los enumerados
│   └── useCarga.ts            # Hook para cargar datos con estado de carga y error
└── types/index.ts             # Tipos de los DTO del backend
```

## Pendiente

- Ficha del propio usuario y cambio de contraseña (`GET /api/usuarios/yo`).
- Pruebas automáticas.

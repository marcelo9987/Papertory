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

Cuando un error ocupa el sitio del contenido (una pantalla o una sección que no se puede cargar) se muestra el gato
de [http.cat](https://http.cat) de su código HTTP. Los errores de formularios y acciones van solo con el texto.
Para quitarlos (por ejemplo, en un equipo sin internet o en una demo seria):

```bash
PAPERTORY_GATOS_HTTP=false npm run dev
```

> En `npm run build` estas variables se fijan al compilar: defínelas antes del build. También se pueden poner
> en un fichero `.env.local` en esta carpeta (ignorado por git); con `next dev`, hay que reiniciarlo tras cambiarlo.

## Despliegue

Ver [`DESPLIEGUE.md`](../DESPLIEGUE.md) (Vercel + Render + Neon, gratis). Como el backend de Render se duerme tras
15 minutos sin uso, las peticiones esperan hasta 100 s y, si tardan más de 4 s, aparece un aviso de que el
servidor se está poniendo en marcha (`components/AvisoServidor`). El login lo despierta al abrirse
(`/api/salud`, que Next reenvía a `/actuator/health`).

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
│       ├── usuarios/          #   "
│       └── perfil/            # Datos propios y cambio de la contraseña propia (cualquier rol)
├── components/                # Menu, ProductoForm, TablaMovimientos, Dialogo (ventana modal común), *Dialogo,
│                              # MensajeError (errores; gato de http.cat si falta el contenido)...
├── context/
│   ├── AuthContext.tsx        # Sesión: login, logout, rol
│   └── IdiomaContext.tsx      # Idioma: useIdioma() -> { t, formatearNumero, cambiarIdioma }
├── i18n/                      # Textos de la interfaz: es.ts (referencia), gl.ts, en.ts e index.ts
├── lib/
│   ├── api/                   # Una función por endpoint del backend
│   ├── sesion.ts              # Lectura/escritura de la sesión en localStorage
│   ├── idioma.ts              # Idioma elegido en localStorage (o el del navegador)
│   ├── errores.ts             # Traduce los ProblemDetail del backend a mensajes
│   ├── formato.ts             # Fechas
│   └── useCarga.ts            # Hook para cargar datos con estado de carga y error
└── types/index.ts             # Tipos de los DTO del backend
```

## Idiomas

La interfaz está en castellano, gallego e inglés. Se elige en el menú (y en el login); la primera vez se usa el
idioma del navegador si es uno de los tres, y si no, castellano. La elección se guarda en `localStorage`.

Los textos están en `src/i18n/`, un fichero por idioma. `es.ts` es la referencia; `gl.ts` y `en.ts` tienen su
tipo, así que **si a un idioma le falta un texto (o le sobra), el proyecto no compila**. En los componentes:

```tsx
const { t, formatearNumero } = useIdioma();

<h1>{t.proveedores.titulo}</h1>
setAviso(t.proveedores.creado(guardado.nombre));   // textos con datos: funciones
```

- **Añadir un texto**: ponerlo en `es.ts` y luego en `gl.ts` y `en.ts` (el compilador avisa de los que falten).
- **Añadir un idioma**: copiar `en.ts`, traducirlo y registrarlo en `IDIOMAS` (`src/i18n/index.ts`).

Los mensajes de error del backend también llegan en el idioma de la interfaz: el front lo envía en la cabecera
`Accept-Language` y el backend responde con sus `messages_*.properties`.

Lo que no se traduce: los datos (nombres de productos, eventos...) y los controles nativos del navegador (avisos de campo obligatorio, formato de `<input type="date">`), que van en el idioma del navegador.

## Pendiente

- Pruebas automáticas.

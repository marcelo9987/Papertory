import axios from "axios";
import { borrarSesion, leerSesion } from "@/lib/sesion";
import { leerIdioma } from "@/lib/idioma";

// Las rutas /api/* las reenvía Next al backend (ver next.config.ts).
// En el despliegue gratuito (Render) el backend se apaga tras 15 minutos sin uso y tarda cerca de un minuto
// en arrancar; Vercel espera al backend hasta 120 s. Por eso el front espera 100 s y, si una petición tarda,
// avisa de que el servidor está arrancando (ver AvisoServidor).
export const api = axios.create({
    baseURL: "/api",
    timeout: 100_000,
});

// ---- Peticiones lentas ----
const AVISO_TRAS_MS = 4000;
const EVENTO_LENTAS = "papertory:peticiones-lentas";
const temporizadores = new WeakMap<object, ReturnType<typeof setTimeout>>();
const marcadasLentas = new WeakSet<object>();
let lentas = 0;

const avisarLentas = () => window.dispatchEvent(new CustomEvent<number>(EVENTO_LENTAS, { detail: lentas }));

const empezar = (config: object) => {
    temporizadores.set(config, setTimeout(() => {
        marcadasLentas.add(config);
        lentas++;
        avisarLentas();
    }, AVISO_TRAS_MS));
};

const terminar = (config: object | undefined) => {
    if (!config) return;
    clearTimeout(temporizadores.get(config));
    if (marcadasLentas.delete(config)) {
        lentas--;
        avisarLentas();
    }
};

// Llama a escuchar(n) cada vez que cambia el número de peticiones que llevan más de 4 s; devuelve la baja
export const escucharPeticionesLentas = (escuchar: (n: number) => void) => {
    const manejador = (e: Event) => escuchar((e as CustomEvent<number>).detail);
    window.addEventListener(EVENTO_LENTAS, manejador);
    return () => window.removeEventListener(EVENTO_LENTAS, manejador);
};

// Petición sin efectos que despierta el backend (lo llama el login al abrirse, mientras se escribe la contraseña)
export const despertarServidor = () => {
    api.get("/salud").catch(() => {
        // Si falla, ya lo dirá la petición de verdad
    });
};

// Añade el token JWT y el idioma de la interfaz a cada petición
// (el backend responde los mensajes de error en ese idioma)
api.interceptors.request.use((config) => {
    const sesion = leerSesion();
    if (sesion) {
        config.headers.Authorization = `Bearer ${sesion.token}`;
    }
    config.headers["Accept-Language"] = leerIdioma();
    empezar(config);
    return config;
});

// Si el backend responde 401 (token caducado o usuario desactivado), se cierra la sesión.
// El login también devuelve 401 con credenciales incorrectas: ese caso lo gestiona su formulario.
api.interceptors.response.use(
    (respuesta) => {
        terminar(respuesta.config);
        return respuesta;
    },
    (error) => {
        terminar(error.config);
        const esLogin = error.config?.url?.startsWith("/auth/");
        if (error.response?.status === 401 && !esLogin) {
            borrarSesion();
            window.location.href = "/login";
        }
        return Promise.reject(error);
    }
);

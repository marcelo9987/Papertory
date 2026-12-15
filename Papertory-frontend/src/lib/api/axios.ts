import axios from "axios";
import { borrarSesion, leerSesion } from "@/lib/sesion";

// Las rutas /api/* las reenvía Next al backend (ver next.config.ts).
export const api = axios.create({
    baseURL: "/api",
    timeout: 10000,
});

// Añade el token JWT a cada petición
api.interceptors.request.use((config) => {
    const sesion = leerSesion();
    if (sesion) {
        config.headers.Authorization = `Bearer ${sesion.token}`;
    }
    return config;
});

// Si el backend responde 401 (token caducado o usuario desactivado), se cierra la sesión.
// El login también devuelve 401 con credenciales incorrectas: ese caso lo gestiona su formulario.
api.interceptors.response.use(
    (respuesta) => respuesta,
    (error) => {
        const esLogin = error.config?.url?.startsWith("/auth/");
        if (error.response?.status === 401 && !esLogin) {
            borrarSesion();
            window.location.href = "/login";
        }
        return Promise.reject(error);
    }
);

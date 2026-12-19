import { RespuestaLogin } from "@/types";

// La sesión (token JWT + datos del usuario) se guarda en localStorage para sobrevivir a recargas.
const CLAVE = "papertory.sesion";

export type Sesion = RespuestaLogin & {
    // Momento (ms desde epoch) en que caduca el token
    expiraEn: number;
};

export const leerSesion = (): Sesion | null => {
    if (typeof window === "undefined") return null;
    const texto = localStorage.getItem(CLAVE);
    if (!texto) return null;
    try {
        const sesion: Sesion = JSON.parse(texto);
        if (Date.now() >= sesion.expiraEn) {
            localStorage.removeItem(CLAVE);
            return null;
        }
        return sesion;
    } catch {
        localStorage.removeItem(CLAVE);
        return null;
    }
};

export const guardarSesion = (respuesta: RespuestaLogin): Sesion => {
    const sesion: Sesion = { ...respuesta, expiraEn: Date.now() + respuesta.expiraEnMs };
    localStorage.setItem(CLAVE, JSON.stringify(sesion));
    return sesion;
};

export const borrarSesion = () => {
    localStorage.removeItem(CLAVE);
};

// Cambia datos del usuario en la sesión guardada (por ejemplo, si edita su propio nombre)
export const actualizarSesion = (sesion: Sesion, cambios: Partial<RespuestaLogin>): Sesion => {
    const nueva: Sesion = { ...sesion, ...cambios };
    localStorage.setItem(CLAVE, JSON.stringify(nueva));
    return nueva;
};

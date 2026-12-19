import axios from "axios";

// El backend devuelve los errores como ProblemDetail (RFC 9457):
// { title, status, detail, errores?: { campo: mensaje } }
type ProblemDetail = {
    title?: string;
    status?: number;
    detail?: string;
    errores?: Record<string, string>;
};

export type ErrorApi = {
    mensaje: string;
    // Código HTTP de la respuesta (502 si no contesta el backend); sin él, el error es del navegador
    estado?: number;
    // Errores de validación por campo (solo en respuestas 400 de @Valid)
    campos: Record<string, string>;
};

export const leerError = (error: unknown): ErrorApi => {
    if (axios.isAxiosError(error)) {
        // Sin respuesta, o con una respuesta que no es JSON: no ha contestado el backend.
        // (Si el backend está parado, el proxy de Next devuelve una página 404 en HTML.)
        const tipo = String(error.response?.headers["content-type"] ?? "");
        if (!error.response || !tipo.includes("json")) {
            return {
                mensaje: "No se puede conectar con el servidor. ¿Está arrancado el backend en el puerto 8080?",
                // 502 Bad Gateway: el proxy de Next no consigue hablar con el backend
                estado: 502,
                campos: {},
            };
        }
        const problema = error.response.data as ProblemDetail | undefined;
        return {
            mensaje: problema?.detail ?? problema?.title ?? `Error ${error.response.status}`,
            estado: error.response.status,
            campos: problema?.errores ?? {},
        };
    }
    return { mensaje: "Se ha producido un error inesperado", campos: {} };
};

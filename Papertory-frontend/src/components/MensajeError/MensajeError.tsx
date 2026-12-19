'use client';

import Link from "next/link";
import { ErrorApi, textoError } from "@/lib/errores";
import "./MensajeError.css";
import { useIdioma } from "@/context/IdiomaContext";

// Se pueden desactivar con PAPERTORY_GATOS_HTTP=false (ver next.config.ts)
const GATOS_HTTP = process.env.PAPERTORY_GATOS_HTTP !== "false";

// Gato de http.cat con el código HTTP. Si no se puede cargar (sin conexión a internet), no se muestra.
// no-referrer: http.cat no necesita saber desde qué página de Papertory se pide la imagen.
export const GatoHttp = ({ estado, ancho = 160 }: { estado: number, ancho?: number }) => GATOS_HTTP && (
    // eslint-disable-next-line @next/next/no-img-element -- imagen externa pequeña; next/image no aporta nada aquí
    <img className="gato-http" src={`https://http.cat/${estado}.jpg`} alt={`HTTP ${estado}`}
         title={`HTTP ${estado}`} width={ancho} height={Math.round(ancho * 0.8)}
         loading="lazy" referrerPolicy="no-referrer"
         onError={(e) => {
             e.currentTarget.style.display = "none";
         }}/>
);

// Mensaje de error de una petición a la API.
// El gato solo sale cuando el error ocupa el sitio de un contenido que no se ha podido cargar
// (conGato, ver Estado). En formularios y acciones (login, borrar...) el usuario solo necesita leer
// qué pasa para corregirlo, y la imagen distraería: ahí va solo el texto.
export const MensajeError = ({ error, conGato = false }: { error: ErrorApi | null, conGato?: boolean }) => {
    const { t } = useIdioma();
    if (!error) return null;
    const gato = conGato && error.estado !== undefined;
    return (
        <div className={`mensaje mensaje-error${gato ? " mensaje-gato" : ""}`} role="alert">
            {gato && <GatoHttp estado={error.estado!}/>}
            <span>{textoError(error, t)}</span>
        </div>
    );
};

// Pantalla de error completa, para cuando el error es lo único que hay en la pantalla: sin permiso (403),
// recurso o ruta que no existe (404)... Gato grande, título, mensaje y un botón para volver al inicio.
export const PaginaError = ({ estado, titulo, mensaje }: { estado?: number, titulo?: string, mensaje: string }) => {
    const { t } = useIdioma();
    const tituloPorDefecto = estado === 403 ? t.paginaError.titulo403
        : estado === 404 ? t.paginaError.titulo404
            : t.paginaError.tituloOtro;

    return (
        <div className="pagina-error">
            <div className="pagina-error-tarjeta">
                {estado && <GatoHttp estado={estado} ancho={375}/>}
                <h1>{titulo ?? tituloPorDefecto}</h1>
                <p className="texto-suave">{mensaje}</p>
                <Link href="/" className="boton">{t.paginaError.volver}</Link>
            </div>
        </div>
    );
};

// Lo mismo a partir del error de una petición a la API
export const PaginaErrorApi = ({ error }: { error: ErrorApi }) => {
    const { t } = useIdioma();
    return <PaginaError estado={error.estado} mensaje={textoError(error, t)}/>;
};

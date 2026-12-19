'use client';

import { FormEvent, ReactNode, useEffect, useRef } from "react";
import { ErrorApi, textoError } from "@/lib/errores";
import "./Dialogo.css";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    titulo: string;
    // Error de la última vez que se intentó guardar (se muestra arriba del formulario)
    error: ErrorApi | null;
    enviando: boolean;
    // Texto del botón de guardar, p. ej. "Crear proveedor" o "Guardar cambios"
    textoGuardar: string;
    onGuardar: () => void;
    onCerrar: () => void;
    // Los campos del formulario
    children: ReactNode;
};

// Ventana modal (elemento <dialog> nativo) con un formulario: cabecera, mensaje de error,
// campos y botones de Cancelar/Guardar. Se abre al montarse; Esc, la × o "Cancelar" la cierran
// y avisan al padre con onCerrar.
export const Dialogo = ({ titulo, error, enviando, textoGuardar, onGuardar, onCerrar, children }: Props) => {
    const dialogo = useRef<HTMLDialogElement>(null);
    const { t } = useIdioma();

    // showModal() pone el foco en el primer elemento enfocable (la ×) y anula el autoFocus de React,
    // así que después se lleva el foco al primer campo del formulario
    useEffect(() => {
        dialogo.current?.showModal();
        dialogo.current?.querySelector<HTMLElement>("input, select, textarea")?.focus();
    }, []);

    const enviar = (e: FormEvent) => {
        e.preventDefault();
        onGuardar();
    };

    return (
        <dialog ref={dialogo} className="dialogo" onClose={onCerrar} aria-labelledby="titulo-dialogo">
            <form onSubmit={enviar}>
                <header className="dialogo-cabecera">
                    <h2 id="titulo-dialogo">{titulo}</h2>
                    <button type="button" className="dialogo-cerrar" aria-label={t.comun.cerrar}
                            onClick={() => dialogo.current?.close()}>×</button>
                </header>

                {error && <div className="mensaje mensaje-error">{textoError(error, t)}</div>}

                <div className="formulario">
                    {children}

                    <div className="botones-formulario dialogo-botones">
                        <button type="button" className="boton-secundario"
                                onClick={() => dialogo.current?.close()}>{t.comun.cancelar}</button>
                        <button type="submit" className="boton" disabled={enviando}>
                            {enviando ? t.comun.guardando : textoGuardar}
                        </button>
                    </div>
                </div>
            </form>
        </dialog>
    );
};

// Mensaje de error de validación de un campo concreto (propiedad "errores" del ProblemDetail)
export const ErrorCampo = ({ error, campo }: { error: ErrorApi | null, campo: string }) =>
    error?.campos[campo] ? <small className="error-campo">{error.campos[campo]}</small> : null;

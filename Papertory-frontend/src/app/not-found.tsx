'use client';

import { useEffect } from "react";
import { useIdioma } from "@/context/IdiomaContext";
import { PaginaError } from "@/components/MensajeError/MensajeError";
import "./not-found.css";

// Cualquier ruta que no exista en la aplicación.
// Es un componente de cliente para mostrarse en el idioma elegido (está en localStorage).
const NoEncontrada = () => {
    const { t } = useIdioma();

    useEffect(() => {
        document.title = `${t.noEncontrada.titulo} · Papertory`;
    }, [t]);

    return (
        <main className="no-encontrada">
            <PaginaError estado={404} titulo={t.noEncontrada.titulo} mensaje={t.noEncontrada.texto}/>
        </main>
    );
};

export default NoEncontrada;

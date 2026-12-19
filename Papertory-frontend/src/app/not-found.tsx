'use client';

import { useEffect } from "react";
import Link from "next/link";
import { useIdioma } from "@/context/IdiomaContext";
import { GatoHttp } from "@/components/MensajeError/MensajeError";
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
            <div className="no-encontrada-tarjeta">
                <GatoHttp estado={404} ancho={375}/>
                <h1>{t.noEncontrada.titulo}</h1>
                <p className="texto-suave">{t.noEncontrada.texto}</p>
                <Link href="/" className="boton">{t.noEncontrada.volver}</Link>
            </div>
        </main>
    );
};

export default NoEncontrada;

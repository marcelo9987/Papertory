import type { Metadata } from "next";
import Link from "next/link";
import { GatoHttp } from "@/components/MensajeError/MensajeError";
import "./not-found.css";

export const metadata: Metadata = {
    title: "Página no encontrada · Papertory",
};

// Cualquier ruta que no exista en la aplicación
const NoEncontrada = () => (
    <main className="no-encontrada">
        <div className="no-encontrada-tarjeta">
            <GatoHttp estado={404} ancho={375}/>
            <h1>Página no encontrada</h1>
            <p className="texto-suave">La dirección no corresponde a ninguna pantalla de Papertory.</p>
            <Link href="/" className="boton">Volver al inicio</Link>
        </div>
    </main>
);

export default NoEncontrada;

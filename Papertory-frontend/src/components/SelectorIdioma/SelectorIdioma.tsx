'use client';

import { useIdioma } from "@/context/IdiomaContext";
import { esIdioma, IDIOMAS } from "@/i18n";
import "./SelectorIdioma.css";

// Desplegable para cambiar el idioma de la interfaz (en el menú y en el login)
export const SelectorIdioma = () => {
    const { idioma, cambiarIdioma, t } = useIdioma();

    return (
        <label className="selector-idioma">
            <span>{t.idioma.etiqueta}</span>
            <select value={idioma} onChange={(e) => {
                if (esIdioma(e.target.value)) cambiarIdioma(e.target.value);
            }}>
                {Object.entries(IDIOMAS).map(([clave, { nombre }]) => (
                    // lang: el lector de pantalla pronuncia cada nombre en su idioma
                    <option key={clave} value={clave} lang={clave}>{nombre}</option>
                ))}
            </select>
        </label>
    );
};

'use client';

import { createContext, ReactNode, useContext, useEffect, useState } from "react";
import { Idioma, IDIOMA_POR_DEFECTO, IDIOMAS, Textos } from "@/i18n";
import { guardarIdioma, leerIdioma } from "@/lib/idioma";

type IdiomaContextType = {
    idioma: Idioma;
    cambiarIdioma: (idioma: Idioma) => void;
    // Textos de la interfaz en el idioma actual: t.menu.inicio, t.proveedores.creado(nombre)...
    t: Textos;
    // 1234.5 -> "1.234,5" / "1,234.5" según el idioma; "—" si no hay valor
    formatearNumero: (valor: number | null | undefined) => string;
};

const IdiomaContext = createContext<IdiomaContextType | null>(null);

export const IdiomaProvider = ({ children }: { children: ReactNode }) => {
    const [idioma, setIdioma] = useState<Idioma>(IDIOMA_POR_DEFECTO);

    // localStorage y navigator solo existen en el navegador: se leen después de montar
    useEffect(() => {
        setIdioma(leerIdioma());
    }, []);

    // Para los lectores de pantalla y la división de palabras del navegador
    useEffect(() => {
        document.documentElement.lang = idioma;
    }, [idioma]);

    const cambiarIdioma = (nuevo: Idioma) => {
        guardarIdioma(nuevo);
        setIdioma(nuevo);
    };

    const { locale, textos } = IDIOMAS[idioma];

    return (
        <IdiomaContext.Provider value={{
            idioma,
            cambiarIdioma,
            t: textos,
            formatearNumero: (valor) => (valor == null ? "—" : valor.toLocaleString(locale)),
        }}>
            {children}
        </IdiomaContext.Provider>
    );
};

export const useIdioma = () => {
    const context = useContext(IdiomaContext);
    if (!context) {
        throw new Error("useIdioma debe usarse dentro de IdiomaProvider");
    }
    return context;
};

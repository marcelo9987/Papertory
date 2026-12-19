'use client';

import { useEffect } from "react";
import { useAuth } from "@/context/AuthContext";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";
import { PaginaError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const NuevoProducto = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();

    useEffect(() => {
        document.title = `${t.productos.nuevo} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return <PaginaError estado={403} mensaje={t.productos.soloAdminCrear}/>;
    }

    return (
        <>
            <header className="cabecera-pagina">
                <h1>{t.productos.nuevo}</h1>
            </header>
            <ProductoForm/>
        </>
    );
};

export default NuevoProducto;

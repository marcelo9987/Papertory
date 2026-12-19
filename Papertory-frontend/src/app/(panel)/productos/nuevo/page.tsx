'use client';

import { useEffect } from "react";
import { useAuth } from "@/context/AuthContext";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";
import { MensajeConGato } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const NuevoProducto = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();

    useEffect(() => {
        document.title = `${t.productos.nuevo} · Papertory`;
    }, [t]);

    return (
        <>
            <header className="cabecera-pagina">
                <h1>{t.productos.nuevo}</h1>
            </header>
            {esAdmin
                ? <ProductoForm/>
                : <MensajeConGato estado={403} mensaje={t.productos.soloAdminCrear}/>}
        </>
    );
};

export default NuevoProducto;

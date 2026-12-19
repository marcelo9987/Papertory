'use client';

import { useEffect } from "react";
import { useAuth } from "@/context/AuthContext";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";
import { MensajeConGato } from "@/components/MensajeError/MensajeError";

const NuevoProducto = () => {
    const { esAdmin } = useAuth();

    useEffect(() => {
        document.title = "Nuevo producto · Papertory";
    }, []);

    return (
        <>
            <header className="cabecera-pagina">
                <h1>Nuevo producto</h1>
            </header>
            {esAdmin
                ? <ProductoForm/>
                : <MensajeConGato estado={403} mensaje="Solo un administrador puede crear productos."/>}
        </>
    );
};

export default NuevoProducto;

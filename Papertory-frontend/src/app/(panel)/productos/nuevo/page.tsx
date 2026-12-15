'use client';

import { useEffect } from "react";
import { useAuth } from "@/context/AuthContext";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";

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
                : <div className="mensaje mensaje-error">Solo un administrador puede crear productos.</div>}
        </>
    );
};

export default NuevoProducto;

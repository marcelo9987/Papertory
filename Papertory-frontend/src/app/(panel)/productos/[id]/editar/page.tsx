'use client';

import { useEffect } from "react";
import { useParams } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { getProducto } from "@/lib/api/productos";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";

const EditarProducto = () => {
    const { id } = useParams<{ id: string }>();
    const { esAdmin } = useAuth();
    const { datos: producto, cargando, error } = useCarga(() => getProducto(Number(id)), [id]);

    useEffect(() => {
        document.title = "Editar producto · Papertory";
    }, []);

    if (!esAdmin) {
        return <div className="mensaje mensaje-error">Solo un administrador puede editar productos.</div>;
    }

    return (
        <>
            <header className="cabecera-pagina">
                <h1>Editar producto</h1>
            </header>
            <Estado cargando={cargando} error={error}/>
            {producto && <ProductoForm producto={producto}/>}
        </>
    );
};

export default EditarProducto;

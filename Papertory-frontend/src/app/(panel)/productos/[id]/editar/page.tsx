'use client';

import { useEffect } from "react";
import { useParams } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { getProducto } from "@/lib/api/productos";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { ProductoForm } from "@/components/ProductoForm/ProductoForm";
import { PaginaError, PaginaErrorApi } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const EditarProducto = () => {
    const { id } = useParams<{ id: string }>();
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const { datos: producto, cargando, error } = useCarga(() => getProducto(Number(id)), [id]);

    useEffect(() => {
        document.title = `${t.productos.tituloEditar} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return <PaginaError estado={403} mensaje={t.productos.soloAdminEditar}/>;
    }

    // Si el producto no existe, la página entera es el error (sin la cabecera "Editar producto")
    if (error) return <PaginaErrorApi error={error}/>;

    return (
        <>
            <header className="cabecera-pagina">
                <h1>{t.productos.tituloEditar}</h1>
            </header>
            <Estado cargando={cargando} error={null}/>
            {producto && <ProductoForm producto={producto}/>}
        </>
    );
};

export default EditarProducto;

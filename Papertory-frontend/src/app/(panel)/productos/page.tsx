'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";
import { FiltroProductos, getProductos } from "@/lib/api/productos";
import { useCarga } from "@/lib/useCarga";
import { NOMBRE_TIPO_PRODUCTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";

// El backend solo acepta un filtro a la vez, por eso es un único desplegable
const FILTROS: Record<string, { texto: string, filtro: FiltroProductos }> = {
    todos: { texto: "Todos", filtro: {} },
    activos: { texto: "Solo activos", filtro: { soloActivos: true } },
    material: { texto: "Material promocional", filtro: { tipo: "MATERIAL_PROMOCIONAL" } },
    merchandising: { texto: "Merchandising", filtro: { tipo: "MERCHANDISING" } },
};

const Productos = () => {
    const { esAdmin } = useAuth();
    const [filtro, setFiltro] = useState<string>("todos");
    const [busqueda, setBusqueda] = useState<string>("");
    const { datos: productos, cargando, error } =
        useCarga(() => getProductos(FILTROS[filtro].filtro), [filtro]);

    useEffect(() => {
        document.title = "Productos · Papertory";
    }, []);

    const texto = busqueda.trim().toLowerCase();
    const visibles = (productos ?? []).filter((producto) =>
        producto.nombre.toLowerCase().includes(texto) || producto.codigo.toLowerCase().includes(texto));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Productos</h1>
                    <p>Catálogo de material promocional y merchandising</p>
                </div>
                {esAdmin && <Link href="/productos/nuevo" className="boton">Nuevo producto</Link>}
            </header>

            <div className="filtros">
                <label>
                    Mostrar
                    <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
                        {Object.entries(FILTROS).map(([clave, opcion]) => (
                            <option key={clave} value={clave}>{opcion.texto}</option>
                        ))}
                    </select>
                </label>
                <label>
                    Buscar
                    <input placeholder="Nombre o código" value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {productos &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">No hay productos que mostrar.</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Código</th>
                                <th>Nombre</th>
                                <th>Tipo</th>
                                <th>Estado</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((producto) => (
                                <tr key={producto.idProducto}>
                                    <td>{producto.codigo}</td>
                                    <td>
                                        <Link href={`/productos/${producto.idProducto}`}>{producto.nombre}</Link>
                                    </td>
                                    <td>{NOMBRE_TIPO_PRODUCTO[producto.tipoProducto]}</td>
                                    <td>
                                        {producto.activo
                                            ? <span className="insignia insignia-exito">Activo</span>
                                            : <span className="insignia insignia-neutra">Inactivo</span>}
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    }
                </div>
            }
        </>
    );
};

export default Productos;

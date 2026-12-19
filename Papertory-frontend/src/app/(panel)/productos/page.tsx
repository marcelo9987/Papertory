'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";
import { FiltroProductos, getProductos } from "@/lib/api/productos";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { useIdioma } from "@/context/IdiomaContext";

// El backend solo acepta un filtro a la vez, por eso es un único desplegable
const FILTROS: Record<string, FiltroProductos> = {
    todos: {},
    activos: { soloActivos: true },
    material: { tipo: "MATERIAL_PROMOCIONAL" },
    merchandising: { tipo: "MERCHANDISING" },
};

const Productos = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const [filtro, setFiltro] = useState<string>("todos");
    const [busqueda, setBusqueda] = useState<string>("");
    const { datos: productos, cargando, error } =
        useCarga(() => getProductos(FILTROS[filtro]), [filtro]);

    useEffect(() => {
        document.title = `${t.productos.titulo} · Papertory`;
    }, [t]);

    const textoFiltro: Record<string, string> = {
        todos: t.comun.todos,
        activos: t.productos.soloActivos,
        material: t.enums.tipoProducto.MATERIAL_PROMOCIONAL,
        merchandising: t.enums.tipoProducto.MERCHANDISING,
    };

    const texto = busqueda.trim().toLowerCase();
    const visibles = (productos ?? []).filter((producto) =>
        producto.nombre.toLowerCase().includes(texto) || producto.codigo.toLowerCase().includes(texto));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.productos.titulo}</h1>
                    <p>{t.productos.subtitulo}</p>
                </div>
                {esAdmin && <Link href="/productos/nuevo" className="boton">{t.productos.nuevo}</Link>}
            </header>

            <div className="filtros">
                <label>
                    {t.comun.mostrar}
                    <select value={filtro} onChange={(e) => setFiltro(e.target.value)}>
                        {Object.keys(FILTROS).map((clave) => (
                            <option key={clave} value={clave}>{textoFiltro[clave]}</option>
                        ))}
                    </select>
                </label>
                <label>
                    {t.comun.buscar}
                    <input placeholder={t.productos.buscarPlaceholder} value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {productos &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">{t.productos.vacio}</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.codigo}</th>
                                <th>{t.comun.nombre}</th>
                                <th>{t.comun.tipo}</th>
                                <th>{t.comun.estado}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((producto) => (
                                <tr key={producto.idProducto}>
                                    <td>{producto.codigo}</td>
                                    <td>
                                        <Link href={`/productos/${producto.idProducto}`}>{producto.nombre}</Link>
                                    </td>
                                    <td>{t.enums.tipoProducto[producto.tipoProducto]}</td>
                                    <td>
                                        {producto.activo
                                            ? <span className="insignia insignia-exito">{t.comun.activo}</span>
                                            : <span className="insignia insignia-neutra">{t.comun.inactivo}</span>}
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

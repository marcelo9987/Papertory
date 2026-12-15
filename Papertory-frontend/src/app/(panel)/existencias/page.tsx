'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { getExistencias } from "@/lib/api/existencias";
import { getLocalizaciones } from "@/lib/api/catalogos";
import { getProductos } from "@/lib/api/productos";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, formatearNumero } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";

const Existencias = () => {
    // El backend solo acepta un filtro a la vez: elegir uno vacía el otro
    const [idProducto, setIdProducto] = useState<string>("");
    const [idLocalizacion, setIdLocalizacion] = useState<string>("");
    const [soloConSaldo, setSoloConSaldo] = useState<boolean>(true);

    const { datos: existencias, cargando, error } = useCarga(() => getExistencias({
        idProducto: idProducto ? Number(idProducto) : undefined,
        idLocalizacion: idLocalizacion ? Number(idLocalizacion) : undefined,
    }), [idProducto, idLocalizacion]);
    const { datos: productos } = useCarga(() => getProductos());
    const { datos: localizaciones } = useCarga(() => getLocalizaciones());

    useEffect(() => {
        document.title = "Existencias · Papertory";
    }, []);

    const visibles = (existencias ?? []).filter((e) => !soloConSaldo || e.cantidadActual > 0);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Existencias</h1>
                    <p>Lotes recibidos de cada producto y su saldo actual</p>
                </div>
                <Link href="/existencias/nueva" className="boton">Recepción de mercancía</Link>
            </header>

            <div className="filtros">
                <label>
                    Producto
                    <select value={idProducto} onChange={(e) => {
                        setIdProducto(e.target.value);
                        setIdLocalizacion("");
                    }}>
                        <option value="">Todos</option>
                        {productos?.map((p) => (
                            <option key={p.idProducto} value={p.idProducto}>{p.codigo} · {p.nombre}</option>
                        ))}
                    </select>
                </label>
                <label>
                    Localización
                    <select value={idLocalizacion} onChange={(e) => {
                        setIdLocalizacion(e.target.value);
                        setIdProducto("");
                    }}>
                        <option value="">Todas</option>
                        {localizaciones?.map((l) => (
                            <option key={l.idLocalizacion} value={l.idLocalizacion}>{l.nombre}</option>
                        ))}
                    </select>
                </label>
                <label className="filtro-casilla">
                    <span>
                        <input type="checkbox" checked={soloConSaldo}
                               onChange={(e) => setSoloConSaldo(e.target.checked)}/>
                        {" "}Solo con saldo
                    </span>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {existencias &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">No hay existencias que mostrar.</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Lote</th>
                                <th>Producto</th>
                                <th>Localización</th>
                                <th>Proveedor</th>
                                <th>Entrada</th>
                                <th>Apertura</th>
                                <th className="numero">Inicial</th>
                                <th className="numero">Actual</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((e) => (
                                <tr key={e.idExistencia}>
                                    <td><Link href={`/existencias/${e.idExistencia}`}>#{e.idExistencia}</Link></td>
                                    <td>{e.codigoProducto} · {e.nombreProducto}</td>
                                    <td>{e.nombreLocalizacion}</td>
                                    <td>{e.nombreProveedor}</td>
                                    <td>{formatearFecha(e.fechaEntrada)}</td>
                                    <td>{formatearFecha(e.fechaApertura)}</td>
                                    <td className="numero">{formatearNumero(e.cantidadInicial)}</td>
                                    <td className="numero"><strong>{formatearNumero(e.cantidadActual)}</strong></td>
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

export default Existencias;

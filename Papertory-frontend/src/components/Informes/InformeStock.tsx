'use client';

import { useState } from "react";
import Link from "next/link";
import { getInformeStock } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { formatearNumero, NOMBRE_TIPO_PRODUCTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TipoProducto } from "@/types";

export const InformeStock = () => {
    const [tipo, setTipo] = useState<string>("");
    const [soloActivos, setSoloActivos] = useState<boolean>(true);
    const { datos, cargando, error } = useCarga(() => getInformeStock({
        tipo: tipo ? tipo as TipoProducto : undefined,
        soloActivos,
    }), [tipo, soloActivos]);

    return (
        <>
            <div className="filtros">
                <label>
                    Tipo
                    <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
                        <option value="">Todos</option>
                        {Object.entries(NOMBRE_TIPO_PRODUCTO).map(([valor, nombre]) => (
                            <option key={valor} value={valor}>{nombre}</option>
                        ))}
                    </select>
                </label>
                <label className="filtro-casilla">
                    <span>
                        <input type="checkbox" checked={soloActivos}
                               onChange={(e) => setSoloActivos(e.target.checked)}/>
                        {" "}Solo activos
                    </span>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {datos &&
                <div className="tarjeta contenedor-tabla">
                    {datos.length === 0
                        ? <p className="texto-suave">No hay productos.</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Producto</th>
                                <th>Tipo</th>
                                <th>Dónde está</th>
                                <th className="numero">Lotes con saldo</th>
                                <th className="numero">Stock</th>
                            </tr>
                            </thead>
                            <tbody>
                            {datos.map((p) => (
                                <tr key={p.idProducto}>
                                    <td><Link href={`/productos/${p.idProducto}`}>{p.codigo}</Link> · {p.nombre}</td>
                                    <td>{NOMBRE_TIPO_PRODUCTO[p.tipoProducto]}</td>
                                    <td className="texto-suave">
                                        {p.localizaciones.length === 0
                                            ? "—"
                                            : p.localizaciones
                                                .map((l) => `${l.nombreLocalizacion}: ${formatearNumero(l.cantidad)}`)
                                                .join(" · ")}
                                    </td>
                                    <td className="numero">{formatearNumero(p.existenciasConSaldo)}</td>
                                    <td className="numero"><strong>{formatearNumero(p.stockTotal)}</strong></td>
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

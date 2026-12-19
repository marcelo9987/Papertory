'use client';

import { useState } from "react";
import Link from "next/link";
import { getInformeStock } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { TipoProducto } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

export const InformeStock = () => {
    const { t, formatearNumero } = useIdioma();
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
                    {t.comun.tipo}
                    <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
                        <option value="">{t.comun.todos}</option>
                        {Object.entries(t.enums.tipoProducto).map(([valor, nombre]) => (
                            <option key={valor} value={valor}>{nombre}</option>
                        ))}
                    </select>
                </label>
                <label className="filtro-casilla">
                    <span>
                        <input type="checkbox" checked={soloActivos}
                               onChange={(e) => setSoloActivos(e.target.checked)}/>
                        {" "}{t.informes.soloActivos}
                    </span>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {datos &&
                <div className="tarjeta contenedor-tabla">
                    {datos.length === 0
                        ? <p className="texto-suave">{t.informes.noProductos}</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.producto}</th>
                                <th>{t.comun.tipo}</th>
                                <th>{t.informes.dondeEsta}</th>
                                <th className="numero">{t.informes.lotesConSaldo}</th>
                                <th className="numero">{t.comun.stock}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {datos.map((p) => (
                                <tr key={p.idProducto}>
                                    <td><Link href={`/productos/${p.idProducto}`}>{p.codigo}</Link> · {p.nombre}</td>
                                    <td>{t.enums.tipoProducto[p.tipoProducto]}</td>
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

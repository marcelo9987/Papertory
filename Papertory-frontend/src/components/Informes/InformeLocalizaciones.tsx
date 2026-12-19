'use client';

import Link from "next/link";
import { getInformeLocalizaciones } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { useIdioma } from "@/context/IdiomaContext";

export const InformeLocalizaciones = () => {
    const { t, formatearNumero } = useIdioma();
    const { datos, cargando, error } = useCarga(() => getInformeLocalizaciones());

    return (
        <>
            <Estado cargando={cargando} error={error}/>
            {datos?.length === 0 && <p className="texto-suave">{t.informes.noLocalizaciones}</p>}
            {datos?.map((l) => (
                <section key={l.idLocalizacion} className="tarjeta">
                    <div className="cabecera-pagina">
                        <div>
                            <h2>{l.nombre}</h2>
                            <p>{l.descripcion}</p>
                        </div>
                        <span className="insignia">{t.comun.uds(l.totalUnidades)}</span>
                    </div>
                    {l.productos.length === 0
                        ? <p className="texto-suave">{t.informes.vacia}</p>
                        : <div className="contenedor-tabla">
                            <table className="tabla">
                                <thead>
                                <tr>
                                    <th>{t.comun.producto}</th>
                                    <th className="numero">{t.informes.lotes}</th>
                                    <th className="numero">{t.comun.cantidad}</th>
                                </tr>
                                </thead>
                                <tbody>
                                {l.productos.map((p) => (
                                    <tr key={p.idProducto}>
                                        <td><Link href={`/productos/${p.idProducto}`}>{p.codigo}</Link> · {p.nombre}</td>
                                        <td className="numero">{formatearNumero(p.existencias)}</td>
                                        <td className="numero"><strong>{formatearNumero(p.cantidad)}</strong></td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    }
                </section>
            ))}
        </>
    );
};

'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";
import { getInformeStock } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { useIdioma } from "@/context/IdiomaContext";

const Inicio = () => {
    const { sesion } = useAuth();
    const { t, formatearNumero } = useIdioma();
    const [umbral, setUmbral] = useState<number>(10);
    const { datos: stock, cargando, error } = useCarga(() => getInformeStock({ soloActivos: true }));

    useEffect(() => {
        document.title = `${t.inicio.titulo} · Papertory`;
    }, [t]);

    // El informe /stock-bajo existe en el backend, pero con /stock ya tenemos todo lo necesario
    const stockBajo = (stock ?? [])
        .filter((producto) => producto.stockTotal <= umbral)
        .sort((a, b) => a.stockTotal - b.stockTotal);
    const unidadesTotales = (stock ?? []).reduce((suma, producto) => suma + producto.stockTotal, 0);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.inicio.saludo(sesion?.nombre ?? "")}</h1>
                    <p>{t.inicio.subtitulo}</p>
                </div>
                <div className="acciones">
                    <Link href="/movimientos/nuevo" className="boton">{t.movimientos.registrar}</Link>
                    <Link href="/existencias/nueva" className="boton-secundario">{t.recepcion.titulo}</Link>
                </div>
            </header>

            <Estado cargando={cargando} error={error}/>

            {stock &&
                <>
                    <div className="rejilla-tarjetas">
                        <div className="dato">
                            <span>{t.inicio.productosActivos}</span>
                            <strong>{formatearNumero(stock.length)}</strong>
                        </div>
                        <div className="dato">
                            <span>{t.inicio.unidadesEnStock}</span>
                            <strong>{formatearNumero(unidadesTotales)}</strong>
                        </div>
                        <div className="dato">
                            <span>{t.inicio.conStockBajo(umbral)}</span>
                            <strong>{formatearNumero(stockBajo.length)}</strong>
                        </div>
                    </div>

                    <section className="tarjeta">
                        <div className="cabecera-pagina">
                            <h2>{t.inicio.stockBajo}</h2>
                            <div className="filtros">
                                <label>
                                    {t.inicio.umbral}
                                    <input type="number" min={0} value={umbral}
                                           onChange={(e) => setUmbral(Number(e.target.value))}/>
                                </label>
                            </div>
                        </div>

                        {stockBajo.length === 0
                            ? <p className="texto-suave">{t.inicio.ningunoBajo(umbral)}</p>
                            : <div className="contenedor-tabla">
                                <table className="tabla">
                                    <thead>
                                    <tr>
                                        <th>{t.comun.codigo}</th>
                                        <th>{t.comun.producto}</th>
                                        <th className="numero">{t.comun.stock}</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {stockBajo.map((producto) => (
                                        <tr key={producto.idProducto}>
                                            <td>{producto.codigo}</td>
                                            <td>
                                                <Link href={`/productos/${producto.idProducto}`}>{producto.nombre}</Link>
                                            </td>
                                            <td className="numero">
                                                <span className={producto.stockTotal === 0 ? "insignia insignia-peligro" : "insignia insignia-aviso"}>
                                                    {formatearNumero(producto.stockTotal)}
                                                </span>
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        }
                    </section>
                </>
            }
        </>
    );
};

export default Inicio;

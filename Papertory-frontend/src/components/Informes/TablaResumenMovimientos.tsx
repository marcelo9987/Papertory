import Link from "next/link";
import { formatearNumero } from "@/lib/formato";
import { MovimientosProducto, ResumenMovimientos } from "@/types";

type Props = {
    productos: MovimientosProducto[];
    totales: ResumenMovimientos;
    consumoTotal: number;
};

// Unidades por tipo de movimiento y producto; la usan los informes de período y de eventos
export const TablaResumenMovimientos = ({ productos, totales, consumoTotal }: Props) => {
    if (productos.length === 0) {
        return <p className="texto-suave">No hay movimientos en este período.</p>;
    }

    return (
        <div className="contenedor-tabla">
            <table className="tabla">
                <thead>
                <tr>
                    <th>Producto</th>
                    <th className="numero">Salidas</th>
                    <th className="numero">Devoluciones</th>
                    <th className="numero">Pérdidas</th>
                    <th className="numero">Aj. entrada</th>
                    <th className="numero">Aj. salida</th>
                    <th className="numero">Consumo neto</th>
                </tr>
                </thead>
                <tbody>
                {productos.map((p) => (
                    <tr key={p.idProducto}>
                        <td><Link href={`/productos/${p.idProducto}`}>{p.codigo}</Link> · {p.nombre}</td>
                        <td className="numero">{formatearNumero(p.movimientos.salidas)}</td>
                        <td className="numero">{formatearNumero(p.movimientos.devoluciones)}</td>
                        <td className="numero">{formatearNumero(p.movimientos.perdidas)}</td>
                        <td className="numero">{formatearNumero(p.movimientos.ajustesEntrada)}</td>
                        <td className="numero">{formatearNumero(p.movimientos.ajustesSalida)}</td>
                        <td className="numero"><strong>{formatearNumero(p.consumoNeto)}</strong></td>
                    </tr>
                ))}
                </tbody>
                <tfoot>
                <tr>
                    <th>Total</th>
                    <th className="numero">{formatearNumero(totales.salidas)}</th>
                    <th className="numero">{formatearNumero(totales.devoluciones)}</th>
                    <th className="numero">{formatearNumero(totales.perdidas)}</th>
                    <th className="numero">{formatearNumero(totales.ajustesEntrada)}</th>
                    <th className="numero">{formatearNumero(totales.ajustesSalida)}</th>
                    <th className="numero">{formatearNumero(consumoTotal)}</th>
                </tr>
                </tfoot>
            </table>
        </div>
    );
};

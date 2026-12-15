import Link from "next/link";
import { esIncremento, formatearFecha, formatearNumero, NOMBRE_TIPO_MOVIMIENTO } from "@/lib/formato";
import { Movimiento } from "@/types";

type Props = {
    movimientos: Movimiento[];
};

// Tabla de movimientos reutilizada en el listado general y en el detalle de una existencia
export const TablaMovimientos = ({ movimientos }: Props) => {
    if (movimientos.length === 0) {
        return <p className="texto-suave">No hay movimientos que mostrar.</p>;
    }

    return (
        <div className="contenedor-tabla">
            <table className="tabla">
                <thead>
                <tr>
                    <th>Fecha</th>
                    <th>Tipo</th>
                    <th>Producto</th>
                    <th>Lote</th>
                    <th>Evento</th>
                    <th>Usuario</th>
                    <th className="numero">Cantidad</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                {movimientos.map((m) => (
                    <tr key={m.idMovimiento}>
                        <td>{formatearFecha(m.fecha)}</td>
                        <td>
                            <span className={esIncremento(m.tipo) ? "insignia insignia-exito" : "insignia insignia-aviso"}>
                                {NOMBRE_TIPO_MOVIMIENTO[m.tipo]}
                            </span>
                        </td>
                        <td><Link href={`/productos/${m.idProducto}`}>{m.codigoProducto}</Link></td>
                        <td><Link href={`/existencias/${m.idExistencia}`}>#{m.idExistencia}</Link></td>
                        <td>{m.nombreEvento ?? "—"}</td>
                        <td>{m.nombreUsuario}</td>
                        <td className="numero">
                            <strong>{esIncremento(m.tipo) ? "+" : "−"}{formatearNumero(m.cantidad)}</strong>
                        </td>
                        <td>
                            <Link href={`/movimientos/${m.idMovimiento}`}>Corregir</Link>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

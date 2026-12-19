import Link from "next/link";
import { esIncremento, formatearFecha } from "@/lib/formato";
import { Movimiento } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    movimientos: Movimiento[];
};

// Tabla de movimientos reutilizada en el listado general y en el detalle de una existencia
export const TablaMovimientos = ({ movimientos }: Props) => {
    const { t, formatearNumero } = useIdioma();

    if (movimientos.length === 0) {
        return <p className="texto-suave">{t.movimientos.vacio}</p>;
    }

    return (
        <div className="contenedor-tabla">
            <table className="tabla">
                <thead>
                <tr>
                    <th>{t.comun.fecha}</th>
                    <th>{t.comun.tipo}</th>
                    <th>{t.comun.producto}</th>
                    <th>{t.comun.lote}</th>
                    <th>{t.comun.evento}</th>
                    <th>{t.comun.usuario}</th>
                    <th className="numero">{t.comun.cantidad}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                {movimientos.map((m) => (
                    <tr key={m.idMovimiento}>
                        <td>{formatearFecha(m.fecha)}</td>
                        <td>
                            <span className={esIncremento(m.tipo) ? "insignia insignia-exito" : "insignia insignia-aviso"}>
                                {t.enums.tipoMovimiento[m.tipo]}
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
                            <Link href={`/movimientos/${m.idMovimiento}`}>{t.movimientos.corregir}</Link>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

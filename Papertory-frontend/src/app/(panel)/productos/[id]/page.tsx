'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { cambiarActivo, eliminarProducto, getExistenciasProducto, getProducto } from "@/lib/api/productos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const DetalleProducto = () => {
    const { id } = useParams<{ id: string }>();
    const router = useRouter();
    const { esAdmin } = useAuth();
    const { t, formatearNumero } = useIdioma();

    const producto = useCarga(() => getProducto(Number(id)), [id]);
    const existencias = useCarga(() => getExistenciasProducto(Number(id)), [id]);

    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    useEffect(() => {
        if (producto.datos) document.title = `${producto.datos.nombre} · Papertory`;
    }, [producto.datos]);

    const alternarActivo = async () => {
        if (!producto.datos) return;
        setOcupado(true);
        setErrorAccion(null);
        try {
            await cambiarActivo(producto.datos.idProducto, !producto.datos.activo);
            producto.recargar();
        } catch (err) {
            setErrorAccion(leerError(err));
        } finally {
            setOcupado(false);
        }
    };

    const eliminar = async () => {
        if (!producto.datos) return;
        if (!confirm(t.productos.confirmarEliminar(producto.datos.nombre))) return;
        setOcupado(true);
        setErrorAccion(null);
        try {
            await eliminarProducto(producto.datos.idProducto);
            router.push("/productos");
        } catch (err) {
            // 409 si tiene existencias: en ese caso hay que desactivarlo
            setErrorAccion(leerError(err));
            setOcupado(false);
        }
    };

    const p = producto.datos;
    const stockTotal = (existencias.datos ?? []).reduce((suma, e) => suma + e.cantidadActual, 0);

    return (
        <>
            <Estado cargando={producto.cargando} error={producto.error} pantallaCompleta/>

            {p &&
                <>
                    <header className="cabecera-pagina">
                        <div>
                            <h1>{p.nombre}</h1>
                            <p>
                                {p.codigo} · {t.enums.tipoProducto[p.tipoProducto]} ·{" "}
                                {p.activo
                                    ? <span className="insignia insignia-exito">{t.comun.activo}</span>
                                    : <span className="insignia insignia-neutra">{t.comun.inactivo}</span>}
                            </p>
                        </div>
                        {esAdmin &&
                            <div className="acciones">
                                <Link href={`/productos/${p.idProducto}/editar`} className="boton-secundario">{t.comun.editar}</Link>
                                <button className="boton-secundario" onClick={alternarActivo} disabled={ocupado}>
                                    {p.activo ? t.productos.desactivar : t.productos.activar}
                                </button>
                                <button className="boton-peligro" onClick={eliminar} disabled={ocupado}>{t.comun.eliminar}</button>
                            </div>
                        }
                    </header>

                    <MensajeError error={errorAccion}/>

                    <section className="tarjeta">
                        <h2>{t.productos.datos}</h2>
                        <dl className="ficha">
                            <div className="campo-ancho">
                                <dt>{t.comun.descripcion}</dt>
                                <dd>{p.descripcion}</dd>
                            </div>
                            {p.tipoProducto === "MATERIAL_PROMOCIONAL"
                                ? <>
                                    <div><dt>{t.productos.tipoMaterial}</dt><dd>{p.tipoMaterial}</dd></div>
                                    <div><dt>{t.productos.medidas}</dt><dd>{formatearNumero(p.ancho)} × {formatearNumero(p.alto)} mm</dd></div>
                                </>
                                : <>
                                    <div><dt>{t.productos.talla}</dt><dd>{p.talla ?? "—"}</dd></div>
                                    <div><dt>{t.productos.color}</dt><dd>{p.color ? t.enums.color[p.color] : "—"}</dd></div>
                                    <div><dt>{t.productos.precio}</dt><dd>{formatearNumero(p.precio)} €</dd></div>
                                    <div><dt>{t.productos.iva}</dt><dd>{formatearNumero(p.iva)} %</dd></div>
                                </>
                            }
                            <div><dt>{t.productos.stockTotal}</dt><dd>{t.comun.uds(stockTotal)}</dd></div>
                        </dl>
                    </section>

                    <section className="tarjeta">
                        <div className="cabecera-pagina">
                            <h2>{t.productos.existencias}</h2>
                            <Link href={`/existencias/nueva?idProducto=${p.idProducto}`} className="boton boton-pequeno">
                                {t.productos.registrarRecepcion}
                            </Link>
                        </div>
                        <Estado cargando={existencias.cargando} error={existencias.error}/>
                        {existencias.datos && (existencias.datos.length === 0
                            ? <p className="texto-suave">{t.productos.sinExistencias}</p>
                            : <div className="contenedor-tabla">
                                <table className="tabla">
                                    <thead>
                                    <tr>
                                        <th>{t.comun.lote}</th>
                                        <th>{t.comun.localizacion}</th>
                                        <th>{t.comun.proveedor}</th>
                                        <th>{t.existencias.entrada}</th>
                                        <th className="numero">{t.existencias.inicial}</th>
                                        <th className="numero">{t.existencias.actual}</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {existencias.datos.map((e) => (
                                        <tr key={e.idExistencia}>
                                            <td><Link href={`/existencias/${e.idExistencia}`}>#{e.idExistencia}</Link></td>
                                            <td>{e.nombreLocalizacion}</td>
                                            <td>{e.nombreProveedor}</td>
                                            <td>{formatearFecha(e.fechaEntrada)}</td>
                                            <td className="numero">{formatearNumero(e.cantidadInicial)}</td>
                                            <td className="numero"><strong>{formatearNumero(e.cantidadActual)}</strong></td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </section>
                </>
            }
        </>
    );
};

export default DetalleProducto;

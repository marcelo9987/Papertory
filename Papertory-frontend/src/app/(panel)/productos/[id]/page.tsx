'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { cambiarActivo, eliminarProducto, getExistenciasProducto, getProducto } from "@/lib/api/productos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, formatearNumero, NOMBRE_COLOR, NOMBRE_TIPO_PRODUCTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { MensajeError } from "@/components/MensajeError/MensajeError";

const DetalleProducto = () => {
    const { id } = useParams<{ id: string }>();
    const router = useRouter();
    const { esAdmin } = useAuth();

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
        if (!confirm(`¿Eliminar el producto "${producto.datos.nombre}"? Esta acción no se puede deshacer.`)) return;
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
            <Estado cargando={producto.cargando} error={producto.error}/>

            {p &&
                <>
                    <header className="cabecera-pagina">
                        <div>
                            <h1>{p.nombre}</h1>
                            <p>
                                {p.codigo} · {NOMBRE_TIPO_PRODUCTO[p.tipoProducto]} ·{" "}
                                {p.activo
                                    ? <span className="insignia insignia-exito">Activo</span>
                                    : <span className="insignia insignia-neutra">Inactivo</span>}
                            </p>
                        </div>
                        {esAdmin &&
                            <div className="acciones">
                                <Link href={`/productos/${p.idProducto}/editar`} className="boton-secundario">Editar</Link>
                                <button className="boton-secundario" onClick={alternarActivo} disabled={ocupado}>
                                    {p.activo ? "Desactivar" : "Activar"}
                                </button>
                                <button className="boton-peligro" onClick={eliminar} disabled={ocupado}>Eliminar</button>
                            </div>
                        }
                    </header>

                    <MensajeError error={errorAccion}/>

                    <section className="tarjeta">
                        <h2>Datos</h2>
                        <dl className="ficha">
                            <div className="campo-ancho">
                                <dt>Descripción</dt>
                                <dd>{p.descripcion}</dd>
                            </div>
                            {p.tipoProducto === "MATERIAL_PROMOCIONAL"
                                ? <>
                                    <div><dt>Tipo de material</dt><dd>{p.tipoMaterial}</dd></div>
                                    <div><dt>Medidas</dt><dd>{p.ancho} × {p.alto} mm</dd></div>
                                </>
                                : <>
                                    <div><dt>Talla</dt><dd>{p.talla ?? "—"}</dd></div>
                                    <div><dt>Color</dt><dd>{p.color ? NOMBRE_COLOR[p.color] : "—"}</dd></div>
                                    <div><dt>Precio</dt><dd>{p.precio} €</dd></div>
                                    <div><dt>IVA</dt><dd>{p.iva} %</dd></div>
                                </>
                            }
                            <div><dt>Stock total</dt><dd>{formatearNumero(stockTotal)} uds.</dd></div>
                        </dl>
                    </section>

                    <section className="tarjeta">
                        <div className="cabecera-pagina">
                            <h2>Existencias (lotes)</h2>
                            <Link href={`/existencias/nueva?idProducto=${p.idProducto}`} className="boton boton-pequeno">
                                Registrar recepción
                            </Link>
                        </div>
                        <Estado cargando={existencias.cargando} error={existencias.error}/>
                        {existencias.datos && (existencias.datos.length === 0
                            ? <p className="texto-suave">Este producto todavía no tiene existencias.</p>
                            : <div className="contenedor-tabla">
                                <table className="tabla">
                                    <thead>
                                    <tr>
                                        <th>Lote</th>
                                        <th>Localización</th>
                                        <th>Proveedor</th>
                                        <th>Entrada</th>
                                        <th className="numero">Inicial</th>
                                        <th className="numero">Actual</th>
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

'use client';

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { getExistencia, getMovimientosExistencia, registrarApertura } from "@/lib/api/existencias";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, hoy } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TablaMovimientos } from "@/components/TablaMovimientos/TablaMovimientos";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const DetalleExistencia = () => {
    const { id } = useParams<{ id: string }>();
    const { t, formatearNumero } = useIdioma();
    const existencia = useCarga(() => getExistencia(Number(id)), [id]);
    const movimientos = useCarga(() => getMovimientosExistencia(Number(id)), [id]);

    const [fechaApertura, setFechaApertura] = useState<string>(hoy());
    const [errorApertura, setErrorApertura] = useState<ErrorApi | null>(null);
    const [guardando, setGuardando] = useState<boolean>(false);

    useEffect(() => {
        document.title = `${t.existencias.tituloLote(Number(id))} · Papertory`;
    }, [id, t]);

    const guardarApertura = async (e: FormEvent) => {
        e.preventDefault();
        setGuardando(true);
        setErrorApertura(null);
        try {
            await registrarApertura(Number(id), fechaApertura);
            existencia.recargar();
        } catch (err) {
            setErrorApertura(leerError(err));
        } finally {
            setGuardando(false);
        }
    };

    const ex = existencia.datos;

    return (
        <>
            <Estado cargando={existencia.cargando} error={existencia.error} pantallaCompleta/>

            {ex &&
                <>
                    <header className="cabecera-pagina">
                        <div>
                            <h1>{t.existencias.tituloLote(ex.idExistencia)}</h1>
                            <p>
                                <Link href={`/productos/${ex.idProducto}`}>{ex.codigoProducto} · {ex.nombreProducto}</Link>
                                {" "}{t.existencias.enLocalizacion(ex.nombreLocalizacion)}
                            </p>
                        </div>
                        <Link href={`/movimientos/nuevo?idExistencia=${ex.idExistencia}`} className="boton">
                            {t.movimientos.registrar}
                        </Link>
                    </header>

                    <div className="rejilla-tarjetas">
                        <div className="dato">
                            <span>{t.existencias.cantidadActual}</span>
                            <strong>{formatearNumero(ex.cantidadActual)}</strong>
                        </div>
                        <div className="dato">
                            <span>{t.existencias.cantidadInicial}</span>
                            <strong>{formatearNumero(ex.cantidadInicial)}</strong>
                        </div>
                    </div>

                    <section className="tarjeta">
                        <h2>{t.existencias.datosLote}</h2>
                        <dl className="ficha">
                            <div><dt>{t.comun.proveedor}</dt><dd>{ex.nombreProveedor}</dd></div>
                            <div><dt>{t.comun.localizacion}</dt><dd>{ex.nombreLocalizacion}</dd></div>
                            <div><dt>{t.existencias.fechaEntrada}</dt><dd>{formatearFecha(ex.fechaEntrada)}</dd></div>
                            <div><dt>{t.existencias.fechaApertura}</dt><dd>{formatearFecha(ex.fechaApertura)}</dd></div>
                        </dl>

                        {/* La fecha de apertura solo se puede registrar una vez */}
                        {!ex.fechaApertura &&
                            <form className="filtros formulario-apertura" onSubmit={guardarApertura}>
                                <label>
                                    {t.existencias.registrarApertura}
                                    <input type="date" required min={ex.fechaEntrada} max={hoy()} value={fechaApertura}
                                           onChange={(e) => setFechaApertura(e.target.value)}/>
                                    {errorApertura?.campos.fechaApertura &&
                                        <small className="error-campo">{errorApertura.campos.fechaApertura}</small>}
                                </label>
                                <button className="boton-secundario" type="submit" disabled={guardando}>
                                    {guardando ? t.comun.guardando : t.existencias.guardarApertura}
                                </button>
                            </form>
                        }
                        <MensajeError error={errorApertura}/>
                    </section>

                    <section className="tarjeta">
                        <h2>{t.existencias.movimientosLote}</h2>
                        <Estado cargando={movimientos.cargando} error={movimientos.error}/>
                        {movimientos.datos && <TablaMovimientos movimientos={movimientos.datos}/>}
                    </section>
                </>
            }
        </>
    );
};

export default DetalleExistencia;

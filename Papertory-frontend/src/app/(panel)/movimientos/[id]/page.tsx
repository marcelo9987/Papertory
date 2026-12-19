'use client';

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { getMovimiento, registrarAjuste } from "@/lib/api/movimientos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { esIncremento, formatearFecha, hoy } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

type TipoAjuste = "AJUSTE_ENTRADA" | "AJUSTE_SALIDA";

const DetalleMovimiento = () => {
    const { id } = useParams<{ id: string }>();
    const router = useRouter();
    const { t } = useIdioma();
    const { datos: movimiento, cargando, error } = useCarga(() => getMovimiento(Number(id)), [id]);

    const [tipo, setTipo] = useState<TipoAjuste>("AJUSTE_ENTRADA");
    const [cantidad, setCantidad] = useState<string>("");
    const [fecha, setFecha] = useState<string>(hoy());
    const [enviando, setEnviando] = useState<boolean>(false);
    const [errorAjuste, setErrorAjuste] = useState<ErrorApi | null>(null);

    useEffect(() => {
        document.title = `${t.movimientos.tituloMovimiento(Number(id))} · Papertory`;
    }, [id, t]);

    const guardar = async (e: FormEvent) => {
        e.preventDefault();
        if (!movimiento) return;
        setEnviando(true);
        setErrorAjuste(null);
        try {
            // El ajuste hereda la existencia y el evento del movimiento original
            await registrarAjuste({
                idMovimientoOriginal: movimiento.idMovimiento,
                fecha: fecha || null,
                cantidad: Number(cantidad),
                tipo,
            });
            router.push(`/existencias/${movimiento.idExistencia}`);
        } catch (err) {
            setErrorAjuste(leerError(err));
            setEnviando(false);
        }
    };

    const m = movimiento;

    return (
        <>
            <Estado cargando={cargando} error={error} pantallaCompleta/>

            {m &&
                <>
                    <header className="cabecera-pagina">
                        <div>
                            <h1>{t.movimientos.tituloMovimiento(m.idMovimiento)}</h1>
                            <p>
                                <span className={esIncremento(m.tipo) ? "insignia insignia-exito" : "insignia insignia-aviso"}>
                                    {t.enums.tipoMovimiento[m.tipo]}
                                </span>
                                {" "}{t.movimientos.deUnidades(m.cantidad)}
                            </p>
                        </div>
                    </header>

                    <section className="tarjeta">
                        <dl className="ficha">
                            <div><dt>{t.comun.fecha}</dt><dd>{formatearFecha(m.fecha)}</dd></div>
                            <div><dt>{t.comun.producto}</dt><dd><Link href={`/productos/${m.idProducto}`}>{m.codigoProducto}</Link></dd></div>
                            <div><dt>{t.comun.lote}</dt><dd><Link href={`/existencias/${m.idExistencia}`}>#{m.idExistencia}</Link></dd></div>
                            <div><dt>{t.comun.evento}</dt><dd>{m.nombreEvento ?? "—"}</dd></div>
                            <div><dt>{t.movimientos.registradoPor}</dt><dd>{m.nombreUsuario}</dd></div>
                        </dl>
                    </section>

                    <form className="tarjeta" onSubmit={guardar}>
                        <h2>{t.movimientos.corregirTitulo}</h2>
                        <p className="texto-suave parrafo-ajuste">
                            {t.movimientos.corregirTexto}
                        </p>

                        <MensajeError error={errorAjuste}/>

                        <div className="formulario">
                            <div className="campo">
                                <label htmlFor="tipo">{t.movimientos.tipoAjuste}</label>
                                <select id="tipo" value={tipo} onChange={(e) => setTipo(e.target.value as TipoAjuste)}>
                                    <option value="AJUSTE_ENTRADA">{t.enums.tipoMovimiento.AJUSTE_ENTRADA} ({t.movimientos.suma})</option>
                                    <option value="AJUSTE_SALIDA">{t.enums.tipoMovimiento.AJUSTE_SALIDA} ({t.movimientos.resta})</option>
                                </select>
                            </div>
                            <div className="campo">
                                <label htmlFor="cantidad">{t.comun.cantidad}</label>
                                <input id="cantidad" type="number" required min={1} step={1} value={cantidad}
                                       onChange={(e) => setCantidad(e.target.value)}/>
                                {errorAjuste?.campos.cantidad &&
                                    <small className="error-campo">{errorAjuste.campos.cantidad}</small>}
                            </div>
                            <div className="campo">
                                <label htmlFor="fecha">{t.comun.fecha}</label>
                                <input id="fecha" type="date" max={hoy()} value={fecha}
                                       onChange={(e) => setFecha(e.target.value)}/>
                                {errorAjuste?.campos.fecha &&
                                    <small className="error-campo">{errorAjuste.campos.fecha}</small>}
                            </div>
                            <div className="botones-formulario">
                                <button className="boton" type="submit" disabled={enviando}>
                                    {enviando ? t.comun.guardando : t.movimientos.registrarAjuste}
                                </button>
                            </div>
                        </div>
                    </form>
                </>
            }
        </>
    );
};

export default DetalleMovimiento;

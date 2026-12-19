'use client';

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { getMovimiento, registrarAjuste } from "@/lib/api/movimientos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { esIncremento, formatearFecha, formatearNumero, hoy, NOMBRE_TIPO_MOVIMIENTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { MensajeError } from "@/components/MensajeError/MensajeError";

type TipoAjuste = "AJUSTE_ENTRADA" | "AJUSTE_SALIDA";

const DetalleMovimiento = () => {
    const { id } = useParams<{ id: string }>();
    const router = useRouter();
    const { datos: movimiento, cargando, error } = useCarga(() => getMovimiento(Number(id)), [id]);

    const [tipo, setTipo] = useState<TipoAjuste>("AJUSTE_ENTRADA");
    const [cantidad, setCantidad] = useState<string>("");
    const [fecha, setFecha] = useState<string>(hoy());
    const [enviando, setEnviando] = useState<boolean>(false);
    const [errorAjuste, setErrorAjuste] = useState<ErrorApi | null>(null);

    useEffect(() => {
        document.title = `Movimiento #${id} · Papertory`;
    }, [id]);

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
            <Estado cargando={cargando} error={error}/>

            {m &&
                <>
                    <header className="cabecera-pagina">
                        <div>
                            <h1>Movimiento #{m.idMovimiento}</h1>
                            <p>
                                <span className={esIncremento(m.tipo) ? "insignia insignia-exito" : "insignia insignia-aviso"}>
                                    {NOMBRE_TIPO_MOVIMIENTO[m.tipo]}
                                </span>
                                {" "}de {formatearNumero(m.cantidad)} unidades
                            </p>
                        </div>
                    </header>

                    <section className="tarjeta">
                        <dl className="ficha">
                            <div><dt>Fecha</dt><dd>{formatearFecha(m.fecha)}</dd></div>
                            <div><dt>Producto</dt><dd><Link href={`/productos/${m.idProducto}`}>{m.codigoProducto}</Link></dd></div>
                            <div><dt>Lote</dt><dd><Link href={`/existencias/${m.idExistencia}`}>#{m.idExistencia}</Link></dd></div>
                            <div><dt>Evento</dt><dd>{m.nombreEvento ?? "—"}</dd></div>
                            <div><dt>Registrado por</dt><dd>{m.nombreUsuario}</dd></div>
                        </dl>
                    </section>

                    <form className="tarjeta" onSubmit={guardar}>
                        <h2>Corregir con un ajuste</h2>
                        <p className="texto-suave parrafo-ajuste">
                            Los movimientos no se pueden modificar. Para corregir este, registra un ajuste:
                            de entrada si se retiraron unidades de más, o de salida si se retiraron de menos.
                        </p>

                        <MensajeError error={errorAjuste}/>

                        <div className="formulario">
                            <div className="campo">
                                <label htmlFor="tipo">Tipo de ajuste</label>
                                <select id="tipo" value={tipo} onChange={(e) => setTipo(e.target.value as TipoAjuste)}>
                                    <option value="AJUSTE_ENTRADA">{NOMBRE_TIPO_MOVIMIENTO.AJUSTE_ENTRADA} (suma)</option>
                                    <option value="AJUSTE_SALIDA">{NOMBRE_TIPO_MOVIMIENTO.AJUSTE_SALIDA} (resta)</option>
                                </select>
                            </div>
                            <div className="campo">
                                <label htmlFor="cantidad">Cantidad</label>
                                <input id="cantidad" type="number" required min={1} step={1} value={cantidad}
                                       onChange={(e) => setCantidad(e.target.value)}/>
                                {errorAjuste?.campos.cantidad &&
                                    <small className="error-campo">{errorAjuste.campos.cantidad}</small>}
                            </div>
                            <div className="campo">
                                <label htmlFor="fecha">Fecha</label>
                                <input id="fecha" type="date" max={hoy()} value={fecha}
                                       onChange={(e) => setFecha(e.target.value)}/>
                                {errorAjuste?.campos.fecha &&
                                    <small className="error-campo">{errorAjuste.campos.fecha}</small>}
                            </div>
                            <div className="botones-formulario">
                                <button className="boton" type="submit" disabled={enviando}>
                                    {enviando ? "Guardando..." : "Registrar ajuste"}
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

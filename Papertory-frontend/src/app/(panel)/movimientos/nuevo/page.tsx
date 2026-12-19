'use client';

import { FormEvent, Suspense, useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { getExistencias } from "@/lib/api/existencias";
import { getEventos } from "@/lib/api/catalogos";
import { registrarMovimiento } from "@/lib/api/movimientos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, formatearNumero, hoy, NOMBRE_TIPO_MOVIMIENTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TipoMovimiento } from "@/types";
import { MensajeError } from "@/components/MensajeError/MensajeError";

// Los ajustes no se registran aquí: corrigen un movimiento concreto (ver /movimientos/[id])
const TIPOS: TipoMovimiento[] = ["SALIDA", "DEVOLUCION", "PERDIDA"];

const FormularioMovimiento = () => {
    const router = useRouter();
    // Desde el detalle de un lote se llega con ?idExistencia=N
    const parametros = useSearchParams();

    const existencias = useCarga(() => getExistencias());
    const eventos = useCarga(() => getEventos());

    const [idExistencia, setIdExistencia] = useState<string>(parametros.get("idExistencia") ?? "");
    const [tipo, setTipo] = useState<TipoMovimiento>("SALIDA");
    const [cantidad, setCantidad] = useState<string>("");
    const [idEvento, setIdEvento] = useState<string>("");
    const [fecha, setFecha] = useState<string>(hoy());

    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const seleccionada = existencias.datos?.find((e) => e.idExistencia === Number(idExistencia));
    const restaUnidades = tipo !== "DEVOLUCION";
    const superaSaldo = seleccionada !== undefined && restaUnidades && Number(cantidad) > seleccionada.cantidadActual;

    const guardar = async (e: FormEvent) => {
        e.preventDefault();
        setEnviando(true);
        setError(null);
        try {
            await registrarMovimiento({
                idExistencia: Number(idExistencia),
                idEvento: idEvento ? Number(idEvento) : null,
                fecha: fecha || null,
                cantidad: Number(cantidad),
                tipo,
            });
            router.push(`/existencias/${idExistencia}`);
        } catch (err) {
            // 409 si otro usuario ha retirado unidades a la vez y ya no hay saldo suficiente
            setError(leerError(err));
            setEnviando(false);
        }
    };

    const errorDe = (campo: string) =>
        error?.campos[campo] && <small className="error-campo">{error.campos[campo]}</small>;

    const cargando = existencias.cargando || eventos.cargando;
    const errorCarga = existencias.error ?? eventos.error;

    return (
        <>
            <Estado cargando={cargando} error={errorCarga}/>

            {!cargando && !errorCarga &&
                <form className="tarjeta" onSubmit={guardar}>
                    <MensajeError error={error}/>

                    <div className="formulario">
                        <div className="campo campo-ancho">
                            <label htmlFor="existencia">Lote</label>
                            <select id="existencia" required value={idExistencia}
                                    onChange={(e) => setIdExistencia(e.target.value)}>
                                <option value="">Selecciona un lote</option>
                                {existencias.datos?.map((ex) => (
                                    <option key={ex.idExistencia} value={ex.idExistencia}>
                                        #{ex.idExistencia} · {ex.codigoProducto} · {ex.nombreProducto} — {ex.nombreLocalizacion}
                                        {" "}({formatearNumero(ex.cantidadActual)} uds.)
                                    </option>
                                ))}
                            </select>
                            {seleccionada &&
                                <small>Saldo actual del lote: {formatearNumero(seleccionada.cantidadActual)} unidades</small>}
                            {errorDe("idExistencia")}
                        </div>
                        <div className="campo">
                            <label htmlFor="tipo">Tipo</label>
                            <select id="tipo" value={tipo} onChange={(e) => setTipo(e.target.value as TipoMovimiento)}>
                                {TIPOS.map((t) => (
                                    <option key={t} value={t}>{NOMBRE_TIPO_MOVIMIENTO[t]}</option>
                                ))}
                            </select>
                            {errorDe("tipo")}
                        </div>
                        <div className="campo">
                            <label htmlFor="cantidad">Cantidad</label>
                            <input id="cantidad" type="number" required min={1} step={1} value={cantidad}
                                   onChange={(e) => setCantidad(e.target.value)}/>
                            {superaSaldo &&
                                <small className="error-campo">Supera el saldo del lote: el servidor lo rechazará.</small>}
                            {errorDe("cantidad")}
                        </div>
                        <div className="campo">
                            <label htmlFor="evento">Evento (opcional)</label>
                            <select id="evento" value={idEvento} onChange={(e) => setIdEvento(e.target.value)}>
                                <option value="">Sin evento</option>
                                {eventos.datos?.map((ev) => (
                                    <option key={ev.idEvento} value={ev.idEvento}>
                                        {ev.nombre} ({formatearFecha(ev.fecha)})
                                    </option>
                                ))}
                            </select>
                        </div>
                        <div className="campo">
                            <label htmlFor="fecha">Fecha</label>
                            <input id="fecha" type="date" max={hoy()} value={fecha}
                                   onChange={(e) => setFecha(e.target.value)}/>
                            {errorDe("fecha")}
                        </div>

                        <div className="botones-formulario">
                            <button className="boton" type="submit" disabled={enviando}>
                                {enviando ? "Guardando..." : "Registrar movimiento"}
                            </button>
                            <button className="boton-secundario" type="button" onClick={() => router.back()}>
                                Cancelar
                            </button>
                        </div>
                    </div>
                </form>
            }
        </>
    );
};

const NuevoMovimiento = () => {
    useEffect(() => {
        document.title = "Registrar movimiento · Papertory";
    }, []);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Registrar movimiento</h1>
                    <p>Los movimientos no se pueden editar ni borrar: si te equivocas, corrígelo con un ajuste</p>
                </div>
            </header>
            {/* useSearchParams necesita un Suspense alrededor para poder compilar la página */}
            <Suspense fallback={<div className="mensaje">Cargando...</div>}>
                <FormularioMovimiento/>
            </Suspense>
        </>
    );
};

export default NuevoMovimiento;

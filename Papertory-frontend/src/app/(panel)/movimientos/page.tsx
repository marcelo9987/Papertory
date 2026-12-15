'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { getMovimientos } from "@/lib/api/movimientos";
import { getEventos } from "@/lib/api/catalogos";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, NOMBRE_TIPO_MOVIMIENTO } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TablaMovimientos } from "@/components/TablaMovimientos/TablaMovimientos";
import { TipoMovimiento } from "@/types";

const Movimientos = () => {
    const [idEvento, setIdEvento] = useState<string>("");
    const [tipo, setTipo] = useState<string>("");

    const { datos: movimientos, cargando, error } = useCarga(
        () => getMovimientos({ idEvento: idEvento ? Number(idEvento) : undefined }), [idEvento]);
    const { datos: eventos } = useCarga(() => getEventos());

    useEffect(() => {
        document.title = "Movimientos · Papertory";
    }, []);

    // El tipo se filtra aquí: el backend no tiene ese filtro. Los más recientes primero.
    const visibles = (movimientos ?? [])
        .filter((m) => !tipo || m.tipo === tipo)
        .sort((a, b) => b.fecha.localeCompare(a.fecha) || b.idMovimiento - a.idMovimiento);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Movimientos</h1>
                    <p>Salidas, devoluciones, pérdidas y ajustes de stock</p>
                </div>
                <Link href="/movimientos/nuevo" className="boton">Registrar movimiento</Link>
            </header>

            <div className="filtros">
                <label>
                    Evento
                    <select value={idEvento} onChange={(e) => setIdEvento(e.target.value)}>
                        <option value="">Todos</option>
                        {eventos?.map((ev) => (
                            <option key={ev.idEvento} value={ev.idEvento}>
                                {ev.nombre} ({formatearFecha(ev.fecha)})
                            </option>
                        ))}
                    </select>
                </label>
                <label>
                    Tipo
                    <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
                        <option value="">Todos</option>
                        {Object.entries(NOMBRE_TIPO_MOVIMIENTO).map(([valor, nombre]) => (
                            <option key={valor} value={valor as TipoMovimiento}>{nombre}</option>
                        ))}
                    </select>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {movimientos &&
                <div className="tarjeta">
                    <TablaMovimientos movimientos={visibles}/>
                </div>
            }
        </>
    );
};

export default Movimientos;

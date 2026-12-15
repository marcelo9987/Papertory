'use client';

import { useState } from "react";
import { getInformeEventos } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha, formatearNumero } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TablaResumenMovimientos } from "@/components/Informes/TablaResumenMovimientos";

export const InformeEventos = () => {
    const [desde, setDesde] = useState<string>("");
    const [hasta, setHasta] = useState<string>("");
    const { datos, cargando, error } = useCarga(() => getInformeEventos({
        desde: desde || undefined,
        hasta: hasta || undefined,
    }), [desde, hasta]);

    return (
        <>
            <div className="filtros">
                <label>
                    Eventos desde
                    <input type="date" value={desde} max={hasta || undefined} onChange={(e) => setDesde(e.target.value)}/>
                </label>
                <label>
                    Hasta
                    <input type="date" value={hasta} min={desde || undefined} onChange={(e) => setHasta(e.target.value)}/>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>
            {datos?.length === 0 && <p className="texto-suave">No hay eventos en este período.</p>}

            {datos?.map((ev) => (
                <section key={ev.idEvento} className="tarjeta">
                    <div className="cabecera-pagina">
                        <div>
                            <h2>{ev.nombre}</h2>
                            <p>{formatearFecha(ev.fecha)}</p>
                        </div>
                        <span className="insignia">Consumo neto: {formatearNumero(ev.consumoNeto)} uds.</span>
                    </div>
                    <TablaResumenMovimientos productos={ev.productos} totales={ev.totales}
                                             consumoTotal={ev.consumoNeto}/>
                </section>
            ))}
        </>
    );
};

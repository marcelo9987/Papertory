'use client';

import { useState } from "react";
import { getInformeEventos } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TablaResumenMovimientos } from "@/components/Informes/TablaResumenMovimientos";
import { useIdioma } from "@/context/IdiomaContext";

export const InformeEventos = () => {
    const { t } = useIdioma();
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
                    {t.informes.eventosDesde}
                    <input type="date" value={desde} max={hasta || undefined} onChange={(e) => setDesde(e.target.value)}/>
                </label>
                <label>
                    {t.comun.hasta}
                    <input type="date" value={hasta} min={desde || undefined} onChange={(e) => setHasta(e.target.value)}/>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>
            {datos?.length === 0 && <p className="texto-suave">{t.informes.noEventos}</p>}

            {datos?.map((ev) => (
                <section key={ev.idEvento} className="tarjeta">
                    <div className="cabecera-pagina">
                        <div>
                            <h2>{ev.nombre}</h2>
                            <p>{formatearFecha(ev.fecha)}</p>
                        </div>
                        <span className="insignia">{t.informes.consumoNetoUds(ev.consumoNeto)}</span>
                    </div>
                    <TablaResumenMovimientos productos={ev.productos} totales={ev.totales}
                                             consumoTotal={ev.consumoNeto}/>
                </section>
            ))}
        </>
    );
};

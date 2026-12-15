'use client';

import { useState } from "react";
import { getInformeMovimientos } from "@/lib/api/informes";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { TablaResumenMovimientos } from "@/components/Informes/TablaResumenMovimientos";

export const InformeMovimientos = () => {
    const [desde, setDesde] = useState<string>("");
    const [hasta, setHasta] = useState<string>("");
    const { datos, cargando, error } = useCarga(() => getInformeMovimientos({
        desde: desde || undefined,
        hasta: hasta || undefined,
    }), [desde, hasta]);

    // Consumo neto total = suma del de cada producto
    const consumoTotal = (datos?.productos ?? []).reduce((suma, p) => suma + p.consumoNeto, 0);

    return (
        <>
            <div className="filtros">
                <label>
                    Desde
                    <input type="date" value={desde} max={hasta || undefined} onChange={(e) => setDesde(e.target.value)}/>
                </label>
                <label>
                    Hasta
                    <input type="date" value={hasta} min={desde || undefined} onChange={(e) => setHasta(e.target.value)}/>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {datos &&
                <div className="tarjeta">
                    <TablaResumenMovimientos productos={datos.productos} totales={datos.totales}
                                             consumoTotal={consumoTotal}/>
                </div>
            }
        </>
    );
};

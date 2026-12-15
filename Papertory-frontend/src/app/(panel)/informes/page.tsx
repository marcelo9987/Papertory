'use client';

import { useEffect, useState } from "react";
import { InformeStock } from "@/components/Informes/InformeStock";
import { InformeLocalizaciones } from "@/components/Informes/InformeLocalizaciones";
import { InformeMovimientos } from "@/components/Informes/InformeMovimientos";
import { InformeEventos } from "@/components/Informes/InformeEventos";
import "./page.css";

const PESTANAS = {
    stock: "Stock por producto",
    localizaciones: "Por localización",
    movimientos: "Movimientos por período",
    eventos: "Consumo por evento",
};

type Pestana = keyof typeof PESTANAS;

const Informes = () => {
    const [pestana, setPestana] = useState<Pestana>("stock");

    useEffect(() => {
        document.title = "Informes · Papertory";
    }, []);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Informes</h1>
                    <p>Calculados en el momento a partir de las existencias y los movimientos</p>
                </div>
            </header>

            <nav className="pestanas">
                {Object.entries(PESTANAS).map(([clave, texto]) => (
                    <button key={clave} className={pestana === clave ? "activa" : ""}
                            onClick={() => setPestana(clave as Pestana)}>
                        {texto}
                    </button>
                ))}
            </nav>

            {pestana === "stock" && <InformeStock/>}
            {pestana === "localizaciones" && <InformeLocalizaciones/>}
            {pestana === "movimientos" && <InformeMovimientos/>}
            {pestana === "eventos" && <InformeEventos/>}
        </>
    );
};

export default Informes;

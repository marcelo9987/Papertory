'use client';

import { useEffect, useState } from "react";
import { InformeStock } from "@/components/Informes/InformeStock";
import { InformeLocalizaciones } from "@/components/Informes/InformeLocalizaciones";
import { InformeMovimientos } from "@/components/Informes/InformeMovimientos";
import { InformeEventos } from "@/components/Informes/InformeEventos";
import "./page.css";
import { useIdioma } from "@/context/IdiomaContext";

type Pestana = "stock" | "localizaciones" | "movimientos" | "eventos";

const Informes = () => {
    const [pestana, setPestana] = useState<Pestana>("stock");
    const { t } = useIdioma();

    useEffect(() => {
        document.title = `${t.informes.titulo} · Papertory`;
    }, [t]);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.informes.titulo}</h1>
                    <p>{t.informes.subtitulo}</p>
                </div>
            </header>

            <nav className="pestanas">
                {Object.entries(t.informes.pestanas).map(([clave, texto]) => (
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

'use client';

import { useEffect, useState } from "react";
import { escucharPeticionesLentas } from "@/lib/api/axios";
import { useIdioma } from "@/context/IdiomaContext";
import "./AvisoServidor.css";

// Aviso flotante mientras alguna petición a la API tarda más de 4 s:
// en el despliegue gratuito suele ser el backend arrancando tras un rato sin uso
export const AvisoServidor = () => {
    const { t } = useIdioma();
    const [lentas, setLentas] = useState<number>(0);

    useEffect(() => escucharPeticionesLentas(setLentas), []);

    if (lentas === 0) return null;
    return (
        <div className="aviso-servidor" role="status">
            <span className="aviso-servidor-icono" aria-hidden="true"/>
            {t.avisoServidor.arrancando}
        </div>
    );
};

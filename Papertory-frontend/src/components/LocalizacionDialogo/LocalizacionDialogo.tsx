'use client';

import { useState } from "react";
import { actualizarLocalizacion, crearLocalizacion } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { Dialogo, ErrorCampo } from "@/components/Dialogo/Dialogo";
import { Localizacion } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    // Si se pasa, el diálogo edita esa localización; si no, crea una nueva
    localizacion?: Localizacion;
    onCerrar: () => void;
    onGuardado: (localizacion: Localizacion) => void;
};

// Ventana modal para crear o editar una localización
export const LocalizacionDialogo = ({ localizacion, onCerrar, onGuardado }: Props) => {
    const editando = localizacion !== undefined;
    const { t } = useIdioma();

    const [nombre, setNombre] = useState<string>(localizacion?.nombre ?? "");
    const [descripcion, setDescripcion] = useState<string>(localizacion?.descripcion ?? "");
    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const guardar = async () => {
        setEnviando(true);
        setError(null);
        try {
            const guardada = editando
                ? await actualizarLocalizacion(localizacion.idLocalizacion, { nombre, descripcion })
                : await crearLocalizacion({ nombre, descripcion });
            onGuardado(guardada);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    return (
        <Dialogo titulo={editando ? t.localizaciones.tituloEditar : t.localizaciones.tituloNueva}
                 error={error} enviando={enviando}
                 textoGuardar={editando ? t.comun.guardarCambios : t.localizaciones.crear}
                 onGuardar={guardar} onCerrar={onCerrar}>
            <div className="campo campo-ancho">
                <label htmlFor="nombre">{t.comun.nombre}</label>
                <input id="nombre" required maxLength={100} value={nombre}
                       placeholder={t.localizaciones.ejemploNombre} onChange={(e) => setNombre(e.target.value)}/>
                <ErrorCampo error={error} campo="nombre"/>
            </div>
            <div className="campo campo-ancho">
                <label htmlFor="descripcion">{t.comun.descripcion}</label>
                <textarea id="descripcion" required maxLength={200} rows={3} value={descripcion}
                          placeholder={t.localizaciones.ejemploDescripcion}
                          onChange={(e) => setDescripcion(e.target.value)}/>
                <ErrorCampo error={error} campo="descripcion"/>
                <small>{t.localizaciones.caracteres(descripcion.length, 200)}</small>
            </div>
        </Dialogo>
    );
};

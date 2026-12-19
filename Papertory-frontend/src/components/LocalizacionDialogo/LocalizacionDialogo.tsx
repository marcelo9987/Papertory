'use client';

import { useState } from "react";
import { actualizarLocalizacion, crearLocalizacion } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { Dialogo, ErrorCampo } from "@/components/Dialogo/Dialogo";
import { Localizacion } from "@/types";

type Props = {
    // Si se pasa, el diálogo edita esa localización; si no, crea una nueva
    localizacion?: Localizacion;
    onCerrar: () => void;
    onGuardado: (localizacion: Localizacion) => void;
};

// Ventana modal para crear o editar una localización
export const LocalizacionDialogo = ({ localizacion, onCerrar, onGuardado }: Props) => {
    const editando = localizacion !== undefined;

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
        <Dialogo titulo={editando ? "Editar localización" : "Nueva localización"}
                 error={error} enviando={enviando}
                 textoGuardar={editando ? "Guardar cambios" : "Crear localización"}
                 onGuardar={guardar} onCerrar={onCerrar}>
            <div className="campo campo-ancho">
                <label htmlFor="nombre">Nombre</label>
                <input id="nombre" required maxLength={100} value={nombre}
                       placeholder="Almacén central" onChange={(e) => setNombre(e.target.value)}/>
                <ErrorCampo error={error} campo="nombre"/>
            </div>
            <div className="campo campo-ancho">
                <label htmlFor="descripcion">Descripción</label>
                <textarea id="descripcion" required maxLength={200} rows={3} value={descripcion}
                          placeholder="Dónde está y qué se guarda en ella"
                          onChange={(e) => setDescripcion(e.target.value)}/>
                <ErrorCampo error={error} campo="descripcion"/>
                <small>{descripcion.length}/200 caracteres</small>
            </div>
        </Dialogo>
    );
};

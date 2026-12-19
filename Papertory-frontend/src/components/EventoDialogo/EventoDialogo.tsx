'use client';

import { useState } from "react";
import { actualizarEvento, crearEvento } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { hoy } from "@/lib/formato";
import { Dialogo, ErrorCampo } from "@/components/Dialogo/Dialogo";
import { Evento } from "@/types";

type Props = {
    // Si se pasa, el diálogo edita ese evento; si no, crea uno nuevo
    evento?: Evento;
    onCerrar: () => void;
    onGuardado: (evento: Evento) => void;
};

// Ventana modal para crear o editar un evento
export const EventoDialogo = ({ evento, onCerrar, onGuardado }: Props) => {
    const editando = evento !== undefined;

    const [nombre, setNombre] = useState<string>(evento?.nombre ?? "");
    const [fecha, setFecha] = useState<string>(evento?.fecha ?? hoy());
    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const guardar = async () => {
        setEnviando(true);
        setError(null);
        try {
            const guardado = editando
                ? await actualizarEvento(evento.idEvento, { nombre, fecha })
                : await crearEvento({ nombre, fecha });
            onGuardado(guardado);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    return (
        <Dialogo titulo={editando ? "Editar evento" : "Nuevo evento"}
                 error={error} enviando={enviando}
                 textoGuardar={editando ? "Guardar cambios" : "Crear evento"}
                 onGuardar={guardar} onCerrar={onCerrar}>
            <div className="campo campo-ancho">
                <label htmlFor="nombre">Nombre</label>
                <input id="nombre" required maxLength={150} value={nombre}
                       placeholder="Feria del libro 2027" onChange={(e) => setNombre(e.target.value)}/>
                <ErrorCampo error={error} campo="nombre"/>
            </div>
            <div className="campo">
                <label htmlFor="fecha">Fecha</label>
                <input id="fecha" type="date" required value={fecha}
                       onChange={(e) => setFecha(e.target.value)}/>
                <ErrorCampo error={error} campo="fecha"/>
            </div>
        </Dialogo>
    );
};

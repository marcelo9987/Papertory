'use client';

import { useEffect, useState } from "react";
import { useAuth } from "@/context/AuthContext";
import { eliminarLocalizacion, getLocalizaciones } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { LocalizacionDialogo } from "@/components/LocalizacionDialogo/LocalizacionDialogo";
import { Localizacion } from "@/types";
import { MensajeConGato, MensajeError } from "@/components/MensajeError/MensajeError";

// Qué diálogo está abierto: ninguno, alta de localización o edición de una concreta
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", localizacion: Localizacion } | null;

const Localizaciones = () => {
    const { esAdmin } = useAuth();
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: localizaciones, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getLocalizaciones() : []), [esAdmin]);

    useEffect(() => {
        document.title = "Localizaciones · Papertory";
    }, []);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>Localizaciones</h1></header>
                <MensajeConGato estado={403} mensaje="Solo un administrador puede gestionar localizaciones."/>
            </>
        );
    }

    const alGuardar = (guardada: Localizacion) => {
        const editada = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editada
            ? `Se han guardado los cambios de "${guardada.nombre}".`
            : `Se ha creado la localización "${guardada.nombre}".`);
        recargar();
    };

    const eliminar = async (localizacion: Localizacion) => {
        if (!confirm(`¿Eliminar la localización "${localizacion.nombre}"?\n\n`
            + "Solo se puede eliminar si nunca se ha guardado en ella ningún lote.")) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarLocalizacion(localizacion.idLocalizacion);
            setAviso(`Se ha eliminado la localización "${localizacion.nombre}".`);
            recargar();
        } catch (err) {
            setErrorAccion(leerError(err));
        } finally {
            setOcupado(false);
        }
    };

    const texto = busqueda.trim().toLowerCase();
    const visibles = (localizaciones ?? []).filter((localizacion) =>
        localizacion.nombre.toLowerCase().includes(texto)
        || localizacion.descripcion.toLowerCase().includes(texto));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Localizaciones</h1>
                    <p>Sitios físicos donde se guarda el material</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>Nueva localización</button>
            </header>

            <div className="filtros">
                <label>
                    Buscar
                    <input placeholder="Nombre o descripción" value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            {aviso && <div className="mensaje mensaje-exito">{aviso}</div>}
            <MensajeError error={errorAccion}/>
            <Estado cargando={cargando} error={error}/>

            {localizaciones &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">
                            {localizaciones.length === 0
                                ? "Todavía no hay localizaciones. Crea una para poder registrar recepciones de mercancía."
                                : "No hay localizaciones que coincidan con la búsqueda."}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Descripción</th>
                                <th className="numero">Acciones</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((localizacion) => (
                                <tr key={localizacion.idLocalizacion}>
                                    <td><strong>{localizacion.nombre}</strong></td>
                                    <td>{localizacion.descripcion}</td>
                                    <td>
                                        <div className="acciones acciones-fila">
                                            <button className="boton-secundario boton-pequeno"
                                                    onClick={() => setDialogo({ tipo: "editar", localizacion })}>
                                                Editar
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(localizacion)}>
                                                Eliminar
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    }
                </div>
            }

            {dialogo &&
                <LocalizacionDialogo
                    // La key fuerza un formulario limpio al pasar de una localización a otra
                    key={dialogo.tipo === "editar" ? dialogo.localizacion.idLocalizacion : "nuevo"}
                    localizacion={dialogo.tipo === "editar" ? dialogo.localizacion : undefined}
                    onCerrar={() => setDialogo(null)}
                    onGuardado={alGuardar}
                />
            }
        </>
    );
};

export default Localizaciones;

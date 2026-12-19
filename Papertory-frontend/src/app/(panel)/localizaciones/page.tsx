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
import { useIdioma } from "@/context/IdiomaContext";

// Qué diálogo está abierto: ninguno, alta de localización o edición de una concreta
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", localizacion: Localizacion } | null;

const Localizaciones = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: localizaciones, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getLocalizaciones() : []), [esAdmin]);

    useEffect(() => {
        document.title = `${t.localizaciones.titulo} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>{t.localizaciones.titulo}</h1></header>
                <MensajeConGato estado={403} mensaje={t.localizaciones.soloAdmin}/>
            </>
        );
    }

    const alGuardar = (guardada: Localizacion) => {
        const editada = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editada ? t.localizaciones.guardada(guardada.nombre) : t.localizaciones.creada(guardada.nombre));
        recargar();
    };

    const eliminar = async (localizacion: Localizacion) => {
        if (!confirm(t.localizaciones.confirmarEliminar(localizacion.nombre))) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarLocalizacion(localizacion.idLocalizacion);
            setAviso(t.localizaciones.eliminada(localizacion.nombre));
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
                    <h1>{t.localizaciones.titulo}</h1>
                    <p>{t.localizaciones.subtitulo}</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>{t.localizaciones.nueva}</button>
            </header>

            <div className="filtros">
                <label>
                    {t.comun.buscar}
                    <input placeholder={t.localizaciones.buscarPlaceholder} value={busqueda}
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
                                ? t.localizaciones.ninguna
                                : t.localizaciones.sinCoincidencias}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.nombre}</th>
                                <th>{t.comun.descripcion}</th>
                                <th className="numero">{t.comun.acciones}</th>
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
                                                {t.comun.editar}
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(localizacion)}>
                                                {t.comun.eliminar}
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

'use client';

import { useEffect, useState } from "react";
import { useAuth } from "@/context/AuthContext";
import { eliminarEvento, getEventos } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { formatearFecha, hoy } from "@/lib/formato";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { EventoDialogo } from "@/components/EventoDialogo/EventoDialogo";
import { Evento } from "@/types";
import { MensajeConGato, MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

// Qué diálogo está abierto: ninguno, alta de evento o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", evento: Evento } | null;

type Periodo = "todos" | "proximos" | "pasados";

const Eventos = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const [periodo, setPeriodo] = useState<Periodo>("todos");
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: eventos, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getEventos() : []), [esAdmin]);

    useEffect(() => {
        document.title = `${t.eventos.titulo} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>{t.eventos.titulo}</h1></header>
                <MensajeConGato estado={403} mensaje={t.eventos.soloAdmin}/>
            </>
        );
    }

    const alGuardar = (guardado: Evento) => {
        const editado = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editado ? t.eventos.guardado(guardado.nombre) : t.eventos.creado(guardado.nombre));
        recargar();
    };

    const eliminar = async (evento: Evento) => {
        if (!confirm(t.eventos.confirmarEliminar(evento.nombre))) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarEvento(evento.idEvento);
            setAviso(t.eventos.eliminado(evento.nombre));
            recargar();
        } catch (err) {
            setErrorAccion(leerError(err));
        } finally {
            setOcupado(false);
        }
    };

    // Las fechas "AAAA-MM-DD" se pueden comparar como texto
    const fechaHoy = hoy();
    const texto = busqueda.trim().toLowerCase();
    const visibles = (eventos ?? [])
        .filter((evento) => periodo === "todos"
            || (periodo === "proximos" ? evento.fecha >= fechaHoy : evento.fecha < fechaHoy))
        .filter((evento) => evento.nombre.toLowerCase().includes(texto));
    // El backend los da del más reciente al más antiguo; los próximos se leen mejor al revés
    if (periodo === "proximos") visibles.reverse();

    const insigniaFecha = (fecha: string) => {
        if (fecha === fechaHoy) return <span className="insignia insignia-aviso">{t.eventos.hoy}</span>;
        if (fecha > fechaHoy) return <span className="insignia insignia-exito">{t.eventos.proximo}</span>;
        return <span className="insignia insignia-neutra">{t.eventos.pasado}</span>;
    };

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.eventos.titulo}</h1>
                    <p>{t.eventos.subtitulo}</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>{t.eventos.nuevo}</button>
            </header>

            <div className="filtros">
                <label>
                    {t.comun.mostrar}
                    <select value={periodo} onChange={(e) => setPeriodo(e.target.value as Periodo)}>
                        <option value="todos">{t.comun.todos}</option>
                        <option value="proximos">{t.eventos.proximos}</option>
                        <option value="pasados">{t.eventos.pasados}</option>
                    </select>
                </label>
                <label>
                    {t.comun.buscar}
                    <input placeholder={t.comun.nombre} value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            {aviso && <div className="mensaje mensaje-exito">{aviso}</div>}
            <MensajeError error={errorAccion}/>
            <Estado cargando={cargando} error={error}/>

            {eventos &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">
                            {eventos.length === 0 ? t.eventos.ninguno : t.eventos.vacio}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.nombre}</th>
                                <th>{t.comun.fecha}</th>
                                <th></th>
                                <th className="numero">{t.comun.acciones}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((evento) => (
                                <tr key={evento.idEvento}>
                                    <td><strong>{evento.nombre}</strong></td>
                                    <td>{formatearFecha(evento.fecha)}</td>
                                    <td>{insigniaFecha(evento.fecha)}</td>
                                    <td>
                                        <div className="acciones acciones-fila">
                                            <button className="boton-secundario boton-pequeno"
                                                    onClick={() => setDialogo({ tipo: "editar", evento })}>
                                                {t.comun.editar}
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(evento)}>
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
                <EventoDialogo
                    // La key fuerza un formulario limpio al pasar de un evento a otro
                    key={dialogo.tipo === "editar" ? dialogo.evento.idEvento : "nuevo"}
                    evento={dialogo.tipo === "editar" ? dialogo.evento : undefined}
                    onCerrar={() => setDialogo(null)}
                    onGuardado={alGuardar}
                />
            }
        </>
    );
};

export default Eventos;

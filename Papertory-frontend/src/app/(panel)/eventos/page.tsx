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

// Qué diálogo está abierto: ninguno, alta de evento o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", evento: Evento } | null;

type Periodo = "todos" | "proximos" | "pasados";

const Eventos = () => {
    const { esAdmin } = useAuth();
    const [periodo, setPeriodo] = useState<Periodo>("todos");
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: eventos, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getEventos() : []), [esAdmin]);

    useEffect(() => {
        document.title = "Eventos · Papertory";
    }, []);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>Eventos</h1></header>
                <MensajeConGato estado={403} mensaje="Solo un administrador puede gestionar eventos."/>
            </>
        );
    }

    const alGuardar = (guardado: Evento) => {
        const editado = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editado
            ? `Se han guardado los cambios de "${guardado.nombre}".`
            : `Se ha creado el evento "${guardado.nombre}".`);
        recargar();
    };

    const eliminar = async (evento: Evento) => {
        if (!confirm(`¿Eliminar el evento "${evento.nombre}"?\n\n`
            + "Solo se puede eliminar si no tiene movimientos asociados.")) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarEvento(evento.idEvento);
            setAviso(`Se ha eliminado el evento "${evento.nombre}".`);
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
        if (fecha === fechaHoy) return <span className="insignia insignia-aviso">Hoy</span>;
        if (fecha > fechaHoy) return <span className="insignia insignia-exito">Próximo</span>;
        return <span className="insignia insignia-neutra">Pasado</span>;
    };

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Eventos</h1>
                    <p>Ferias, congresos y otros actos a los que se asocian las salidas de material</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>Nuevo evento</button>
            </header>

            <div className="filtros">
                <label>
                    Mostrar
                    <select value={periodo} onChange={(e) => setPeriodo(e.target.value as Periodo)}>
                        <option value="todos">Todos</option>
                        <option value="proximos">Próximos (desde hoy)</option>
                        <option value="pasados">Pasados</option>
                    </select>
                </label>
                <label>
                    Buscar
                    <input placeholder="Nombre" value={busqueda}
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
                            {eventos.length === 0 ? "Todavía no hay eventos." : "No hay eventos que mostrar."}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Fecha</th>
                                <th></th>
                                <th className="numero">Acciones</th>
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
                                                Editar
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(evento)}>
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

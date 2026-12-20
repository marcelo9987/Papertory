'use client';

import { useEffect, useState } from "react";
import Link from "next/link";
import { getMovimientos } from "@/lib/api/movimientos";
import { getEventos } from "@/lib/api/catalogos";
import { useCarga } from "@/lib/useCarga";
import { formatearFecha } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { TablaMovimientos } from "@/components/TablaMovimientos/TablaMovimientos";
import { TipoMovimiento } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

const Movimientos = () => {
    const { t } = useIdioma();
    const [idEvento, setIdEvento] = useState<string>("");
    const [tipo, setTipo] = useState<string>("");
    const [idUsuario, setIdUsuario] = useState<string>("");
    // Usuarios vistos en los movimientos cargados. Listar /usuarios es solo para administradores,
    // así que las opciones salen de aquí. Se acumulan para que el usuario elegido no desaparezca
    // del desplegable al cambiar de evento.
    const [usuarios, setUsuarios] = useState<Map<number, string>>(new Map());

    const { datos: movimientos, cargando, error } = useCarga(
        () => getMovimientos({ idEvento: idEvento ? Number(idEvento) : undefined }), [idEvento]);
    const { datos: eventos } = useCarga(() => getEventos());

    useEffect(() => {
        document.title = `${t.movimientos.titulo} · Papertory`;
    }, [t]);

    useEffect(() => {
        if (!movimientos?.length) return;
        setUsuarios((previos) => {
            const nuevos = new Map(previos);
            movimientos.forEach((m) => nuevos.set(m.idUsuario, m.nombreUsuario));
            return nuevos;
        });
    }, [movimientos]);

    // El backend solo admite un filtro a la vez: el evento va al servidor y el tipo y el usuario
    // se filtran aquí. Los más recientes primero.
    const visibles = (movimientos ?? [])
        .filter((m) => !tipo || m.tipo === tipo)
        .filter((m) => !idUsuario || m.idUsuario === Number(idUsuario))
        .sort((a, b) => b.fecha.localeCompare(a.fecha) || b.idMovimiento - a.idMovimiento);

    const opcionesUsuario = [...usuarios.entries()].sort(([, a], [, b]) => a.localeCompare(b));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.movimientos.titulo}</h1>
                    <p>{t.movimientos.subtitulo}</p>
                </div>
                <Link href="/movimientos/nuevo" className="boton">{t.movimientos.registrar}</Link>
            </header>

            <div className="filtros">
                <label>
                    {t.comun.evento}
                    <select value={idEvento} onChange={(e) => setIdEvento(e.target.value)}>
                        <option value="">{t.comun.todos}</option>
                        {eventos?.map((ev) => (
                            <option key={ev.idEvento} value={ev.idEvento}>
                                {ev.nombre} ({formatearFecha(ev.fecha)})
                            </option>
                        ))}
                    </select>
                </label>
                <label>
                    {t.comun.tipo}
                    <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
                        <option value="">{t.comun.todos}</option>
                        {Object.entries(t.enums.tipoMovimiento).map(([valor, nombre]) => (
                            <option key={valor} value={valor as TipoMovimiento}>{nombre}</option>
                        ))}
                    </select>
                </label>
                <label>
                    {t.comun.usuario}
                    <select value={idUsuario} onChange={(e) => setIdUsuario(e.target.value)}>
                        <option value="">{t.comun.todos}</option>
                        {opcionesUsuario.map(([id, nombre]) => (
                            <option key={id} value={id}>{nombre}</option>
                        ))}
                    </select>
                </label>
            </div>

            <Estado cargando={cargando} error={error}/>

            {movimientos &&
                <div className="tarjeta">
                    <TablaMovimientos movimientos={visibles}/>
                </div>
            }
        </>
    );
};

export default Movimientos;

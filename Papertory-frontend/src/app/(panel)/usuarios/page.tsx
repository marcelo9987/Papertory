'use client';

import { useEffect, useState } from "react";
import { useAuth } from "@/context/AuthContext";
import { eliminarUsuario, getUsuarios } from "@/lib/api/usuarios";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { UsuarioDialogo } from "@/components/UsuarioDialogo/UsuarioDialogo";
import { Usuario } from "@/types";
import { MensajeConGato, MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

// Qué diálogo está abierto: ninguno, alta de usuario o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", usuario: Usuario } | null;

const Usuarios = () => {
    const { sesion, esAdmin, cerrarSesion, cambiarNombreSesion } = useAuth();
    const { t } = useIdioma();
    const [soloActivos, setSoloActivos] = useState<boolean>(false);
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    // Un operador no tiene permiso: no se piden los datos (el backend respondería 403)
    const { datos: usuarios, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getUsuarios(soloActivos) : []), [soloActivos, esAdmin]);

    useEffect(() => {
        document.title = `${t.usuarios.titulo} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>{t.usuarios.titulo}</h1></header>
                <MensajeConGato estado={403} mensaje={t.usuarios.soloAdmin}/>
            </>
        );
    }

    const esPropio = (usuario: Usuario) => usuario.idUsuario === sesion?.idUsuario;

    const alGuardar = (guardado: Usuario) => {
        const anterior = dialogo?.tipo === "editar" ? dialogo.usuario : null;
        setDialogo(null);
        setErrorAccion(null);

        if (anterior && esPropio(anterior)) {
            // El token va ligado al correo: si cambia, hay que volver a entrar
            if (guardado.correo !== anterior.correo) {
                alert(t.usuarios.correoCambiado);
                cerrarSesion();
                return;
            }
            cambiarNombreSesion(guardado.nombre);
        }

        setAviso(anterior ? t.usuarios.guardado(guardado.nombre) : t.usuarios.creado(guardado.nombre));
        recargar();
    };

    const eliminar = async (usuario: Usuario) => {
        if (!confirm(t.usuarios.confirmarEliminar(usuario.nombre))) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarUsuario(usuario.idUsuario);
            setAviso(t.usuarios.eliminado(usuario.nombre));
            recargar();
        } catch (err) {
            setErrorAccion(leerError(err));
        } finally {
            setOcupado(false);
        }
    };

    const texto = busqueda.trim().toLowerCase();
    const visibles = (usuarios ?? []).filter((usuario) =>
        usuario.nombre.toLowerCase().includes(texto) || usuario.correo.toLowerCase().includes(texto));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.usuarios.titulo}</h1>
                    <p>{t.usuarios.subtitulo}</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>{t.usuarios.nuevo}</button>
            </header>

            <div className="filtros">
                <label>
                    {t.comun.mostrar}
                    <select value={soloActivos ? "activos" : "todos"}
                            onChange={(e) => setSoloActivos(e.target.value === "activos")}>
                        <option value="todos">{t.comun.todos}</option>
                        <option value="activos">{t.usuarios.soloActivos}</option>
                    </select>
                </label>
                <label>
                    {t.comun.buscar}
                    <input placeholder={t.usuarios.buscarPlaceholder} value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            {aviso && <div className="mensaje mensaje-exito">{aviso}</div>}
            <MensajeError error={errorAccion}/>
            <Estado cargando={cargando} error={error}/>

            {usuarios &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">{t.usuarios.vacio}</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.nombre}</th>
                                <th>{t.usuarios.correo}</th>
                                <th>{t.usuarios.rol}</th>
                                <th>{t.comun.estado}</th>
                                <th className="numero">{t.comun.acciones}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((usuario) => (
                                <tr key={usuario.idUsuario}>
                                    <td>
                                        <strong>{usuario.nombre}</strong>
                                        {esPropio(usuario) && <span className="texto-suave"> {t.usuarios.tu}</span>}
                                    </td>
                                    <td>{usuario.correo}</td>
                                    <td>
                                        <span className={usuario.rol === "ADMIN" ? "insignia" : "insignia insignia-neutra"}>
                                            {t.enums.rol[usuario.rol]}
                                        </span>
                                    </td>
                                    <td>
                                        {usuario.activo
                                            ? <span className="insignia insignia-exito">{t.comun.activo}</span>
                                            : <span className="insignia insignia-neutra">{t.comun.inactivo}</span>}
                                    </td>
                                    <td>
                                        <div className="acciones acciones-fila">
                                            <button className="boton-secundario boton-pequeno"
                                                    onClick={() => setDialogo({ tipo: "editar", usuario })}>
                                                {t.comun.editar}
                                            </button>
                                            <button className="boton-peligro boton-pequeno"
                                                    disabled={ocupado || esPropio(usuario)}
                                                    title={esPropio(usuario) ? t.usuarios.noEliminarPropio : undefined}
                                                    onClick={() => eliminar(usuario)}>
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
                <UsuarioDialogo
                    // La key fuerza un formulario limpio al pasar de un usuario a otro
                    key={dialogo.tipo === "editar" ? dialogo.usuario.idUsuario : "nuevo"}
                    usuario={dialogo.tipo === "editar" ? dialogo.usuario : undefined}
                    esPropio={dialogo.tipo === "editar" && esPropio(dialogo.usuario)}
                    onCerrar={() => setDialogo(null)}
                    onGuardado={alGuardar}
                />
            }
        </>
    );
};

export default Usuarios;

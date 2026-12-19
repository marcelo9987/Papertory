'use client';

import { useEffect, useState } from "react";
import { useAuth } from "@/context/AuthContext";
import { eliminarUsuario, getUsuarios } from "@/lib/api/usuarios";
import { ErrorApi, leerError } from "@/lib/errores";
import { NOMBRE_ROL } from "@/lib/formato";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { UsuarioDialogo } from "@/components/UsuarioDialogo/UsuarioDialogo";
import { Usuario } from "@/types";
import { MensajeConGato, MensajeError } from "@/components/MensajeError/MensajeError";

// Qué diálogo está abierto: ninguno, alta de usuario o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", usuario: Usuario } | null;

const Usuarios = () => {
    const { sesion, esAdmin, cerrarSesion, cambiarNombreSesion } = useAuth();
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
        document.title = "Usuarios · Papertory";
    }, []);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>Usuarios</h1></header>
                <MensajeConGato estado={403} mensaje="Solo un administrador puede gestionar usuarios."/>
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
                alert("Has cambiado tu correo. Inicia sesión de nuevo con el correo nuevo.");
                cerrarSesion();
                return;
            }
            cambiarNombreSesion(guardado.nombre);
        }

        setAviso(anterior
            ? `Se han guardado los cambios de "${guardado.nombre}".`
            : `Se ha creado el usuario "${guardado.nombre}".`);
        recargar();
    };

    const eliminar = async (usuario: Usuario) => {
        if (!confirm(`¿Eliminar al usuario "${usuario.nombre}"?\n\n`
            + "Si ha registrado movimientos, no se borra: se desactiva y se anonimizan sus datos "
            + "para conservar el historial. Esta acción no se puede deshacer.")) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarUsuario(usuario.idUsuario);
            setAviso(`Se ha eliminado el usuario "${usuario.nombre}".`);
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
                    <h1>Usuarios</h1>
                    <p>Cuentas con acceso a Papertory y sus permisos</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>Nuevo usuario</button>
            </header>

            <div className="filtros">
                <label>
                    Mostrar
                    <select value={soloActivos ? "activos" : "todos"}
                            onChange={(e) => setSoloActivos(e.target.value === "activos")}>
                        <option value="todos">Todos</option>
                        <option value="activos">Solo activos</option>
                    </select>
                </label>
                <label>
                    Buscar
                    <input placeholder="Nombre o correo" value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            {aviso && <div className="mensaje mensaje-exito">{aviso}</div>}
            <MensajeError error={errorAccion}/>
            <Estado cargando={cargando} error={error}/>

            {usuarios &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">No hay usuarios que mostrar.</p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Correo</th>
                                <th>Rol</th>
                                <th>Estado</th>
                                <th className="numero">Acciones</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((usuario) => (
                                <tr key={usuario.idUsuario}>
                                    <td>
                                        <strong>{usuario.nombre}</strong>
                                        {esPropio(usuario) && <span className="texto-suave"> (tú)</span>}
                                    </td>
                                    <td>{usuario.correo}</td>
                                    <td>
                                        <span className={usuario.rol === "ADMIN" ? "insignia" : "insignia insignia-neutra"}>
                                            {NOMBRE_ROL[usuario.rol]}
                                        </span>
                                    </td>
                                    <td>
                                        {usuario.activo
                                            ? <span className="insignia insignia-exito">Activo</span>
                                            : <span className="insignia insignia-neutra">Inactivo</span>}
                                    </td>
                                    <td>
                                        <div className="acciones acciones-fila">
                                            <button className="boton-secundario boton-pequeno"
                                                    onClick={() => setDialogo({ tipo: "editar", usuario })}>
                                                Editar
                                            </button>
                                            <button className="boton-peligro boton-pequeno"
                                                    disabled={ocupado || esPropio(usuario)}
                                                    title={esPropio(usuario) ? "No puedes eliminar tu propia cuenta" : undefined}
                                                    onClick={() => eliminar(usuario)}>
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

'use client';

import { FormEvent, useEffect, useRef, useState } from "react";
import { actualizarUsuario, crearUsuario } from "@/lib/api/usuarios";
import { ErrorApi, leerError } from "@/lib/errores";
import { NOMBRE_ROL } from "@/lib/formato";
import { RolUsuario, Usuario } from "@/types";
import "./UsuarioDialogo.css";

type Props = {
    // Si se pasa, el diálogo edita ese usuario; si no, crea uno nuevo
    usuario?: Usuario;
    // true si el usuario que se edita es el de la sesión: no puede cambiarse el rol ni desactivarse
    esPropio?: boolean;
    onCerrar: () => void;
    onGuardado: (usuario: Usuario) => void;
};

// Límites de la contraseña (los mismos que el backend, ver ReglasContrasena.java).
// BCrypt admite como máximo 72 bytes en UTF-8: las tildes, la ñ y otros símbolos ocupan más de uno.
const MINIMO_CARACTERES = 8;
const MAXIMO_BYTES = 72;
const bytesUtf8 = (texto: string) => new TextEncoder().encode(texto).length;

// Ventana modal (elemento <dialog> nativo) para crear o editar un usuario
export const UsuarioDialogo = ({ usuario, esPropio = false, onCerrar, onGuardado }: Props) => {
    const dialogo = useRef<HTMLDialogElement>(null);
    const editando = usuario !== undefined;

    const [nombre, setNombre] = useState<string>(usuario?.nombre ?? "");
    const [correo, setCorreo] = useState<string>(usuario?.correo ?? "");
    const [rol, setRol] = useState<RolUsuario>(usuario?.rol ?? "OPERADOR");
    const [activo, setActivo] = useState<boolean>(usuario?.activo ?? true);
    const [contrasena, setContrasena] = useState<string>("");
    const [repetida, setRepetida] = useState<string>("");

    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    // Se abre como modal al montarse; Esc o "Cancelar" lo cierran y avisan al padre
    useEffect(() => {
        dialogo.current?.showModal();
    }, []);

    const guardar = async (e: FormEvent) => {
        e.preventDefault();
        if (bytesUtf8(contrasena) > MAXIMO_BYTES) {
            setError({
                mensaje: `La contraseña es demasiado larga: como máximo ${MAXIMO_BYTES} caracteres, `
                    + "y menos si lleva tildes, ñ u otros símbolos especiales",
                campos: {},
            });
            return;
        }
        if (contrasena !== repetida) {
            setError({ mensaje: "Las contraseñas no coinciden", campos: {} });
            return;
        }
        setEnviando(true);
        setError(null);
        try {
            const guardado = editando
                ? await actualizarUsuario(usuario.idUsuario, {
                    nombre, correo, rol, activo,
                    nuevaContrasena: contrasena === "" ? null : contrasena,
                })
                : await crearUsuario({ nombre, correo, rol, contrasena });
            onGuardado(guardado);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    const errorDe = (campo: string) =>
        error?.campos[campo] && <small className="error-campo">{error.campos[campo]}</small>;

    return (
        <dialog ref={dialogo} className="dialogo" onClose={onCerrar} aria-labelledby="titulo-dialogo">
            <form onSubmit={guardar}>
                <header className="dialogo-cabecera">
                    <h2 id="titulo-dialogo">{editando ? "Editar usuario" : "Nuevo usuario"}</h2>
                    <button type="button" className="dialogo-cerrar" aria-label="Cerrar"
                            onClick={() => dialogo.current?.close()}>×</button>
                </header>

                {error && <div className="mensaje mensaje-error">{error.mensaje}</div>}

                <div className="formulario">
                    <div className="campo campo-ancho">
                        <label htmlFor="nombre">Nombre</label>
                        <input id="nombre" required maxLength={100} value={nombre} autoFocus
                               onChange={(e) => setNombre(e.target.value)}/>
                        {errorDe("nombre")}
                    </div>
                    <div className="campo campo-ancho">
                        <label htmlFor="correo">Correo</label>
                        <input id="correo" type="email" required maxLength={254} value={correo}
                               onChange={(e) => setCorreo(e.target.value)}/>
                        {errorDe("correo")}
                        {esPropio && correo.trim().toLowerCase() !== usuario?.correo &&
                            <small>Al cambiar tu correo tendrás que volver a iniciar sesión.</small>}
                    </div>
                    <div className="campo">
                        <label htmlFor="rol">Rol</label>
                        <select id="rol" value={rol} disabled={esPropio}
                                onChange={(e) => setRol(e.target.value as RolUsuario)}>
                            {Object.entries(NOMBRE_ROL).map(([valor, nombreRol]) => (
                                <option key={valor} value={valor}>{nombreRol}</option>
                            ))}
                        </select>
                        {errorDe("rol")}
                    </div>
                    {editando &&
                        <div className="campo">
                            <label htmlFor="activo">Estado</label>
                            <select id="activo" value={activo ? "si" : "no"} disabled={esPropio}
                                    onChange={(e) => setActivo(e.target.value === "si")}>
                                <option value="si">Activo</option>
                                <option value="no">Inactivo (no puede iniciar sesión)</option>
                            </select>
                        </div>
                    }
                    {esPropio &&
                        <small className="campo-ancho texto-suave">
                            No puedes cambiar tu propio rol ni desactivar tu cuenta.
                        </small>
                    }

                    <div className="campo">
                        <label htmlFor="contrasena">{editando ? "Nueva contraseña" : "Contraseña"}</label>
                        <input id="contrasena" type="password" autoComplete="new-password"
                               required={!editando} minLength={MINIMO_CARACTERES} maxLength={MAXIMO_BYTES} value={contrasena}
                               onChange={(e) => setContrasena(e.target.value)}/>
                        {errorDe(editando ? "nuevaContrasena" : "contrasena")}
                        <small>
                            {editando && "Déjala en blanco para no cambiarla. "}
                            Entre {MINIMO_CARACTERES} y {MAXIMO_BYTES} caracteres.
                        </small>
                    </div>
                    <div className="campo">
                        <label htmlFor="repetida">Repetir contraseña</label>
                        <input id="repetida" type="password" autoComplete="new-password"
                               required={!editando || contrasena !== ""} value={repetida}
                               onChange={(e) => setRepetida(e.target.value)}/>
                    </div>

                    <div className="botones-formulario dialogo-botones">
                        <button type="button" className="boton-secundario"
                                onClick={() => dialogo.current?.close()}>Cancelar</button>
                        <button type="submit" className="boton" disabled={enviando}>
                            {enviando ? "Guardando..." : editando ? "Guardar cambios" : "Crear usuario"}
                        </button>
                    </div>
                </div>
            </form>
        </dialog>
    );
};

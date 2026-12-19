'use client';

import { useState } from "react";
import { actualizarUsuario, crearUsuario } from "@/lib/api/usuarios";
import { ErrorApi, leerError } from "@/lib/errores";
import { Dialogo, ErrorCampo } from "@/components/Dialogo/Dialogo";
import { RolUsuario, Usuario } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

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

// Ventana modal para crear o editar un usuario
export const UsuarioDialogo = ({ usuario, esPropio = false, onCerrar, onGuardado }: Props) => {
    const editando = usuario !== undefined;
    const { t } = useIdioma();

    const [nombre, setNombre] = useState<string>(usuario?.nombre ?? "");
    const [correo, setCorreo] = useState<string>(usuario?.correo ?? "");
    const [rol, setRol] = useState<RolUsuario>(usuario?.rol ?? "OPERADOR");
    const [activo, setActivo] = useState<boolean>(usuario?.activo ?? true);
    const [contrasena, setContrasena] = useState<string>("");
    const [repetida, setRepetida] = useState<string>("");

    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const guardar = async () => {
        if (bytesUtf8(contrasena) > MAXIMO_BYTES) {
            setError({ mensaje: t.usuarios.contrasenaLarga(MAXIMO_BYTES), campos: {} });
            return;
        }
        if (contrasena !== repetida) {
            setError({ mensaje: t.usuarios.noCoinciden, campos: {} });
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

    const errorDe = (campo: string) => <ErrorCampo error={error} campo={campo}/>;

    return (
        <Dialogo titulo={editando ? t.usuarios.tituloEditar : t.usuarios.tituloNuevo}
                 error={error} enviando={enviando}
                 textoGuardar={editando ? t.comun.guardarCambios : t.usuarios.crear}
                 onGuardar={guardar} onCerrar={onCerrar}>
            <div className="campo campo-ancho">
                <label htmlFor="nombre">{t.comun.nombre}</label>
                <input id="nombre" required maxLength={100} value={nombre}
                       onChange={(e) => setNombre(e.target.value)}/>
                {errorDe("nombre")}
            </div>
            <div className="campo campo-ancho">
                <label htmlFor="correo">{t.usuarios.correo}</label>
                <input id="correo" type="email" required maxLength={254} value={correo}
                       onChange={(e) => setCorreo(e.target.value)}/>
                {errorDe("correo")}
                {esPropio && correo.trim().toLowerCase() !== usuario?.correo &&
                    <small>{t.usuarios.avisoCambioCorreo}</small>}
            </div>
            <div className="campo">
                <label htmlFor="rol">{t.usuarios.rol}</label>
                <select id="rol" value={rol} disabled={esPropio}
                        onChange={(e) => setRol(e.target.value as RolUsuario)}>
                    {Object.entries(t.enums.rol).map(([valor, nombreRol]) => (
                        <option key={valor} value={valor}>{nombreRol}</option>
                    ))}
                </select>
                {errorDe("rol")}
            </div>
            {editando &&
                <div className="campo">
                    <label htmlFor="activo">{t.comun.estado}</label>
                    <select id="activo" value={activo ? "si" : "no"} disabled={esPropio}
                            onChange={(e) => setActivo(e.target.value === "si")}>
                        <option value="si">{t.comun.activo}</option>
                        <option value="no">{t.usuarios.inactivoNoEntra}</option>
                    </select>
                </div>
            }
            {esPropio &&
                <small className="campo-ancho texto-suave">
                    {t.usuarios.noCambiarPropio}
                </small>
            }

            <div className="campo">
                <label htmlFor="contrasena">{editando ? t.usuarios.nuevaContrasena : t.usuarios.contrasena}</label>
                <input id="contrasena" type="password" autoComplete="new-password"
                       required={!editando} minLength={MINIMO_CARACTERES} maxLength={MAXIMO_BYTES} value={contrasena}
                       onChange={(e) => setContrasena(e.target.value)}/>
                {errorDe(editando ? "nuevaContrasena" : "contrasena")}
                <small>
                    {editando && `${t.usuarios.dejarEnBlanco} `}
                    {t.usuarios.limitesContrasena(MINIMO_CARACTERES, MAXIMO_BYTES)}
                </small>
            </div>
            <div className="campo">
                <label htmlFor="repetida">{t.usuarios.repetirContrasena}</label>
                <input id="repetida" type="password" autoComplete="new-password"
                       required={!editando || contrasena !== ""} value={repetida}
                       onChange={(e) => setRepetida(e.target.value)}/>
            </div>
        </Dialogo>
    );
};

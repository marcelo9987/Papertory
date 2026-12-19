'use client';

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";
import { useIdioma } from "@/context/IdiomaContext";
import { cambiarContrasena, getYo } from "@/lib/api/usuarios";
import { bytesUtf8, MAXIMO_BYTES, MINIMO_CARACTERES } from "@/lib/contrasena";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { ErrorCampo } from "@/components/Dialogo/Dialogo";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import "./page.css";

// Ficha del usuario de la sesión, con el cambio de su propia contraseña (para cualquier rol)
const Perfil = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const { datos: usuario, cargando, error } = useCarga(getYo, []);

    const [actual, setActual] = useState<string>("");
    const [nueva, setNueva] = useState<string>("");
    const [repetida, setRepetida] = useState<string>("");
    const [enviando, setEnviando] = useState<boolean>(false);
    const [errorCambio, setErrorCambio] = useState<ErrorApi | null>(null);
    const [cambiada, setCambiada] = useState<boolean>(false);

    useEffect(() => {
        document.title = `${t.perfil.titulo} · Papertory`;
    }, [t]);

    const cambiar = async (e: FormEvent) => {
        e.preventDefault();
        setCambiada(false);
        if (bytesUtf8(nueva) > MAXIMO_BYTES) {
            setErrorCambio({ mensaje: t.usuarios.contrasenaLarga(MAXIMO_BYTES), campos: {} });
            return;
        }
        if (nueva !== repetida) {
            setErrorCambio({ mensaje: t.usuarios.noCoinciden, campos: {} });
            return;
        }
        setEnviando(true);
        setErrorCambio(null);
        try {
            await cambiarContrasena({ contrasenaActual: actual, nuevaContrasena: nueva });
            setActual("");
            setNueva("");
            setRepetida("");
            setCambiada(true);
        } catch (err) {
            setErrorCambio(leerError(err));
        } finally {
            setEnviando(false);
        }
    };

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.perfil.titulo}</h1>
                    <p>{t.perfil.subtitulo}</p>
                </div>
            </header>

            <Estado cargando={cargando} error={error}/>

            {usuario &&
                <section className="tarjeta">
                    <h2>{t.perfil.datos}</h2>
                    <dl className="ficha">
                        <div><dt>{t.comun.nombre}</dt><dd>{usuario.nombre}</dd></div>
                        <div><dt>{t.usuarios.correo}</dt><dd>{usuario.correo}</dd></div>
                        <div><dt>{t.usuarios.rol}</dt><dd>{t.enums.rol[usuario.rol]}</dd></div>
                    </dl>
                    <p className="texto-suave perfil-nota">
                        {esAdmin
                            ? <>{t.perfil.cambiarDatosAdmin} <Link href="/usuarios">{t.menu.usuarios}</Link>.</>
                            : t.perfil.cambiarDatosOperador}
                    </p>
                </section>
            }

            <form className="tarjeta perfil-contrasena" onSubmit={cambiar}>
                <h2>{t.perfil.cambiarContrasena}</h2>
                {cambiada && <div className="mensaje mensaje-exito">{t.perfil.contrasenaCambiada}</div>}
                <MensajeError error={errorCambio}/>

                {/* Para que el gestor de contraseñas del navegador sepa de qué cuenta es */}
                <input type="email" autoComplete="username" value={usuario?.correo ?? ""} readOnly hidden/>

                <div className="formulario">
                    <div className="campo">
                        <label htmlFor="actual">{t.perfil.contrasenaActual}</label>
                        <input id="actual" type="password" autoComplete="current-password" required
                               value={actual} onChange={(e) => setActual(e.target.value)}/>
                        <ErrorCampo error={errorCambio} campo="contrasenaActual"/>
                    </div>
                    <div className="campo">
                        <label htmlFor="nueva">{t.usuarios.nuevaContrasena}</label>
                        <input id="nueva" type="password" autoComplete="new-password" required
                               minLength={MINIMO_CARACTERES} maxLength={MAXIMO_BYTES}
                               value={nueva} onChange={(e) => setNueva(e.target.value)}/>
                        <ErrorCampo error={errorCambio} campo="nuevaContrasena"/>
                        <small>{t.usuarios.limitesContrasena(MINIMO_CARACTERES, MAXIMO_BYTES)}</small>
                    </div>
                    <div className="campo">
                        <label htmlFor="repetida">{t.usuarios.repetirContrasena}</label>
                        <input id="repetida" type="password" autoComplete="new-password" required
                               value={repetida} onChange={(e) => setRepetida(e.target.value)}/>
                    </div>
                </div>

                <div className="botones-formulario">
                    <button className="boton" type="submit" disabled={enviando}>
                        {enviando ? t.comun.guardando : t.perfil.cambiarContrasena}
                    </button>
                </div>
            </form>
        </>
    );
};

export default Perfil;

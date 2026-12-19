'use client';

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { ErrorApi, leerError } from "@/lib/errores";
import { despertarServidor } from "@/lib/api/axios";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { SelectorIdioma } from "@/components/SelectorIdioma/SelectorIdioma";
import "./page.css";
import { useIdioma } from "@/context/IdiomaContext";

const Login = () => {
    const router = useRouter();
    const { sesion, cargando, iniciarSesion } = useAuth();
    const { t } = useIdioma();

    const [correo, setCorreo] = useState<string>("");
    const [contrasena, setContrasena] = useState<string>("");
    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    useEffect(() => {
        document.title = `${t.login.titulo} · Papertory`;
    }, [t]);

    // Si el backend está dormido, empieza a arrancar mientras se escribe la contraseña
    useEffect(() => {
        despertarServidor();
    }, []);

    // Si ya hay sesión, directamente al panel
    useEffect(() => {
        if (!cargando && sesion) {
            router.replace("/");
        }
    }, [cargando, sesion, router]);

    const enviar = async (e: FormEvent) => {
        e.preventDefault();
        setEnviando(true);
        setError(null);
        try {
            await iniciarSesion(correo, contrasena);
            router.replace("/");
        } catch (err) {
            setError(leerError(err));
        } finally {
            setEnviando(false);
        }
    };

    return (
        <main className="login-pagina">
            <form className="login-tarjeta" onSubmit={enviar}>
                <div className="login-marca">
                    <span className="login-logo">P</span>
                    <div>
                        <h1>Papertory</h1>
                        <p>{t.login.lema}</p>
                    </div>
                </div>

                <MensajeError error={error}/>

                <div className="campo">
                    <label htmlFor="correo">{t.login.correo}</label>
                    <input id="correo" type="email" autoComplete="username" required
                           value={correo} onChange={(e) => setCorreo(e.target.value)}/>
                </div>
                <div className="campo">
                    <label htmlFor="contrasena">{t.login.contrasena}</label>
                    <input id="contrasena" type="password" autoComplete="current-password" required
                           value={contrasena} onChange={(e) => setContrasena(e.target.value)}/>
                </div>

                <button className="boton" type="submit" disabled={enviando}>
                    {enviando ? t.login.entrando : t.login.entrar}
                </button>

                <SelectorIdioma/>
            </form>
        </main>
    );
};

export default Login;

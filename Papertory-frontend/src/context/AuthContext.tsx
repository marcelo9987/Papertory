'use client';

import { createContext, ReactNode, useContext, useEffect, useState } from "react";
import { login as loginApi } from "@/lib/api/auth";
import { actualizarSesion, borrarSesion, guardarSesion, leerSesion, Sesion } from "@/lib/sesion";

type AuthContextType = {
    sesion: Sesion | null;
    // true mientras se lee la sesión guardada (en el primer render no se conoce)
    cargando: boolean;
    esAdmin: boolean;
    iniciarSesion: (correo: string, contrasena: string) => Promise<void>;
    cerrarSesion: () => void;
    // Actualiza el nombre mostrado si el usuario edita sus propios datos
    cambiarNombreSesion: (nombre: string) => void;
};

const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [sesion, setSesion] = useState<Sesion | null>(null);
    const [cargando, setCargando] = useState<boolean>(true);

    // localStorage solo existe en el navegador: se lee después de montar
    useEffect(() => {
        setSesion(leerSesion());
        setCargando(false);
    }, []);

    // Cierra la sesión cuando caduca el token, aunque no se haga ninguna petición
    useEffect(() => {
        if (!sesion) return;
        const temporizador = setTimeout(() => {
            borrarSesion();
            setSesion(null);
        }, sesion.expiraEn - Date.now());
        return () => clearTimeout(temporizador);
    }, [sesion]);

    const iniciarSesion = async (correo: string, contrasena: string) => {
        const respuesta = await loginApi({ correo, contrasena });
        setSesion(guardarSesion(respuesta));
    };

    const cerrarSesion = () => {
        borrarSesion();
        setSesion(null);
    };

    const cambiarNombreSesion = (nombre: string) => {
        if (sesion) setSesion(actualizarSesion(sesion, { nombre }));
    };

    return (
        <AuthContext.Provider value={{
            sesion,
            cargando,
            esAdmin: sesion?.rol === "ADMIN",
            iniciarSesion,
            cerrarSesion,
            cambiarNombreSesion,
        }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error("useAuth debe usarse dentro de AuthProvider");
    }
    return context;
};

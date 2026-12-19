'use client';

import { useEffect, useState } from "react";
import { ErrorApi, leerError } from "@/lib/errores";

// Carga datos de la API al montar el componente y cada vez que cambian las dependencias.
// Devuelve también recargar() para volver a pedirlos (por ejemplo, tras guardar un cambio).
export const useCarga = <T, >(cargar: () => Promise<T>, dependencias: unknown[] = []) => {
    const [datos, setDatos] = useState<T | null>(null);
    const [cargando, setCargando] = useState<boolean>(true);
    const [error, setError] = useState<ErrorApi | null>(null);
    const [version, setVersion] = useState<number>(0);

    useEffect(() => {
        // Si cambian las dependencias antes de que llegue la respuesta, se ignora la antigua
        let cancelado = false;
        setCargando(true);
        setError(null);
        cargar()
            .then((resultado) => {
                if (!cancelado) setDatos(resultado);
            })
            .catch((err) => {
                if (!cancelado) setError(leerError(err));
            })
            .finally(() => {
                if (!cancelado) setCargando(false);
            });
        return () => {
            cancelado = true;
        };
    }, [...dependencias, version]);

    const recargar = () => setVersion((previa) => previa + 1);

    return { datos, cargando, error, recargar };
};

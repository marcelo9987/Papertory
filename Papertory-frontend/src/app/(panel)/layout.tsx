'use client';

import { ReactNode, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { Menu } from "@/components/Menu/Menu";
import "./panel.css";
import { useIdioma } from "@/context/IdiomaContext";

// Layout de todas las pantallas que requieren sesión. Sin sesión, redirige al login.
const PanelLayout = ({ children }: { children: ReactNode }) => {
    const router = useRouter();
    const { sesion, cargando } = useAuth();
    const { t } = useIdioma();

    useEffect(() => {
        if (!cargando && !sesion) {
            router.replace("/login");
        }
    }, [cargando, sesion, router]);

    if (cargando || !sesion) {
        return <div className="panel-cargando">{t.comun.cargando}</div>;
    }

    return (
        <div className="panel">
            <Menu/>
            <main className="panel-contenido">{children}</main>
        </div>
    );
};

export default PanelLayout;

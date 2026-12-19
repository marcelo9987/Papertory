'use client';

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { NOMBRE_ROL } from "@/lib/formato";
import "./Menu.css";

const ENLACES = [
    { href: "/", texto: "Inicio" },
    { href: "/productos", texto: "Productos" },
    { href: "/existencias", texto: "Existencias" },
    { href: "/movimientos", texto: "Movimientos" },
    { href: "/informes", texto: "Informes" },
];

// Solo visibles para administradores
const ENLACES_ADMIN = [
    { href: "/proveedores", texto: "Proveedores" },
    { href: "/localizaciones", texto: "Localizaciones" },
    { href: "/eventos", texto: "Eventos" },
    { href: "/usuarios", texto: "Usuarios" },
];

export const Menu = () => {
    const ruta = usePathname();
    const { sesion, esAdmin, cerrarSesion } = useAuth();
    const enlaces = esAdmin ? [...ENLACES, ...ENLACES_ADMIN] : ENLACES;

    // "/" solo está activo en el inicio; el resto, también en sus subpáginas
    const estaActivo = (href: string) =>
        href === "/" ? ruta === "/" : ruta === href || ruta.startsWith(`${href}/`);

    return (
        <aside className="menu">
            <Link href="/" className="menu-marca">
                <span className="menu-logo">P</span>
                Papertory
            </Link>

            <nav className="menu-enlaces">
                {enlaces.map((enlace) => (
                    <Link key={enlace.href} href={enlace.href}
                          className={estaActivo(enlace.href) ? "activo" : ""}>
                        {enlace.texto}
                    </Link>
                ))}
            </nav>

            {sesion &&
                <div className="menu-usuario">
                    <strong>{sesion.nombre}</strong>
                    <span>{NOMBRE_ROL[sesion.rol]}</span>
                    <button className="boton-secundario boton-pequeno" onClick={cerrarSesion}>
                        Cerrar sesión
                    </button>
                </div>
            }
        </aside>
    );
};

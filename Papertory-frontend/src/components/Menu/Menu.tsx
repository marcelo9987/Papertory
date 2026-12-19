'use client';

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { useIdioma } from "@/context/IdiomaContext";
import { Textos } from "@/i18n";
import { SelectorIdioma } from "@/components/SelectorIdioma/SelectorIdioma";
import "./Menu.css";

type Enlace = { href: string, texto: keyof Textos["menu"] };

const ENLACES: Enlace[] = [
    { href: "/", texto: "inicio" },
    { href: "/productos", texto: "productos" },
    { href: "/existencias", texto: "existencias" },
    { href: "/movimientos", texto: "movimientos" },
    { href: "/informes", texto: "informes" },
];

// Solo visibles para administradores
const ENLACES_ADMIN: Enlace[] = [
    { href: "/proveedores", texto: "proveedores" },
    { href: "/localizaciones", texto: "localizaciones" },
    { href: "/eventos", texto: "eventos" },
    { href: "/usuarios", texto: "usuarios" },
];

export const Menu = () => {
    const ruta = usePathname();
    const { sesion, esAdmin, cerrarSesion } = useAuth();
    const { t } = useIdioma();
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
                        {t.menu[enlace.texto]}
                    </Link>
                ))}
            </nav>

            {sesion &&
                <div className="menu-usuario">
                    <Link href="/perfil" title={t.perfil.titulo}
                          className={`menu-perfil ${estaActivo("/perfil") ? "activo" : ""}`}>
                        {sesion.nombre}
                    </Link>
                    <span>{t.enums.rol[sesion.rol]}</span>
                    <SelectorIdioma/>
                    <button className="boton-secundario boton-pequeno" onClick={cerrarSesion}>
                        {t.menu.cerrarSesion}
                    </button>
                </div>
            }
        </aside>
    );
};

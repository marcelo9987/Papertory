'use client';

import { useEffect, useState } from "react";
import { useAuth } from "@/context/AuthContext";
import { eliminarProveedor, getProveedores } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { Estado } from "@/components/Estado/Estado";
import { ProveedorDialogo } from "@/components/ProveedorDialogo/ProveedorDialogo";
import { Proveedor } from "@/types";
import { MensajeConGato, MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

// Qué diálogo está abierto: ninguno, alta de proveedor o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", proveedor: Proveedor } | null;

const Proveedores = () => {
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: proveedores, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getProveedores() : []), [esAdmin]);

    useEffect(() => {
        document.title = `${t.proveedores.titulo} · Papertory`;
    }, [t]);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>{t.proveedores.titulo}</h1></header>
                <MensajeConGato estado={403} mensaje={t.proveedores.soloAdmin}/>
            </>
        );
    }

    const alGuardar = (guardado: Proveedor) => {
        const editado = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editado ? t.proveedores.guardado(guardado.nombre) : t.proveedores.creado(guardado.nombre));
        recargar();
    };

    const eliminar = async (proveedor: Proveedor) => {
        if (!confirm(t.proveedores.confirmarEliminar(proveedor.nombre))) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarProveedor(proveedor.idProveedor);
            setAviso(t.proveedores.eliminado(proveedor.nombre));
            recargar();
        } catch (err) {
            setErrorAccion(leerError(err));
        } finally {
            setOcupado(false);
        }
    };

    const texto = busqueda.trim().toLowerCase();
    const visibles = (proveedores ?? []).filter((proveedor) =>
        [proveedor.nombre, proveedor.vatid, proveedor.email, proveedor.pais]
            .some((valor) => valor.toLowerCase().includes(texto)));

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.proveedores.titulo}</h1>
                    <p>{t.proveedores.subtitulo}</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>{t.proveedores.nuevo}</button>
            </header>

            <div className="filtros">
                <label>
                    {t.comun.buscar}
                    <input placeholder={t.proveedores.buscarPlaceholder} value={busqueda}
                           onChange={(e) => setBusqueda(e.target.value)}/>
                </label>
            </div>

            {aviso && <div className="mensaje mensaje-exito">{aviso}</div>}
            <MensajeError error={errorAccion}/>
            <Estado cargando={cargando} error={error}/>

            {proveedores &&
                <div className="tarjeta contenedor-tabla">
                    {visibles.length === 0
                        ? <p className="texto-suave">
                            {proveedores.length === 0
                                ? t.proveedores.ninguno
                                : t.proveedores.sinCoincidencias}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>{t.comun.nombre}</th>
                                <th>{t.proveedores.vatid}</th>
                                <th>{t.proveedores.pais}</th>
                                <th>{t.proveedores.contacto}</th>
                                <th className="numero">{t.comun.acciones}</th>
                            </tr>
                            </thead>
                            <tbody>
                            {visibles.map((proveedor) => (
                                <tr key={proveedor.idProveedor}>
                                    <td>
                                        <strong>{proveedor.nombre}</strong>
                                        <br/><span className="texto-suave">{proveedor.direccion}</span>
                                    </td>
                                    <td>{proveedor.vatid}</td>
                                    <td>{proveedor.pais}</td>
                                    <td>
                                        <a href={`mailto:${proveedor.email}`}>{proveedor.email}</a>
                                        <br/><span className="texto-suave">{proveedor.telefono}</span>
                                    </td>
                                    <td>
                                        <div className="acciones acciones-fila">
                                            <button className="boton-secundario boton-pequeno"
                                                    onClick={() => setDialogo({ tipo: "editar", proveedor })}>
                                                {t.comun.editar}
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(proveedor)}>
                                                {t.comun.eliminar}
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
                <ProveedorDialogo
                    // La key fuerza un formulario limpio al pasar de un proveedor a otro
                    key={dialogo.tipo === "editar" ? dialogo.proveedor.idProveedor : "nuevo"}
                    proveedor={dialogo.tipo === "editar" ? dialogo.proveedor : undefined}
                    onCerrar={() => setDialogo(null)}
                    onGuardado={alGuardar}
                />
            }
        </>
    );
};

export default Proveedores;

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

// Qué diálogo está abierto: ninguno, alta de proveedor o edición de uno concreto
type Dialogo = { tipo: "nuevo" } | { tipo: "editar", proveedor: Proveedor } | null;

const Proveedores = () => {
    const { esAdmin } = useAuth();
    const [busqueda, setBusqueda] = useState<string>("");
    const [dialogo, setDialogo] = useState<Dialogo>(null);
    const [aviso, setAviso] = useState<string | null>(null);
    const [errorAccion, setErrorAccion] = useState<ErrorApi | null>(null);
    const [ocupado, setOcupado] = useState<boolean>(false);

    const { datos: proveedores, cargando, error, recargar } =
        useCarga(async () => (esAdmin ? getProveedores() : []), [esAdmin]);

    useEffect(() => {
        document.title = "Proveedores · Papertory";
    }, []);

    if (!esAdmin) {
        return (
            <>
                <header className="cabecera-pagina"><h1>Proveedores</h1></header>
                <MensajeConGato estado={403} mensaje="Solo un administrador puede gestionar proveedores."/>
            </>
        );
    }

    const alGuardar = (guardado: Proveedor) => {
        const editado = dialogo?.tipo === "editar";
        setDialogo(null);
        setErrorAccion(null);
        setAviso(editado
            ? `Se han guardado los cambios de "${guardado.nombre}".`
            : `Se ha creado el proveedor "${guardado.nombre}".`);
        recargar();
    };

    const eliminar = async (proveedor: Proveedor) => {
        if (!confirm(`¿Eliminar el proveedor "${proveedor.nombre}"?\n\n`
            + "Solo se puede eliminar si no ha suministrado ningún lote.")) return;
        setOcupado(true);
        setErrorAccion(null);
        setAviso(null);
        try {
            await eliminarProveedor(proveedor.idProveedor);
            setAviso(`Se ha eliminado el proveedor "${proveedor.nombre}".`);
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
                    <h1>Proveedores</h1>
                    <p>Empresas que suministran la mercancía de los lotes</p>
                </div>
                <button className="boton" onClick={() => setDialogo({ tipo: "nuevo" })}>Nuevo proveedor</button>
            </header>

            <div className="filtros">
                <label>
                    Buscar
                    <input placeholder="Nombre, VAT ID, email o país" value={busqueda}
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
                                ? "Todavía no hay proveedores. Crea uno para poder registrar recepciones de mercancía."
                                : "No hay proveedores que coincidan con la búsqueda."}
                        </p>
                        : <table className="tabla">
                            <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>VAT ID</th>
                                <th>País</th>
                                <th>Contacto</th>
                                <th className="numero">Acciones</th>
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
                                                Editar
                                            </button>
                                            <button className="boton-peligro boton-pequeno" disabled={ocupado}
                                                    onClick={() => eliminar(proveedor)}>
                                                Eliminar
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

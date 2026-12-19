'use client';

import { useState } from "react";
import { actualizarProveedor, crearProveedor } from "@/lib/api/catalogos";
import { ErrorApi, leerError } from "@/lib/errores";
import { Dialogo, ErrorCampo } from "@/components/Dialogo/Dialogo";
import { GuardarProveedor, Proveedor } from "@/types";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    // Si se pasa, el diálogo edita ese proveedor; si no, crea uno nuevo
    proveedor?: Proveedor;
    onCerrar: () => void;
    onGuardado: (proveedor: Proveedor) => void;
};

// Ventana modal para crear o editar un proveedor
export const ProveedorDialogo = ({ proveedor, onCerrar, onGuardado }: Props) => {
    const editando = proveedor !== undefined;
    const { t } = useIdioma();

    const [datos, setDatos] = useState<GuardarProveedor>({
        nombre: proveedor?.nombre ?? "",
        vatid: proveedor?.vatid ?? "",
        pais: proveedor?.pais ?? "",
        email: proveedor?.email ?? "",
        telefono: proveedor?.telefono ?? "",
        direccion: proveedor?.direccion ?? "",
    });
    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    // Devuelve el manejador onChange de un campo del formulario
    const cambiar = (campo: keyof GuardarProveedor) =>
        (e: { target: { value: string } }) => setDatos((previos) => ({ ...previos, [campo]: e.target.value }));

    const guardar = async () => {
        setEnviando(true);
        setError(null);
        try {
            const guardado = editando
                ? await actualizarProveedor(proveedor.idProveedor, datos)
                : await crearProveedor(datos);
            onGuardado(guardado);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    return (
        <Dialogo titulo={editando ? t.proveedores.tituloEditar : t.proveedores.tituloNuevo}
                 error={error} enviando={enviando}
                 textoGuardar={editando ? t.comun.guardarCambios : t.proveedores.crear}
                 onGuardar={guardar} onCerrar={onCerrar}>
            <div className="campo campo-ancho">
                <label htmlFor="nombre">{t.comun.nombre}</label>
                <input id="nombre" required maxLength={100} value={datos.nombre}
                       onChange={cambiar("nombre")}/>
                <ErrorCampo error={error} campo="nombre"/>
            </div>
            <div className="campo">
                <label htmlFor="vatid">{t.proveedores.vatid}</label>
                <input id="vatid" required maxLength={30} value={datos.vatid} placeholder={t.proveedores.ejemploVatid}
                       onChange={cambiar("vatid")}/>
                <ErrorCampo error={error} campo="vatid"/>
                <small>{t.proveedores.ayudaVatid}</small>
            </div>
            <div className="campo">
                <label htmlFor="pais">{t.proveedores.pais}</label>
                <input id="pais" required maxLength={100} value={datos.pais}
                       onChange={cambiar("pais")}/>
                <ErrorCampo error={error} campo="pais"/>
            </div>
            <div className="campo">
                <label htmlFor="email">{t.proveedores.email}</label>
                <input id="email" type="email" required maxLength={254} value={datos.email}
                       onChange={cambiar("email")}/>
                <ErrorCampo error={error} campo="email"/>
            </div>
            <div className="campo">
                <label htmlFor="telefono">{t.proveedores.telefono}</label>
                <input id="telefono" type="tel" required maxLength={30} value={datos.telefono}
                       onChange={cambiar("telefono")}/>
                <ErrorCampo error={error} campo="telefono"/>
            </div>
            <div className="campo campo-ancho">
                <label htmlFor="direccion">{t.proveedores.direccion}</label>
                <input id="direccion" required maxLength={255} value={datos.direccion}
                       onChange={cambiar("direccion")}/>
                <ErrorCampo error={error} campo="direccion"/>
            </div>
        </Dialogo>
    );
};

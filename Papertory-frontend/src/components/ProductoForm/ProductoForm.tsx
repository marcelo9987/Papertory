'use client';

import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import {
    actualizarMaterialPromocional,
    actualizarMerchandising,
    crearMaterialPromocional,
    crearMerchandising,
} from "@/lib/api/productos";
import { ErrorApi, leerError } from "@/lib/errores";
import { ColorMerchandising, Producto, TipoProducto } from "@/types";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    // Si se pasa, el formulario edita ese producto; si no, crea uno nuevo
    producto?: Producto;
};

// Los <input> trabajan con texto: se convierte a número al enviar
const texto = (valor: number | string | null | undefined) => (valor == null ? "" : String(valor));

export const ProductoForm = ({ producto }: Props) => {
    const router = useRouter();
    const { t } = useIdioma();
    const editando = producto !== undefined;

    const [tipoProducto, setTipoProducto] = useState<TipoProducto>(producto?.tipoProducto ?? "MATERIAL_PROMOCIONAL");
    const [nombre, setNombre] = useState<string>(texto(producto?.nombre));
    const [codigo, setCodigo] = useState<string>(texto(producto?.codigo));
    const [descripcion, setDescripcion] = useState<string>(texto(producto?.descripcion));
    // Material promocional
    const [tipoMaterial, setTipoMaterial] = useState<string>(texto(producto?.tipoMaterial));
    const [ancho, setAncho] = useState<string>(texto(producto?.ancho));
    const [alto, setAlto] = useState<string>(texto(producto?.alto));
    // Merchandising
    const [talla, setTalla] = useState<string>(texto(producto?.talla));
    const [color, setColor] = useState<ColorMerchandising>(producto?.color ?? "BLANCO");
    const [precio, setPrecio] = useState<string>(texto(producto?.precio));
    const [iva, setIva] = useState<string>(texto(producto?.iva ?? 21));

    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const guardar = async (e: FormEvent) => {
        e.preventDefault();
        setEnviando(true);
        setError(null);
        try {
            let guardado: Producto;
            if (tipoProducto === "MATERIAL_PROMOCIONAL") {
                const datos = {
                    nombre, codigo, descripcion,
                    tipo: tipoMaterial,
                    ancho: Number(ancho),
                    alto: Number(alto),
                };
                guardado = editando
                    ? await actualizarMaterialPromocional(producto.idProducto, datos)
                    : await crearMaterialPromocional(datos);
            } else {
                const datos = {
                    nombre, codigo, descripcion,
                    talla: talla.trim() === "" ? null : talla,
                    color,
                    precio: Number(precio),
                    iva: Number(iva),
                };
                guardado = editando
                    ? await actualizarMerchandising(producto.idProducto, datos)
                    : await crearMerchandising(datos);
            }
            router.push(`/productos/${guardado.idProducto}`);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    // Mensaje de validación del backend para un campo concreto
    const errorDe = (campo: string) =>
        error?.campos[campo] && <small className="error-campo">{error.campos[campo]}</small>;

    return (
        <form className="tarjeta" onSubmit={guardar}>
            <MensajeError error={error}/>

            <div className="formulario">
                <div className="campo">
                    <label htmlFor="tipoProducto">{t.productos.tipoProducto}</label>
                    {/* El tipo no se puede cambiar una vez creado (lo impide la base de datos) */}
                    <select id="tipoProducto" value={tipoProducto} disabled={editando}
                            onChange={(e) => setTipoProducto(e.target.value as TipoProducto)}>
                        {Object.entries(t.enums.tipoProducto).map(([valor, nombreTipo]) => (
                            <option key={valor} value={valor}>{nombreTipo}</option>
                        ))}
                    </select>
                </div>
                <div className="campo">
                    <label htmlFor="codigo">{t.comun.codigo}</label>
                    <input id="codigo" required maxLength={50} value={codigo}
                           onChange={(e) => setCodigo(e.target.value)}/>
                    {errorDe("codigo")}
                </div>
                <div className="campo">
                    <label htmlFor="nombre">{t.comun.nombre}</label>
                    <input id="nombre" required maxLength={100} value={nombre}
                           onChange={(e) => setNombre(e.target.value)}/>
                    {errorDe("nombre")}
                </div>
                <div className="campo campo-ancho">
                    <label htmlFor="descripcion">{t.comun.descripcion}</label>
                    <textarea id="descripcion" required maxLength={200} rows={2} value={descripcion}
                              onChange={(e) => setDescripcion(e.target.value)}/>
                    {errorDe("descripcion")}
                </div>

                {tipoProducto === "MATERIAL_PROMOCIONAL"
                    ? <>
                        <div className="campo">
                            <label htmlFor="tipoMaterial">{t.productos.tipoMaterial}</label>
                            <input id="tipoMaterial" required maxLength={50} placeholder={t.productos.ejemploMaterial}
                                   value={tipoMaterial} onChange={(e) => setTipoMaterial(e.target.value)}/>
                            {errorDe("tipo")}
                        </div>
                        <div className="campo">
                            <label htmlFor="ancho">{t.productos.anchoMm}</label>
                            <input id="ancho" type="number" required min="0.01" step="0.01" value={ancho}
                                   onChange={(e) => setAncho(e.target.value)}/>
                            {errorDe("ancho")}
                        </div>
                        <div className="campo">
                            <label htmlFor="alto">{t.productos.altoMm}</label>
                            <input id="alto" type="number" required min="0.01" step="0.01" value={alto}
                                   onChange={(e) => setAlto(e.target.value)}/>
                            {errorDe("alto")}
                        </div>
                    </>
                    : <>
                        <div className="campo">
                            <label htmlFor="talla">{t.productos.tallaOpcional}</label>
                            <input id="talla" maxLength={20} value={talla}
                                   onChange={(e) => setTalla(e.target.value)}/>
                            {errorDe("talla")}
                        </div>
                        <div className="campo">
                            <label htmlFor="color">{t.productos.color}</label>
                            <select id="color" value={color}
                                    onChange={(e) => setColor(e.target.value as ColorMerchandising)}>
                                {Object.entries(t.enums.color).map(([valor, nombreColor]) => (
                                    <option key={valor} value={valor}>{nombreColor}</option>
                                ))}
                            </select>
                        </div>
                        <div className="campo">
                            <label htmlFor="precio">{t.productos.precioEur}</label>
                            <input id="precio" type="number" required min="0" step="0.01" value={precio}
                                   onChange={(e) => setPrecio(e.target.value)}/>
                            {errorDe("precio")}
                        </div>
                        <div className="campo">
                            <label htmlFor="iva">{t.productos.ivaPct}</label>
                            <input id="iva" type="number" required min="0" max="100" step="0.01" value={iva}
                                   onChange={(e) => setIva(e.target.value)}/>
                            {errorDe("iva")}
                        </div>
                    </>
                }

                <div className="botones-formulario">
                    <button className="boton" type="submit" disabled={enviando}>
                        {enviando ? t.comun.guardando : editando ? t.comun.guardarCambios : t.productos.crear}
                    </button>
                    <button className="boton-secundario" type="button" onClick={() => router.back()}>
                        {t.comun.cancelar}
                    </button>
                </div>
            </div>
        </form>
    );
};

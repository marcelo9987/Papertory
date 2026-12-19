'use client';

import { FormEvent, Suspense, useEffect, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { registrarRecepcion } from "@/lib/api/existencias";
import { getLocalizaciones, getProveedores } from "@/lib/api/catalogos";
import { getProductos } from "@/lib/api/productos";
import { ErrorApi, leerError } from "@/lib/errores";
import { useCarga } from "@/lib/useCarga";
import { hoy } from "@/lib/formato";
import { Estado } from "@/components/Estado/Estado";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

const FormularioRecepcion = () => {
    const router = useRouter();
    const { esAdmin } = useAuth();
    const { t } = useIdioma();
    // Desde el detalle de un producto se llega con ?idProducto=N
    const parametros = useSearchParams();

    const productos = useCarga(() => getProductos({ soloActivos: true }));
    const localizaciones = useCarga(() => getLocalizaciones());
    const proveedores = useCarga(() => getProveedores());

    const [idProducto, setIdProducto] = useState<string>(parametros.get("idProducto") ?? "");
    const [idLocalizacion, setIdLocalizacion] = useState<string>("");
    const [idProveedor, setIdProveedor] = useState<string>("");
    const [fechaEntrada, setFechaEntrada] = useState<string>(hoy());
    const [fechaApertura, setFechaApertura] = useState<string>("");
    const [cantidad, setCantidad] = useState<string>("");

    const [enviando, setEnviando] = useState<boolean>(false);
    const [error, setError] = useState<ErrorApi | null>(null);

    const guardar = async (e: FormEvent) => {
        e.preventDefault();
        setEnviando(true);
        setError(null);
        try {
            const existencia = await registrarRecepcion({
                idProducto: Number(idProducto),
                idLocalizacion: Number(idLocalizacion),
                idProveedor: Number(idProveedor),
                fechaEntrada: fechaEntrada || null,
                fechaApertura: fechaApertura || null,
                cantidadInicial: Number(cantidad),
            });
            router.push(`/existencias/${existencia.idExistencia}`);
        } catch (err) {
            setError(leerError(err));
            setEnviando(false);
        }
    };

    const errorDe = (campo: string) =>
        error?.campos[campo] && <small className="error-campo">{error.campos[campo]}</small>;

    const cargando = productos.cargando || localizaciones.cargando || proveedores.cargando;
    const errorCarga = productos.error ?? localizaciones.error ?? proveedores.error;
    const faltanDatos = !cargando && !errorCarga &&
        (localizaciones.datos?.length === 0 || proveedores.datos?.length === 0);

    return (
        <>
            <Estado cargando={cargando} error={errorCarga}/>

            {faltanDatos &&
                <div className="mensaje mensaje-error">
                    {t.recepcion.faltanDatos}{" "}
                    {esAdmin
                        ? <>{t.recepcion.altaEn} <Link href="/localizaciones">{t.menu.localizaciones}</Link>{" "}
                            {t.recepcion.y} <Link href="/proveedores">{t.menu.proveedores}</Link>.</>
                        : t.recepcion.pideAdmin}
                </div>
            }

            {!cargando && !errorCarga &&
                <form className="tarjeta" onSubmit={guardar}>
                    <MensajeError error={error}/>

                    <div className="formulario">
                        <div className="campo">
                            <label htmlFor="producto">{t.comun.producto}</label>
                            <select id="producto" required value={idProducto}
                                    onChange={(e) => setIdProducto(e.target.value)}>
                                <option value="">{t.recepcion.seleccionaProducto}</option>
                                {productos.datos?.map((p) => (
                                    <option key={p.idProducto} value={p.idProducto}>{p.codigo} · {p.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idProducto")}
                        </div>
                        <div className="campo">
                            <label htmlFor="localizacion">{t.comun.localizacion}</label>
                            <select id="localizacion" required value={idLocalizacion}
                                    onChange={(e) => setIdLocalizacion(e.target.value)}>
                                <option value="">{t.recepcion.seleccionaLocalizacion}</option>
                                {localizaciones.datos?.map((l) => (
                                    <option key={l.idLocalizacion} value={l.idLocalizacion}>{l.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idLocalizacion")}
                        </div>
                        <div className="campo">
                            <label htmlFor="proveedor">{t.comun.proveedor}</label>
                            <select id="proveedor" required value={idProveedor}
                                    onChange={(e) => setIdProveedor(e.target.value)}>
                                <option value="">{t.recepcion.seleccionaProveedor}</option>
                                {proveedores.datos?.map((p) => (
                                    <option key={p.idProveedor} value={p.idProveedor}>{p.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idProveedor")}
                        </div>
                        <div className="campo">
                            <label htmlFor="cantidad">{t.recepcion.cantidadRecibida}</label>
                            <input id="cantidad" type="number" required min={1} step={1} value={cantidad}
                                   onChange={(e) => setCantidad(e.target.value)}/>
                            {errorDe("cantidadInicial")}
                        </div>
                        <div className="campo">
                            <label htmlFor="fechaEntrada">{t.existencias.fechaEntrada}</label>
                            <input id="fechaEntrada" type="date" max={hoy()} value={fechaEntrada}
                                   onChange={(e) => setFechaEntrada(e.target.value)}/>
                            {errorDe("fechaEntrada")}
                        </div>
                        <div className="campo">
                            <label htmlFor="fechaApertura">{t.recepcion.fechaAperturaOpcional}</label>
                            <input id="fechaApertura" type="date" min={fechaEntrada} max={hoy()} value={fechaApertura}
                                   onChange={(e) => setFechaApertura(e.target.value)}/>
                            <small>{t.recepcion.ayudaApertura}</small>
                            {errorDe("fechaApertura")}
                        </div>

                        <div className="botones-formulario">
                            <button className="boton" type="submit" disabled={enviando || faltanDatos}>
                                {enviando ? t.comun.guardando : t.recepcion.registrar}
                            </button>
                            <button className="boton-secundario" type="button" onClick={() => router.back()}>
                                {t.comun.cancelar}
                            </button>
                        </div>
                    </div>
                </form>
            }
        </>
    );
};

const NuevaExistencia = () => {
    const { t } = useIdioma();

    useEffect(() => {
        document.title = `${t.recepcion.titulo} · Papertory`;
    }, [t]);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>{t.recepcion.titulo}</h1>
                    <p>{t.recepcion.subtitulo}</p>
                </div>
            </header>
            {/* useSearchParams necesita un Suspense alrededor para poder compilar la página */}
            <Suspense fallback={<div className="mensaje">{t.comun.cargando}</div>}>
                <FormularioRecepcion/>
            </Suspense>
        </>
    );
};

export default NuevaExistencia;

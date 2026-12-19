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

const FormularioRecepcion = () => {
    const router = useRouter();
    const { esAdmin } = useAuth();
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
                    Antes de registrar una recepción tiene que existir al menos una localización y un proveedor.{" "}
                    {esAdmin
                        ? <>Puedes darlos de alta en <Link href="/localizaciones">Localizaciones</Link> y{" "}
                            <Link href="/proveedores">Proveedores</Link>.</>
                        : "Pide a un administrador que los dé de alta."}
                </div>
            }

            {!cargando && !errorCarga &&
                <form className="tarjeta" onSubmit={guardar}>
                    <MensajeError error={error}/>

                    <div className="formulario">
                        <div className="campo">
                            <label htmlFor="producto">Producto</label>
                            <select id="producto" required value={idProducto}
                                    onChange={(e) => setIdProducto(e.target.value)}>
                                <option value="">Selecciona un producto</option>
                                {productos.datos?.map((p) => (
                                    <option key={p.idProducto} value={p.idProducto}>{p.codigo} · {p.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idProducto")}
                        </div>
                        <div className="campo">
                            <label htmlFor="localizacion">Localización</label>
                            <select id="localizacion" required value={idLocalizacion}
                                    onChange={(e) => setIdLocalizacion(e.target.value)}>
                                <option value="">Selecciona una localización</option>
                                {localizaciones.datos?.map((l) => (
                                    <option key={l.idLocalizacion} value={l.idLocalizacion}>{l.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idLocalizacion")}
                        </div>
                        <div className="campo">
                            <label htmlFor="proveedor">Proveedor</label>
                            <select id="proveedor" required value={idProveedor}
                                    onChange={(e) => setIdProveedor(e.target.value)}>
                                <option value="">Selecciona un proveedor</option>
                                {proveedores.datos?.map((p) => (
                                    <option key={p.idProveedor} value={p.idProveedor}>{p.nombre}</option>
                                ))}
                            </select>
                            {errorDe("idProveedor")}
                        </div>
                        <div className="campo">
                            <label htmlFor="cantidad">Cantidad recibida</label>
                            <input id="cantidad" type="number" required min={1} step={1} value={cantidad}
                                   onChange={(e) => setCantidad(e.target.value)}/>
                            {errorDe("cantidadInicial")}
                        </div>
                        <div className="campo">
                            <label htmlFor="fechaEntrada">Fecha de entrada</label>
                            <input id="fechaEntrada" type="date" max={hoy()} value={fechaEntrada}
                                   onChange={(e) => setFechaEntrada(e.target.value)}/>
                            {errorDe("fechaEntrada")}
                        </div>
                        <div className="campo">
                            <label htmlFor="fechaApertura">Fecha de apertura (opcional)</label>
                            <input id="fechaApertura" type="date" min={fechaEntrada} max={hoy()} value={fechaApertura}
                                   onChange={(e) => setFechaApertura(e.target.value)}/>
                            <small>Cuándo se abrió el paquete. Se puede indicar más tarde.</small>
                            {errorDe("fechaApertura")}
                        </div>

                        <div className="botones-formulario">
                            <button className="boton" type="submit" disabled={enviando || faltanDatos}>
                                {enviando ? "Guardando..." : "Registrar recepción"}
                            </button>
                            <button className="boton-secundario" type="button" onClick={() => router.back()}>
                                Cancelar
                            </button>
                        </div>
                    </div>
                </form>
            }
        </>
    );
};

const NuevaExistencia = () => {
    useEffect(() => {
        document.title = "Recepción de mercancía · Papertory";
    }, []);

    return (
        <>
            <header className="cabecera-pagina">
                <div>
                    <h1>Recepción de mercancía</h1>
                    <p>Da de alta un lote nuevo de un producto en una localización</p>
                </div>
            </header>
            {/* useSearchParams necesita un Suspense alrededor para poder compilar la página */}
            <Suspense fallback={<div className="mensaje">Cargando...</div>}>
                <FormularioRecepcion/>
            </Suspense>
        </>
    );
};

export default NuevaExistencia;

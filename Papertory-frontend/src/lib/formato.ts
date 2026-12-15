import { ColorMerchandising, RolUsuario, TipoMovimiento, TipoProducto } from "@/types";

export const NOMBRE_TIPO_PRODUCTO: Record<TipoProducto, string> = {
    MATERIAL_PROMOCIONAL: "Material promocional",
    MERCHANDISING: "Merchandising",
};

export const NOMBRE_TIPO_MOVIMIENTO: Record<TipoMovimiento, string> = {
    SALIDA: "Salida",
    DEVOLUCION: "Devolución",
    PERDIDA: "Pérdida",
    AJUSTE_ENTRADA: "Ajuste de entrada",
    AJUSTE_SALIDA: "Ajuste de salida",
};

export const NOMBRE_ROL: Record<RolUsuario, string> = {
    ADMIN: "Administrador",
    OPERADOR: "Operador",
};

export const NOMBRE_COLOR: Record<ColorMerchandising, string> = {
    BLANCO: "Blanco",
    NEGRO: "Negro",
    AZUL: "Azul",
    ROJO: "Rojo",
    VERDE: "Verde",
    AMARILLO: "Amarillo",
    GRIS: "Gris",
};

// Movimientos que suman unidades a la existencia
export const esIncremento = (tipo: TipoMovimiento) => tipo === "DEVOLUCION" || tipo === "AJUSTE_ENTRADA";

// "2026-12-15" -> "15/12/2026" (sin pasar por Date para evitar desfases de zona horaria)
export const formatearFecha = (fecha: string | null | undefined) => {
    if (!fecha) return "—";
    const [anio, mes, dia] = fecha.split("-");
    return `${dia}/${mes}/${anio}`;
};

// Fecha de hoy en formato "AAAA-MM-DD", para los <input type="date">
export const hoy = () => {
    const ahora = new Date();
    const mes = String(ahora.getMonth() + 1).padStart(2, "0");
    const dia = String(ahora.getDate()).padStart(2, "0");
    return `${ahora.getFullYear()}-${mes}-${dia}`;
};

export const formatearNumero = (valor: number | null | undefined) =>
    valor == null ? "—" : valor.toLocaleString("es-ES");

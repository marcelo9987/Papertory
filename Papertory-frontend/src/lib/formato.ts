import { TipoMovimiento } from "@/types";

// Los nombres de los enumerados (t.enums) y formatearNumero (useIdioma) dependen del idioma:
// están en src/i18n y en IdiomaContext.

// Movimientos que suman unidades a la existencia
export const esIncremento = (tipo: TipoMovimiento) => tipo === "DEVOLUCION" || tipo === "AJUSTE_ENTRADA";

// "2026-12-15" -> "15/12/2026" (sin pasar por Date para evitar desfases de zona horaria).
// Es el mismo formato en los tres idiomas (es-ES, gl-ES y en-GB).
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

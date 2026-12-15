import { api } from "@/lib/api/axios";
import { CrearExistencia, Existencia, Movimiento } from "@/types";

// El backend solo admite un filtro a la vez
export type FiltroExistencias = { idProducto?: number; idLocalizacion?: number };

export const getExistencias = async (filtro: FiltroExistencias = {}) =>
    (await api.get<Existencia[]>("/existencias", { params: filtro })).data;

export const getExistencia = async (id: number) =>
    (await api.get<Existencia>(`/existencias/${id}`)).data;

export const getMovimientosExistencia = async (id: number) =>
    (await api.get<Movimiento[]>(`/existencias/${id}/movimientos`)).data;

// Recepción de mercancía: crea una existencia (lote) nueva
export const registrarRecepcion = async (datos: CrearExistencia) =>
    (await api.post<Existencia>("/existencias", datos)).data;

export const registrarApertura = async (id: number, fechaApertura: string) =>
    (await api.patch<Existencia>(`/existencias/${id}/apertura`, { fechaApertura })).data;

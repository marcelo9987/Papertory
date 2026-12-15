import { api } from "@/lib/api/axios";
import { Movimiento, RegistrarAjuste, RegistrarMovimiento } from "@/types";

// El backend solo admite un filtro a la vez
export type FiltroMovimientos = { idExistencia?: number; idEvento?: number; idUsuario?: number };

export const getMovimientos = async (filtro: FiltroMovimientos = {}) =>
    (await api.get<Movimiento[]>("/movimientos", { params: filtro })).data;

export const getMovimiento = async (id: number) =>
    (await api.get<Movimiento>(`/movimientos/${id}`)).data;

export const registrarMovimiento = async (datos: RegistrarMovimiento) =>
    (await api.post<Movimiento>("/movimientos", datos)).data;

// Corrige un movimiento (son inmutables) con un ajuste de entrada o de salida
export const registrarAjuste = async (datos: RegistrarAjuste) =>
    (await api.post<Movimiento>("/movimientos/ajustes", datos)).data;

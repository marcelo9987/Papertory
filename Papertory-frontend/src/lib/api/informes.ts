import { api } from "@/lib/api/axios";
import {
    InformeConsumoEvento,
    InformeMovimientos,
    InformeStockLocalizacion,
    InformeStockProducto,
    TipoProducto,
} from "@/types";

export type Periodo = { desde?: string; hasta?: string };

export const getInformeStock = async (filtro: { tipo?: TipoProducto; soloActivos?: boolean } = {}) =>
    (await api.get<InformeStockProducto[]>("/informes/stock", { params: filtro })).data;

export const getInformeStockBajo = async (umbral: number) =>
    (await api.get<InformeStockProducto[]>("/informes/stock-bajo", { params: { umbral } })).data;

export const getInformeLocalizaciones = async () =>
    (await api.get<InformeStockLocalizacion[]>("/informes/localizaciones")).data;

export const getInformeMovimientos = async (periodo: Periodo = {}) =>
    (await api.get<InformeMovimientos>("/informes/movimientos", { params: periodo })).data;

export const getInformeEventos = async (periodo: Periodo = {}) =>
    (await api.get<InformeConsumoEvento[]>("/informes/eventos", { params: periodo })).data;

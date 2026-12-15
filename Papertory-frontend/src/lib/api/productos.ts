import { api } from "@/lib/api/axios";
import {
    Existencia,
    GuardarMaterialPromocional,
    GuardarMerchandising,
    Producto,
    StockProducto,
    TipoProducto,
} from "@/types";

// El backend solo admite un filtro a la vez
export type FiltroProductos = { tipo?: TipoProducto; soloActivos?: boolean };

export const getProductos = async (filtro: FiltroProductos = {}) =>
    (await api.get<Producto[]>("/productos", { params: filtro })).data;

export const getProducto = async (id: number) =>
    (await api.get<Producto>(`/productos/${id}`)).data;

export const getStockProducto = async (id: number) =>
    (await api.get<StockProducto>(`/productos/${id}/stock`)).data;

export const getExistenciasProducto = async (id: number) =>
    (await api.get<Existencia[]>(`/productos/${id}/existencias`)).data;

export const crearMaterialPromocional = async (datos: GuardarMaterialPromocional) =>
    (await api.post<Producto>("/productos/material-promocional", datos)).data;

export const crearMerchandising = async (datos: GuardarMerchandising) =>
    (await api.post<Producto>("/productos/merchandising", datos)).data;

export const actualizarMaterialPromocional = async (id: number, datos: GuardarMaterialPromocional) =>
    (await api.put<Producto>(`/productos/material-promocional/${id}`, datos)).data;

export const actualizarMerchandising = async (id: number, datos: GuardarMerchandising) =>
    (await api.put<Producto>(`/productos/merchandising/${id}`, datos)).data;

export const cambiarActivo = async (id: number, activo: boolean) =>
    (await api.patch<Producto>(`/productos/${id}/activo`, { activo })).data;

export const eliminarProducto = async (id: number) => {
    await api.delete(`/productos/${id}`);
};

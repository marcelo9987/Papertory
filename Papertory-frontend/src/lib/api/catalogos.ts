import { api } from "@/lib/api/axios";
import { Evento, GuardarEvento, GuardarLocalizacion, GuardarProveedor, Localizacion, Proveedor } from "@/types";

// Localizaciones, proveedores y eventos.
// Los listados los puede leer cualquier usuario (se usan en los desplegables de los formularios);
// el alta, la edición y el borrado exigen rol de administrador.

// ---- Localizaciones ----

export const getLocalizaciones = async () =>
    (await api.get<Localizacion[]>("/localizaciones")).data;

export const crearLocalizacion = async (datos: GuardarLocalizacion) =>
    (await api.post<Localizacion>("/localizaciones", datos)).data;

export const actualizarLocalizacion = async (id: number, datos: GuardarLocalizacion) =>
    (await api.put<Localizacion>(`/localizaciones/${id}`, datos)).data;

// Falla con 409 si la localización tiene existencias
export const eliminarLocalizacion = async (id: number) => {
    await api.delete(`/localizaciones/${id}`);
};

// ---- Proveedores ----

export const getProveedores = async () =>
    (await api.get<Proveedor[]>("/proveedores")).data;

// Falla con 409 si ya hay otro proveedor con el mismo VAT ID
export const crearProveedor = async (datos: GuardarProveedor) =>
    (await api.post<Proveedor>("/proveedores", datos)).data;

export const actualizarProveedor = async (id: number, datos: GuardarProveedor) =>
    (await api.put<Proveedor>(`/proveedores/${id}`, datos)).data;

// Falla con 409 si el proveedor tiene existencias
export const eliminarProveedor = async (id: number) => {
    await api.delete(`/proveedores/${id}`);
};

// ---- Eventos ----

// El backend los devuelve ordenados del más reciente al más antiguo
export const getEventos = async () =>
    (await api.get<Evento[]>("/eventos")).data;

export const crearEvento = async (datos: GuardarEvento) =>
    (await api.post<Evento>("/eventos", datos)).data;

export const actualizarEvento = async (id: number, datos: GuardarEvento) =>
    (await api.put<Evento>(`/eventos/${id}`, datos)).data;

// Falla con 409 si el evento tiene movimientos
export const eliminarEvento = async (id: number) => {
    await api.delete(`/eventos/${id}`);
};

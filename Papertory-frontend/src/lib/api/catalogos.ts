import { api } from "@/lib/api/axios";
import { Evento, Localizacion, Proveedor } from "@/types";

// Listados de solo lectura para los desplegables de los formularios.
// La gestión completa (alta, edición, borrado) de estos recursos irá en sus propias pantallas.

export const getLocalizaciones = async () =>
    (await api.get<Localizacion[]>("/localizaciones")).data;

export const getProveedores = async () =>
    (await api.get<Proveedor[]>("/proveedores")).data;

export const getEventos = async () =>
    (await api.get<Evento[]>("/eventos")).data;

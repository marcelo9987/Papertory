import { api } from "@/lib/api/axios";
import { ActualizarUsuario, CrearUsuario, Usuario } from "@/types";

// Gestión de usuarios: todas estas rutas exigen rol de administrador

export const getUsuarios = async (soloActivos = false) =>
    (await api.get<Usuario[]>("/usuarios", { params: { soloActivos } })).data;

export const crearUsuario = async (datos: CrearUsuario) =>
    (await api.post<Usuario>("/usuarios", datos)).data;

export const actualizarUsuario = async (id: number, datos: ActualizarUsuario) =>
    (await api.put<Usuario>(`/usuarios/${id}`, datos)).data;

// Si el usuario tiene movimientos, el backend no lo borra: lo desactiva y anonimiza
export const eliminarUsuario = async (id: number) => {
    await api.delete(`/usuarios/${id}`);
};

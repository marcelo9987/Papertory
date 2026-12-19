import { api } from "@/lib/api/axios";
import { ActualizarUsuario, CambiarContrasena, CrearUsuario, Usuario } from "@/types";

// Datos y contraseña del usuario de la sesión: para cualquier rol

export const getYo = async () => (await api.get<Usuario>("/usuarios/yo")).data;

// Con la contraseña actual incorrecta el backend devuelve 400 (no 401, que cerraría la sesión)
export const cambiarContrasena = async (datos: CambiarContrasena) => {
    await api.put("/usuarios/yo/contrasena", datos);
};

// Gestión de usuarios: el resto de rutas exigen rol de administrador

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

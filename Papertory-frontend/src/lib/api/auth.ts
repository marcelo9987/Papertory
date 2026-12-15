import { api } from "@/lib/api/axios";
import { RespuestaLogin, SolicitudLogin } from "@/types";

export const login = async (solicitud: SolicitudLogin) =>
    (await api.post<RespuestaLogin>("/auth/login", solicitud)).data;

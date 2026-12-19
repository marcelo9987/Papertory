// Límites de la contraseña (los mismos que el backend, ver ReglasContrasena.java).
// BCrypt admite como máximo 72 bytes en UTF-8: las tildes, la ñ y otros símbolos ocupan más de uno.
export const MINIMO_CARACTERES = 8;
export const MAXIMO_BYTES = 72;

export const bytesUtf8 = (texto: string) => new TextEncoder().encode(texto).length;

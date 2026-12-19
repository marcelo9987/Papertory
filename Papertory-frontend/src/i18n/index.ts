import { es, Textos } from "@/i18n/es";
import { gl } from "@/i18n/gl";
import { en } from "@/i18n/en";

// Idiomas de la interfaz. El nombre va en su propio idioma, como en el selector.
// locale: configuración regional para números (y para <html lang>).
export const IDIOMAS = {
    es: { nombre: "Español", locale: "es-ES", textos: es },
    gl: { nombre: "Galego", locale: "gl-ES", textos: gl },
    en: { nombre: "English", locale: "en-GB", textos: en },
} satisfies Record<string, { nombre: string, locale: string, textos: Textos }>;

export type Idioma = keyof typeof IDIOMAS;

export const IDIOMA_POR_DEFECTO: Idioma = "es";

export const esIdioma = (valor: unknown): valor is Idioma =>
    typeof valor === "string" && Object.hasOwn(IDIOMAS, valor);

export type { Textos };

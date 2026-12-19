import { esIdioma, Idioma, IDIOMA_POR_DEFECTO } from "@/i18n";

// El idioma elegido se guarda en localStorage, como la sesión.
const CLAVE = "papertory.idioma";

// Idioma guardado; si no hay ninguno, el del navegador si es uno de los disponibles ("gl-ES" -> "gl")
export const leerIdioma = (): Idioma => {
    if (typeof window === "undefined") return IDIOMA_POR_DEFECTO;
    const guardado = localStorage.getItem(CLAVE);
    if (esIdioma(guardado)) return guardado;
    const delNavegador = navigator.languages
        .map((idioma) => idioma.split("-")[0].toLowerCase())
        .find(esIdioma);
    return delNavegador ?? IDIOMA_POR_DEFECTO;
};

export const guardarIdioma = (idioma: Idioma) => {
    localStorage.setItem(CLAVE, idioma);
};

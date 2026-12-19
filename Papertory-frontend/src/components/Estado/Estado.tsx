import { ErrorApi } from "@/lib/errores";
import { MensajeError, PaginaErrorApi } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    cargando: boolean;
    error: ErrorApi | null;
    // true si sin esos datos la pantalla se queda vacía (la ficha de un producto, de un lote...):
    // el error se muestra como pantalla completa en vez de como mensaje.
    // Si no, sale como mensaje con el gato pequeño, en el hueco del contenido que falta.
    pantallaCompleta?: boolean;
};

// Mensaje de "Cargando..." o de error mientras se piden datos a la API
export const Estado = ({ cargando, error, pantallaCompleta = false }: Props) => {
    const { t } = useIdioma();
    if (error) return pantallaCompleta ? <PaginaErrorApi error={error}/> : <MensajeError error={error} conGato/>;
    if (cargando) return <div className="mensaje">{t.comun.cargando}</div>;
    return null;
};

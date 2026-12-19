import { ErrorApi } from "@/lib/errores";
import { MensajeError } from "@/components/MensajeError/MensajeError";
import { useIdioma } from "@/context/IdiomaContext";

type Props = {
    cargando: boolean;
    error: ErrorApi | null;
};

// Mensaje de "Cargando..." o de error mientras se piden datos a la API
export const Estado = ({ cargando, error }: Props) => {
    const { t } = useIdioma();
    if (error) return <MensajeError error={error}/>;
    if (cargando) return <div className="mensaje">{t.comun.cargando}</div>;
    return null;
};

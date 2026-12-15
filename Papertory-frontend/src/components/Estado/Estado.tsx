type Props = {
    cargando: boolean;
    error: string | null;
};

// Mensaje de "Cargando..." o de error mientras se piden datos a la API
export const Estado = ({ cargando, error }: Props) => {
    if (error) return <div className="mensaje mensaje-error">{error}</div>;
    if (cargando) return <div className="mensaje">Cargando...</div>;
    return null;
};

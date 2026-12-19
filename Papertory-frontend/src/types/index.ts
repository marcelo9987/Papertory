// Tipos que reflejan los DTO del backend (paquete dto/ de Papertory-backend).
// Las fechas (LocalDate) llegan como texto "AAAA-MM-DD" y los enumerados por su nombre Java.

export type RolUsuario = "ADMIN" | "OPERADOR";
export type TipoProducto = "MATERIAL_PROMOCIONAL" | "MERCHANDISING";
export type TipoMovimiento = "SALIDA" | "DEVOLUCION" | "PERDIDA" | "AJUSTE_ENTRADA" | "AJUSTE_SALIDA";
export type ColorMerchandising = "BLANCO" | "NEGRO" | "AZUL" | "ROJO" | "VERDE" | "AMARILLO" | "GRIS";

// ---- Autenticación ----

export type SolicitudLogin = {
    correo: string;
    contrasena: string;
};

export type RespuestaLogin = {
    token: string;
    tipoToken: string;
    expiraEnMs: number;
    idUsuario: number;
    nombre: string;
    correo: string;
    rol: RolUsuario;
};

// ---- Usuarios ----

export type Usuario = {
    idUsuario: number;
    nombre: string;
    correo: string;
    rol: RolUsuario;
    activo: boolean;
};

export type CrearUsuario = {
    nombre: string;
    correo: string;
    contrasena: string;
    rol: RolUsuario;
};

// Si nuevaContrasena es null, se conserva la actual
export type ActualizarUsuario = {
    nombre: string;
    correo: string;
    nuevaContrasena: string | null;
    rol: RolUsuario;
    activo: boolean;
};

// Cambio de la contraseña propia: se exige la actual
export type CambiarContrasena = {
    contrasenaActual: string;
    nuevaContrasena: string;
};

// ---- Catálogos ----

export type Producto = {
    idProducto: number;
    nombre: string;
    descripcion: string;
    codigo: string;
    activo: boolean;
    tipoProducto: TipoProducto;
    // Solo material promocional
    tipoMaterial: string | null;
    ancho: number | null;
    alto: number | null;
    // Solo merchandising
    talla: string | null;
    color: ColorMerchandising | null;
    precio: number | null;
    iva: number | null;
};

export type GuardarMaterialPromocional = {
    nombre: string;
    descripcion: string;
    codigo: string;
    tipo: string;
    ancho: number;
    alto: number;
};

export type GuardarMerchandising = {
    nombre: string;
    descripcion: string;
    codigo: string;
    talla: string | null;
    color: ColorMerchandising;
    precio: number;
    iva: number;
};

export type StockProducto = {
    idProducto: number;
    cantidadTotal: number;
};

export type Localizacion = {
    idLocalizacion: number;
    nombre: string;
    descripcion: string;
};

export type GuardarLocalizacion = Omit<Localizacion, "idLocalizacion">;

export type Proveedor = {
    idProveedor: number;
    nombre: string;
    email: string;
    telefono: string;
    direccion: string;
    pais: string;
    vatid: string;
};

export type GuardarProveedor = Omit<Proveedor, "idProveedor">;

export type Evento = {
    idEvento: number;
    nombre: string;
    fecha: string;
};

export type GuardarEvento = Omit<Evento, "idEvento">;

// ---- Existencias y movimientos ----

export type Existencia = {
    idExistencia: number;
    idProducto: number;
    codigoProducto: string;
    nombreProducto: string;
    idLocalizacion: number;
    nombreLocalizacion: string;
    idProveedor: number;
    nombreProveedor: string;
    fechaEntrada: string;
    fechaApertura: string | null;
    cantidadInicial: number;
    cantidadActual: number;
};

export type CrearExistencia = {
    idProducto: number;
    idLocalizacion: number;
    idProveedor: number;
    fechaEntrada: string | null;
    fechaApertura: string | null;
    cantidadInicial: number;
};

export type Movimiento = {
    idMovimiento: number;
    idExistencia: number;
    idProducto: number;
    codigoProducto: string;
    idEvento: number | null;
    nombreEvento: string | null;
    idUsuario: number;
    nombreUsuario: string;
    fecha: string;
    cantidad: number;
    tipo: TipoMovimiento;
};

export type RegistrarMovimiento = {
    idExistencia: number;
    idEvento: number | null;
    fecha: string | null;
    cantidad: number;
    tipo: TipoMovimiento;
};

export type RegistrarAjuste = {
    idMovimientoOriginal: number;
    fecha: string | null;
    cantidad: number;
    tipo: "AJUSTE_ENTRADA" | "AJUSTE_SALIDA";
};

// ---- Informes ----

export type StockEnLocalizacion = {
    idLocalizacion: number;
    nombreLocalizacion: string;
    cantidad: number;
    existencias: number;
};

export type InformeStockProducto = {
    idProducto: number;
    codigo: string;
    nombre: string;
    tipoProducto: TipoProducto;
    activo: boolean;
    stockTotal: number;
    existenciasConSaldo: number;
    localizaciones: StockEnLocalizacion[];
};

export type StockProductoEnLocalizacion = {
    idProducto: number;
    codigo: string;
    nombre: string;
    cantidad: number;
    existencias: number;
};

export type InformeStockLocalizacion = {
    idLocalizacion: number;
    nombre: string;
    descripcion: string;
    totalUnidades: number;
    productos: StockProductoEnLocalizacion[];
};

export type ResumenMovimientos = {
    salidas: number;
    devoluciones: number;
    perdidas: number;
    ajustesEntrada: number;
    ajustesSalida: number;
    variacionNeta: number;
};

export type MovimientosProducto = {
    idProducto: number;
    codigo: string;
    nombre: string;
    movimientos: ResumenMovimientos;
    consumoNeto: number;
};

export type InformeMovimientos = {
    desde: string | null;
    hasta: string | null;
    totales: ResumenMovimientos;
    productos: MovimientosProducto[];
};

export type InformeConsumoEvento = {
    idEvento: number;
    nombre: string;
    fecha: string;
    totales: ResumenMovimientos;
    consumoNeto: number;
    productos: MovimientosProducto[];
};

-- =============================================================================
-- papertory_create.sql
-- Copyright 2026 Marcelo Fort Muñoz
--
-- This work may be distributed and/or modified under the
-- conditions of the LaTeX Project Public License, either version 1.3
-- of this license or (at your option) any later version.
-- The latest version of this license is in
--   https://www.latex-project.org/lppl.txt
-- and version 1.3c or later is part of all distributions of LaTeX
-- version 2008 or later.
--
-- SPDX-License-Identifier: LPPL-1.3c
--
-- Script de creación del esquema de base de datos de Papertory.
-- Sistema de gestión de inventario para la Free Software Foundation Europe.
--
-- Motor objetivo : PostgreSQL 16+
-- Codificación   : UTF-8
-- Esquema        : public (predeterminado)
-- Ejecución      : Atómica (envuelta en transacción; si algo falla, no se aplica nada)
-- =============================================================================

BEGIN;

-- ---------------------------------------------------------------------------
-- 1. Tipos enumerados
-- ---------------------------------------------------------------------------

CREATE TYPE usuario_rol AS ENUM (
    'admin',
    'operador'
);

CREATE TYPE producto_tipo AS ENUM (
    'material_promocional',
    'merchandising'
);

CREATE TYPE movimiento_tipo AS ENUM (
    'devolucion',
    'salida',
    'ajuste_entrada',
    'ajuste_salida',
    'perdida'
);

-- ---------------------------------------------------------------------------
-- 2. Tablas independientes
-- ---------------------------------------------------------------------------

-- 2.1 USUARIO
-- Los usuarios con historial de movimientos no se borran físicamente:
-- se anonimizan y se marcan como inactivos.
CREATE TABLE usuario (
    id_usuario  BIGINT          GENERATED ALWAYS AS IDENTITY,
    nombre      VARCHAR(100)    NOT NULL,
    correo      VARCHAR(254)    NOT NULL,
    contrasena  VARCHAR(255)    NOT NULL,
    rol         usuario_rol     NOT NULL DEFAULT 'operador',
    activo      BOOLEAN         NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_usuario        PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE      (correo)
);

COMMENT ON TABLE  usuario             IS 'Usuarios del sistema. Los usuarios con movimientos se anonimizan en lugar de borrarse.';
COMMENT ON COLUMN usuario.id_usuario  IS 'Clave primaria generada automáticamente.';
COMMENT ON COLUMN usuario.correo      IS 'Dirección de correo electrónico única (máx. 254 caracteres según RFC 5321).';
COMMENT ON COLUMN usuario.contrasena  IS 'Hash bcrypt/argon2 de la contraseña; nunca en texto plano.';
COMMENT ON COLUMN usuario.rol         IS 'Rol de aplicación: admin u operador.';
COMMENT ON COLUMN usuario.activo      IS 'FALSE en usuarios anonimizados; el servicio de autenticación rechaza activo = FALSE.';


-- 2.2 PROVEEDOR
CREATE TABLE proveedor (
    id_proveedor    BIGINT          GENERATED ALWAYS AS IDENTITY,
    nombre          VARCHAR(100)    NOT NULL,
    email           VARCHAR(254)    NOT NULL,
    telefono        VARCHAR(30)     NOT NULL,
    direccion       VARCHAR(255)    NOT NULL,
    pais            VARCHAR(100)    NOT NULL,
    vatid           VARCHAR(30)     NOT NULL,

    CONSTRAINT pk_proveedor       PRIMARY KEY (id_proveedor),
    CONSTRAINT uq_proveedor_vatid UNIQUE      (vatid)
);

COMMENT ON TABLE  proveedor             IS 'Proveedores de los productos gestionados por Papertory.';
COMMENT ON COLUMN proveedor.vatid       IS 'Identificador fiscal único del proveedor (VAT ID / NIF).';
COMMENT ON COLUMN proveedor.telefono    IS 'Admite prefijo internacional (p. ej. +49 30 12345678).';


-- 2.3 LOCALIZACION
CREATE TABLE localizacion (
    id_localizacion BIGINT          GENERATED ALWAYS AS IDENTITY,
    nombre          VARCHAR(100)    NOT NULL,
    descripcion     VARCHAR(200)    NOT NULL,

    CONSTRAINT pk_localizacion PRIMARY KEY (id_localizacion)
);

COMMENT ON TABLE localizacion IS 'Ubicaciones físicas donde se almacenan las existencias.';


-- 2.4 EVENTO
CREATE TABLE evento (
    id_evento   BIGINT          GENERATED ALWAYS AS IDENTITY,
    nombre      VARCHAR(150)    NOT NULL,
    fecha       DATE            NOT NULL,

    CONSTRAINT pk_evento PRIMARY KEY (id_evento)
);

COMMENT ON TABLE evento IS 'Eventos de la fundación a los que pueden asociarse movimientos de inventario.';


-- ---------------------------------------------------------------------------
-- 3. Tabla PRODUCTO y sus subclases (herencia por tabla concreta con
--    discriminador y FK compuesta)
-- ---------------------------------------------------------------------------

-- 3.1 PRODUCTO (superclase)
CREATE TABLE producto (
    id_producto     BIGINT          GENERATED ALWAYS AS IDENTITY,
    nombre          VARCHAR(100)    NOT NULL,
    descripcion     VARCHAR(200)    NOT NULL,
    codigo          VARCHAR(50)     NOT NULL,
    activo          BOOLEAN         NOT NULL DEFAULT TRUE,
    tipo_producto   producto_tipo   NOT NULL,

    CONSTRAINT pk_producto          PRIMARY KEY (id_producto),
    CONSTRAINT uq_producto_codigo   UNIQUE      (codigo),
    -- Clave candidata compuesta para las FK de las subclases
    CONSTRAINT uq_producto_subtipo  UNIQUE      (id_producto, tipo_producto)
);

COMMENT ON TABLE  producto              IS 'Catálogo de productos. Superclase de materialpromocional y merchandising.';
COMMENT ON COLUMN producto.tipo_producto IS 'Discriminador de subclase; es inmutable tras la inserción.';
COMMENT ON COLUMN producto.activo       IS 'Los productos inactivos siguen apareciendo en el historial.';


-- 3.2 MATERIALPROMOCIONAL (subclase)
CREATE TABLE materialpromocional (
    id_producto     BIGINT          NOT NULL,
    tipo_producto   producto_tipo   NOT NULL DEFAULT 'material_promocional',
    tipo            VARCHAR(50)     NOT NULL,
    ancho           NUMERIC(10,2)   NOT NULL,  -- milímetros
    alto            NUMERIC(10,2)   NOT NULL,  -- milímetros

    CONSTRAINT pk_materialpromocional
        PRIMARY KEY (id_producto),
    CONSTRAINT fk_materialpromocional_producto
        FOREIGN KEY (id_producto, tipo_producto)
        REFERENCES producto (id_producto, tipo_producto)
        ON DELETE CASCADE,
    CONSTRAINT ck_materialpromocional_tipo
        CHECK (tipo_producto = 'material_promocional'),
    CONSTRAINT ck_materialpromocional_ancho
        CHECK (ancho > 0),
    CONSTRAINT ck_materialpromocional_alto
        CHECK (alto  > 0)
);

COMMENT ON TABLE  materialpromocional          IS 'Subclase de producto: material promocional gratuito (folletos, pegatinas, etc.).';
COMMENT ON COLUMN materialpromocional.ancho    IS 'Anchura en milímetros.';
COMMENT ON COLUMN materialpromocional.alto     IS 'Altura en milímetros.';


-- 3.3 MERCHANDISING (subclase)
CREATE TABLE merchandising (
    id_producto     BIGINT          NOT NULL,
    tipo_producto   producto_tipo   NOT NULL DEFAULT 'merchandising',
    talla           VARCHAR(20)     NULL,
    color           VARCHAR(30)     NOT NULL,
    precio          NUMERIC(10,2)   NOT NULL,  -- EUR
    iva             NUMERIC(5,2)    NOT NULL,

    CONSTRAINT pk_merchandising
        PRIMARY KEY (id_producto),
    CONSTRAINT fk_merchandising_producto
        FOREIGN KEY (id_producto, tipo_producto)
        REFERENCES producto (id_producto, tipo_producto)
        ON DELETE CASCADE,
    CONSTRAINT ck_merchandising_tipo
        CHECK (tipo_producto = 'merchandising'),
    CONSTRAINT ck_merchandising_color
        CHECK (color IN ('blanco', 'negro', 'azul', 'rojo', 'verde', 'amarillo', 'gris')),
    CONSTRAINT ck_merchandising_precio
        CHECK (precio >= 0),
    CONSTRAINT ck_merchandising_iva
        CHECK (iva BETWEEN 0 AND 100)
);

COMMENT ON TABLE  merchandising         IS 'Subclase de producto: artículos de merchandising de pago.';
COMMENT ON COLUMN merchandising.talla   IS 'Nullable: no todos los artículos tienen talla.';
COMMENT ON COLUMN merchandising.precio  IS 'Precio unitario en euros (EUR).';
COMMENT ON COLUMN merchandising.iva     IS 'Porcentaje de IVA aplicable, entre 0 y 100.';


-- ---------------------------------------------------------------------------
-- 4. EXISTENCIA
-- ---------------------------------------------------------------------------

CREATE TABLE existencia (
    id_existencia    BIGINT      GENERATED ALWAYS AS IDENTITY,
    id_producto      BIGINT      NOT NULL,
    id_localizacion  BIGINT      NOT NULL,
    id_proveedor     BIGINT      NOT NULL,
    fecha_entrada    DATE        NOT NULL DEFAULT CURRENT_DATE,
    fecha_apertura   DATE        NULL,
    cantidad_inicial INTEGER     NOT NULL,

    -- cantidad_actual es un atributo calculado (vista); no se almacena.

    CONSTRAINT pk_existencia
        PRIMARY KEY (id_existencia),
    CONSTRAINT fk_existencia_producto
        FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON DELETE RESTRICT,
    CONSTRAINT fk_existencia_localizacion
        FOREIGN KEY (id_localizacion)
        REFERENCES localizacion (id_localizacion)
        ON DELETE RESTRICT,
    CONSTRAINT fk_existencia_proveedor
        FOREIGN KEY (id_proveedor)
        REFERENCES proveedor (id_proveedor)
        ON DELETE RESTRICT,
    CONSTRAINT ck_existencia_cantidad_inicial
        CHECK (cantidad_inicial > 0),
    CONSTRAINT ck_existencia_fecha_apertura
        CHECK (
            fecha_apertura IS NULL
            OR (fecha_apertura BETWEEN fecha_entrada AND CURRENT_DATE)
        )
);

COMMENT ON TABLE  existencia                   IS 'Lote de un producto recibido de un proveedor. Inmutable tras su creación (salvo fecha_apertura).';
COMMENT ON COLUMN existencia.cantidad_inicial  IS 'Cantidad recibida en la remesa; positiva y no modificable.';
COMMENT ON COLUMN existencia.fecha_apertura    IS 'Fecha de apertura del lote; solo puede pasar de NULL a una fecha entre fecha_entrada y CURRENT_DATE.';


-- ---------------------------------------------------------------------------
-- 5. MOVIMIENTO
-- ---------------------------------------------------------------------------

CREATE TABLE movimiento (
    id_movimiento   BIGINT          GENERATED ALWAYS AS IDENTITY,
    id_existencia   BIGINT          NOT NULL,
    id_evento       BIGINT          NULL,
    id_usuario      BIGINT          NOT NULL,
    fecha           DATE            NOT NULL DEFAULT CURRENT_DATE,
    cantidad        INTEGER         NOT NULL,
    tipo            movimiento_tipo NOT NULL,

    CONSTRAINT pk_movimiento
        PRIMARY KEY (id_movimiento),
    CONSTRAINT fk_movimiento_existencia
        FOREIGN KEY (id_existencia)
        REFERENCES existencia (id_existencia)
        ON DELETE RESTRICT,
    CONSTRAINT fk_movimiento_evento
        FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento)
        ON DELETE RESTRICT,
    CONSTRAINT fk_movimiento_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE RESTRICT,
    CONSTRAINT ck_movimiento_cantidad
        CHECK (cantidad > 0)
);

COMMENT ON TABLE  movimiento            IS 'Registro inmutable de cada movimiento de stock. Los errores se compensan con ajustes.';
COMMENT ON COLUMN movimiento.id_evento  IS 'Nullable: movimiento sin evento asociado.';
COMMENT ON COLUMN movimiento.cantidad   IS 'Siempre positiva; el tipo determina si aumenta o disminuye el saldo.';


-- ---------------------------------------------------------------------------
-- 6. Índices para claves foráneas (PostgreSQL no los crea automáticamente)
-- ---------------------------------------------------------------------------

CREATE INDEX ix_existencia_producto     ON existencia (id_producto);
CREATE INDEX ix_existencia_localizacion ON existencia (id_localizacion);
CREATE INDEX ix_existencia_proveedor    ON existencia (id_proveedor);
CREATE INDEX ix_movimiento_existencia   ON movimiento (id_existencia);
CREATE INDEX ix_movimiento_evento       ON movimiento (id_evento);
CREATE INDEX ix_movimiento_usuario      ON movimiento (id_usuario);


-- ---------------------------------------------------------------------------
-- 7. Vista: cantidad_actual por existencia (con security_invoker)
-- ---------------------------------------------------------------------------

CREATE VIEW v_existencia_stock WITH (security_invoker = true) AS
SELECT
    e.id_existencia,
    e.id_producto,
    e.id_localizacion,
    e.id_proveedor,
    e.fecha_entrada,
    e.fecha_apertura,
    e.cantidad_inicial,
    e.cantidad_inicial
        + COALESCE(SUM(m.cantidad) FILTER (WHERE m.tipo IN ('devolucion',    'ajuste_entrada')), 0)
        - COALESCE(SUM(m.cantidad) FILTER (WHERE m.tipo IN ('salida', 'perdida', 'ajuste_salida')), 0)
    AS cantidad_actual
FROM existencia e
LEFT JOIN movimiento m ON m.id_existencia = e.id_existencia
GROUP BY
    e.id_existencia,
    e.id_producto,
    e.id_localizacion,
    e.id_proveedor,
    e.fecha_entrada,
    e.fecha_apertura,
    e.cantidad_inicial;

COMMENT ON VIEW v_existencia_stock IS
    'Calcula la cantidad actual de cada existencia a partir de la inicial y sus movimientos. '
    'No almacena datos; refleja siempre el estado actual.';


-- ---------------------------------------------------------------------------
-- 8. Triggers y reglas de negocio
-- ---------------------------------------------------------------------------

-- 8.1 Función común para operaciones prohibidas (parametrizada con TG_ARGV[0])
CREATE FUNCTION rechazar_operacion()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = public, pg_temp
AS $$
BEGIN
    RAISE EXCEPTION '%', TG_ARGV[0]
        USING ERRCODE = 'restrict_violation';
END;
$$;

-- 8.2 Inmutabilidad de PRODUCTO.tipo_producto
CREATE TRIGGER trg_producto_tipo_inmutable
BEFORE UPDATE ON producto
FOR EACH ROW
WHEN (OLD.tipo_producto IS DISTINCT FROM NEW.tipo_producto)
EXECUTE FUNCTION rechazar_operacion(
    'El tipo de un producto no se puede cambiar'
);

-- 8.3 Inmutabilidad de campos clave de EXISTENCIA y prohibición de borrado
CREATE TRIGGER trg_existencia_datos_inmutables
BEFORE UPDATE ON existencia
FOR EACH ROW
WHEN (
    (OLD.id_existencia, OLD.id_producto, OLD.id_localizacion,
     OLD.id_proveedor, OLD.fecha_entrada, OLD.cantidad_inicial)
    IS DISTINCT FROM
    (NEW.id_existencia, NEW.id_producto, NEW.id_localizacion,
     NEW.id_proveedor, NEW.fecha_entrada, NEW.cantidad_inicial)
)
EXECUTE FUNCTION rechazar_operacion(
    'Los campos id_producto, id_proveedor, id_localizacion, fecha_entrada y cantidad_inicial son inmutables en EXISTENCIA'
);

CREATE TRIGGER trg_existencia_no_borrar
BEFORE DELETE ON existencia
FOR EACH ROW
EXECUTE FUNCTION rechazar_operacion(
    'Las existencias no pueden borrarse. Use movimientos de ajuste para compensar errores'
);

-- 8.4 Validación de fecha_apertura en EXISTENCIA
-- (Solo pasa de NULL a fecha válida; no se modifica ni se borra después)
CREATE FUNCTION validar_fecha_apertura()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = public, pg_temp
AS $$
BEGIN
    IF TG_OP = 'UPDATE' THEN
        IF NEW.fecha_apertura IS NOT DISTINCT FROM OLD.fecha_apertura THEN
            RETURN NEW;
        END IF;

        IF OLD.fecha_apertura IS NOT NULL THEN
            RAISE EXCEPTION 'La fecha de apertura ya está registrada y no puede modificarse ni eliminarse (id_existencia = %)', OLD.id_existencia
                USING ERRCODE = 'restrict_violation';
        END IF;
    END IF;

    IF NEW.fecha_apertura > CURRENT_DATE THEN
        RAISE EXCEPTION 'La fecha de apertura no puede ser futura (id_existencia = %)', NEW.id_existencia
            USING ERRCODE = 'check_violation';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_existencia_fecha_apertura
BEFORE INSERT OR UPDATE ON existencia
FOR EACH ROW
EXECUTE FUNCTION validar_fecha_apertura();

-- 8.5 Inmutabilidad de MOVIMIENTO (UPDATE y DELETE prohibidos)
CREATE TRIGGER trg_movimiento_inmutable
BEFORE UPDATE OR DELETE ON movimiento
FOR EACH ROW
EXECUTE FUNCTION rechazar_operacion(
    'Los movimientos son inmutables y no pueden modificarse ni borrarse. Use movimientos de ajuste'
);

-- 8.6 Validación de saldo y fecha al insertar un MOVIMIENTO
-- (VOLATILE, READ COMMITTED obligatorio, bloqueo SELECT FOR UPDATE)
CREATE FUNCTION trg_movimiento_validar_insercion()
RETURNS TRIGGER
LANGUAGE plpgsql
VOLATILE
SET search_path = public, pg_temp
AS $$
DECLARE
    v_fecha_entrada existencia.fecha_entrada%TYPE;
    v_saldo_actual  BIGINT;
BEGIN
    -- Garantiza el nivel de aislamiento requerido para evitar condiciones de carrera
    IF current_setting('transaction_isolation') <> 'read committed' THEN
        RAISE EXCEPTION 'Los movimientos requieren el nivel de aislamiento READ COMMITTED'
            USING ERRCODE = 'feature_not_supported';
    END IF;

    -- Bloquea la existencia hasta el final de la transacción
    SELECT e.fecha_entrada
    INTO   v_fecha_entrada
    FROM   existencia e
    WHERE  e.id_existencia = NEW.id_existencia
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Existencia % no encontrada.', NEW.id_existencia
            USING ERRCODE = 'foreign_key_violation';
    END IF;

    -- Validación de fecha del movimiento
    IF NEW.fecha < v_fecha_entrada THEN
        RAISE EXCEPTION
            'La fecha del movimiento (%) no puede ser anterior a la fecha de entrada del lote (%) para id_existencia = %.',
            NEW.fecha, v_fecha_entrada, NEW.id_existencia
            USING ERRCODE = 'check_violation';
    END IF;

    IF NEW.fecha > CURRENT_DATE THEN
        RAISE EXCEPTION
            'La fecha del movimiento (%) no puede ser futura para id_existencia = %.',
            NEW.fecha, NEW.id_existencia
            USING ERRCODE = 'check_violation';
    END IF;

    -- Validación de saldo (solo para tipos que reducen el stock)
    IF NEW.tipo IN ('salida', 'perdida', 'ajuste_salida') THEN
        SELECT vs.cantidad_actual
        INTO   v_saldo_actual
        FROM   v_existencia_stock vs
        WHERE  vs.id_existencia = NEW.id_existencia;

        IF v_saldo_actual - NEW.cantidad < 0 THEN
            RAISE EXCEPTION
                'Saldo insuficiente en existencia %: saldo actual = %, cantidad solicitada = %.',
                NEW.id_existencia, v_saldo_actual, NEW.cantidad
                USING ERRCODE = 'check_violation';
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_movimiento_validar_insercion
BEFORE INSERT ON movimiento
FOR EACH ROW
EXECUTE FUNCTION trg_movimiento_validar_insercion();

-- 8.7 Coherencia de subclases de PRODUCTO (disjunta y total al COMMIT)
CREATE FUNCTION trg_producto_subclase_coherente()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = public, pg_temp
AS $$
DECLARE
    v_ids       BIGINT[];
    v_id        BIGINT;
    v_tipo      producto_tipo;
    v_tiene_mp  BOOLEAN;
    v_tiene_mer BOOLEAN;
BEGIN
    IF TG_OP = 'INSERT' THEN
        v_ids := ARRAY[NEW.id_producto];
    ELSIF TG_OP = 'DELETE' THEN
        v_ids := ARRAY[OLD.id_producto];
    ELSE
        v_ids := ARRAY[OLD.id_producto, NEW.id_producto];
    END IF;

    FOREACH v_id IN ARRAY v_ids LOOP
        SELECT p.tipo_producto INTO v_tipo
        FROM   producto p
        WHERE  p.id_producto = v_id;

        -- Si el producto ya no existe (borrado en cascada), no hay nada que verificar
        IF NOT FOUND THEN
            CONTINUE;
        END IF;

        SELECT EXISTS (SELECT 1 FROM materialpromocional WHERE id_producto = v_id)
        INTO   v_tiene_mp;
        SELECT EXISTS (SELECT 1 FROM merchandising       WHERE id_producto = v_id)
        INTO   v_tiene_mer;

        IF v_tipo = 'material_promocional' AND NOT v_tiene_mp THEN
            RAISE EXCEPTION
                'El producto % tiene tipo material_promocional pero no existe en MATERIALPROMOCIONAL.', v_id
                USING ERRCODE = 'check_violation';
        END IF;

        IF v_tipo = 'merchandising' AND NOT v_tiene_mer THEN
            RAISE EXCEPTION
                'El producto % tiene tipo merchandising pero no existe en MERCHANDISING.', v_id
                USING ERRCODE = 'check_violation';
        END IF;

        IF v_tiene_mp AND v_tiene_mer THEN
            RAISE EXCEPTION
                'El producto % no puede pertenecer a MATERIALPROMOCIONAL y MERCHANDISING simultáneamente.', v_id
                USING ERRCODE = 'check_violation';
        END IF;
    END LOOP;

    RETURN NULL;
END;
$$;

CREATE CONSTRAINT TRIGGER trg_producto_subclase_coherente
AFTER INSERT OR UPDATE ON producto
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION trg_producto_subclase_coherente();

CREATE CONSTRAINT TRIGGER trg_materialpromocional_subclase_coherente
AFTER INSERT OR UPDATE OR DELETE ON materialpromocional
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION trg_producto_subclase_coherente();

CREATE CONSTRAINT TRIGGER trg_merchandising_subclase_coherente
AFTER INSERT OR UPDATE OR DELETE ON merchandising
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION trg_producto_subclase_coherente();


-- ---------------------------------------------------------------------------
-- 9. Rol de aplicación (mínimo privilegio)
--    Ajusta la contraseña según el entorno antes de desplegar.
-- ---------------------------------------------------------------------------

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'papertory_app') THEN
        CREATE ROLE papertory_app LOGIN PASSWORD 'cambiar_en_produccion';
    END IF;
END;
$$;

DO $$
BEGIN
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO papertory_app', current_database());
END;
$$;

GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE
    usuario, proveedor, localizacion, evento,
    producto, materialpromocional, merchandising,
    existencia, movimiento
TO papertory_app;

-- Sin TRUNCATE sobre las tablas de historial
REVOKE TRUNCATE ON TABLE
    usuario, movimiento, existencia
FROM papertory_app;

GRANT SELECT ON TABLE v_existencia_stock TO papertory_app;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO papertory_app;

COMMIT;

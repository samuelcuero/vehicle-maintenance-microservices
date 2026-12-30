-- =============================================================================
-- MotoTaller Platform
-- 01-init-databases-and-users.sql
-- Crea 5 esquemas aislados en MariaDB, 5 usuarios con permisos estrictamente
-- limitados a su propio esquema (Database-per-Service) y todas sus tablas.
-- =============================================================================

SET NAMES utf8mb4;

-- -----------------------------------------------------------------------------
-- 1. Creación de los 5 esquemas independientes
-- -----------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS mototaller_portal
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS mototaller_clientes
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS mototaller_mecanicos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS mototaller_catalogo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS mototaller_facturacion
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. Cuentas de demostración exclusivas por servicio (local + red Docker)
-- -----------------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'mototaller_portal_user'@'localhost' IDENTIFIED BY 'MotoTallerPortal2026!';
CREATE USER IF NOT EXISTS 'mototaller_portal_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerPortal2026!';
CREATE USER IF NOT EXISTS 'mototaller_portal_user'@'%' IDENTIFIED BY 'MotoTallerPortal2026!';
ALTER USER 'mototaller_portal_user'@'localhost' IDENTIFIED BY 'MotoTallerPortal2026!';
ALTER USER 'mototaller_portal_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerPortal2026!';
ALTER USER 'mototaller_portal_user'@'%' IDENTIFIED BY 'MotoTallerPortal2026!';
GRANT ALL PRIVILEGES ON mototaller_portal.* TO 'mototaller_portal_user'@'localhost';
GRANT ALL PRIVILEGES ON mototaller_portal.* TO 'mototaller_portal_user'@'127.0.0.1';
GRANT ALL PRIVILEGES ON mototaller_portal.* TO 'mototaller_portal_user'@'%';

CREATE USER IF NOT EXISTS 'mototaller_clientes_user'@'localhost' IDENTIFIED BY 'MotoTallerClientes2026!';
CREATE USER IF NOT EXISTS 'mototaller_clientes_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerClientes2026!';
CREATE USER IF NOT EXISTS 'mototaller_clientes_user'@'%' IDENTIFIED BY 'MotoTallerClientes2026!';
ALTER USER 'mototaller_clientes_user'@'localhost' IDENTIFIED BY 'MotoTallerClientes2026!';
ALTER USER 'mototaller_clientes_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerClientes2026!';
ALTER USER 'mototaller_clientes_user'@'%' IDENTIFIED BY 'MotoTallerClientes2026!';
GRANT ALL PRIVILEGES ON mototaller_clientes.* TO 'mototaller_clientes_user'@'localhost';
GRANT ALL PRIVILEGES ON mototaller_clientes.* TO 'mototaller_clientes_user'@'127.0.0.1';
GRANT ALL PRIVILEGES ON mototaller_clientes.* TO 'mototaller_clientes_user'@'%';

CREATE USER IF NOT EXISTS 'mototaller_mecanicos_user'@'localhost' IDENTIFIED BY 'MotoTallerMecanicos2026!';
CREATE USER IF NOT EXISTS 'mototaller_mecanicos_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerMecanicos2026!';
CREATE USER IF NOT EXISTS 'mototaller_mecanicos_user'@'%' IDENTIFIED BY 'MotoTallerMecanicos2026!';
ALTER USER 'mototaller_mecanicos_user'@'localhost' IDENTIFIED BY 'MotoTallerMecanicos2026!';
ALTER USER 'mototaller_mecanicos_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerMecanicos2026!';
ALTER USER 'mototaller_mecanicos_user'@'%' IDENTIFIED BY 'MotoTallerMecanicos2026!';
GRANT ALL PRIVILEGES ON mototaller_mecanicos.* TO 'mototaller_mecanicos_user'@'localhost';
GRANT ALL PRIVILEGES ON mototaller_mecanicos.* TO 'mototaller_mecanicos_user'@'127.0.0.1';
GRANT ALL PRIVILEGES ON mototaller_mecanicos.* TO 'mototaller_mecanicos_user'@'%';

CREATE USER IF NOT EXISTS 'mototaller_catalogo_user'@'localhost' IDENTIFIED BY 'MotoTallerCatalogo2026!';
CREATE USER IF NOT EXISTS 'mototaller_catalogo_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerCatalogo2026!';
CREATE USER IF NOT EXISTS 'mototaller_catalogo_user'@'%' IDENTIFIED BY 'MotoTallerCatalogo2026!';
ALTER USER 'mototaller_catalogo_user'@'localhost' IDENTIFIED BY 'MotoTallerCatalogo2026!';
ALTER USER 'mototaller_catalogo_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerCatalogo2026!';
ALTER USER 'mototaller_catalogo_user'@'%' IDENTIFIED BY 'MotoTallerCatalogo2026!';
GRANT ALL PRIVILEGES ON mototaller_catalogo.* TO 'mototaller_catalogo_user'@'localhost';
GRANT ALL PRIVILEGES ON mototaller_catalogo.* TO 'mototaller_catalogo_user'@'127.0.0.1';
GRANT ALL PRIVILEGES ON mototaller_catalogo.* TO 'mototaller_catalogo_user'@'%';

CREATE USER IF NOT EXISTS 'mototaller_facturacion_user'@'localhost' IDENTIFIED BY 'MotoTallerFacturacion2026!';
CREATE USER IF NOT EXISTS 'mototaller_facturacion_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerFacturacion2026!';
CREATE USER IF NOT EXISTS 'mototaller_facturacion_user'@'%' IDENTIFIED BY 'MotoTallerFacturacion2026!';
ALTER USER 'mototaller_facturacion_user'@'localhost' IDENTIFIED BY 'MotoTallerFacturacion2026!';
ALTER USER 'mototaller_facturacion_user'@'127.0.0.1' IDENTIFIED BY 'MotoTallerFacturacion2026!';
ALTER USER 'mototaller_facturacion_user'@'%' IDENTIFIED BY 'MotoTallerFacturacion2026!';
GRANT ALL PRIVILEGES ON mototaller_facturacion.* TO 'mototaller_facturacion_user'@'localhost';
GRANT ALL PRIVILEGES ON mototaller_facturacion.* TO 'mototaller_facturacion_user'@'127.0.0.1';
GRANT ALL PRIVILEGES ON mototaller_facturacion.* TO 'mototaller_facturacion_user'@'%';

FLUSH PRIVILEGES;

-- -----------------------------------------------------------------------------
-- 3. Tablas de portal-web (mototaller_portal)
-- -----------------------------------------------------------------------------
USE mototaller_portal;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    login VARCHAR(50) NOT NULL,
    nombre VARCHAR(50),
    apellido VARCHAR(50),
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_login (login),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuario_roles (
    usuarios_roles_id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    PRIMARY KEY (usuarios_roles_id),
    UNIQUE KEY uk_usuario_roles (usuario_id, rol_id),
    CONSTRAINT fk_usuario_roles_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_usuario_roles_rol FOREIGN KEY (rol_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO roles (nombre) VALUES ('ROLE_USER');

-- -----------------------------------------------------------------------------
-- 4. Tablas de clientes-vehiculos-service (mototaller_clientes)
-- -----------------------------------------------------------------------------
USE mototaller_clientes;

CREATE TABLE IF NOT EXISTS clientes (
    cliente_id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    telefono VARCHAR(255),
    correo VARCHAR(255),
    direccion VARCHAR(255),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (cliente_id),
    CONSTRAINT uk_clientes_documento UNIQUE (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vehiculos (
    vehiculo_id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    placa VARCHAR(20) NOT NULL,
    marca VARCHAR(80) NOT NULL,
    linea VARCHAR(255),
    modelo VARCHAR(255),
    color VARCHAR(255),
    anio INT,
    kilometraje_actual INT,
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (vehiculo_id),
    CONSTRAINT uk_vehiculos_placa UNIQUE (placa),
    INDEX idx_vehiculos_cliente (cliente_id),
    CONSTRAINT fk_vehiculos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(cliente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 5. Tablas de mecanicos-service (mototaller_mecanicos)
-- -----------------------------------------------------------------------------
USE mototaller_mecanicos;

CREATE TABLE IF NOT EXISTS mecanicos (
    mecanico_id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(255),
    correo VARCHAR(255),
    especialidad VARCHAR(255),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (mecanico_id),
    CONSTRAINT uk_mecanicos_documento UNIQUE (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 6. Tablas de catalogo-service (mototaller_catalogo)
-- -----------------------------------------------------------------------------
USE mototaller_catalogo;

CREATE TABLE IF NOT EXISTS producto (
    producto_id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(120) NOT NULL,
    estado VARCHAR(40) NOT NULL DEFAULT 'ACTIVO',
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255),
    observacion VARCHAR(255),
    categoria VARCHAR(80) NOT NULL DEFAULT 'Repuestos',
    unidad_medida VARCHAR(40) NOT NULL DEFAULT 'UNIDAD',
    ubicacion_almacen VARCHAR(80) NOT NULL DEFAULT 'Bodega Principal',
    stock_actual DOUBLE NOT NULL DEFAULT 0,
    saldo_minimo DOUBLE NOT NULL DEFAULT 0,
    saldo_maximo DOUBLE NOT NULL DEFAULT 0,
    precio DOUBLE NOT NULL,
    fecha_creacion VARCHAR(255),
    PRIMARY KEY (producto_id),
    CONSTRAINT uk_producto_codigo UNIQUE (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tipo_servicios (
    tipo_servicio_id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(300),
    precio_base DECIMAL(12,2),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (tipo_servicio_id),
    CONSTRAINT uk_tipo_servicio_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 7. Tablas de facturacion-service (mototaller_facturacion)
-- -----------------------------------------------------------------------------
USE mototaller_facturacion;

CREATE TABLE IF NOT EXISTS facturas (
    factura_id BIGINT NOT NULL AUTO_INCREMENT,
    numero_factura VARCHAR(30) NOT NULL,
    cliente_id BIGINT NOT NULL,
    cliente_nombre VARCHAR(120) NOT NULL,
    cliente_documento VARCHAR(60) NOT NULL,
    vehiculo_id BIGINT NOT NULL,
    vehiculo_placa VARCHAR(20) NOT NULL,
    vehiculo_descripcion VARCHAR(255) NOT NULL,
    mecanico_id BIGINT NOT NULL,
    mecanico_nombre VARCHAR(210) NOT NULL,
    kilometraje_atencion INT NULL,
    inventario_sincronizado BOOLEAN NOT NULL DEFAULT FALSE,
    estado_sincronizacion VARCHAR(40) NOT NULL DEFAULT 'NO_APLICA',
    detalle_sincronizacion VARCHAR(300) NULL,
    fecha_factura DATETIME(6),
    observacion VARCHAR(500),
    subtotal DECIMAL(12,2),
    iva DECIMAL(12,2),
    total DECIMAL(12,2),
    estado VARCHAR(40),
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (factura_id),
    CONSTRAINT uk_facturas_numero UNIQUE (numero_factura),
    INDEX idx_facturas_cliente (cliente_id),
    INDEX idx_facturas_vehiculo (vehiculo_id),
    INDEX idx_facturas_mecanico (mecanico_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS detalle_facturas (
    detalle_factura_id BIGINT NOT NULL AUTO_INCREMENT,
    factura_id BIGINT NOT NULL,
    tipo_item VARCHAR(20) NOT NULL,
    tipo_servicio_id BIGINT NULL,
    producto_id BIGINT NULL,
    catalogo_nombre VARCHAR(255),
    descripcion VARCHAR(300),
    cantidad DECIMAL(12,2),
    valor_unitario DECIMAL(12,2),
    subtotal DECIMAL(12,2),
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (detalle_factura_id),
    INDEX idx_detalle_factura (factura_id),
    INDEX idx_detalle_servicio (tipo_servicio_id),
    INDEX idx_detalle_producto (producto_id),
    CONSTRAINT fk_detalle_factura FOREIGN KEY (factura_id) REFERENCES facturas(factura_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

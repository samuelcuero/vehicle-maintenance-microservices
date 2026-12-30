-- =============================================================================
-- MotoTaller Platform
-- 02-seed-demo-data.sql
-- Datos semilla de demostración para explorar el sistema desde el primer acceso.
-- El portal inicializa automáticamente el usuario demo: operador / MotoTaller2026*
-- =============================================================================

SET NAMES utf8mb4;

-- 1. Rol base en mototaller_portal
USE mototaller_portal;
INSERT IGNORE INTO roles (id, nombre) VALUES (1, 'ROLE_USER');

-- 2. Clientes y vehículos de demostración en mototaller_clientes
USE mototaller_clientes;
INSERT IGNORE INTO clientes (
    cliente_id, tipo_documento, numero_documento, nombres,
    telefono, correo, direccion, estado, fecha_creacion
) VALUES
(1, 'CC', '1005112233', 'Laura Mosquera', '3154001122', 'laura.demo@mototaller.local', 'Av. Principal 45-12', TRUE, NOW()),
(2, 'NIT', '900888777-1', 'Transportes Bahía Demo S.A.S.', '3168003344', 'flota.demo@mototaller.local', 'Zona Industrial Bodega 4', TRUE, NOW());

INSERT IGNORE INTO vehiculos (
    vehiculo_id, cliente_id, placa, marca, linea, modelo, color,
    anio, kilometraje_actual, estado, fecha_creacion
) VALUES
(1, 1, 'KMN456', 'Toyota', 'Corolla', 'XEI', 'Plata', 2023, 20000, TRUE, NOW()),
(2, 2, 'BVA890', 'Chevrolet', 'NHR', 'Reward', 'Blanco', 2022, 48500, TRUE, NOW());

-- 3. Mecánicos de demostración en mototaller_mecanicos
USE mototaller_mecanicos;
INSERT IGNORE INTO mecanicos (
    mecanico_id, tipo_documento, numero_documento, nombres, apellidos,
    telefono, correo, especialidad, estado, fecha_creacion
) VALUES
(1, 'CC', '77889900', 'Andrés', 'Valencia', '3105556677', 'andres.demo@mototaller.local', 'Sincronización y Frenos', TRUE, NOW()),
(2, 'CC', '66554433', 'Marcela', 'Hinestroza', '3124448899', 'marcela.demo@mototaller.local', 'Diagnóstico Electrónico', TRUE, NOW());

-- 4. Catálogo de productos (con control de stock) y tipos de servicio en mototaller_catalogo
USE mototaller_catalogo;
INSERT IGNORE INTO producto (
    producto_id, codigo, estado, nombre, descripcion, observacion,
    categoria, unidad_medida, ubicacion_almacen, stock_actual,
    saldo_minimo, saldo_maximo, precio, fecha_creacion
) VALUES
(1, 'PRD-001', 'ACTIVO', 'Filtro de aceite sintético', 'Filtro para motor 1.6 - 2.0', 'Alta rotación',
 'Filtros', 'UNIDAD', 'Bodega Principal · Estante A1', 18, 5, 40, 45000.00, DATE_FORMAT(NOW(), '%Y-%m-%dT%H:%i:%s')),
(2, 'PRD-002', 'ACTIVO', 'Juego de pastillas delanteras', 'Pastillas cerámicas de freno', 'Garantía 15.000 km',
 'Frenos', 'JUEGO', 'Bodega Principal · Estante B2', 12, 4, 25, 125000.00, DATE_FORMAT(NOW(), '%Y-%m-%dT%H:%i:%s')),
(3, 'PRD-003', 'ACTIVO', 'Bujía de iridio', 'Encendido de alto desempeño', 'Requiere reposición pronta',
 'Eléctrico', 'UNIDAD', 'Bodega Rápida · Cajón C3', 3, 5, 30, 38000.00, DATE_FORMAT(NOW(), '%Y-%m-%dT%H:%i:%s')),
(4, 'PRD-004', 'ACTIVO', 'Aceite sintético 5W-30', 'Galón lubricante full sintético', 'Uso preventivo',
 'Lubricantes', 'GALON', 'Bodega Lubricantes · Zona L1', 14, 6, 35, 110000.00, DATE_FORMAT(NOW(), '%Y-%m-%dT%H:%i:%s'));

INSERT IGNORE INTO tipo_servicios (
    tipo_servicio_id, nombre, descripcion, precio_base, estado, fecha_creacion
) VALUES
(1, 'Cambio de aceite y revisión general', 'Mantenimiento preventivo de 5.000 km', 80000.00, TRUE, NOW()),
(2, 'Mantenimiento de sistema de frenos', 'Revisión, limpieza y ajuste de frenos', 95000.00, TRUE, NOW()),
(3, 'Diagnóstico electrónico por escáner', 'Lectura completa de códigos OBD-II', 70000.00, TRUE, NOW());

-- 5. Factura inicial de ejemplo en mototaller_facturacion
USE mototaller_facturacion;
INSERT IGNORE INTO facturas (
    factura_id, numero_factura, cliente_id, cliente_nombre, cliente_documento,
    vehiculo_id, vehiculo_placa, vehiculo_descripcion, mecanico_id, mecanico_nombre,
    kilometraje_atencion, inventario_sincronizado, estado_sincronizacion, detalle_sincronizacion,
    fecha_factura, observacion, subtotal, iva, total, estado, fecha_creacion
) VALUES
(1, 'FAC-0001', 1, 'Laura Mosquera', 'CC 1005112233',
 1, 'KMN456', 'KMN456 - Toyota Corolla', 1, 'Andrés Valencia',
 20000, TRUE, 'SINCRONIZADO', NULL,
 NOW(), 'Mantenimiento preventivo inicial de demostración', 170000.00, 32300.00, 202300.00, 'REGISTRADA', NOW());

INSERT IGNORE INTO detalle_facturas (
    detalle_factura_id, factura_id, tipo_item, tipo_servicio_id, producto_id,
    catalogo_nombre, descripcion, cantidad, valor_unitario, subtotal, fecha_creacion
) VALUES
(1, 1, 'PRODUCTO', NULL, 1, 'Filtro de aceite sintético', 'Filtro de aceite sintético', 2.00, 45000.00, 90000.00, NOW()),
(2, 1, 'SERVICIO', 1, NULL, 'Cambio de aceite y revisión general', 'Mano de obra cambio de aceite', 1.00, 80000.00, 80000.00, NOW());

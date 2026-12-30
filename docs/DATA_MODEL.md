# Modelo de Datos y Sincronización — MotoTaller Platform

La plataforma sigue el patrón **Database-per-Service**: no existen claves foráneas físicas ni *joins* SQL entre esquemas distintos. Las relaciones internas a un mismo servicio se conservan en JPA; las referencias entre servicios se almacenan como identificadores externos más *snapshots* descriptivos.

## Diagrama de Esquemas Aislados

```mermaid
erDiagram
    USUARIO ||--o{ USUARIO_ROLES : tiene
    ROLES ||--o{ USUARIO_ROLES : asignado

    CLIENTES ||--o{ VEHICULOS : posee

    FACTURAS ||--|{ DETALLE_FACTURAS : contiene

    CLIENTES {
        bigint cliente_id PK
        varchar numero_documento UK
        varchar nombres
        boolean estado
    }
    VEHICULOS {
        bigint vehiculo_id PK
        bigint cliente_id FK
        varchar placa UK
        varchar marca
        int kilometraje_actual
    }
    MECANICOS {
        bigint mecanico_id PK
        varchar numero_documento UK
        varchar nombres
        varchar especialidad
        boolean estado
    }
    PRODUCTO {
        bigint producto_id PK
        varchar codigo UK
        varchar categoria
        varchar unidad_medida
        varchar ubicacion_almacen
        double stock_actual
        double saldo_minimo
        double saldo_maximo
        double precio
        varchar estado
    }
    TIPO_SERVICIOS {
        bigint tipo_servicio_id PK
        varchar nombre UK
        decimal precio_base
        boolean estado
    }
    FACTURAS {
        bigint factura_id PK
        varchar numero_factura UK
        bigint cliente_id
        bigint vehiculo_id
        bigint mecanico_id
        int kilometraje_atencion
        boolean inventario_sincronizado
        varchar estado_sincronizacion
        decimal subtotal
        decimal iva
        decimal total
        varchar estado
    }
    DETALLE_FACTURAS {
        bigint detalle_factura_id PK
        bigint factura_id FK
        varchar tipo_item
        bigint producto_id
        bigint tipo_servicio_id
        decimal cantidad
        decimal valor_unitario
        decimal subtotal
    }
```

## Propiedad de Tablas

| Esquema | Usuario SQL | Tablas |
| :--- | :--- | :--- |
| `mototaller_portal` | `mototaller_portal_user` | `roles`, `usuario`, `usuario_roles` |
| `mototaller_clientes` | `mototaller_clientes_user` | `clientes`, `vehiculos` |
| `mototaller_mecanicos` | `mototaller_mecanicos_user` | `mecanicos` |
| `mototaller_catalogo` | `mototaller_catalogo_user` | `producto`, `tipo_servicios` |
| `mototaller_facturacion` | `mototaller_facturacion_user` | `facturas`, `detalle_facturas` |

## Flujo de Emisión de Factura y Recuperación ante Fallos Parciales

1. **Validación remota previa:** `facturacion-service` consulta cliente, vehículo (pertenencia y kilometraje `>=` actual), mecánico, servicios y productos (estado `ACTIVO` y `stock_actual >= cantidad`). Si algo falla, no se escribe en ninguna base de datos.
2. **Transacción local (`mototaller_facturacion`):** Inserta factura y detalles con `inventario_sincronizado = FALSE` y `estado_sincronizacion = PENDIENTE_SINCRONIZACION`.
3. **Sincronización de inventario (`catalogo-service`):** Descuenta las cantidades en lote (`POST /api/v1/productos/ajustar-stock`). Al confirmar, marca `inventario_sincronizado = TRUE`.
4. **Sincronización de kilometraje (`clientes-vehiculos-service`):** Actualiza el odómetro de forma idempotente (`PATCH /api/v1/vehiculos/{id}/kilometraje`).
5. **Estado final:** Si todos los pasos requeridos culminan con éxito, la factura queda en `SINCRONIZADO`. Si alguno falla por red o timeout, permanece en `PENDIENTE_SINCRONIZACION` con el diagnóstico en `detalle_sincronizacion`.
6. **Reintento seguro (`POST /api/v1/facturas/{id}/reintentar-sincronizacion`):** Revisa `inventario_sincronizado` para evitar dobles descuentos y solo ejecuta los pasos aún pendientes.
7. **Edición / Eliminación:** En ediciones se envía el **delta neto** (`cantidadAnterior - cantidadNueva`) a `catalogo-service`; al eliminar una factura con `inventario_sincronizado = TRUE` se restituye el stock antes de borrar localmente.

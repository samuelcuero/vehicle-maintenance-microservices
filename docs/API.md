# Referencia de APIs REST — MotoTaller Platform

Todos los endpoints `/api/v1/**` (excepto `GET /api/v1/health`) requieren la cabecera de autenticación entre servicios:

```text
X-MotoTaller-API-Key: mototaller-dev-api-key-2026
X-MotoTaller-User: operador   # opcional, trazabilidad del actor
```

## Contrato de Error (`ApiErrorResponse`)

```json
{
  "timestamp": "2026-12-30T12:00:00",
  "status": 400,
  "codigo": "REGLA_NEGOCIO",
  "mensaje": "Stock insuficiente para 'Bujía de iridio'. Disponible: 3.00, requerido: 5.00.",
  "campo": "stockActual",
  "erroresCampo": {},
  "ruta": "/api/v1/productos/ajustar-stock"
}
```

Códigos HTTP utilizados: `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `401 Unauthorized`, `404 Not Found`, `409 Conflict`, `503 Service Unavailable`.

---

## `clientes-vehiculos-service` (`:8081`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Estado del servicio (público) |
| `GET` | `/api/v1/clientes?filtro=` | Listar o buscar clientes |
| `GET` | `/api/v1/clientes/{id}` | Obtener cliente por ID |
| `GET` | `/api/v1/clientes/documento/{doc}` | Buscar por documento (verificación post-timeout) |
| `POST` | `/api/v1/clientes` | Crear cliente |
| `PUT` | `/api/v1/clientes/{id}` | Actualizar cliente |
| `DELETE` | `/api/v1/clientes/{id}` | Eliminar (valida vehículos locales y facturas remotas) |
| `GET` | `/api/v1/vehiculos?filtro=` | Listar o buscar vehículos |
| `GET` | `/api/v1/vehiculos/{id}` | Obtener vehículo por ID |
| `GET` | `/api/v1/vehiculos/placa/{placa}` | Buscar por placa |
| `POST` | `/api/v1/vehiculos` | Crear vehículo |
| `PUT` | `/api/v1/vehiculos/{id}` | Actualizar vehículo |
| `PATCH` | `/api/v1/vehiculos/{id}/kilometraje` | Actualización idempotente de kilometraje (`>=` actual) |
| `DELETE` | `/api/v1/vehiculos/{id}` | Eliminar (valida facturas remotas) |

## `mecanicos-service` (`:8082`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Estado del servicio (público) |
| `GET` | `/api/v1/mecanicos?filtro=` | Listar o buscar mecánicos |
| `GET` | `/api/v1/mecanicos/{id}` | Obtener mecánico por ID |
| `GET` | `/api/v1/mecanicos/documento/{doc}` | Buscar por documento |
| `POST` | `/api/v1/mecanicos` | Crear mecánico |
| `PUT` | `/api/v1/mecanicos/{id}` | Actualizar mecánico |
| `DELETE` | `/api/v1/mecanicos/{id}` | Eliminar (valida facturas remotas) |

## `catalogo-service` (`:8083`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Estado del servicio (público) |
| `GET` | `/api/v1/productos?filtro=` | Listar o buscar productos |
| `GET` | `/api/v1/productos/{id}` | Obtener producto por ID |
| `GET` | `/api/v1/productos/codigo/{codigo}` | Buscar por código |
| `POST` | `/api/v1/productos` | Crear producto con `categoria`, `unidadMedida`, `ubicacionAlmacen` y `stockActual` |
| `PUT` | `/api/v1/productos/{id}` | Actualizar producto |
| `POST` | `/api/v1/productos/ajustar-stock` | Ajuste transaccional por lote (`cantidadDelta < 0` descuenta, `> 0` repone) |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar (valida referencias en detalles de factura) |
| `GET` | `/api/v1/tipo-servicios?filtro=` | Listar o buscar tipos de servicio |
| `GET` | `/api/v1/tipo-servicios/{id}` | Obtener tipo de servicio por ID |
| `GET` | `/api/v1/tipo-servicios/nombre/{nombre}` | Buscar por nombre |
| `POST` | `/api/v1/tipo-servicios` | Crear tipo de servicio |
| `PUT` | `/api/v1/tipo-servicios/{id}` | Actualizar tipo de servicio |
| `DELETE` | `/api/v1/tipo-servicios/{id}` | Eliminar (valida referencias en detalles de factura) |

## `facturacion-service` (`:8084`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Estado del servicio (público) |
| `GET` | `/api/v1/facturas?filtro=` | Listar o buscar facturas |
| `GET` | `/api/v1/facturas/{id}` | Obtener factura completa con detalles |
| `GET` | `/api/v1/facturas/numero/{numero}` | Buscar por número (verificación post-timeout) |
| `GET` | `/api/v1/facturas/referencias` | Verificar referencias por `clienteId`, `vehiculoId`, `mecanicoId`, `productoId` o `tipoServicioId` |
| `POST` | `/api/v1/facturas` | Crear factura (valida referencias/stock, recalcula IVA 19 %, descuenta stock y actualiza km) |
| `PUT` | `/api/v1/facturas/{id}` | Actualizar factura (aplica delta neto de stock y sincroniza km) |
| `POST` | `/api/v1/facturas/{id}/reintentar-sincronizacion` | Reintenta únicamente pasos pendientes de stock/km |
| `DELETE` | `/api/v1/facturas/{id}` | Restituye stock (si aplica) y elimina factura y detalles |

## Ejemplos rápidos con `curl`

```bash
# Salud pública
curl -s http://localhost:8083/api/v1/health

# Consulta protegida con API Key
curl -s -H "X-MotoTaller-API-Key: mototaller-dev-api-key-2026" \
  http://localhost:8083/api/v1/productos

# Ajuste de stock por lote
curl -s -X POST \
  -H "X-MotoTaller-API-Key: mototaller-dev-api-key-2026" \
  -H "Content-Type: application/json" \
  -d '[{"productoId": 1, "cantidadDelta": -2}]' \
  http://localhost:8083/api/v1/productos/ajustar-stock
```

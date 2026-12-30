# MotoTaller Platform

Plataforma distribuida para la gestión de talleres y mantenimiento vehicular, construida con una arquitectura de **microservicios en Spring Boot 4 + Java 17 + MariaDB**, **Database-per-Service** y un portal web seguro con **Spring MVC, Thymeleaf y Spring Security**.

## Arquitectura

```mermaid
flowchart LR
    U["Navegador Web"] --> P["portal-web (:8080)"]
    P --> DB0[("mototaller_portal")]

    P -->|"REST + X-MotoTaller-API-Key"| CV["clientes-vehiculos-service (:8081)"]
    P -->|"REST + X-MotoTaller-API-Key"| M["mecanicos-service (:8082)"]
    P -->|"REST + X-MotoTaller-API-Key"| C["catalogo-service (:8083)"]
    P -->|"REST + X-MotoTaller-API-Key"| F["facturacion-service (:8084)"]

    F -->|"Valida cliente/vehículo + PATCH km"| CV
    F -->|"Valida mecánico"| M
    F -->|"Valida catálogo + ajuste de stock"| C

    CV --> DB1[("mototaller_clientes")]
    M --> DB2[("mototaller_mecanicos")]
    C --> DB3[("mototaller_catalogo")]
    F --> DB4[("mototaller_facturacion")]
```

| Servicio | Puerto | Esquema MariaDB | Responsabilidad |
| :--- | :---: | :--- | :--- |
| `portal-web` | `8080` | `mototaller_portal` | Autenticación de usuarios (sesiones + BCrypt + CSRF), Dashboard en vivo y UI Thymeleaf |
| `clientes-vehiculos-service` | `8081` | `mototaller_clientes` | Gestión de clientes y vehículos (`Vehiculo -> Cliente`), control de kilometraje idempotente |
| `mecanicos-service` | `8082` | `mototaller_mecanicos` | Administración del personal técnico y especialidades |
| `catalogo-service` | `8083` | `mototaller_catalogo` | Productos con **control de stock**, categorías/ubicaciones y catálogo de tipos de servicio |
| `facturacion-service` | `8084` | `mototaller_facturacion` | Facturación maestro-detalle, cálculo de IVA (19 %) en `BigDecimal` y orquestación HTTP |

## Características Técnicas Destacadas

- **Database-per-Service real:** Cada microservicio tiene su propio esquema y usuario SQL con privilegios aislados en MariaDB.
- **Control real de inventario y kilometraje entre servicios:**
  - Al registrar una factura con productos, `facturacion-service` valida disponibilidad y descuenta existencias en `catalogo-service` (`POST /api/v1/productos/ajustar-stock`).
  - Si se informa kilometraje de atención, sincroniza el odómetro en `clientes-vehiculos-service` (`PATCH /api/v1/vehiculos/{id}/kilometraje`).
  - Al editar o eliminar facturas con stock descontado, calcula deltas netos o restituye existencias automáticamente.
- **Manejo de fallos parciales y recuperación:** Si una llamada remota falla tras confirmar la factura localmente, esta queda marcada como `PENDIENTE_SINCRONIZACION` con un botón para reintentar **solo** los pasos pendientes sin duplicar facturas ni aplicar dobles descuentos.
- **Idempotencia ante timeouts:** En operaciones `POST` de creación, `portal-web` verifica por clave natural antes de reportar error tras un *read timeout*.
- **Dashboard operativo resiliente:** El panel principal (`/modulos`) consolida KPIs reales (clientes, flota, alertas de stock bajo, ingresos facturados) y el estado en línea de los 4 microservicios de negocio.
- **Seguridad en dos capas:** Sesiones HTTP + BCrypt + CSRF en el portal, y autenticación *stateless* con `X-MotoTaller-API-Key` + trazabilidad `X-MotoTaller-User` en las APIs internas.

## Arranque Rápido con Docker Compose (Recomendado)

Con Docker y Docker Compose instalados:

```bash
docker compose up -d --build
```

Una vez todos los servicios estén `healthy`, abre **`http://localhost:8080`**.

### Credenciales de demostración

- **Usuario:** `operador`
- **Contraseña:** `MotoTaller2026*`
- **API Key por defecto (APIs internas):** `mototaller-dev-api-key-2026`

> Puedes personalizar credenciales, puertos y timeouts copiando `.env.example` a `.env`.

## Ejecución Local (sin Docker)

1. Carga los esquemas aislados y datos demo en MariaDB 10.6+ / 11.x:
   ```bash
   mariadb -u root -p < sql/01-init-databases-and-users.sql
   mariadb -u root -p < sql/02-seed-demo-data.sql
   ```
2. Arranca los 5 servicios en orden (Java 17 requerido):
   ```bash
   # Linux / Bash
   ./scripts/iniciar-servicios.sh
   # Para detener:
   ./scripts/detener-servicios.sh
   ```
   ```powershell
   # Windows / PowerShell
   .\scripts\iniciar-servicios.ps1
   # Para detener:
   .\scripts\detener-servicios.ps1
   ```

## Pruebas Automatizadas

Cada servicio ejecuta su suite JUnit 5 de manera independiente usando H2 en memoria:

```bash
for svc in clientes-vehiculos-service mecanicos-service catalogo-service facturacion-service portal-web; do
  ./$svc/mvnw -f $svc/pom.xml clean test
done
```

## Documentación Técnica

- [Referencia de APIs REST (`docs/API.md`)](./docs/API.md)
- [Modelo de Datos y Sincronización (`docs/DATA_MODEL.md`)](./docs/DATA_MODEL.md)

# Microservicio de Carga de Pedidos

Microservicio para cargar pedidos desde archivos CSV con validaciones de negocio, procesamiento batch e idempotencia.

## Tecnologías

- **Java 17**
- **Spring Boot 4.0.1**
- **PostgreSQL 16**
- **Flyway** (migraciones de BD)
- **OpenAPI 3 / Swagger UI**
- **OAuth2 Resource Server (JWT)**
- **Keycloak** (servidor de autorización)

## Arquitectura

El proyecto sigue una **arquitectura hexagonal** con clara separación de capas:

```
src/main/java/com/dinet/pedidos/
├── domain/                         # Núcleo del dominio (sin dependencias externas)
│   ├── model/                      # Entidades y value objects
│   ├── port/
│   │   ├── in/                     # Puertos de entrada (casos de uso)
│   │   └── out/                    # Puertos de salida (repositorios)
│   └── service/                    # Servicios de dominio (validaciones)
├── application/                    # Capa de aplicación
│   ├── dto/                        # DTOs para parseo CSV
│   └── service/                    # Implementación de casos de uso
└── infrastructure/                 # Capa de infraestructura
    ├── adapter/
    │   ├── in/rest/                # Adaptadores de entrada (controllers)
    │   └── out/persistence/        # Adaptadores de salida (JPA)
    └── config/                     # Configuración (Security, OpenAPI, etc.)
```

## Requisitos

- **Java 17+** (verificar con `java --version`)
- **Maven 3.8+** (incluido via `./mvnw`)
- **Docker** y **Docker Compose**
- **Git**

---

## Guía de Ejecución

### Paso 1: Clonar el repositorio

```bash
git clone https://github.com/rcarlosgr/pedidos-dinet.git
cd pedidos-dinet
```

### Paso 2: Iniciar los servicios (PostgreSQL + Keycloak)

```bash
docker compose up -d
```

Esto levanta:
- **PostgreSQL** en puerto `55432`
- **Keycloak** en puerto `8180` (con realm y cliente pre-configurados)

Verificar el estado de los contenedores:
```bash
docker compose ps
```

### Paso 3: Compilar y ejecutar la aplicación

```bash
./mvnw clean spring-boot:run
```

> **Nota:** El comando `clean` es importante para evitar errores de compatibilidad si las clases fueron compiladas previamente con otra versión de Java.

Esperar hasta ver en consola:
```
Started PedidosApplication in X seconds
```

### Paso 3: Obtener el token JWT

**Opción A: Con cURL**

```bash
curl -X POST http://localhost:8180/realms/pedidos/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials" \
  -d "client_id=pedidos-api" \
  -d "client_secret=pedidos-secret-123"
```

Copiar el valor de `access_token` de la respuesta.

**Opción B: Con Postman**

1. Importar la colección `postman/Pedidos_API.postman_collection.json`
2. Ejecutar la request **Auth → Obtener Token**
3. El token se guarda automáticamente en la variable `access_token`

### Paso 4: Invocar el endpoint de carga

**Con cURL:**

```bash
# Reemplazar <TOKEN> con el access_token obtenido
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Idempotency-Key: test-001" \
  -F "file=@samples/pedidos_validos.csv"
```

**Con Postman:**

1. Ir a **Pedidos → Cargar Pedidos - Archivo Válido**
2. En el body, seleccionar el archivo `samples/pedidos_validos.csv`
3. Click en **Send**

### Paso 5: Verificar la respuesta

Respuesta exitosa:
```json
{
  "totalProcesados": 5,
  "guardados": 5,
  "conError": 0,
  "errores": [],
  "erroresPorTipo": {},
  "yaProcesado": false
}
```

---

## Casos de Validación

### Archivo con errores de validación

```bash
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Idempotency-Key: test-002" \
  -F "file=@samples/pedidos_mixtos.csv"
```

Respuesta esperada:
```json
{
  "totalProcesados": 7,
  "guardados": 2,
  "conError": 5,
  "errores": [
    {"linea": 3, "tipo": "CLIENTE_NO_ENCONTRADO", "mensaje": "Cliente no encontrado: CLI-INVALID"},
    {"linea": 4, "tipo": "FECHA_INVALIDA", "mensaje": "La fecha de entrega no puede ser pasada: 2020-01-01"}
  ],
  "erroresPorTipo": {
    "CLIENTE_NO_ENCONTRADO": 1,
    "FECHA_INVALIDA": 1,
    "ESTADO_INVALIDO": 1,
    "ZONA_INVALIDA": 1,
    "CADENA_FRIO_NO_SOPORTADA": 1
  }
}
```

### Verificación de idempotencia

Ejecutar el mismo request 2 veces con el **mismo Idempotency-Key y mismo archivo**:

```bash
# Primera ejecución - procesa normalmente
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Idempotency-Key: idempotencia-test" \
  -F "file=@samples/pedidos_volumen.csv"

# Segunda ejecución - detecta procesamiento previo
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Idempotency-Key: idempotencia-test" \
  -F "file=@samples/pedidos_volumen.csv"
```

Segunda respuesta:
```json
{
  "totalProcesados": 0,
  "guardados": 0,
  "conError": 0,
  "errores": [],
  "erroresPorTipo": {},
  "yaProcesado": true
}
```

### Request sin Idempotency-Key

```bash
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer <TOKEN>" \
  -F "file=@samples/pedidos_validos.csv"
```

Respuesta (400 Bad Request):
```json
{
  "code": "BAD_REQUEST",
  "message": "Header requerido no encontrado: Idempotency-Key",
  "details": [],
  "correlationId": "abc123..."
}
```

### Request sin autenticación

```bash
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Idempotency-Key: test" \
  -F "file=@samples/pedidos_validos.csv"
```

Respuesta: 401 Unauthorized.

---

## Documentación de la API

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## Configuración

### Variables de entorno

| Variable | Descripción | Default |
|----------|-------------|---------|
| `DB_HOST` | Host de PostgreSQL | localhost |
| `DB_PORT` | Puerto de PostgreSQL | 55432 |
| `DB_NAME` | Nombre de la base de datos | pedidos |
| `DB_USER` | Usuario de PostgreSQL | postgres |
| `DB_PASSWORD` | Contraseña de PostgreSQL | postgres |
| `BATCH_SIZE` | Tamaño del lote para inserciones | 500 |
| `OAUTH2_ISSUER_URI` | URI del emisor JWT | http://localhost:8180/realms/pedidos |

### Credenciales de desarrollo

| Servicio | Usuario | Contraseña |
|----------|---------|------------|
| Keycloak Admin | admin | admin |
| Cliente OAuth2 | pedidos-api | pedidos-secret-123 |
| PostgreSQL | postgres | postgres |

---

## Reglas de Validación

| Campo | Validación |
|-------|------------|
| `numeroPedido` | Alfanumérico, único en BD |
| `clienteId` | Debe existir en tabla `clientes` y estar activo |
| `fechaEntrega` | No puede ser fecha pasada (zona horaria America/Lima) |
| `estado` | PENDIENTE, CONFIRMADO o ENTREGADO |
| `zonaEntrega` | Debe existir en tabla `zonas` |
| `requiereRefrigeracion` | Si es `true`, la zona debe soportar refrigeración |

## Tipos de Error

- `CLIENTE_NO_ENCONTRADO`
- `ZONA_INVALIDA`
- `FECHA_INVALIDA`
- `ESTADO_INVALIDO`
- `DUPLICADO`
- `CADENA_FRIO_NO_SOPORTADA`
- `NUMERO_PEDIDO_INVALIDO`
- `FORMATO_INVALIDO`

---

## Estrategia de Batch

El procesamiento se realiza en lotes para optimizar el uso de memoria y mejorar el rendimiento:

1. **Carga de catálogos en batch**: Los clientes y zonas se cargan en una sola consulta al inicio.
2. **Verificación de duplicados en batch**: Los números de pedido existentes se consultan en una sola operación.
3. **Inserción en lotes**: Los pedidos válidos se insertan en lotes configurables (default: 500 registros).
4. **Configuración de Hibernate**: Se habilita `order_inserts` y `order_updates` para optimizar las operaciones.

### Límites

- **Tamaño máximo de archivo**: 50MB
- **Volumen esperado**: Hasta 100,000 filas por carga
- **Tamaño de lote configurable**: 500-1000 registros

---

## Ejecución de Tests

Ejecutar suite de tests:
```bash
./mvnw clean test
```

Generar reporte de cobertura:
```bash
./mvnw clean test jacoco:report
```

El reporte se genera en `target/site/jacoco/index.html`

---

## Datos de Referencia

Las migraciones incluyen datos de referencia:

**Clientes:**
| ID | Activo |
|----|--------|
| CLI-123 | ✓ |
| CLI-456 | ✓ |
| CLI-789 | ✓ |
| CLI-999 | ✓ |
| CLI-001 | ✗ |

**Zonas:**
| ID | Soporta Refrigeración |
|----|----------------------|
| ZONA1 | ✓ |
| ZONA2 | ✓ |
| ZONA3 | ✗ |
| ZONA4 | ✗ |
| ZONA5 | ✓ |

---

## Detener los servicios

```bash
docker compose down
```

Para eliminar también los volúmenes (datos persistidos):
```bash
docker compose down -v
```

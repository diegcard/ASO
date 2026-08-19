# Servicio ASO — Simulador de Créditos

Servicio de ejemplo para el ejercicio de diseño técnico del semillero.

- **URI del servicio:** `/loan-products/v0`
- **Categoría:** Product / Financing
- **Almacenamiento:** `ConcurrentHashMap` en memoria, en el lugar donde un ASO real llamaría a una
  transacción APX.

## Arquitectura en capas

```
facade/LoanSimulatorAso          Recibe HTTP, extrae parámetros, delega. Sin lógica de negocio.
facade/ApiExceptionHandler       Traduce excepciones de negocio a códigos HTTP y al JSON de error.
business/*Aso (interfaces)       Contrato de la capa Business.
business/impl/*Impl              Validaciones, orquestación y armado de la respuesta.
business/calculator              Cálculo financiero (sistema francés, BigDecimal).
business/repository              Los HashMap. Sustituyen al backend APX.
business/dao                     Modelo del "backend".
business/dto                     Modelo del contrato público.
business/mapper                  MapStruct, DAO <-> DTO.
business/exception               Errores de negocio con su código.
```

## Endpoints

| Verbo | Endpoint | Códigos |
|---|---|---|
| GET | `/loan-products/v0?type={type}&currency={currency}` | 200, 500 |
| GET | `/loan-products/v0/{productId}` | 200, 404, 500 |
| POST | `/loan-products/v0/{productId}/simulations?includeSchedule={bool}` | 201, 400, 404, 422, 500 |
| GET | `/loan-products/v0/simulations/{simulationId}?includeSchedule={bool}` | 200, 404, 500 |

## Datos de entrada — POST simulación

| Nombre | Tipo | Ubicación | Oblig. | Descripción |
|---|---|---|---|---|
| `productId` | String | path | Sí | Código del producto de crédito |
| `amount` | Number | body | Sí | Monto solicitado |
| `termMonths` | Integer | body | Sí | Plazo en meses |
| `currency` | String | body | No | ISO-4217. Default `COP` |
| `customerDocumentNumber` | String | body | No | Documento del cliente |
| `includeSchedule` | Boolean | query | No | Incluir tabla de amortización. Default `false` |

## Códigos de error

| HTTP | Código de negocio | Causa |
|---|---|---|
| 400 | `INVALID_REQUEST` | Campo obligatorio ausente, valor no positivo o JSON ilegible |
| 404 | `PRODUCT_NOT_FOUND` | El `productId` no está en el catálogo |
| 404 | `SIMULATION_NOT_FOUND` | El `simulationId` no está en memoria |
| 422 | `PRODUCT_NOT_AVAILABLE` | El producto existe pero está descontinuado |
| 422 | `CURRENCY_NOT_SUPPORTED` | La moneda no corresponde a la del producto |
| 422 | `AMOUNT_OUT_OF_RANGE` | Monto fuera de `[minAmount, maxAmount]` |
| 422 | `TERM_OUT_OF_RANGE` | Plazo fuera de `[minTermMonths, maxTermMonths]` |
| 500 | `UNEXPECTED_ERROR` | Cualquier fallo no controlado |

## Catálogo precargado

| productId | Producto | Tasa NA | Monto | Plazo | Estado |
|---|---|---|---|---|---|
| `LP-FREE-001` | Libre inversión | 18.00% | 1M – 80M | 6 – 60 | ACTIVE |
| `LP-VEHI-002` | Vehículo | 13.20% | 15M – 250M | 12 – 84 | ACTIVE |
| `LP-MORT-003` | Hipotecario | 10.80% | 50M – 900M | 60 – 240 | ACTIVE |
| `LP-PAYR-004` | Libranza | 15.60% | 2M – 120M | 12 – 96 | ACTIVE |
| `LP-EDUC-005` | Educativo | 12.00% | 1M – 40M | 6 – 48 | INACTIVE |

`LP-EDUC-005` está inactivo a propósito, para poder demostrar el 422 `PRODUCT_NOT_AVAILABLE`.

## Ejecutar

```bash
./mvnw spring-boot:run
```

```bash
curl -X POST "http://localhost:8080/loan-products/v0/LP-FREE-001/simulations?includeSchedule=true" -H "Content-Type: application/json" -d "{\"amount\":10000000,\"termMonths\":24}"
```

## Pruebas

```bash
./mvnw test
```

32 pruebas propias del simulador: cálculo financiero, consulta del catálogo, caso de éxito de la
simulación y un caso por cada código de error del contrato.

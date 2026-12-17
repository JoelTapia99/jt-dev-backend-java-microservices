# API REST y guía de validación

[Volver al README](../README.md)

URL base predeterminada: `http://localhost:8080`. Enviar JSON con `Content-Type: application/json` cuando exista cuerpo. Los identificadores son UUID. Los ejemplos ilustran el contrato; sustituir los UUID por los valores reales devueltos durante la prueba.

## 1. Clientes — Customer (Cliente) y Person (Persona)

| Método | Ruta | Resultado exitoso |
|---|---|---|
| POST | `/clientes` | 201 + Location |
| GET | `/clientes` | 200 |
| GET | `/clientes/{customerId}` | 200 |
| PUT | `/clientes/{customerId}` | 200 |
| PATCH | `/clientes/{customerId}` | 200 |
| DELETE | `/clientes/{customerId}` | 204 |

### Crear cliente

```http
POST /clientes
```

```json
{
  "name": "Jose Lema",
  "gender": "MALE",
  "age": 30,
  "identification": "1712345678",
  "address": "Otavalo sn y principal",
  "phone": "098254785",
  "password": "1234",
  "active": true
}
```

`name` = nombre; `gender` = género (`MALE`, `FEMALE`, `OTHER`); `age` = edad; `identification` = identificación; `address` = dirección; `phone` = teléfono; `password` = contraseña; `active` = estado activo. La contraseña del ejemplo es solo para pruebas.

La respuesta incluye `customerId` (identificador público del cliente), nombre, género, edad, identificación, dirección, teléfono y estado. No devuelve contraseña ni hash.

Para una actualización parcial:

```http
PATCH /clientes/{customerId}
```

```json
{"address":"Quito"}
```

La actualización y eliminación generan eventos para sincronizar la referencia local de Account.

## 2. Cuentas — Account (Cuenta bancaria)

| Método | Ruta | Resultado exitoso |
|---|---|---|
| POST | `/cuentas` | 201 + Location |
| GET | `/cuentas` | 200 |
| GET | `/cuentas?customerId={uuid}` | 200 |
| GET | `/cuentas/{id}` | 200 |
| PUT | `/cuentas/{id}` | 200 |
| PATCH | `/cuentas/{id}` | 200 |
| DELETE | `/cuentas/{id}` | 204 |

### Crear cuenta

```http
POST /cuentas
```

```json
{
  "customerId": "70ab6633-e50e-4ddd-8634-3cdd98c7ad90",
  "accountNumber": "478758",
  "accountType": "SAVINGS",
  "initialBalance": 1000.00,
  "active": true
}
```

`accountNumber` = número de cuenta (6 a 20 dígitos); `accountType` = tipo (`SAVINGS`, ahorros; `CHECKING`, corriente); `initialBalance` = saldo inicial. La respuesta contiene `id` (identificador de cuenta) y `availableBalance` (saldo disponible).

Se requiere que la referencia del cliente exista y esté activa. Como la sincronización es asíncrona, comprobar el procesamiento del evento antes de crear la cuenta. El número de cuenta es único. El saldo inicial y número de cuenta no se editan mediante la actualización ordinaria.

```http
PUT /cuentas/{id}
```

```json
{"accountType":"CHECKING","active":true}
```

Para PATCH puede enviarse únicamente el atributo que se desea modificar. La eliminación está condicionada por las restricciones de saldo e historial de movimientos.

## 3. Movimientos — Transaction (Movimiento bancario)

| Método | Ruta | Resultado exitoso |
|---|---|---|
| POST | `/movimientos` | 201 + Location |
| GET | `/movimientos` | 200 |
| GET | `/movimientos?accountId={uuid}` | 200 |
| GET | `/movimientos/{id}` | 200 |
| PUT | `/movimientos/{id}` | 200 |
| PATCH | `/movimientos/{id}` | 200 |
| DELETE | `/movimientos/{id}` | 204 |

### Depósito

```http
POST /movimientos
```

```json
{
  "accountId": "a80c2281-8037-4698-a28e-64b8c0e8d265",
  "transactionType": "DEPOSIT",
  "amount": 500.00
}
```

### Retiro

```json
{
  "accountId": "a80c2281-8037-4698-a28e-64b8c0e8d265",
  "transactionType": "WITHDRAWAL",
  "amount": -300.00
}
```

`transactionType` = tipo de movimiento (`DEPOSIT`, depósito; `WITHDRAWAL`, retiro); `amount` = importe con signo; `date` = fecha de registro; `balance` = saldo resultante. La fecha y los identificadores del movimiento son generados por la aplicación.

Con saldo inicial 1000, ambas operaciones deben producir saldos 1500 y 1200 respectivamente. Un retiro de -1500 en ese punto debe devolver HTTP 400, con la propiedad `message` igual a `Saldo no disponible`, sin modificar los registros.

### Actualizar depósito

```http
PUT /movimientos/{depositId}
```

```json
{"transactionType":"DEPOSIT","amount":800.00}
```

Luego de esta edición, el saldo histórico del depósito pasa a 1800 y el del retiro posterior a 1500. Con un PATCH del retiro a -400, el saldo final pasa a 1400; al eliminar ese retiro, el saldo final pasa a 1800. Una edición que produjera saldos históricos negativos debe rechazarse.

## 4. Reportes — Account Statement (Estado de cuenta)

```http
GET /reportes?customerId=70ab6633-e50e-4ddd-8634-3cdd98c7ad90&fecha=2026-12-01,2026-12-17
```

| Parámetro | Descripción |
|---|---|
| `customerId` | Identificador público UUID del cliente, obligatorio |
| `fecha` | Dos fechas ISO separadas por coma (`yyyy-MM-dd,yyyy-MM-dd`), obligatorio |

Las fechas son inclusivas en la zona `America/Guayaquil`. Para comprobar movimientos recién creados, elegir un rango que incluya la fecha actual de negocio.

Ejemplo ilustrativo antes de editar o eliminar movimientos:

```json
{
  "customerId": "70ab6633-e50e-4ddd-8634-3cdd98c7ad90",
  "customerName": "Jose Lema",
  "customerActive": true,
  "startDate": "2026-12-01",
  "endDate": "2026-12-17",
  "accounts": [
    {
      "accountId": "a80c2281-8037-4698-a28e-64b8c0e8d265",
      "accountNumber": "478758",
      "accountType": "SAVINGS",
      "active": true,
      "initialBalance": 1000.00,
      "openingBalance": 1000.00,
      "closingBalance": 1200.00,
      "availableBalance": 1200.00,
      "totalDeposits": 500.00,
      "totalWithdrawals": 300.00,
      "transactions": [
        {
          "id": "e42622a8-7751-456a-9a9e-fbf484729fd8",
          "date": "2026-12-10T12:00:00Z",
          "transactionType": "DEPOSIT",
          "amount": 500.00,
          "balance": 1500.00
        },
        {
          "id": "a77679bd-c094-4420-992a-ac1d62625382",
          "date": "2026-12-12T12:00:00Z",
          "transactionType": "WITHDRAWAL",
          "amount": -300.00,
          "balance": 1200.00
        }
      ]
    }
  ]
}
```

`openingBalance` = saldo de apertura del período; `closingBalance` = saldo de cierre; `availableBalance` = saldo disponible actual; `totalDeposits` = depósitos acumulados; `totalWithdrawals` = retiros acumulados como magnitud positiva; `transactions` = movimientos.

## 5. Manejo de errores

El manejo transversal de excepciones se realiza mediante `GlobalExceptionHandler` (manejador global de excepciones). Los resultados esperados incluyen:

| HTTP | Caso |
|---|---|
| 400 | Datos inválidos, UUID o enum inválidos, saldo insuficiente, cliente inactivo al crear cuenta, rango de fechas inválido |
| 404 | Cliente, cuenta, movimiento o referencia no encontrada |
| 409 | Conflicto de recursos, unicidad o concurrencia según excepción |

No se debe confundir un 404 por referencia aún no sincronizada con un fallo definitivo de creación del cliente. Verificar RabbitMQ y la proyección local antes de repetir una operación.

## 6. Guía de Postman

Crear o importar una colección con carpetas `Customers` (Clientes), `Accounts` (Cuentas), `Transactions` (Movimientos) y `Reports` (Reportes). Configurar un entorno local:

| Variable | Valor |
|---|---|
| `BASE_URL` | `http://localhost:8080` |
| `CUSTOMER_ID` | Se obtiene del POST de cliente |
| `ACCOUNT_ID` | Se obtiene del POST de cuenta |
| `DEPOSIT_ID` | Se obtiene del POST de depósito |
| `WITHDRAWAL_ID` | Se obtiene del POST de retiro |

Ejemplo de script Post-response para creación de cliente:

```javascript
pm.test("Cliente creado", () => {
  pm.response.to.have.status(201);
  const body = pm.response.json();
  pm.expect(body).to.have.property("customerId");
  pm.expect(body).not.to.have.property("password");
  pm.expect(body).not.to.have.property("passwordHash");
  pm.environment.set("CUSTOMER_ID", body.customerId);
});
```

Para cuentas y movimientos, guardar `pm.response.json().id` en la variable correspondiente solo cuando la respuesta sea exitosa. Utilizar `{{BASE_URL}}/clientes`, `{{BASE_URL}}/cuentas` y demás rutas. No incluir credenciales reales ni datos personales en el JSON exportado.

### Matriz de aceptación

| Caso | Verificación esperada | Requisito |
|---|---|---|
| Crear, consultar, editar y eliminar clientes, cuentas y movimientos | HTTP y persistencia coherentes; eliminación sujeta a restricciones | F1 |
| Depósito 500 y retiro -300 desde 1000 | Saldo 1200 y dos movimientos | F2 |
| Retiro -1500 desde 1200 | HTTP 400, mensaje exacto, saldo sin cambios | F3 |
| Reporte por cliente y fechas | Cuentas, saldos y movimientos correspondientes | F4 |
| Ejecutar Surefire | Pruebas unitarias y MockMvc sin fallos | F5 y requisito de endpoints |
| Ejecutar Failsafe con Docker | Integración PostgreSQL ejecutada, sin fallos ni omisiones | F6 |
| Levantar Compose con volúmenes nuevos | Esquema creado y servicios accesibles | F7 |
| Crear, actualizar y eliminar cliente | Referencia local sincronizada, eliminación marca inactivo | Comunicación asíncrona |

Al finalizar, exportar la colección desde Postman en formato JSON (v2.1) e incluirla en el repositorio. Exportar el entorno local sin secretos si se considera útil. Esta guía no sustituye la colección JSON requerida por la prueba técnica.

## 7. Diagnóstico rápido

```powershell
docker compose ps
docker compose logs --tail=100 ms-customer-server ms-account-server rabbitmq ms-gateway
```

Para verificar la proyección local sin exponer credenciales en los comandos:

```powershell
docker compose exec account-db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT customer_id, name, active FROM customer_references;"'
```

Si el Gateway devuelve un error de disponibilidad, verificar el registro de servicios en Eureka. Si la cuenta no puede crearse para un cliente recién registrado, comprobar la cola, la DLQ y los logs del consumidor. Los scripts de inicialización solo se ejecutan sobre volúmenes PostgreSQL nuevos; si falla Hibernate con `validate`, revisar el esquema y la configuración antes de eliminar datos.

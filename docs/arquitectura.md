# Arquitectura y decisiones técnicas

[Volver al README](../README.md)

## 1. Separación de servicios

El dominio se divide en dos microservicios de negocio, tal como solicita la prueba técnica. Customer es propietario de Persona y Cliente; Account es propietario de Cuenta y Movimiento. El segundo mantiene una referencia local de Cliente, suficiente para validar cuentas y generar reportes sin consultar al primer servicio de forma síncrona.

La solución adopta **arquitectura de microservicios**, **arquitectura limpia (Clean Architecture)**, **arquitectura por funcionalidades (Vertical Slice Architecture)**, **diseño dirigido por el dominio (DDD)** y **arquitectura orientada a eventos (Event-Driven Architecture)**. No se afirma que implemente todas las variantes de estos enfoques ni patrones avanzados como Event Sourcing.

## 2. Capas y dirección de dependencias

```mermaid
flowchart TD
    API[API: controladores y DTO] --> APP[Aplicación: servicios y casos de uso]
    APP --> DOMAIN[Dominio: modelos e invariantes]
    APP --> PORT[Contratos de repositorio y eventos]
    INFRA[Infraestructura: JPA y RabbitMQ] -. implementa .-> PORT
    INFRA --> DOMAIN
    CONFIG[Configuración de beans] --> APP
    CONFIG --> INFRA
```

| Capa | Responsabilidad | Ejemplo |
|---|---|---|
| `api` | Recibir solicitudes, validar y traducir contratos HTTP | `CustomerController` (controlador de clientes) |
| `application` | Orquestar operaciones, definir casos de uso y contratos | `CustomerService` (servicio de clientes), `CreateAccountUseCase` (caso de uso de creación de cuenta) |
| `domain` | Encapsular reglas e invariantes sin acoplarlas a JPA | `Account` (cuenta), `Transaction` (movimiento), `DateRange` (rango de fechas) |
| `infrastructure` | Implementar persistencia y mensajería; configurar dependencias | `TransactionRepositoryImpl` (implementación del repositorio de movimientos), `ReportBeanConfig` (configuración de beans de reportes) |

La organización por funcionalidades agrupa `customer` (cliente), `account` (cuenta), `transaction` (movimiento), `customerreference` (referencia de cliente) y `report` (reporte). Los elementos transversales se concentran en `shared` (compartido). Los servicios de aplicación actúan como fachadas: las operaciones simples pueden resolverse allí y las complejas se delegan a casos de uso, evitando una clase por operación sin necesidad.

El patrón Repository abstrae la persistencia. La inversión de dependencias se aplica cuando los casos de uso consumen interfaces como `AccountRepository` (repositorio de cuentas), mientras las implementaciones concretas pertenecen a infraestructura. Las transacciones se definen en la aplicación con Spring, por lo que la aplicación conserva una dependencia pragmática del framework; el dominio no utiliza anotaciones JPA.

## 3. Modelo de dominio y persistencia

| Clase de dominio | Nombre en español | Responsabilidad |
|---|---|---|
| `Person` | Persona | Identidad y datos personales. |
| `Customer` | Cliente | Especialización de Persona, identificador público, estado y hash de contraseña. |
| `Account` | Cuenta bancaria | Número, tipo, saldo inicial, saldo disponible y reglas de depósito/retiro. |
| `Transaction` | Movimiento bancario | Fecha, tipo, importe con signo, saldo resultante y secuencia. |
| `CustomerReference` | Referencia local de cliente | Proyección del identificador, nombre y estado. |
| `DateRange` | Rango de fechas | Objeto de valor inmutable que valida e interpreta los límites del reporte. |

Se distinguen los modelos de dominio de las entidades de persistencia (`PersonEntity`, `CustomerEntity`, `AccountEntity`, `TransactionEntity` y `CustomerReferenceEntity`), respectivamente entidades JPA de Persona, Cliente, Cuenta, Movimiento y Referencia de cliente.

### Base de datos del microservicio Customer

```mermaid
erDiagram
    PERSONS ||--o| CUSTOMERS : especializacion
    PERSONS {
        uuid id PK
        varchar name
        varchar gender
        integer age
        varchar identification UK
        varchar address
        varchar phone
    }
    CUSTOMERS {
        uuid id PK,FK
        uuid customer_id UK
        varchar password_hash
        boolean active
    }
```

Herencia JPA `JOINED`: la clave primaria de `customers` referencia a `persons`. El identificador público `customer_id` es distinto del identificador interno de Persona.

### Base de datos del microservicio Account

```mermaid
erDiagram
    ACCOUNTS ||--o{ TRANSACTIONS : contiene
    CUSTOMER_REFERENCES ||..o{ ACCOUNTS : asociacion_logica
    CUSTOMER_REFERENCES {
        uuid customer_id PK
        varchar name
        boolean active
    }
    ACCOUNTS {
        uuid id PK
        uuid customer_id
        varchar account_number UK
        varchar account_type
        numeric initial_balance
        numeric available_balance
        boolean active
        bigint version
    }
    TRANSACTIONS {
        uuid id PK
        uuid account_id FK
        timestamptz transaction_date
        varchar transaction_type
        numeric amount
        numeric balance
        bigint sequence_number
    }
```

La relación de referencia de cliente con cuentas es lógica, validada en aplicación, sin FK declarada. La relación de movimientos con cuentas sí es una FK. La combinación `(account_id, sequence_number)` es única. Las cantidades utilizan `NUMERIC(19,2)`, con restricciones de signo, saldo no negativo y tipos permitidos. Los índices principales son `idx_accounts_customer_id` e `idx_transactions_account_date`.

## 4. Comunicación asíncrona

```mermaid
sequenceDiagram
    actor U as Cliente HTTP
    participant C as Customer Service (Clientes)
    participant DB as customer_db
    participant R as RabbitMQ
    participant A as Account Service (Cuentas)
    participant P as account_db
    U->>C: POST /clientes
    C->>DB: Persistir cliente
    DB-->>C: Commit
    C->>R: customer.created
    C-->>U: HTTP 201
    R->>A: Entregar evento
    A->>P: Guardar referencia local
    A-->>R: Confirmación de consumo
```

El contrato `CustomerEventPublisher` (publicador de eventos de cliente) desacopla la aplicación de RabbitMQ. `RabbitCustomerEventPublisher` (publicador RabbitMQ de eventos de cliente) serializa el evento a JSON y registra un callback `afterCommit` si existe sincronización transaccional. `CustomerEventConsumer` (consumidor de eventos de cliente) procesa el mensaje y actualiza la proyección mediante `CustomerReferenceService` (servicio de referencias de cliente).

| Recurso | Identificador |
|---|---|
| Exchange de tipo topic, durable | `customer.events.exchange` |
| Cola principal durable | `account.customer.events.queue` |
| Binding | `customer.*` |
| Cola de mensajes rechazados (DLQ) | `account.customer.events.dlq` |
| Creación | `customer.created` |
| Actualización | `customer.updated` |
| Eliminación | `customer.deleted` |

Ejemplo de mensaje (la routing key se envía como metadato):

```json
{"customerId":"70ab6633-e50e-4ddd-8634-3cdd98c7ad90","name":"Jose Lema","active":true}
```

No se transmiten contraseña, hash, identificación, domicilio ni teléfono. La eliminación conserva la proyección como inactiva para consultas históricas. La creación de cuentas exige una referencia existente y activa. Los errores de consumo no se reencolan por defecto y pueden dirigirse a la DLQ según la configuración.

**Garantías y límites:** la publicación posterior al commit evita emitir un evento antes de confirmar los datos; no evita la pérdida de eventos si el broker falla después del commit. No hay Transactional Outbox, confirmaciones explícitas del publicador, versionado de eventos ni recuperación automática de la DLQ. La proyección puede quedar temporalmente atrasada y requiere sincronizar los clientes preexistentes.

## 5. Operaciones monetarias y concurrencia

```mermaid
sequenceDiagram
    actor U as Cliente HTTP
    participant S as TransactionService (Servicio de movimientos)
    participant A as AccountRepository (Repositorio de cuentas)
    participant T as TransactionRepository (Repositorio de movimientos)
    U->>S: POST /movimientos
    Note over S,T: Transacción de aplicación
    S->>A: Buscar cuenta con bloqueo de escritura
    S->>T: Consultar última secuencia
    S->>S: Validar tipo, signo, estado y saldo
    alt Operación válida
        S->>A: Guardar saldo actualizado
        S->>T: Guardar movimiento
        S-->>U: HTTP 201 tras commit
    else Saldo insuficiente
        S-->>U: HTTP 400 - Saldo no disponible
    end
```

`CreateTransactionUseCase` (caso de uso de registro de movimiento) aplica el comportamiento `deposit` (depositar) o `withdraw` (retirar) del modelo Cuenta. Los retiros se representan mediante importes negativos y los depósitos mediante positivos. Se utiliza `BigDecimal` para evitar imprecisiones del punto flotante.

`UpdateTransactionUseCase` (caso de uso de actualización de movimiento), `DeleteTransactionUseCase` (caso de uso de eliminación de movimiento) y `RecalculateBalanceUseCase` (caso de uso de recálculo de saldo) permiten reconstruir los saldos históricos por secuencia desde el saldo inicial. Las escrituras se agrupan en una transacción de aplicación. El bloqueo pesimista de escritura sobre la cuenta serializa los movimientos de una misma cuenta; `@Version` añade control optimista sobre la entidad de persistencia.

No se afirma que las pruebas actuales demuestren todas las condiciones de concurrencia o rollback tras un fallo de escritura. La modificación y eliminación de movimientos responde al CRUD pedido por el enunciado; un sistema contable productivo podría utilizar asientos inmutables y reversos.

## 6. Reportes

`GenerateAccountStatementUseCase` (caso de uso de generación de estado de cuenta) consulta la proyección del cliente, sus cuentas y movimientos. `ReportService` (servicio de reportes) ejecuta una transacción de solo lectura con aislamiento `REPEATABLE_READ`, buscando una visión consistente de PostgreSQL durante las consultas.

`DateRange` (rango de fechas) convierte los límites de calendario local en instantes: inicio del primer día incluido y comienzo del día siguiente al último excluido. La zona de negocio es `America/Guayaquil`.

- Saldo original: importe inicial al crear la cuenta.
- Saldo de apertura: saldo inicial más movimientos anteriores al período.
- Saldo de cierre: apertura más depósitos menos retiros del período.
- Saldo disponible: saldo actual persistido, que puede diferir del cierre histórico.

Las cuentas sin movimientos se incluyen en el resultado. El reporte refleja la historia reconstruida actual, no una fotografía inmutable previa a ediciones. No se filtra por fecha de creación de la cuenta porque el modelo no la almacena.

## 7. Evaluación de atributos de calidad

| Atributo | Implementado | Evolución propuesta |
|---|---|---|
| Rendimiento | Índices, proyección local | Agregación SQL, paginación, medir consultas |
| Escalabilidad | Servicios separados, descubrimiento, gateway, mensajería | Pruebas de carga y despliegue con réplicas |
| Resiliencia | Colas durables, DLQ, healthchecks de infraestructura y políticas de reinicio | Outbox, publisher confirms, reintentos controlados, observabilidad |
| Mantenibilidad | Capas por feature, repositorios, excepciones centralizadas y pruebas | Migraciones versionadas y CI/CD |
| Seguridad | BCrypt y respuestas sin contraseña | Autenticación, autorización, TLS y gestión de secretos |

Las mejoras propuestas no se presentan como funcionalidades implementadas.

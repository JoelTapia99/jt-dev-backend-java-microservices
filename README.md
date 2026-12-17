# Banking Microservices | Microservicios bancarios

Solución backend de una prueba técnica de arquitectura de microservicios. Implementa la administración de clientes, cuentas bancarias, movimientos financieros y reportes de estado de cuenta mediante una API REST, con comunicación asíncrona entre los dos microservicios de negocio.

El diseño combina **Clean Architecture (arquitectura limpia), Vertical Slice Architecture (arquitectura por funcionalidades), Domain-Driven Design (DDD, diseño dirigido por el dominio)** y **Event-Driven Architecture (arquitectura orientada a eventos)**. Se utiliza una base de datos independiente por servicio y un API Gateway como punto de entrada.

## Contenido

- [Alcance de la prueba técnica](#alcance-de-la-prueba-técnica)
- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Instalación y ejecución](#instalación-y-ejecución)
- [API REST](#api-rest)
- [Pruebas](#pruebas)
- [Decisiones y limitaciones](#decisiones-y-limitaciones)

Documentación complementaria: [Arquitectura y decisiones técnicas](docs/arquitectura.md) · [API y guía de validación](docs/api.md).

## Alcance de la prueba técnica

La solución se orienta al alcance Senior del enunciado: dos microservicios de negocio, comunicación asíncrona y funcionalidades F1–F7.

| Requisito | Implementación | Estado en código |
|---|---|---|
| F1 | CRUD de Cliente (`Customer`), Cuenta (`Account`) y Movimiento (`Transaction`); GET, POST, PUT, PATCH y DELETE | Implementado |
| F2 | Registro de depósitos y retiros, actualización de saldo disponible y persistencia de movimientos | Implementado |
| F3 | Rechazo de retiros sin fondos con el mensaje `Saldo no disponible` | Implementado |
| F4 | Reporte JSON de estado de cuenta por cliente y rango de fechas en `/reportes` | Implementado |
| F5 | Pruebas unitarias del dominio Cliente y pruebas adicionales de dominio y aplicación | Implementado en código |
| F6 | Prueba de integración de movimientos con PostgreSQL real mediante Testcontainers | Implementado en código; verificar ejecución |
| F7 | Despliegue de servicios e infraestructura con Docker Compose | Configurado; verificar instalación limpia |
| Comunicación asíncrona | Eventos de creación, actualización y eliminación de clientes con RabbitMQ | Implementado |
| Pruebas de endpoints | MockMvc y Mockito para controladores de clientes, cuentas, movimientos y reportes | Implementado en código |
| Script SQL | `BaseDatos.sql` consolidado y scripts independientes por servicio | Incluido |
| Postman | Colección JSON requerida por el enunciado | Verificar exportación e inclusión antes de entregar |

Esta matriz describe la implementación disponible, no certifica resultados de ejecución ni porcentajes de cobertura.

## Arquitectura

```mermaid
flowchart LR
    Client[Cliente HTTP / Postman] --> Gateway[API Gateway]
    Gateway -->|/clientes| Customer[ms-customer-server]
    Gateway -->|/cuentas, /movimientos, /reportes| Account[ms-account-server]
    Gateway -. descubrimiento .-> Eureka[ms-eureka]
    Customer -. registro .-> Eureka
    Account -. registro .-> Eureka
    Customer --> CDB[(customer_db)]
    Account --> ADB[(account_db)]
    Customer -->|Eventos de cliente| Rabbit[RabbitMQ]
    Rabbit -->|Proyección local| Account
```

| Componente | Responsabilidad |
|---|---|
| `ms-customer-server` | Microservicio de clientes y personas; propietario de sus datos y emisor de eventos. |
| `ms-account-server` | Microservicio de cuentas, movimientos, referencias de cliente y reportes. |
| `ms-gateway` | Puerta de enlace API: enruta solicitudes y resuelve servicios mediante Eureka. |
| `ms-eureka` | Registro y descubrimiento de servicios. |
| `ms-config` | Módulo de configuración centralizada disponible en el repositorio; no se activa en el despliegue Compose actual. |
| RabbitMQ | Broker de mensajería asíncrona. |
| PostgreSQL | Dos instancias independientes, una por microservicio de negocio. |

### Arquitecturas y patrones utilizados

| Enfoque | Aplicación concreta |
|---|---|
| Microservices Architecture — arquitectura de microservicios | Separación de responsabilidades entre clientes y operaciones bancarias. |
| Clean Architecture — arquitectura limpia | Capas API, aplicación, dominio e infraestructura; las reglas de negocio no dependen de JPA ni de HTTP. |
| Vertical Slice Architecture — arquitectura por funcionalidades | Cada feature agrupa sus propias capas y casos de uso. |
| Domain-Driven Design (DDD) — diseño dirigido por el dominio | Modelos con comportamiento, invariantes, excepciones de dominio y objetos de valor como `DateRange` (rango de fechas). |
| Event-Driven Architecture — arquitectura orientada a eventos | Sincronización de clientes mediante RabbitMQ, sin consulta HTTP síncrona desde Account a Customer. |
| Database per Service — base de datos por servicio | Cada servicio es propietario de su persistencia. No existen claves foráneas entre bases de datos. |
| Repository Pattern — patrón repositorio | Interfaces de persistencia en aplicación e implementaciones JPA en infraestructura. |
| Dependency Inversion — inversión de dependencias | Casos de uso consumen contratos, no adaptadores concretos; configuración de beans en infraestructura. |
| API Gateway y Service Discovery — puerta de enlace y descubrimiento | Spring Cloud Gateway y Eureka permiten enrutar por nombre de servicio. |

### Organización interna

```text
feature/<funcionalidad>/
├── api/             # Controladores, solicitudes, respuestas y mapeadores
├── application/     # Servicios, casos de uso, DTO y contratos
├── domain/          # Modelos, objetos de valor, enums e invariantes
└── infrastructure/  # Persistencia, mensajería y configuración
```

La capa API consume un servicio de aplicación que actúa como fachada. El servicio delega operaciones complejas a casos de uso, que trabajan con modelos de dominio y contratos de repositorio. Infraestructura implementa dichos contratos. `shared/` contiene utilidades y manejo transversal de excepciones.

## Tecnologías

| Tecnología | Versión o uso |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 (declarada en el POM raíz) |
| Spring Cloud | 2026.0.0 (declarada en el POM raíz) |
| Maven | Monorepositorio multimódulo y Maven Wrapper |
| Spring Data JPA / Hibernate | Persistencia ORM, transacciones y bloqueo |
| Spring MVC / Jakarta Validation | API REST y validación de solicitudes |
| Spring Cloud Gateway / Eureka | Enrutamiento y descubrimiento |
| PostgreSQL | 17 |
| RabbitMQ | Imagen `rabbitmq:4-management` |
| Lombok | 1.18.48 (POM raíz) |
| BCrypt | Hash de contraseñas |
| JUnit, Mockito y MockMvc | Pruebas unitarias y de API |
| Testcontainers | 1.21.3 declarada en `services/pom.xml` |
| Docker / Docker Compose | Construcción y ejecución reproducible |

## Estructura del repositorio

```text
jt-dev-backend-java-microservices/
├── services/
│   ├── ms-customer-server/   # Persona y Cliente
│   ├── ms-account-server/    # Cuenta, Movimiento, Referencia y Reporte
│   └── pom.xml
├── platform/
│   ├── ms-config/            # Configuración centralizada (no activa en Compose)
│   ├── ms-eureka/            # Descubrimiento
│   ├── ms-gateway/           # Puerta de enlace
│   └── pom.xml
├── infrastructure/
│   ├── database/
│   │   ├── customer/01-schema.sql
│   │   └── account/01-schema.sql
│   └── docker/Dockerfile.java
├── docs/                     # Documentación técnica
├── BaseDatos.sql
├── docker-compose.yml
├── .env.example
├── mvnw / mvnw.cmd
└── pom.xml
```

## Instalación y ejecución

### Requisitos previos

- Git, Docker Desktop o Docker Engine con Docker Compose v2 y BuildKit.
- Java 21 para compilar o ejecutar pruebas localmente; Maven Wrapper evita instalar Maven manualmente.
- Postman (opcional para probar la API).
- Acceso a los repositorios de dependencias Maven y al registro de imágenes Docker.

### 1. Clonar y configurar

```powershell
git clone https://github.com/JoelTapia99/jt-dev-backend-java-microservices.git
cd jt-dev-backend-java-microservices
Copy-Item .env.example .env
```

En Linux/macOS, utilizar `cp .env.example .env`. Revisar las credenciales de PostgreSQL y RabbitMQ en `.env`; sustituir los valores de ejemplo. No publicar el archivo con secretos reales. Mantener `JPA_DDL_AUTO=validate` para el despliegue con scripts SQL.

### 2. Levantar el entorno

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

El Dockerfile compartido utiliza una construcción multietapa con Java 21, Maven Wrapper y un usuario no root en ejecución. Los servicios se conectan mediante la red interna de Compose.

| Servicio | Dirección local predeterminada |
|---|---|
| Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Customer | http://localhost:8090 |
| Account | http://localhost:8091 |
| RabbitMQ (administración) | http://localhost:15672 |
| RabbitMQ (AMQP) | localhost:5672 |
| PostgreSQL Customer | localhost:5434 / `customer_db` |
| PostgreSQL Account | localhost:5435 / `account_db` |

Los puertos y credenciales son configurables en `.env`. Entre contenedores, PostgreSQL usa el puerto 5432 y los nombres `customer-db` y `account-db`. El módulo Config Server no forma parte del Compose activo.

### 3. Verificar disponibilidad

```powershell
docker compose logs --tail=100 ms-customer-server ms-account-server ms-gateway
Invoke-RestMethod http://localhost:8090/actuator/health
Invoke-RestMethod http://localhost:8091/actuator/health
Invoke-RestMethod http://localhost:8080/clientes
```

Esperar a que ambos servicios se registren en Eureka antes de probar las rutas del Gateway. En Linux/macOS se puede usar `curl`.

### 4. Detener

```powershell
docker compose down
```

Los volúmenes conservan los datos. `docker compose down -v` elimina los volúmenes del proyecto, incluidas ambas bases y RabbitMQ: usar exclusivamente si se desea reiniciar un entorno desechable.

### Inicialización de datos

`BaseDatos.sql` contiene el DDL consolidado de ambas bases para la entrega. **No ejecutar el archivo completo en una sola conexión.** Docker utiliza los scripts independientes de `infrastructure/database/customer/` y `infrastructure/database/account/` durante la primera inicialización de cada volumen PostgreSQL. Hibernate valida el esquema con `ddl-auto=validate`.

Los scripts no son migraciones incrementales: no modifican automáticamente tablas ya existentes. No se requieren datos semilla; se recomienda crear clientes, cuentas y movimientos mediante la API para verificar la sincronización asíncrona.

## API REST

URL base: `http://localhost:8080`. Los endpoints están en español y las propiedades JSON conservan los identificadores en inglés utilizados por el código.

| Método | Clientes | Cuentas | Movimientos |
|---|---|---|---|
| POST | `/clientes` | `/cuentas` | `/movimientos` |
| GET | `/clientes` | `/cuentas?customerId={uuid}` | `/movimientos?accountId={uuid}` |
| GET | `/clientes/{customerId}` | `/cuentas/{id}` | `/movimientos/{id}` |
| PUT | `/clientes/{customerId}` | `/cuentas/{id}` | `/movimientos/{id}` |
| PATCH | `/clientes/{customerId}` | `/cuentas/{id}` | `/movimientos/{id}` |
| DELETE | `/clientes/{customerId}` | `/cuentas/{id}` | `/movimientos/{id}` |

Los filtros de listado de cuentas y movimientos son opcionales. Las creaciones exitosas devuelven 201 y `Location`; las consultas y actualizaciones, 200; las eliminaciones exitosas, 204.

### Estado de cuenta

```http
GET /reportes?customerId={uuid}&fecha=2026-12-01,2026-12-17
```

Devuelve información del cliente, sus cuentas, saldos originales, de apertura, de cierre y disponibles actualmente, totales de depósitos y retiros y movimientos del período. Las fechas son inclusivas y se interpretan en `America/Guayaquil`.

### Flujo mínimo de validación

1. Crear un cliente mediante `POST /clientes` y conservar el `customerId`.
2. Verificar que se haya sincronizado su referencia local en Account mediante RabbitMQ.
3. Crear una cuenta con saldo inicial de 1000 mediante `POST /cuentas` y conservar su `id`.
4. Registrar un depósito de 500 y un retiro de -300 mediante `POST /movimientos`. El saldo esperado es 1200.
5. Intentar retirar -1500: debe responder HTTP 400 con `Saldo no disponible`, sin modificar el saldo.
6. Consultar `/reportes` con un rango que incluya la fecha real de los movimientos.

Consultar [API y guía de validación](docs/api.md) para cuerpos JSON y casos adicionales.

## Pruebas

Se utilizan cuatro niveles de pruebas:

| Nivel | Herramientas | Alcance |
|---|---|---|
| Dominio | JUnit | Modelos reales e invariantes, sin contexto Spring |
| Aplicación | JUnit + Mockito | Casos de uso y servicios, repositorios y publicadores simulados |
| API | MockMvc + Mockito | Contratos HTTP, validación, errores y respuestas |
| Integración | Spring Boot Test + Testcontainers | PostgreSQL real y estado persistido de cuentas y movimientos |

Ejecutar desde la raíz en Windows:

```powershell
# Unitarias y API (Surefire)
.\mvnw.cmd -pl :ms-customer-server,:ms-account-server -am clean test

# Unitarias, API e integración (Failsafe)
.\mvnw.cmd -pl :ms-customer-server,:ms-account-server -am clean verify
```

En Linux/macOS usar `./mvnw` en lugar de `.\mvnw.cmd`. Docker debe estar disponible para Testcontainers. No es necesario utilizar las bases PostgreSQL del Compose. Las pruebas de integración actuales pueden omitirse si Docker no está disponible: comprobar `Skipped: 0` y los informes Failsafe antes de declarar F6 validado.

Resultados: `services/ms-customer-server/target/surefire-reports/`, `services/ms-account-server/target/surefire-reports/` y `services/ms-account-server/target/failsafe-reports/`.

## Decisiones y limitaciones

- **Consistencia monetaria:** `BigDecimal`, escala de dos decimales, restricciones SQL, transacciones de aplicación y bloqueo de cuentas para serializar movimientos. `@Version` protege frente a actualizaciones concurrentes.
- **Consistencia distribuida:** publicación de eventos después del commit y proyección local de clientes. La sincronización es eventual; no hay garantía de entrega atómica entre PostgreSQL y RabbitMQ.
- **Seguridad:** las contraseñas se almacenan como hash BCrypt y no se incluyen en las respuestas ni en los eventos. No se implementa autenticación ni autorización de endpoints; el entorno está destinado a evaluación local.
- **Rendimiento:** índices por cliente y cuenta/fecha; el reporte filtra el historial en memoria. Para volúmenes mayores conviene trasladar filtros y agregaciones a SQL y paginar.
- **Escalabilidad y resiliencia:** separación de servicios, descubrimiento, colas durables y DLQ permiten evolucionar el sistema. No se han demostrado escalado horizontal, tolerancia a fallos ni recuperación automática de mensajes.
- **Historial:** las actualizaciones y eliminaciones de movimientos recalculan saldos. No se trata de un libro contable inmutable ni de Event Sourcing; no existe fecha de creación de la cuenta para delimitar reportes anteriores a su apertura.
- **Evolución:** Transactional Outbox, confirmaciones del publicador, versionado de eventos, migraciones incrementales, autenticación, pruebas de concurrencia y CI/CD quedan fuera del alcance actual.

## Entrega

Antes de enviar el enlace del repositorio, comprobar la ejecución de los tests, el arranque desde volúmenes nuevos, la secuencia funcional de Postman y la presencia del archivo JSON exportado. El repositorio debe ser accesible al evaluador.

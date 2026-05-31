# spring_backend_facturacion_soap

Enterprise-style **SOAP invoice service** built **contract-first** from an XSD
schema. Spring Boot 3.3 + Spring Web Services + WS-Security UsernameToken,
JPA on PostgreSQL with Flyway migrations, and Prometheus observability.

> Companion mobile client: native Android (Kotlin) — published separately
> in the mobile batch of this portfolio.

---

## What this service demonstrates

| Topic | Detail |
|---|---|
| Contract-first SOAP | XSD lives in `src/main/resources/schema/facturacion.xsd`; `jaxb2-maven-plugin` generates the Java request/response types from it at build time |
| WSDL generation | Spring-WS builds the WSDL at runtime from the XSD and serves it at `/ws/facturacion.wsdl` |
| WS-Security | `Wss4jSecurityInterceptor` validates `UsernameToken` headers against a `Map<user,password>` bound from `application.yml` |
| Stable SOAP Faults | `DomainException` subclasses (`InvoiceNotFoundException`, `InvalidInvoiceStateException`, ...) are mapped to SOAP Faults whose faultstring carries a stable code like `[INVOICE_NOT_FOUND] message` |
| Persistence | Spring Data JPA · Hibernate 6 · `ddl-auto: validate` · Flyway migrations |
| Observability | Logback JSON encoder (`logstash-logback-encoder`) · `X-Request-Id` correlation via `CorrelationIdInterceptor` · Actuator `/actuator/health/{liveness,readiness}` · `/actuator/prometheus` |
| Lifecycle | Graceful shutdown (20s drain) · Hikari pool tuning · `open-in-view: false` |

---

## Stack

- **Java** 21
- **Spring Boot** 3.3
- **Spring Web Services** (with `spring-ws-security` + Apache WSS4J)
- **JAXB** (`jakarta.xml.bind` + `jaxb-runtime`) for XML binding
- **PostgreSQL** 16 + **Flyway** migrations
- **Spring Data JPA / Hibernate 6**
- **Spring Security** (HTTP layer is permissive; SOAP envelope holds the credentials)
- **Micrometer + Prometheus**
- **Lombok**

---

## Project layout

```
backend/
├── pom.xml
├── Dockerfile                Multi-stage Maven 3.9 + Eclipse Temurin 21
└── src/main/
    ├── java/com/ajmaqpaulo/facturacion/
    │   ├── FacturacionApplication.java
    │   ├── config/
    │   │   ├── WebServiceConfig.java   Spring-WS + WS-Security wiring
    │   │   ├── SecurityConfig.java     HTTP-layer permissive (SOAP holds auth)
    │   │   └── MetricsConfig.java
    │   ├── common/
    │   │   ├── CorrelationIdInterceptor.java
    │   │   ├── SoapFaultExceptionResolver.java   DomainException -> SOAP Fault
    │   │   └── domain/DomainException.java
    │   ├── endpoint/                Spring-WS @Endpoint classes
    │   └── invoice/                 Domain, repository, service for invoices
    └── resources/
        ├── application.yml
        ├── banner.txt
        ├── logback-spring.xml       JSON encoder + console pattern
        ├── schema/facturacion.xsd   The CONTRACT
        └── db/migration/            V1__init.sql, V2__seed.sql
```

---

## Requirements

- **JDK 21**
- **Maven 3.9+** (or use the Docker build, which carries its own Maven)
- **PostgreSQL 16** with a database the app can connect to

---

## Quick start (Docker)

The included `Dockerfile` is multi-stage: Maven build → JRE runtime as non-root
user `app`.

```bash
# 1) Run Postgres locally
docker run -d --name facturacion-pg -p 5437:5432 \
  -e POSTGRES_DB=facturacion \
  -e POSTGRES_USER=facturacion \
  -e POSTGRES_PASSWORD=facturacion \
  postgres:16-alpine

# 2) Build and run the SOAP service
docker build -t facturacion-soap:local .
docker run --rm -p 8088:8088 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://host.docker.internal:5437/facturacion" \
  -e SPRING_DATASOURCE_USERNAME=facturacion \
  -e SPRING_DATASOURCE_PASSWORD=facturacion \
  facturacion-soap:local
```

The first build downloads Maven + the Spring/WSS4J/JAXB dependency graph
(several hundred MB on first run), then the image stays cached.

---

## Quick start (native)

```bash
# 1) Same Postgres step as above

# 2) Build and run
mvn clean package -DskipTests
java -jar target/facturacion-soap-1.0.0.jar
```

---

## Configuration

| Var | Default | Purpose |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5437/facturacion` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `facturacion` | DB user |
| `SPRING_DATASOURCE_PASSWORD` | `facturacion` | DB password (dev only) |
| `WS_SECURITY_USERS_*` | `ajmaq=changeme`, `auditor=changemeAuditor` | UsernameToken credential map (override via env to add / replace users) |

For production, replace the YAML `ws.security.users.*` block with a real
credential store and switch UsernameToken to `PasswordDigest` over TLS.

---

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET`  | `/ws/facturacion.wsdl` | Service contract (auto-generated) |
| `POST` | `/ws`                   | SOAP endpoint (UsernameToken required) |
| `GET`  | `/actuator/health/liveness`  | Liveness probe |
| `GET`  | `/actuator/health/readiness` | Readiness probe (pings DB) |
| `GET`  | `/actuator/prometheus`       | Prometheus scrape |

### Calling the SOAP endpoint

A minimal `CreateInvoiceRequest` envelope (UsernameToken in the header):

```xml
<soapenv:Envelope
    xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
    xmlns:tns="http://ajmaqpaulo.com/facturacion/schema">
  <soapenv:Header>
    <wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd">
      <wsse:UsernameToken>
        <wsse:Username>ajmaq</wsse:Username>
        <wsse:Password Type="...#PasswordText">changeme</wsse:Password>
      </wsse:UsernameToken>
    </wsse:Security>
  </soapenv:Header>
  <soapenv:Body>
    <tns:CreateInvoiceRequest>
      <tns:customerName>ACME Corp</tns:customerName>
      <tns:total>1234.56</tns:total>
    </tns:CreateInvoiceRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

POST it to `http://localhost:8088/ws` with `Content-Type: text/xml;charset=UTF-8`.

### SOAP Fault codes

`DomainException` subclasses map to stable strings carried inside the
`faultstring` element, formatted as `[CODE] message`. Examples:

- `[INVOICE_NOT_FOUND] Invoice 42 does not exist`
- `[INVALID_INVOICE_STATE] Cannot cancel a paid invoice`
- `[VALIDATION_ERROR] customerName must not be blank`

Clients can switch on the bracketed prefix without parsing free text.

---

## Tests

```bash
mvn test
```

---

## License

MIT — see `LICENSE`.

## Author

Paulo Andrade

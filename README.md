# NexusFlow —  Multi-Tenant Workflow & Event-Driven Order Platform

Enterprise multi-tenant SaaS engine built with **Java 21**, **Spring Boot 3.4.1**, **PostgreSQL 16**, **Redis 7**, **Apache Kafka 3.8**, and **Angular 19** (Standalone Components & Signals).

## Architecture Overview

| Module / App | Port | Responsibility |
| :--- | :--- | :--- |
| `common-core` | — | `TenantContext` (`InheritableThreadLocal` + SLF4J `MDC`), `TenantResolutionFilter`, `OrderEvent` record, RFC 7807 `GlobalExceptionHandler` |
| `tenant-config-service` | `8081` | Tenant policies, JSONB feature flags & UI branding, Redis read-through caching (`@CacheAble` / `@CacheEvict`) |
| `order-workflow-service` | `8082` | Strategy Pattern (`STANDARD_GST`, `PHARMA_EXEMPT`, `AUTO_THRESHOLD`, `STRICT_COMPLIANCE`), Redis per-tenant rate limiter, Resilience4j circuit breaker, Transactional Outbox |
| `notification-worker` | `8083` | Idempotent Kafka consumer (`processed_events` deduplication), DLQ routing (`nexusflow.order.events.dlq`), tenant webhook dispatcher |
| `nexusflow-ui` | `4200` | Angular 19 Signal store (`NexusFlowStore`), functional `HttpInterceptorFn` (`X-Tenant-ID` injection), dynamic tenant branding & order ledger |
| `kafka-ui` | `(8090)` | Real-time topic & partition inspection (`nexusflow.order.events`) |

## Quick Start
1. **Start Infrastructure (PostgreSQL on `5435`, Redis on `(6379)`, Kafka on `9092`):**
   `docker compose up -d`2. **Run Backend Microservices:**
   `mvn spring-boot:run -pl tenant-config-service`
   `mvn spring-boot:run -pl order-workflow-service`
   `mvn spring-boot:run -pl notification-worker`
3. **Run Angular Frontend:**
   `cd nexusflow-ui && npm install && npm start`

# RHAF agentic golden path

This project demonstrates an order-fulfillment use case built with Red Hat Application
Foundations. A developer uses an AI coding assistant to create a secured Quarkus application
that accepts orders through REST or an agent-facing MCP interface. Orders then flow through
Kafka, Camel, Apicurio Registry, and AMQ Broker before being processed by a fulfillment worker,
showing how agentic development can accelerate a realistic enterprise integration workflow.

Both REST and MCP are adapters over the same application service. Keycloak authenticates and
authorizes their callers, while versioned event schemas define the contracts between services.

## Implemented application slices

- Quarkus REST order API
- Quarkus MCP tools for creating and reading orders
- Keycloak/OIDC authentication and role-based authorization
- Kafka order-event publication
- Camel JSON Schema validation and routing
- AMQ Broker fulfillment commands and invalid-message queue
- Quarkus fulfillment worker and Kafka status events
- Health and Prometheus metrics
- Focused unit tests for the service, route transformation, and worker

See [the reference specification](spec.md) and [architecture](docs/architecture.md).

## Interactive use-case simulator

Open [the Day 1 use-case simulator](docs/usecase-simulator.html) in a browser to step through:

- successful order fulfillment;
- an agent denied access to the REST capability;
- schema validation failure;
- AMQ Broker unavailability.

The simulator is an explanatory model and does not connect to the running services. The live
application workflow is validated separately through the commands below.

## Prerequisites

- Java 21+
- Maven 3.9+
- Podman
- `curl` and `jq` (for schema registration and local smoke commands)

## Build

```bash
mvn verify
```

## Local infrastructure

The local stack uses upstream containers that correspond to the Red Hat products used on
OpenShift: Kafka locally (Streams for Apache Kafka/Strimzi on OpenShift), ActiveMQ Artemis
(AMQ Broker), Apicurio Registry, and Keycloak.

```bash
podman compose -f infra/local/compose.yaml up -d
sh scripts/register-schemas.sh
```

Demo-only credentials are committed intentionally: `developer/developer`,
`order-agent/order-agent`, and `admin/admin`. Never reuse them outside this local stack.

Run each application in a separate terminal:

```bash
mvn -pl apps/order-service quarkus:dev
mvn -pl apps/order-router quarkus:dev
mvn -pl apps/fulfillment-worker quarkus:dev
```

Get a developer token:

```bash
curl -s -X POST http://localhost:8180/realms/rhaf-agentic/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d client_id=developer-cli -d username=developer -d password=developer \
  -d grant_type=password
```

The MCP endpoint is `http://localhost:8080/mcp`. Obtain its token with `agent-cli` and the
`order-agent` account. REST and MCP intentionally have different roles even though they share
the same application service.

The end-to-end smoke test and OpenShift/Strimzi manifests remain the next implementation slice.


# RHAF agentic golden path

This repository is building a Day 1 reference application for agentic development with
Red Hat Application Foundations technologies.

The reference flow starts with a secured Quarkus order service exposing both REST and MCP
interfaces. Both adapters invoke the same application service. An order event is published to
Kafka, validated and routed by Camel, queued in AMQ Broker, and processed by a Quarkus worker.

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


# RHAF Agentic Golden Path — Reference Application

This repository currently builds a Day 1 reference application. Do not expand it into the
future enterprise-context or Day 2 operations platform unless the user explicitly changes scope.

## Reference flow

1. A secured Quarkus order service accepts orders through REST or MCP.
2. The service publishes versioned order events to Kafka.
3. A Camel on Quarkus processor validates and routes the events.
4. Fulfillment commands are placed on AMQ Broker.
5. A Quarkus worker processes one command and publishes an order-status event.

Keycloak authenticates REST and MCP callers. Apicurio owns the event schemas.

## Engineering rules

- Java 21 and Maven are the application baseline.
- Keep REST and MCP as adapters over shared domain services; never duplicate business logic.
- MCP tools must have narrow descriptions, validated inputs, and explicit authorization.
- Do not place credentials, tokens, customer payloads, or message bodies in logs.
- Treat event schemas, topic names, queue names, REST paths, and MCP tool names as contracts.
- Prefer additive, backward-compatible contract changes.
- Every behavior change needs proportionate tests and documentation.
- Run the relevant Maven tests and report actual results; a successful compile is not test evidence.
- Use Podman for local containers.
- Do not introduce Debezium or 3scale.

## Scope boundaries

For the current milestone, implement only the reference application, essential tests, local
runtime configuration, and the documentation required to run it. Defer Developer Hub,
enterprise-context discovery, shared memory, software-factory integration, workshop content,
and Day 2 operational automation.

## Commands

Run these from the repository root:

```bash
mvn verify
mvn -pl apps/order-service quarkus:dev
```


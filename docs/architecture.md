# Reference architecture

## Day 1 target

```text
REST client ─┐
             ├─> Quarkus Order Service ─> Kafka / Strimzi ─> Camel processor
MCP client ──┘          │                                      │
                       │                                      v
                    Keycloak                             AMQ Broker
                                                              │
                                                              v
                                                   Quarkus fulfillment worker
```

Apicurio Registry owns the event schemas used along the flow.

For laptop development, Podman runs a single-node upstream Kafka container and ActiveMQ
Artemis. The OpenShift deployment will replace these with Streams for Apache Kafka (Strimzi)
and AMQ Broker operators; application-level topic, queue, and protocol contracts stay the same.

## Adapter boundary

REST resources and MCP tools are inbound adapters. They authenticate and authorize callers,
validate transport inputs, and delegate to the same application service. Business rules must not
be copied into either adapter.

## Security boundary

Keycloak issues bearer tokens. REST callers and MCP agents use different roles. Authentication
does not imply authorization: each operation checks the role required for that capability.

The MCP interface intentionally remains small. It is not an arbitrary application-control or
shell interface.


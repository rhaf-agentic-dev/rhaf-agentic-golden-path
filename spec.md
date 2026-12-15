# Reference application specification

## Objective

Build a small but credible order-fulfillment system that demonstrates a coding agent creating a
secured, event-driven application with RHAF technologies.

## Day 1 behavior

- An authenticated caller with `order:create` can create an order through REST.
- An authenticated agent with `agent:order:create` can create the same order through MCP.
- REST and MCP use the same `OrderService` and validation rules.
- A created order receives a generated identifier, `RECEIVED` status, and timestamp.
- The service publishes an `order.created.v1` event to Kafka.
- A caller with the corresponding read role can retrieve an order by identifier.
- Missing orders return a domain-specific not-found result.
- Unauthorized callers cannot invoke protected REST or MCP capabilities.
- Camel validates each order event against the versioned JSON Schema.
- Valid events become fulfillment commands on an AMQ Broker queue.
- Invalid events are retried and then moved to an invalid-order queue.
- The fulfillment worker consumes one command and emits a `FULFILLED` status event to Kafka.

## Contracts

- REST base path: `/orders`
- MCP endpoint: `/mcp`
- MCP tools: `create_order`, `get_order_status`, `list_recent_orders`
- Kafka topic: `orders.created.v1`
- Kafka status topic: `orders.status.v1`
- AMQ Broker queue: `fulfillment.commands.v1`
- Invalid-message queue: `orders.invalid.v1`
- Event type: `order.created.v1`

## Deferred behavior

- Apicurio Registry upload automation and compatibility enforcement
- Order-service consumption of status events
- Persistent order storage
- OpenShift deployment
- Day 2 diagnostics and remediation


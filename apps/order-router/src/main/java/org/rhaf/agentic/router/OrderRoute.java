package org.rhaf.agentic.router;

import org.apache.camel.builder.RouteBuilder;

public class OrderRoute extends RouteBuilder {

    @Override
    public void configure() {
        errorHandler(deadLetterChannel("amqp:queue:orders.invalid.v1")
                .useOriginalMessage()
                .maximumRedeliveries(2)
                .redeliveryDelay(500));

        from("kafka:{{rhaf.topic.orders-created}}?brokers={{kafka.bootstrap.servers}}&groupId=order-router")
                .routeId("order-created-to-fulfillment")
                .to("json-validator:schemas/order-created-v1.json")
                .process(new FulfillmentCommandProcessor())
                .to("amqp:queue:{{rhaf.queue.fulfillment-commands}}")
                .log("Queued fulfillment command for order ${header.orderId}");
    }
}

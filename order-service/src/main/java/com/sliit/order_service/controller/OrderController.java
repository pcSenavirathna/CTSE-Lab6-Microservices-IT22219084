package com.sliit.order_service.controller;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public String status() {
        return "Order Service is running. Use POST /orders to place an order.";
    }

    @PostMapping
    public String createOrder(@RequestBody String order) {
        System.out.println("Order Service received request: " + order);
        kafkaTemplate.send("order-topic", order);
        System.out.println("Order Service published event to Kafka topic: order-topic");
        return "Order Created & Event Published";
    }
}

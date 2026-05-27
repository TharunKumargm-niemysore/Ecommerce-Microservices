package com.example.order_service.service;

import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public String placeOrder(Order order) {
        // 1. Call Inventory Service
        String inventoryUrl = "http://localhost:8082/api/inventory/" + order.getSkuCode();
        Boolean isAvailable = restTemplate.getForObject(inventoryUrl, Boolean.class);

        if (Boolean.TRUE.equals(isAvailable)) {
            // 2. Save the order
            order.setOrderNumber(UUID.randomUUID().toString());
            orderRepository.save(order);

            // 3. Send message to Kafka
            kafkaTemplate.send("notificationTopic", "Order Placed Successfully. Order Number: " + order.getOrderNumber());

            return "Order Placed Successfully!";
        } else {
            throw new IllegalArgumentException("Product is out of stock, please try again later.");
        }
    }
}

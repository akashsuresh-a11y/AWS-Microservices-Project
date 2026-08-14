package com.microservicesproject.order_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservicesproject.order_api.dto.OrderRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@RestController
public class OrderController {

    private final RestClient restClient;
    private final OrderRepository orderRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public OrderController(
            RestClient restClient,
            OrderRepository orderRepository,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper) {

        this.restClient = restClient;
        this.orderRepository = orderRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    @GetMapping("/worker-status")
    public String workerStatus() throws Exception {

        String workerUrl = ServiceDiscovery.resolve(
                "order-worker.microservicesproject.local"
        );

        return restClient.get()
                .uri(workerUrl + "/internal/status")
                .retrieve()
                .body(String.class);
    }

    @PostMapping("/orders")
    public String createOrder(@RequestBody OrderRequest request)
            throws Exception {

        // Create database entity
        Order order = new Order(
                request.getOrderId(),
                request.getCustomerName(),
                request.getEmail(),
                request.getProduct(),
                request.getQuantity()
        );

        // Save order to RDS MySQL
        orderRepository.save(order);

        // Store order in Valkey cache
        String cacheKey = "order:" + request.getOrderId();
        String orderJson = objectMapper.writeValueAsString(request);

        redisTemplate.opsForValue().set(
                cacheKey,
                orderJson,
                Duration.ofMinutes(10)
        );

        // Resolve Order Worker using AWS Cloud Map
        String workerUrl = ServiceDiscovery.resolve(
                "order-worker.microservicesproject.local"
        );

        // Send order to Order Worker
        return restClient.post()
                .uri(workerUrl + "/internal/process-order")
                .body(request)
                .retrieve()
                .body(String.class);
    }
}
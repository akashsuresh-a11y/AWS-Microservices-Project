package com.microservicesproject.order_worker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservicesproject.order_worker.dto.OrderRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/internal")
public class WorkerController {

    private final SnsClient snsClient;
    private final ObjectMapper objectMapper;

    private static final String SNS_TOPIC_ARN =
            System.getenv("SNS_TOPIC_ARN");

    private static final SecureRandom secureRandom =
            new SecureRandom();

    public WorkerController(SnsClient snsClient) {
        this.snsClient = snsClient;
        this.objectMapper = new ObjectMapper();
    }

    @GetMapping("/status")
    public String getStatus() {
        return "Order Worker is running";
    }

    @PostMapping("/process-order")
    public ResponseEntity<String> processOrder(
            @RequestBody OrderRequest request) throws Exception {

        System.out.println("==================================");
        System.out.println("Order Received");
        System.out.println("==================================");

        System.out.println("Order ID      : " + request.getOrderId());
        System.out.println("Customer Name : " + request.getCustomerName());
        System.out.println("Email         : " + request.getEmail());
        System.out.println("Product       : " + request.getProduct());
        System.out.println("Quantity      : " + request.getQuantity());

        // Generate a 6-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        System.out.println("OTP generated : " + otp);

        // Create the message that will be sent through SNS
        Map<String, String> message = new HashMap<>();
        message.put("email", request.getEmail());
        message.put("otp", otp);

        // Convert the message to JSON
        String messageJson =
                objectMapper.writeValueAsString(message);

        System.out.println("SNS Message   : " + messageJson);

        // Publish the OTP message to SNS
        PublishRequest publishRequest = PublishRequest.builder()
                .topicArn(SNS_TOPIC_ARN)
                .message(messageJson)
                .build();

        PublishResponse response =
                snsClient.publish(publishRequest);

        System.out.println(
                "SNS Message ID: " + response.messageId()
        );

        return ResponseEntity.ok(
                "Order processed successfully."
        );
    }
}
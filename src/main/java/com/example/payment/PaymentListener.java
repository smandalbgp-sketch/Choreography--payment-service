package com.example.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentListener.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Value("${app.kafka.topic.payment-events}")
    private String paymentTopic;

    public PaymentListener(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "${app.kafka.topic.order-events}", groupId = "payment-group")
    public void handleOrderCreated(OrderEvent event) {
        log.info("Received order event: {}", event);

        // Simulate payment processing
        boolean paymentSuccessful = processPayment(event);

        event.setStatus(paymentSuccessful ? "PAYMENT_COMPLETED" : "PAYMENT_FAILED");

        kafkaTemplate.send(paymentTopic, event.getOrderId(), event);
        log.info("Published payment event: {}", event);
    }

    private boolean processPayment(OrderEvent event) {
        // Replace with real payment gateway integration
        log.info("Processing payment for order {} ({} x {})",
                event.getOrderId(), event.getProduct(), event.getQuantity());
        return true;
    }
}

package com.example.orderservice.client;

import com.example.orderservice.model.PaymentResult;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient client;

    public PaymentClient(RestClient paymentRestClient) {
        this.client = paymentRestClient;
    }

    @Retry(name = "paymentService")
    @CircuitBreaker(name = "paymentService")
    public PaymentResult pay(long orderId, int amount) {

        ExternalPaymentResponse response = client.post()
                .uri("/payments")
                .body(new ExternalPaymentRequest(orderId, amount))
                .retrieve()
                .body(ExternalPaymentResponse.class);

        if (response == null) {
            throw new IllegalStateException("Empty response from Payment Service");
        }

        return new PaymentResult(response.orderId(),response.status());
    }

    private record ExternalPaymentRequest(long orderId,int amount) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ExternalPaymentResponse(long orderId,String status) {}
}
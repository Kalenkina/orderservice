package com.example.orderservice;

import com.example.orderservice.client.PaymentClient;
import com.example.orderservice.model.PaymentResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class PaymentClientTest {

    @Test
    void payShouldSendCorrectRequestAndIgnoreUnknownFields() {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost:8081");

        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();

        PaymentClient paymentClient =
                new PaymentClient(builder.build());

        server.expect(requestTo("http://localhost:8081/payments"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {
                            "orderId": 1,
                            "amount": 200
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                            "orderId": 1,
                            "status": "PAID",
                            "newField": "additional data"
                        }
                        """, MediaType.APPLICATION_JSON));

        PaymentResult response = paymentClient.pay(1, 200);

        assertEquals(1, response.orderId());
        assertEquals("PAID", response.status());

        server.verify();
    }
}
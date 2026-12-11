
package com.example.orderservice;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.model.Order;
import com.example.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderV1ContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderService orderService;

    @Test
    void getOrderV1ShouldReturnExpectedFields() throws Exception {

        Order order = orderService.create(
                new OrderRequest("Test customer", "Test item", 2),
                "user"
        );

        mockMvc.perform(get("/api/v1/orders/" + order.id())
                        .with(user("user").roles("USER"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())

                // Старые поля V1
                .andExpect(jsonPath("$.id").value(order.id()))
                .andExpect(jsonPath("$.customer").value("Test customer"))
                .andExpect(jsonPath("$.item").value("Test item"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("new"))

                // Новые поля не должны попадать в V1
                .andExpect(jsonPath("$.totalPrice").doesNotExist())
                .andExpect(jsonPath("$.currency").doesNotExist())

                // Deprecation
                .andExpect(header().string("Deprecation", "true"))

                // Sunset
                .andExpect(header().string(
                        "Sunset",
                        "Wed, 30 Jun 2027 00:00:00 GMT"
                ))

                // Link
                .andExpect(header().string(
                        "Link",
                        "</api/v2/orders/" + order.id() + ">; rel=\"successor-version\""
                ));
    }
}

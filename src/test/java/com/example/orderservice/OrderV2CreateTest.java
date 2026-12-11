
package com.example.orderservice;

import com.example.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderV2CreateTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createOrderV2ShouldReturnCreated() throws Exception {
        mockMvc.perform(post("/api/v2/orders")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "customer": "Alex",
                            "item": "Laptop",
                            "quantity": 5
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer").value("Alex"))
                .andExpect(jsonPath("$.item").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.totalPrice").value(500))
                .andExpect(jsonPath("$.currency").value("KZT"));
    }

    @Test
    void createOrderV2ShouldRejectInvalidData() throws Exception {
        mockMvc.perform(post("/api/v2/orders")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "customer": "",
                            "item": "Laptop",
                            "quantity": 0
                        }
                        """))
                .andExpect(status().isBadRequest());
    }
}

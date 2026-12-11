package com.example.orderservice;

import com.example.orderservice.service.OrderService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean
    public ApplicationRunner seedOrders(OrderService orderService) {
        return args -> orderService.seedOrders(1000);
    }
}
//http://localhost:8080/swagger-ui/index.html
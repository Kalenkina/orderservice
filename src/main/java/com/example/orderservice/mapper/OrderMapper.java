package com.example.orderservice.mapper;

import com.example.orderservice.dto.OrderV1Response;
import com.example.orderservice.dto.OrderV2Response;
import com.example.orderservice.model.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderV1Response toV1(Order order) {
        return new OrderV1Response(
                order.id(),
                order.customer(),
                order.item(),
                order.quantity(),
                order.status()
        );
    }


    public OrderV2Response toV2(Order order) {
        return new OrderV2Response(
                order.id(),
                order.customer(),
                order.item(),
                order.quantity(),
                order.status(),
                order.totalPrice(),
                order.currency()
        );
    }
}
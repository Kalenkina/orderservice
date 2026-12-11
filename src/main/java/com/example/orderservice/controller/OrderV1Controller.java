package com.example.orderservice.controller;

import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.service.OrderService;
import com.example.orderservice.dto.OrderV1Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderV1Controller {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderV1Controller(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @GetMapping
    public List<OrderV1Response> list(Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);

        return orderService.list(authentication.getName(), isAdmin).stream().map(orderMapper::toV1).toList();
    }

    @Deprecated
    @GetMapping("/{id}")
    public ResponseEntity<OrderV1Response> get(
            @PathVariable long id,
            Authentication authentication
    ) {
        OrderV1Response response = orderMapper.toV1(
                orderService.get(id, authentication.getName(), isAdmin(authentication))
        );

        return ResponseEntity.ok()
                .header("Deprecation", "true")
                .header("Sunset", "Wed, 30 Jun 2027 00:00:00 GMT")
                .header("Link", "</api/v2/orders/" + id + ">; rel=\"successor-version\"")
                .body(response);
    }


    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

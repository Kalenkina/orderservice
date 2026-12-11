
package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderV2Response;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.model.Order;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/orders")
public class OrderV2Controller {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderV2Controller(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @GetMapping
    public List<OrderV2Response> list(Authentication authentication) {
        return orderService.list(
                authentication.getName(),
                isAdmin(authentication)
        ).stream().map(orderMapper::toV2).toList();
    }

    @GetMapping("/{id}")
    public OrderV2Response get(
            @PathVariable long id,
            Authentication authentication
    ) {
        return orderMapper.toV2(
                orderService.get(id, authentication.getName(), isAdmin(authentication))
        );
    }

    @PostMapping
    public ResponseEntity<OrderV2Response> create(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication
    ) {
        Order order = orderService.create(request, authentication.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderMapper.toV2(order));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

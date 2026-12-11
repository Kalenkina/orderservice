
package com.example.orderservice.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.example.orderservice.client.PaymentClient;
import com.example.orderservice.dto.OrderRequest;
import org.springframework.web.server.ResponseStatusException;
import com.example.orderservice.dto.OrderV1Response;
import com.example.orderservice.exception.PaymentFailedException;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.PaymentResult;
import com.example.orderservice.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Orders",
        description = "Тапсырыстарды басқару API"
)
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final PaymentClient paymentClient;
    private final OrderMapper orderMapper;

    public OrderController(
            OrderService orderService,
            PaymentClient paymentClient,
            OrderMapper orderMapper
    ) {
        this.orderService = orderService;
        this.paymentClient = paymentClient;
        this.orderMapper = orderMapper;
    }

    @GetMapping
    public List<OrderV1Response> list(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size"
            );
        }

        return orderService.listPage(
                        authentication.getName(),
                        isAdmin(authentication),
                        page,
                        size
                )
                .stream()
                .map(orderMapper::toV1)
                .toList();
    }

    @GetMapping("/{id}")
    public OrderV1Response get(
            @PathVariable long id,
            Authentication authentication
    ) {
        Order order = orderService.get(
                id,
                authentication.getName(),
                isAdmin(authentication)
        );

        return orderMapper.toV1(order);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderV1Response create(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication
    ) {
        Order order = orderService.create(
                request,
                authentication.getName()
        );

        return orderMapper.toV1(order);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        orderService.delete(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public OrderV1Response updateStatus(
            @PathVariable long id,
            @RequestBody java.util.Map<String, String> request
    ) {
        Order order = orderService.updateStatus(
                id,
                request.get("status")
        );

        return orderMapper.toV1(order);
    }

    @PostMapping("/{id}/pay")
    public OrderV1Response pay(
            @PathVariable long id,
            Authentication authentication
    ) {
        Order order = orderService.get(
                id,
                authentication.getName(),
                isAdmin(authentication)
        );

        PaymentResult payment = paymentClient.pay(
                id,
                order.quantity() * 100
        );

        if (!"PAID".equalsIgnoreCase(payment.status())) {
            throw new PaymentFailedException(
                    "Payment was not completed"
            );
        }

        Order updatedOrder = orderService.updateStatus(id, "paid");

        return orderMapper.toV1(updatedOrder);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}

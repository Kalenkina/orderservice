
package com.example.orderservice.service;

import com.example.orderservice.exception.InvalidOrderStatusException;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.model.Order;
import com.example.orderservice.dto.OrderRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.example.orderservice.controller.OrderController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {
    // әдейі бұзy
    // private OrderController controller;
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public OrderService() {
        migrateOldOrders();
    }

    // Migrate: перенос старых заказов в новую структуру
    private void migrateOldOrders() {
        orders.replaceAll((id, order) -> new Order(
                order.id(),
                order.customer(),
                order.item(),
                order.quantity(),
                order.status(),
                order.ownerUsername(),
                order.quantity() * 100,
                "KZT"
        ));
    }

    public List<Order> list(String username, boolean isAdmin) {
        if (isAdmin) {
            return new ArrayList<>(orders.values());
        }

        return orders.values().stream()
                .filter(order -> order.ownerUsername().equals(username))
                .toList();
    }

    public Order get(long id, String username, boolean isAdmin) {
        Order order = orders.get(id);

        if (order == null) {
            throw new OrderNotFoundException("Order not found");
        }

        checkOwner(order, username, isAdmin);

        return order;
    }

    public Order create(OrderRequest request, String username) {
        long id = nextId.getAndIncrement();

        int totalPrice = request.quantity() * 100;

        Order order = new Order(
                id,
                request.customer(),
                request.item(),
                request.quantity(),
                "new",
                username,
                totalPrice,
                "KZT"
        );

        orders.put(id, order);

        return order;
    }

    public void delete(long id) {
        Order removed = orders.remove(id);

        if (removed == null) {
            throw new OrderNotFoundException("Order not found");
        }
    }

    public Order updateStatus(long id, String status) {
        Order order = orders.get(id);

        if (order == null) {
            throw new OrderNotFoundException("Order not found");
        }

        if (!Set.of("new", "paid", "shipped", "cancelled").contains(status)) {
            throw new InvalidOrderStatusException("Unknown status");
        }

        Order updatedOrder = new Order(
                order.id(),
                order.customer(),
                order.item(),
                order.quantity(),
                status,
                order.ownerUsername(),
                order.totalPrice(),
                order.currency()
        );

        orders.put(id, updatedOrder);

        return updatedOrder;
    }

    private void checkOwner(Order order, String username, boolean isAdmin) {
        if (!isAdmin && !order.ownerUsername().equals(username)) {
            throw new AccessDeniedException(
                    "You do not have access to this order"
            );
        }
    }

    public void seedOrders(int count) {
        if (!orders.isEmpty()) {
            return;
        }

        for (int i = 1; i <= count; i++) {
            long id = nextId.getAndIncrement();
            int quantity = (i % 5) + 1;

            Order order = new Order(
                    id,
                    "Customer " + i,
                    "Item " + i,
                    quantity,
                    "new",
                    "user1",
                    quantity * 100,
                    "KZT"
            );

            orders.put(id, order);
        }

        System.out.println("Добавлено тестовых заказов: " + count);
    }

    public List<Order> listPage(
            String username,
            boolean isAdmin,
            int page,
            int size
    ) {
        return orders.values().stream()
                .filter(order -> isAdmin ||
                        order.ownerUsername().equals(username))
                .skip((long) page * size)
                .limit(size)
                .toList();
    }
}

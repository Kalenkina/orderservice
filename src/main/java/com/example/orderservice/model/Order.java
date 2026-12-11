package com.example.orderservice.model;

//Expand: добавить totalPrice и currency в модель Order, сохранив все старые поля.
public record Order(
        long id,
        String customer,
        String item,
        int quantity,
        String status,
        String ownerUsername,
        int totalPrice,
        String currency
) {}

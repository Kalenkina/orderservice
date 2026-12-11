package com.example.orderservice.dto;

public record OrderV2Response(long id, String customer, String item, int quantity, String status, int totalPrice, String currency) {}
package com.example.orderservice.dto;

public record OrderV1Response(long id, String customer, String item, int quantity, String status) {}
package com.example.orderservice.dto;

public record SecurityErrorResponse(int status, String title, String detail, String code) {}
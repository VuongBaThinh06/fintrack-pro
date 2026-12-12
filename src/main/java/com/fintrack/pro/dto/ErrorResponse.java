package com.fintrack.pro.dto;

public record ErrorResponse(
        String timestamp,
        String error,
        String message
) {}
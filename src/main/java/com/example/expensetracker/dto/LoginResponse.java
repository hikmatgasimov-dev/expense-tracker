package com.example.expensetracker.dto;

public record LoginResponse(String accessToken,String tokenType,long expiresIn) {
}

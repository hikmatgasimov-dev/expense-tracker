package com.example.expensetracker.dto;

import com.example.expensetracker.entity.Role;

public record UserResponse (Long id, String email, Role role, boolean enabled){
}

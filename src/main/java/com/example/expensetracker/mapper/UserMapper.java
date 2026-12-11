package com.example.expensetracker.mapper;


import com.example.expensetracker.dto.UserResponse;
import com.example.expensetracker.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user){
         return  new UserResponse(user.getId(),user.getEmail(),user.getRole(),
                 user.isEnabled());
    }
}

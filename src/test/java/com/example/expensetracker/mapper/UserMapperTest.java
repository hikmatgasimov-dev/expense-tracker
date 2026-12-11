package com.example.expensetracker.mapper;

import com.example.expensetracker.dto.UserResponse;
import com.example.expensetracker.entity.Role;
import com.example.expensetracker.entity.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
public class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void toResponse_copiesAllFields(){
        User user=new User();
        user.setId(1L);
        user.setEmail("anna@example.com");
        user.setPasswordHash("hash");
        user.setRole(Role.ADMIN);
        user.setEnabled(false);


        UserResponse response=mapper.toResponse(user);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("anna@example.com");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
        assertThat(response.enabled()).isFalse();

    }

}

package com.example.expensetracker.service;

import com.example.expensetracker.entity.Role;
import com.example.expensetracker.entity.User;
import com.example.expensetracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;


    private User user(boolean enabled) {
        User user = new User();
        user.setEmail("anna@example.com");
        user.setPasswordHash("hash");
        user.setRole(Role.USER);
        user.setEnabled(enabled);
        return user;
    }

    @Test
    void loadUserByUsername_returnsDetailsOfExistingUser() {
        when(userRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(user(true)));

        UserDetails details=service.loadUserByUsername("anna@example.com");

        List<String> authorities=details.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .toList();

        assertThat(details.getUsername()).isEqualTo("anna@example.com");
        assertThat(details.getPassword()).isEqualTo("hash");
        assertThat(authorities).containsExactly("ROLE_USER");
        assertThat(details.isEnabled()).isTrue();
    }
    @Test
    void loadUserByUsername_cleansTheEmailBeforeSearching() {
        when(userRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(user(true)));

        UserDetails details = service.loadUserByUsername("  Anna@Example.com ");

        assertThat(details.getUsername()).isEqualTo("anna@example.com");
    }

    @Test
    void loadUserByUsername_marksDisabledUserAsDisabled() {
        when(userRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(user(false)));

        UserDetails details = service.loadUserByUsername("anna@example.com");

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_throwsWhenUserDoesNotExist() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("nobody@example.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

}

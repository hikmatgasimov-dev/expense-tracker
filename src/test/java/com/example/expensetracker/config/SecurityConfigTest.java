package com.example.expensetracker.config;

import com.example.expensetracker.controller.api.AuthApiController;
import com.example.expensetracker.dto.LoginRequest;
import com.example.expensetracker.dto.LoginResponse;
import com.example.expensetracker.entity.Role;
import com.example.expensetracker.service.AuthService;
import com.example.expensetracker.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthApiController.class)
@Import({SecurityConfig.class, JwtConfig.class, JwtService.class})
@ActiveProfiles("test")
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;

    private String bearer(Role role) {
        return "Bearer " + jwtService.generateToken("anna@example.com", role);
    }

    // Some URLs below have no controller yet. Security runs BEFORE the controller,
    // so 404 means "security let the request through" and 401/403 means "blocked".
    @Test
    void api_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void api_withGarbageToken_returns401() throws Exception {
        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
        }

@Test
    void api_withUserToken_passwordSecurity() throws  Exception {
        mockMvc.perform(get("/api/categories").header("Authorization",bearer(Role.USER)))
                .andExpect(status().isNotFound());
    }
    @Test
    void apiLogin_isPublicAndNeedsNoCsrfToken() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse("jwt-token", "Bearer", 3600));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "anna@example.com", "password": "secret123"}
                                """))
                .andExpect(status().isOk());

    }
    @Test
    void  apiAdminPath_withUserToken_returns403() throws Exception{
        mockMvc.perform(get("/api/admin/users").header("Authorization", bearer(Role.USER)))
                .andExpect(status().isForbidden());
        }

    @Test
    void apiAdminPath_withAdminToken_passesSecurity() throws Exception {
        mockMvc.perform(get("/api/admin/users").header("Authorization", bearer(Role.ADMIN))).
        andExpect(status().isNotFound());
    }
    @Test
    void page_withoutLogin_redirectsToLoginPage() throws Exception {
        mockMvc.perform(get("/expenses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void pageLoginForm_withoutCsrfToken_returns403() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "anna@example.com")
                        .param("password", "secret123"))
                .andExpect(status().isForbidden());
    }

}

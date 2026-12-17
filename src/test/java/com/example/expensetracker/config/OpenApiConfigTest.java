package com.example.expensetracker.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OpenApiConfigTest {

    @Test
    void openAPI_declaresBearerJwtScheme(){
        OpenAPI api=new OpenApiConfig().openAPI();

        SecurityScheme scheme = api.getComponents().getSecuritySchemes().get("bearerAuth");

        assertThat(api.getInfo().getTitle()).isEqualTo("Expense Tracker API");
        assertThat(scheme.getType()).isEqualTo(SecurityScheme.Type.HTTP);
        assertThat(scheme.getScheme()).isEqualTo("bearer");
        assertThat(scheme.getBearerFormat()).isEqualTo("JWT");
        assertThat(api.getSecurity()).hasSize(1);
    }
}

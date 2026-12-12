package com.example.expensetracker.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class JwtConfigTest {

    private final JwtConfig config=new JwtConfig();

    @Test
    void jwtEncoder_rejectsSecretShorterThan32Characters(){
        assertThatThrownBy(()->config.jwtDecoder("too-short"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 32");
    }
    @Test
    void jwtDecoder_rejectsSecretShorterThan32Characters() {
        assertThatThrownBy(() -> config.jwtDecoder("too-short"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 32");
    }

}

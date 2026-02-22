package com.in2it.cats.adapter.configuration;

import com.in2it.cats.adapter.configuration.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import com.in2it.cats.adapter.util.EncryptDecryptUtil;
import com.in2it.cats.adapter.util.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;

@SpringJUnitConfig
public class SecurityConfigTest {
    @Configuration
    static class TestConfig {

        @Bean
        public JwtAuthenticationFilter jwtAuthenticationFilter(ObjectMapper objectMapper, EncryptDecryptUtil encryptDecryptUtil) {
            return new JwtAuthenticationFilter(objectMapper, encryptDecryptUtil);
        }
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
        @Bean
        public EncryptDecryptUtil encryptDecryptUtil() {
            return new EncryptDecryptUtil();
        }
    }

    ApplicationContextRunner context = new ApplicationContextRunner().withUserConfiguration(SecurityConfig.class, TestConfig.class);

    @Test
    public void should_check_presence_of_security_beans() {
        context.run(it -> {
            assertThat(it).hasSingleBean(SecurityFilterChain.class);
            assertThat(it).hasSingleBean(PasswordEncoder.class);
            assertThat(it.getBean(PasswordEncoder.class)).isInstanceOf(BCryptPasswordEncoder.class);
            assertThat(it).hasSingleBean(AuthenticationManager.class);
        });
    }
}
package com.faisalali.ecommerce.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;

@Configuration
public class CommonConfig {

    /**
     * ✅ Bean for JSON serialization/deserialization
     * Used by Spring automatically for all REST controllers.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }


    /**
     * ✅ Bean for making REST API calls
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public RestClient restClient() {

        return RestClient.builder()
                .build();
    }
    /**
     * ✅ Bean for password encoding (used in authentication)
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // strength 12 = enterprise level
    }


    /**
     * ✅ Bean for consistent time handling (for auditing, timestamps, etc.)
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}

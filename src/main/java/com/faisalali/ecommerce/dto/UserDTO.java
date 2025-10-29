package com.faisalali.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDTO {

    private Long id;
    @NotEmpty(message = "Name cannot be null")
    private String customerId;
    private String name;
    @NotEmpty(message = "Email cannot be null")
    private String email;
    @NotEmpty(message = "Mobile cannot be null")
    private String mobile;
    @NotEmpty(message = "Password cannot be null")
    private String password;
}

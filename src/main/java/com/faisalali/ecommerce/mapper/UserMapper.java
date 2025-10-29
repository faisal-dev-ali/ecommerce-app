package com.faisalali.ecommerce.mapper;

import com.faisalali.ecommerce.dto.UserDTO;
import com.faisalali.ecommerce.entity.User;

public class UserMapper {

    public static User toEntity(UserDTO userDTO) {
        if (userDTO == null) return null;

        User user = new User();
        user.setId(null); // ID will be auto-generated
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setMobile(userDTO.getMobile());
        user.setPassword(userDTO.getPassword()); // only if present in DTO

        return user;
    }

    public static UserDTO toDTO(User user) {
        if (user == null) return null;

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        // do NOT include password in DTO for responses
        return dto;
    }
}

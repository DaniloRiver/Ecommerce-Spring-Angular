package com.danilodev.ecommerce.backend.infraestructure.dto;

import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.domain.model.UserType;

/** Datos de usuario que pueden salir de la API (sin contrasena). */
public record UserResponse(Integer id, String username, String firstname, String lastname,
                           String email, String address, String cellphone, UserType userType) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getFirstname(), user.getLastname(),
                user.getEmail(), user.getAddress(), user.getCellphone(), user.getUserType());
    }
}

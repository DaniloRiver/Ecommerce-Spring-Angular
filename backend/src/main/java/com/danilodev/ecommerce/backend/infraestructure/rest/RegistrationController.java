package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.RegistrationService;
import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.domain.model.UserType;
import com.danilodev.ecommerce.backend.infraestructure.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/security")
public class RegistrationController {
    private final RegistrationService registrationService;
    private final BCryptPasswordEncoder passwordEncoder;

    public RegistrationController(RegistrationService registrationService, BCryptPasswordEncoder passwordEncoder) {
        this.registrationService = registrationService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().length() < 6) {
            throw new IllegalArgumentException("Email y contrasena (minimo 6 caracteres) son obligatorios");
        }
        // El cliente no decide ni el id ni el rol
        user.setId(null);
        user.setUserType(UserType.USER);
        user.setDataCreated(null);
        user.setDataUpdated(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return new ResponseEntity<>(UserResponse.from(registrationService.register(user)), HttpStatus.CREATED);
    }
}

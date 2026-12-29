package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.UserService;
import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.infraestructure.dto.UserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    public UserController(UserService userService, BCryptPasswordEncoder passwordEncoder, CurrentUser currentUser) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.currentUser = currentUser;
    }

    /** Solo ADMIN (ver SecurityConfig). */
    @PostMapping
    public UserResponse save(@RequestBody User user) {
        if (user.getPassword() == null || user.getPassword().isBlank() || user.getUserType() == null) {
            throw new IllegalArgumentException("Contrasena y tipo de usuario son obligatorios");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return UserResponse.from(userService.save(user));
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Integer id, Authentication authentication) {
        currentUser.requireOwnerOrAdmin(authentication, id);
        return UserResponse.from(userService.findById(id));
    }
}

package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.UserService;
import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.infraestructure.dto.JWTClient;
import com.danilodev.ecommerce.backend.infraestructure.dto.UserDTO;
import com.danilodev.ecommerce.backend.infraestructure.jwt.JWTGenerator;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/security")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final JWTGenerator jwtGenerator;
    private final UserService userService;

    public LoginController(AuthenticationManager authenticationManager, JWTGenerator jwtGenerator, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtGenerator = jwtGenerator;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<JWTClient> login(@RequestBody UserDTO userDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDTO.username(), userDTO.password())
        );
        User user = userService.findByEmail(userDTO.username());
        String token = jwtGenerator.getToken(authentication);
        return ResponseEntity.ok(new JWTClient(user.getId(), token, user.getUserType().toString()));
    }
}

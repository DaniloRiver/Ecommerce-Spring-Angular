package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.UserService;
import com.danilodev.ecommerce.backend.domain.model.User;
import com.danilodev.ecommerce.backend.domain.model.UserType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Usuario del token y comprobaciones de propiedad. */
@Component
public class CurrentUser {
    private final UserService userService;

    public CurrentUser(UserService userService) {
        this.userService = userService;
    }

    public User get(Authentication authentication) {
        return userService.findByEmail(authentication.getName());
    }

    public void requireOwnerOrAdmin(Authentication authentication, Integer ownerId) {
        User user = get(authentication);
        if (user.getUserType() != UserType.ADMIN && !user.getId().equals(ownerId)) {
            throw new AccessDeniedException("Recurso de otro usuario");
        }
    }
}

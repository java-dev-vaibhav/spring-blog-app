package com.example.blogapp.security;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final PermissionService permissions;

    public GlobalModelAdvice(PermissionService permissions) {
        this.permissions = permissions;
    }

    @ModelAttribute("currentUser")
    public CustomUserDetails currentUser() {
        return permissions.currentUser();
    }
}
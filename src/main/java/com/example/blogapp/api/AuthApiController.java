package com.example.blogapp.api;

import com.example.blogapp.api.ApiDtos.*;
import com.example.blogapp.model.User;
import com.example.blogapp.security.CustomUserDetails;
import com.example.blogapp.security.PermissionService;
import com.example.blogapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UserService userService;
    private final PermissionService permissions;

    public AuthApiController(UserService userService, PermissionService permissions) {
        this.userService = userService;
        this.permissions = permissions;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request.name(), request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name()));
    }

    /** Handy for checking credentials: returns who the server thinks you are. */
    @GetMapping("/me")
    public UserResponse me() {
        CustomUserDetails me = permissions.currentUser();
        if (me == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        return new UserResponse(me.getId(), me.getName(), me.getEmail(),
                me.getRole() == null ? null : me.getRole().name());
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        CustomUserDetails me = permissions.currentUser();
        if (me == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        if (request.newPassword().equals(request.currentPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "New password must be different from the current one");
        }
        if (!userService.changePassword(me.getId(), request.currentPassword(), request.newPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        return ResponseEntity.noContent().build();
    }
}
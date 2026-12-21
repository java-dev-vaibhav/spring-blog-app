package com.example.blogapp.controller;

import com.example.blogapp.dto.ChangePasswordForm;
import com.example.blogapp.security.CustomUserDetails;
import com.example.blogapp.security.PermissionService;
import com.example.blogapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AccountController {

    private final UserService userService;
    private final PermissionService permissions;

    public AccountController(UserService userService, PermissionService permissions) {
        this.userService = userService;
        this.permissions = permissions;
    }

    @GetMapping("/account/password")
    public String form(Model model) {
        model.addAttribute("form", new ChangePasswordForm());
        return "change-password";
    }

    @PostMapping("/account/password")
    public String change(@Valid @ModelAttribute("form") ChangePasswordForm form,
                         BindingResult result,
                         HttpServletRequest request,
                         HttpServletResponse response,
                         Authentication authentication) {

        if (!result.hasFieldErrors("newPassword") && !result.hasFieldErrors("confirmPassword")
                && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (!result.hasFieldErrors("newPassword") && !result.hasFieldErrors("currentPassword")
                && form.getNewPassword().equals(form.getCurrentPassword())) {
            result.rejectValue("newPassword", "same", "New password must be different from the current one");
        }
        if (result.hasErrors()) {
            return "change-password";
        }

        CustomUserDetails me = permissions.currentUser();
        if (me == null || !userService.changePassword(me.getId(), form.getCurrentPassword(), form.getNewPassword())) {
            result.rejectValue("currentPassword", "wrong", "Current password is incorrect");
            return "change-password";
        }

        // end the session so the user logs in again with the new password
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login?passwordChanged";
    }
}
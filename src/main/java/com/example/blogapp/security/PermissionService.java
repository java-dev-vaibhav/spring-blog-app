package com.example.blogapp.security;

import com.example.blogapp.model.Comment;
import com.example.blogapp.model.Post;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("permissions")
public class PermissionService {

    /** Logged-in user, or null for anonymous visitors. */
    public CustomUserDetails currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth.getPrincipal() instanceof CustomUserDetails u ? u : null;
    }

    public boolean canCreatePost() {
        CustomUserDetails u = currentUser();
        return u != null && (u.isAdmin() || u.isAuthor());
    }

    /** Admin: any post. Author: only their own. */
    public boolean canModifyPost(Post post) {
        CustomUserDetails u = currentUser();
        if (u == null) return false;
        if (u.isAdmin()) return true;
        return u.isAuthor() && post.getAuthor().getId().equals(u.getId());
    }

    /** Comments on a post can be managed by that post's owner (or an admin). */
    public boolean canModifyComment(Comment comment) {
        CustomUserDetails u = currentUser();
        if (u == null) return false;
        return u.isAdmin() || comment.getPost().getAuthor().getId().equals(u.getId());
    }
}
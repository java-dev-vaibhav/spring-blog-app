package com.example.blogapp.controller;

import com.example.blogapp.model.Comment;
import com.example.blogapp.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // new top-level comment (parentId absent) OR reply (parentId present)
    @PostMapping("/posts/{postId}/comments")
    public String addComment(@PathVariable Long postId,
                             @RequestParam(required = false) Long parentId,
                             @ModelAttribute("commentForm") Comment form) {
        Comment saved = commentService.addComment(postId, parentId, form);
        return "redirect:/posts/" + postId + "#comment-" + saved.getId();
    }

    @PostMapping("/comments/{id}/update")
    public String updateComment(@PathVariable Long id,
                                @ModelAttribute("commentForm") Comment form) {
        Long postId = commentService.updateComment(id, form);
        return "redirect:/posts/" + postId + "#comment-" + id;
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id) {
        Long postId = commentService.deleteComment(id);
        return "redirect:/posts/" + postId;
    }
}
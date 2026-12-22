package com.example.blogapp.api;

import com.example.blogapp.api.ApiDtos.*;
import com.example.blogapp.model.Comment;
import com.example.blogapp.service.CommentService;
import com.example.blogapp.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentApiController {

    private final CommentService commentService;
    private final PostService postService;

    public CommentApiController(CommentService commentService, PostService postService) {
        this.commentService = commentService;
        this.postService = postService;
    }

    @GetMapping("/posts/{postId}/comments")
    @Transactional(readOnly = true)
    public List<CommentResponse> list(@PathVariable Long postId) {
        postService.getViewablePost(postId);   // 404 for drafts the caller may not see
        return commentService.getTopLevelComments(postId).stream().map(ApiMapper::commentTree).toList();
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentResponse> add(@PathVariable Long postId,
                                               @Valid @RequestBody CommentRequest request) {
        Comment form = new Comment();
        form.setName(request.name());
        form.setEmail(request.email());
        form.setComment(request.comment());
        Comment saved = commentService.addComment(postId, request.parentId(), form);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiMapper.commentTree(saved));
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody CommentUpdateRequest request) {
        Comment form = new Comment();
        form.setComment(request.comment());
        commentService.updateComment(id, form);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}
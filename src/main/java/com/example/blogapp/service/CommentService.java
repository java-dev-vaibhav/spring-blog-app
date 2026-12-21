package com.example.blogapp.service;

import com.example.blogapp.model.Comment;
import com.example.blogapp.model.Post;
import com.example.blogapp.repository.CommentRepository;
import com.example.blogapp.repository.PostRepository;
import com.example.blogapp.security.CustomUserDetails;
import com.example.blogapp.security.PermissionService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PermissionService permissions;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository,
                          PermissionService permissions) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.permissions = permissions;
    }

    @Transactional(readOnly = true)
    public List<Comment> getTopLevelComments(Long postId) {
        return commentRepository.findByPostIdAndParentIsNullOrderByCreatedAtAsc(postId);
    }

    // logged-in users only
    @Transactional
    public Comment addComment(Long postId, Long parentId, Comment form) {
        CustomUserDetails me = permissions.currentUser();
        if (me == null) {
            throw new AccessDeniedException("Please log in to comment");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + postId));

        if (!post.isPublished() && !permissions.canModifyPost(post)) {
            throw new IllegalArgumentException("Post not found: " + postId);
        }
        if (form.getComment() == null || form.getComment().isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }

        Comment comment = new Comment();
        comment.setComment(form.getComment().trim());
        comment.setPost(post);
        comment.setName(me.getName());   // identity comes from the account, never from the form
        comment.setEmail(me.getEmail());

        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent comment not found: " + parentId));
            if (!parent.getPost().getId().equals(postId)) {
                throw new IllegalArgumentException("Parent comment belongs to a different post");
            }
            comment.setParent(parent);
        }
        return commentRepository.save(comment);
    }

    // only the post owner (or an admin); only the text can change
    @Transactional
    public Long updateComment(Long id, Comment form) {
        Comment existing = findOrThrow(id);
        requireCanModify(existing);
        if (form.getComment() == null || form.getComment().isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
        existing.setComment(form.getComment().trim());
        return existing.getPost().getId();
    }

    // only the post owner (or an admin); replies are deleted with it
    @Transactional
    public Long deleteComment(Long id) {
        Comment existing = findOrThrow(id);
        requireCanModify(existing);
        Long postId = existing.getPost().getId();
        commentRepository.delete(existing);
        return postId;
    }

    private Comment findOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + id));
    }

    private void requireCanModify(Comment comment) {
        if (!permissions.canModifyComment(comment)) {
            throw new AccessDeniedException("You are not allowed to modify this comment");
        }
    }
}
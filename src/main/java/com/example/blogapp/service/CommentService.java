package com.example.blogapp.service;

import com.example.blogapp.model.Comment;
import com.example.blogapp.model.Post;
import com.example.blogapp.repository.CommentRepository;
import com.example.blogapp.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public List<Comment> getTopLevelComments(Long postId) {
        return commentRepository.findByPostIdAndParentIsNullOrderByCreatedAtAsc(postId);
    }

    @Transactional
    public Comment addComment(Long postId, Long parentId, Comment form) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + postId));

        if (form.getComment() == null || form.getComment().isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }

        Comment comment = new Comment();
        comment.setComment(form.getComment().trim());
        comment.setPost(post);
        comment.setName(form.getName());
        comment.setEmail(form.getEmail());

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

    @Transactional
    public Long updateComment(Long id, Comment form) {
        Comment existing = findOrThrow(id);
        if (form.getComment() == null || form.getComment().isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
        existing.setName(form.getName());
        existing.setEmail(form.getEmail());
        existing.setComment(form.getComment().trim());
        return existing.getPost().getId();
    }

    @Transactional
    public Long deleteComment(Long id) {
        Comment existing = findOrThrow(id);
        Long postId = existing.getPost().getId();
        commentRepository.delete(existing);
        return postId;
    }

    private Comment findOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + id));
    }

}
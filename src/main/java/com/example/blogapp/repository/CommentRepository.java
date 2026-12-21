package com.example.blogapp.repository;
import com.example.blogapp.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // only top-level comments; replies are reached through comment.getReplies()
    List<Comment> findByPostIdAndParentIsNullOrderByCreatedAtAsc(Long postId);
}
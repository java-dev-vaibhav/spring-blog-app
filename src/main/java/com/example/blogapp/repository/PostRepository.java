package com.example.blogapp.repository;

import com.example.blogapp.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {
    Page<Post> findByAuthorId(Long authorId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "author")
    Optional<Post> findById(Long id);

    // posts having ANY of the given tags; DISTINCT avoids duplicates from the join
    Page<Post> findDistinctByTagsIdIn(Collection<Long> tagIds, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "author")
    Page<Post> findAll(Specification<Post> spec, Pageable pageable);


    // only published posts, newest first
    List<Post> findByPublishedTrueOrderByPublishedAtDesc();

    // quick duplicate-title check before creating a post
    boolean existsByTitleIgnoreCase(String title);

    long countByAuthorId(Long authorId);

    // keyword search across title, excerpt, content, author name and tag names (union / OR)
    @Query("""
            SELECT DISTINCT p FROM Post p
            LEFT JOIN p.author a
            LEFT JOIN p.tags t
            WHERE LOWER(p.title)   LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.excerpt) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(a.name)    LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(t.name)    LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    // drafts, most recently edited first
    @EntityGraph(attributePaths = "author")
    List<Post> findByPublishedFalseOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = "author")
    List<Post> findByPublishedFalseAndAuthorIdOrderByUpdatedAtDesc(Long authorId);
}
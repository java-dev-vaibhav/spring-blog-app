package com.example.blogapp.service;

import com.example.blogapp.model.Post;
import com.example.blogapp.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public Page<Post> getPosts(int start, int limit, String sortField, String order,
                               String search, List<Long> authorIds, List<Long> tagIds,
                               LocalDate fromDate, LocalDate toDate) {

        String field = switch (sortField) {
            case "title" -> "title";
            default -> "publishedAt";
        };
        Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, field).and(Sort.by(Sort.Direction.DESC, "id"));

        int pageIndex = (start - 1) / limit;
        PageRequest pageable = PageRequest.of(pageIndex, limit, sort);

        return postRepository.findAll(
                PostSpecifications.withFilters(search, authorIds, tagIds, fromDate, toDate), pageable);
    }

    // ---------- read ----------
    @Transactional(readOnly = true)
    public Post getById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }
}
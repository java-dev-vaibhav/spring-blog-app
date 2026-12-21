package com.example.blogapp.service;

import com.example.blogapp.dto.PostForm;
import com.example.blogapp.model.Post;
import com.example.blogapp.model.Tag;
import com.example.blogapp.model.User;
import com.example.blogapp.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository,
                       TagRepository tagRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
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

    @Transactional
    public Post create(PostForm form) {
        Post post = new Post();
        apply(post, form);
        post.setAuthor(resolveAuthor(form));
        post.setPublishedAt(LocalDateTime.now());   // recorded automatically
        post.setPublished(true);
        return postRepository.save(post);
    }

    private User resolveAuthor(PostForm form) {
        return userRepository.findById(form.getAuthorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author not found"));
    }

    private void apply(Post post, PostForm f) {
        post.setTitle(f.getTitle().trim());
        post.setContent(f.getContent());
        post.setExcerpt(f.getExcerpt() == null || f.getExcerpt().isBlank()
                ? makeExcerpt(f.getContent()) : f.getExcerpt().trim());

        Set<Tag> tags = resolveTags(f.getTags());
        post.getTags().clear();
        post.getTags().addAll(tags);
    }

    private String makeExcerpt(String content) {
        String plain = content.trim().replaceAll("\\s+", " ");
        return plain.length() > 200 ? plain.substring(0, 200).trim() + "..." : plain;
    }

    private Set<Tag> resolveTags(String raw) {
        Set<Tag> result = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) return result;
        Set<String> seen = new HashSet<>();
        for (String part : raw.split(",")) {
            String name = part.trim();
            if (name.isEmpty() || !seen.add(name.toLowerCase())) continue;
            Tag tag = tagRepository.findByNameIgnoreCase(name).orElseGet(() -> {
                Tag t = new Tag();
                t.setName(name);
                return tagRepository.save(t);
            });
            result.add(tag);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public PostForm toForm(Post p) {
        PostForm f = new PostForm();
        f.setTitle(p.getTitle());
        f.setExcerpt(p.getExcerpt());
        f.setContent(p.getContent());
        f.setAuthorId(p.getAuthor().getId());
        f.setTags(p.getTags().stream().map(Tag::getName).collect(Collectors.joining(", ")));
        return f;
    }

    @Transactional
    public Post update(Long id, PostForm form) {
        Post post = getById(id);
        apply(post, form);
        post.setAuthor(resolveAuthor(form));
        post.setUpdatedAt(LocalDateTime.now());     // always record the edit time
        return post;
    }

    @Transactional
    public void delete(Long id) {
        postRepository.delete(getById(id));
    }
}

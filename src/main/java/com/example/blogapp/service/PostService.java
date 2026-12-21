package com.example.blogapp.service;

import com.example.blogapp.dto.PostForm;
import com.example.blogapp.model.Post;
import com.example.blogapp.model.Tag;
import com.example.blogapp.model.User;
import com.example.blogapp.repository.*;
import com.example.blogapp.security.CustomUserDetails;
import com.example.blogapp.security.PermissionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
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
    private final PermissionService permissions;

    public PostService(PostRepository postRepository, UserRepository userRepository,
                       TagRepository tagRepository, PermissionService permissions) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.permissions = permissions;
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

    /** Post for the edit page: only the owner (or an admin) may load it. */
    @Transactional(readOnly = true)
    public Post getEditablePost(Long id) {
        Post post = getById(id);
        requireCanModify(post);
        return post;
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

    // ---------- create / update / delete (authorized) ----------
    @Transactional
    public Post create(PostForm form) {
        CustomUserDetails me = permissions.currentUser();
        if (!permissions.canCreatePost()) {
            throw new AccessDeniedException("You are not allowed to create posts");
        }
        Post post = new Post();
        apply(post, form);
        post.setPublishedAt(LocalDateTime.now());
        post.setPublished(true);
        post.setAuthor(resolveAuthor(form, me));
        return postRepository.save(post);
    }

    @Transactional
    public Post update(Long id, PostForm form) {
        Post post = getById(id);
        requireCanModify(post);
        CustomUserDetails me = permissions.currentUser();

        apply(post, form);
        post.setUpdatedAt(LocalDateTime.now()); // always record the edit time

        // only an admin may change the author; authors always keep themselves
        if (me.isAdmin() && form.getAuthorId() != null) {
            post.setAuthor(resolveAuthor(form, me));
        }
        return post;
    }

    @Transactional
    public void delete(Long id) {
        Post post = getById(id);
        requireCanModify(post);
        postRepository.delete(post);
    }

    // ---------- helpers ----------
    private void requireCanModify(Post post) {
        if (!permissions.canModifyPost(post)) {
            throw new AccessDeniedException("You are not allowed to modify this post");
        }
    }

    private User resolveAuthor(PostForm form, CustomUserDetails me) {
        Long authorId = (me.isAdmin() && form.getAuthorId() != null) ? form.getAuthorId() : me.getId();
        return userRepository.findById(authorId)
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
}
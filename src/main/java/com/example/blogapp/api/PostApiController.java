package com.example.blogapp.api;

import com.example.blogapp.api.ApiDtos.*;
import com.example.blogapp.dto.PostForm;
import com.example.blogapp.model.Post;
import com.example.blogapp.repository.TagRepository;
import com.example.blogapp.repository.UserRepository;
import com.example.blogapp.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PostApiController {

    private final PostService postService;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public PostApiController(PostService postService, UserRepository userRepository, TagRepository tagRepository) {
        this.postService = postService;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    // GET /api/posts?start=1&limit=10&sortField=publishedAt&order=desc&search=spring&authorId=1&tagId=2&tagId=3
    @GetMapping("/posts")
    @Transactional(readOnly = true)
    public PagedResponse<PostSummary> list(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "publishedAt") String sortField,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Long> authorId,
            @RequestParam(required = false) List<Long> tagId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        start = Math.max(start, 1);
        limit = Math.max(1, Math.min(limit, 50));
        order = "asc".equalsIgnoreCase(order) ? "asc" : "desc";

        Page<Post> page = postService.getPosts(start, limit, sortField, order, search,
                authorId == null ? List.of() : authorId,
                tagId == null ? List.of() : tagId,
                fromDate, toDate);

        return new PagedResponse<>(page.getContent().stream().map(ApiMapper::summary).toList(),
                start, limit, page.getTotalElements(), page.getTotalPages());
    }

    @GetMapping("/posts/{id}")
    @Transactional(readOnly = true)
    public PostDetail get(@PathVariable Long id) {
        return ApiMapper.detail(postService.getViewablePost(id));   // 404 for drafts the caller may not see
    }

    @PostMapping("/posts")
    public ResponseEntity<PostDetail> create(@Valid @RequestBody PostRequest request) {
        Post saved = postService.create(toForm(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(ApiMapper.detail(saved));
    }

    @PutMapping("/posts/{id}")
    public PostDetail update(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        return ApiMapper.detail(postService.update(id, toForm(request)));
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/drafts")
    @Transactional(readOnly = true)
    public List<PostSummary> drafts() {
        return postService.getDrafts().stream().map(ApiMapper::summary).toList();
    }

    @GetMapping("/tags")
    public List<TagInfo> tags() {
        return tagRepository.findAll(Sort.by("name")).stream().map(ApiMapper::tag).toList();
    }

    @GetMapping("/authors")
    public List<AuthorInfo> authors() {
        return userRepository.findAll(Sort.by("name")).stream().map(ApiMapper::author).toList();
    }

    private PostForm toForm(PostRequest r) {
        PostForm f = new PostForm();
        f.setTitle(r.title());
        f.setExcerpt(r.excerpt());
        f.setContent(r.content());
        f.setAuthorId(r.authorId());
        f.setTags(r.tags() == null ? "" : String.join(", ", r.tags()));
        f.setPublished(r.published() == null || r.published());
        return f;
    }
}
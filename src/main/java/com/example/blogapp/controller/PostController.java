package com.example.blogapp.controller;

import com.example.blogapp.dto.PostForm;
import com.example.blogapp.model.Post;
import com.example.blogapp.repository.TagRepository;
import com.example.blogapp.repository.UserRepository;
import com.example.blogapp.security.PermissionService;
import com.example.blogapp.service.CommentService;
import com.example.blogapp.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class PostController {

    private final PostService postService;
    private final CommentService commentService;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final PermissionService permissions;

    public PostController(PostService postService, CommentService commentService,
                          UserRepository userRepository, TagRepository tagRepository,
                          PermissionService permissions) {
        this.postService = postService;
        this.commentService = commentService;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.permissions = permissions;
    }

    // ---------- public: list / search / filter / sort / paginate ----------
    @GetMapping("/")
    public String list(@RequestParam(defaultValue = "1") int start,
                       @RequestParam(defaultValue = "10") int limit,
                       @RequestParam(defaultValue = "publishedAt") String sortField,
                       @RequestParam(defaultValue = "desc") String order,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) List<Long> authorId,
                       @RequestParam(required = false) List<Long> tagId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                       Model model) {

        start = Math.max(start, 1);
        limit = Math.max(1, Math.min(limit, 50));
        order = "asc".equalsIgnoreCase(order) ? "asc" : "desc";
        List<Long> authorIds = authorId == null ? List.of() : authorId;
        List<Long> tagIds = tagId == null ? List.of() : tagId;

        Page<Post> posts = postService.getPosts(start, limit, sortField, order,
                search, authorIds, tagIds, fromDate, toDate);

        UriComponentsBuilder b = UriComponentsBuilder.newInstance()
                .queryParam("limit", limit)
                .queryParam("sortField", sortField)
                .queryParam("order", order);
        if (search != null && !search.isBlank()) b.queryParam("search", search.trim());
        authorIds.forEach(id -> b.queryParam("authorId", id));
        tagIds.forEach(id -> b.queryParam("tagId", id));
        if (fromDate != null) b.queryParam("fromDate", fromDate);
        if (toDate != null) b.queryParam("toDate", toDate);
        String qs = "?" + b.build().encode().getQuery();

        model.addAttribute("posts", posts);
        model.addAttribute("limit", limit);
        model.addAttribute("sortField", sortField);
        model.addAttribute("order", order);
        model.addAttribute("search", search);
        model.addAttribute("authorIds", authorIds);
        model.addAttribute("tagIds", tagIds);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("qs", qs);
        model.addAttribute("authors", userRepository.findAll());
        model.addAttribute("tags", tagRepository.findAll());
        return "index";
    }

    // ---------- public: single post (a draft only for its owner / admin) ----------
    @GetMapping("/posts/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.getViewablePost(id));
        model.addAttribute("comments", commentService.getTopLevelComments(id));
        return "post";
    }

    // ---------- AUTHOR / ADMIN: my drafts ----------
    @GetMapping("/drafts")
    public String drafts(Model model) {
        model.addAttribute("drafts", postService.getDrafts());
        return "drafts";
    }

    // ---------- AUTHOR / ADMIN: create ----------
    @GetMapping("/posts/new")
    public String newForm(Model model) {
        PostForm form = new PostForm();
        form.setPublished(true); // publish box is ticked by default; untick to save as a draft
        form.setAuthorId(permissions.currentUser().getId()); // admin dropdown defaults to themselves
        prepareForm(model, form, "/posts", "Create Post");
        return "post-form";
    }

    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute("form") PostForm form,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            prepareFormAttributes(model, "/posts", "Create Post");
            return "post-form";
        }
        Post saved = postService.create(form);
        return "redirect:/posts/" + saved.getId();
    }

    // ---------- owner / ADMIN: update ----------
    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Post post = postService.getEditablePost(id); // 403 if not owner / admin
        prepareForm(model, postService.toForm(post), "/posts/" + id + "/edit", "Edit Post");
        return "post-form";
    }

    @PostMapping("/posts/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") PostForm form,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            prepareFormAttributes(model, "/posts/" + id + "/edit", "Edit Post");
            return "post-form";
        }
        postService.update(id, form);
        return "redirect:/posts/" + id;
    }

    // ---------- owner / ADMIN: delete ----------
    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id) {
        postService.delete(id);
        return "redirect:/";
    }

    // ---------- helpers ----------
    private void prepareForm(Model model, PostForm form, String action, String heading) {
        model.addAttribute("form", form);
        prepareFormAttributes(model, action, heading);
    }

    private void prepareFormAttributes(Model model, String action, String heading) {
        model.addAttribute("formAction", action);
        model.addAttribute("heading", heading);
        model.addAttribute("authors", userRepository.findAll()); // used by the admin's author dropdown
    }
}
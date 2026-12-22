package com.example.blogapp.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ApiDtos {

    private ApiDtos() {}

    // ----- responses -----
    public record AuthorInfo(Long id, String name) {}
    public record TagInfo(Long id, String name) {}

    public record PostSummary(Long id, String title, String excerpt, AuthorInfo author, List<TagInfo> tags,
                              LocalDateTime publishedAt, boolean published) {}

    public record PostDetail(Long id, String title, String excerpt, String content, AuthorInfo author,
                             List<TagInfo> tags, LocalDateTime publishedAt, LocalDateTime updatedAt,
                             boolean published) {}

    public record PagedResponse<T>(List<T> items, int start, int limit, long totalItems, int totalPages) {}

    // commenter emails are deliberately not exposed
    public record CommentResponse(Long id, String name, String comment, LocalDateTime createdAt,
                                  List<CommentResponse> replies) {}

    public record UserResponse(Long id, String name, String email, String role) {}

    public record ApiError(String timestamp, int status, String error, String message,
                           Map<String, String> fieldErrors) {}

    // ----- requests -----
    // authorId is only used by admins; published defaults to true when omitted
    public record PostRequest(@NotBlank @Size(max = 255) String title,
                              @Size(max = 500) String excerpt,
                              @NotBlank String content,
                              List<String> tags,
                              Long authorId,
                              Boolean published) {}

    // name and email are only needed by visitors who are not logged in
    public record CommentRequest(String name, String email, @NotBlank String comment, Long parentId) {}

    public record CommentUpdateRequest(@NotBlank String comment) {}

    public record RegisterRequest(@NotBlank @Size(max = 100) String name,
                                  @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6, max = 72) String password) {}

    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 6, max = 72) String newPassword) {}
}
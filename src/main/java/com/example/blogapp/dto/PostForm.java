package com.example.blogapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PostForm {
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title is too long")
    private String title;

    @Size(max = 500, message = "Excerpt must be at most 500 characters")
    private String excerpt;

    @NotBlank(message = "Content is required")
    private String content;

    // only used when an ADMIN picks the author; authors always post as themselves
    private Long authorId;

    private String tags;

    // ticked = publish now, unticked = save as draft
    private boolean published;

}
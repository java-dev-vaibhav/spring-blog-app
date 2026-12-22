package com.example.blogapp.api;

import com.example.blogapp.api.ApiDtos.*;
import com.example.blogapp.model.Comment;
import com.example.blogapp.model.Post;
import com.example.blogapp.model.Tag;
import com.example.blogapp.model.User;

import java.util.List;

public final class ApiMapper {

    private ApiMapper() {}

    public static AuthorInfo author(User u) {
        return new AuthorInfo(u.getId(), u.getName());
    }

    public static TagInfo tag(Tag t) {
        return new TagInfo(t.getId(), t.getName());
    }

    private static List<TagInfo> tags(Post p) {
        return p.getTags().stream().map(ApiMapper::tag).toList();
    }

    public static PostSummary summary(Post p) {
        return new PostSummary(p.getId(), p.getTitle(), p.getExcerpt(), author(p.getAuthor()),
                tags(p), p.getPublishedAt(), p.isPublished());
    }

    public static PostDetail detail(Post p) {
        return new PostDetail(p.getId(), p.getTitle(), p.getExcerpt(), p.getContent(), author(p.getAuthor()),
                tags(p), p.getPublishedAt(), p.getUpdatedAt(), p.isPublished());
    }

    /** Recursive: each comment carries its replies. */
    public static CommentResponse commentTree(Comment c) {
        return new CommentResponse(c.getId(), c.getName(), c.getComment(), c.getCreatedAt(),
                c.getReplies().stream().map(ApiMapper::commentTree).toList());
    }
}
package com.example.demo.post.dto;

import java.time.LocalDateTime;

import com.example.demo.post.entity.Post;

public record PostResponse(
        Long id,
        String titile,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}

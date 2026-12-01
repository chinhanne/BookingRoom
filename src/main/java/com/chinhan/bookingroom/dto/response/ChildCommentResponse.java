package com.chinhan.bookingroom.dto.response;

import java.time.LocalDateTime;

public record ChildCommentResponse(
        String id,
        String parentId,
        String userId,
        String content,
        boolean display,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}

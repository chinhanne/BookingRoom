package com.chinhan.bookingroom.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommentResponse {
    String id;
    String roomId;
    String userId;
    String parentId;
    List<ChildCommentResponse> childComments;
    String content;
    boolean display;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

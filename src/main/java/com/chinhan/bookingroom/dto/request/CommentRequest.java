package com.chinhan.bookingroom.dto.request;

public record CommentRequest(String roomId, String content, String parentCommentId) {

}

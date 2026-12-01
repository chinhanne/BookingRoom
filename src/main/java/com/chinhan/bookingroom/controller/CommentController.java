package com.chinhan.bookingroom.controller;

import com.chinhan.bookingroom.dto.ApiResponse;
import com.chinhan.bookingroom.dto.PageResponse;
import com.chinhan.bookingroom.dto.request.CommentRequest;
import com.chinhan.bookingroom.dto.response.CommentResponse;
import com.chinhan.bookingroom.service.CommentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/comment")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentController {
   CommentService commentService;

    @PostMapping
    public ApiResponse<CommentResponse> createComment(@RequestBody CommentRequest request){
        return ApiResponse.<CommentResponse>builder()
                .result(commentService.createComment(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<CommentResponse> updateComment(@PathVariable String id, @RequestBody CommentRequest request){
        return ApiResponse.<CommentResponse>builder()
                .result(commentService.updateComment(id, request))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<CommentResponse>> getAllComment(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size
    ){
        return ApiResponse.<PageResponse<CommentResponse>>builder()
                .result(commentService.getAllComment(page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CommentResponse> getCommentById(@PathVariable String id){
        return ApiResponse.<CommentResponse>builder()
                .result(commentService.getCommentById(id))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteComment(@PathVariable String id){
        commentService.deleteComment(id);
        return ApiResponse.<String>builder()
                .result("Deleted successful")
                .build();
    }

    @PutMapping("/updateDisplay/{id}")
    public ApiResponse<String> updateDisplayComment(@PathVariable String id, @RequestBody boolean display){
        commentService.updateDisplayComment(id, display);
        return ApiResponse.<String>builder()
                .result("Updated successful")
                .build();
    }

    @GetMapping("/room_comment/{id}")
    public ApiResponse<List<CommentResponse>> getRoomCommentById(@PathVariable String id){
        return ApiResponse.<List<CommentResponse>>builder()
                .result(commentService.getCommentByRoomId(id))
                .build();
    }

    @GetMapping("/comment_with_childs/{id}")
    public ApiResponse<CommentResponse> getCommentWithChild(@PathVariable String id){
        return ApiResponse.<CommentResponse>builder()
                .result(commentService.getCommentWithChildComment(id))
                .build();
    }
}

package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.dto.PageResponse;
import com.chinhan.bookingroom.dto.request.CommentRequest;
import com.chinhan.bookingroom.dto.response.ChildCommentResponse;
import com.chinhan.bookingroom.dto.response.CommentResponse;
import com.chinhan.bookingroom.entity.Comment;
import com.chinhan.bookingroom.entity.Room;
import com.chinhan.bookingroom.entity.User;
import com.chinhan.bookingroom.exception.AppException;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.mapper.CommentMapper;
import com.chinhan.bookingroom.repository.CommentRepository;
import com.chinhan.bookingroom.repository.RoomRepository;
import com.chinhan.bookingroom.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentService {
    CommentRepository commentRepository;
    CommentMapper commentMapper;
    RoomRepository roomRepository;
    UserRepository userRepository;

    public String getUserCurrentId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return jwt.getSubject();
    }

    public CommentResponse createComment(CommentRequest request){
        Room room = roomRepository.findById(request.roomId()).orElseThrow(() ->
                new AppException(ErrorCode.ROOM_NOT_EXISTED));

        String userId = getUserCurrentId();

        User user = userRepository.findById(userId).orElseThrow(() ->
                new AppException(ErrorCode.USER_NOT_EXISTED));

        var comments = commentMapper.toComment(request);
        comments.setRoom(room);
        comments.setUser(user);

        if(request.parentCommentId() != null){
            Comment parentComment = commentRepository.findById(request.parentCommentId()).orElseThrow(() ->
                    new AppException(ErrorCode.COMMENT_NOT_PARENTCOMMENT));
            comments.setParentComment(parentComment);
        }else{
            comments.setParentComment(null);
        }
        return commentMapper.toCommentResponse(commentRepository.save(comments));
    }

    public boolean isCommentOwner(String commentId) {
        var userId = getUserCurrentId();

        Comment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) return false;

        return comment.getUser().getId().toString().equals(userId);
    }


    @PreAuthorize("hasRole('ADMIN') or @commentService.isCommentOwner(#id, authentication)")
    public CommentResponse updateComment(String id, CommentRequest request){
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_EXISTED));

        commentMapper.updateComment(comment, request);
        commentRepository.save(comment);
        return commentMapper.toCommentResponse(comment);
    }

    public CommentResponse getCommentById(String id){
        return commentMapper.toCommentResponse(commentRepository.findById(id).orElseThrow(() ->
                new AppException(ErrorCode.COMMENT_NOT_EXISTED)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<CommentResponse> getAllComment(int page, int size){
        Sort sort = Sort.by("id").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        var pageData = commentRepository.findAll(pageable);
        return PageResponse.<CommentResponse>builder()
                .pageSize(size)
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .currentPage(page)
                .data(pageData.getContent().stream().map(commentMapper::toCommentResponse).toList())
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CommentResponse updateDisplayComment(String id, boolean display){
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_EXISTED));
        comment.setDisplay(display);
        return commentMapper.toCommentResponse(commentRepository.save(comment));
    }

    public List<CommentResponse> getCommentByRoomId(String id){
        List<Comment> comment = commentRepository.findRoomById(id);
        return comment.stream().map(commentMapper::toCommentResponse).toList();
    }

    public CommentResponse getCommentWithChildComment(String id){
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_EXISTED));

        CommentResponse commentResponse = commentMapper.toCommentResponse(comment);

        List<ChildCommentResponse> childComments = commentMapper.toChildCommentResponse(comment.getChildComments());
        commentResponse.setUserId(comment.getUser().getId());
        commentResponse.setChildComments(childComments);
        return commentResponse;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteComment(String id){
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_EXISTED));
        commentRepository.delete(comment);
    }
}

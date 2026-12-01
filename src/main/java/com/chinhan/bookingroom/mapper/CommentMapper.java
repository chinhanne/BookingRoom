package com.chinhan.bookingroom.mapper;

import com.chinhan.bookingroom.dto.request.AmenityRequest;
import com.chinhan.bookingroom.dto.request.CommentRequest;
import com.chinhan.bookingroom.dto.response.AmenityResponse;
import com.chinhan.bookingroom.dto.response.ChildCommentResponse;
import com.chinhan.bookingroom.dto.response.CommentResponse;
import com.chinhan.bookingroom.entity.Amenity;
import com.chinhan.bookingroom.entity.Comment;
import org.mapstruct.*;
import org.springframework.context.annotation.Bean;

import java.util.List;

@Mapper(componentModel = "spring",  nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CommentMapper {

    @Mapping(source = "roomId", target = "room.id")
    @Mapping(source = "parentCommentId", target = "parentComment.id")
    Comment toComment(CommentRequest request);

    @Mapping(source = "room.id", target = "roomId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "parentComment.id", target = "parentId")
    @Mapping(source = "childComments", target = "childComments")
    CommentResponse toCommentResponse(Comment comment);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateComment(@MappingTarget Comment comment, CommentRequest request);

    @Mapping(source = "parentComment.id", target = "parentId")
    @Mapping(source = "user.id", target = "userId")
    ChildCommentResponse toChildCommentResponse(Comment comment);

    List<ChildCommentResponse> toChildCommentResponse(List<Comment> childComments);
}

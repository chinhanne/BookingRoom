package com.chinhan.bookingroom.repository;

import com.chinhan.bookingroom.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {
    List<Comment> findRoomById(String id);
}

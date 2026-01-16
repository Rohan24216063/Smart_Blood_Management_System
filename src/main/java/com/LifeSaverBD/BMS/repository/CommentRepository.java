package com.LifeSaverBD.BMS.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Comment;
import com.LifeSaverBD.BMS.entity.Post;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    // Get all comments for a post (newest first)
    List<Comment> findByPostOrderByCreatedAtDesc(Post post);
    
    // Get all comments for a post
    List<Comment> findByPost(Post post);
    
    // Get comments count for a post
    Long countByPost(Post post);
}

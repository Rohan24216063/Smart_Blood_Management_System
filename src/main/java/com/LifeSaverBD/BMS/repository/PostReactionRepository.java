package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.PostReaction;
import com.LifeSaverBD.BMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface PostReactionRepository extends JpaRepository<PostReaction, Long> {
    Optional<PostReaction> findByPostAndUser(Post post, User user);
    Long countByPost(Post post);
    void deleteByPostAndUser(Post post, User user);
    List<PostReaction> findByPost(Post post);
    
    @Query("SELECT pr.reactionType as type, COUNT(pr) as count FROM PostReaction pr WHERE pr.post = :post GROUP BY pr.reactionType")
    List<Map<String, Object>> countReactionsByPost(Post post);
}

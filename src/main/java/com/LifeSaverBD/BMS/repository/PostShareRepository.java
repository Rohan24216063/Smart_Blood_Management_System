package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.PostShare;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface PostShareRepository extends JpaRepository<PostShare, Long> {
    
    List<PostShare> findByOriginalPost(Post post);
    
    List<PostShare> findBySharedByUser(User user);
    
    Optional<PostShare> findByOriginalPostAndSharedByUser(Post post, User user);
    
    Long countByOriginalPost(Post post);
    
    List<PostShare> findBySharedByUserOrderBySharedAtDesc(User user);
}

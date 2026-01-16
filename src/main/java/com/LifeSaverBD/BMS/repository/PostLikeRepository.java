package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.PostLike;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    
    // Check if user liked a post
    Optional<PostLike> findByPostAndUser(Post post, User user);
    
    // Check if hospital liked a post
    Optional<PostLike> findByPostAndHospital(Post post, Hospital hospital);
    
    // Check if organization liked a post
    Optional<PostLike> findByPostAndOrganization(Post post, Organization organization);
    
    // Get all likes for a post
    List<PostLike> findByPost(Post post);
    
    // Count likes for a post
    Long countByPost(Post post);
    
    // Delete like by user
    void deleteByPostAndUser(Post post, User user);
    
    // Delete like by hospital
    void deleteByPostAndHospital(Post post, Hospital hospital);
    
    // Delete like by organization
    void deleteByPostAndOrganization(Post post, Organization organization);
}

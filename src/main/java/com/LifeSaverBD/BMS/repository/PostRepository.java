package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    // Get all posts ordered by creation date (newest first)
    List<Post> findAllByOrderByCreatedAtDesc();
    
    // Get posts by user
    List<Post> findByUserOrderByCreatedAtDesc(User user);
    
    // Get posts by hospital
    List<Post> findByHospitalOrderByCreatedAtDesc(Hospital hospital);
    
    // Get posts by organization
    List<Post> findByOrganizationOrderByCreatedAtDesc(Organization organization);
    
    // Get posts by type
    List<Post> findByPostTypeOrderByCreatedAtDesc(String postType);
    
    // Get urgent posts only
    List<Post> findByIsUrgentTrueOrderByCreatedAtDesc();
    
    // Get posts by blood group
    List<Post> findByBloodGroupOrderByCreatedAtDesc(String bloodGroup);
    
    // Search posts by content
    @Query("SELECT p FROM Post p WHERE LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.createdAt DESC")
    List<Post> searchByContent(@Param("keyword") String keyword);
    
    // Get posts by location (for nearby feature)
    @Query("SELECT p FROM Post p WHERE LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')) ORDER BY p.createdAt DESC")
    List<Post> findByLocationContainingIgnoreCase(@Param("location") String location);
}

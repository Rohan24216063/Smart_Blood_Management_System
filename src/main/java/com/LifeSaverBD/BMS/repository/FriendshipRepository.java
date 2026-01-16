package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Friendship;
import com.LifeSaverBD.BMS.entity.FriendshipStatus;
import com.LifeSaverBD.BMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    
    // Find friendship between two users
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.user.id = :userId AND f.friend.id = :friendId) OR " +
           "(f.user.id = :friendId AND f.friend.id = :userId)")
    Optional<Friendship> findFriendshipBetween(@Param("userId") Long userId, @Param("friendId") Long friendId);
    
    // Get all friendships for a user with specific status
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.user.id = :userId OR f.friend.id = :userId) AND f.status = :status")
    List<Friendship> findAllByUserIdAndStatus(@Param("userId") Long userId, @Param("status") FriendshipStatus status);
    
    // Count friendships with specific status
    @Query("SELECT COUNT(f) FROM Friendship f WHERE " +
           "(f.user.id = :userId OR f.friend.id = :userId) AND f.status = :status")
    Long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") FriendshipStatus status);
    
    // Get friendships where user is the friend (incoming requests)
    List<Friendship> findByFriendIdAndStatus(Long friendId, FriendshipStatus status);
    
    // Get friendships where user is the sender (outgoing requests)
    List<Friendship> findByUserIdAndStatus(Long userId, FriendshipStatus status);
    
    // Check if friendship exists with any status
    @Query("SELECT COUNT(f) > 0 FROM Friendship f WHERE " +
           "((f.user.id = :userId AND f.friend.id = :friendId) OR " +
           "(f.user.id = :friendId AND f.friend.id = :userId))")
    boolean existsFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);
    
    // Get mutual friends count (simplified approach)
    @Query("SELECT COUNT(f1) FROM Friendship f1 " +
           "WHERE f1.status = :status AND " +
           "EXISTS (SELECT f2 FROM Friendship f2 WHERE f2.status = :status AND " +
           "((f1.user.id = :userId1 AND f2.user.id = :userId2) OR " +
           "(f1.user.id = :userId1 AND f2.friend.id = :userId2) OR " +
           "(f1.friend.id = :userId1 AND f2.user.id = :userId2) OR " +
           "(f1.friend.id = :userId1 AND f2.friend.id = :userId2)) AND " +
           "((CASE WHEN f1.user.id = :userId1 THEN f1.friend.id ELSE f1.user.id END) = " +
           "(CASE WHEN f2.user.id = :userId2 THEN f2.friend.id ELSE f2.user.id END)))")
    Long countMutualFriends(@Param("userId1") Long userId1, @Param("userId2") Long userId2, @Param("status") FriendshipStatus status);
}

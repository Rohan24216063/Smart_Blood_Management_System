package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Connection;
import com.LifeSaverBD.BMS.entity.ConnectionStatus;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    // Find all connections for a specific entity (User/Hospital/Organization)
    @Query("SELECT c FROM Connection c WHERE "
            + "((c.requesterId = :entityId AND c.requesterType = :entityType) OR "
            + "(c.receiverId = :entityId AND c.receiverType = :entityType)) AND "
            + "c.status = :status")
    List<Connection> findAllConnectionsByEntityAndStatus(
            @Param("entityId") Long entityId,
            @Param("entityType") String entityType,
            @Param("status") ConnectionStatus status
    );

    // Find connections by receiver type (e.g., all USER connections for a hospital)
    @Query("SELECT c FROM Connection c WHERE "
            + "((c.requesterId = :entityId AND c.requesterType = :entityType AND c.receiverType = :targetType) OR "
            + "(c.receiverId = :entityId AND c.receiverType = :entityType AND c.requesterType = :targetType)) AND "
            + "c.status = :status")
    List<Connection> findConnectionsByTypeAndStatus(
            @Param("entityId") Long entityId,
            @Param("entityType") String entityType,
            @Param("targetType") String targetType,
            @Param("status") ConnectionStatus status
    );

    // Count connections by type
    @Query("SELECT COUNT(c) FROM Connection c WHERE "
            + "((c.requesterId = :entityId AND c.requesterType = :entityType AND c.receiverType = :targetType) OR "
            + "(c.receiverId = :entityId AND c.receiverType = :entityType AND c.requesterType = :targetType)) AND "
            + "c.status = :status")
    Long countConnectionsByTypeAndStatus(
            @Param("entityId") Long entityId,
            @Param("entityType") String entityType,
            @Param("targetType") String targetType,
            @Param("status") ConnectionStatus status
    );

    // Check if connection exists between two entities
    @Query("SELECT c FROM Connection c WHERE "
            + "((c.requesterId = :entityId1 AND c.requesterType = :entityType1 AND c.receiverId = :entityId2 AND c.receiverType = :entityType2) OR "
            + "(c.requesterId = :entityId2 AND c.requesterType = :entityType2 AND c.receiverId = :entityId1 AND c.receiverType = :entityType1))")
    Optional<Connection> findConnectionBetweenEntities(
            @Param("entityId1") Long entityId1,
            @Param("entityType1") String entityType1,
            @Param("entityId2") Long entityId2,
            @Param("entityType2") String entityType2
    );
}

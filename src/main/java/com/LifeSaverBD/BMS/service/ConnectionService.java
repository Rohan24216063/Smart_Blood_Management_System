package com.LifeSaverBD.BMS.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.LifeSaverBD.BMS.entity.Connection;
import com.LifeSaverBD.BMS.entity.ConnectionStatus;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.ConnectionRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class ConnectionService {

    @Autowired
    private ConnectionRepository connectionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    /**
     * Get all accepted connections for an entity
     */
    public List<Connection> getAllConnections(Long entityId, String entityType) {
        return connectionRepository.findAllConnectionsByEntityAndStatus(
                entityId, entityType, ConnectionStatus.ACCEPTED
        );
    }

    /**
     * Get connections filtered by type
     */
    public List<Connection> getConnectionsByType(Long entityId, String entityType, String targetType) {
        return connectionRepository.findConnectionsByTypeAndStatus(
                entityId, entityType, targetType, ConnectionStatus.ACCEPTED
        );
    }

    /**
     * Count connections by type
     */
    public Long countConnectionsByType(Long entityId, String entityType, String targetType) {
        return connectionRepository.countConnectionsByTypeAndStatus(
                entityId, entityType, targetType, ConnectionStatus.ACCEPTED
        );
    }

    /**
     * Get all users that are NOT connected with the given entity
     */
    public List<User> getSuggestedUsers(Long entityId, String entityType) {
        List<User> allUsers = userRepository.findAll();
        List<Connection> connections = getAllConnections(entityId, entityType);

        // Get IDs of already connected users
        Set<Long> connectedUserIds = connections.stream()
                .filter(c -> "USER".equals(c.getRequesterType()) || "USER".equals(c.getReceiverType()))
                .map(c -> "USER".equals(c.getRequesterType()) ? c.getRequesterId() : c.getReceiverId())
                .collect(Collectors.toSet());

        // Filter out connected users and the entity itself (if it's a user)
        return allUsers.stream()
                .filter(user -> !connectedUserIds.contains(user.getId()))
                .filter(user -> !(entityType.equals("USER") && user.getId().equals(entityId)))
                .collect(Collectors.toList());
    }

    /**
     * Get all hospitals that are NOT connected with the given entity
     */
    public List<Hospital> getSuggestedHospitals(Long entityId, String entityType) {
        List<Hospital> allHospitals = hospitalRepository.findAll();
        List<Connection> connections = getAllConnections(entityId, entityType);

        // Get IDs of already connected hospitals
        Set<Long> connectedHospitalIds = connections.stream()
                .filter(c -> "HOSPITAL".equals(c.getRequesterType()) || "HOSPITAL".equals(c.getReceiverType()))
                .map(c -> "HOSPITAL".equals(c.getRequesterType()) ? c.getRequesterId() : c.getReceiverId())
                .collect(Collectors.toSet());

        // Filter out connected hospitals and the entity itself (if it's a hospital)
        return allHospitals.stream()
                .filter(hospital -> !connectedHospitalIds.contains(hospital.getId()))
                .filter(hospital -> !(entityType.equals("HOSPITAL") && hospital.getId().equals(entityId)))
                .collect(Collectors.toList());
    }

    /**
     * Get all organizations that are NOT connected with the given entity
     */
    public List<Organization> getSuggestedOrganizations(Long entityId, String entityType) {
        List<Organization> allOrganizations = organizationRepository.findAll();
        List<Connection> connections = getAllConnections(entityId, entityType);

        // Get IDs of already connected organizations
        Set<Long> connectedOrgIds = connections.stream()
                .filter(c -> "ORGANIZATION".equals(c.getRequesterType()) || "ORGANIZATION".equals(c.getReceiverType()))
                .map(c -> "ORGANIZATION".equals(c.getRequesterType()) ? c.getRequesterId() : c.getReceiverId())
                .collect(Collectors.toSet());

        // Filter out connected organizations and the entity itself (if it's an organization)
        return allOrganizations.stream()
                .filter(org -> !connectedOrgIds.contains(org.getId()))
                .filter(org -> !(entityType.equals("ORGANIZATION") && org.getId().equals(entityId)))
                .collect(Collectors.toList());
    }

    /**
     * Get connected entities with details
     */
    public Map<String, Object> getConnectionDetails(Connection connection, Long currentEntityId, String currentEntityType) {
        Map<String, Object> details = new HashMap<>();

        // Determine if current entity is requester or receiver
        boolean isRequester = connection.getRequesterId().equals(currentEntityId)
                && connection.getRequesterType().equals(currentEntityType);

        Long connectedEntityId = isRequester ? connection.getReceiverId() : connection.getRequesterId();
        String connectedEntityType = isRequester ? connection.getReceiverType() : connection.getRequesterType();

        details.put("id", connectedEntityId);
        details.put("type", connectedEntityType);
        details.put("connectionId", connection.getId());
        details.put("status", connection.getStatus());
        details.put("connectedAt", connection.getCreatedAt());

        // Fetch entity details based on type
        switch (connectedEntityType) {
            case "USER":
                userRepository.findById(connectedEntityId).ifPresent(user -> {
                    details.put("name", user.getName());
                    details.put("email", user.getEmail());
                    details.put("location", user.getAddress());
                    details.put("bloodGroup", user.getBloodGroup());
                    details.put("profileImage", user.getProfilePhotoUrl());
                });
                break;
            case "HOSPITAL":
                hospitalRepository.findById(connectedEntityId).ifPresent(hospital -> {
                    details.put("name", hospital.getHospitalName());
                    details.put("email", hospital.getEmail());
                    details.put("location", hospital.getLocation());
                    details.put("phone", hospital.getPhoneNumber());
                    details.put("profileImage", null); // Hospital doesn't have profile image field
                });
                break;
            case "ORGANIZATION":
                organizationRepository.findById(connectedEntityId).ifPresent(org -> {
                    details.put("name", org.getOrganizationName());
                    details.put("email", org.getOrganizationEmail());
                    details.put("location", org.getDistrict());
                    details.put("phone", org.getOrganizationPhone());
                    details.put("profileImage", org.getOrganizationLogoPath());
                });
                break;
        }

        return details;
    }

    /**
     * Send connection request
     */
    public Connection sendConnectionRequest(Long requesterId, String requesterType,
            Long receiverId, String receiverType) {
        // Check if connection already exists
        Optional<Connection> existing = connectionRepository.findConnectionBetweenEntities(
                requesterId, requesterType, receiverId, receiverType
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        Connection connection = new Connection();
        connection.setRequesterId(requesterId);
        connection.setRequesterType(requesterType);
        connection.setReceiverId(receiverId);
        connection.setReceiverType(receiverType);
        connection.setStatus(ConnectionStatus.ACCEPTED);  // Auto-accept connection instantly

        return connectionRepository.save(connection);
    }

    /**
     * Accept connection request
     */
    public Connection acceptConnection(Long connectionId) {
        Optional<Connection> connectionOpt = connectionRepository.findById(connectionId);
        if (connectionOpt.isPresent()) {
            Connection connection = connectionOpt.get();
            connection.setStatus(ConnectionStatus.ACCEPTED);
            return connectionRepository.save(connection);
        }
        return null;
    }

    /**
     * Remove connection
     */
    public void removeConnection(Long connectionId) {
        connectionRepository.deleteById(connectionId);
    }
}

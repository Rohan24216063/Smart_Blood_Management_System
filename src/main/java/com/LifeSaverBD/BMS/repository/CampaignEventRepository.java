package com.LifeSaverBD.BMS.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.CampaignEvent;

@Repository
public interface CampaignEventRepository extends JpaRepository<CampaignEvent, Long> {
    
    // Find all events ordered by start date (upcoming first)
    @Query("SELECT e FROM CampaignEvent e WHERE e.startDateTime >= :now ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findUpcomingEvents(@Param("now") LocalDateTime now);
    
    // Find all events (both past and upcoming)
    @Query("SELECT e FROM CampaignEvent e ORDER BY e.startDateTime DESC")
    List<CampaignEvent> findAllEventsOrderedByDate();
    
    // Find events by status
    @Query("SELECT e FROM CampaignEvent e WHERE e.status = :status ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByStatus(@Param("status") String status);
    
    // Find events by event type
    @Query("SELECT e FROM CampaignEvent e WHERE e.eventType = :eventType ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByEventType(@Param("eventType") String eventType);
    
    // Find events by district
    @Query("SELECT e FROM CampaignEvent e WHERE LOWER(e.district) = LOWER(:district) ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByDistrict(@Param("district") String district);
    
    // Find events by city
    @Query("SELECT e FROM CampaignEvent e WHERE LOWER(e.city) = LOWER(:city) ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByCity(@Param("city") String city);
    
    // Find events by organizer
    @Query("SELECT e FROM CampaignEvent e WHERE LOWER(e.organizerName) LIKE LOWER(CONCAT('%', :organizer, '%')) ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByOrganizer(@Param("organizer") String organizer);
    
    // Find featured events
    @Query("SELECT e FROM CampaignEvent e WHERE e.isFeatured = true AND e.startDateTime >= :now ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findFeaturedEvents(@Param("now") LocalDateTime now);
    
    // Find events within date range
    @Query("SELECT e FROM CampaignEvent e WHERE e.startDateTime BETWEEN :startDate AND :endDate ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findEventsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Find events for calendar view (by month)
    @Query("SELECT e FROM CampaignEvent e WHERE YEAR(e.startDateTime) = :year AND MONTH(e.startDateTime) = :month ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findEventsByMonth(@Param("year") int year, @Param("month") int month);
    
    // Search events by keyword (title or description)
    @Query("SELECT e FROM CampaignEvent e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.startDateTime ASC")
    List<CampaignEvent> searchEvents(@Param("keyword") String keyword);
    
    // Find ongoing events (current time between start and end)
    @Query("SELECT e FROM CampaignEvent e WHERE :now BETWEEN e.startDateTime AND e.endDateTime ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findOngoingEvents(@Param("now") LocalDateTime now);
    
    // Count events by status
    @Query("SELECT COUNT(e) FROM CampaignEvent e WHERE e.status = :status")
    Long countByStatus(@Param("status") String status);
    
    // Count upcoming events
    @Query("SELECT COUNT(e) FROM CampaignEvent e WHERE e.startDateTime >= :now")
    Long countUpcomingEvents(@Param("now") LocalDateTime now);
    
    // Find events by organizer type
    @Query("SELECT e FROM CampaignEvent e WHERE e.organizerType = :organizerType ORDER BY e.startDateTime ASC")
    List<CampaignEvent> findByOrganizerType(@Param("organizerType") String organizerType);
}

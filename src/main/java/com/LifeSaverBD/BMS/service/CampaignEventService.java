package com.LifeSaverBD.BMS.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.CampaignEvent;
import com.LifeSaverBD.BMS.repository.CampaignEventRepository;

@Service
public class CampaignEventService {
    
    @Autowired
    private CampaignEventRepository campaignEventRepository;
    
    // Event type constants
    public static final String TYPE_BLOOD_DONATION = "BLOOD_DONATION";
    public static final String TYPE_AWARENESS = "AWARENESS";
    public static final String TYPE_HEALTH_CAMP = "HEALTH_CAMP";
    public static final String TYPE_ORIENTATION = "ORIENTATION";
    
    // Status constants
    public static final String STATUS_UPCOMING = "UPCOMING";
    public static final String STATUS_ONGOING = "ONGOING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    
    /**
     * Get all upcoming events
     */
    public List<Map<String, Object>> getUpcomingEvents() {
        List<CampaignEvent> events = campaignEventRepository.findUpcomingEvents(LocalDateTime.now());
        return formatEvents(events);
    }
    
    /**
     * Get all events (timeline view)
     */
    public List<Map<String, Object>> getAllEvents() {
        List<CampaignEvent> events = campaignEventRepository.findAllEventsOrderedByDate();
        return formatEvents(events);
    }
    
    /**
     * Get events by filter
     */
    public List<Map<String, Object>> getEventsByFilter(String filterType, String filterValue) {
        List<CampaignEvent> events;
        
        switch (filterType.toUpperCase()) {
            case "TYPE":
                events = campaignEventRepository.findByEventType(filterValue);
                break;
            case "DISTRICT":
                events = campaignEventRepository.findByDistrict(filterValue);
                break;
            case "CITY":
                events = campaignEventRepository.findByCity(filterValue);
                break;
            case "ORGANIZER":
                events = campaignEventRepository.findByOrganizer(filterValue);
                break;
            case "STATUS":
                events = campaignEventRepository.findByStatus(filterValue);
                break;
            default:
                events = campaignEventRepository.findUpcomingEvents(LocalDateTime.now());
        }
        
        return formatEvents(events);
    }
    
    /**
     * Get featured events
     */
    public List<Map<String, Object>> getFeaturedEvents() {
        List<CampaignEvent> events = campaignEventRepository.findFeaturedEvents(LocalDateTime.now());
        return formatEvents(events);
    }
    
    /**
     * Get events for calendar view (by month)
     */
    public List<Map<String, Object>> getEventsByMonth(int year, int month) {
        List<CampaignEvent> events = campaignEventRepository.findEventsByMonth(year, month);
        return formatEvents(events);
    }
    
    /**
     * Get ongoing events
     */
    public List<Map<String, Object>> getOngoingEvents() {
        List<CampaignEvent> events = campaignEventRepository.findOngoingEvents(LocalDateTime.now());
        return formatEvents(events);
    }
    
    /**
     * Search events by keyword
     */
    public List<Map<String, Object>> searchEvents(String keyword) {
        List<CampaignEvent> events = campaignEventRepository.searchEvents(keyword);
        return formatEvents(events);
    }
    
    /**
     * Get event by ID and increment view count
     */
    @Transactional
    public Map<String, Object> getEventById(Long id) {
        Optional<CampaignEvent> eventOpt = campaignEventRepository.findById(id);
        
        if (eventOpt.isPresent()) {
            CampaignEvent event = eventOpt.get();
            event.incrementViews();
            campaignEventRepository.save(event);
            
            return formatEvent(event);
        }
        
        return null;
    }
    
    /**
     * Get event statistics
     */
    public Map<String, Object> getEventStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalEvents", campaignEventRepository.count());
        stats.put("upcomingEvents", campaignEventRepository.countUpcomingEvents(LocalDateTime.now()));
        stats.put("ongoingEvents", campaignEventRepository.findOngoingEvents(LocalDateTime.now()).size());
        stats.put("completedEvents", campaignEventRepository.countByStatus(STATUS_COMPLETED));
        
        return stats;
    }
    
    /**
     * Create new event
     */
    @Transactional
    public CampaignEvent createEvent(CampaignEvent event) {
        return campaignEventRepository.save(event);
    }
    
    /**
     * Update event status automatically (scheduled task can call this)
     */
    @Transactional
    public void updateEventStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<CampaignEvent> allEvents = campaignEventRepository.findAll();
        
        for (CampaignEvent event : allEvents) {
            if (event.getEndDateTime() != null && event.getEndDateTime().isBefore(now)) {
                event.setStatus(STATUS_COMPLETED);
            } else if (event.getStartDateTime() != null && 
                       event.getStartDateTime().isBefore(now) && 
                       event.getEndDateTime() != null && 
                       event.getEndDateTime().isAfter(now)) {
                event.setStatus(STATUS_ONGOING);
            } else if (event.getStartDateTime() != null && event.getStartDateTime().isAfter(now)) {
                event.setStatus(STATUS_UPCOMING);
            }
            
            campaignEventRepository.save(event);
        }
    }
    
    /**
     * Format events for display
     */
    private List<Map<String, Object>> formatEvents(List<CampaignEvent> events) {
        List<Map<String, Object>> formattedList = new ArrayList<>();
        
        for (CampaignEvent event : events) {
            formattedList.add(formatEvent(event));
        }
        
        return formattedList;
    }
    
    /**
     * Format single event
     */
    private Map<String, Object> formatEvent(CampaignEvent event) {
        Map<String, Object> map = new HashMap<>();
        
        map.put("id", event.getId());
        map.put("title", event.getTitle());
        map.put("description", event.getDescription());
        map.put("eventType", event.getEventType());
        map.put("eventTypeName", getEventTypeName(event.getEventType()));
        map.put("organizerName", event.getOrganizerName());
        map.put("organizerType", event.getOrganizerType());
        map.put("location", event.getLocation());
        map.put("district", event.getDistrict());
        map.put("city", event.getCity());
        map.put("venue", event.getVenue());
        map.put("contactPerson", event.getContactPerson());
        map.put("contactPhone", event.getContactPhone());
        map.put("contactEmail", event.getContactEmail());
        map.put("expectedDonors", event.getExpectedDonors());
        map.put("posterImageUrl", event.getPosterImageUrl());
        map.put("status", event.getStatus());
        map.put("statusBadge", getStatusBadge(event.getStatus()));
        map.put("isFeatured", event.getIsFeatured());
        map.put("viewsCount", event.getViewsCount());
        
        // Format dates
        if (event.getStartDateTime() != null) {
            map.put("startDateTime", event.getStartDateTime());
            map.put("startDate", formatDate(event.getStartDateTime()));
            map.put("startTime", formatTime(event.getStartDateTime()));
            map.put("dayOfWeek", event.getStartDateTime().getDayOfWeek().toString());
            map.put("timeUntilEvent", getTimeUntilEvent(event.getStartDateTime()));
        }
        
        if (event.getEndDateTime() != null) {
            map.put("endDateTime", event.getEndDateTime());
            map.put("endDate", formatDate(event.getEndDateTime()));
            map.put("endTime", formatTime(event.getEndDateTime()));
            map.put("duration", getDuration(event.getStartDateTime(), event.getEndDateTime()));
        }
        
        // Map coordinates
        if (event.getLatitude() != null && event.getLongitude() != null) {
            map.put("hasLocation", true);
            map.put("latitude", event.getLatitude());
            map.put("longitude", event.getLongitude());
            map.put("mapUrl", getGoogleMapsUrl(event.getLatitude(), event.getLongitude()));
        } else {
            map.put("hasLocation", false);
        }
        
        return map;
    }
    
    /**
     * Get event type display name
     */
    private String getEventTypeName(String type) {
        if (type == null) return "Event";
        
        switch (type) {
            case TYPE_BLOOD_DONATION: return "Blood Donation Camp";
            case TYPE_AWARENESS: return "Awareness Campaign";
            case TYPE_HEALTH_CAMP: return "Health Camp";
            case TYPE_ORIENTATION: return "Orientation Program";
            default: return "Event";
        }
    }
    
    /**
     * Get status badge color
     */
    private String getStatusBadge(String status) {
        if (status == null) return "gray";
        
        switch (status) {
            case STATUS_UPCOMING: return "blue";
            case STATUS_ONGOING: return "green";
            case STATUS_COMPLETED: return "gray";
            case STATUS_CANCELLED: return "red";
            default: return "gray";
        }
    }
    
    /**
     * Format date
     */
    private String formatDate(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        return dateTime.format(formatter);
    }
    
    /**
     * Format time
     */
    private String formatTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
        return dateTime.format(formatter);
    }
    
    /**
     * Get duration between start and end
     */
    private String getDuration(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return "";
        
        Duration duration = Duration.between(start, end);
        long hours = duration.toHours();
        
        if (hours < 24) {
            return hours + " hours";
        } else {
            long days = duration.toDays();
            return days + " day" + (days > 1 ? "s" : "");
        }
    }
    
    /**
     * Get time until event
     */
    private String getTimeUntilEvent(LocalDateTime eventTime) {
        LocalDateTime now = LocalDateTime.now();
        
        if (eventTime.isBefore(now)) {
            return "Started";
        }
        
        Duration duration = Duration.between(now, eventTime);
        long days = duration.toDays();
        long hours = duration.toHours();
        
        if (days > 0) {
            return "In " + days + " day" + (days > 1 ? "s" : "");
        } else if (hours > 0) {
            return "In " + hours + " hour" + (hours > 1 ? "s" : "");
        } else {
            return "Starting soon";
        }
    }
    
    /**
     * Get Google Maps URL
     */
    private String getGoogleMapsUrl(Double lat, Double lng) {
        return "https://www.google.com/maps?q=" + lat + "," + lng;
    }
}

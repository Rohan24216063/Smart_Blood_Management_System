package com.LifeSaverBD.BMS.service;

import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FindBloodService {

    @Autowired
    private DonorRepository donorRepository;

    /**
     * AI-powered donor search with smart ranking
     */
    public List<Map<String, Object>> findDonors(
            String bloodGroup,
            Double userLatitude,
            Double userLongitude,
            Integer maxDistance, // in km
            String availability,
            Boolean excludeRecentDonors,
            Boolean aiSuggestionMode,
            Boolean isUrgent
    ) {
        // Get all active donors
        List<Donor> allDonors = donorRepository.findByIsActiveTrue();

        // Filter by blood group
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            allDonors = allDonors.stream()
                    .filter(d -> bloodGroup.equals(d.getBloodGroup()))
                    .collect(Collectors.toList());
        }

        // Filter by availability
        if (availability != null) {
            allDonors = filterByAvailability(allDonors, availability);
        }

        // Exclude recent donors (donated within last 3 months)
        if (excludeRecentDonors != null && excludeRecentDonors) {
            allDonors = allDonors.stream()
                    .filter(d -> {
                        if (d.getLastDonationDate() == null) return true;
                        long daysSinceLastDonation = ChronoUnit.DAYS.between(
                                d.getLastDonationDate(), LocalDate.now());
                        return daysSinceLastDonation >= 90; // 3 months
                    })
                    .collect(Collectors.toList());
        }

        // Calculate AI scores and convert to response format
        List<Map<String, Object>> rankedDonors = allDonors.stream()
                .map(donor -> {
                    Map<String, Object> donorData = new HashMap<>();
                    donorData.put("id", donor.getId());
                    donorData.put("name", donor.getFullName());
                    donorData.put("bloodGroup", donor.getBloodGroup());
                    donorData.put("location", donor.getLocation());
                    donorData.put("district", donor.getDistrict());
                    donorData.put("phone", donor.getPhone());
                    donorData.put("photoUrl", donor.getPhotoUrl());
                    donorData.put("verified", donor.isVerified());
                    donorData.put("donationCount", donor.getDonationCount());
                    donorData.put("lastDonationDate", donor.getLastDonationDate());
                    donorData.put("availabilityStatus", donor.getAvailabilityStatus());
                    donorData.put("responseRate", donor.getResponseRate());
                    donorData.put("reliabilityScore", donor.getReliabilityScore());

                    // Calculate distance if location provided
                    double distance = 0;
                    if (userLatitude != null && userLongitude != null
                            && donor.getLatitude() != null && donor.getLongitude() != null) {
                        distance = calculateDistance(
                                userLatitude, userLongitude,
                                donor.getLatitude(), donor.getLongitude()
                        );
                        donorData.put("distance", Math.round(distance * 10.0) / 10.0); // Round to 1 decimal
                    } else {
                        donorData.put("distance", null);
                    }

                    // Filter by max distance
                    if (maxDistance != null && distance > maxDistance && distance > 0) {
                        return null; // Exclude this donor
                    }

                    // Calculate AI matching score
                    if (aiSuggestionMode != null && aiSuggestionMode) {
                        int aiScore = calculateAIScore(donor, distance, isUrgent);
                        donorData.put("aiScore", aiScore);
                        donorData.put("matchRank", getMatchRank(aiScore));
                    }

                    return donorData;
                })
                .filter(Objects::nonNull) // Remove filtered out donors
                .collect(Collectors.toList());

        // Sort by AI score if enabled, otherwise by distance
        if (aiSuggestionMode != null && aiSuggestionMode) {
            rankedDonors.sort((a, b) ->
                    Integer.compare((Integer) b.get("aiScore"), (Integer) a.get("aiScore"))
            );
        } else {
            rankedDonors.sort((a, b) -> {
                Double distA = (Double) a.get("distance");
                Double distB = (Double) b.get("distance");
                if (distA == null && distB == null) return 0;
                if (distA == null) return 1;
                if (distB == null) return -1;
                return Double.compare(distA, distB);
            });
        }

        return rankedDonors;
    }

    /**
     * Calculate AI matching score based on multiple factors
     */
    private int calculateAIScore(Donor donor, double distance, Boolean isUrgent) {
        int score = 0;

        // 1. Location proximity (40 points max)
        if (distance > 0) {
            if (distance < 1) score += 40;
            else if (distance < 3) score += 35;
            else if (distance < 5) score += 30;
            else if (distance < 10) score += 20;
            else if (distance < 20) score += 10;
            else score += 5;
        } else {
            score += 20; // Default score if no location
        }

        // 2. Response rate (25 points max)
        int responseRate = donor.getResponseRate() != null ? donor.getResponseRate() : 100;
        score += (responseRate * 25) / 100;

        // 3. Reliability score (20 points max)
        int reliabilityScore = donor.getReliabilityScore() != null ? donor.getReliabilityScore() : 100;
        score += (reliabilityScore * 20) / 100;

        // 4. Donation history (10 points max)
        int donationCount = donor.getDonationCount() != null ? donor.getDonationCount() : 0;
        if (donationCount > 10) score += 10;
        else if (donationCount > 5) score += 8;
        else if (donationCount > 2) score += 5;
        else score += 2;

        // 5. Verified status (5 points)
        if (donor.isVerified()) score += 5;

        // Bonus for urgent requests
        if (isUrgent != null && isUrgent) {
            // Prioritize nearby donors even more
            if (distance > 0 && distance < 5) {
                score += 10;
            }
        }

        return Math.min(score, 100); // Cap at 100
    }

    /**
     * Get match rank label based on AI score
     */
    private String getMatchRank(int score) {
        if (score >= 90) return "Perfect Match";
        if (score >= 75) return "Excellent Match";
        if (score >= 60) return "Good Match";
        if (score >= 45) return "Fair Match";
        return "Possible Match";
    }

    /**
     * Filter donors by availability
     */
    private List<Donor> filterByAvailability(List<Donor> donors, String availability) {
        return donors.stream()
                .filter(d -> {
                    String status = d.getAvailabilityStatus();
                    if (status == null) return true;

                    switch (availability) {
                        case "currently_available":
                            return "available".equalsIgnoreCase(status);
                        case "within_24h":
                            return "available".equalsIgnoreCase(status) ||
                                   (d.getAvailableFromDate() != null &&
                                    ChronoUnit.DAYS.between(LocalDate.now(), d.getAvailableFromDate()) <= 1);
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Calculate distance between two coordinates using Haversine formula
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371; // Radius in kilometers

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * Get donor details by ID
     */
    public Map<String, Object> getDonorDetails(Long donorId) {
        Optional<Donor> donorOpt = donorRepository.findById(donorId);
        if (donorOpt.isEmpty()) {
            return null;
        }

        Donor donor = donorOpt.get();
        Map<String, Object> details = new HashMap<>();

        details.put("id", donor.getId());
        details.put("name", donor.getFullName());
        details.put("bloodGroup", donor.getBloodGroup());
        details.put("location", donor.getLocation());
        details.put("district", donor.getDistrict());
        details.put("thana", donor.getThana());
        details.put("address", donor.getAddress());
        details.put("phone", donor.getPhone());
        details.put("email", donor.getEmail());
        details.put("photoUrl", donor.getPhotoUrl());
        details.put("verified", donor.isVerified());
        details.put("donationCount", donor.getDonationCount());
        details.put("lastDonationDate", donor.getLastDonationDate());
        details.put("availabilityStatus", donor.getAvailabilityStatus());
        details.put("availableFromDate", donor.getAvailableFromDate());
        details.put("responseRate", donor.getResponseRate());
        details.put("reliabilityScore", donor.getReliabilityScore());
        details.put("latitude", donor.getLatitude());
        details.put("longitude", donor.getLongitude());

        // Calculate donation history summary
        Map<String, Object> history = new HashMap<>();
        history.put("totalDonations", donor.getDonationCount());
        history.put("livesSaved", donor.getDonationCount() * 3); // Assumption: 1 donation = 3 lives
        details.put("donationHistory", history);

        return details;
    }

    /**
     * Get statistics for search results
     */
    public Map<String, Object> getSearchStats(String bloodGroup) {
        Map<String, Object> stats = new HashMap<>();

        List<Donor> donors = donorRepository.findByBloodGroupAndIsActiveTrue(bloodGroup);
        long availableCount = donors.stream()
                .filter(d -> "available".equalsIgnoreCase(d.getAvailabilityStatus()))
                .count();

        stats.put("totalDonors", donors.size());
        stats.put("availableDonors", availableCount);
        stats.put("bloodGroup", bloodGroup);

        return stats;
    }
}

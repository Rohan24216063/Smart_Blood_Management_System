package com.LifeSaverBD.BMS.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.repository.DonationRepository;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class LeaderboardService {

    @Autowired
    private DonorRepository donorRepository;
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private UserRepository userRepository;

    /**
     * Get leaderboard data with filters
     */
    public Map<String, Object> getLeaderboard(String city, String bloodGroup, String timeRange, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        
        // Get all active donors
        List<Donor> allDonors = donorRepository.findByIsActiveTrue();
        
        // Apply filters
        List<Map<String, Object>> rankedDonors = allDonors.stream()
            .filter(d -> city == null || city.isEmpty() || city.equalsIgnoreCase(d.getDistrict()))
            .filter(d -> bloodGroup == null || bloodGroup.isEmpty() || bloodGroup.equalsIgnoreCase(d.getBloodGroup()))
            .map(donor -> {
                Map<String, Object> donorData = new HashMap<>();
                donorData.put("id", donor.getId());
                donorData.put("name", donor.getName());
                donorData.put("bloodGroup", donor.getBloodGroup());
                donorData.put("city", donor.getDistrict() != null ? donor.getDistrict() : donor.getLocation());
                donorData.put("totalDonations", donor.getDonationCount());
                
                // Calculate points
                int points = calculatePoints(donor, timeRange);
                donorData.put("points", points);
                
                // Assign badge
                String badge = assignBadge(donor.getDonationCount(), donor.isVerified());
                donorData.put("badge", badge);
                donorData.put("badgeIcon", getBadgeIcon(badge));
                
                // Get response rate
                donorData.put("responseRate", donor.getResponseRate() != null ? donor.getResponseRate() : 100);
                
                return donorData;
            })
            .sorted((a, b) -> Integer.compare((Integer) b.get("points"), (Integer) a.get("points")))
            .collect(Collectors.toList());
        
        // Add rank to each donor
        for (int i = 0; i < rankedDonors.size(); i++) {
            rankedDonors.get(i).put("rank", i + 1);
            rankedDonors.get(i).put("rankIcon", getRankIcon(i + 1));
        }
        
        // Get current user position
        Map<String, Object> userPosition = null;
        if (currentUserId != null) {
            userPosition = findUserPosition(rankedDonors, currentUserId);
        }
        
        result.put("topDonors", rankedDonors.stream().limit(50).collect(Collectors.toList()));
        result.put("totalDonors", rankedDonors.size());
        result.put("userPosition", userPosition);
        result.put("filters", Map.of(
            "city", city != null ? city : "All",
            "bloodGroup", bloodGroup != null ? bloodGroup : "All",
            "timeRange", timeRange != null ? timeRange : "all_time"
        ));
        
        return result;
    }

    /**
     * Calculate points based on donations and activities
     */
    private int calculatePoints(Donor donor, String timeRange) {
        int points = 0;
        
        // Base points from donation count
        points += donor.getDonationCount() * 100;
        
        // Verified donor bonus
        if (donor.isVerified()) {
            points += 30;
        }
        
        // Response rate bonus
        if (donor.getResponseRate() != null && donor.getResponseRate() > 90) {
            points += 50;
        }
        
        // Reliability score bonus
        if (donor.getReliabilityScore() != null && donor.getReliabilityScore() > 90) {
            points += 40;
        }
        
        // Active donor bonus (donated in last 90 days)
        if (donor.getLastDonationDate() != null) {
            LocalDate lastDate = donor.getLastDonationDate();
            long daysSince = java.time.temporal.ChronoUnit.DAYS.between(lastDate, LocalDate.now());
            
            if (daysSince <= 90) {
                points += 80; // Recent donor bonus
            }
        }
        
        return points;
    }

    /**
     * Assign badge based on achievements
     */
    private String assignBadge(int donationCount, boolean verified) {
        if (donationCount >= 20) {
            return "Hero of the Month";
        } else if (donationCount >= 10) {
            return "Life Saver";
        } else if (donationCount >= 5) {
            return "Active Donor";
        } else if (verified) {
            return "Verified Donor";
        } else {
            return "New Donor";
        }
    }

    /**
     * Get badge icon
     */
    private String getBadgeIcon(String badge) {
        return switch (badge) {
            case "Hero of the Month" -> "military_tech";
            case "Life Saver" -> "favorite";
            case "Active Donor" -> "bloodtype";
            case "Verified Donor" -> "verified";
            case "Emergency Responder" -> "local_fire_department";
            default -> "emoji_events";
        };
    }

    /**
     * Get rank icon/medal
     */
    private String getRankIcon(int rank) {
        return switch (rank) {
            case 1 -> "🥇";
            case 2 -> "🥈";
            case 3 -> "🥉";
            default -> "";
        };
    }

    /**
     * Find current user's position in leaderboard
     */
    private Map<String, Object> findUserPosition(List<Map<String, Object>> rankedDonors, Long userId) {
        Map<String, Object> position = new HashMap<>();
        
        for (int i = 0; i < rankedDonors.size(); i++) {
            Map<String, Object> donor = rankedDonors.get(i);
            if (donor.get("id").equals(userId)) {
                position.put("rank", i + 1);
                position.put("totalDonors", rankedDonors.size());
                position.put("points", donor.get("points"));
                position.put("badge", donor.get("badge"));
                
                // Calculate distance to top 10
                if (i >= 10) {
                    int pointsToTop10 = (Integer) rankedDonors.get(9).get("points") - (Integer) donor.get("points");
                    position.put("pointsToTop10", Math.max(1, pointsToTop10));
                    
                    // Estimate donations needed (100 points per donation)
                    int donationsNeeded = (int) Math.ceil(pointsToTop10 / 100.0);
                    position.put("donationsToTop10", Math.max(1, donationsNeeded));
                } else {
                    position.put("inTop10", true);
                }
                
                return position;
            }
        }
        
        position.put("notFound", true);
        return position;
    }

    /**
     * Get leaderboard statistics
     */
    public Map<String, Object> getLeaderboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Donor> allDonors = donorRepository.findByIsActiveTrue();
        
        stats.put("totalDonors", allDonors.size());
        stats.put("totalDonations", allDonors.stream()
            .mapToInt(Donor::getDonationCount)
            .sum());
        
        stats.put("verifiedDonors", allDonors.stream()
            .filter(Donor::isVerified)
            .count());
        
        stats.put("activeDonors", allDonors.stream()
            .filter(d -> {
                if (d.getLastDonationDate() == null) return false;
                LocalDate lastDate = d.getLastDonationDate();
                long days = java.time.temporal.ChronoUnit.DAYS.between(lastDate, LocalDate.now());
                return days <= 90;
            })
            .count());
        
        // Top blood group
        Map<String, Long> bloodGroupCounts = allDonors.stream()
            .collect(Collectors.groupingBy(Donor::getBloodGroup, Collectors.counting()));
        
        String topBloodGroup = bloodGroupCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("O+");
        
        stats.put("topBloodGroup", topBloodGroup);
        
        // City distribution
        Map<String, Long> cityDistribution = allDonors.stream()
            .filter(d -> d.getDistrict() != null)
            .collect(Collectors.groupingBy(Donor::getDistrict, Collectors.counting()));
        
        stats.put("cityDistribution", cityDistribution);
        
        return stats;
    }

    /**
     * Get available filter options
     */
    public Map<String, Object> getFilterOptions() {
        Map<String, Object> options = new HashMap<>();
        
        List<Donor> allDonors = donorRepository.findByIsActiveTrue();
        
        // Cities
        Set<String> cities = allDonors.stream()
            .map(Donor::getDistrict)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        options.put("cities", new ArrayList<>(cities));
        
        // Blood groups
        options.put("bloodGroups", Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        
        // Time ranges
        options.put("timeRanges", Arrays.asList(
            Map.of("value", "this_month", "label", "This Month"),
            Map.of("value", "last_6_months", "label", "Last 6 Months"),
            Map.of("value", "all_time", "label", "All Time")
        ));
        
        return options;
    }

    /**
     * Get Hall of Fame (top donors of all time)
     */
    public List<Map<String, Object>> getHallOfFame(int limit) {
        List<Donor> topDonors = donorRepository.findTop10ByIsActiveTrueOrderByDonationCountDesc();
        
        return topDonors.stream()
            .limit(limit)
            .map(donor -> {
                Map<String, Object> data = new HashMap<>();
                data.put("id", donor.getId());
                data.put("name", donor.getName());
                data.put("bloodGroup", donor.getBloodGroup());
                data.put("city", donor.getDistrict() != null ? donor.getDistrict() : donor.getLocation());
                data.put("totalDonations", donor.getDonationCount());
                data.put("livesSaved", donor.getDonationCount() * 3);
                data.put("badge", assignBadge(donor.getDonationCount(), donor.isVerified()));
                data.put("badgeIcon", getBadgeIcon(assignBadge(donor.getDonationCount(), donor.isVerified())));
                data.put("joinYear", donor.getRegisteredAt() != null ? donor.getRegisteredAt().getYear() : 2025);
                return data;
            })
            .collect(Collectors.toList());
    }

    /**
     * Get monthly growth chart data
     */
    public Map<String, Object> getMonthlyGrowth() {
        Map<String, Object> growth = new HashMap<>();
        
        List<String> months = new ArrayList<>();
        List<Integer> donationCounts = new ArrayList<>();
        
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.from(now.minusMonths(i));
            months.add(month.getMonth().toString().substring(0, 3));
            
            // Mock data - can be replaced with actual donation count from database
            donationCounts.add((int) (Math.random() * 50 + 20));
        }
        
        growth.put("months", months);
        growth.put("donations", donationCounts);
        
        return growth;
    }
}

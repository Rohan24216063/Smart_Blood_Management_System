package com.LifeSaverBD.BMS.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.LifeSaverBD.BMS.entity.Donation;
import com.LifeSaverBD.BMS.entity.DonationHistory;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.DonationHistoryRepository;
import com.LifeSaverBD.BMS.repository.DonationRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class DonationService {

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private DonationHistoryRepository donationHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    // Get all donations by user
    public List<Donation> getDonationsByUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return new ArrayList<>();
        }
        return donationRepository.findByDonorOrderByDonationDateDesc(user);
    }

    // Get donation history statistics
    public Map<String, Object> getDonationStatistics(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        Map<String, Object> stats = new HashMap<>();

        if (user == null) {
            stats.put("totalDonations", 0);
            stats.put("livesSaved", 0);
            stats.put("totalHospitals", 0);
            stats.put("nextEligibleDate", null);
            stats.put("currentLevel", "Bronze Donor");
            stats.put("userName", "Unknown User");
            return stats;
        }

        // Get total donations from both sources
        Long oldDonations = donationRepository.countByDonor(user);
        Long newDonations = donationHistoryRepository.countByDonorIdAndDonorType(user.getId(), "SYSTEM_USER");
        Long totalDonations = (oldDonations != null ? oldDonations : 0) + (newDonations != null ? newDonations : 0);
        stats.put("totalDonations", totalDonations);

        // Calculate lives saved (assuming 1 donation can help 3 people on average)
        int livesSaved = totalDonations.intValue() * 3;
        stats.put("livesSaved", livesSaved);

        // Get total unique hospitals
        Long totalHospitals = donationRepository.countDistinctLocationsByDonor(user);
        stats.put("totalHospitals", totalHospitals != null ? totalHospitals : 0);

        // Calculate next eligible date (3 months after last donation)
        List<Donation> recentDonations = donationRepository.findTop1ByDonorOrderByDonationDateDesc(user);
        List<DonationHistory> recentHistory = donationHistoryRepository.findByDonorIdAndDonorTypeOrderByDonationDateDesc(user.getId(), "SYSTEM_USER");

        LocalDateTime lastDonationDate = null;
        if (recentDonations != null && !recentDonations.isEmpty()) {
            lastDonationDate = recentDonations.get(0).getDonationDate();
        }
        if (recentHistory != null && !recentHistory.isEmpty()) {
            LocalDateTime historyDate = recentHistory.get(0).getDonationDate().atStartOfDay();
            if (lastDonationDate == null || historyDate.isAfter(lastDonationDate)) {
                lastDonationDate = historyDate;
            }
        }

        if (lastDonationDate != null) {
            LocalDateTime nextEligible = lastDonationDate.plus(3, ChronoUnit.MONTHS);
            stats.put("nextEligibleDate", nextEligible.toLocalDate().toString());
        } else {
            stats.put("nextEligibleDate", LocalDateTime.now().toLocalDate().toString());
        }

        // Determine current donor level
        String level = "Bronze Donor";
        if (totalDonations >= 16) {
            level = "💎 Diamond Donor";
        } else if (totalDonations >= 8) {
            level = "🥇 Gold Donor";
        } else if (totalDonations >= 4) {
            level = "🥈 Silver Donor";
        } else if (totalDonations >= 1) {
            level = "🥉 Bronze Donor";
        }
        stats.put("currentLevel", level);

        // Add user name
        stats.put("userName", user.getName() != null ? user.getName() : "Unknown User");

        return stats;
    }

    // Get monthly donation data for charts
    public Map<String, Object> getMonthlyDonationData(Long userId, int year) {
        User user = userRepository.findById(userId).orElse(null);
        Map<String, Object> result = new HashMap<>();

        if (user == null) {
            result.put("labels", new String[]{});
            result.put("data", new int[]{});
            return result;
        }

        List<Object[]> monthlyData = donationRepository.getDonationsByMonth(user, year);

        // Initialize arrays for all 12 months
        String[] labels = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        int[] data = new int[12];

        // Fill in actual donation counts
        for (Object[] row : monthlyData) {
            int month = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            if (month >= 1 && month <= 12) {
                data[month - 1] = (int) count;
            }
        }

        result.put("labels", labels);
        result.put("data", data);

        return result;
    }

    // Get location distribution for charts
    public Map<String, Object> getLocationDistribution(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        Map<String, Object> result = new HashMap<>();

        if (user == null) {
            result.put("labels", new String[]{});
            result.put("data", new int[]{});
            return result;
        }

        List<Donation> donations = donationRepository.findByDonorAndStatusOrderByDonationDateDesc(user, "VERIFIED");

        // Count donations per location
        Map<String, Integer> locationCounts = new HashMap<>();
        for (Donation donation : donations) {
            String location = donation.getLocation() != null ? donation.getLocation() : "Unknown";
            locationCounts.put(location, locationCounts.getOrDefault(location, 0) + 1);
        }

        // Convert to arrays for chart
        List<String> labels = new ArrayList<>(locationCounts.keySet());
        List<Integer> data = new ArrayList<>(locationCounts.values());

        result.put("labels", labels.toArray(new String[0]));
        result.put("data", data.toArray(new Integer[0]));

        return result;
    }

    // Get AI-powered smart insights
    public List<Map<String, String>> getSmartInsights(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        List<Map<String, String>> insights = new ArrayList<>();

        if (user == null) {
            return insights;
        }

        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(user);

        if (donations.isEmpty()) {
            Map<String, String> insight = new HashMap<>();
            insight.put("icon", "volunteer_activism");
            insight.put("text", "Start your donation journey today! Your first donation can save up to 3 lives.");
            insight.put("color", "text-red-600");
            insights.add(insight);
            return insights;
        }

        // Insight 1: Donation frequency
        List<Donation> recent = donationRepository.findTop1ByDonorOrderByDonationDateDesc(user);
        if (!recent.isEmpty()) {
            Donation lastDonation = recent.get(0);
            LocalDateTime nextEligible = lastDonation.getDonationDate().plus(3, ChronoUnit.MONTHS);

            Map<String, String> insight = new HashMap<>();
            insight.put("icon", "calendar_today");
            insight.put("text", "You usually donate every 3 months — next eligible date: "
                    + nextEligible.toLocalDate().toString());
            insight.put("color", "text-blue-600");
            insights.add(insight);
        }

        // Insight 2: Most donated location
        List<String> locations = donationRepository.findDistinctLocationsByDonor(user);
        if (!locations.isEmpty() && locations.get(0) != null) {
            Map<String, String> insight = new HashMap<>();
            insight.put("icon", "location_on");
            insight.put("text", "Most of your donations were in " + locations.get(0)
                    + ". Consider exploring donation camps in other areas too!");
            insight.put("color", "text-purple-600");
            insights.add(insight);
        }

        // Insight 3: Impact summary
        Long totalDonations = donationRepository.countByDonor(user);
        int livesSaved = (totalDonations != null ? totalDonations.intValue() : 0) * 3;
        Long hospitalCount = donationRepository.countDistinctLocationsByDonor(user);

        Map<String, String> insight = new HashMap<>();
        insight.put("icon", "auto_graph");
        insight.put("text", "Your donations in 2025 helped save " + livesSaved
                + " people in " + (hospitalCount != null ? hospitalCount : 0) + " different hospitals. Amazing work! 🎉");
        insight.put("color", "text-green-600");
        insights.add(insight);

        return insights;
    }

    // Get donation records formatted for display
    public List<Map<String, Object>> getDonationRecords(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        List<Map<String, Object>> records = new ArrayList<>();

        if (user == null) {
            return records;
        }

        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(user);

        for (Donation donation : donations) {
            Map<String, Object> record = new HashMap<>();
            record.put("donationDate", donation.getDonationDate() != null
                    ? donation.getDonationDate().toLocalDate().toString() : null);
            record.put("hospitalName", donation.getLocation() != null ? donation.getLocation() : "Unknown Hospital");
            record.put("receiverName", donation.getRecipientName() != null
                    ? donation.getRecipientName() : "Anonymous");
            record.put("location", donation.getLocation() != null ? donation.getLocation() : "Unknown");
            record.put("requestId", donation.getBloodRequest() != null
                    ? donation.getBloodRequest().getId() : null);
            record.put("status", donation.getStatus() != null ? donation.getStatus() : "PENDING");
            record.put("verified", "VERIFIED".equals(donation.getStatus()));

            records.add(record);
        }

        return records;
    }
}

package com.LifeSaverBD.BMS.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.LifeSaverBD.BMS.entity.Achievement;
import com.LifeSaverBD.BMS.entity.BloodDonationRequest;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Donation;
import com.LifeSaverBD.BMS.entity.DonationHistory;
import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.entity.Friendship;
import com.LifeSaverBD.BMS.entity.FriendshipStatus;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.AchievementRepository;
import com.LifeSaverBD.BMS.repository.BloodDonationRequestRepository;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.DonationHistoryRepository;
import com.LifeSaverBD.BMS.repository.DonationRepository;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.FriendshipRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class DashboardService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DonationRepository donationRepository;
    @Autowired
    private DonationHistoryRepository donationHistoryRepository;
    @Autowired
    private BloodRequestRepository bloodRequestRepository;
    @Autowired
    private BloodDonationRequestRepository bloodDonationRequestRepository;
    @Autowired
    private AchievementRepository achievementRepository;
    @Autowired
    private FriendshipRepository friendshipRepository;
    @Autowired
    private DonorRepository donorRepository;

    public Map<String, Object> getDashboardData(Long userId) {
        Map<String, Object> dashboard = new HashMap<>();
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return dashboard;
        }

        dashboard.put("donationStats", getDonationStatistics(user));
        dashboard.put("requestStats", getRequestStatistics(user));
        dashboard.put("aiRecommendations", getAIRecommendations(user));
        dashboard.put("quickStats", getQuickStats(user));
        dashboard.put("leaderboardPosition", getLeaderboardPosition(user));
        dashboard.put("recentActivity", getRecentActivity(user));
        dashboard.put("achievements", getAchievements(userId));
        dashboard.put("upcomingEvents", getUpcomingEvents());
        dashboard.put("notificationCount", getNotificationCount(userId));

        return dashboard;
    }

    private Map<String, Object> getDonationStatistics(User user) {
        Map<String, Object> stats = new HashMap<>();
        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(user);

        stats.put("totalDonations", donations.size());
        stats.put("livesSaved", donations.size() * 3);
        stats.put("totalUnits", donations.size());

        if (!donations.isEmpty()) {
            Donation last = donations.get(0);
            stats.put("lastDonationDate", last.getDonationDate());
            LocalDate nextDate = last.getDonationDate().toLocalDate().plusDays(90);
            stats.put("nextEligibleDate", nextDate);
            stats.put("daysUntilEligible", ChronoUnit.DAYS.between(LocalDate.now(), nextDate));
        } else {
            stats.put("lastDonationDate", null);
            stats.put("nextEligibleDate", "Eligible Now");
            stats.put("daysUntilEligible", 0);
        }
        stats.put("monthlyTrend", new int[]{0, 0, 1, 2, 1, 0});
        return stats;
    }

    private Map<String, Object> getRequestStatistics(User user) {
        Map<String, Object> stats = new HashMap<>();
        List<BloodRequest> requests = bloodRequestRepository.findByUserOrderByCreatedAtDesc(user);

        stats.put("totalRequests", requests.size());
        long pending = requests.stream().filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING).count();
        stats.put("pendingRequests", pending);
        long fulfilled = requests.stream().filter(r -> r.getStatus() == BloodRequest.RequestStatus.FULFILLED).count();
        stats.put("fulfilledRequests", fulfilled);
        stats.put("urgentNearby", 3);
        return stats;
    }

    private List<Map<String, Object>> getAIRecommendations(User user) {
        List<Map<String, Object>> recs = new ArrayList<>();
        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(user);

        if (donations.isEmpty()) {
            recs.add(createRec("first", "Start Your Donation Journey",
                    "Register as a donor and save lives today.", "high", "volunteer_activism"));
        } else {
            LocalDate lastDate = donations.get(0).getDonationDate().toLocalDate();
            long days = ChronoUnit.DAYS.between(lastDate, LocalDate.now());
            if (days >= 90) {
                recs.add(createRec("eligible", "You're Eligible to Donate!",
                        "It's been " + days + " days since your last donation.", "high", "bloodtype"));
            }
        }

        List<BloodRequest> urgent = bloodRequestRepository.findByIsUrgentTrueOrderByCreatedAtDesc();
        long urgentCount = urgent.stream().filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING).count();
        if (urgentCount > 0) {
            recs.add(createRec("urgent", urgentCount + " Urgent Blood Requests",
                    "People are waiting for blood donors. Check if you can help!", "critical", "emergency"));
        }

        long friends = friendshipRepository.countByUserIdAndStatus(user.getId(), FriendshipStatus.ACCEPTED);
        if (friends == 0) {
            recs.add(createRec("friends", "Connect with Other Donors",
                    "Find and connect with friends to build your network.", "medium", "group_add"));
        }
        return recs;
    }

    private Map<String, Object> createRec(String id, String title, String desc, String priority, String icon) {
        Map<String, Object> rec = new HashMap<>();
        rec.put("id", id);
        rec.put("title", title);
        rec.put("description", desc);
        rec.put("priority", priority);
        rec.put("icon", icon);
        rec.put("timestamp", LocalDateTime.now());
        return rec;
    }

    private Map<String, Object> getQuickStats(User user) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("friendsCount", friendshipRepository.countByUserIdAndStatus(user.getId(), FriendshipStatus.ACCEPTED));
        stats.put("achievementsCount", achievementRepository.count());
        long active = bloodRequestRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING).count();
        stats.put("activeRequests", active);
        return stats;
    }

    private Map<String, Object> getLeaderboardPosition(User user) {
        Map<String, Object> pos = new HashMap<>();
        long userDonations = donationRepository.countByDonor(user);
        List<Donor> topDonors = donorRepository.findTop10ByIsActiveTrueOrderByDonationCountDesc();

        int rank = 1;
        for (Donor d : topDonors) {
            if (d.getDonationCount() > userDonations) {
                rank++;
            }
        }

        pos.put("rank", rank);
        pos.put("totalDonations", userDonations);
        pos.put("badgeLevel", getBadgeLevel((int) userDonations));
        return pos;
    }

    private String getBadgeLevel(int donations) {
        if (donations >= 20) {
            return "Diamond Donor";
        }
        if (donations >= 10) {
            return "Gold Donor";
        }
        if (donations >= 5) {
            return "Silver Donor";
        }
        if (donations >= 1) {
            return "Bronze Donor";
        }
        return "New Member";
    }

    private List<Map<String, Object>> getRecentActivity(User user) {
        List<Map<String, Object>> activities = new ArrayList<>();

        // Blood Donations (old system)
        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(user);
        for (Donation d : donations.stream().limit(5).toList()) {
            Map<String, Object> act = new HashMap<>();
            act.put("type", "donation");
            act.put("icon", "volunteer_activism");
            act.put("title", "Blood Donation Completed");
            act.put("description", "You donated " + d.getUnitsDonated() + " unit(s) of blood");
            act.put("timestamp", d.getDonationDate());
            act.put("color", "red");
            activities.add(act);
        }

        // Blood Donations (from confirmed workflow)
        List<DonationHistory> donationHistory = donationHistoryRepository.findByDonorIdAndDonorTypeOrderByDonationDateDesc(user.getId(), "SYSTEM_USER");
        for (DonationHistory dh : donationHistory.stream().limit(5).toList()) {
            Map<String, Object> act = new HashMap<>();
            act.put("type", "donation");
            act.put("icon", "volunteer_activism");
            act.put("title", "Blood Donation Completed");
            act.put("description", "You donated " + dh.getUnitsCollected() + " unit(s) for " + dh.getPatientName());
            act.put("timestamp", dh.getDonationDate().atStartOfDay());
            act.put("color", "red");
            activities.add(act);
        }

        // Blood Donation Offers/Responses
        List<BloodDonationRequest> donationOffers = bloodDonationRequestRepository.findByDonorUserIdOrderByCreatedAtDesc(user.getId());
        for (BloodDonationRequest offer : donationOffers.stream().limit(5).toList()) {
            Map<String, Object> act = new HashMap<>();

            if (offer.getStatus() == BloodDonationRequest.DonationOfferStatus.CONFIRMED) {
                act.put("type", "donation_confirmed");
                act.put("icon", "check_circle");
                act.put("title", "Donation Confirmed");
                act.put("description", "Your donation to " + offer.getBloodRequest().getPatientName() + " was confirmed");
                act.put("color", "green");
            } else if (offer.getStatus() == BloodDonationRequest.DonationOfferStatus.ACCEPTED) {
                act.put("type", "donation_accepted");
                act.put("icon", "thumb_up");
                act.put("title", "Offer Accepted");
                act.put("description", "You were selected to donate for " + offer.getBloodRequest().getPatientName());
                act.put("color", "green");
            } else if (offer.getStatus() == BloodDonationRequest.DonationOfferStatus.PENDING) {
                act.put("type", "donation_offer");
                act.put("icon", "favorite");
                act.put("title", "Offered to Donate");
                act.put("description", "You offered to donate blood for " + offer.getBloodRequest().getPatientName());
                act.put("color", "blue");
            } else if (offer.getStatus() == BloodDonationRequest.DonationOfferStatus.REJECTED) {
                act.put("type", "donation_rejected");
                act.put("icon", "cancel");
                act.put("title", "Offer Not Selected");
                act.put("description", "Another donor was selected for this request");
                act.put("color", "gray");
            } else {
                continue; // Skip cancelled
            }

            act.put("timestamp", offer.getCreatedAt());
            activities.add(act);
        }

        // Blood Requests Created
        List<BloodRequest> requests = bloodRequestRepository.findByUserOrderByCreatedAtDesc(user);
        for (BloodRequest r : requests.stream().limit(5).toList()) {
            Map<String, Object> act = new HashMap<>();
            act.put("type", "request");
            act.put("icon", "bloodtype");

            if (r.getStatus() == BloodRequest.RequestStatus.FULFILLED) {
                act.put("title", "Blood Request Fulfilled");
                act.put("description", r.getBloodGroup() + " blood request for " + r.getPatientName() + " was fulfilled");
                act.put("color", "green");
            } else {
                act.put("title", "Blood Request Created");
                act.put("description", "Requested " + r.getBloodGroup() + " blood for " + r.getPatientName());
                act.put("color", "blue");
            }

            act.put("timestamp", r.getCreatedAt());
            activities.add(act);
        }

        // Sort by timestamp
        activities.sort((a, b) -> {
            LocalDateTime ta = (LocalDateTime) a.get("timestamp");
            LocalDateTime tb = (LocalDateTime) b.get("timestamp");
            return tb.compareTo(ta);
        });

        return activities.stream().limit(10).toList();
    }

    private Map<String, Object> getAchievements(Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<Achievement> all = achievementRepository.findAll();
        result.put("earnedCount", all.size());

        List<Map<String, Object>> recent = new ArrayList<>();
        for (Achievement a : all.stream().limit(3).toList()) {
            Map<String, Object> ach = new HashMap<>();
            ach.put("title", a.getTitle());
            ach.put("description", a.getDescription());
            ach.put("badgeIcon", "star");
            recent.add(ach);
        }
        result.put("recentAchievements", recent);
        return result;
    }

    private List<Map<String, Object>> getUpcomingEvents() {
        List<Map<String, Object>> events = new ArrayList<>();
        events.add(createEvent("World Blood Donor Day Celebration",
                "Join us in celebrating blood donors worldwide", "Dhaka Medical College", 15));
        events.add(createEvent("Blood Donation Camp at Chittagong",
                "Special donation drive for thalassemia patients", "Chittagong Medical College", 22));
        events.add(createEvent("Donor Appreciation Event",
                "Meet fellow donors and share your experiences", "Sylhet City Center", 30));
        return events;
    }

    private Map<String, Object> createEvent(String title, String desc, String location, int days) {
        Map<String, Object> event = new HashMap<>();
        event.put("title", title);
        event.put("description", desc);
        event.put("location", location);
        event.put("date", LocalDate.now().plusDays(days));
        event.put("daysUntil", days);
        return event;
    }

    private int getNotificationCount(Long userId) {
        int count = 0;
        List<BloodRequest> urgent = bloodRequestRepository.findByIsUrgentTrueOrderByCreatedAtDesc();
        count += (int) urgent.stream().filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING).limit(5).count();
        List<Friendship> pending = friendshipRepository.findByFriendIdAndStatus(userId, FriendshipStatus.PENDING);
        count += pending.size();
        return count;
    }
}

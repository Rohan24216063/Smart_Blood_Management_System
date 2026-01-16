package com.LifeSaverBD.BMS.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.LifeSaverBD.BMS.service.FindBloodService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class FindBloodController {

    @Autowired
    private FindBloodService findBloodService;

    /**
     * Show Find Blood page
     */
    @GetMapping("/find-blood")
    public String showFindBloodPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        String userName = (String) session.getAttribute("userName");
        model.addAttribute("userName", userName);
        model.addAttribute("userId", userId);

        return "user/find-blood";
    }

    /**
     * Search donors with AI ranking
     */
    @GetMapping("/api/find-blood/search")
    @ResponseBody
    public ResponseEntity<?> searchDonors(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Integer maxDistance,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) Boolean excludeRecentDonors,
            @RequestParam(required = false) Boolean aiSuggestionMode,
            @RequestParam(required = false) Boolean isUrgent,
            HttpSession session
    ) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        try {
            List<Map<String, Object>> donors = findBloodService.findDonors(
                    bloodGroup,
                    latitude,
                    longitude,
                    maxDistance,
                    availability,
                    excludeRecentDonors,
                    aiSuggestionMode,
                    isUrgent
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("donors", donors);
            response.put("total", donors.size());

            // Add search summary
            if (bloodGroup != null && !bloodGroup.isEmpty()) {
                Map<String, Object> stats = findBloodService.getSearchStats(bloodGroup);
                response.put("stats", stats);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Get donor details
     */
    @GetMapping("/api/find-blood/donor/{donorId}")
    @ResponseBody
    public ResponseEntity<?> getDonorDetails(
            @PathVariable Long donorId,
            HttpSession session
    ) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        try {
            Map<String, Object> donor = findBloodService.getDonorDetails(donorId);
            if (donor == null) {
                return ResponseEntity.status(404).body(Map.of(
                        "success", false,
                        "error", "Donor not found"
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "donor", donor
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Get blood group statistics
     */
    @GetMapping("/api/find-blood/stats/{bloodGroup}")
    @ResponseBody
    public ResponseEntity<?> getBloodGroupStats(
            @PathVariable String bloodGroup,
            HttpSession session
    ) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        try {
            Map<String, Object> stats = findBloodService.getSearchStats(bloodGroup);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "stats", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }
}

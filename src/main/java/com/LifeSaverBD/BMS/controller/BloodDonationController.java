package com.LifeSaverBD.BMS.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.LifeSaverBD.BMS.entity.BloodDonationRequest;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.BloodDonationService;

import jakarta.servlet.http.HttpSession;

/**
 * Controller for handling blood donation workflow: - Donors offering to donate
 * - Requesters accepting/rejecting donors - Confirming completed donations -
 * Managing donation history
 */
@Controller
@RequestMapping("/user/blood-donation")
public class BloodDonationController {

    @Autowired
    private BloodDonationService donationService;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * API: Donor offers to donate blood for a request POST
     * /user/blood-donation/offer
     */
    @PostMapping("/offer")
    @ResponseBody
    public ResponseEntity<?> offerToDonate(@RequestBody Map<String, Object> request, HttpSession session) {
        try {
            // Check if user is logged in
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login to offer donation"));
            }

            // Get request parameters
            Long bloodRequestId = Long.parseLong(request.get("bloodRequestId").toString());
            String message = (String) request.getOrDefault("message", "");
            String donorPhone = (String) request.get("donorPhone");
            String donorLocation = (String) request.get("donorLocation");

            // Validate blood group match
            User donor = userRepository.findById(userId).orElse(null);
            BloodRequest bloodRequest = bloodRequestRepository.findById(bloodRequestId).orElse(null);

            if (donor == null || bloodRequest == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Invalid request"));
            }

            // Check if blood group matches
            if (!donor.getBloodGroup().equals(bloodRequest.getBloodGroup())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false,
                                "message", "Your blood group (" + donor.getBloodGroup()
                                + ") doesn't match the required blood group ("
                                + bloodRequest.getBloodGroup() + ")"));
            }

            // Create donation offer
            BloodDonationRequest donationRequest = donationService.offerToDonate(
                    bloodRequestId, userId, message, donorPhone, donorLocation
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Your donation offer has been sent successfully!",
                    "donationRequestId", donationRequest.getId()
            ));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to send donation offer: " + e.getMessage()));
        }
    }

    /**
     * API: Requester accepts a donor's offer POST
     * /user/blood-donation/accept/{donationRequestId}
     */
    @PostMapping("/accept/{donationRequestId}")
    @ResponseBody
    public ResponseEntity<?> acceptDonor(@PathVariable Long donationRequestId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            BloodDonationRequest donationRequest = donationService.acceptDonor(donationRequestId, userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor accepted! You can now contact them.",
                    "donorPhone", donationRequest.getDonorPhone(),
                    "donorLocation", donationRequest.getDonorLocation()
            ));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to accept donor: " + e.getMessage()));
        }
    }

    /**
     * API: Requester confirms donation was completed POST
     * /user/blood-donation/confirm/{donationRequestId}
     */
    @PostMapping("/confirm/{donationRequestId}")
    @ResponseBody
    public ResponseEntity<?> confirmDonation(@PathVariable Long donationRequestId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Integer unitsDonated = Integer.parseInt(request.getOrDefault("unitsDonated", "1").toString());
            String notes = (String) request.getOrDefault("notes", "");

            BloodDonationRequest donationRequest = donationService.confirmDonation(
                    donationRequestId, userId, unitsDonated, notes
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donation confirmed! Thank you for using LifeSaverBD.",
                    "donorName", donationRequest.getDonorUser().getName()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to confirm donation: " + e.getMessage()));
        }
    }

    /**
     * API: Requester rejects a donor's offer POST
     * /user/blood-donation/reject/{donationRequestId}
     */
    @PostMapping("/reject/{donationRequestId}")
    @ResponseBody
    public ResponseEntity<?> rejectDonor(@PathVariable Long donationRequestId,
            @RequestBody Map<String, String> request,
            HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            String reason = request.getOrDefault("reason", "Not specified");

            donationService.rejectDonor(donationRequestId, userId, reason);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor offer rejected"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to reject donor: " + e.getMessage()));
        }
    }

    /**
     * API: Donor cancels their offer POST
     * /user/blood-donation/cancel/{donationRequestId}
     */
    @PostMapping("/cancel/{donationRequestId}")
    @ResponseBody
    public ResponseEntity<?> cancelOffer(@PathVariable Long donationRequestId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            donationService.cancelOffer(donationRequestId, userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Your donation offer has been cancelled"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to cancel offer: " + e.getMessage()));
        }
    }

    /**
     * API: Get donation offers for a blood request GET
     * /user/blood-donation/offers/{bloodRequestId}
     */
    @GetMapping("/offers/{bloodRequestId}")
    @ResponseBody
    public ResponseEntity<?> getDonationOffers(@PathVariable Long bloodRequestId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            // Verify user owns this blood request
            BloodRequest bloodRequest = bloodRequestRepository.findById(bloodRequestId).orElse(null);
            if (bloodRequest == null || !bloodRequest.getUser().getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Access denied"));
            }

            List<BloodDonationRequest> offers = donationService.getDonationOffersForRequest(bloodRequestId);

            // Convert to DTO
            List<Map<String, Object>> offersData = offers.stream()
                    .map(offer -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", offer.getId());
                        data.put("status", offer.getStatus().toString());
                        data.put("message", offer.getMessage());
                        data.put("donorName", offer.getDonorUser().getName());
                        data.put("donorPhone", offer.getDonorPhone());
                        data.put("donorLocation", offer.getDonorLocation());
                        data.put("donorBloodGroup", offer.getDonorUser().getBloodGroup());
                        data.put("donorProfilePic", offer.getDonorUser().getProfilePhotoUrl());
                        data.put("createdAt", offer.getCreatedAt().toString());
                        return data;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "offers", offersData
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to get offers: " + e.getMessage()));
        }
    }

    /**
     * API: Get pending donation offers for current user's blood requests GET
     * /user/blood-donation/my-pending-offers
     */
    @GetMapping("/my-pending-offers")
    @ResponseBody
    public ResponseEntity<?> getMyPendingOffers(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            List<BloodDonationRequest> offers = donationService.getPendingOffersForUser(userId);

            List<Map<String, Object>> offersData = offers.stream()
                    .map(offer -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", offer.getId());
                        data.put("requestId", offer.getBloodRequest().getId());
                        data.put("patientName", offer.getBloodRequest().getPatientName());
                        data.put("bloodGroup", offer.getBloodRequest().getBloodGroup());
                        data.put("donorName", offer.getDonorUser().getName());
                        data.put("donorPhone", offer.getDonorPhone());
                        data.put("message", offer.getMessage());
                        data.put("createdAt", offer.getCreatedAt().toString());
                        return data;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "count", offersData.size(),
                    "offers", offersData
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to get offers: " + e.getMessage()));
        }
    }

    /**
     * API: Get donor's donation history GET /user/blood-donation/my-history
     */
    @GetMapping("/my-history")
    @ResponseBody
    public ResponseEntity<?> getMyDonationHistory(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            List<BloodDonationRequest> history = donationService.getDonorHistory(userId);

            List<Map<String, Object>> historyData = history.stream()
                    .map(donation -> {
                        Map<String, Object> data = new HashMap<>();
                        data.put("id", donation.getId());
                        data.put("patientName", donation.getBloodRequest().getPatientName());
                        data.put("bloodGroup", donation.getBloodRequest().getBloodGroup());
                        data.put("hospitalName", donation.getBloodRequest().getHospitalName());
                        data.put("location", donation.getBloodRequest().getLocation());
                        data.put("unitsDonated", donation.getUnitsDonated());
                        data.put("donationDate", donation.getDonationDate().toString());
                        data.put("notes", donation.getConfirmationNotes());
                        return data;
                    })
                    .collect(Collectors.toList());

            Long totalDonations = donationService.countDonationsByDonor(userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "totalDonations", totalDonations,
                    "history", historyData
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to get history: " + e.getMessage()));
        }
    }

    /**
     * API: Check if user can donate to a specific request GET
     * /user/blood-donation/can-donate/{bloodRequestId}
     */
    @GetMapping("/can-donate/{bloodRequestId}")
    @ResponseBody
    public ResponseEntity<?> canDonateToRequest(@PathVariable Long bloodRequestId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of(
                        "canDonate", false,
                        "reason", "Please login to offer donation"
                ));
            }

            boolean canDonate = donationService.canDonateToRequest(bloodRequestId, userId);

            if (!canDonate) {
                return ResponseEntity.ok(Map.of(
                        "canDonate", false,
                        "reason", "You have already offered to donate to this request"
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "canDonate", true
            ));

        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                    "canDonate", false,
                    "reason", "Unable to verify donation eligibility"
            ));
        }
    }
}

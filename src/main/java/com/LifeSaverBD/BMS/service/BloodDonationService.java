package com.LifeSaverBD.BMS.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.BloodDonationRequest;
import com.LifeSaverBD.BMS.entity.BloodDonationRequest.DonationOfferStatus;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.BloodRequest.RequestStatus;
import com.LifeSaverBD.BMS.entity.DonationHistory;
import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodDonationRequestRepository;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.DonationHistoryRepository;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

/**
 * Service to handle the complete blood donation workflow: 1. Donor offers to
 * donate 2. Requester accepts/rejects donor 3. Donation happens 4. Requester
 * confirms donation 5. Record added to donation history
 */
@Service
public class BloodDonationService {

    @Autowired
    private BloodDonationRequestRepository donationRequestRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private DonationHistoryRepository donationHistoryRepository;

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Step 1: Donor offers to donate blood for a request
     */
    @Transactional
    public BloodDonationRequest offerToDonate(Long bloodRequestId, Long donorUserId, String message,
            String donorPhone, String donorLocation) {
        // Check if donor already offered
        if (donationRequestRepository.existsByBloodRequestIdAndDonorUserId(bloodRequestId, donorUserId)) {
            throw new IllegalStateException("You have already offered to donate for this request");
        }

        // Get blood request
        BloodRequest bloodRequest = bloodRequestRepository.findById(bloodRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Blood request not found"));

        // Check if request is still active
        if (bloodRequest.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("This blood request is no longer accepting donors");
        }

        // Get donor user
        User donorUser = userRepository.findById(donorUserId)
                .orElseThrow(() -> new IllegalArgumentException("Donor user not found"));

        // Create donation offer
        BloodDonationRequest donationRequest = new BloodDonationRequest(bloodRequest, donorUser);
        donationRequest.setMessage(message);
        donationRequest.setDonorPhone(donorPhone);
        donationRequest.setDonorLocation(donorLocation);
        donationRequest.setStatus(DonationOfferStatus.PENDING);

        return donationRequestRepository.save(donationRequest);
    }

    /**
     * Step 2: Requester accepts a donor's offer
     */
    @Transactional
    public BloodDonationRequest acceptDonor(Long donationRequestId, Long requesterUserId) {
        BloodDonationRequest donationRequest = donationRequestRepository.findById(donationRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Donation offer not found"));

        // Verify requester owns this blood request
        if (!donationRequest.getBloodRequest().getUser().getId().equals(requesterUserId)) {
            throw new IllegalStateException("You can only accept donors for your own requests");
        }

        // Check if already accepted another donor
        BloodDonationRequest existingAccepted = donationRequestRepository
                .findAcceptedDonationByBloodRequest(donationRequest.getBloodRequest().getId());
        if (existingAccepted != null) {
            throw new IllegalStateException("You have already accepted a donor for this request");
        }

        // Accept this donor
        donationRequest.accept();

        // Update blood request status to IN_PROGRESS
        BloodRequest bloodRequest = donationRequest.getBloodRequest();
        bloodRequest.setStatus(RequestStatus.IN_PROGRESS);
        bloodRequestRepository.save(bloodRequest);

        // Reject all other pending offers
        List<BloodDonationRequest> otherOffers = donationRequestRepository
                .findByBloodRequestIdAndStatus(bloodRequest.getId(), DonationOfferStatus.PENDING);
        for (BloodDonationRequest offer : otherOffers) {
            if (!offer.getId().equals(donationRequestId)) {
                offer.reject("Another donor was selected");
                donationRequestRepository.save(offer);
            }
        }

        return donationRequestRepository.save(donationRequest);
    }

    /**
     * Step 3: Requester confirms that donation was completed
     */
    @Transactional
    public BloodDonationRequest confirmDonation(Long donationRequestId, Long requesterUserId,
            Integer unitsDonated, String notes) {
        BloodDonationRequest donationRequest = donationRequestRepository.findById(donationRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Donation offer not found"));

        // Verify requester owns this blood request
        if (!donationRequest.getBloodRequest().getUser().getId().equals(requesterUserId)) {
            throw new IllegalStateException("You can only confirm donations for your own requests");
        }

        // Check if donation was accepted
        if (donationRequest.getStatus() != DonationOfferStatus.ACCEPTED) {
            throw new IllegalStateException("This donation offer must be accepted before it can be confirmed");
        }

        // Confirm the donation
        donationRequest.confirm(requesterUserId, unitsDonated, notes);
        donationRequestRepository.save(donationRequest);

        // Update blood request status to FULFILLED
        BloodRequest bloodRequest = donationRequest.getBloodRequest();
        bloodRequest.setStatus(RequestStatus.FULFILLED);
        bloodRequest.setIsFulfilled(true);
        bloodRequestRepository.save(bloodRequest);

        // Create donation history record
        createDonationHistory(donationRequest);

        // Update donor's donation count and last donation date
        updateDonorStatistics(donationRequest.getDonorUser());

        // Note: User donation tracking would be done via DonationHistory queries
        // No need to update User entity directly
        return donationRequest;
    }

    /**
     * Step 4: Requester rejects a donor's offer
     */
    @Transactional
    public BloodDonationRequest rejectDonor(Long donationRequestId, Long requesterUserId, String reason) {
        BloodDonationRequest donationRequest = donationRequestRepository.findById(donationRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Donation offer not found"));

        // Verify requester owns this blood request
        if (!donationRequest.getBloodRequest().getUser().getId().equals(requesterUserId)) {
            throw new IllegalStateException("You can only reject donors for your own requests");
        }

        donationRequest.reject(reason);
        return donationRequestRepository.save(donationRequest);
    }

    /**
     * Donor cancels their offer
     */
    @Transactional
    public BloodDonationRequest cancelOffer(Long donationRequestId, Long donorUserId) {
        BloodDonationRequest donationRequest = donationRequestRepository.findById(donationRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Donation offer not found"));

        // Verify donor owns this offer
        if (!donationRequest.getDonorUser().getId().equals(donorUserId)) {
            throw new IllegalStateException("You can only cancel your own donation offers");
        }

        // Can't cancel if already confirmed
        if (donationRequest.getStatus() == DonationOfferStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot cancel a confirmed donation");
        }

        // If this was an accepted offer, revert blood request status
        if (donationRequest.getStatus() == DonationOfferStatus.ACCEPTED) {
            BloodRequest bloodRequest = donationRequest.getBloodRequest();
            bloodRequest.setStatus(RequestStatus.PENDING);
            bloodRequestRepository.save(bloodRequest);
        }

        donationRequest.cancel();
        return donationRequestRepository.save(donationRequest);
    }

    /**
     * Helper: Create donation history record
     */
    private void createDonationHistory(BloodDonationRequest donationRequest) {
        try {
            DonationHistory history = new DonationHistory();

            BloodRequest bloodRequest = donationRequest.getBloodRequest();
            User donor = donationRequest.getDonorUser();

            System.out.println("DEBUG: Creating donation history for request ID: " + bloodRequest.getId());

            // Hospital Reference - REQUIRED field
            Hospital hospital = bloodRequest.getHospital();
            System.out.println("DEBUG: Hospital object: " + hospital);

            if (hospital != null && hospital.getId() != null) {
                System.out.println("DEBUG: Using Hospital ID: " + hospital.getId());
                history.setHospitalId(hospital.getId());
            } else {
                // Use default hospital ID if not associated with any hospital
                System.out.println("DEBUG: Hospital is null, using default ID 1");
                history.setHospitalId(1L);
            }

            // Donor information
            history.setDonorType("SYSTEM_USER");
            history.setDonorId(donor.getId());
            history.setDonorName(donor.getName());
            history.setDonorPhone(donor.getPhone());
            history.setDonorBloodGroup(donor.getBloodGroup());
            history.setDonorAge(null);
            history.setDonorGender(donor.getGender());

            // Donation details
            history.setDonationDate(donationRequest.getDonationDate().toLocalDate());
            history.setDonationTime(donationRequest.getDonationDate().toLocalTime().toString());
            history.setUnitsCollected(donationRequest.getUnitsDonated());
            history.setBloodComponent("Whole Blood");

            // Purpose & association
            history.setBloodRequestId(bloodRequest.getId());
            history.setPatientName(bloodRequest.getPatientName());
            history.setPurpose("Blood Request: " + bloodRequest.getReason());

            // Processing
            history.setProcessingStatus("COLLECTED");
            history.setCollectedBy("Via LifeSaverBD Platform");

            // Next eligible date
            int monthsToAdd = "Male".equalsIgnoreCase(donor.getGender()) ? 3 : 4;
            history.setNextEligibleDate(LocalDate.now().plusMonths(monthsToAdd));

            // Additional info
            history.setRemarks(donationRequest.getConfirmationNotes());
            history.setCreatedAt(LocalDateTime.now());

            System.out.println("DEBUG: Saving donation history...");
            donationHistoryRepository.save(history);
            System.out.println("DEBUG: Donation history saved successfully!");

        } catch (Exception e) {
            System.err.println("ERROR creating donation history: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create donation history: " + e.getMessage(), e);
        }
    }

    /**
     * Helper: Update donor's statistics after donation
     */
    private void updateDonorStatistics(User donorUser) {
        try {
            // Find or create donor record
            Donor donor = donorRepository.findByUserId(donorUser.getId()).orElse(null);
            if (donor == null) {
                // Create new donor record if doesn't exist
                donor = new Donor();
                donor.setUserId(donorUser.getId());
                donor.setName(donorUser.getName());
                donor.setPhone(donorUser.getPhone());
                donor.setEmail(donorUser.getEmail());
                donor.setBloodGroup(donorUser.getBloodGroup());
                donor.setDistrict(donorUser.getAddress());
                donor.setDonationCount(0);
                donor.setIsActive(true);
                donor.setVerified(false);
            }

            // Increment donation count
            Integer currentCount = donor.getDonationCount();
            donor.setDonationCount(currentCount != null ? currentCount + 1 : 1);

            // Update last donation date
            donor.setLastDonationDate(LocalDate.now());

            // Save donor
            donorRepository.save(donor);
            System.out.println("DEBUG: Updated donor statistics for user: " + donorUser.getName());
        } catch (Exception e) {
            System.err.println("ERROR updating donor statistics: " + e.getMessage());
            // Don't throw exception, just log it
        }
    }

    /**
     * Get all donation offers for a blood request
     */
    public List<BloodDonationRequest> getDonationOffersForRequest(Long bloodRequestId) {
        return donationRequestRepository.findByBloodRequestId(bloodRequestId);
    }

    /**
     * Get pending donation offers for a user's blood requests
     */
    public List<BloodDonationRequest> getPendingOffersForUser(Long userId) {
        return donationRequestRepository.findPendingOffersForUserRequests(userId);
    }

    /**
     * Get donor's donation history (confirmed donations)
     */
    public List<BloodDonationRequest> getDonorHistory(Long donorUserId) {
        return donationRequestRepository.findConfirmedDonationsByDonor(donorUserId);
    }

    /**
     * Get donor's pending offers
     */
    public List<BloodDonationRequest> getDonorPendingOffers(Long donorUserId) {
        return donationRequestRepository.findByDonorUserIdAndStatus(donorUserId, DonationOfferStatus.PENDING);
    }

    /**
     * Count total donations by a donor
     */
    public Long countDonationsByDonor(Long donorUserId) {
        return donationRequestRepository.countConfirmedDonationsByDonor(donorUserId);
    }

    /**
     * Check if donor can donate to a specific request
     */
    public boolean canDonateToRequest(Long bloodRequestId, Long donorUserId) {
        // Check if already offered
        if (donationRequestRepository.existsByBloodRequestIdAndDonorUserId(bloodRequestId, donorUserId)) {
            return false;
        }

        // Check if request is still accepting donors
        BloodRequest bloodRequest = bloodRequestRepository.findById(bloodRequestId).orElse(null);
        if (bloodRequest == null) {
            return false;
        }

        return bloodRequest.getStatus() == RequestStatus.PENDING;
    }
}

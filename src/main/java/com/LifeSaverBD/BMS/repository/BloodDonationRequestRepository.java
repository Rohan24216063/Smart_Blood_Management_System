package com.LifeSaverBD.BMS.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.BloodDonationRequest;
import com.LifeSaverBD.BMS.entity.BloodDonationRequest.DonationOfferStatus;

@Repository
public interface BloodDonationRequestRepository extends JpaRepository<BloodDonationRequest, Long> {

    // Find all donation offers for a specific blood request
    List<BloodDonationRequest> findByBloodRequestId(Long bloodRequestId);

    // Find all donation offers by a specific donor
    List<BloodDonationRequest> findByDonorUserId(Long donorUserId);

    // Find all donation offers by a specific donor ordered by date
    List<BloodDonationRequest> findByDonorUserIdOrderByCreatedAtDesc(Long donorUserId);

    // Find by status
    List<BloodDonationRequest> findByStatus(DonationOfferStatus status);

    // Find donation offers for a blood request by status
    List<BloodDonationRequest> findByBloodRequestIdAndStatus(Long bloodRequestId, DonationOfferStatus status);

    // Find donation offers by a donor with specific status
    List<BloodDonationRequest> findByDonorUserIdAndStatus(Long donorUserId, DonationOfferStatus status);

    // Check if a donor already offered to donate to a specific request
    boolean existsByBloodRequestIdAndDonorUserId(Long bloodRequestId, Long donorUserId);

    // Find confirmed donations by a donor (their donation history)
    @Query("SELECT bdr FROM BloodDonationRequest bdr WHERE bdr.donorUser.id = :donorUserId AND bdr.status = 'CONFIRMED' ORDER BY bdr.donationDate DESC")
    List<BloodDonationRequest> findConfirmedDonationsByDonor(@Param("donorUserId") Long donorUserId);

    // Find pending offers for requests created by a user
    @Query("SELECT bdr FROM BloodDonationRequest bdr WHERE bdr.bloodRequest.user.id = :userId AND bdr.status = 'PENDING' ORDER BY bdr.createdAt DESC")
    List<BloodDonationRequest> findPendingOffersForUserRequests(@Param("userId") Long userId);

    // Count pending offers for a blood request
    @Query("SELECT COUNT(bdr) FROM BloodDonationRequest bdr WHERE bdr.bloodRequest.id = :bloodRequestId AND bdr.status = 'PENDING'")
    Long countPendingOffersByBloodRequest(@Param("bloodRequestId") Long bloodRequestId);

    // Find accepted donation for a blood request (there should be only one)
    @Query("SELECT bdr FROM BloodDonationRequest bdr WHERE bdr.bloodRequest.id = :bloodRequestId AND bdr.status = 'ACCEPTED'")
    BloodDonationRequest findAcceptedDonationByBloodRequest(@Param("bloodRequestId") Long bloodRequestId);

    // Count total confirmed donations by a donor
    @Query("SELECT COUNT(bdr) FROM BloodDonationRequest bdr WHERE bdr.donorUser.id = :donorUserId AND bdr.status = 'CONFIRMED'")
    Long countConfirmedDonationsByDonor(@Param("donorUserId") Long donorUserId);

    // Find recent donations (for leaderboard, feed, etc.)
    @Query("SELECT bdr FROM BloodDonationRequest bdr WHERE bdr.status = 'CONFIRMED' ORDER BY bdr.donationDate DESC")
    List<BloodDonationRequest> findRecentConfirmedDonations();

    // Find donations for a specific blood request that are confirmed
    @Query("SELECT bdr FROM BloodDonationRequest bdr WHERE bdr.bloodRequest.id = :bloodRequestId AND bdr.status = 'CONFIRMED'")
    List<BloodDonationRequest> findConfirmedDonationsByBloodRequest(@Param("bloodRequestId") Long bloodRequestId);
}

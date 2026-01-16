package com.LifeSaverBD.BMS.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Donation;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    
    // Get all donations by a specific donor
    List<Donation> findByDonorOrderByDonationDateDesc(User donor);
    
    // Get most recent donation by donor
    List<Donation> findTop1ByDonorOrderByDonationDateDesc(User donor);
    
    // Count total donations by a donor
    Long countByDonor(User donor);
    
    // Get donations by status
    List<Donation> findByDonorAndStatusOrderByDonationDateDesc(User donor, String status);
    
    // Calculate total units donated
    @Query("SELECT COALESCE(SUM(d.unitsDonated), 0) FROM Donation d WHERE d.donor = :donor AND d.status = 'COMPLETED'")
    Integer getTotalUnitsDonatedByDonor(@Param("donor") User donor);
    
    // Get recent donations
    List<Donation> findTop10ByDonorOrderByDonationDateDesc(User donor);
    
    // Count donations by status
    Long countByDonorAndStatus(User donor, String status);
    
    // Get unique hospitals/locations where user donated
    @Query("SELECT DISTINCT d.location FROM Donation d WHERE d.donor = :donor AND d.status = 'VERIFIED'")
    List<String> findDistinctLocationsByDonor(@Param("donor") User donor);
    
    // Count distinct hospitals
    @Query("SELECT COUNT(DISTINCT d.location) FROM Donation d WHERE d.donor = :donor AND d.status = 'VERIFIED'")
    Long countDistinctLocationsByDonor(@Param("donor") User donor);
    
    // Get donations grouped by month for analytics
    @Query("SELECT FUNCTION('MONTH', d.donationDate) as month, COUNT(d) as count " +
           "FROM Donation d WHERE d.donor = :donor AND FUNCTION('YEAR', d.donationDate) = :year " +
           "GROUP BY FUNCTION('MONTH', d.donationDate) ORDER BY month")
    List<Object[]> getDonationsByMonth(@Param("donor") User donor, @Param("year") int year);
}

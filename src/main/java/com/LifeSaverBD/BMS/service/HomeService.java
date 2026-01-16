package com.LifeSaverBD.BMS.service;

import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HomeService {
    
    @Autowired
    private DonorRepository donorRepository;
    
    @Autowired
    private BloodRequestRepository bloodRequestRepository;
    
    @Autowired
    private HospitalRepository hospitalRepository;
    
    public Map<String, Long> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalDonors", donorRepository.count());
        stats.put("totalRequests", bloodRequestRepository.countByIsFulfilledFalse());
        stats.put("hospitalsConnected", hospitalRepository.count());
        
        // Lives Saved হিসাবে আমরা সফল রক্তদানের সংখ্যা ব্যবহার করতে পারি
        long fulfilledRequests = bloodRequestRepository.count() - 
                                 bloodRequestRepository.countByIsFulfilledFalse();
        stats.put("livesSaved", fulfilledRequests);
        
        return stats;
    }
    
    public List<BloodRequest> getRecentRequests() {
        return bloodRequestRepository.findTop8ByIsFulfilledFalseOrderByCreatedAtDesc();
    }
    
    public List<Donor> getTopDonors() {
        return donorRepository.findTop10ByIsActiveTrueOrderByDonationCountDesc();
    }
}

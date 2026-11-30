package com.ethiocareer.service;
import com.ethiocareer.dto.CompanyProfileRequest;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.ResourceNotFoundException;
import com.ethiocareer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployerService {
    @Autowired private UserRepository userRepository;
    @Autowired private EmployerProfileRepository employerProfileRepository;

    public EmployerProfile getProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return employerProfileRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    @Transactional
    public EmployerProfile updateProfile(String email, CompanyProfileRequest req) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        EmployerProfile profile = employerProfileRepository.findByUser(user)
            .orElseGet(() -> { EmployerProfile p = new EmployerProfile(); p.setUser(user); return p; });
        if (req.getCompanyName() != null) profile.setCompanyName(req.getCompanyName());
        if (req.getCompanyDescription() != null) profile.setCompanyDescription(req.getCompanyDescription());
        if (req.getWebsite() != null) profile.setWebsite(req.getWebsite());
        if (req.getIndustry() != null) profile.setIndustry(req.getIndustry());
        if (req.getLocation() != null) profile.setLocation(req.getLocation());
        return employerProfileRepository.save(profile);
    }
}

package com.ethiocareer.controller;

import com.ethiocareer.dto.*;
import com.ethiocareer.entity.EmployerProfile;
import com.ethiocareer.service.ApplicationService;
import com.ethiocareer.service.EmployerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employer")
public class EmployerController {

    @Autowired private EmployerService employerService;
    @Autowired private ApplicationService applicationService;

    @GetMapping("/profile")
    public ResponseEntity<EmployerProfile> getProfile(@AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(employerService.getProfile(u.getUsername()));
    }

    @PutMapping("/profile")
    public ResponseEntity<EmployerProfile> updateProfile(@AuthenticationPrincipal UserDetails u,
            @RequestBody CompanyProfileRequest req) {
        return ResponseEntity.ok(employerService.updateProfile(u.getUsername(), req));
    }

    @GetMapping("/vacancies/{vacancyId}/applications")
    public ResponseEntity<List<ApplicationResponse>> getApplications(@PathVariable Long vacancyId,
            @AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(applicationService.getApplicationsForVacancy(vacancyId, u.getUsername()));
    }

    @PatchMapping("/applications/{appId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long appId,
            @AuthenticationPrincipal UserDetails u,
            @RequestBody StatusUpdateRequest req) {
        return ResponseEntity.ok(applicationService.updateStatus(appId, u.getUsername(), req));
    }

    @GetMapping("/applications/{appId}")
    public ResponseEntity<ApplicationResponse> getApplication(@PathVariable Long appId,
            @AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(applicationService.getApplicationById(appId, u.getUsername()));
    }
}
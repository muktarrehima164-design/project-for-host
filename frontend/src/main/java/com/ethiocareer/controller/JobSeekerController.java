package com.ethiocareer.controller;

import com.ethiocareer.dto.ApplicationRequest;
import com.ethiocareer.dto.ApplicationResponse;
import com.ethiocareer.dto.ProfileUpdateRequest;
import com.ethiocareer.entity.JobSeekerProfile;
import com.ethiocareer.service.ApplicationService;
import com.ethiocareer.service.JobSeekerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/jobseeker")
public class JobSeekerController {

    @Autowired private JobSeekerService jobSeekerService;
    @Autowired private ApplicationService applicationService;
    @Value("${app.upload.dir}") private String uploadDir;

    @GetMapping("/profile")
    public ResponseEntity<JobSeekerProfile> getProfile(@AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(jobSeekerService.getProfile(u.getUsername()));
    }

    @PutMapping("/profile")
    public ResponseEntity<JobSeekerProfile> updateProfile(@AuthenticationPrincipal UserDetails u,
            @RequestBody ProfileUpdateRequest req) {
        return ResponseEntity.ok(jobSeekerService.updateProfile(u.getUsername(), req));
    }

    @PostMapping("/cv")
    public ResponseEntity<JobSeekerProfile> uploadCv(@AuthenticationPrincipal UserDetails u,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(jobSeekerService.uploadCv(u.getUsername(), file));
    }

    @GetMapping("/cv/download")
    public ResponseEntity<Resource> downloadCv(@AuthenticationPrincipal UserDetails u) throws IOException {
        JobSeekerProfile profile = jobSeekerService.getProfile(u.getUsername());
        if (profile.getCvFilePath() == null) return ResponseEntity.notFound().build();
        Path filePath = Paths.get(profile.getCvFilePath());
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists()) return ResponseEntity.notFound().build();
        String ct = profile.getCvFileName() != null && profile.getCvFileName().endsWith(".pdf")
                ? "application/pdf"
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(ct))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + profile.getCvFileName() + "\"")
                .body(resource);
    }

    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> apply(@AuthenticationPrincipal UserDetails u,
            @RequestBody ApplicationRequest req) {
        return ResponseEntity.ok(applicationService.apply(u.getUsername(), req));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponse>> myApplications(@AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(applicationService.getMyApplications(u.getUsername()));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(applicationService.getApplicationById(id, u.getUsername()));
    }
}
package com.ethiocareer.service;
import com.ethiocareer.dto.ProfileUpdateRequest;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.*;
import com.ethiocareer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class JobSeekerService {
    @Autowired private UserRepository userRepository;
    @Autowired private JobSeekerProfileRepository profileRepository;
    @Value("${app.upload.dir}") private String uploadDir;

    public JobSeekerProfile getProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    @Transactional
    public JobSeekerProfile updateProfile(String email, ProfileUpdateRequest req) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobSeekerProfile profile = profileRepository.findByUser(user).orElseGet(() -> { JobSeekerProfile p = new JobSeekerProfile(); p.setUser(user); return p; });
        if (req.getPhone() != null) profile.setPhone(req.getPhone());
        if (req.getAddress() != null) profile.setAddress(req.getAddress());
        if (req.getBio() != null) profile.setBio(req.getBio());
        if (req.getEducation() != null) profile.setEducation(req.getEducation());
        if (req.getSkills() != null) profile.setSkills(req.getSkills());
        return profileRepository.save(profile);
    }

    @Transactional
    public JobSeekerProfile uploadCv(String email, MultipartFile file) throws IOException {
        String ct = file.getContentType();
        if (ct == null || (!ct.equals("application/pdf") && !ct.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")))
            throw new BadRequestException("Only PDF and DOCX files are allowed");
        if (file.getSize() > 10 * 1024 * 1024) throw new BadRequestException("File size must be less than 10MB");
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobSeekerProfile profile = profileRepository.findByUser(user).orElseGet(() -> { JobSeekerProfile p = new JobSeekerProfile(); p.setUser(user); return p; });
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) Files.createDirectories(dir);
        if (profile.getCvFilePath() != null) { try { Files.deleteIfExists(Paths.get(profile.getCvFilePath())); } catch (Exception ignored) {} }
        String ext = file.getOriginalFilename() != null && file.getOriginalFilename().endsWith(".pdf") ? ".pdf" : ".docx";
        String fileName = UUID.randomUUID() + ext;
        Path filePath = dir.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        profile.setCvFilePath(filePath.toString());
        profile.setCvFileName(file.getOriginalFilename());
        return profileRepository.save(profile);
    }

    public JobSeekerProfile getProfileById(Long userId) {
        return profileRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }
}

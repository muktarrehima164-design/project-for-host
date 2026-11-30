package com.ethiocareer.service;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.*;
import com.ethiocareer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class AdminService {
    @Autowired private UserRepository userRepository;
    @Autowired private VacancyRepository vacancyRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() { return userRepository.findAll(); }

    @Transactional
    public User toggleUserActive(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    @Transactional
    public User createAdmin(String firstName, String lastName, String email, String password) {
        if (userRepository.existsByEmail(email)) throw new BadRequestException("Email already in use");
        User admin = new User();
        admin.setFirstName(firstName); admin.setLastName(lastName);
        admin.setEmail(email); admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        return userRepository.save(admin);
    }

    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) throw new ResourceNotFoundException("User not found");
        userRepository.deleteById(userId);
    }

    public Map<String, Object> generateReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalUsers", userRepository.count());
        report.put("totalJobSeekers", userRepository.findAll().stream().filter(u -> u.getRole() == Role.JOB_SEEKER).count());
        report.put("totalEmployers", userRepository.findAll().stream().filter(u -> u.getRole() == Role.EMPLOYER).count());
        report.put("totalAdmins", userRepository.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count());
        report.put("activeUsers", userRepository.findAll().stream().filter(User::isActive).count());
        report.put("totalVacancies", vacancyRepository.count());
        report.put("openVacancies", vacancyRepository.findByStatus(VacancyStatus.OPEN).size());
        report.put("closedVacancies", vacancyRepository.findByStatus(VacancyStatus.CLOSED).size());
        report.put("totalApplications", applicationRepository.count());
        report.put("pendingApplications", applicationRepository.countByStatus(ApplicationStatus.PENDING));
        report.put("acceptedApplications", applicationRepository.countByStatus(ApplicationStatus.ACCEPTED));
        report.put("rejectedApplications", applicationRepository.countByStatus(ApplicationStatus.REJECTED));
        return report;
    }
}

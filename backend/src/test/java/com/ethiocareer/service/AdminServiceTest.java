package com.ethiocareer.service;

import com.ethiocareer.entity.ApplicationStatus;
import com.ethiocareer.entity.Role;
import com.ethiocareer.entity.User;
import com.ethiocareer.entity.Vacancy;
import com.ethiocareer.entity.VacancyStatus;
import com.ethiocareer.controller.BadRequestException;
import com.ethiocareer.controller.ResourceNotFoundException;
import com.ethiocareer.repository.ApplicationRepository;
import com.ethiocareer.repository.UserRepository;
import com.ethiocareer.repository.VacancyRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AdminServiceTest {

    @InjectMocks private AdminService adminService;
    @Mock private UserRepository userRepository;
    @Mock private VacancyRepository vacancyRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private PasswordEncoder passwordEncoder;

    private User activeUser;
    private User inactiveUser;

    private User newUser(long id, Role role, boolean active) {
        User u = new User();
        u.setId(id);
        u.setEmail("user" + id + "@test.com");
        u.setFirstName("First" + id);
        u.setLastName("Last" + id);
        u.setRole(role);
        u.setActive(active);
        return u;
    }

    private long num(Map<String, Object> report, String key) {
        return ((Number) report.get(key)).longValue();
    }

    @Before
    public void setUp() {
        activeUser = newUser(1L, Role.JOB_SEEKER, true);
        inactiveUser = newUser(2L, Role.EMPLOYER, false);
    }

    // ---------- getAllUsers ----------

    @Test
    public void testGetAllUsers_ReturnsAllUsers() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(activeUser, inactiveUser));

        List<User> users = adminService.getAllUsers();

        assertEquals(2, users.size());
    }

    @Test
    public void testGetAllUsers_NoUsers_ReturnsEmptyList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        List<User> users = adminService.getAllUsers();

        assertTrue(users.isEmpty());
    }

    // ---------- toggleUserActive ----------

    @Test
    public void testToggleUserActive_ActiveUserBecomesInactive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser));
        when(userRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        User result = adminService.toggleUserActive(1L);

        assertFalse(result.isActive());
    }

    @Test
    public void testToggleUserActive_InactiveUserBecomesActive() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(inactiveUser));
        when(userRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        User result = adminService.toggleUserActive(2L);

        assertTrue(result.isActive());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testToggleUserActive_UserNotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        adminService.toggleUserActive(99L);
    }

    // ---------- createAdmin ----------

    @Test
    public void testCreateAdmin_Success_HashesPasswordAndSetsAdminRole() {
        when(userRepository.existsByEmail("admin2@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed-password");
        when(userRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        User admin = adminService.createAdmin("New", "Admin", "admin2@test.com", "Secret@123");

        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("hashed-password", admin.getPassword());
        assertEquals("admin2@test.com", admin.getEmail());
    }

    @Test(expected = BadRequestException.class)
    public void testCreateAdmin_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByEmail("admin2@test.com")).thenReturn(true);
        adminService.createAdmin("New", "Admin", "admin2@test.com", "Secret@123");
    }

    // ---------- deleteUser ----------

    @Test
    public void testDeleteUser_Success_DeletesById() {
        when(userRepository.existsById(1L)).thenReturn(true);

        adminService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testDeleteUser_UserNotFound_ThrowsException() {
        when(userRepository.existsById(99L)).thenReturn(false);
        adminService.deleteUser(99L);
    }

    // ---------- generateReport ----------

    @Test
    public void testGenerateReport_CountsUsersVacanciesAndApplications() {
        List<User> users = Arrays.asList(
            newUser(1L, Role.JOB_SEEKER, true),
            newUser(2L, Role.JOB_SEEKER, true),
            newUser(3L, Role.EMPLOYER, false),
            newUser(4L, Role.ADMIN, true));
        when(userRepository.count()).thenReturn(4L);
        when(userRepository.findAll()).thenReturn(users);
        when(vacancyRepository.count()).thenReturn(3L);
        when(vacancyRepository.findByStatus(VacancyStatus.OPEN)).thenReturn(Arrays.asList(new Vacancy(), new Vacancy()));
        when(vacancyRepository.findByStatus(VacancyStatus.CLOSED)).thenReturn(Arrays.asList(new Vacancy()));
        when(applicationRepository.count()).thenReturn(5L);
        when(applicationRepository.countByStatus(ApplicationStatus.PENDING)).thenReturn(3L);
        when(applicationRepository.countByStatus(ApplicationStatus.ACCEPTED)).thenReturn(1L);
        when(applicationRepository.countByStatus(ApplicationStatus.REJECTED)).thenReturn(1L);

        Map<String, Object> report = adminService.generateReport();

        assertEquals(4L, num(report, "totalUsers"));
        assertEquals(2L, num(report, "totalJobSeekers"));
        assertEquals(1L, num(report, "totalEmployers"));
        assertEquals(1L, num(report, "totalAdmins"));
        assertEquals(3L, num(report, "activeUsers"));
        assertEquals(3L, num(report, "totalVacancies"));
        assertEquals(2L, num(report, "openVacancies"));
        assertEquals(1L, num(report, "closedVacancies"));
        assertEquals(5L, num(report, "totalApplications"));
        assertEquals(3L, num(report, "pendingApplications"));
        assertEquals(1L, num(report, "acceptedApplications"));
        assertEquals(1L, num(report, "rejectedApplications"));
    }

    @Test
    public void testGenerateReport_EmptySystem_AllCountsAreZero() {
        // Mockito returns 0 / empty lists by default, so nothing needs stubbing

        Map<String, Object> report = adminService.generateReport();

        assertEquals(12, report.size());
        for (Map.Entry<String, Object> entry : report.entrySet()) {
            assertEquals(entry.getKey() + " should be 0", 0L, ((Number) entry.getValue()).longValue());
        }
    }
}

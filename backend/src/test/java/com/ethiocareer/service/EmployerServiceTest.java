package com.ethiocareer.service;

import com.ethiocareer.dto.CompanyProfileRequest;
import com.ethiocareer.entity.EmployerProfile;
import com.ethiocareer.entity.Role;
import com.ethiocareer.entity.User;
import com.ethiocareer.controller.ResourceNotFoundException;
import com.ethiocareer.repository.EmployerProfileRepository;
import com.ethiocareer.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EmployerServiceTest {

    @InjectMocks private EmployerService employerService;
    @Mock private UserRepository userRepository;
    @Mock private EmployerProfileRepository employerProfileRepository;

    private User employer;
    private EmployerProfile profile;

    @Before
    public void setUp() {
        employer = new User();
        employer.setId(2L);
        employer.setEmail("employer@test.com");
        employer.setFirstName("Acme");
        employer.setLastName("Corp");
        employer.setRole(Role.EMPLOYER);

        profile = new EmployerProfile();
        profile.setUser(employer);
        profile.setCompanyName("Acme Corp");
    }

    // ---------- getProfile ----------

    @Test
    public void testGetProfile_Success() {
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.of(profile));

        EmployerProfile result = employerService.getProfile("employer@test.com");

        assertEquals("Acme Corp", result.getCompanyName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetProfile_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        employerService.getProfile("nobody@test.com");
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetProfile_ProfileNotFound_ThrowsException() {
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.empty());
        employerService.getProfile("employer@test.com");
    }

    // ---------- updateProfile ----------

    @Test
    public void testUpdateProfile_SetsProvidedFields() {
        CompanyProfileRequest req = new CompanyProfileRequest();
        req.setCompanyName("New Name");
        req.setIndustry("Technology");
        req.setLocation("Addis Ababa");
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.of(profile));
        when(employerProfileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        EmployerProfile result = employerService.updateProfile("employer@test.com", req);

        assertEquals("New Name", result.getCompanyName());
        assertEquals("Technology", result.getIndustry());
        assertEquals("Addis Ababa", result.getLocation());
    }

    @Test
    public void testUpdateProfile_NullFieldsKeepExistingValues() {
        profile.setWebsite("acme.com");
        CompanyProfileRequest req = new CompanyProfileRequest();
        req.setIndustry("Finance");
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.of(profile));
        when(employerProfileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        EmployerProfile result = employerService.updateProfile("employer@test.com", req);

        assertEquals("acme.com", result.getWebsite());
        assertEquals("Acme Corp", result.getCompanyName());
        assertEquals("Finance", result.getIndustry());
    }

    @Test
    public void testUpdateProfile_NoExistingProfile_CreatesNewOne() {
        CompanyProfileRequest req = new CompanyProfileRequest();
        req.setCompanyName("Fresh Co");
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.empty());
        when(employerProfileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        EmployerProfile result = employerService.updateProfile("employer@test.com", req);

        assertSame(employer, result.getUser());
        assertEquals("Fresh Co", result.getCompanyName());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testUpdateProfile_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        employerService.updateProfile("nobody@test.com", new CompanyProfileRequest());
    }
}

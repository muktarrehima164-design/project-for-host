package com.ethiocareer.service;

import com.ethiocareer.controller.ResourceNotFoundException;
import java.util.Collections;
import com.ethiocareer.dto.ApplicationRequest;
import com.ethiocareer.dto.ApplicationResponse;
import com.ethiocareer.dto.StatusUpdateRequest;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.BadRequestException;
import com.ethiocareer.controller.UnauthorizedException;
import com.ethiocareer.repository.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ApplicationServiceTest {

    @InjectMocks private ApplicationService applicationService;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private VacancyRepository vacancyRepository;
    @Mock private UserRepository userRepository;
    @Mock private JobSeekerProfileRepository jobSeekerProfileRepository;
    @Mock private EmployerProfileRepository employerProfileRepository;

    private User jobSeeker;
    private User employer;
    private Vacancy vacancy;
    private Application application;

    @Before
    public void setUp() {
        jobSeeker = new User(); jobSeeker.setId(1L); jobSeeker.setEmail("seeker@test.com");
        jobSeeker.setFirstName("Jane"); jobSeeker.setLastName("Doe"); jobSeeker.setRole(Role.JOB_SEEKER);

        employer = new User(); employer.setId(2L); employer.setEmail("employer@test.com");
        employer.setFirstName("Acme"); employer.setLastName("Corp"); employer.setRole(Role.EMPLOYER);

        vacancy = new Vacancy(); vacancy.setId(1L); vacancy.setTitle("Dev");
        vacancy.setStatus(VacancyStatus.OPEN); vacancy.setEmployer(employer);

        application = new Application(); application.setId(1L);
        application.setJobSeeker(jobSeeker); application.setVacancy(vacancy);
        application.setStatus(ApplicationStatus.PENDING);

        EmployerProfile ep = new EmployerProfile(); ep.setCompanyName("Acme Corp");
        when(employerProfileRepository.findByUser(employer)).thenReturn(Optional.of(ep));
        when(jobSeekerProfileRepository.findByUser(any())).thenReturn(Optional.empty());
    }

    @Test
    public void testApply_Success() {
        ApplicationRequest req = new ApplicationRequest(); req.setVacancyId(1L); req.setCoverLetter("I am interested");
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(jobSeeker));
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(applicationRepository.existsByJobSeekerAndVacancy(jobSeeker, vacancy)).thenReturn(false);
        when(applicationRepository.save(any())).thenReturn(application);

        ApplicationResponse resp = applicationService.apply("seeker@test.com", req);

        assertNotNull(resp);
        assertEquals("PENDING", resp.getStatus());
        verify(applicationRepository, times(1)).save(any());
    }

    @Test(expected = BadRequestException.class)
    public void testApply_ClosedVacancy_ThrowsException() {
        vacancy.setStatus(VacancyStatus.CLOSED);
        ApplicationRequest req = new ApplicationRequest(); req.setVacancyId(1L);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(jobSeeker));
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        applicationService.apply("seeker@test.com", req);
    }

    @Test(expected = BadRequestException.class)
    public void testApply_DuplicateApplication_ThrowsException() {
        ApplicationRequest req = new ApplicationRequest(); req.setVacancyId(1L);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(jobSeeker));
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(applicationRepository.existsByJobSeekerAndVacancy(jobSeeker, vacancy)).thenReturn(true);
        applicationService.apply("seeker@test.com", req);
    }

    @Test
    public void testGetMyApplications_ReturnsCorrectList() {
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(jobSeeker));
        when(applicationRepository.findByJobSeeker(jobSeeker)).thenReturn(Arrays.asList(application));

        List<ApplicationResponse> list = applicationService.getMyApplications("seeker@test.com");

        assertEquals(1, list.size());
    }

    @Test
    public void testUpdateStatus_Accept_Success() {
        StatusUpdateRequest req = new StatusUpdateRequest(); req.setStatus("ACCEPTED");
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse resp = applicationService.updateStatus(1L, "employer@test.com", req);

        assertEquals("ACCEPTED", resp.getStatus());
    }

    @Test
    public void testUpdateStatus_Reject_Success() {
        StatusUpdateRequest req = new StatusUpdateRequest(); req.setStatus("REJECTED");
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse resp = applicationService.updateStatus(1L, "employer@test.com", req);

        assertEquals("REJECTED", resp.getStatus());
    }

    @Test(expected = UnauthorizedException.class)
    public void testUpdateStatus_WrongEmployer_ThrowsException() {
        StatusUpdateRequest req = new StatusUpdateRequest(); req.setStatus("ACCEPTED");
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        applicationService.updateStatus(1L, "other@test.com", req);
    }

    @Test(expected = BadRequestException.class)
    public void testUpdateStatus_InvalidStatus_ThrowsException() {
        StatusUpdateRequest req = new StatusUpdateRequest(); req.setStatus("INVALID");
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        applicationService.updateStatus(1L, "employer@test.com", req);
    }

    @Test
    public void testGetMyApplications_NoApplications_ReturnsEmptyList() {
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(jobSeeker));
        when(applicationRepository.findByJobSeeker(jobSeeker)).thenReturn(Collections.emptyList());

        List<ApplicationResponse> list = applicationService.getMyApplications("seeker@test.com");

        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetMyApplications_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        applicationService.getMyApplications("nobody@test.com");
    }
}

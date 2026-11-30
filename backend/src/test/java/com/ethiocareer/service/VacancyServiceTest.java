package com.ethiocareer.service;

import java.util.Collections;
import com.ethiocareer.dto.VacancyRequest;
import com.ethiocareer.dto.VacancyResponse;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.ResourceNotFoundException;
import com.ethiocareer.controller.UnauthorizedException;
import com.ethiocareer.repository.EmployerProfileRepository;
import com.ethiocareer.repository.UserRepository;
import com.ethiocareer.repository.VacancyRepository;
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
public class VacancyServiceTest {

    @InjectMocks private VacancyService vacancyService;
    @Mock private VacancyRepository vacancyRepository;
    @Mock private UserRepository userRepository;
    @Mock private EmployerProfileRepository employerProfileRepository;

    private User employer;
    private Vacancy vacancy;
    private VacancyRequest request;

    @Before
    public void setUp() {
        employer = new User();
        employer.setId(1L);
        employer.setEmail("employer@test.com");
        employer.setFirstName("Acme");
        employer.setLastName("Corp");
        employer.setRole(Role.EMPLOYER);

        vacancy = new Vacancy();
        vacancy.setId(1L);
        vacancy.setTitle("Software Engineer");
        vacancy.setDescription("Build great software");
        vacancy.setEmployer(employer);
        vacancy.setStatus(VacancyStatus.OPEN);

        request = new VacancyRequest();
        request.setTitle("Software Engineer");
        request.setDescription("Build great software");
        request.setLocation("Addis Ababa");
        request.setCategory("Technology");
        request.setEmploymentType("Full-Time");

        EmployerProfile profile = new EmployerProfile();
        profile.setCompanyName("Acme Corp");
        when(employerProfileRepository.findByUser(any())).thenReturn(Optional.of(profile));
    }

    @Test
    public void testCreateVacancy_Success() {
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(vacancyRepository.save(any())).thenReturn(vacancy);

        VacancyResponse response = vacancyService.createVacancy("employer@test.com", request);

        assertNotNull(response);
        assertEquals("Software Engineer", response.getTitle());
        verify(vacancyRepository, times(1)).save(any());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testCreateVacancy_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        vacancyService.createVacancy("nobody@test.com", request);
    }

    @Test
    public void testUpdateVacancy_Success() {
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(vacancyRepository.save(any())).thenReturn(vacancy);
        request.setTitle("Senior Engineer");

        VacancyResponse response = vacancyService.updateVacancy(1L, "employer@test.com", request);

        assertNotNull(response);
        verify(vacancyRepository, times(1)).save(any());
    }

    @Test(expected = UnauthorizedException.class)
    public void testUpdateVacancy_WrongEmployer_ThrowsException() {
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        vacancyService.updateVacancy(1L, "other@test.com", request);
    }

    @Test
    public void testCloseVacancy_Success() {
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(vacancyRepository.save(any())).thenAnswer(inv -> { Vacancy v = inv.getArgument(0); return v; });

        VacancyResponse response = vacancyService.closeVacancy(1L, "employer@test.com");

        assertNotNull(response);
        assertEquals("CLOSED", response.getStatus());
    }

    @Test(expected = UnauthorizedException.class)
    public void testCloseVacancy_WrongEmployer_ThrowsException() {
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        vacancyService.closeVacancy(1L, "other@test.com");
    }

    @Test
    public void testGetEmployerVacancies_ReturnsCorrectList() {
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(vacancyRepository.findByEmployerId(1L)).thenReturn(Arrays.asList(vacancy));

        List<VacancyResponse> list = vacancyService.getEmployerVacancies("employer@test.com");

        assertEquals(1, list.size());
        assertEquals("Software Engineer", list.get(0).getTitle());
    }

    @Test
    public void testSearchPublicVacancies_ReturnsResults() {
        when(vacancyRepository.searchVacancies(anyString(), any(), any(), any()))
            .thenReturn(Arrays.asList(vacancy));

        List<VacancyResponse> results = vacancyService.searchPublicVacancies("Engineer", null, null, null);

        assertEquals(1, results.size());
    }

    @Test
    public void testGetEmployerVacancies_NoVacancies_ReturnsEmptyList() {
        when(userRepository.findByEmail("employer@test.com")).thenReturn(Optional.of(employer));
        when(vacancyRepository.findByEmployerId(1L)).thenReturn(Collections.emptyList());

        List<VacancyResponse> list = vacancyService.getEmployerVacancies("employer@test.com");

        assertTrue(list.isEmpty());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetEmployerVacancies_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        vacancyService.getEmployerVacancies("nobody@test.com");
    }

    @Test
    public void testSearchPublicVacancies_NoMatches_ReturnsEmptyList() {
        when(vacancyRepository.searchVacancies("xyz", "", "", "")).thenReturn(Collections.emptyList());

        List<VacancyResponse> results = vacancyService.searchPublicVacancies("xyz", null, null, null);

        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchPublicVacancies_NullFilters_UsesEmptyStrings() {
        when(vacancyRepository.searchVacancies("", "", "", "")).thenReturn(Arrays.asList(vacancy));

        List<VacancyResponse> results = vacancyService.searchPublicVacancies(null, null, null, null);

        assertEquals(1, results.size());
        verify(vacancyRepository).searchVacancies("", "", "", "");
    }

    @Test
    public void testSearchPublicVacancies_TrimsSpacesAroundKeyword() {
        when(vacancyRepository.searchVacancies("Engineer", "", "", "")).thenReturn(Arrays.asList(vacancy));

        List<VacancyResponse> results = vacancyService.searchPublicVacancies("  Engineer  ", null, null, null);

        assertEquals(1, results.size());
    }
}

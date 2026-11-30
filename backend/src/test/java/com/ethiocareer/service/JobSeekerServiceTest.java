package com.ethiocareer.service;

import com.ethiocareer.dto.ProfileUpdateRequest;
import com.ethiocareer.entity.JobSeekerProfile;
import com.ethiocareer.entity.Role;
import com.ethiocareer.entity.User;
import com.ethiocareer.controller.BadRequestException;
import com.ethiocareer.controller.ResourceNotFoundException;
import com.ethiocareer.repository.JobSeekerProfileRepository;
import com.ethiocareer.repository.UserRepository;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class JobSeekerServiceTest {

    @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

    @InjectMocks private JobSeekerService jobSeekerService;
    @Mock private UserRepository userRepository;
    @Mock private JobSeekerProfileRepository profileRepository;

    private User user;
    private JobSeekerProfile profile;

    @Before
    public void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("seeker@test.com");
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setRole(Role.JOB_SEEKER);

        profile = new JobSeekerProfile();
        profile.setUser(user);

        // The upload folder normally comes from application.properties; use a temporary folder in tests
        ReflectionTestUtils.setField(jobSeekerService, "uploadDir", tempFolder.getRoot().getAbsolutePath());
    }

    // ---------- getProfile ----------

    @Test
    public void testGetProfile_Success() {
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.of(profile));

        JobSeekerProfile result = jobSeekerService.getProfile("seeker@test.com");

        assertSame(profile, result);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetProfile_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        jobSeekerService.getProfile("nobody@test.com");
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetProfile_ProfileNotFound_ThrowsException() {
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.empty());
        jobSeekerService.getProfile("seeker@test.com");
    }

    // ---------- updateProfile ----------

    @Test
    public void testUpdateProfile_SetsProvidedFields() {
        ProfileUpdateRequest req = new ProfileUpdateRequest();
        req.setPhone("0911223344");
        req.setSkills("Java, SQL");
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.of(profile));
        when(profileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        JobSeekerProfile result = jobSeekerService.updateProfile("seeker@test.com", req);

        assertEquals("0911223344", result.getPhone());
        assertEquals("Java, SQL", result.getSkills());
    }

    @Test
    public void testUpdateProfile_NullFieldsKeepExistingValues() {
        profile.setBio("Old bio");
        ProfileUpdateRequest req = new ProfileUpdateRequest();
        req.setPhone("0911223344");
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.of(profile));
        when(profileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        JobSeekerProfile result = jobSeekerService.updateProfile("seeker@test.com", req);

        assertEquals("Old bio", result.getBio());
        assertEquals("0911223344", result.getPhone());
    }

    @Test
    public void testUpdateProfile_NoExistingProfile_CreatesNewOne() {
        ProfileUpdateRequest req = new ProfileUpdateRequest();
        req.setBio("New bio");
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.empty());
        when(profileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        JobSeekerProfile result = jobSeekerService.updateProfile("seeker@test.com", req);

        assertSame(user, result.getUser());
        assertEquals("New bio", result.getBio());
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testUpdateProfile_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        jobSeekerService.updateProfile("nobody@test.com", new ProfileUpdateRequest());
    }

    // ---------- uploadCv ----------

    @Test
    public void testUploadCv_ValidPdf_SavesFileAndProfile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", "pdf content".getBytes());
        when(userRepository.findByEmail("seeker@test.com")).thenReturn(Optional.of(user));
        when(profileRepository.findByUser(user)).thenReturn(Optional.of(profile));
        when(profileRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        JobSeekerProfile result = jobSeekerService.uploadCv("seeker@test.com", file);

        assertEquals("cv.pdf", result.getCvFileName());
        assertTrue(result.getCvFilePath().endsWith(".pdf"));
        assertTrue(new File(result.getCvFilePath()).exists());
    }

    @Test(expected = BadRequestException.class)
    public void testUploadCv_WrongFileType_ThrowsException() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.txt", "text/plain", "hello".getBytes());
        jobSeekerService.uploadCv("seeker@test.com", file);
    }

    @Test(expected = BadRequestException.class)
    public void testUploadCv_NoContentType_ThrowsException() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv", null, "hello".getBytes());
        jobSeekerService.uploadCv("seeker@test.com", file);
    }

    @Test(expected = BadRequestException.class)
    public void testUploadCv_FileLargerThan10MB_ThrowsException() throws Exception {
        byte[] tooBig = new byte[10 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", tooBig);
        jobSeekerService.uploadCv("seeker@test.com", file);
    }

    // ---------- getProfileById ----------

    @Test
    public void testGetProfileById_Success() {
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));

        JobSeekerProfile result = jobSeekerService.getProfileById(1L);

        assertSame(profile, result);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void testGetProfileById_NotFound_ThrowsException() {
        when(profileRepository.findByUserId(99L)).thenReturn(Optional.empty());
        jobSeekerService.getProfileById(99L);
    }
}

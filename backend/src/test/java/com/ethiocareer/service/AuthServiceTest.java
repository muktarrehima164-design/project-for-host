package com.ethiocareer.service;

import com.ethiocareer.dto.AuthResponse;
import com.ethiocareer.dto.LoginRequest;
import com.ethiocareer.dto.RegisterRequest;
import com.ethiocareer.entity.Role;
import com.ethiocareer.entity.User;
import com.ethiocareer.controller.BadRequestException;
import com.ethiocareer.repository.EmployerProfileRepository;
import com.ethiocareer.repository.JobSeekerProfileRepository;
import com.ethiocareer.repository.UserRepository;
import com.ethiocareer.security.JwtTokenProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AuthServiceTest {

    @InjectMocks private AuthService authService;
    @Mock private UserRepository userRepository;
    @Mock private JobSeekerProfileRepository jobSeekerProfileRepository;
    @Mock private EmployerProfileRepository employerProfileRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;

    private RegisterRequest registerRequest;
    private User savedUser;

    @Before
    public void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("John");
        registerRequest.setLastName("Doe");
        registerRequest.setEmail("john@test.com");
        registerRequest.setPassword("password123");
        registerRequest.setRole("JOB_SEEKER");

        savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setEmail("john@test.com");
        savedUser.setRole(Role.JOB_SEEKER);
    }

    @Test
    public void testRegister_Success() {
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenProvider.generateToken(auth)).thenReturn("jwt-token");
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(savedUser));

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("john@test.com", response.getEmail());
        assertEquals("JOB_SEEKER", response.getRole());
        verify(jobSeekerProfileRepository, times(1)).save(any());
    }

    @Test(expected = BadRequestException.class)
    public void testRegister_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);
        authService.register(registerRequest);
    }

    @Test(expected = BadRequestException.class)
    public void testRegister_AdminRole_ThrowsException() {
        registerRequest.setRole("ADMIN");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        authService.register(registerRequest);
    }

    @Test(expected = BadRequestException.class)
    public void testRegister_InvalidRole_ThrowsException() {
        registerRequest.setRole("INVALID_ROLE");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        authService.register(registerRequest);
    }

    @Test
    public void testRegister_Employer_CreatesEmployerProfile() {
        registerRequest.setRole("EMPLOYER");
        User employerUser = new User();
        employerUser.setId(2L);
        employerUser.setEmail("john@test.com");
        employerUser.setRole(Role.EMPLOYER);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any())).thenReturn(employerUser);
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenProvider.generateToken(auth)).thenReturn("token");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(employerUser));

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        verify(employerProfileRepository, times(1)).save(any());
    }

    @Test
    public void testLogin_Success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("john@test.com");
        loginRequest.setPassword("password123");
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenProvider.generateToken(auth)).thenReturn("jwt-token");
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(savedUser));

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
    }

    @Test(expected = BadCredentialsException.class)
    public void testLogin_WrongCredentials_ThrowsException() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("john@test.com");
        loginRequest.setPassword("wrong");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        authService.login(loginRequest);
    }
}
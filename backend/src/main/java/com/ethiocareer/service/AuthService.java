package com.ethiocareer.service;
import com.ethiocareer.dto.*;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.BadRequestException;
import com.ethiocareer.repository.*;
import com.ethiocareer.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    @Autowired private UserRepository userRepository;
    @Autowired private JobSeekerProfileRepository jobSeekerProfileRepository;
    @Autowired private EmployerProfileRepository employerProfileRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new BadRequestException("Email already in use: " + req.getEmail());
        Role role;
        try { role = Role.valueOf(req.getRole().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BadRequestException("Invalid role. Use JOB_SEEKER or EMPLOYER"); }
        if (role == Role.ADMIN) throw new BadRequestException("Cannot self-register as ADMIN");
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(role);
        user = userRepository.save(user);
        if (role == Role.JOB_SEEKER) {
            JobSeekerProfile p = new JobSeekerProfile(); p.setUser(user);
            jobSeekerProfileRepository.save(p);
        } else {
            EmployerProfile p = new EmployerProfile(); p.setUser(user);
            employerProfileRepository.save(p);
        }
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        String token = tokenProvider.generateToken(auth);
        return new AuthResponse(token, user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole().name(), user.getId());
    }

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        String token = tokenProvider.generateToken(auth);
        User user = userRepository.findByEmail(req.getEmail()).orElseThrow();
        return new AuthResponse(token, user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole().name(), user.getId());
    }
}

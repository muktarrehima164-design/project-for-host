package com.ethiocareer.service;
import com.ethiocareer.dto.*;
import com.ethiocareer.entity.*;
import com.ethiocareer.controller.*;
import com.ethiocareer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private VacancyRepository vacancyRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private JobSeekerProfileRepository jobSeekerProfileRepository;
    @Autowired private EmployerProfileRepository employerProfileRepository;

    private String getCvPath(User jobSeeker) {
        return jobSeekerProfileRepository.findByUser(jobSeeker).map(JobSeekerProfile::getCvFilePath).orElse(null);
    }
    private String getCompanyName(User employer) {
        return employerProfileRepository.findByUser(employer)
            .map(p -> p.getCompanyName() != null ? p.getCompanyName() : employer.getFirstName())
            .orElse(employer.getFirstName());
    }

    @Transactional
    public ApplicationResponse apply(String jobSeekerEmail, ApplicationRequest req) {
        User jobSeeker = userRepository.findByEmail(jobSeekerEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Vacancy vacancy = vacancyRepository.findById(req.getVacancyId()).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        if (vacancy.getStatus() == VacancyStatus.CLOSED) throw new BadRequestException("This vacancy is closed");
        if (applicationRepository.existsByJobSeekerAndVacancy(jobSeeker, vacancy)) throw new BadRequestException("Already applied for this vacancy");
        Application app = new Application();
        app.setJobSeeker(jobSeeker); app.setVacancy(vacancy); app.setCoverLetter(req.getCoverLetter());
        app = applicationRepository.save(app);
        return ApplicationResponse.from(app, getCompanyName(vacancy.getEmployer()), getCvPath(jobSeeker));
    }

    public List<ApplicationResponse> getMyApplications(String jobSeekerEmail) {
        User jobSeeker = userRepository.findByEmail(jobSeekerEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return applicationRepository.findByJobSeeker(jobSeeker).stream()
            .map(a -> ApplicationResponse.from(a, getCompanyName(a.getVacancy().getEmployer()), getCvPath(jobSeeker)))
            .collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForVacancy(Long vacancyId, String employerEmail) {
        Vacancy vacancy = vacancyRepository.findById(vacancyId).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        if (!vacancy.getEmployer().getEmail().equals(employerEmail)) throw new UnauthorizedException("Not your vacancy");
        String company = getCompanyName(vacancy.getEmployer());
        return applicationRepository.findByVacancy(vacancy).stream()
            .map(a -> ApplicationResponse.from(a, company, getCvPath(a.getJobSeeker())))
            .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse updateStatus(Long appId, String employerEmail, StatusUpdateRequest req) {
        Application app = applicationRepository.findById(appId).orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getVacancy().getEmployer().getEmail().equals(employerEmail)) throw new UnauthorizedException("Not authorized");
        try { app.setStatus(ApplicationStatus.valueOf(req.getStatus().toUpperCase())); }
        catch (IllegalArgumentException e) { throw new BadRequestException("Invalid status. Use PENDING, ACCEPTED, or REJECTED"); }
        app = applicationRepository.save(app);
        return ApplicationResponse.from(app, getCompanyName(app.getVacancy().getEmployer()), getCvPath(app.getJobSeeker()));
    }

    public ApplicationResponse getApplicationById(Long appId, String email) {
        Application app = applicationRepository.findById(appId).orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        boolean isJobSeeker = app.getJobSeeker().getEmail().equals(email);
        boolean isEmployer = app.getVacancy().getEmployer().getEmail().equals(email);
        if (!isJobSeeker && !isEmployer) throw new UnauthorizedException("Not authorized");
        return ApplicationResponse.from(app, getCompanyName(app.getVacancy().getEmployer()), getCvPath(app.getJobSeeker()));
    }

    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll().stream()
            .map(a -> ApplicationResponse.from(a, getCompanyName(a.getVacancy().getEmployer()), getCvPath(a.getJobSeeker())))
            .collect(Collectors.toList());
    }
}

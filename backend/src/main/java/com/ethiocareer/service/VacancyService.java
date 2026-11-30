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
public class VacancyService {
    @Autowired private VacancyRepository vacancyRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private EmployerProfileRepository employerProfileRepository;

    private String getCompanyName(User employer) {
        return employerProfileRepository.findByUser(employer)
            .map(p -> p.getCompanyName() != null ? p.getCompanyName() : employer.getFirstName() + " " + employer.getLastName())
            .orElse(employer.getFirstName() + " " + employer.getLastName());
    }

    @Transactional
    public VacancyResponse createVacancy(String employerEmail, VacancyRequest req) {
        User employer = userRepository.findByEmail(employerEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Vacancy v = new Vacancy();
        v.setEmployer(employer); v.setTitle(req.getTitle()); v.setDescription(req.getDescription());
        v.setRequirements(req.getRequirements()); v.setLocation(req.getLocation()); v.setCategory(req.getCategory());
        v.setEmploymentType(req.getEmploymentType()); v.setSalaryRange(req.getSalaryRange()); v.setDeadline(req.getDeadline());
        v = vacancyRepository.save(v);
        return VacancyResponse.from(v, getCompanyName(employer));
    }

    @Transactional
    public VacancyResponse updateVacancy(Long id, String employerEmail, VacancyRequest req) {
        Vacancy v = vacancyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        if (!v.getEmployer().getEmail().equals(employerEmail)) throw new UnauthorizedException("Not your vacancy");
        if (req.getTitle() != null) v.setTitle(req.getTitle());
        if (req.getDescription() != null) v.setDescription(req.getDescription());
        if (req.getRequirements() != null) v.setRequirements(req.getRequirements());
        if (req.getLocation() != null) v.setLocation(req.getLocation());
        if (req.getCategory() != null) v.setCategory(req.getCategory());
        if (req.getEmploymentType() != null) v.setEmploymentType(req.getEmploymentType());
        if (req.getSalaryRange() != null) v.setSalaryRange(req.getSalaryRange());
        if (req.getDeadline() != null) v.setDeadline(req.getDeadline());
        v = vacancyRepository.save(v);
        return VacancyResponse.from(v, getCompanyName(v.getEmployer()));
    }

    @Transactional
    public VacancyResponse closeVacancy(Long id, String employerEmail) {
        Vacancy v = vacancyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        if (!v.getEmployer().getEmail().equals(employerEmail)) throw new UnauthorizedException("Not your vacancy");
        v.setStatus(VacancyStatus.CLOSED);
        v = vacancyRepository.save(v);
        return VacancyResponse.from(v, getCompanyName(v.getEmployer()));
    }

    public List<VacancyResponse> getEmployerVacancies(String employerEmail) {
        User employer = userRepository.findByEmail(employerEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String company = getCompanyName(employer);
        return vacancyRepository.findByEmployerId(employer.getId()).stream()
            .map(v -> VacancyResponse.from(v, company)).collect(Collectors.toList());
    }

    private String blankIfNull(String value) {
        return value == null ? "" : value.trim();
    }

    public List<VacancyResponse> searchPublicVacancies(String keyword, String location, String category, String employmentType) {
        return vacancyRepository.searchVacancies(blankIfNull(keyword), blankIfNull(location), blankIfNull(category), blankIfNull(employmentType)).stream()
            .map(v -> VacancyResponse.from(v, getCompanyName(v.getEmployer()))).collect(Collectors.toList());
    }

    public List<VacancyResponse> getAllOpenVacancies() {
        return vacancyRepository.findByStatus(VacancyStatus.OPEN).stream()
            .map(v -> VacancyResponse.from(v, getCompanyName(v.getEmployer()))).collect(Collectors.toList());
    }

    public VacancyResponse getVacancyById(Long id) {
        Vacancy v = vacancyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        return VacancyResponse.from(v, getCompanyName(v.getEmployer()));
    }

    public List<VacancyResponse> getAllVacancies() {
        return vacancyRepository.findAll().stream()
            .map(v -> VacancyResponse.from(v, getCompanyName(v.getEmployer()))).collect(Collectors.toList());
    }

    @Transactional
    public void deleteVacancy(Long id) {
        if (!vacancyRepository.existsById(id)) throw new ResourceNotFoundException("Vacancy not found");
        vacancyRepository.deleteById(id);
    }
}

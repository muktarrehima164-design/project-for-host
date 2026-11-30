package com.ethiocareer.controller;
import com.ethiocareer.dto.*;
import com.ethiocareer.service.VacancyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vacancies")
public class VacancyController {
    @Autowired private VacancyService vacancyService;

    @GetMapping("/search")
    public ResponseEntity<List<VacancyResponse>> search(
            @RequestParam(required=false) String keyword,
            @RequestParam(required=false) String location,
            @RequestParam(required=false) String category,
            @RequestParam(required=false) String employmentType) {
        return ResponseEntity.ok(vacancyService.searchPublicVacancies(keyword, location, category, employmentType));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<VacancyResponse> getPublicVacancy(@PathVariable Long id) {
        return ResponseEntity.ok(vacancyService.getVacancyById(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VacancyResponse> getVacancy(@PathVariable Long id) {
        return ResponseEntity.ok(vacancyService.getVacancyById(id));
    }

    @PostMapping("/employer")
    public ResponseEntity<VacancyResponse> create(@AuthenticationPrincipal UserDetails u, @Valid @RequestBody VacancyRequest req) {
        return ResponseEntity.ok(vacancyService.createVacancy(u.getUsername(), req));
    }

    @PutMapping("/employer/{id}")
    public ResponseEntity<VacancyResponse> update(@PathVariable Long id, @AuthenticationPrincipal UserDetails u, @RequestBody VacancyRequest req) {
        return ResponseEntity.ok(vacancyService.updateVacancy(id, u.getUsername(), req));
    }

    @PatchMapping("/employer/{id}/close")
    public ResponseEntity<VacancyResponse> close(@PathVariable Long id, @AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(vacancyService.closeVacancy(id, u.getUsername()));
    }

    @GetMapping("/employer/my")
    public ResponseEntity<List<VacancyResponse>> myVacancies(@AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(vacancyService.getEmployerVacancies(u.getUsername()));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> adminDelete(@PathVariable Long id) {
        vacancyService.deleteVacancy(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<VacancyResponse>> adminAll() {
        return ResponseEntity.ok(vacancyService.getAllVacancies());
    }
}

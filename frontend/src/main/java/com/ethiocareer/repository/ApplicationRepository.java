package com.ethiocareer.repository;
import com.ethiocareer.entity.Application;
import com.ethiocareer.entity.User;
import com.ethiocareer.entity.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobSeeker(User jobSeeker);
    List<Application> findByVacancy(Vacancy vacancy);
    Optional<Application> findByJobSeekerAndVacancy(User jobSeeker, Vacancy vacancy);
    boolean existsByJobSeekerAndVacancy(User jobSeeker, Vacancy vacancy);
    long countByStatus(com.ethiocareer.entity.ApplicationStatus status);
    long countByVacancyEmployerId(Long employerId);
}

package com.ethiocareer.repository;
import com.ethiocareer.entity.Vacancy;
import com.ethiocareer.entity.VacancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    List<Vacancy> findByEmployerId(Long employerId);
    List<Vacancy> findByStatus(VacancyStatus status);
    @Query("SELECT v FROM Vacancy v WHERE v.status = 'OPEN' AND (:keyword = '' OR LOWER(v.title) LIKE LOWER(CONCAT('%',:keyword,'%')) OR LOWER(v.description) LIKE LOWER(CONCAT('%',:keyword,'%'))) AND (:location = '' OR LOWER(v.location) LIKE LOWER(CONCAT('%',:location,'%'))) AND (:category = '' OR LOWER(v.category) LIKE LOWER(CONCAT('%',:category,'%'))) AND (:employmentType = '' OR LOWER(v.employmentType) LIKE LOWER(CONCAT('%',:employmentType,'%')))")
    List<Vacancy> searchVacancies(@Param("keyword") String keyword, @Param("location") String location, @Param("category") String category, @Param("employmentType") String employmentType);
}

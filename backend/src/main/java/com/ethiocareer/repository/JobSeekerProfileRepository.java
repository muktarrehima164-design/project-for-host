package com.ethiocareer.repository;
import com.ethiocareer.entity.JobSeekerProfile;
import com.ethiocareer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, Long> {
    Optional<JobSeekerProfile> findByUser(User user);
    Optional<JobSeekerProfile> findByUserId(Long userId);
}

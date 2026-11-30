package com.ethiocareer.repository;
import com.ethiocareer.entity.EmployerProfile;
import com.ethiocareer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Long> {
    Optional<EmployerProfile> findByUser(User user);
    Optional<EmployerProfile> findByUserId(Long userId);
}

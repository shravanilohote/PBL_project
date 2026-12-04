package com.campusride.repository;

import com.campusride.model.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
    Optional<Administrator> findByEmailIgnoreCase(String email);
    Optional<Administrator> findByStaffCodeIgnoreCase(String staffCode);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByStaffCodeIgnoreCase(String staffCode);
}

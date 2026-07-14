package com.hospital.repository;

import com.hospital.model.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // --- NEW: Dynamic Search Query ---
    // The "IS NULL" logic allows a parameter to be completely ignored if the user leaves it blank!
    @Query("SELECT d FROM Doctor d WHERE " +
            "(:name IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:department IS NULL OR d.department = :department)")
    Page<Doctor> searchDoctors(@Param("name") String name, @Param("department") String department, Pageable pageable);

    Doctor findByUserId(Long userId);
}
package com.hospital.registration.repository;

import com.hospital.registration.domain.Patient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
  List<Patient> findByUserIdOrderByIdDesc(Long userId);

  Optional<Patient> findByIdAndUserId(Long id, Long userId);
}

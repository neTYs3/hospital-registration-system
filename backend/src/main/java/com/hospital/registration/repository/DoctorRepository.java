package com.hospital.registration.repository;

import com.hospital.registration.domain.Doctor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
  List<Doctor> findByDepartmentIdOrderByIdAsc(Long departmentId);

  List<Doctor> findByNameContainingOrDepartmentNameContainingOrderByIdAsc(
      String doctorKeyword, String departmentKeyword);
}

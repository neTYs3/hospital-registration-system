package com.hospital.registration.repository;

import com.hospital.registration.domain.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
  List<Department> findByNameContainingOrderByIdAsc(String keyword);
}

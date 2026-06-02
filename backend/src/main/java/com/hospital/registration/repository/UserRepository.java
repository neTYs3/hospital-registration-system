package com.hospital.registration.repository;

import com.hospital.registration.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByAccount(String account);

  boolean existsByAccount(String account);
}

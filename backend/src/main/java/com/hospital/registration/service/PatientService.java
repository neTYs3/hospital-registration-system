package com.hospital.registration.service;

import com.hospital.registration.common.ApiException;
import com.hospital.registration.domain.Patient;
import com.hospital.registration.domain.User;
import com.hospital.registration.dto.PatientDtos.PatientRequest;
import com.hospital.registration.dto.PatientDtos.PatientResponse;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {
  private final PatientRepository patientRepository;
  private final UserRepository userRepository;

  public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
    this.patientRepository = patientRepository;
    this.userRepository = userRepository;
  }

  public List<PatientResponse> list(Long userId) {
    return patientRepository.findByUserIdOrderByIdDesc(userId).stream()
        .map(Mapper::toPatient)
        .toList();
  }

  @Transactional
  public PatientResponse create(Long userId, PatientRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));
    // 就诊人绑定到当前账号，后续预约会再次校验 patientId 和 userId 的归属关系。
    Patient patient = new Patient();
    patient.setUser(user);
    patient.setName(request.name());
    patient.setIdCard(request.idCard());
    patient.setPhone(request.phone());
    return Mapper.toPatient(patientRepository.save(patient));
  }
}

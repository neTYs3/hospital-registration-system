package com.hospital.registration.controller;

import com.hospital.registration.dto.PatientDtos.PatientRequest;
import com.hospital.registration.dto.PatientDtos.PatientResponse;
import com.hospital.registration.service.PatientService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}/patients")
public class PatientController {
  private final PatientService patientService;

  public PatientController(PatientService patientService) {
    this.patientService = patientService;
  }

  @GetMapping
  public List<PatientResponse> list(@PathVariable Long userId) {
    return patientService.list(userId);
  }

  @PostMapping
  public PatientResponse create(
      @PathVariable Long userId, @Valid @RequestBody PatientRequest request) {
    return patientService.create(userId, request);
  }
}

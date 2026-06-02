package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;

public class PatientDtos {
  public record PatientRequest(
      @NotBlank String name, @NotBlank String idCard, @NotBlank String phone) {}

  public record PatientResponse(Long id, String name, String idCard, String phone) {}
}

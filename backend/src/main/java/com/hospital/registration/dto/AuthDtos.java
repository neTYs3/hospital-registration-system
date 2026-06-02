package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
  public record AuthRequest(@NotBlank String account, @NotBlank String password) {}

  public record UserResponse(Long id, String account, String role) {}
}

package com.hospital.registration.controller;

import com.hospital.registration.dto.AuthDtos.AuthRequest;
import com.hospital.registration.dto.AuthDtos.UserResponse;
import com.hospital.registration.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public UserResponse register(@Valid @RequestBody AuthRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  public UserResponse login(@Valid @RequestBody AuthRequest request) {
    return authService.login(request);
  }
}

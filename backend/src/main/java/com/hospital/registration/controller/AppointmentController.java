package com.hospital.registration.controller;

import com.hospital.registration.dto.AppointmentDtos.AppointmentRequest;
import com.hospital.registration.dto.AppointmentDtos.AppointmentResponse;
import com.hospital.registration.service.AppointmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {
  private final AppointmentService appointmentService;

  public AppointmentController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
  }

  @PostMapping("/appointments")
  public AppointmentResponse create(@Valid @RequestBody AppointmentRequest request) {
    // 提交预约的核心入口，具体业务校验和并发控制放在 Service 层。
    return appointmentService.create(request);
  }

  @GetMapping("/users/{userId}/appointments")
  public List<AppointmentResponse> list(@PathVariable Long userId) {
    return appointmentService.list(userId);
  }

  @PostMapping("/users/{userId}/appointments/{appointmentId}/cancel")
  public AppointmentResponse cancel(@PathVariable Long userId, @PathVariable Long appointmentId) {
    // 取消预约会校验预约归属、状态和 30 分钟取消规则。
    return appointmentService.cancel(userId, appointmentId);
  }
}

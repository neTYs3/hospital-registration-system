package com.hospital.registration.dto;

import com.hospital.registration.domain.enums.AppointmentStatus;
import com.hospital.registration.domain.enums.SchedulePeriod;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AppointmentDtos {
  public record AppointmentRequest(
      @NotNull Long userId, @NotNull Long patientId, @NotNull Long scheduleId) {}

  public record AppointmentResponse(
      Long id,
      String appointmentNo,
      Long patientId,
      String patientName,
      Long departmentId,
      String departmentName,
      Long doctorId,
      String doctorName,
      LocalDate appointmentDate,
      SchedulePeriod period,
      AppointmentStatus status,
      Boolean notificationSent,
      LocalDateTime createdAt,
      Boolean cancellable) {}
}

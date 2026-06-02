package com.hospital.registration.dto;

import com.hospital.registration.domain.enums.SchedulePeriod;
import com.hospital.registration.domain.enums.ScheduleStatus;
import java.time.LocalDate;

public class CatalogDtos {
  public record DepartmentResponse(Long id, String name, String description) {}

  public record DoctorResponse(
      Long id,
      Long departmentId,
      String departmentName,
      String name,
      String title,
      String specialty,
      String introduction) {}

  public record ScheduleResponse(
      Long id,
      Long doctorId,
      LocalDate scheduleDate,
      SchedulePeriod period,
      Integer totalCount,
      Integer availableCount,
      ScheduleStatus status) {}
}

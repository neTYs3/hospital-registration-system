package com.hospital.registration.dto;

import java.time.LocalDate;
import java.util.List;

public class StatsDtos {
  public record DailyAppointmentStat(LocalDate date, Long count) {}

  public record HotDepartmentStat(Long departmentId, String departmentName, Long count) {}

  public record AdminStatsResponse(
      Long totalAppointments,
      Long pendingAppointments,
      List<DailyAppointmentStat> dailyAppointments,
      List<HotDepartmentStat> hotDepartments) {}
}

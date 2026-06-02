package com.hospital.registration.dto;

import com.hospital.registration.domain.enums.SchedulePeriod;
import com.hospital.registration.domain.enums.ScheduleStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AdminDtos {
  public record ScheduleManageRequest(
      @NotNull Long adminUserId,
      @NotNull Long doctorId,
      @NotNull @FutureOrPresent LocalDate scheduleDate,
      @NotNull SchedulePeriod period,
      @NotNull @Min(0) Integer totalCount,
      @NotNull ScheduleStatus status) {}
}

package com.hospital.registration.domain;

import com.hospital.registration.domain.enums.SchedulePeriod;
import com.hospital.registration.domain.enums.ScheduleStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
    name = "schedules",
    // 同一医生同一天同一时段只能有一条排班记录。
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_schedule_doctor_date_period",
            columnNames = {"doctor_id", "schedule_date", "period"}),
    indexes = @Index(name = "idx_schedules_doctor_date", columnList = "doctor_id,schedule_date"))
public class Schedule {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "doctor_id")
  private Doctor doctor;

  @Column(name = "schedule_date", nullable = false)
  private LocalDate scheduleDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private SchedulePeriod period;

  @Column(nullable = false)
  private Integer totalCount;

  // 剩余号源会被预约和取消流程修改，是并发控制的核心字段。
  @Column(nullable = false)
  private Integer availableCount;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ScheduleStatus status = ScheduleStatus.AVAILABLE;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Doctor getDoctor() {
    return doctor;
  }

  public void setDoctor(Doctor doctor) {
    this.doctor = doctor;
  }

  public LocalDate getScheduleDate() {
    return scheduleDate;
  }

  public void setScheduleDate(LocalDate scheduleDate) {
    this.scheduleDate = scheduleDate;
  }

  public SchedulePeriod getPeriod() {
    return period;
  }

  public void setPeriod(SchedulePeriod period) {
    this.period = period;
  }

  public Integer getTotalCount() {
    return totalCount;
  }

  public void setTotalCount(Integer totalCount) {
    this.totalCount = totalCount;
  }

  public Integer getAvailableCount() {
    return availableCount;
  }

  public void setAvailableCount(Integer availableCount) {
    this.availableCount = availableCount;
  }

  public ScheduleStatus getStatus() {
    return status;
  }

  public void setStatus(ScheduleStatus status) {
    this.status = status;
  }
}

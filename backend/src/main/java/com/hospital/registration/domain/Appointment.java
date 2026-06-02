package com.hospital.registration.domain;

import com.hospital.registration.domain.enums.AppointmentStatus;
import com.hospital.registration.domain.enums.SchedulePeriod;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "appointments",
    uniqueConstraints = {
      // 预约号面向患者展示，必须全局唯一。
      @UniqueConstraint(name = "uk_appointment_no", columnNames = "appointment_no"),
      // active_flag 为 1 时表示有效预约；取消后置空，使患者之后可以重新预约同科室同日期。
      @UniqueConstraint(
          name = "uk_patient_department_date_active",
          columnNames = {"patient_id", "department_id", "appointment_date", "active_flag"})
    },
    indexes = {
      @Index(name = "idx_appointments_user", columnList = "user_id"),
      @Index(name = "idx_appointments_schedule", columnList = "schedule_id")
    })
public class Appointment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "appointment_no", nullable = false, unique = true, length = 32)
  private String appointmentNo;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "patient_id")
  private Patient patient;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "department_id")
  private Department department;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "doctor_id")
  private Doctor doctor;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "schedule_id")
  private Schedule schedule;

  @Column(name = "appointment_date", nullable = false)
  private LocalDate appointmentDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private SchedulePeriod period;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private AppointmentStatus status = AppointmentStatus.PENDING;

  // 模拟预约成功后已经发送短信/邮件通知。
  @Column(nullable = false)
  private Boolean notificationSent = true;

  @Column(name = "active_flag")
  private Integer activeFlag = 1;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();

  private LocalDateTime cancelledAt;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getAppointmentNo() {
    return appointmentNo;
  }

  public void setAppointmentNo(String appointmentNo) {
    this.appointmentNo = appointmentNo;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Patient getPatient() {
    return patient;
  }

  public void setPatient(Patient patient) {
    this.patient = patient;
  }

  public Department getDepartment() {
    return department;
  }

  public void setDepartment(Department department) {
    this.department = department;
  }

  public Doctor getDoctor() {
    return doctor;
  }

  public void setDoctor(Doctor doctor) {
    this.doctor = doctor;
  }

  public Schedule getSchedule() {
    return schedule;
  }

  public void setSchedule(Schedule schedule) {
    this.schedule = schedule;
  }

  public LocalDate getAppointmentDate() {
    return appointmentDate;
  }

  public void setAppointmentDate(LocalDate appointmentDate) {
    this.appointmentDate = appointmentDate;
  }

  public SchedulePeriod getPeriod() {
    return period;
  }

  public void setPeriod(SchedulePeriod period) {
    this.period = period;
  }

  public AppointmentStatus getStatus() {
    return status;
  }

  public void setStatus(AppointmentStatus status) {
    this.status = status;
  }

  public Boolean getNotificationSent() {
    return notificationSent;
  }

  public void setNotificationSent(Boolean notificationSent) {
    this.notificationSent = notificationSent;
  }

  public Integer getActiveFlag() {
    return activeFlag;
  }

  public void setActiveFlag(Integer activeFlag) {
    this.activeFlag = activeFlag;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getCancelledAt() {
    return cancelledAt;
  }

  public void setCancelledAt(LocalDateTime cancelledAt) {
    this.cancelledAt = cancelledAt;
  }
}

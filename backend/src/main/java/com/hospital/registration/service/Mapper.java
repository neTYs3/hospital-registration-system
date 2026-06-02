package com.hospital.registration.service;

import com.hospital.registration.domain.*;
import com.hospital.registration.dto.AppointmentDtos.AppointmentResponse;
import com.hospital.registration.dto.AuthDtos.UserResponse;
import com.hospital.registration.dto.CatalogDtos.*;
import com.hospital.registration.dto.PatientDtos.PatientResponse;
import java.time.LocalDateTime;

public class Mapper {
  private Mapper() {}

  public static UserResponse toUser(User user) {
    return new UserResponse(user.getId(), user.getAccount(), user.getRole());
  }

  public static PatientResponse toPatient(Patient patient) {
    return new PatientResponse(
        patient.getId(), patient.getName(), patient.getIdCard(), patient.getPhone());
  }

  public static DepartmentResponse toDepartment(Department department) {
    return new DepartmentResponse(
        department.getId(), department.getName(), department.getDescription());
  }

  public static DoctorResponse toDoctor(Doctor doctor) {
    return new DoctorResponse(
        doctor.getId(),
        doctor.getDepartment().getId(),
        doctor.getDepartment().getName(),
        doctor.getName(),
        doctor.getTitle(),
        doctor.getSpecialty(),
        doctor.getIntroduction());
  }

  public static ScheduleResponse toSchedule(Schedule schedule) {
    return new ScheduleResponse(
        schedule.getId(),
        schedule.getDoctor().getId(),
        schedule.getScheduleDate(),
        schedule.getPeriod(),
        schedule.getTotalCount(),
        schedule.getAvailableCount(),
        schedule.getStatus());
  }

  public static AppointmentResponse toAppointment(Appointment appointment) {
    boolean cancellable =
        appointment.getStatus().name().equals("PENDING")
            && appointment.getCreatedAt().plusMinutes(30).isAfter(LocalDateTime.now());
    return new AppointmentResponse(
        appointment.getId(),
        appointment.getAppointmentNo(),
        appointment.getPatient().getId(),
        appointment.getPatient().getName(),
        appointment.getDepartment().getId(),
        appointment.getDepartment().getName(),
        appointment.getDoctor().getId(),
        appointment.getDoctor().getName(),
        appointment.getAppointmentDate(),
        appointment.getPeriod(),
        appointment.getStatus(),
        appointment.getNotificationSent(),
        appointment.getCreatedAt(),
        cancellable);
  }
}

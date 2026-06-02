package com.hospital.registration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospital.registration.domain.*;
import com.hospital.registration.domain.enums.SchedulePeriod;
import com.hospital.registration.domain.enums.ScheduleStatus;
import com.hospital.registration.dto.AppointmentDtos.AppointmentRequest;
import com.hospital.registration.repository.*;
import com.hospital.registration.service.AppointmentService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentServiceTest {
  @Autowired AppointmentService appointmentService;
  @Autowired UserRepository userRepository;
  @Autowired PatientRepository patientRepository;
  @Autowired DepartmentRepository departmentRepository;
  @Autowired DoctorRepository doctorRepository;
  @Autowired ScheduleRepository scheduleRepository;
  @Autowired AppointmentRepository appointmentRepository;

  private User user;
  private Patient patient;
  private Schedule schedule;

  @BeforeEach
  void setUp() {
    appointmentRepository.deleteAll();
    scheduleRepository.deleteAll();
    doctorRepository.deleteAll();
    departmentRepository.deleteAll();
    patientRepository.deleteAll();
    userRepository.deleteAll();

    user = new User();
    user.setAccount("test@example.com");
    user.setPassword("123456");
    user = userRepository.save(user);

    patient = new Patient();
    patient.setUser(user);
    patient.setName("张三");
    patient.setIdCard("440100199001011234");
    patient.setPhone("13800138000");
    patient = patientRepository.save(patient);

    Department department = new Department();
    department.setName("内科");
    department = departmentRepository.save(department);

    Doctor doctor = new Doctor();
    doctor.setDepartment(department);
    doctor.setName("王医生");
    doctor.setTitle("主任医师");
    doctor = doctorRepository.save(doctor);

    schedule = new Schedule();
    schedule.setDoctor(doctor);
    schedule.setScheduleDate(LocalDate.now().plusDays(1));
    schedule.setPeriod(SchedulePeriod.MORNING);
    schedule.setTotalCount(1);
    schedule.setAvailableCount(1);
    schedule.setStatus(ScheduleStatus.AVAILABLE);
    schedule = scheduleRepository.save(schedule);
  }

  @Test
  void createAppointmentConsumesLastQuota() {
    var response =
        appointmentService.create(
            new AppointmentRequest(user.getId(), patient.getId(), schedule.getId()));

    Schedule updated = scheduleRepository.findById(schedule.getId()).orElseThrow();
    assertThat(response.appointmentNo()).startsWith("REG");
    assertThat(response.notificationSent()).isTrue();
    assertThat(updated.getAvailableCount()).isZero();
    assertThat(updated.getStatus()).isEqualTo(ScheduleStatus.FULL);
  }

  @Test
  void duplicateAppointmentSamePatientDepartmentDateIsRejected() {
    appointmentService.create(
        new AppointmentRequest(user.getId(), patient.getId(), schedule.getId()));

    assertThatThrownBy(
            () ->
                appointmentService.create(
                    new AppointmentRequest(user.getId(), patient.getId(), schedule.getId())))
        .hasMessageContaining("已约满");
  }

  @Test
  void cancelAppointmentRestoresQuota() {
    var created =
        appointmentService.create(
            new AppointmentRequest(user.getId(), patient.getId(), schedule.getId()));

    var cancelled = appointmentService.cancel(user.getId(), created.id());

    Schedule updated = scheduleRepository.findById(schedule.getId()).orElseThrow();
    assertThat(cancelled.status().name()).isEqualTo("CANCELLED");
    assertThat(updated.getAvailableCount()).isEqualTo(1);
    assertThat(updated.getStatus()).isEqualTo(ScheduleStatus.AVAILABLE);
  }
}

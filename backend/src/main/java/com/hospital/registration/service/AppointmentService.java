package com.hospital.registration.service;

import com.hospital.registration.common.ApiException;
import com.hospital.registration.domain.Appointment;
import com.hospital.registration.domain.Patient;
import com.hospital.registration.domain.Schedule;
import com.hospital.registration.domain.enums.AppointmentStatus;
import com.hospital.registration.domain.enums.ScheduleStatus;
import com.hospital.registration.dto.AppointmentDtos.AppointmentRequest;
import com.hospital.registration.dto.AppointmentDtos.AppointmentResponse;
import com.hospital.registration.repository.AppointmentRepository;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.repository.ScheduleRepository;
import com.hospital.registration.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
  private final AppointmentRepository appointmentRepository;
  private final PatientRepository patientRepository;
  private final ScheduleRepository scheduleRepository;
  private final UserRepository userRepository;

  public AppointmentService(
      AppointmentRepository appointmentRepository,
      PatientRepository patientRepository,
      ScheduleRepository scheduleRepository,
      UserRepository userRepository) {
    this.appointmentRepository = appointmentRepository;
    this.patientRepository = patientRepository;
    this.scheduleRepository = scheduleRepository;
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public List<AppointmentResponse> list(Long userId) {
    return appointmentRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
        .map(Mapper::toAppointment)
        .toList();
  }

  @Transactional
  public AppointmentResponse create(AppointmentRequest request) {
    var user =
        userRepository
            .findById(request.userId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));
    // 不能只按 patientId 查询，必须确认就诊人属于当前账号，防止越权替别人挂号。
    Patient patient =
        patientRepository
            .findByIdAndUserId(request.patientId(), request.userId())
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "就诊人不属于当前用户"));
    // 对号源记录加悲观写锁，保证“检查剩余号源”和“扣减号源”在并发下仍然是原子操作。
    Schedule schedule =
        scheduleRepository
            .findForUpdate(request.scheduleId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "号源不存在"));

    if (schedule.getStatus() == ScheduleStatus.CLOSED) {
      throw new ApiException(HttpStatus.CONFLICT, "该号源已停诊");
    }
    if (schedule.getAvailableCount() <= 0 || schedule.getStatus() == ScheduleStatus.FULL) {
      throw new ApiException(HttpStatus.CONFLICT, "该号源已约满");
    }
    Long departmentId = schedule.getDoctor().getDepartment().getId();
    // 医疗场景规则：同一就诊人同一科室同一天只能保留一条待就诊预约。
    if (appointmentRepository.existsByPatientIdAndDepartmentIdAndAppointmentDateAndStatus(
        patient.getId(), departmentId, schedule.getScheduleDate(), AppointmentStatus.PENDING)) {
      throw new ApiException(HttpStatus.CONFLICT, "同一就诊人同一科室同一天只能预约一次");
    }

    schedule.setAvailableCount(schedule.getAvailableCount() - 1);
    if (schedule.getAvailableCount() == 0) {
      schedule.setStatus(ScheduleStatus.FULL);
    }

    Appointment appointment = new Appointment();
    appointment.setAppointmentNo(generateAppointmentNo());
    appointment.setUser(user);
    appointment.setPatient(patient);
    appointment.setDepartment(schedule.getDoctor().getDepartment());
    appointment.setDoctor(schedule.getDoctor());
    appointment.setSchedule(schedule);
    appointment.setAppointmentDate(schedule.getScheduleDate());
    appointment.setPeriod(schedule.getPeriod());
    appointment.setNotificationSent(true);
    return Mapper.toAppointment(appointmentRepository.save(appointment));
  }

  @Transactional
  public AppointmentResponse cancel(Long userId, Long appointmentId) {
    Appointment appointment =
        appointmentRepository
            .findByIdAndUserId(appointmentId, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "预约记录不存在"));
    if (appointment.getStatus() != AppointmentStatus.PENDING) {
      throw new ApiException(HttpStatus.CONFLICT, "只有待就诊预约可以取消");
    }
    if (appointment.getCreatedAt().plusMinutes(30).isBefore(LocalDateTime.now())) {
      throw new ApiException(HttpStatus.CONFLICT, "预约已超过30分钟，不能取消");
    }
    // 取消预约和恢复号源放在同一个事务中，避免预约状态和号源数量不一致。
    appointment.setStatus(AppointmentStatus.CANCELLED);
    appointment.setActiveFlag(null);
    appointment.setCancelledAt(LocalDateTime.now());
    Schedule schedule =
        scheduleRepository
            .findForUpdate(appointment.getSchedule().getId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "号源不存在"));
    schedule.setAvailableCount(schedule.getAvailableCount() + 1);
    schedule.setStatus(ScheduleStatus.AVAILABLE);
    return Mapper.toAppointment(appointment);
  }

  private String generateAppointmentNo() {
    // REG + 日期 + 随机后缀，数据库唯一约束会兜底防重复。
    String day = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    return "REG" + day + suffix;
  }
}

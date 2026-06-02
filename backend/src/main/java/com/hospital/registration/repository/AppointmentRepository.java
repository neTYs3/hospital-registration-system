package com.hospital.registration.repository;

import com.hospital.registration.domain.Appointment;
import com.hospital.registration.domain.enums.AppointmentStatus;
import com.hospital.registration.dto.StatsDtos.DailyAppointmentStat;
import com.hospital.registration.dto.StatsDtos.HotDepartmentStat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
  List<Appointment> findByUserIdOrderByCreatedAtDesc(Long userId);

  Optional<Appointment> findByIdAndUserId(Long id, Long userId);

  // 判断患者在同一科室同一天是否已有待就诊预约，用于防止重复占号。
  boolean existsByPatientIdAndDepartmentIdAndAppointmentDateAndStatus(
      Long patientId, Long departmentId, LocalDate appointmentDate, AppointmentStatus status);

  long countByStatus(AppointmentStatus status);

  // 管理员统计面板：按就诊日期统计预约量。
  @Query(
      """
select new com.hospital.registration.dto.StatsDtos$DailyAppointmentStat(a.appointmentDate, count(a.id))
from Appointment a
group by a.appointmentDate
order by a.appointmentDate desc
""")
  List<DailyAppointmentStat> countDailyAppointments();

  // 管理员统计面板：统计预约量最高的科室。
  @Query(
      """
select new com.hospital.registration.dto.StatsDtos$HotDepartmentStat(d.id, d.name, count(a.id))
from Appointment a join a.department d
group by d.id, d.name
order by count(a.id) desc
""")
  List<HotDepartmentStat> countHotDepartments();
}

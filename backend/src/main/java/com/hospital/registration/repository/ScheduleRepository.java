package com.hospital.registration.repository;

import com.hospital.registration.domain.Schedule;
import com.hospital.registration.domain.enums.SchedulePeriod;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
  List<Schedule> findByDoctorIdAndScheduleDateBetweenOrderByScheduleDateAscPeriodAsc(
      Long doctorId, LocalDate start, LocalDate end);

  // 预约和取消都会修改号源数量，查询时加悲观写锁，避免并发请求把同一号源超卖。
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Schedule s where s.id = :id")
  Optional<Schedule> findForUpdate(@Param("id") Long id);

  Optional<Schedule> findByDoctorIdAndScheduleDateAndPeriod(
      Long doctorId, LocalDate scheduleDate, SchedulePeriod period);
}

package com.hospital.registration.service;

import com.hospital.registration.common.ApiException;
import com.hospital.registration.domain.Schedule;
import com.hospital.registration.domain.enums.ScheduleStatus;
import com.hospital.registration.dto.AdminDtos.ScheduleManageRequest;
import com.hospital.registration.dto.CatalogDtos.DepartmentResponse;
import com.hospital.registration.dto.CatalogDtos.DoctorResponse;
import com.hospital.registration.dto.CatalogDtos.ScheduleResponse;
import com.hospital.registration.repository.DepartmentRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.ScheduleRepository;
import com.hospital.registration.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
  private final DepartmentRepository departmentRepository;
  private final DoctorRepository doctorRepository;
  private final ScheduleRepository scheduleRepository;
  private final UserRepository userRepository;

  public CatalogService(
      DepartmentRepository departmentRepository,
      DoctorRepository doctorRepository,
      ScheduleRepository scheduleRepository,
      UserRepository userRepository) {
    this.departmentRepository = departmentRepository;
    this.doctorRepository = doctorRepository;
    this.scheduleRepository = scheduleRepository;
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public List<DepartmentResponse> departments(String keyword) {
    var list =
        keyword == null || keyword.isBlank()
            ? departmentRepository.findAll()
            : departmentRepository.findByNameContainingOrderByIdAsc(keyword);
    return list.stream().map(Mapper::toDepartment).toList();
  }

  @Transactional(readOnly = true)
  public List<DoctorResponse> doctors(Long departmentId, String keyword) {
    var list =
        keyword != null && !keyword.isBlank()
            ? doctorRepository.findByNameContainingOrDepartmentNameContainingOrderByIdAsc(
                keyword, keyword)
            : doctorRepository.findByDepartmentIdOrderByIdAsc(departmentId);
    return list.stream().map(Mapper::toDoctor).toList();
  }

  @Transactional(readOnly = true)
  public List<DoctorResponse> searchDoctors(String keyword) {
    // 全局医生搜索用于支持“按医生姓名搜索”，不要求用户先选择科室。
    var list =
        keyword == null || keyword.isBlank()
            ? doctorRepository.findAll()
            : doctorRepository.findByNameContainingOrDepartmentNameContainingOrderByIdAsc(
                keyword, keyword);
    return list.stream().map(Mapper::toDoctor).toList();
  }

  @Transactional(readOnly = true)
  public List<ScheduleResponse> schedules(Long doctorId) {
    // 患者端只展示从明天开始的未来 7 天号源。
    LocalDate start = LocalDate.now().plusDays(1);
    LocalDate end = start.plusDays(6);
    return scheduleRepository
        .findByDoctorIdAndScheduleDateBetweenOrderByScheduleDateAscPeriodAsc(doctorId, start, end)
        .stream()
        .map(Mapper::toSchedule)
        .toList();
  }

  @Transactional
  public ScheduleResponse manageSchedule(ScheduleManageRequest request) {
    var admin =
        userRepository
            .findById(request.adminUserId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Admin user not found"));
    // 管理员接口必须在后端校验角色，前端隐藏按钮只能改善体验，不能作为权限控制。
    if (!"ADMIN".equals(admin.getRole())) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Only admin users can manage schedules");
    }
    var doctor =
        doctorRepository
            .findById(request.doctorId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor not found"));
    Schedule schedule =
        scheduleRepository
            .findByDoctorIdAndScheduleDateAndPeriod(
                request.doctorId(), request.scheduleDate(), request.period())
            .orElseGet(Schedule::new);
    if (schedule.getId() == null) {
      schedule.setDoctor(doctor);
      schedule.setScheduleDate(request.scheduleDate());
      schedule.setPeriod(request.period());
    }
    schedule.setTotalCount(request.totalCount());
    // 停诊时剩余号源为 0；重新开放时按管理员设置的总号源重置。
    schedule.setAvailableCount(
        request.status() == ScheduleStatus.CLOSED ? 0 : request.totalCount());
    schedule.setStatus(
        request.totalCount() == 0 && request.status() == ScheduleStatus.AVAILABLE
            ? ScheduleStatus.FULL
            : request.status());
    return Mapper.toSchedule(scheduleRepository.save(schedule));
  }
}

package com.hospital.registration.service;

import com.hospital.registration.common.ApiException;
import com.hospital.registration.domain.enums.AppointmentStatus;
import com.hospital.registration.dto.StatsDtos.AdminStatsResponse;
import com.hospital.registration.repository.AppointmentRepository;
import com.hospital.registration.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
  private final UserRepository userRepository;
  private final AppointmentRepository appointmentRepository;

  public AdminService(UserRepository userRepository, AppointmentRepository appointmentRepository) {
    this.userRepository = userRepository;
    this.appointmentRepository = appointmentRepository;
  }

  @Transactional(readOnly = true)
  public AdminStatsResponse stats(Long adminUserId) {
    var admin =
        userRepository
            .findById(adminUserId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Admin user not found"));
    // 统计数据属于管理功能，直接调用接口时也必须校验管理员角色。
    if (!"ADMIN".equals(admin.getRole())) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Only admin users can view statistics");
    }
    return new AdminStatsResponse(
        appointmentRepository.count(),
        appointmentRepository.countByStatus(AppointmentStatus.PENDING),
        appointmentRepository.countDailyAppointments().stream().limit(7).toList(),
        appointmentRepository.countHotDepartments().stream().limit(5).toList());
  }
}

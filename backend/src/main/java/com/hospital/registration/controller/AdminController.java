package com.hospital.registration.controller;

import com.hospital.registration.dto.AdminDtos.ScheduleManageRequest;
import com.hospital.registration.dto.CatalogDtos.ScheduleResponse;
import com.hospital.registration.dto.StatsDtos.AdminStatsResponse;
import com.hospital.registration.service.AdminService;
import com.hospital.registration.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final CatalogService catalogService;
  private final AdminService adminService;

  public AdminController(CatalogService catalogService, AdminService adminService) {
    this.catalogService = catalogService;
    this.adminService = adminService;
  }

  @PutMapping("/schedules")
  public ScheduleResponse manageSchedule(@Valid @RequestBody ScheduleManageRequest request) {
    return catalogService.manageSchedule(request);
  }

  @GetMapping("/stats")
  public AdminStatsResponse stats(@RequestParam Long adminUserId) {
    return adminService.stats(adminUserId);
  }
}

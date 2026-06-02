package com.hospital.registration.controller;

import com.hospital.registration.dto.CatalogDtos.DepartmentResponse;
import com.hospital.registration.dto.CatalogDtos.DoctorResponse;
import com.hospital.registration.dto.CatalogDtos.ScheduleResponse;
import com.hospital.registration.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogController {
  private final CatalogService catalogService;

  public CatalogController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping("/departments")
  public List<DepartmentResponse> departments(@RequestParam(required = false) String keyword) {
    return catalogService.departments(keyword);
  }

  @GetMapping("/departments/{departmentId}/doctors")
  public List<DoctorResponse> doctors(
      @PathVariable Long departmentId, @RequestParam(required = false) String keyword) {
    return catalogService.doctors(departmentId, keyword);
  }

  @GetMapping("/doctors")
  public List<DoctorResponse> searchDoctors(@RequestParam(required = false) String keyword) {
    return catalogService.searchDoctors(keyword);
  }

  @GetMapping("/doctors/{doctorId}/schedules")
  public List<ScheduleResponse> schedules(@PathVariable Long doctorId) {
    return catalogService.schedules(doctorId);
  }
}

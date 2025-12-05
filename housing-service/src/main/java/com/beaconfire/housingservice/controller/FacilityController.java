package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.FacilityDto;
import com.beaconfire.housingservice.dto.FacilityReportDetailDto;
import com.beaconfire.housingservice.request.CommentRequest;
import com.beaconfire.housingservice.request.ReportRequest;
import com.beaconfire.housingservice.service.HousingService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/facility")
public class FacilityController {

  private final HousingService housingService;

  public FacilityController(HousingService housingService) {
    this.housingService = housingService;
  }

  @GetMapping("/report/{houseId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<Page<?>> getReports(
      @PathVariable Integer houseId,
      @RequestParam(defaultValue = "0") Integer page,
      Authentication authentication) {
    Page<?> response = housingService.getFacilityReportsByHouseId(houseId, page, authentication);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/report/detail/{reportId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<FacilityReportDetailDto> getReportDetail(
      @PathVariable Integer reportId, Authentication authentication) {
    FacilityReportDetailDto response = housingService.getReportDetail(reportId, authentication);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/report/{facilityId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE')")
  public ResponseEntity<FacilityReportDetailDto> createReport(
      @PathVariable Integer facilityId,
      @Valid @RequestBody ReportRequest reportRequest,
      Authentication authentication) {
    FacilityReportDetailDto response =
        housingService.createReport(facilityId, reportRequest, authentication);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/comment/{reportId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<FacilityReportDetailDto.CommentDto> createComment(
      @PathVariable Integer reportId,
      @Valid @RequestBody CommentRequest commentRequest,
      Authentication authentication) {
    FacilityReportDetailDto.CommentDto response =
        housingService.createComment(reportId, commentRequest, authentication);
    return ResponseEntity.ok(response);
  }

  @PutMapping("/comment/{id}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<FacilityReportDetailDto.CommentDto> updateComment(
      @PathVariable Integer id,
      @Valid @RequestBody CommentRequest commentRequest,
      Authentication authentication) {
    FacilityReportDetailDto.CommentDto response =
        housingService.updateComment(id, commentRequest, authentication);
    return ResponseEntity.ok(response);
  }

  @GetMapping("{houseId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<FacilityDto> getFacilityInformation(
      @PathVariable Integer houseId, Authentication authentication) {
    FacilityDto response = housingService.getFacilityInformation(houseId, authentication);
    return ResponseEntity.ok(response);
  }

  @PutMapping("/report/proceed/{reportId}")
  @PreAuthorize("hasAnyAuthority('HR')")
  public ResponseEntity<FacilityReportDetailDto> proceedReportStatus(
      @PathVariable Integer reportId, Authentication authentication) {
    FacilityReportDetailDto response = housingService.proceedReportStatus(reportId, authentication);
    return ResponseEntity.ok(response);
  }
}

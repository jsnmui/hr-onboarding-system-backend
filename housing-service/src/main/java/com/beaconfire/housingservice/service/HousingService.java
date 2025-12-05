package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.*;
import com.beaconfire.housingservice.entity.*;
import com.beaconfire.housingservice.exception.*;
import com.beaconfire.housingservice.repository.*;
import com.beaconfire.housingservice.request.CommentRequest;
import com.beaconfire.housingservice.request.HouseRequest;
import com.beaconfire.housingservice.request.ReportRequest;
import com.beaconfire.housingservice.response.ServiceResponse;
import com.beaconfire.housingservice.service.util.Util;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HousingService {

  private final Integer PAGE_SIZE = 5;

  private final FacilityRepository facilityRepo;
  private final FacilityReportRepository reportRepo;
  private final FacilityReportDetailRepository commentRepo;
  private final HouseRepository houseRepo;
  private final EmployeeRepository employeeRepo;
  private final LandlordRepository landlordRepo;

  public HousingService(
      FacilityRepository facilityRepository,
      FacilityReportRepository reportRepository,
      FacilityReportDetailRepository commentRepo,
      HouseRepository houseRepo,
      EmployeeRepository employeeRepo,
      LandlordRepository landlordRepo) {
    this.facilityRepo = facilityRepository;
    this.reportRepo = reportRepository;
    this.commentRepo = commentRepo;
    this.houseRepo = houseRepo;
    this.employeeRepo = employeeRepo;
    this.landlordRepo = landlordRepo;
  }

  public Page<?> getFacilityReportsByHouseId(
      Integer houseId, Integer page, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("createDate").descending());

    // HR can view all facility reports
    if (role.equals("HR")) {
      return reportRepo
          .findAll(pageable)
          .map(
              r ->
                  new FacilityReportHrDto(
                      r.getId(), r.getTitle(), r.getCreateDate(), r.getStatus()));
    }

    // Employees only show list of their own reports based on their houseIds
    List<Employee> employees = employeeRepo.findAllByUserId(userId);

    boolean ownHouse = employees.stream().anyMatch(e -> e.getHouseId().equals(houseId));
    if (!ownHouse) {
      throw new UnauthorizedException("You do not have access to this house");
    }

    // Get all facilities in this house
    List<Facility> facilities = facilityRepo.findByHouseId(houseId);
    List<Integer> facilityIds =
        facilities.stream().map(Facility::getId).collect(Collectors.toList());

    List<String> employeeIds =
        employees.stream()
            .filter(e -> e.getHouseId().equals(houseId))
            .map(e -> e.getId().toString())
            .collect(Collectors.toList());

    // Get and return all reports in this facility by employeeId
    return reportRepo
        .findByFacilityIdInAndEmployeeIdIn(facilityIds, employeeIds, pageable)
        .map(r -> new FacilityReportDto(r.getId(), r.getTitle(), r.getDescription()));
  }

  public FacilityReportDetailDto getReportDetail(Integer reportId, Authentication authentication) {
    FacilityReport report =
        reportRepo.findById(reportId).orElseThrow(() -> new ReportNotFoundException(reportId));

    List<FacilityReportDetail> details = commentRepo.findByFacilityReportId(reportId);

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    if (!role.equals("HR")) {
      // Employees can only access details of their own reports
      List<Employee> employees = employeeRepo.findAllByUserId(userId);
      boolean ownReport =
          employees.stream().anyMatch(e -> e.getId().toString().equals(report.getEmployeeId()));
      if (!ownReport) {
        throw new UnauthorizedException("You do not have access to this report");
      }
    }

    Employee reportEmp =
        employeeRepo
            .findById(new ObjectId(report.getEmployeeId()))
            .orElseThrow(() -> new EmployeeNotFoundException(report.getEmployeeId()));

    String reportCreateBy =
        reportEmp.getPreferredName() != null && !reportEmp.getPreferredName().isEmpty()
            ? reportEmp.getPreferredName()
            : reportEmp.getFirstName();

    FacilityReportDetailDto dto = new FacilityReportDetailDto();
    dto.setTitle(report.getTitle());
    dto.setDescription(report.getDescription());
    dto.setStatus(report.getStatus());
    dto.setCreatedBy(reportCreateBy);
    dto.setReportDate(report.getCreateDate());

    List<FacilityReportDetailDto.CommentDto> commentDTOs =
        details.stream()
            .map(
                detail -> {
                  String employeeId = detail.getEmployeeId();
                  String commentCreateBy;
                  // Skip createBy search if comment created by HR
                  if (!employeeId.equals("HR")) {
                    Employee commentEmp =
                        employeeRepo
                            .findById(new ObjectId(detail.getEmployeeId()))
                            .orElseThrow(
                                () -> new EmployeeNotFoundException(detail.getEmployeeId()));

                    commentCreateBy =
                        commentEmp.getPreferredName() != null
                                && !commentEmp.getPreferredName().isEmpty()
                            ? commentEmp.getPreferredName()
                            : commentEmp.getFirstName();
                  } else {
                    commentCreateBy = "HR";
                  }

                  FacilityReportDetailDto.CommentDto c = new FacilityReportDetailDto.CommentDto();
                  c.setId(detail.getId());
                  c.setDescription(detail.getComment());
                  c.setCreatedBy(commentCreateBy);

                  // If modified, show new time stamp
                  c.setCommentDate(
                      Optional.ofNullable(detail.getLastModificationDate())
                          .orElse(detail.getCreateDate()));
                  return c;
                })
            .collect(Collectors.toList());

    dto.setComments(commentDTOs);
    return dto;
  }

  public FacilityReportDetailDto createReport(
      Integer facilityId, ReportRequest reportRequest, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    if (role.equals("HR")) {
      throw new UnauthorizedException("You do not have access to create reports");
    }

    Facility facility =
        facilityRepo
            .findById(facilityId)
            .orElseThrow(() -> new FacilityNotFoundException(facilityId));

    Integer houseId = facility.getHouseId();

    Employee employee =
        employeeRepo
            .findByUserIdAndHouseId(userId, houseId)
            .orElseThrow(() -> new UnauthorizedException("You do not have access to this house"));

    FacilityReport report = new FacilityReport();
    report.setFacilityId(facilityId);
    report.setEmployeeId(employee.getId().toString());
    report.setTitle(reportRequest.getTitle());
    report.setDescription(reportRequest.getDescription());
    report.setCreateDate(new Date());
    report.setStatus("Open");
    FacilityReport savedReport = reportRepo.save(report);

    // Get employee info from MongoDB
    Employee emp =
        employeeRepo
            .findById(new ObjectId(savedReport.getEmployeeId()))
            .orElseThrow(() -> new EmployeeNotFoundException(savedReport.getEmployeeId()));

    return getFacilityReportDetailDto(emp, savedReport);
  }

  private static FacilityReportDetailDto getFacilityReportDetailDto(
      Employee emp, FacilityReport savedReport) {
    String createdBy =
        emp.getPreferredName() != null && !emp.getPreferredName().isEmpty()
            ? emp.getPreferredName()
            : emp.getFirstName();

    FacilityReportDetailDto dto = new FacilityReportDetailDto();
    dto.setTitle(savedReport.getTitle());
    dto.setDescription(savedReport.getDescription());
    dto.setStatus(savedReport.getStatus());
    dto.setCreatedBy(createdBy);
    dto.setReportDate(savedReport.getCreateDate());
    // init comment with an empty list
    dto.setComments(Collections.emptyList());
    return dto;
  }

  public FacilityReportDetailDto.CommentDto createComment(
      Integer reportId, CommentRequest commentRequest, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    // Find house ID the user commenting on
    FacilityReport report =
        reportRepo.findById(reportId).orElseThrow(() -> new ReportNotFoundException(reportId));

    Facility facility = report.getFacility();
    if (facility == null) {
      throw new FacilityNotFoundException(reportId);
    }
    Integer houseId = facility.getHouseId();

    String employeeId;
    String createdBy;
    if (role.equals("HR")) {
      // Set employeeId to HR for HR-created comments
      employeeId = "HR";
      createdBy = "HR";
    } else {
      // For employee, find their employee id
      Employee employee =
          employeeRepo
              .findByUserIdAndHouseId(userId, houseId)
              .orElseThrow(() -> new UnauthorizedException("You do not have access to this house"));
      employeeId = employee.getId().toString();
      createdBy =
          employee.getPreferredName() != null && !employee.getPreferredName().isEmpty()
              ? employee.getPreferredName()
              : employee.getFirstName();

      if (!Objects.equals(report.getEmployeeId(), employeeId)) {
        throw new NoCommentPermissionException("Cannot comment on other employee's report");
      }
    }

    if (employeeId.isEmpty()) {
      throw new UnauthorizedException("You do not have access to create comments");
    }

    FacilityReportDetail detail = new FacilityReportDetail();
    detail.setFacilityReportId(reportId);
    detail.setEmployeeId(employeeId);
    detail.setComment(commentRequest.getComment());
    detail.setCreateDate(new Date());
    FacilityReportDetail savedDetail = commentRepo.save(detail);

    // Build DTO
    FacilityReportDetailDto.CommentDto dto = new FacilityReportDetailDto.CommentDto();
    dto.setId(savedDetail.getId());
    dto.setDescription(commentRequest.getComment());
    dto.setCreatedBy(createdBy);
    dto.setCommentDate(new Date());
    return dto;
  }

  public FacilityReportDetailDto.CommentDto updateComment(
      Integer id, CommentRequest commentRequest, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    FacilityReportDetail detail =
        commentRepo.findById(id).orElseThrow(() -> new CommentNotFoundException(id));

    // Find house ID the user commenting on
    FacilityReport report =
        reportRepo
            .findById(detail.getFacilityReportId())
            .orElseThrow(() -> new ReportNotFoundException(detail.getFacilityReportId()));

    Facility facility = report.getFacility();
    if (facility == null) {
      throw new FacilityNotFoundException(detail.getFacilityReportId());
    }
    Integer houseId = facility.getHouseId();

    String createdBy;
    if (role.equals("HR")) {
      if (!detail.getEmployeeId().equals("HR")) {
        throw new NoCommentPermissionException("As an HR, cannot edit employee's comment");
      }
      createdBy = "HR";
    } else {
      // For employee, find their employee id with current house id
      Employee employee =
          employeeRepo
              .findByUserIdAndHouseId(userId, houseId)
              .orElseThrow(() -> new UnauthorizedException("You do not have access to this house"));
      String employeeId = employee.getId().toString();
      if (!detail.getEmployeeId().equals(employeeId)) {
        throw new NoCommentPermissionException("Cannot edit other's comment");
      }
      createdBy =
          employee.getPreferredName() != null && !employee.getPreferredName().isEmpty()
              ? employee.getPreferredName()
              : employee.getFirstName();
    }

    detail.setComment(commentRequest.getComment());
    detail.setLastModificationDate(new Date());
    commentRepo.save(detail);

    // Build DTO
    FacilityReportDetailDto.CommentDto dto = new FacilityReportDetailDto.CommentDto();
    dto.setId(detail.getId());
    dto.setDescription(commentRequest.getComment());
    dto.setCreatedBy(createdBy);
    dto.setCommentDate(new Date());
    return dto;
  }

  public Object getHouseDetail(Integer houseId, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);

    House house =
        houseRepo.findById(houseId).orElseThrow(() -> new HouseNotFoundException(houseId));
    List<Employee> employees = employeeRepo.findByHouseId(houseId);

    // HR gets address, number of employees and landlord information
    if (role.equals("HR")) {
      Landlord landlord = house.getLandlord();

      HouseDetailHrDto.LandlordDto landlordDto = new HouseDetailHrDto.LandlordDto();
      landlordDto.setName(landlord.getFirstName() + " " + landlord.getLastName());
      landlordDto.setPhone(landlord.getCellPhone());
      landlordDto.setEmail(landlord.getEmail());

      List<HouseDetailHrDto.EmployeeHrInfo> employeeDtoList = new ArrayList<>();
      for (Employee employee : employees) {
        employeeDtoList.add(
            new HouseDetailHrDto.EmployeeHrInfo(
                employee.getUserId(),
                employee.getPreferredName() != null && !employee.getPreferredName().isEmpty()
                    ? employee.getPreferredName()
                    : employee.getFirstName(),
                employee.getCellPhone(),
                employee.getEmail()));
      }

      HouseDetailHrDto hrDto = new HouseDetailHrDto();
      hrDto.setId(house.getId());
      hrDto.setAddress(house.getAddress());
      hrDto.setNumberOfEmployees(employees.size());
      hrDto.setLandlord(landlordDto);
      hrDto.setEmployees(employeeDtoList);
      return hrDto;
    }

    // Employee needs to be assigned to this house
    boolean isAssigned = employeeRepo.findByUserIdAndHouseId(userId, houseId).isPresent();
    if (!isAssigned) {
      throw new UnauthorizedException("You do not have access to this house");
    }

    // If preferred name is empty, use first name
    List<HouseDetailDto.EmployeeInfo> employeeInfoList =
        employees.stream()
            .map(
                emp -> {
                  String name =
                      emp.getPreferredName() != null && !emp.getPreferredName().isEmpty()
                          ? emp.getPreferredName()
                          : emp.getFirstName();
                  HouseDetailDto.EmployeeInfo info = new HouseDetailDto.EmployeeInfo();
                  info.setName(name);
                  info.setPhone(emp.getCellPhone());
                  return info;
                })
            .collect(Collectors.toList());

    HouseDetailDto dto = new HouseDetailDto();
    dto.setAddress(house.getAddress());
    dto.setEmployees(employeeInfoList);
    return dto;
  }

  public FacilityDto getFacilityInformation(Integer houseId, Authentication authentication) {

    Integer userId = Util.getUserId(authentication);
    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      // Employees can only see their own house's facility
      boolean isAssigned = employeeRepo.findByUserIdAndHouseId(userId, houseId).isPresent();
      if (!isAssigned) {
        throw new UnauthorizedException("You do not have access to this house's facilities");
      }
    }

    List<Facility> facilities = facilityRepo.findByHouseId(houseId);
    List<FacilityDto.Facility> facilityList =
        facilities.stream()
            .map(f -> new FacilityDto.Facility(f.getId(), f.getType(), f.getQuantity()))
            .collect(Collectors.toList());
    return new FacilityDto(facilityList);
  }

  public List<HouseHrDto> getAllHouses(Authentication authentication) {

    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      throw new UnauthorizedException("You do not have access to the house list");
    }

    List<HouseHrDto> dtoList = new ArrayList<>();
    List<House> houses = houseRepo.findAll();
    for (House house : houses) {
      List<Employee> employees = employeeRepo.findByHouseId(house.getId());
      Landlord landlord = house.getLandlord();

      HouseHrDto.LandlordDto landlordDto = new HouseHrDto.LandlordDto();
      landlordDto.setName(landlord.getFirstName() + " " + landlord.getLastName());
      landlordDto.setPhone(landlord.getCellPhone());
      landlordDto.setEmail(landlord.getEmail());

      HouseHrDto hrDto = new HouseHrDto();
      hrDto.setId(house.getId());
      hrDto.setAddress(house.getAddress());
      hrDto.setNumberOfEmployees(employees.size());
      hrDto.setLandlord(landlordDto);

      dtoList.add(hrDto);
    }

    return dtoList;
  }

  public List<LandlordDto> getAllLandlords(Authentication authentication) {

    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      throw new UnauthorizedException("You do not have access to the landlord list");
    }

    List<Landlord> landlords = landlordRepo.findAll();

    return landlords.stream()
        .map(
            l ->
                new LandlordDto(
                    l.getId(),
                    l.getFirstName() + " " + l.getLastName(),
                    l.getCellPhone(),
                    l.getEmail()))
        .collect(Collectors.toList());
  }

  public HouseDetailHrDto createHouse(HouseRequest houseRequest, Authentication authentication) {

    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      throw new UnauthorizedException("You do not have access to create houses");
    }

    Landlord landlord =
        landlordRepo
            .findById(houseRequest.getLandlordId())
            .orElseThrow(() -> new LandlordNotFoundException(houseRequest.getLandlordId()));

    House house = new House();
    house.setAddress(houseRequest.getAddress());
    house.setLandlord(landlord);
    house.setMaxOccupant(houseRequest.getMaxOccupant());
    House savedHouse = houseRepo.save(house);

    HouseDetailHrDto.LandlordDto landlordDto = new HouseDetailHrDto.LandlordDto();
    landlordDto.setName(landlord.getFirstName() + " " + landlord.getLastName());
    landlordDto.setPhone(landlord.getCellPhone());
    landlordDto.setEmail(landlord.getEmail());

    HouseDetailHrDto dto = new HouseDetailHrDto();
    dto.setId(savedHouse.getId());
    dto.setAddress(houseRequest.getAddress());
    dto.setNumberOfEmployees(0);
    dto.setLandlord(landlordDto);
    dto.setEmployees(new ArrayList<>());
    return dto;
  }

  public ServiceResponse deleteHouse(Integer houseId, Authentication authentication) {

    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      throw new UnauthorizedException("You do not have access to delete houses");
    }

    House house =
        houseRepo.findById(houseId).orElseThrow(() -> new HouseNotFoundException(houseId));
    houseRepo.delete(house);
    return new ServiceResponse(true, "House deleted successfully");
  }

  public FacilityReportDetailDto proceedReportStatus(
      Integer reportId, Authentication authentication) {

    String role = Util.getUserRole(authentication);
    if (!role.equals("HR")) {
      throw new UnauthorizedException("You cannot proceed report status");
    }

    FacilityReport report =
        reportRepo.findById(reportId).orElseThrow(() -> new ReportNotFoundException(reportId));

    String currentStatus = report.getStatus();
    String nextStatus;

    switch (currentStatus == null ? "" : currentStatus.trim().toLowerCase()) {
      case "open":
        nextStatus = "In Progress";
        break;
      case "in progress":
        nextStatus = "Closed";
        break;
      case "closed":
        throw new InvalidReportStatusException("Report is already closed and cannot be updated");
      default:
        throw new InvalidReportStatusException(
            "Invalid or unknown report status: " + currentStatus);
    }

    report.setStatus(nextStatus);
    reportRepo.save(report);

    return getReportDetail(reportId, authentication);
  }
}

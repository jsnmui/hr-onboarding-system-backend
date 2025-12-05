package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.dto.*;
import com.beaconfire.housingservice.entity.*;
import com.beaconfire.housingservice.exception.*;
import com.beaconfire.housingservice.repository.*;
import com.beaconfire.housingservice.request.CommentRequest;
import com.beaconfire.housingservice.request.HouseRequest;
import com.beaconfire.housingservice.request.ReportRequest;
import com.beaconfire.housingservice.service.util.Util;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import org.springframework.security.core.Authentication;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HousingServiceTest {

  @Mock private FacilityRepository facilityRepo;
  @Mock private FacilityReportRepository reportRepo;
  @Mock private FacilityReportDetailRepository commentRepo;
  @Mock private HouseRepository houseRepo;
  @Mock private EmployeeRepository employeeRepo;
  @Mock private LandlordRepository landlordRepo;
  @Mock private Authentication authentication;

  @InjectMocks private HousingService housingService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testGetFacilityReportsByHouseId_asHR_returnsAllReports() {

    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      when(Util.getUserRole(authentication)).thenReturn("HR");
      Pageable pageable = PageRequest.of(0, 5, Sort.by("createDate").descending());

      FacilityReport report1 = new FacilityReport();
      report1.setId(1);
      report1.setTitle("Report 1");
      report1.setCreateDate(new Date());
      report1.setStatus("Open");

      List<FacilityReport> reports = Collections.singletonList(report1);
      Page<FacilityReport> page = new PageImpl<>(reports, pageable, reports.size());

      when(reportRepo.findAll(any(Pageable.class))).thenReturn(page);

      // Act
      Page<?> result = housingService.getFacilityReportsByHouseId(1, 0, authentication);

      // Assert
      assertNotNull(result);
      assertEquals(1, result.getTotalElements());
      Object firstItem = result.getContent().get(0);
      assertInstanceOf(FacilityReportHrDto.class, firstItem);
      FacilityReportHrDto dto = (FacilityReportHrDto) firstItem;
      assertEquals("Report 1", dto.getTitle());
    }
  }

  @Test
  void testGetFacilityReportsByHouseId_asEmployeeWithAccess_returnsFilteredReports() {

    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      when(Util.getUserRole(authentication)).thenReturn("Employee");
      when(Util.getUserId(authentication)).thenReturn(100);

      Employee employee = new Employee();
      employee.setHouseId(1);
      employee.setId(new ObjectId());

      List<Employee> employees = Collections.singletonList(employee);
      when(employeeRepo.findAllByUserId(100)).thenReturn(employees);

      // Facility in the house
      when(facilityRepo.findByHouseId(1)).thenReturn(Collections.emptyList());

      // Mock empty report page
      Page<FacilityReport> emptyPage = Page.empty();
      when(reportRepo.findByFacilityIdInAndEmployeeIdIn(anyList(), anyList(), any(Pageable.class)))
          .thenReturn(emptyPage);

      // Act
      Page<?> result = housingService.getFacilityReportsByHouseId(1, 0, authentication);

      // Assert
      assertNotNull(result);
      assertEquals(0, result.getTotalElements());
    }
  }

  @Test
  void testGetFacilityReportsByHouseId_asEmployeeWithoutAccess_throwsException() {

    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100); // if needed
      Employee employee = new Employee();
      employee.setHouseId(2); // Different house id
      employee.setId(new ObjectId());

      List<Employee> employees = Collections.singletonList(employee);
      when(employeeRepo.findAllByUserId(100)).thenReturn(employees);

      // Act & Assert
      assertThrows(
          UnauthorizedException.class,
          () -> housingService.getFacilityReportsByHouseId(1, 0, authentication));
    }
  }

  @Test
  void testGetHouseDetail_asHR_returnsFullHouseDetail() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(1);

      House house = new House();
      house.setId(1);
      house.setAddress("123 Main St");
      Landlord landlord = new Landlord();
      landlord.setFirstName("John");
      landlord.setLastName("Doe");
      landlord.setCellPhone("1234567890");
      landlord.setEmail("john@example.com");
      house.setLandlord(landlord);

      Employee emp = new Employee();
      emp.setUserId(100);
      emp.setFirstName("Alice");
      emp.setPreferredName(null);
      emp.setCellPhone("555-1234");
      emp.setEmail("alice@example.com");

      when(houseRepo.findById(1)).thenReturn(Optional.of(house));
      when(employeeRepo.findByHouseId(1)).thenReturn(Collections.singletonList(emp));

      // Act
      Object result = housingService.getHouseDetail(1, authentication);

      // Assert
      assertNotNull(result);
      assertInstanceOf(HouseDetailHrDto.class, result);

      HouseDetailHrDto dto = (HouseDetailHrDto) result;
      assertEquals("123 Main St", dto.getAddress());
      assertEquals(1, dto.getNumberOfEmployees());
      assertEquals("John Doe", dto.getLandlord().getName());
      assertEquals("555-1234", dto.getEmployees().get(0).getPhone());
    }
  }

  @Test
  void testGetHouseDetail_asEmployeeAssigned_returnsLimitedInfo() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      House house = new House();
      house.setId(1);
      house.setAddress("456 Elm St");

      Employee emp1 = new Employee();
      emp1.setFirstName("Bob");
      emp1.setPreferredName("Bobby");
      emp1.setCellPhone("111-2222");

      Employee emp2 = new Employee();
      emp2.setFirstName("Carol");
      emp2.setPreferredName(null); // fallback to firstName
      emp2.setCellPhone("333-4444");

      when(houseRepo.findById(1)).thenReturn(Optional.of(house));
      when(employeeRepo.findByHouseId(1)).thenReturn(Arrays.asList(emp1, emp2));
      when(employeeRepo.findByUserIdAndHouseId(100, 1)).thenReturn(Optional.of(emp1));

      // Act
      Object result = housingService.getHouseDetail(1, authentication);

      // Assert
      assertNotNull(result);
      assertInstanceOf(HouseDetailDto.class, result);

      HouseDetailDto dto = (HouseDetailDto) result;
      assertEquals("456 Elm St", dto.getAddress());
      assertEquals(2, dto.getEmployees().size());
      assertEquals("Bobby", dto.getEmployees().get(0).getName());
      assertEquals("Carol", dto.getEmployees().get(1).getName());
    }
  }

  @Test
  void testGetHouseDetail_asEmployeeNotAssigned_throwsUnauthorized() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      House house = new House();
      house.setId(1);
      house.setAddress("789 Oak St");

      when(houseRepo.findById(1)).thenReturn(Optional.of(house));
      when(employeeRepo.findByUserIdAndHouseId(100, 1)).thenReturn(Optional.empty());

      // Act & Assert
      assertThrows(
          UnauthorizedException.class, () -> housingService.getHouseDetail(1, authentication));
    }
  }

  @Test
  void testCreateComment_employeeOnOthersReport_throwsNoCommentPermissionException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      // Report belongs to another employee
      Facility facility = new Facility();
      facility.setHouseId(1);

      FacilityReport report = new FacilityReport();
      report.setId(1);
      report.setFacility(facility);
      report.setEmployeeId("507f1f77bcf86cd799439012"); // different from current user

      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      // Current logged-in employee
      Employee employee = new Employee();
      employee.setId(new ObjectId("507f1f77bcf86cd799439011"));
      employee.setUserId(100);
      employee.setHouseId(1);

      when(employeeRepo.findByUserIdAndHouseId(100, 1)).thenReturn(Optional.of(employee));

      CommentRequest request = new CommentRequest();
      request.setComment("Trying to comment on other's report");

      // Act & Assert
      assertThrows(
          NoCommentPermissionException.class,
          () -> housingService.createComment(1, request, authentication));
    }
  }

  @Test
  void testUpdateComment_asHROnEmployeeComment_throwsNoCommentPermissionException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      // Existing comment by employee (not HR)
      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(1);
      detail.setEmployeeId("507f1f77bcf86cd799439011"); // not HR
      detail.setFacilityReportId(1);
      detail.setComment("Original");

      when(commentRepo.findById(1)).thenReturn(Optional.of(detail));

      Facility facility = new Facility();
      facility.setHouseId(1);
      FacilityReport report = new FacilityReport();
      report.setFacility(facility);
      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      CommentRequest request = new CommentRequest();
      request.setComment("Updated by HR");

      // Act & Assert
      assertThrows(
          NoCommentPermissionException.class,
          () -> housingService.updateComment(1, request, authentication));
    }
  }

  @Test
  void testUpdateComment_employeeOnOthersComment_throwsNoCommentPermissionException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(101);

      // Comment made by another employee
      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(1);
      detail.setEmployeeId("507f1f77bcf86cd799439012"); // different ID
      detail.setFacilityReportId(1);

      when(commentRepo.findById(1)).thenReturn(Optional.of(detail));

      Facility facility = new Facility();
      facility.setHouseId(1);
      FacilityReport report = new FacilityReport();
      report.setFacility(facility);
      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      // Current user employee info
      Employee employee = new Employee();
      employee.setId(
          new ObjectId("507f1f77bcf86cd799439011")); // different from comment's employeeId
      employee.setUserId(101);
      employee.setHouseId(1);
      when(employeeRepo.findByUserIdAndHouseId(101, 1)).thenReturn(Optional.of(employee));

      CommentRequest request = new CommentRequest();
      request.setComment("Trying to update other's comment");

      // Act & Assert
      assertThrows(
          NoCommentPermissionException.class,
          () -> housingService.updateComment(1, request, authentication));
    }
  }

  @Test
  void testCreateComment_missingFacility_throwsFacilityNotFoundException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReport report = new FacilityReport();
      report.setId(1);
      report.setFacility(null); // facility is missing

      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      CommentRequest request = new CommentRequest();
      request.setComment("Invalid test");

      // Act & Assert
      assertThrows(
          FacilityNotFoundException.class,
          () -> housingService.createComment(1, request, authentication));
    }
  }

  @Test
  void testCreateComment_asHR_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(1);

      FacilityReport report = new FacilityReport();
      report.setFacilityId(10);
      report.setEmployeeId("123");
      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      Facility facility = new Facility();
      facility.setHouseId(20);
      report.setFacility(facility);

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Test Comment");

      FacilityReportDetail savedDetail = new FacilityReportDetail();
      savedDetail.setId(99);
      savedDetail.setComment("Test Comment");
      when(commentRepo.save(any())).thenReturn(savedDetail);

      FacilityReportDetailDto.CommentDto result =
          housingService.createComment(1, commentRequest, authentication);

      assertNotNull(result);
      assertEquals("HR", result.getCreatedBy());
      assertEquals("Test Comment", result.getDescription());
    }
  }

  @Test
  void testCreateComment_asEmployee_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(1);

      FacilityReport report = new FacilityReport();
      report.setFacilityId(10);
      report.setEmployeeId("507f1f77bcf86cd799439011");
      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      Facility facility = new Facility();
      facility.setHouseId(20);
      report.setFacility(facility);

      Employee employee = new Employee();
      employee.setId(new ObjectId("507f1f77bcf86cd799439011"));
      employee.setFirstName("John");
      employee.setHouseId(20);
      when(employeeRepo.findByUserIdAndHouseId(1, 20)).thenReturn(Optional.of(employee));

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Test");

      FacilityReportDetail savedDetail = new FacilityReportDetail();
      savedDetail.setId(88);
      savedDetail.setComment("Test");
      when(commentRepo.save(any())).thenReturn(savedDetail);

      FacilityReportDetailDto.CommentDto result =
          housingService.createComment(1, commentRequest, authentication);

      assertNotNull(result);
      assertEquals("John", result.getCreatedBy());
      assertEquals("Test", result.getDescription());
    }
  }

  @Test
  void testCreateComment_unauthorized_throwsException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(1);

      FacilityReport report = new FacilityReport();
      report.setFacilityId(10);
      report.setEmployeeId("someoneElse");
      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      Facility facility = new Facility();
      facility.setHouseId(20);
      report.setFacility(facility);

      Employee employee = new Employee();
      employee.setId(new ObjectId("507f1f77bcf86cd799439012")); // not equal
      employee.setHouseId(20);
      when(employeeRepo.findByUserIdAndHouseId(1, 20)).thenReturn(Optional.of(employee));

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Should fail");

      assertThrows(
          NoCommentPermissionException.class,
          () -> {
            housingService.createComment(1, commentRequest, authentication);
          });
    }
  }

  @Test
  void testUpdateComment_asHR_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(1);
      detail.setComment("Old");
      detail.setEmployeeId("HR");
      detail.setFacilityReportId(10);
      when(commentRepo.findById(1)).thenReturn(Optional.of(detail));

      FacilityReport report = new FacilityReport();
      Facility facility = new Facility();
      facility.setHouseId(5);
      report.setFacility(facility);
      when(reportRepo.findById(10)).thenReturn(Optional.of(report));

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Updated by HR");

      FacilityReportDetailDto.CommentDto result =
          housingService.updateComment(1, commentRequest, authentication);

      assertEquals("HR", result.getCreatedBy());
      assertEquals("Updated by HR", result.getDescription());
    }
  }

  @Test
  void testUpdateComment_asEmployee_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      ObjectId empId = new ObjectId("507f1f77bcf86cd799439013");

      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(1);
      detail.setComment("Old Comment");
      detail.setEmployeeId(empId.toString());
      detail.setFacilityReportId(10);
      when(commentRepo.findById(1)).thenReturn(Optional.of(detail));

      FacilityReport report = new FacilityReport();
      Facility facility = new Facility();
      facility.setHouseId(20);
      report.setFacility(facility);
      when(reportRepo.findById(10)).thenReturn(Optional.of(report));

      Employee employee = new Employee();
      employee.setId(empId);
      employee.setFirstName("Alice");
      employee.setHouseId(20);
      when(employeeRepo.findByUserIdAndHouseId(100, 20)).thenReturn(Optional.of(employee));

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Updated");

      FacilityReportDetailDto.CommentDto result =
          housingService.updateComment(1, commentRequest, authentication);

      assertEquals("Alice", result.getCreatedBy());
      assertEquals("Updated", result.getDescription());
    }
  }

  @Test
  void testUpdateComment_unauthorizedEmployee_throwsException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(1);
      detail.setComment("Old");
      detail.setEmployeeId("someoneElse");
      detail.setFacilityReportId(10);
      when(commentRepo.findById(1)).thenReturn(Optional.of(detail));

      FacilityReport report = new FacilityReport();
      Facility facility = new Facility();
      facility.setHouseId(20);
      report.setFacility(facility);
      when(reportRepo.findById(10)).thenReturn(Optional.of(report));

      Employee employee = new Employee();
      employee.setId(new ObjectId("507f1f77bcf86cd799439099"));
      employee.setHouseId(20);
      when(employeeRepo.findByUserIdAndHouseId(100, 20)).thenReturn(Optional.of(employee));

      CommentRequest commentRequest = new CommentRequest();
      commentRequest.setComment("Trying to update");

      assertThrows(
          NoCommentPermissionException.class,
          () -> housingService.updateComment(1, commentRequest, authentication));
    }
  }

  @Test
  void testGetReportDetail_asEmployeeWithAccess_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);

      // Report setup
      FacilityReport report = new FacilityReport();
      report.setId(1);
      report.setTitle("Broken Sink");
      report.setDescription("The sink is leaking.");
      report.setStatus("Open");
      report.setEmployeeId("507f1f77bcf86cd799439011");
      report.setCreateDate(new Date());

      when(reportRepo.findById(1)).thenReturn(Optional.of(report));

      // Employee linked to the report
      ObjectId empObjectId = new ObjectId("507f1f77bcf86cd799439011");
      Employee employee = new Employee();
      employee.setId(empObjectId);
      employee.setFirstName("Alice");
      employee.setPreferredName("Ally");

      when(employeeRepo.findAllByUserId(100)).thenReturn(Collections.singletonList(employee));
      when(employeeRepo.findById(empObjectId)).thenReturn(Optional.of(employee));

      // Comment on the report
      FacilityReportDetail detail = new FacilityReportDetail();
      detail.setId(10);
      detail.setFacilityReportId(1);
      detail.setEmployeeId("507f1f77bcf86cd799439011");
      detail.setComment("Will be fixed soon.");
      detail.setCreateDate(new Date());

      when(commentRepo.findByFacilityReportId(1)).thenReturn(Collections.singletonList(detail));

      // Act
      FacilityReportDetailDto result = housingService.getReportDetail(1, authentication);

      // Assert
      assertNotNull(result);
      assertEquals("Broken Sink", result.getTitle());
      assertEquals("Open", result.getStatus());
      assertEquals("Ally", result.getCreatedBy());
      assertEquals(1, result.getComments().size());
      assertEquals("Will be fixed soon.", result.getComments().get(0).getDescription());
      assertEquals("Ally", result.getComments().get(0).getCreatedBy());
    }
  }

  @Test
  void testCreateHouse_asHR_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      Landlord landlord = new Landlord();
      landlord.setId(1);
      landlord.setFirstName("John");
      landlord.setLastName("Doe");
      landlord.setCellPhone("123-456-7890");
      landlord.setEmail("john.doe@example.com");

      HouseRequest request = new HouseRequest();
      request.setAddress("123 Main St");
      request.setMaxOccupant(5);
      request.setLandlordId(1);

      House house = new House();
      house.setId(10);
      house.setAddress("123 Main St");
      house.setLandlord(landlord);
      house.setMaxOccupant(5);

      when(landlordRepo.findById(1)).thenReturn(Optional.of(landlord));
      when(houseRepo.save(any(House.class))).thenReturn(house);

      // Act
      HouseDetailHrDto result = housingService.createHouse(request, authentication);

      // Assert
      assertNotNull(result);
      assertEquals(10, result.getId());
      assertEquals("123 Main St", result.getAddress());
      assertEquals("John Doe", result.getLandlord().getName());
      assertEquals("123-456-7890", result.getLandlord().getPhone());
      assertEquals("john.doe@example.com", result.getLandlord().getEmail());
      assertEquals(0, result.getNumberOfEmployees());
    }
  }

  @Test
  void testGetAllHouses_asHR_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      Landlord landlord = new Landlord();
      landlord.setFirstName("Jane");
      landlord.setLastName("Smith");
      landlord.setCellPhone("555-111-2222");
      landlord.setEmail("jane.smith@example.com");

      House house = new House();
      house.setId(1);
      house.setAddress("456 Elm St");
      house.setLandlord(landlord);

      Employee emp1 = new Employee();
      emp1.setUserId(101);

      List<House> houses = Collections.singletonList(house);
      List<Employee> employees = Collections.singletonList(emp1);

      when(houseRepo.findAll()).thenReturn(houses);
      when(employeeRepo.findByHouseId(1)).thenReturn(employees);

      // Act
      List<HouseHrDto> result = housingService.getAllHouses(authentication);

      // Assert
      assertEquals(1, result.size());
      HouseHrDto dto = result.get(0);
      assertEquals("456 Elm St", dto.getAddress());
      assertEquals(1, dto.getNumberOfEmployees());
      assertEquals("Jane Smith", dto.getLandlord().getName());
      assertEquals("555-111-2222", dto.getLandlord().getPhone());
      assertEquals("jane.smith@example.com", dto.getLandlord().getEmail());
    }
  }

  @Test
  public void testCreateReport_asEmployee_success() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      // Arrange
      utilMock.when(() -> Util.getUserId(authentication)).thenReturn(100);
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");

      ReportRequest request = new ReportRequest();
      request.setTitle("Leaky faucet");
      request.setDescription("Faucet leaks constantly");

      Facility facility = new Facility();
      facility.setId(10);
      facility.setHouseId(1);

      Employee employee = new Employee();
      employee.setId(new ObjectId("64af12345678901234567890")); // Example ObjectId string
      employee.setUserId(100);
      employee.setHouseId(1);

      FacilityReport savedReport = new FacilityReport();
      savedReport.setId(1);
      savedReport.setFacilityId(10);
      savedReport.setEmployeeId(employee.getId().toString());
      savedReport.setTitle(request.getTitle());
      savedReport.setDescription(request.getDescription());
      savedReport.setCreateDate(new Date());
      savedReport.setStatus("Open");

      // Mock calls
      when(facilityRepo.findById(10)).thenReturn(Optional.of(facility));
      when(employeeRepo.findByUserIdAndHouseId(100, 1)).thenReturn(Optional.of(employee));
      when(reportRepo.save(any(FacilityReport.class))).thenReturn(savedReport);
      when(employeeRepo.findById(new ObjectId(savedReport.getEmployeeId())))
          .thenReturn(Optional.of(employee));

      // Act
      FacilityReportDetailDto result = housingService.createReport(10, request, authentication);

      // Assert
      assertNotNull(result);
      assertEquals(request.getTitle(), result.getTitle());
      assertEquals(request.getDescription(), result.getDescription());
      assertEquals("Open", result.getStatus());
    }
  }

  @Test
  public void testProceedReportStatus_asHR_OpenToInProgress() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReport report = new FacilityReport();
      report.setId(1);
      report.setStatus("Open");
      report.setEmployeeId("507f191e810c19729de860ea");

      when(reportRepo.findById(1)).thenReturn(Optional.of(report));
      when(reportRepo.save(any(FacilityReport.class)))
          .thenAnswer(invocation -> invocation.getArgument(0));

      HousingService spyService = Mockito.spy(housingService);
      FacilityReportDetailDto dummyDto = new FacilityReportDetailDto();
      Mockito.doReturn(dummyDto).when(spyService).getReportDetail(1, authentication);

      FacilityReportDetailDto result = spyService.proceedReportStatus(1, authentication);

      assertNotNull(result);
      assertEquals("In Progress", report.getStatus());
    }
  }

  @Test
  public void testProceedReportStatus_asHR_InProgressToClosed() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReport report = new FacilityReport();
      report.setId(2);
      report.setStatus("In Progress");
      report.setEmployeeId("507f191e810c19729de860ea");

      when(reportRepo.findById(2)).thenReturn(Optional.of(report));
      when(reportRepo.save(any(FacilityReport.class)))
          .thenAnswer(invocation -> invocation.getArgument(0));

      HousingService spyService = Mockito.spy(housingService);
      FacilityReportDetailDto dummyDto = new FacilityReportDetailDto();
      Mockito.doReturn(dummyDto).when(spyService).getReportDetail(2, authentication);

      FacilityReportDetailDto result = spyService.proceedReportStatus(2, authentication);

      assertNotNull(result);
      assertEquals("Closed", report.getStatus());
    }
  }

  @Test
  public void testProceedReportStatus_asHR_Closed_throwsException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReport report = new FacilityReport();
      report.setId(3);
      report.setStatus("Closed");

      when(reportRepo.findById(3)).thenReturn(Optional.of(report));

      assertThrows(
          InvalidReportStatusException.class,
          () -> housingService.proceedReportStatus(3, authentication));
    }
  }

  @Test
  public void testProceedReportStatus_asHR_InvalidStatus_throwsException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      FacilityReport report = new FacilityReport();
      report.setId(4);
      report.setStatus("UnknownStatus");

      when(reportRepo.findById(4)).thenReturn(Optional.of(report));

      InvalidReportStatusException ex =
          assertThrows(
              InvalidReportStatusException.class,
              () -> housingService.proceedReportStatus(4, authentication));
      assertTrue(ex.getMessage().contains("Invalid or unknown report status"));
    }
  }

  @Test
  public void testProceedReportStatus_asNonHR_throwsUnauthorizedException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("Employee");

      assertThrows(
          UnauthorizedException.class, () -> housingService.proceedReportStatus(1, authentication));
    }
  }

  @Test
  public void testProceedReportStatus_reportNotFound_throwsException() {
    try (MockedStatic<Util> utilMock = Mockito.mockStatic(Util.class)) {
      utilMock.when(() -> Util.getUserRole(authentication)).thenReturn("HR");

      when(reportRepo.findById(999)).thenReturn(Optional.empty());

      assertThrows(
          ReportNotFoundException.class,
          () -> housingService.proceedReportStatus(999, authentication));
    }
  }
}

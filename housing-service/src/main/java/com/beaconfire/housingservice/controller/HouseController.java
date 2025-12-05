package com.beaconfire.housingservice.controller;

import com.beaconfire.housingservice.dto.HouseDetailHrDto;
import com.beaconfire.housingservice.dto.HouseHrDto;
import com.beaconfire.housingservice.dto.LandlordDto;
import com.beaconfire.housingservice.request.HouseRequest;
import com.beaconfire.housingservice.response.ServiceResponse;
import com.beaconfire.housingservice.service.HousingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/house")
public class HouseController {

  private final HousingService housingService;

  public HouseController(HousingService housingService) {
    this.housingService = housingService;
  }

  @GetMapping("/{houseId}")
  @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
  public ResponseEntity<Object> getHouseDetail(
      @PathVariable Integer houseId, Authentication authentication) {
    Object response = housingService.getHouseDetail(houseId, authentication);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/landlords")
  @PreAuthorize("hasAnyAuthority('HR')")
  public ResponseEntity<List<LandlordDto>> getAllLandlords(Authentication authentication) {
    List<LandlordDto> response = housingService.getAllLandlords(authentication);
    return ResponseEntity.ok(response);
  }

  @GetMapping("")
  @PreAuthorize("hasAnyAuthority('HR')")
  public ResponseEntity<List<HouseHrDto>> getAllHouses(Authentication authentication) {
    List<HouseHrDto> response = housingService.getAllHouses(authentication);
    return ResponseEntity.ok(response);
  }

  @PostMapping("")
  @PreAuthorize("hasAnyAuthority('HR')")
  public ResponseEntity<HouseDetailHrDto> createHouse(
      @Valid @RequestBody HouseRequest houseRequest, Authentication authentication) {
    HouseDetailHrDto response = housingService.createHouse(houseRequest, authentication);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("{houseId}")
  @PreAuthorize("hasAnyAuthority('HR')")
  public ResponseEntity<ServiceResponse> deleteHouse(
      @PathVariable Integer houseId, Authentication authentication) {
    ServiceResponse response = housingService.deleteHouse(houseId, authentication);
    return ResponseEntity.ok(response);
  }
}

package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.FacilityReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface FacilityReportRepository extends JpaRepository<FacilityReport, Integer> {
  Page<FacilityReport> findByFacilityIdInAndEmployeeIdIn(
      Collection<Integer> facilityIds, Collection<String> employeeIds, Pageable pageable);
}

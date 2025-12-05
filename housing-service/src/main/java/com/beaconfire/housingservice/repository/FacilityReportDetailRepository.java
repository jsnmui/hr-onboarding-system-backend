package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.FacilityReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacilityReportDetailRepository
    extends JpaRepository<FacilityReportDetail, Integer> {
  List<FacilityReportDetail> findByFacilityReportId(Integer facilityReportId);
}

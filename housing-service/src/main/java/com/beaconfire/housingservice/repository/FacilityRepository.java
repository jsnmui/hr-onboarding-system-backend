package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Integer> {
  List<Facility> findByHouseId(Integer houseId);
}

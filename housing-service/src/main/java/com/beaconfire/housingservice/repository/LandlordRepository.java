package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.Landlord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LandlordRepository extends JpaRepository<Landlord, Integer> {}

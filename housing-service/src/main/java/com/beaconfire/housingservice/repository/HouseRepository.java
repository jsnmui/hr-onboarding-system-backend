package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.House;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseRepository extends JpaRepository<House, Integer> {}

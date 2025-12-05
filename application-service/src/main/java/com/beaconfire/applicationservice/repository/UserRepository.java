package com.beaconfire.applicationservice.repository;

import com.beaconfire.applicationservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}

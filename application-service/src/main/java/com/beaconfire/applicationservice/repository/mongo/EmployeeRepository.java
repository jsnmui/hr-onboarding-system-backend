package com.beaconfire.applicationservice.repository.mongo;

import com.beaconfire.applicationservice.entity.mongo.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EmployeeRepository extends MongoRepository<Employee, String> {
    Optional<Employee> findByUserId(Integer userId);
}

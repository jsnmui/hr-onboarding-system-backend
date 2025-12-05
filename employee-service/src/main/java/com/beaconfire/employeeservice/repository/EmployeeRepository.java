package com.beaconfire.employeeservice.repository;

import com.beaconfire.employeeservice.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee, Integer> {
    Optional<Employee> findByUserId(Integer userId);
    long countByUserIdLessThanEqual(Integer userId);
    List<Employee> findByFirstNameIgnoreCaseContainingOrLastNameIgnoreCaseContainingOrPreferredNameIgnoreCaseContaining(
            String firstName, String lastName, String preferredName);
    Page<Employee> findAll(Pageable pageable);
}


package com.beaconfire.housingservice.repository;

import com.beaconfire.housingservice.entity.Employee;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends MongoRepository<Employee, ObjectId> {
  List<Employee> findByHouseId(Integer houseId);
  List<Employee> findAllByUserId(Integer userId);
  Optional<Employee> findByUserIdAndHouseId(Integer userId, Integer houseId);
}

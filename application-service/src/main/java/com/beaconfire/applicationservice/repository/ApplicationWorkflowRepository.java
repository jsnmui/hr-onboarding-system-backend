package com.beaconfire.applicationservice.repository;

import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationWorkflowRepository extends JpaRepository<ApplicationWorkflow, Integer> {
    // Find the most recent workflow by employeeId
    // TODO: In future, replace with FeignClient call to employee-service when employeeId mapping is remote
    ApplicationWorkflow findByEmployeeId(String employeeId);
    List<ApplicationWorkflow> findByStatus(String status);
}
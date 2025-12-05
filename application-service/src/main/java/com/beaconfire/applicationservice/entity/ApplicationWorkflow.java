package com.beaconfire.applicationservice.entity;

import javax.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "application_workflow")
public class ApplicationWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    // In the future, we need to query Employee from MongoDB,
    // where the _id field is an ObjectId. Therefore, we store employeeId
    // as a String here and convert it to ObjectId when querying MongoDB.
    // Keeping it as an int would prevent proper matching with MongoDB _id.

    @Column(name = "create_date")
    private Date createDate;

    @Column(name = "last_modification_date")
    private Date lastModificationDate;

    private String status;
    private String comment;

    @Column(name = "application_type")
    private String applicationType;
}

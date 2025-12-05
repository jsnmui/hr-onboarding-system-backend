package com.beaconfire.applicationservice.entity.mongo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Document(collection = "employee")
public class Employee {

    @Id
    private String id;

    private Integer userId;

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String email;
    private String cellPhone;
    private String alternatePhone;
    private String gender;
    private String ssn;

    private LocalDate dob;
    private LocalDate startDate;
    private LocalDate endDate;
    private String driverLicense;
    private LocalDate driverLicenseExpiration;

    private Integer houseId;
    private String workAuth;
    private LocalDate workAuthStartDate;
    private LocalDate workAuthEndDate;
    private LocalDate employmentStartDate;
    private LocalDate employmentEndDate;


    private List<Contact> contacts;
    private List<Address> addresses;
    private List<VisaStatus> visaStatus;
    private List<PersonalDocument> personalDocuments;
}

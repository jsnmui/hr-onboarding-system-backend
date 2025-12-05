package com.beaconfire.applicationservice.dto;

import com.beaconfire.applicationservice.entity.mongo.Address;
import com.beaconfire.applicationservice.entity.mongo.Contact;
import com.beaconfire.applicationservice.entity.mongo.PersonalDocument;
import com.beaconfire.applicationservice.entity.mongo.VisaStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class EmployeeSubmitRequest {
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

    // ✅ Date fields
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dob;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate driverLicenseExpiration;

    // Driver License
    private String driverLicense;

    // Work Authorization fields
    private String workAuth;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate workAuthStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate workAuthEndDate;

    private Integer houseId;

    private List<Address> addresses;
    private List<Contact> contacts;
    private List<VisaStatus> visaStatus;
    private List<PersonalDocument> personalDocuments;
}

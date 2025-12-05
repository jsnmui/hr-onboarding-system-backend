package com.beaconfire.employeeservice.dto;

import com.beaconfire.employeeservice.entity.Address;
import com.beaconfire.employeeservice.entity.Contact;
import com.beaconfire.employeeservice.entity.VisaStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class HRDto {
    private String id;
    private Integer userId;
    private String fullName;
    private String preferredName;
    private String avatar;
    private LocalDate dob;
    private Integer age;
    private String gender;

    private String ssn;

    private Address primaryAddress;
    private Address secondaryAddress;
    private Integer houseId;

    private String personalEmail;
    private String workEmail;
    private String cellPhone;
    private String workPhone;

    private String workAuth;
    private LocalDate workAuthStartDate;
    private LocalDate workAuthEndDate;

    private LocalDate employmentStartDate;
    private LocalDate employmentEndDate;

    private List<Contact> emergencyContacts;

    private List<VisaStatus> visaStatuses;
}
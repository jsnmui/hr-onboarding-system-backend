package com.beaconfire.employeeservice.mapper;


import com.beaconfire.employeeservice.dto.EmployeeDto;
import com.beaconfire.employeeservice.dto.HRDto;
import com.beaconfire.employeeservice.entity.*;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeDtoMapper {

    public EmployeeDto toEmployeeDto(Employee emp) {
        EmployeeDto dto = new EmployeeDto();
        dto.setId(emp.getId());
        dto.setUserId(emp.getUserId());
        dto.setFullName(emp.getFirstName() + " " + emp.getLastName());
        dto.setPreferredName(emp.getPreferredName());
        dto.setAvatar(emp.getAvatar());
        dto.setDob(emp.getDob());
        dto.setAge(calculateAge(emp.getDob()));
        dto.setGender(emp.getGender());

        if (emp.getSsn() != null && emp.getSsn().length() == 11) {
            dto.setSsnLast4(maskSsn(emp.getSsn()));
        }

        dto.setPrimaryAddress(findAddress(emp.getAddresses(), "primary"));
        dto.setSecondaryAddress(findAddress(emp.getAddresses(), "secondary"));
        dto.setHouseId(emp.getHouseId());

        dto.setPersonalEmail(emp.getEmail());
        dto.setWorkEmail(emp.getWorkEmail());
        dto.setCellPhone(emp.getCellPhone());
        dto.setWorkPhone(emp.getAlternatePhone());

        dto.setWorkAuth(emp.getWorkAuth());
        dto.setWorkAuthStartDate(emp.getWorkAuthStartDate());
        dto.setWorkAuthEndDate(emp.getWorkAuthEndDate());
        dto.setEmploymentStartDate(emp.getStartDate());
        dto.setEmploymentEndDate(emp.getEndDate());

        dto.setEmergencyContacts(findEmergencyContacts(emp.getContacts()));

        return dto;
    }


    public HRDto toHrDto(Employee emp) {
        HRDto dto = new HRDto();
        dto.setId(emp.getId());
        dto.setUserId(emp.getUserId());
        dto.setFullName(emp.getFirstName() + " " + emp.getLastName());
        dto.setPreferredName(emp.getPreferredName());
        dto.setAvatar(emp.getAvatar());
        dto.setDob(emp.getDob());
        dto.setAge(calculateAge(emp.getDob()));
        dto.setGender(emp.getGender());
        dto.setPrimaryAddress(findAddress(emp.getAddresses(), "primary"));
        dto.setSecondaryAddress(findAddress(emp.getAddresses(), "secondary"));
        dto.setHouseId(emp.getHouseId());

        dto.setPersonalEmail(emp.getEmail());
        dto.setWorkEmail(emp.getWorkEmail());
        dto.setCellPhone(emp.getCellPhone());
        dto.setWorkPhone(emp.getAlternatePhone());

        dto.setWorkAuth(emp.getWorkAuth());
        dto.setWorkAuthStartDate(emp.getWorkAuthStartDate());
        dto.setWorkAuthEndDate(emp.getWorkAuthEndDate());
        dto.setEmploymentStartDate(emp.getStartDate());
        dto.setEmploymentEndDate(emp.getEndDate());

        dto.setEmergencyContacts(findEmergencyContacts(emp.getContacts()));

        dto.setSsn(emp.getSsn());
        dto.setEmploymentStartDate(emp.getStartDate());
        dto.setVisaStatuses(emp.getVisaStatus());

        return dto;
    }



    private String maskSsn(String ssn) {
        if (ssn != null && ssn.length() == 11) {
            return "***-**-" + ssn.substring(7);
        }
        return ssn;
    }

    private Address findAddress(List<Address> addresses, String type) {
        if (addresses == null || addresses.isEmpty()) return null;

        return addresses.stream()
                .filter(a -> type.equalsIgnoreCase(a.getType()))
                .findFirst()
                .orElse(addresses.get(0)); // fallback: just return first address
    }

    private int calculateAge(LocalDate dob) {
        return dob != null ? Period.between(dob, LocalDate.now()).getYears() : 0;
    }

    private String findActiveVisa(List<VisaStatus> visaStatuses) {
        if (visaStatuses == null) return null;
        return visaStatuses.stream()
                .filter(VisaStatus::getActiveFlag)
                .map(VisaStatus::getVisaType)
                .findFirst()
                .orElse(null);
    }

    private LocalDate findActiveVisaStart(List<VisaStatus> visaStatuses) {
        if (visaStatuses == null) return null;
        return visaStatuses.stream()
                .filter(VisaStatus::getActiveFlag)
                .map(VisaStatus::getStartDate)
                .findFirst()
                .orElse(null);
    }

    private LocalDate findActiveVisaEnd(List<VisaStatus> visaStatuses) {
        if (visaStatuses == null) return null;
        return visaStatuses.stream()
                .filter(VisaStatus::getActiveFlag)
                .map(VisaStatus::getEndDate)
                .findFirst()
                .orElse(null);
    }

    private List<Contact> findEmergencyContacts(List<Contact> contacts) {
        if (contacts == null) return new ArrayList<>();
        return contacts.stream()
                .filter(c -> "emergency".equalsIgnoreCase(c.getType()))
                .collect(Collectors.toList());
    }

}

package com.beaconfire.employeeservice.service;

import com.beaconfire.employeeservice.entity.*;
import com.beaconfire.employeeservice.exception.MongodbEntityNotFoundException;
import com.beaconfire.employeeservice.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;

    public Employee getEmployeeByUserId(Integer userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new MongodbEntityNotFoundException(
                                "Employee",
                                String.valueOf(userId)
                        )
                );
    }


    public Employee patchEmployee(Integer userId, Map<String, Object> updates) {
        Employee employee = getEmployeeByUserId(userId);

        updates.forEach((key, value) -> {
            switch (key) {
                case "firstName":
                    employee.setFirstName((String) value);
                    break;
                case "lastName":
                    employee.setLastName((String) value);
                    break;
                case "middleName":
                    employee.setMiddleName((String) value);
                    break;
                case "preferredName":
                    employee.setPreferredName((String) value);
                    break;
                case "email":
                    employee.setEmail((String) value);
                    break;
                case "workEmail":
                    employee.setWorkEmail((String) value);
                    break;
                case "cellPhone":
                    employee.setCellPhone((String) value);
                    break;
                case "alternatePhone":
                    employee.setAlternatePhone((String) value);
                    break;
                case "gender":
                    employee.setGender((String) value);
                    break;
                case "ssn":
                    employee.setSsn((String) value);
                    break;
                case "dob":
                    employee.setDob(parseNullableDate(value));
                    break;
                case "startDate":
                    employee.setStartDate(parseNullableDate(value));
                    break;
                case "endDate":
                    employee.setEndDate(parseNullableDate(value));
                    break;
                case "driverLicense":
                    employee.setDriverLicense((String) value);
                    break;
                case "driverLicenseExpiration":
                    employee.setDriverLicenseExpiration(parseNullableDate(value));
                    break;
                case "houseId":
                    employee.setHouseId(parseNullableInteger(value));
                    break;
                case "contacts":
                    employee.setContacts(parseContacts(value));
                    break;
                case "addresses":
                    employee.setAddresses(parseAddresses(value));
                    break;
                case "visaStatus":
                    employee.setVisaStatus(parseVisaStatus(value));
                    break;
                case "personalDocuments":
                    employee.setPersonalDocuments(parsePersonalDocuments(value));
                    break;
                case "workAuth":
                    employee.setWorkAuth((String) value);
                    break;
                case "workAuthStartDate":
                    employee.setWorkAuthStartDate(parseNullableDate(value));
                    break;
                case "workAuthEndDate":
                    employee.setWorkAuthEndDate(parseNullableDate(value));
                    break;
                case "employmentStartDate":
                    employee.setEmploymentStartDate(parseNullableDate(value));
                    break;
                case "employmentEndDate":
                    employee.setEmploymentEndDate(parseNullableDate(value));
                    break;
                default:
                    throw new IllegalArgumentException("Field not allowed: " + key);
            }
        });

        return employeeRepository.save(employee);
    }

    private Integer parseNullableInteger(Object value) {
        if (value == null) return null;

        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof String) {
            String str = ((String) value).trim();
            if (str.isEmpty()) return null;
            return Integer.parseInt(str);
        } else {
            throw new IllegalArgumentException("Cannot parse houseId from: " + value);
        }
    }


    private LocalDate parseNullableDate(Object value) {
        if (value == null) return null;

        String str = value.toString().trim();
        if (str.isEmpty()) return null;

        return LocalDate.parse(str); // assumes ISO format YYYY-MM-DD
    }



    private List<Contact> parseContacts(Object value) {
        List<Map<String, Object>> list = (List<Map<String, Object>>) value;
        return list.stream().map(item -> {
            Contact contact = new Contact();
            contact.setId((String) item.get("id"));
            contact.setFirstName((String) item.get("firstName"));
            contact.setLastName((String) item.get("lastName"));
            contact.setCellPhone((String) item.get("cellPhone"));
            contact.setAlternatePhone((String) item.get("alternatePhone"));
            contact.setEmail((String) item.get("email"));
            contact.setRelationship((String) item.get("relationship"));
            contact.setType((String) item.get("type"));
            return contact;
        }).collect(Collectors.toList());
    }

    private List<Address> parseAddresses(Object value) {
        List<Map<String, Object>> list = (List<Map<String, Object>>) value;
        return list.stream().map(item -> {
            Address addr = new Address();
            addr.setId((String) item.get("id"));
            addr.setAddressLine1((String) item.get("addressLine1"));
            addr.setAddressLine2((String) item.get("addressLine2"));
            addr.setCity((String) item.get("city"));
            addr.setState((String) item.get("state"));
            addr.setZipCode((String) item.get("zipCode"));
            addr.setType((String) item.get("type"));
            return addr;
        }).collect(Collectors.toList());
    }

    private List<VisaStatus> parseVisaStatus(Object value) {
        List<Map<String, Object>> list = (List<Map<String, Object>>) value;
        return list.stream().map(item -> {
            VisaStatus vs = new VisaStatus();
            vs.setId((String) item.get("id"));
            vs.setVisaType((String) item.get("visaType"));
            vs.setActiveFlag((Boolean) item.get("activeFlag"));
            vs.setStartDate(LocalDate.parse((String) item.get("startDate")));
            vs.setEndDate(LocalDate.parse((String) item.get("endDate")));
            vs.setLastModificationDate(LocalDate.parse((String) item.get("lastModificationDate")));
            return vs;
        }).collect(Collectors.toList());
    }

    private List<PersonalDocument> parsePersonalDocuments(Object value) {
        List<Map<String, Object>> list = (List<Map<String, Object>>) value;
        return list.stream().map(item -> {
            PersonalDocument doc = new PersonalDocument();
            doc.setId((String) item.get("id"));
            doc.setPath((String) item.get("path"));
            doc.setTitle((String) item.get("title"));
            doc.setComment((String) item.get("comment"));
            doc.setCreateDate(LocalDate.parse((String) item.get("createDate")));
            return doc;
        }).collect(Collectors.toList());
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public List<Employee> searchEmployeesByName(String query) {
        return employeeRepository
                .findByFirstNameIgnoreCaseContainingOrLastNameIgnoreCaseContainingOrPreferredNameIgnoreCaseContaining(
                        query, query, query);
    }
}

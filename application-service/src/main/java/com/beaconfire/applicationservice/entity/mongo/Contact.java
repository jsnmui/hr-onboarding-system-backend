package com.beaconfire.applicationservice.entity.mongo;

import lombok.Data;

@Data
public class Contact {
    private String id;

    private String firstName;
    private String lastName;
    private String middleName;

    private String cellPhone;
    private String alternatePhone;
    private String email;

    private String relationship;
    private String type;
}

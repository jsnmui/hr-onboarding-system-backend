package com.beaconfire.applicationservice.entity.mongo;

import lombok.Data;

import java.util.Date;

@Data
public class PersonalDocument {
    private String id;

    private String path;
    private String title;
    private String comment;
    private Date createDate;
}

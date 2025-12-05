package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonalDocumentDto {
    private String title;
    private String path;
    private String comment;
    private Date createDate;
}

package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DigitalDocumentDto {
    private Integer id;
    private String title;
    private String description;
    private String type;
    private String path;
    private Boolean isRequired;
}

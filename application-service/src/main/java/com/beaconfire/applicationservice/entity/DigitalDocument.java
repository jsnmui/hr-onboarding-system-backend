package com.beaconfire.applicationservice.entity;

import lombok.Data;
import javax.persistence.*;

@Data
@Entity
@Table(name = "digital_document")
public class DigitalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String type;

    @Column(name = "is_required")
    private Boolean isRequired;

    private String path;
    private String description;
    private String title;
}

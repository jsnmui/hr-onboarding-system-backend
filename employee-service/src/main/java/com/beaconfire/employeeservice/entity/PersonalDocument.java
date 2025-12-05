package com.beaconfire.employeeservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersonalDocument {
    @Id
    private String id;
    private String path;
    private String title;
    private String comment;
    private LocalDate createDate;
}

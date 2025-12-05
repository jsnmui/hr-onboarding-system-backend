package com.beaconfire.employeeservice.dto.visa;

import com.beaconfire.employeeservice.entity.PersonalDocument;
import com.beaconfire.employeeservice.entity.VisaStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VisaStatusDetailDto {
    private String id;
    private String visaType;
    private Boolean activeFlag;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate lastModificationDate;

    private VisaStatus.Status status;
    private List<PersonalDocument> applicationDocs;
}

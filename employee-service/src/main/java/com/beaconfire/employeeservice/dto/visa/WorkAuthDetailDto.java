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
public class WorkAuthDetailDto {
    private String visaId;
    private Integer userId;

    private String visaType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate lastModificationDate;

    private VisaStatus.Status status;
    private List<PersonalDocument> applicationDocuments;
}

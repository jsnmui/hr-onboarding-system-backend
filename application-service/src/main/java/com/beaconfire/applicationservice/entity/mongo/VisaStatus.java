package com.beaconfire.applicationservice.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisaStatus {
    public enum Status {
        I20_NEEDED,
        I20_UNDER_REVIEW,
        RECEIPT_NEEDED,
        RECEIPT_UNDER_REVIEW,
        EAD_NEEDED,
        EAD_UNDER_REVIEW,
        REJECTED,
        APPROVED,
        EXPIRED
    }

    @Id
    private String id;
    private String visaType;
    private Boolean activeFlag;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate lastModificationDate;

    private Status status;
    private List<String> applicationDocIds;
}



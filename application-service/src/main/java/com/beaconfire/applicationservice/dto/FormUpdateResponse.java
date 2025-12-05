package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FormUpdateResponse {
    private boolean success;              // true / false
    private String message;               // status message for frontend
    private String status;                // OPEN / REJECTED / COMPLETED / PENDING
    private String lastModificationDate;  // if success, return this
}

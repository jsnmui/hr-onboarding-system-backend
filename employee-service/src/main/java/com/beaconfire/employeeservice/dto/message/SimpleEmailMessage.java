package com.beaconfire.employeeservice.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimpleEmailMessage {
    private String[] to;
    private String subject;
    private String body;
}

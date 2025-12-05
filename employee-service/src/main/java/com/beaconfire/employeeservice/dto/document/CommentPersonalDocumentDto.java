package com.beaconfire.employeeservice.dto.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentPersonalDocumentDto {
    private Integer userId;
    private String docId;
    private String comment;
}

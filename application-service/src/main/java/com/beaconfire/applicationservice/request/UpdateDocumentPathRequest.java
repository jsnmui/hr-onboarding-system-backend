package com.beaconfire.applicationservice.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDocumentPathRequest {
    // The new path to update, usually an S3 download link
    private String path;
}

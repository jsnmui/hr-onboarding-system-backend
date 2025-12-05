package com.beaconfire.applicationservice.dto.external;

import lombok.Data;

/**
 * This class represents the response format returned by employee-service's S3 APIs.
 * The structure must match what the remote service returns: { "message": "...", "data": ... }
 */
@Data
public class ExternalDataResponse {
    private String message;
    private Object data;
}

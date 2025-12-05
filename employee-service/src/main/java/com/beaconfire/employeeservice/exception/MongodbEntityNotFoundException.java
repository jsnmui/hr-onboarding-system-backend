package com.beaconfire.employeeservice.exception;

import lombok.Getter;

@Getter
public class MongodbEntityNotFoundException extends RuntimeException {
    private final String entityType;
    private final String identifier;

    public MongodbEntityNotFoundException(String entityType, String identifier) {
        super(String.format("%s not found with identifier: %s", entityType, identifier));
        this.entityType = entityType;
        this.identifier = identifier;
    }
}


package com.beaconfire.applicationservice.repository;

import com.beaconfire.applicationservice.entity.DigitalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DigitalDocumentRepository extends JpaRepository<DigitalDocument, Integer> {
    // You can add custom query methods here, like findByType or findByIsRequired if needed.
}


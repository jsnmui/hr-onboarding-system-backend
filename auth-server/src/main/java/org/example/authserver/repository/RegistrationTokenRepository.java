package org.example.authserver.repository;


import org.example.authserver.entity.RegistrationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.Optional;

public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Long> {
    Optional<RegistrationToken> findByToken(String token);
    long countByEmailAndUsedFalseAndExpiryDateAfter(String email, Date now);
    void deleteAllByExpiryDateBefore(Date now);

}


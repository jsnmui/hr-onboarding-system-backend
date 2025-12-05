package org.example.authserver.entity;

import lombok.*;
import javax.persistence.*;
import java.util.*;

@Entity
@Table(name = "registration_token")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "expiration_date", nullable = false)
    private Date expiryDate;


    @Column(name = "used", nullable = false)
    private boolean used = false;

    public boolean isExpired() {
        return expiryDate.before(new Date());
    }
}

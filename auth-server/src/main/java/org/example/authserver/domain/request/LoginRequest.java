// 1. LoginRequest DTO
package org.example.authserver.domain.request;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}

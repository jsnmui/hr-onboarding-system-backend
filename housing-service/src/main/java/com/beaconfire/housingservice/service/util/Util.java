package com.beaconfire.housingservice.service.util;

import com.beaconfire.housingservice.exception.RoleNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

public class Util {

  public static String getUserRole(Authentication authentication) {
    if (authentication == null || authentication.getAuthorities() == null) {
      throw new RoleNotFoundException("Cannot find roles associated to the user");
    }

    return authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .findFirst()
        .orElse(null);
  }

  public static Integer getUserId(Authentication authentication) {
    if (authentication == null || authentication.getAuthorities() == null) {
      throw new RoleNotFoundException("Cannot find roles associated to the user");
    }
    try {
      return Integer.parseInt(authentication.getName());
    } catch (NumberFormatException e) {
      throw new IllegalStateException("User id is not a number");
    }
  }
}

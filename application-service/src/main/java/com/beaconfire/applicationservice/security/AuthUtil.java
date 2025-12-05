package com.beaconfire.applicationservice.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import java.util.function.Function;

public class AuthUtil {

    public static boolean isEmployee(Authentication auth) {
        return hasAuthority(auth, "EMPLOYEE");
    }

    public static boolean isHR(Authentication auth) {
        return hasAuthority(auth, "HR");
    }

    public static boolean isSelf(String pathId, Authentication auth) {
        return pathId.equals(auth.getName());
    }

    private static final ThreadLocal<String> currentToken = new ThreadLocal<>();

    // Feign
    public static void setCurrentToken(String token) {
        currentToken.set(token);
    }

    // Feign
    public static String getCurrentToken() {
        return currentToken.get();
    }

    // Feign
    public static void clear() {
        currentToken.remove();
    }

    private static boolean hasAuthority(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }

    public static void assertEmployeeSelfAccess(String pathUserId, Authentication auth) {
        if (isEmployee(auth) && !isSelf(pathUserId, auth)) {
            throw new AccessDeniedException("You cannot access this onboarding form.");
        }
    }

    public static void assertOwnsEmployeeId(String employeeId,
                                            Authentication auth,
                                            Function<String, Integer> getUserIdByEmployeeIdFunc) {
        if (isEmployee(auth)) {
            String currentUserId = auth.getName(); // From JWT
            Integer ownerUserId = getUserIdByEmployeeIdFunc.apply(employeeId); // From DB

            if (!currentUserId.equals(ownerUserId.toString())) {
                throw new AccessDeniedException("You cannot access this onboarding form.");
            }
        }
    }
}

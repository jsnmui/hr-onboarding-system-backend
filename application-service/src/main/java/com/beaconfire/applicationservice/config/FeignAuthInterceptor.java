package com.beaconfire.applicationservice.config;

import com.beaconfire.applicationservice.security.AuthUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

/**
 * Interceptor that injects the current JWT token into Feign requests.
 */
@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        String token = AuthUtil.getCurrentToken(); // Fetch token from ThreadLocal

        if (token != null) {
            // Inject token into Authorization header for Feign calls
            template.header("Authorization", "Bearer " + token);
        }
    }
}

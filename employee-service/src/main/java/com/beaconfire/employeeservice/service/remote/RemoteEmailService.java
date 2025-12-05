package com.beaconfire.employeeservice.service.remote;

import com.beaconfire.employeeservice.dto.message.SimpleEmailMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("email-service")
public interface RemoteEmailService {
    @GetMapping("email-service/message/serialize")
    ResponseEntity<String> getSerializedMessage(@RequestBody SimpleEmailMessage message);
}

package com.beaconfire.employeeservice.controller;

import com.beaconfire.employeeservice.dto.common.DataResponse;
import com.beaconfire.employeeservice.dto.visa.*;
import com.beaconfire.employeeservice.entity.VisaStatus;
import com.beaconfire.employeeservice.service.VisaService;
import com.beaconfire.employeeservice.util.VisaApplicationStatusTransition;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.util.List;

@RestController
@RequestMapping("visa")
@RequiredArgsConstructor
public class VisaController {
    private final VisaService visaService;

    @PostMapping("apply")
    public DataResponse initVisaApplication(
            @Valid @RequestBody VisaStatusInitDto visaStatusInitDto
    ) {
        visaService.initVisaApplication(visaStatusInitDto);
        return DataResponse
                .builder()
                .message("Visa status added successfully")
                .build();
    }

    @GetMapping("{userId}")
    public DataResponse getAllVisaStatusByUserId(@PathVariable("userId") Integer id) {
        List<VisaStatusDetailDto> visaStatusDetailDtoList = visaService.getAllVisaStatusDetailByUserId(id);
        return DataResponse.builder()
                .message("Find all visa status successfully!")
                .data(visaStatusDetailDtoList)
                .build();
    }

    @GetMapping("detail/{userId}")
    public DataResponse findVisaProfileByUserId(@PathVariable("userId") Integer id) {
        VisaProfileDto visaProfileDto = visaService.getVisaProfileByUserId(id);
        return DataResponse.builder()
                .message("Find visa profile successfully!")
                .data(visaProfileDto)
                .build();
    }

    @PatchMapping("{userId}/{visaStatusId}")
    public DataResponse patchVisaStatusBasicInfoByUserIdAndVisaSatatusId(
            @PathVariable("userId") Integer userId,
            @PathVariable("visaStatusId") String visaStatusId,
            @Valid @RequestBody VisaStatusPatchBasicDto visaStatusPatchBasicDto
    ){
        visaService.updateVisaStatusBasicInfoByUserId(visaStatusPatchBasicDto, userId, visaStatusId);
        return DataResponse.builder()
                .message("Visa status basic info updated successfully!")
                .build();
    }

    // visa application status
    @PostMapping("doc/submit/{userId}/{visaStatusId}")
    public DataResponse update(
            @PathVariable("userId") Integer userId,
            @PathVariable("visaStatusId") String visaStatusId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("docTitle") String docTitle
    ) throws UnsupportedEncodingException {
        // upload
        docTitle = docTitle == null ? file.getOriginalFilename() : docTitle;
        visaService.submitVisaDocument(file, visaStatusId, userId, docTitle);
        return DataResponse
                .builder()
                .message("File uploaded successfully")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("reject")
    public DataResponse rejectVisaApplication(@RequestBody ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        visaService.rejectVisaApplication(reviewVisaStatusRequestDto);
        return DataResponse.builder()
                .message("Visa application is rejected!")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("doc/reject")
    public DataResponse rejectVisaDocument(@RequestBody ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        visaService.rejectVisaDocument(reviewVisaStatusRequestDto);
        return DataResponse.builder()
                .message("Visa document is rejected!")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("revoke")
    public DataResponse revokeVisaApplication(@RequestBody ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        visaService.revokeVisaApplication(reviewVisaStatusRequestDto);
        return DataResponse.builder()
                .message("Visa application is revoked!")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("approve")
    public DataResponse approveVisaApplication(@RequestBody ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        visaService.approveVisaApplication(reviewVisaStatusRequestDto);
        return DataResponse.builder()
                .message("Visa application is approved!")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @PostMapping("doc/approve")
    public DataResponse approveVisaDocument(@RequestBody ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        visaService.approveVisaDocument(reviewVisaStatusRequestDto);
        return DataResponse.builder()
                .message("Visa document is approved!")
                .build();
    }

    @PreAuthorize("hasAuthority('HR')")
    @GetMapping("admin/all")
    public DataResponse findAllVisaProfile() {
        List<VisaProfileDto> visaProfileDtos = visaService.getAllVisaProfiles();
        return DataResponse.builder()
                .message("Find all visa profiles successfully!")
                .data(visaProfileDtos)
                .build();
    }

    @GetMapping("application/status/notify")
    public DataResponse notifyNextStatus(
            @RequestParam("userId") Integer userId,
            @RequestParam("visaStatusId") String visaStatusId
    ) {
        VisaStatus.Status current = visaService.getVisaStatusStatusByUserIdVisaStatusId(userId, visaStatusId);
        visaService.sendEmailForVisaStatusStatus(userId, current, VisaApplicationStatusTransition.Action.None);
        return DataResponse
                .builder()
                .message("Email sent successfully")
                .build();
    }
}
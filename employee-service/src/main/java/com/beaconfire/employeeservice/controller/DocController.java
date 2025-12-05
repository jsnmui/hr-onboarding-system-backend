package com.beaconfire.employeeservice.controller;


import com.beaconfire.employeeservice.dto.visa.VisaStatusInitDto;
import com.beaconfire.employeeservice.dto.common.DataResponse;
import com.beaconfire.employeeservice.dto.document.AddPersonalDocumentDto;
import com.beaconfire.employeeservice.dto.document.CommentPersonalDocumentDto;
import com.beaconfire.employeeservice.entity.PersonalDocument;
import com.beaconfire.employeeservice.service.DocService;
import lombok.AllArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.util.List;


@RestController
@RequestMapping("/document")
@AllArgsConstructor
public class DocController {

    private final DocService docService;

    @GetMapping("all/{userId}")
    public DataResponse findAllPersonalDocumentsByUserId(@PathVariable("userId") Integer id) {
        List<PersonalDocument> docs = docService.getAllPersonalDocumentsByUserId(id);
        return DataResponse.builder().message("Find all documents successfully!").data(docs).build();
    }

    @PostMapping("add")
    public DataResponse addPersonalDocumentByUserId(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Integer userId,
            @RequestParam("title") String title
    ) {
        docService.addAndUploadPersonalDocumentByUserId(
                userId,
                file,
                AddPersonalDocumentDto.builder().title(title).build()
        );
        return DataResponse
                .builder()
                .message("Personal document uploaded successfully")
                .build();
    }

    @PatchMapping("/comment")
    public DataResponse commentPersonalDocument(@RequestBody CommentPersonalDocumentDto commentPersonalDocumentDto) {
        docService.commentPersonalDocumentByUserIdDocId(
                commentPersonalDocumentDto
        );
        return DataResponse
                .builder()
                .message("Personal document commented successfully")
                .build();
    }

    @PostMapping("/upload")
    public DataResponse upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("path") String path
    ) {
        try {
            String url = docService.uploadFile(file, path);
            return DataResponse.builder().message("File uploaded successfully").data(url).build();
        } catch (Exception e) {
            return DataResponse.builder().message("Failed to upload file: " + e.getMessage()).build();
        }
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam String key) {
        try {
            ResponseInputStream<GetObjectResponse> s3Object = docService.downloadFile(key);
            String contentType = s3Object.response().contentType(); // auto-detected by S3
//            byte[] data = s3Object.readAllBytes();
            byte[] data = IOUtils.toByteArray(s3Object);


            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : "application/octet-stream")
                    .body(data);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/preview")
    public DataResponse getFileUrl(@RequestParam String key) {
        try {
            String url = docService.generatePresignedUrl(key);
            return DataResponse.builder().message("File url generated successfully").data(url).build();
        } catch (Exception e) {
            return DataResponse.builder().message("Failed to generate file url: " + e.getMessage()).build();
        }
    }

    @DeleteMapping
    public DataResponse deleteFile(@RequestParam String key) {
        try {
            docService.deleteFile(key);
            return DataResponse.builder().message("File deleted successfully").data("Deleted").build();
        } catch (Exception e) {
            return DataResponse.builder().message("Failed to delete file: " + e.getMessage()).build();
        }
    }
}


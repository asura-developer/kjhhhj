package com.backend.tl1system_fwf_logistics_spring.app.fileManager.controller;

import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManagerDto;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.service.FileManagerService;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.util.FileManagerUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class FileManagerController {

    private final FileManagerService fileManagerService;
    private final HeaderUtil headerUtil;
    private final FileManagerUtil fileManagerUtil;
    private final MsgLocaleUtil msgLocaleUtil;

    @PostMapping("/v1/file-manager/base64/upload/single")
    public PayloadApi<?> base64Upload(HttpServletRequest request,
                                @RequestBody Map<String, String> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        String base64 = body.get("base64") != null ? body.get("base64") : "";

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, base64, 0);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.base64Upload(headers, base64, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/base64/upload/multiple")
    public PayloadApi<?> base64Upload(HttpServletRequest request,
                                @RequestBody List<Map<String, String>> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<String> arrBase64 = new ArrayList<>();

        for (Map<String, String> bd : body){

            String base64 = bd.get("base64") != null ? bd.get("base64") : "";

            arrBase64.add(base64);

        }

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, arrBase64, 0);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.base64Upload(headers, arrBase64, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping("/v1/file-manager/base64-with-thumbnail/upload/single")
    public PayloadApi<?> base64WithThumbnailUpload(HttpServletRequest request,
                                                   @RequestBody Map<String, String> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        String base64 = body.get("base64") != null ? body.get("base64") : "";

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, base64, 1);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.base64Upload(headers, base64, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/base64-with-thumbnail/upload/multiple")
    public PayloadApi<?> base64WithThumbnailUpload(HttpServletRequest request,
                                                   @RequestBody List<Map<String, String>> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<String> arrBase64 = new ArrayList<>();

        for (Map<String, String> bd : body){

            String base64 = bd.get("base64") != null ? bd.get("base64") : "";

            arrBase64.add(base64);

        }

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, arrBase64, 1);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.base64Upload(headers, arrBase64, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping("/v1/file-manager/oss/base64-with-thumbnail/upload/single")
    public PayloadApi<?> ossBase64WithThumbnailUpload(HttpServletRequest request,
                                      @RequestBody Map<String, String> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        String base64 = body.get("base64") != null ? body.get("base64") : "";

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, base64, 1);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.ossBase64Upload(headers, base64, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/oss/base64-with-thumbnail/upload/multiple")
    public PayloadApi<?> ossBase64WithThumbnailUpload(HttpServletRequest request,
                                         @RequestBody List<Map<String, String>> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<String> arrBase64 = new ArrayList<>();

        for (Map<String, String> bd : body){

            String base64 = bd.get("base64") != null ? bd.get("base64") : "";

            arrBase64.add(base64);

        }

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, arrBase64, 1);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.ossBase64Upload(headers, arrBase64, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping("/v1/file-manager/oss/base64/upload/single")
    public PayloadApi<?> ossBase64Upload(HttpServletRequest request,
                                         @RequestBody Map<String, String> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        String base64 = body.get("base64") != null ? body.get("base64") : "";

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, base64, 0);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.ossBase64Upload(headers, base64, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/oss/base64/upload/multiple")
    public PayloadApi<?> ossBase64Upload(HttpServletRequest request,
                                         @RequestBody List<Map<String, String>> body) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<String> arrBase64 = new ArrayList<>();

        for (Map<String, String> bd : body){

            String base64 = bd.get("base64") != null ? bd.get("base64") : "";

            arrBase64.add(base64);

        }

        //VALIDATION
        fileManagerUtil.base64UploadValidation(headers, arrBase64, 0);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.ossBase64Upload(headers, arrBase64, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }



    @PostMapping("/v1/file-manager/form/upload/single")
    public PayloadApi<?> formUpload(HttpServletRequest request,
                                @RequestPart("file") MultipartFile file) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, file, 0);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.formUpload(headers, file, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/form/upload/multiple")
    public PayloadApi<?> formUpload(HttpServletRequest request,
                                @RequestPart("files") List<MultipartFile> files) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, files, 0);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.formUpload(headers, files, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping("/v1/file-manager/form-with-thumbnail/upload/single")
    public PayloadApi<?> formWithThumbnailUpload(HttpServletRequest request,
                                    @RequestPart("file") MultipartFile file) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, file, 1);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.formUpload(headers, file, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }

    @PostMapping("/v1/file-manager/form-with-thumbnail/upload/multiple")
    public PayloadApi<?> formWithThumbnailUpload(HttpServletRequest request,
                                    @RequestPart("files") List<MultipartFile> files) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, files, 1);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.formUpload(headers, files, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping(value = "/v1/file-manager/oss/form/upload/single")
    public PayloadApi<?> ossFormUpload(HttpServletRequest request,
                                   @RequestPart("file") MultipartFile file) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, file, 0);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.ossFormUpload(headers, file, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }
    @PostMapping(value = "/v1/file-manager/oss/form/upload/multiple")
    public PayloadApi<?> ossFormUpload(HttpServletRequest request,
                                   @RequestPart("files") List<MultipartFile> files) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, files, 0);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.ossFormUpload(headers, files, 0);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }

    @PostMapping(value = "/v1/file-manager/oss/form-with-thumbnail/upload/single")
    public PayloadApi<?> ossFormWithThumbnailUpload(HttpServletRequest request,
                                       @RequestPart("file") MultipartFile file) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, file, 1);

        // UPLOAD
        FileManagerDto fileManagerDto = fileManagerService.ossFormUpload(headers, file, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(fileManagerDto)
                .build();
    }
    @PostMapping(value = "/v1/file-manager/oss/form-with-thumbnail/upload/multiple")
    public PayloadApi<?> ossFormWithThumbnailUpload(HttpServletRequest request,
                                       @RequestPart("files") List<MultipartFile> files) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        //VALIDATION
        fileManagerUtil.formUploadValidation(headers, files, 1);

        // UPLOAD
        List<FileManagerDto> filesManagerDto = fileManagerService.ossFormUpload(headers, files, 1);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request,"SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(filesManagerDto))
                .build();
    }
}



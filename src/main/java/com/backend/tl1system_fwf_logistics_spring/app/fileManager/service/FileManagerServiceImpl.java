package com.backend.tl1system_fwf_logistics_spring.app.fileManager.service;

import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManagerDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.configuration.OSSConfig;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileManagerServiceImpl implements FileManagerService{

    private final FileUtil fileUtil;
    private final OSSConfig ossConfig;
    private final AppUtil appUtil;

    @Override
    public FileManagerDto base64Upload(Headers headers, String base64, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        return fileUtil.upload(headers, base64, fileDir, uploadThumbnailStatus);
    }

    @Override
    public List<FileManagerDto> base64Upload(Headers headers, List<String> arrBase64, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        List<FileManagerDto> filesManagerDto = new ArrayList<>();

        for (String base64 : arrBase64){

            FileManagerDto fileManagerDto = fileUtil.upload(headers, base64, fileDir, uploadThumbnailStatus);
            filesManagerDto.add(fileManagerDto);

        }

        return filesManagerDto;
    }

    @Override
    public FileManagerDto ossBase64Upload(Headers headers, String base64, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        return fileUtil.ossUpload(headers, ossConfig, base64, fileDir, uploadThumbnailStatus);

    }

    @Override
    public List<FileManagerDto> ossBase64Upload(Headers headers, List<String> arrBase64, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        List<FileManagerDto> filesManagerDto = new ArrayList<>();

        for (String base64 : arrBase64){

            FileManagerDto fileManagerDto = fileUtil.ossUpload(headers, ossConfig, base64, fileDir, uploadThumbnailStatus);
            filesManagerDto.add(fileManagerDto);

        }

        return filesManagerDto;

    }

    @Override
    public FileManagerDto formUpload(Headers headers, MultipartFile file, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        return fileUtil.upload(headers, file, fileDir, uploadThumbnailStatus);

    }

    @Override
    public List<FileManagerDto> formUpload(Headers headers, List<MultipartFile> files, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        List<FileManagerDto> filesManagerDto = new ArrayList<>();

        for (MultipartFile file : files){

            FileManagerDto fileManagerDto = fileUtil.upload(headers, file, fileDir, uploadThumbnailStatus);
            filesManagerDto.add(fileManagerDto);

        }

        return filesManagerDto;
    }

    @Override
    public FileManagerDto ossFormUpload(Headers headers, MultipartFile file, Integer uploadThumbnailStatus) {

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        return fileUtil.ossUpload(headers, ossConfig, file, fileDir, uploadThumbnailStatus);
    }

    @Override
    public List<FileManagerDto> ossFormUpload(Headers headers, List<MultipartFile> files, Integer uploadThumbnailStatus) {

        List<FileManagerDto> filesManagerDto = new ArrayList<>();

        LocalDate date = appUtil.utcToLocalDate(headers.getTimezone(), LocalDateTime.now());

        String fileDir = date.getYear() + "/" + date.getMonthValue() + "/" + date.getDayOfMonth();

        for (MultipartFile file : files){

            FileManagerDto fileManagerDto = fileUtil.ossUpload(headers, ossConfig, file, fileDir, uploadThumbnailStatus);
            filesManagerDto.add(fileManagerDto);

        }

        return filesManagerDto;
    }



}

package com.backend.tl1system_fwf_logistics_spring.util;

import com.aliyun.oss.ClientConfiguration;
import com.aliyun.oss.OSSClient;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManager;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManagerDto;
import com.backend.tl1system_fwf_logistics_spring.app.fileManager.repository.FileManagerRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.configuration.OSSConfig;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.codec.binary.Base64;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class FileUtil {

    @Value("${file.base-url}")
    private String fileBaseUrl;

    @Value("${file.server-upload-path}")
    private String fileServerUploadPath;

    private volatile OSSClient ossClient = null;
    private final FileManagerRepository fileManagerRepository;
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private AppUtil appUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }

    private void createHeaderRow(String sheetName,
                                 String title,
                                 String[] columData){

        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet(sheetName);
        Row row = sheet.createRow(0);

        // *** TITLE ***
        CellStyle styleTitle = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(16);
        styleTitle.setFont(font);
        styleTitle.setAlignment(HorizontalAlignment.CENTER);
        styleTitle.setVerticalAlignment(VerticalAlignment.CENTER);

        row.setHeight((short)(row.getHeight() * 2));
        createCell(row,0, title, styleTitle);
        sheet.addMergedRegion(new CellRangeAddress(0,0,0,columData.length - 1));
        // *** END TITLE ***

        // *** TABLE COLUMN ***
        CellStyle styleColumn = workbook.createCellStyle();
        XSSFFont fontColumn = workbook.createFont();
        row = sheet.createRow(1);
        row.setHeight((short)(row.getHeight() * 1.5));
        fontColumn.setBold(true);
        fontColumn.setFontHeight(14);
//        fontColumn.setColor(IndexedColors.WHITE.getIndex());
        styleColumn.setFont(fontColumn);
        styleColumn.setAlignment(HorizontalAlignment.CENTER);
        styleColumn.setVerticalAlignment(VerticalAlignment.CENTER);

        styleColumn.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleColumn.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());

        styleColumn.setBorderTop(BorderStyle.THIN);
        styleColumn.setBorderBottom(BorderStyle.THIN);
        styleColumn.setBorderLeft(BorderStyle.THIN);
        styleColumn.setBorderRight(BorderStyle.THIN);

        for (int i = 0; i < columData.length; i++) {
            createCell(row, i, columData[i], styleColumn);
        }
        // *** END TABLE COLUMN ***
    }
    private void writeExcelRowData(List<Object[]> rowData, boolean isAcceptMerge){

        appUtil = new AppUtil();
        int rowCount = 2;
        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(12);
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        for (Object[] object : rowData) {
            Row row = sheet.createRow(rowCount++);
            int columnCount = 0;

            for (Object o : object) {
                createCell(row, columnCount++, o, style);
            }
        }

        if(isAcceptMerge) {
            int numOfColumns = sheet.getRow(2).getPhysicalNumberOfCells();

            int columnIndex = 0;

            while (columnIndex < numOfColumns) {

                int firstRow;
                int lastRow;

                for (int rowIndex = 2; rowIndex < sheet.getPhysicalNumberOfRows(); rowIndex++) {

                    Cell cell = sheet.getRow(rowIndex).getCell(columnIndex);

                    if (!appUtil.isNumber(sheet.getRow(rowIndex).getCell(columnIndex).toString())) {

                        String value = sheet.getRow(rowIndex).getCell(columnIndex).toString();

                        if (rowIndex < (sheet.getPhysicalNumberOfRows() - 1)) {

                            String value1 = sheet.getRow(rowIndex).getCell(columnIndex).toString();
                            firstRow = rowIndex;
                            lastRow = rowIndex + 1;
                            boolean isMerge = false;
                            while (Objects.equals(value1, sheet.getRow(lastRow).getCell(columnIndex).toString())) {
                                isMerge = true;
                                lastRow++;
                                if (lastRow > (sheet.getPhysicalNumberOfRows() - 1)) {
                                    break;
                                }
                            }
                            lastRow--;

                            if (isMerge) {
                                cell.setCellValue(value);
                                sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, columnIndex, columnIndex));
                                rowIndex = lastRow;
                            }
                        }
                    }
                }
                columnIndex++;
            }
        }
    }
    private void createCell(Row row, int columnCount, Object value, CellStyle style){
        sheet.autoSizeColumn(columnCount);
        Cell cell = row.createCell(columnCount);
        if (value instanceof Integer){
            cell.setCellValue((Integer) value);
        }
        else if(value instanceof Double){
            cell.setCellValue((Double) value);
        }
        else if(value instanceof Boolean){
            cell.setCellValue((Boolean) value);
        }
        else if(value instanceof Long){
            cell.setCellValue((Long) value);
        }
        else {
            cell.setCellValue((String) value);
        }
        cell.setCellStyle(style);
    }
    private String compressImage(String base64Image, double scale, float quality) throws IOException {

        byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Image);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(inputStream)
                .scale(scale) // Scale the image, 1.0 means keep original size
                .outputQuality(quality) // Quality, 1.0 means 100% quality
                .toOutputStream(outputStream);

        byte[] compressedImageBytes = outputStream.toByteArray();
        return java.util.Base64.getEncoder().encodeToString(compressedImageBytes);
    }

    private MultipartFile compressImage(MultipartFile imageFile, double scale, float quality) throws IOException {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Compress the image using Thumbnailator
        Thumbnails.of(imageFile.getInputStream())
                .scale(scale)  // Scale the image; 1.0 means keep original size
                .outputQuality(quality)  // Quality; 1.0 means 100% quality
                .toOutputStream(outputStream);

        byte[] compressedImageBytes = outputStream.toByteArray();

        // Convert compressed image bytes to MultipartFile
        return new MultipartFile() {
            @Override
            public String getName() {
                return imageFile.getName();
            }

            @Override
            public String getOriginalFilename() {
                return imageFile.getOriginalFilename();
            }

            @Override
            public String getContentType() {
                return imageFile.getContentType();
            }

            @Override
            public boolean isEmpty() {
                return compressedImageBytes.length == 0;
            }

            @Override
            public long getSize() {
                return compressedImageBytes.length;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return compressedImageBytes;
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(compressedImageBytes);
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                FileOutputStream outputStream = new FileOutputStream(dest);
                outputStream.write(compressedImageBytes);
                outputStream.close();
            }
        };
    }

    private double scaleImage(byte[] imageByte, int maxPixel) throws IOException {

        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageByte);

        BufferedImage bufferedImage = ImageIO.read(inputStream);

        int orgWidth = bufferedImage.getWidth();
        int orgHeight = bufferedImage.getHeight();

        double scale = 1;

        if (orgWidth >= orgHeight && orgWidth > maxPixel){

            int widthDeducted = orgWidth - maxPixel;
            scale = (100 - ((double) (widthDeducted * 100) / orgWidth)) / 100;

        }
        else if(orgHeight >= orgWidth && orgHeight > maxPixel){

            int heightDeducted = orgHeight - maxPixel;
            scale = (100 - ((double) (heightDeducted * 100) / orgHeight)) / 100;

        }

        return scale;
    }
    private double scaleImage(MultipartFile file, int maxPixel) throws IOException {

        ByteArrayInputStream inputStream = new ByteArrayInputStream(file.getBytes());

        BufferedImage bufferedImage = ImageIO.read(inputStream);

        int orgWidth = bufferedImage.getWidth();
        int orgHeight = bufferedImage.getHeight();

        double scale = 1;

        if (orgWidth >= orgHeight && orgWidth > maxPixel){

            int widthDeducted = orgWidth - maxPixel;
            scale = (100 - ((double) (widthDeducted * 100) / orgWidth)) / 100;

        }
        else if(orgHeight >= orgWidth && orgHeight > maxPixel){

            int heightDeducted = orgHeight - maxPixel;
            scale = (100 - ((double) (heightDeducted * 100) / orgHeight)) / 100;

        }

        return scale;
    }

    private String getUrl(String name) {
        return fileBaseUrl + name;
    }

    private void initOSS(OSSConfig ossConfig) {
        if (ossClient == null) {
            synchronized (FileUtil.class) {
                if (ossClient == null) {
                    ossClient = new OSSClient(ossConfig.getEndpoint(),
                            new DefaultCredentialProvider(ossConfig.getAccessKey(), ossConfig.getAccessKeySecret()),
                            new ClientConfiguration());
                }
            }
        }
    }

    private String getOriginalFilename(MultipartFile file, boolean withExtension) {

        String originalFilename = file.getOriginalFilename();

        if (!withExtension) {

            if (originalFilename == null || originalFilename.isEmpty()) {
                return "";
            }

            int lastDotIndex = originalFilename.lastIndexOf(".");

            // If there's no dot or it's the first character (hidden files), return the whole filename
            if (lastDotIndex == -1 || lastDotIndex == 0) {
                return originalFilename;
            }

            originalFilename = originalFilename.substring(0, lastDotIndex);
        }

        return originalFilename;
    }

    public String getExtension(String name) {

        int dotLastIndex = name.lastIndexOf(".");
        return name.substring(dotLastIndex + 1);

    }
//    public String getFileType(String name) {
//
//        if (Strings.isNotBlank(name)) {
//            String[] mimeTypes = name.split("/");
//            return mimeTypes[0];
//        }
//        return null;
//    }
    public String getFileType(MultipartFile file) {

        Tika tika = new Tika();
        String fileType;
        try {
            fileType = tika.detect(file.getInputStream());
            if (Strings.isNotBlank(fileType)) {
                String[] mimeTypes = fileType.split("/");
                fileType = mimeTypes[0];
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "application/octet-stream"; // Default fallback
        }
        return fileType;
    }

    public void exportToExcel(String fileName,
                              String sheetName,
                              String title,
                              String[] columnData,
                              List<Object[]> rowData,
                              boolean isAcceptMerge,
                              HttpServletResponse response) throws IOException {

        fileName = fileName.replaceAll(" ", "_");

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(Calendar.getInstance().getTime());
        fileName = fileName + "_" + timeStamp;

        response.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=" + fileName +".xlsx";
        response.setHeader(headerKey, headerValue);

        createHeaderRow(sheetName, title, columnData);
        writeExcelRowData(rowData, isAcceptMerge);
        ServletOutputStream outputSteam = response.getOutputStream();
        workbook.write(outputSteam);
        workbook.close();

        outputSteam.close();
    }

    public boolean isBase64(String base64){

        boolean status = false;

        if (Strings.isNotBlank(base64)) {

            Pattern BASE64_PATTERN = Pattern.compile(
                    "^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{3}=)?$"
            );

            String [] arrBase64 = base64.split(",");

            if (arrBase64.length == 2) {

                if (Strings.isNotBlank(getBase64Extension(base64)) && Strings.isNotBlank(getBase64FileType(base64))) {

                    status = BASE64_PATTERN.matcher(arrBase64[1]).matches();

                }

            }
        }

        return status;
    }
    public String getBase64Extension(String base64) {

        String extension = "";

        String [] arrBase64 = base64.split(",");

        if (arrBase64.length == 2){

            String fileInfo = arrBase64[0];
            String [] arrFileInfo = fileInfo.split("/");

            if (arrFileInfo.length == 2){

                String [] arr = arrFileInfo[1].split(";");

                if (arr.length == 2){

                    extension = arr[0];
                }
            }
        }

        return extension;

    }

    public String getBase64FileType(String base64) {

        String fileType = "";

        String [] arrBase64 = base64.split(",");

        if (arrBase64.length == 2){

            String fileInfo = arrBase64[0];
            String [] arrFileInfo = fileInfo.split("/");

            if (arrFileInfo.length == 2){

                String [] arr = arrFileInfo[0].split(":");

                if (arr.length == 2){

                    fileType = arr[1];
                }
            }
        }

        return fileType;

    }

    public FileManagerDto ossUpload(Headers headers, OSSConfig ossConfig, String base64, String fileDir, Integer uploadThumbnailStatus){

        FileManager fileManager = null;

        initOSS(ossConfig);

        String extension = getBase64Extension(base64);
        String fileType = getBase64FileType(base64);
        String fileName = String.format("%s.%s", UUID.randomUUID(), extension);

        String fileUrl;

        String thumbnailUrl = null;

        fileDir = Strings.isNotBlank(fileDir) ? fileDir : "";

        if (!fileDir.isEmpty()) {

            if (!fileDir.endsWith("/")) {
                fileDir = fileDir.concat("/");
            }

        }

        var objectFileName = fileDir + fileName;

        byte[] imageByte = Base64.decodeBase64(base64.split(",")[1]);

        InputStream inputFileStream = new ByteArrayInputStream(imageByte);

        ossClient.putObject(ossConfig.getBucketName(), objectFileName, inputFileStream);

        var requestFileObjectURL = new GeneratePresignedUrlRequest(ossConfig.getBucketName(), objectFileName);

        // EXPIRED 10 YEARS
        Date expiration = new Date(new Date().getTime() + 315360000L * 1000);

        requestFileObjectURL.setExpiration(expiration);

        fileUrl = ossClient.generatePresignedUrl(requestFileObjectURL).toString();
        fileUrl = fileUrl.replace("http", "https");

        if (uploadThumbnailStatus == 1){

            var objectThumbnailName = fileDir + "thumbnail/" + fileName;

            try {

                double scale = scaleImage(imageByte, 300);
                String compressImageBase64 = compressImage(base64.split(",")[1], scale, 0.8f);
                byte[] thumbnailByte = Base64.decodeBase64(compressImageBase64);

                InputStream inputThumbnailStream = new ByteArrayInputStream(thumbnailByte);

                ossClient.putObject(ossConfig.getBucketName(), objectThumbnailName, inputThumbnailStream);

                var requestThumbnailObjectURL = new GeneratePresignedUrlRequest(ossConfig.getBucketName(), objectThumbnailName);
                requestThumbnailObjectURL.setExpiration(expiration);

                thumbnailUrl = ossClient.generatePresignedUrl(requestThumbnailObjectURL).toString();
                thumbnailUrl = thumbnailUrl.replace("http", "https");

            } catch (IOException e) {

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());

            }
        }


        // SAVE TO FILE MANAGER
        fileManager = new FileManager();
        fileManager.setCompany(headers.getCompany());
        fileManager.setFileTitle(null);
        fileManager.setFileUrl(fileUrl);
        fileManager.setThumbnailUrl(thumbnailUrl);
        fileManager.setFileType(fileType);
        fileManager.setFileExtension(extension);
        fileManager.setVisibleStatus(1);
        fileManager.setEnableStatus(1);
        fileManager.setDeletedStatus(0);
        fileManagerRepository.save(fileManager);


        return FileManagerDto.builder()
                .fileManagerId(fileManager.getFileManagerId())
                .fileTitle(null)
                .fileUrl(fileUrl)
                .thumbnailUrl(thumbnailUrl)
                .fileType(fileType)
                .fileExtension(extension)
                .build();

    }
    public FileManagerDto ossUpload(Headers headers, OSSConfig ossConfig, MultipartFile file, String fileDir, Integer uploadThumbnailStatus) {

        FileManager fileManager = null;

        initOSS(ossConfig);

        String fileTitle = getOriginalFilename(file, false);

        String extension = getExtension(Objects.requireNonNull(file.getOriginalFilename()));
        String fileType = null;
        String fileName = String.format("%s.%s", UUID.randomUUID(), extension);

        String fileUrl;
        String thumbnailUrl = null;

        float size = file.getSize();
        float sizeToKb = Math.round(size/1000);

        fileDir = Strings.isNotBlank(fileDir) ? fileDir : "";

        if (!fileDir.isEmpty()) {

            if (!fileDir.endsWith("/")) {
                fileDir = fileDir.concat("/");
            }

        }

        try {

            Path path = Paths.get(fileName);
            String mimeType = Files.probeContentType(path);
            fileType = getFileType(file);
            System.out.println("fileType " + fileType);

            var objectFileName = fileDir + fileName;

            ossClient.putObject(ossConfig.getBucketName(), objectFileName, file.getInputStream());

            var requestFileObjectURL = new GeneratePresignedUrlRequest(ossConfig.getBucketName(), objectFileName);

            // EXPIRED 10 YEARS
            Date expiration = new Date(new Date().getTime() + 315360000L * 1000);

            requestFileObjectURL.setExpiration(expiration);

            fileUrl = ossClient.generatePresignedUrl(requestFileObjectURL).toString();
            fileUrl = fileUrl.replace("http", "https");

            if (uploadThumbnailStatus == 1){

                var objectThumbnailName = fileDir + "thumbnail/" + fileName;

                double scale = scaleImage(file, 300);

                MultipartFile thumbnailFile = compressImage(file, scale, 0.8f);

                ossClient.putObject(ossConfig.getBucketName(), objectThumbnailName, thumbnailFile.getInputStream());

                var requestThumbnailObjectURL = new GeneratePresignedUrlRequest(ossConfig.getBucketName(), objectThumbnailName);
                requestThumbnailObjectURL.setExpiration(expiration);

                thumbnailUrl = ossClient.generatePresignedUrl(requestThumbnailObjectURL).toString();
                thumbnailUrl = thumbnailUrl.replace("http", "https");

            }

        } catch (IOException e) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());

        }

        // SAVE TO FILE MANAGER
        fileManager = new FileManager();
        fileManager.setCompany(headers.getCompany());
        fileManager.setFileTitle(fileTitle);
        fileManager.setFileUrl(fileUrl);
        fileManager.setThumbnailUrl(thumbnailUrl);
        fileManager.setFileType(fileType);
        fileManager.setFileExtension(extension);
        fileManager.setVisibleStatus(1);
        fileManager.setEnableStatus(1);
        fileManager.setDeletedStatus(0);
        fileManagerRepository.save(fileManager);

        return FileManagerDto.builder()
                .fileManagerId(fileManager.getFileManagerId())
                .fileTitle(fileTitle)
                .fileUrl(fileUrl)
                .thumbnailUrl(thumbnailUrl)
                .fileType(fileType)
                .fileExtension(extension)
                .build();
    }

    public FileManagerDto upload(Headers headers, MultipartFile file, String fileDir, Integer uploadThumbnailStatus) {

        FileManager fileManager = null;

        String fileTitle = getOriginalFilename(file, false);

        String extension = getExtension(Objects.requireNonNull(file.getOriginalFilename()));
        String fileType = null;
        String fileName = String.format("%s.%s", UUID.randomUUID(), extension);
        float size = file.getSize();
        float sizeToKb = Math.round(size/1000);

        String directory = Strings.isNotBlank(fileDir) ? fileDir : "";
        String directoryFile = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + fileName;

        String fileUrl = getUrl((Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + fileName);
        Path filePath = Paths.get(fileServerUploadPath + directoryFile);

        String thumbnailUrl = null;
        Path thumbnailPath = null;

        File dir = new File(fileServerUploadPath + directory);

        if (!dir.exists()){

            dir.mkdirs();

        }

        try {

            String mimeType = Files.probeContentType(filePath);
            fileType = getFileType(file);

            Files.copy(file.getInputStream(), filePath);

        } catch (IOException e) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());

        }

        if (uploadThumbnailStatus == 1){

            String directoryThumbnail = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + "thumbnail";
            String directoryThumbnailFile = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + "thumbnail/" + fileName;

            thumbnailUrl = getUrl(directoryThumbnailFile);

            File dirThumbnail = new File(fileServerUploadPath + directoryThumbnail);
            thumbnailPath = Paths.get(fileServerUploadPath + directoryThumbnailFile);

            if (!dirThumbnail.exists()){

                dirThumbnail.mkdirs();

            }

            try {

                double scale = scaleImage(file, 300);

                MultipartFile thumbnailFile = compressImage(file, scale, 0.8f);

                Files.copy(thumbnailFile.getInputStream(), thumbnailPath);


            } catch (IOException e) {

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());

            }

        }

        // SAVE TO FILE MANAGER DATABASE
        fileManager = new FileManager();
        fileManager.setCompany(headers.getCompany());
        fileManager.setFileTitle(fileTitle);
        fileManager.setFilePath(filePath.toString());
        fileManager.setFileUrl(fileUrl);
        fileManager.setThumbnailPath(thumbnailPath != null ? thumbnailPath.toString() : null);
        fileManager.setThumbnailUrl(thumbnailUrl);
        fileManager.setFileType(fileType);
        fileManager.setFileExtension(extension);
        fileManager.setVisibleStatus(1);
        fileManager.setEnableStatus(1);
        fileManager.setDeletedStatus(0);
        fileManagerRepository.save(fileManager);

        return FileManagerDto.builder()
                .fileManagerId(fileManager.getFileManagerId())
                .fileTitle(fileTitle)
                .fileUrl(fileUrl)
                .thumbnailUrl(thumbnailUrl)
                .fileType(fileType)
                .fileExtension(extension)
                .build();
    }

    public FileManagerDto upload(Headers headers, String base64, String fileDir, Integer uploadThumbnailStatus) {

        FileManager fileManager = null;

        String extension = getBase64Extension(base64);
        String fileType = getBase64FileType(base64);
        String fileName = String.format("%s.%s", UUID.randomUUID(), extension);

        String directory = Strings.isNotBlank(fileDir) ? fileDir : "";
        String directoryFile = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + fileName;

        String fileUrl = getUrl(directoryFile);
        Path filePath = Paths.get(fileServerUploadPath + directoryFile);

        String thumbnailUrl = null;
        Path thumbnailPath = null;

        File dir = new File(fileServerUploadPath + directory);

        byte[] imageByte = Base64.decodeBase64(base64.split(",")[1]);

        if (!dir.exists()){

            dir.mkdirs();

        }

        try {

            new FileOutputStream(filePath.toString()).write(imageByte);

        } catch (IOException e) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());

        }


        if (uploadThumbnailStatus == 1){

            String directoryThumbnail = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + "thumbnail";
            String directoryThumbnailFile = (Strings.isNotBlank(fileDir) ? fileDir + "/" : "") + "thumbnail/" + fileName;

            thumbnailUrl = getUrl(directoryThumbnailFile);

            File dirThumbnail = new File(fileServerUploadPath + directoryThumbnail);
            thumbnailPath = Paths.get(fileServerUploadPath + directoryThumbnailFile);

            if (!dirThumbnail.exists()){

                dirThumbnail.mkdirs();

            }

            try {

                double scale = scaleImage(imageByte, 300);

                String compressImageBase64 = compressImage(base64.split(",")[1], scale, 0.8f);

                byte[] thumbnailByte = Base64.decodeBase64(compressImageBase64);

                new FileOutputStream(thumbnailPath.toString()).write(thumbnailByte);


            } catch (IOException e) {

                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());

            }

        }

        // SAVE TO FILE MANAGER
        fileManager = new FileManager();
        fileManager.setCompany(headers.getCompany());
        fileManager.setFileTitle(null);
        fileManager.setFilePath(filePath.toString());
        fileManager.setFileUrl(fileUrl);
        fileManager.setThumbnailPath(thumbnailPath != null ? thumbnailPath.toString() : null);
        fileManager.setThumbnailUrl(thumbnailUrl);
        fileManager.setFileType(fileType);
        fileManager.setFileExtension(extension);
        fileManager.setVisibleStatus(1);
        fileManager.setEnableStatus(1);
        fileManager.setDeletedStatus(0);
        fileManagerRepository.save(fileManager);


        return FileManagerDto.builder()
                .fileManagerId(fileManager.getFileManagerId())
                .fileTitle(null)
                .fileUrl(fileUrl)
                .thumbnailUrl(thumbnailUrl)
                .fileType(fileType)
                .fileExtension(extension)
                .build();

    }

}

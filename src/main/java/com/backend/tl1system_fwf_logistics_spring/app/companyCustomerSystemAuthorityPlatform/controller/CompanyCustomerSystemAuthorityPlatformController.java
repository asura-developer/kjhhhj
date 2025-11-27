package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.service.CompanyCustomerSystemAuthorityPlatformService;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.util.CompanyCustomerSystemAuthorityPlatformUtil;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Data;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.*;
import com.backend.tl1system_fwf_logistics_spring.mail.EmailService;
import com.backend.tl1system_fwf_logistics_spring.telegram.TelegramBot;
import com.backend.tl1system_fwf_logistics_spring.util.*;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
@Slf4j
public class CompanyCustomerSystemAuthorityPlatformController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanyCustomerSystemAuthorityPlatformService companyCustomerSystemAuthorityPlatformService;
    private final CompanyCustomerSystemAuthorityPlatformUtil companyCustomerSystemAuthorityPlatformUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/company-customer-system-authority-platform/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize,
                                              @RequestBody CompanyCustomerSystemAuthorityPlatformFilterDto filterDto,
                                              HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        CompanyCustomerSystemAuthorityPlatformFilterDto defaultFilter = CompanyCustomerSystemAuthorityPlatformFilterDto
               .builder()
               .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
               .activeStatus(1)
               .enableStatus(1)
               .sorting(sorts)
               .build();

        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityPlatformUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companyCustomerSystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityPlatformUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority-platform/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody CompanyCustomerSystemAuthorityPlatformFilterDto filterDto,
                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityPlatformUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companyCustomerSystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityPlatformUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority-platform/detail")
    public PayloadApi<?> getDetail(@RequestBody CompanyCustomerSystemAuthorityPlatformDetailDto companyCustomerSystemAuthorityPlatformDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformService.getDetailByCompanyCustomerSystemAuthorityPlatformId(headers, companyCustomerSystemAuthorityPlatformDetailDto.companyCustomerSystemAuthorityPlatformId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyCustomerSystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority-platform/create")
    public PayloadApi<?> create(@RequestBody @Valid CompanyCustomerSystemAuthorityPlatformCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companyCustomerSystemAuthorityPlatformUtil.createValidation(headers, createDto);

        // DATA MAPPING
        CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformUtil.companyCustomerSystemAuthorityPlatformCreateDtoToCompanyCustomerSystemAuthorityPlatform(createDto);

        // DATA GENERATE
        CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatformData = companyCustomerSystemAuthorityPlatformUtil.data(headers, companyCustomerSystemAuthorityPlatform, 0);

        // DATA EXECUTE
        UUID companyCustomerSystemAuthorityPlatformId = companyCustomerSystemAuthorityPlatformService.save(headers, companyCustomerSystemAuthorityPlatformData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyCustomerSystemAuthorityPlatformId", companyCustomerSystemAuthorityPlatformId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority-platform/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanyCustomerSystemAuthorityPlatformUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companyCustomerSystemAuthorityPlatformUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform = companyCustomerSystemAuthorityPlatformUtil.companyCustomerSystemAuthorityPlatformUpdateDtoToCompanyCustomerSystemAuthorityPlatform(updateDto);

        // DATA GENERATE
        CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatformData = companyCustomerSystemAuthorityPlatformUtil.data(headers, companyCustomerSystemAuthorityPlatform, 1);

        // DATA EXECUTE
        UUID companyCustomerSystemAuthorityPlatformId = companyCustomerSystemAuthorityPlatformService.save(headers, companyCustomerSystemAuthorityPlatformData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyCustomerSystemAuthorityPlatformId", companyCustomerSystemAuthorityPlatformId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-customer-system-authority-platform/report-excel/list")
    public void getReportList(@RequestBody CompanyCustomerSystemAuthorityPlatformFilterDto filterDto,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        // AUTHORITY CHECK
        // authorityUtil.verify(headers, List.of(""), 1);

        // CREATE FILE NAME
        String fileName = null;  //String fileName = filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // Export from Interface, Maximum 1000 records
        // Export and attach with email all records


        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityPlatformUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyCustomerSystemAuthorityPlatformUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityPlatformUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = companyCustomerSystemAuthorityPlatformService.getListExport(headers, filter, fields, sorting, columnData);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();


        String pathToAttachment = directoryPath + fileName + ".xlsx";
        String password = "";

        ExportFileUtil exportFileUtil = new ExportFileUtil();
        exportFileUtil.exportToExcel(workBookList, pathToAttachment, password);

        // ** SET RESPONSE HEADERS
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName + ".xlsx");

        // ** GET THE ENCRYPTED FILE AS A BYTE ARRAY
        byte[] encryptedFile = Files.readAllBytes(Paths.get(pathToAttachment));


        // ** CREATE A TEMPORARY FILE FOR THE EXCEL
        Files.write(Paths.get(pathToAttachment), encryptedFile);

        //SEND THE EMAIL WITH THE ATTACHMENT
        String recipientEmail = ""; // Replace with the recipient's email address
        String emailSubject = "";
        String emailText = "";

    //    emailService.sendMessageWithAttachment(recipientEmail, emailSubject, emailText, pathToAttachment, fileName+".xlsx");

        //ADD CHAT ID or GROUP CHAT ID
        String chatId = "";
        String messageText = "";
    //    telegramBot.sendMessageWithDocument(chatId, messageText, encryptedFile, fileName + ".xlsx");


        // ** WRITE THE FILE CONTENT TO THE RESPONSE OUTPUT STREAM
        ServletOutputStream outputStream = response.getOutputStream();
        outputStream.write(encryptedFile);
        outputStream.close();

    }




    // EXPORT DPF
    @PostMapping("/v1/company-customer-system-authority-platform/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody CompanyCustomerSystemAuthorityPlatformFilterDto filterDto,
                                               HttpServletRequest request) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        // AUTHORITY CHECK
        // authorityUtil.verify(headers, List.of(""), 1);

        // CREATE FILE NAME
        String fileName = null; //filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // DATA GENERATE
        Map<String, Object> filter = companyCustomerSystemAuthorityPlatformUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyCustomerSystemAuthorityPlatformUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = companyCustomerSystemAuthorityPlatformUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = companyCustomerSystemAuthorityPlatformService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil companyCustomerSystemAuthorityPlatformListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(companyCustomerSystemAuthorityPlatformListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(companyCustomerSystemAuthorityPlatformListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(companyCustomerSystemAuthorityPlatformListWorkBook, ownerpass, userpass);


        String pathToAttachment = directoryPath + fileName + ".pdf";
        Files.write(Paths.get(pathToAttachment), pdfBytes);

        // Send the email with the attachment
        String recipientEmail = "examle123@gmail.com"; // Replace with the recipient's email address
        String emailSubject = "";
        String emailText = "Please find the attached PDF file.";

        emailService.sendMessageWithAttachment(recipientEmail, emailSubject, emailText, pathToAttachment, fileName+".pdf");


        //ADD CHAT ID Or GROUP CHAT ID
        String chatId = "";
        String messageText = "Here is the PDF file you requested.";
        telegramBot.sendMessageWithDocument(chatId, messageText, pdfBytes, fileName + ".pdf");

        // Prepare response entity to return the PDF as an attachment
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);
        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName + ".pdf");

//        return ResponseEntity.ok()
//                .headers(header)
//                .contentType(MediaType.APPLICATION_PDF)
//                .contentLength(pdfBytes.length)
//                .body(resource);


        return null;
    }

}

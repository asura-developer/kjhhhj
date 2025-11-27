package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.service.CompanySystemAuthorityPlatformService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.util.CompanySystemAuthorityPlatformUtil;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.base.language.SaveTitleDto;
import com.backend.tl1system_fwf_logistics_spring.base.language.TitleFilterDto;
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
public class CompanySystemAuthorityPlatformController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanySystemAuthorityPlatformService companySystemAuthorityPlatformService;
    private final CompanySystemAuthorityPlatformUtil companySystemAuthorityPlatformUtil;
    private final TitleUtil titleUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;


    @PostMapping("/v1/company-system-authority-platform/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody CompanySystemAuthorityPlatformFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        CompanySystemAuthorityPlatformFilterDto defaultFilter = CompanySystemAuthorityPlatformFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = companySystemAuthorityPlatformUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companySystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityPlatformUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companySystemAuthorityPlatform = companySystemAuthorityPlatformService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companySystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody CompanySystemAuthorityPlatformFilterDto filterDto,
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
        Map<String, Object> filter = companySystemAuthorityPlatformUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companySystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityPlatformUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companySystemAuthorityPlatform = companySystemAuthorityPlatformService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companySystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/detail")
    public PayloadApi<?> getDetail(@RequestBody CompanySystemAuthorityPlatformDetailDto companySystemAuthorityPlatformDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> companySystemAuthorityPlatform = companySystemAuthorityPlatformService.getDetailByCompanySystemAuthorityPlatformId(headers, companySystemAuthorityPlatformDetailDto.companySystemAuthorityPlatformId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companySystemAuthorityPlatform)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/create")
    public PayloadApi<?> create(@RequestBody @Valid CompanySystemAuthorityPlatformCreateDto companySystemAuthorityPlatformCreateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companySystemAuthorityPlatformUtil.createValidation(headers, companySystemAuthorityPlatformCreateDto);

        // DATA MAPPING
        CompanySystemAuthorityPlatform companySystemAuthorityPlatform = companySystemAuthorityPlatformUtil.companySystemAuthorityPlatformCreateDtoToCompanySystemAuthorityPlatform(companySystemAuthorityPlatformCreateDto);

        // DATA GENERATE
        CompanySystemAuthorityPlatform companySystemAuthorityPlatformData = companySystemAuthorityPlatformUtil.data(headers, companySystemAuthorityPlatform, 0);

        // DATA EXECUTE
        UUID companySystemAuthorityPlatformId = companySystemAuthorityPlatformService.save(headers, companySystemAuthorityPlatformData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companySystemAuthorityPlatformId", companySystemAuthorityPlatformId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanySystemAuthorityPlatformUpdateDto companySystemAuthorityPlatformUpdateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companySystemAuthorityPlatformUtil.updateValidation(headers, companySystemAuthorityPlatformUpdateDto);

        // DATA MAPPING
        CompanySystemAuthorityPlatform companySystemAuthorityPlatform = companySystemAuthorityPlatformUtil.companySystemAuthorityPlatformUpdateDtoToCompanySystemAuthorityPlatform(companySystemAuthorityPlatformUpdateDto);

        // DATA GENERATE
        CompanySystemAuthorityPlatform companySystemAuthorityPlatformData = companySystemAuthorityPlatformUtil.data(headers, companySystemAuthorityPlatform, 1);

        // DATA EXECUTE
        UUID companySystemAuthorityPlatformId = companySystemAuthorityPlatformService.save(headers, companySystemAuthorityPlatformData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companySystemAuthorityPlatformId", companySystemAuthorityPlatformId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/company-system-authority-platform-title/list")
    public PayloadApi<?> getCompanySystemAuthorityPlatformTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_system_authority_platform_title", "company_system_authority_platform_id", filterDto.parentId(), "title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/company-system-authority-platform-title/save")
    public PayloadApi<?> saveCompanySystemAuthorityPlatformTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                                         HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_system_authority_platform_title", "company_system_authority_platform_id", "title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/company-system-authority-platform-subtitle/list")
    public PayloadApi<?> getCompanySystemAuthorityPlatformSubtitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                                                    HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_system_authority_platform_subtitle", "company_system_authority_platform_id", filterDto.parentId(), "subtitle");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/company-system-authority-platform-subtitle/save")
    public PayloadApi<?> saveCompanySystemAuthorityPlatformSubtitle(@RequestBody @Valid SaveTitleDto saveDto,
                                                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_system_authority_platform_subtitle", "company_system_authority_platform_id", "subtitle", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

    @PostMapping("/v1/company-system-authority-platform/report-excel/list")
    public void getReportList(@RequestBody CompanySystemAuthorityPlatformFilterDto filterDto,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // AUTHORITY CHECK
        // authorityUtil.verify(headers, List.of(""), 1);

        // CREATE FILE NAME
        String fileName = null;  //String fileName = filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // Export from Interface, Maximum 1000 records
        // Export and attach with email all records


        // DATA GENERATE
        Map<String, Object> filter = companySystemAuthorityPlatformUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companySystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityPlatformUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = companySystemAuthorityPlatformService.getListExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/company-system-authority-platform/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody CompanySystemAuthorityPlatformFilterDto filterDto,
                                               HttpServletRequest request) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // AUTHORITY CHECK
        // authorityUtil.verify(headers, List.of(""), 1);

        // CREATE FILE NAME
        String fileName = null; //filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // DATA GENERATE
        Map<String, Object> filter = companySystemAuthorityPlatformUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companySystemAuthorityPlatformUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companySystemAuthorityPlatformUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = companySystemAuthorityPlatformService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil companySystemAuthorityPlatformListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(companySystemAuthorityPlatformListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(companySystemAuthorityPlatformListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(companySystemAuthorityPlatformListWorkBook, ownerpass, userpass);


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

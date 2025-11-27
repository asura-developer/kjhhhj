package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.service.CompanyMobileRoleSectionService;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.util.CompanyMobileRoleSectionUtil;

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
public class CompanyMobileRoleSectionController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final CompanyMobileRoleSectionService companyMobileRoleSectionService;
    private final CompanyMobileRoleSectionUtil companyMobileRoleSectionUtil;
    private final TitleUtil titleUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;


    @PostMapping("/v1/company-mobile-role-section/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody CompanyMobileRoleSectionFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        CompanyMobileRoleSectionFilterDto defaultFilter = CompanyMobileRoleSectionFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = companyMobileRoleSectionUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companyMobileRoleSectionUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyMobileRoleSectionUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companyMobileRoleSection = companyMobileRoleSectionService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyMobileRoleSection)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody CompanyMobileRoleSectionFilterDto filterDto,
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
        Map<String, Object> filter = companyMobileRoleSectionUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companyMobileRoleSectionUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyMobileRoleSectionUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companyMobileRoleSection = companyMobileRoleSectionService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyMobileRoleSection)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/detail")
    public PayloadApi<?> getDetail(@RequestBody CompanyMobileRoleSectionDetailDto companyMobileRoleSectionDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> companyMobileRoleSection = companyMobileRoleSectionService.getDetailByCompanyMobileRoleSectionId(headers, companyMobileRoleSectionDetailDto.companyMobileRoleSectionId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyMobileRoleSection)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/create")
    public PayloadApi<?> create(@RequestBody @Valid CompanyMobileRoleSectionCreateDto companyMobileRoleSectionCreateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companyMobileRoleSectionUtil.createValidation(headers, companyMobileRoleSectionCreateDto);

        // DATA MAPPING
        CompanyMobileRoleSection companyMobileRoleSection = companyMobileRoleSectionUtil.companyMobileRoleSectionCreateDtoToCompanyMobileRoleSection(companyMobileRoleSectionCreateDto);

        // DATA GENERATE
        CompanyMobileRoleSection companyMobileRoleSectionData = companyMobileRoleSectionUtil.data(headers, companyMobileRoleSection, 0);

        // DATA EXECUTE
        UUID companyMobileRoleSectionId = companyMobileRoleSectionService.save(headers, companyMobileRoleSectionData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyMobileRoleSectionId", companyMobileRoleSectionId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanyMobileRoleSectionUpdateDto companyMobileRoleSectionUpdateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        companyMobileRoleSectionUtil.updateValidation(headers, companyMobileRoleSectionUpdateDto);

        // DATA MAPPING
        CompanyMobileRoleSection companyMobileRoleSection = companyMobileRoleSectionUtil.companyMobileRoleSectionUpdateDtoToCompanyMobileRoleSection(companyMobileRoleSectionUpdateDto);

        // DATA GENERATE
        CompanyMobileRoleSection companyMobileRoleSectionData = companyMobileRoleSectionUtil.data(headers, companyMobileRoleSection, 1);

        // DATA EXECUTE
        UUID companyMobileRoleSectionId = companyMobileRoleSectionService.save(headers, companyMobileRoleSectionData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyMobileRoleSectionId", companyMobileRoleSectionId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/company-mobile-role-section-title/list")
    public PayloadApi<?> getCompanyMobileRoleSectionTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "company_mobile_role_section_title", "company_mobile_role_section_id", filterDto.parentId(), "section_title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/company-mobile-role-section-title/save")
    public PayloadApi<?> saveCompanyMobileRoleSectionTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                                    HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "company_mobile_role_section_title", "company_mobile_role_section_id", "section_title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

    @PostMapping("/v1/company-mobile-role-section/report-excel/list")
    public void getReportList(@RequestBody CompanyMobileRoleSectionFilterDto filterDto,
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
        Map<String, Object> filter = companyMobileRoleSectionUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyMobileRoleSectionUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyMobileRoleSectionUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = companyMobileRoleSectionService.getListExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/company-mobile-role-section/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody CompanyMobileRoleSectionFilterDto filterDto,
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
        Map<String, Object> filter = companyMobileRoleSectionUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyMobileRoleSectionUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyMobileRoleSectionUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = companyMobileRoleSectionService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil companyMobileRoleSectionListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(companyMobileRoleSectionListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(companyMobileRoleSectionListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(companyMobileRoleSectionListWorkBook, ownerpass, userpass);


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

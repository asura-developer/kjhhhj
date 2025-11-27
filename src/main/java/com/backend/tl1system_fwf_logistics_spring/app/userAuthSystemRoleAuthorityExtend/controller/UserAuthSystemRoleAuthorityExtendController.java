package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.controller;

import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.service.UserAuthSystemRoleAuthorityExtendService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.util.UserAuthSystemRoleAuthorityExtendUtil;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;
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
public class UserAuthSystemRoleAuthorityExtendController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final UserAuthSystemRoleAuthorityExtendService userAuthSystemRoleAuthorityExtendService;
    private final UserAuthSystemRoleAuthorityExtendUtil userAuthSystemRoleAuthorityExtendUtil;
    private final UserAuthSystemRoleAuthorityExtendMapStruct userAuthSystemRoleAuthorityExtendMapStruct;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/user-auth-system-role-authority-extend/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody UserAuthSystemRoleAuthorityExtendFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        UserAuthSystemRoleAuthorityExtendFilterDto defaultFilter = UserAuthSystemRoleAuthorityExtendFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = userAuthSystemRoleAuthorityExtendUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = userAuthSystemRoleAuthorityExtendUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = userAuthSystemRoleAuthorityExtendUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(userAuthSystemRoleAuthorityExtend)
                .build();

    }

    @PostMapping("/v1/user-auth-system-role-authority-extend/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody UserAuthSystemRoleAuthorityExtendFilterDto filterDto,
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
        Map<String, Object> filter = userAuthSystemRoleAuthorityExtendUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = userAuthSystemRoleAuthorityExtendUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = userAuthSystemRoleAuthorityExtendUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(userAuthSystemRoleAuthorityExtend)
                .build();

    }

    @PostMapping("/v1/user-auth-system-role-authority-extend/detail")
    public PayloadApi<?> getDetail(@RequestBody UserAuthSystemRoleAuthorityExtendDetailDto userAuthSystemRoleAuthorityExtendDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendService.getDetailByUserAuthSystemRoleAuthorityExtendId(headers, userAuthSystemRoleAuthorityExtendDetailDto.userAuthSystemRoleAuthorityExtendId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(userAuthSystemRoleAuthorityExtend)
                .build();

    }

    @PostMapping("/v1/user-auth-system-role-authority-extend/create")
    public PayloadApi<?> create(@RequestBody @Valid UserAuthSystemRoleAuthorityExtendCreateDto userAuthSystemRoleAuthorityExtendCreateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        userAuthSystemRoleAuthorityExtendUtil.createValidation(headers, userAuthSystemRoleAuthorityExtendCreateDto);

        // DATA MAPPING
        UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendUtil.userAuthSystemRoleAuthorityExtendCreateDtoToUserAuthSystemRoleAuthorityExtend(userAuthSystemRoleAuthorityExtendCreateDto);

        // DATA GENERATE
        UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtendData = userAuthSystemRoleAuthorityExtendUtil.data(headers, userAuthSystemRoleAuthorityExtend, 0);

        // DATA EXECUTE
        UUID userAuthSystemRoleAuthorityExtendId = userAuthSystemRoleAuthorityExtendService.save(headers, userAuthSystemRoleAuthorityExtendData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("userAuthSystemRoleAuthorityExtendId", userAuthSystemRoleAuthorityExtendId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/user-auth-system-role-authority-extend/update")
    public PayloadApi<?> update(@RequestBody @Valid UserAuthSystemRoleAuthorityExtendUpdateDto userAuthSystemRoleAuthorityExtendUpdateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of("", ""), 1);

        // LOGICAL VALIDATION
        userAuthSystemRoleAuthorityExtendUtil.updateValidation(headers, userAuthSystemRoleAuthorityExtendUpdateDto);

        // DATA MAPPING
        UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtend = userAuthSystemRoleAuthorityExtendUtil.userAuthSystemRoleAuthorityExtendUpdateDtoToUserAuthSystemRoleAuthorityExtend(userAuthSystemRoleAuthorityExtendUpdateDto);

        // DATA GENERATE
        UserAuthSystemRoleAuthorityExtend userAuthSystemRoleAuthorityExtendData = userAuthSystemRoleAuthorityExtendUtil.data(headers, userAuthSystemRoleAuthorityExtend, 1);

        // DATA EXECUTE
        UUID userAuthSystemRoleAuthorityExtendId = userAuthSystemRoleAuthorityExtendService.save(headers, userAuthSystemRoleAuthorityExtendData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("userAuthSystemRoleAuthorityExtendId", userAuthSystemRoleAuthorityExtendId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }


    @PostMapping("/v1/user-auth-system-role-authority-extend/report-excel/list")
    public void getReportList(@RequestBody UserAuthSystemRoleAuthorityExtendFilterDto filterDto,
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
        Map<String, Object> filter = userAuthSystemRoleAuthorityExtendUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = userAuthSystemRoleAuthorityExtendUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = userAuthSystemRoleAuthorityExtendUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = userAuthSystemRoleAuthorityExtendService.getListExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/user-auth-system-role-authority-extend/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody UserAuthSystemRoleAuthorityExtendFilterDto filterDto,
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
        Map<String, Object> filter = userAuthSystemRoleAuthorityExtendUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = userAuthSystemRoleAuthorityExtendUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = userAuthSystemRoleAuthorityExtendUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = userAuthSystemRoleAuthorityExtendService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil userAuthSystemRoleAuthorityExtendListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(userAuthSystemRoleAuthorityExtendListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(userAuthSystemRoleAuthorityExtendListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(userAuthSystemRoleAuthorityExtendListWorkBook, ownerpass, userpass);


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

package com.backend.tl1system_fwf_logistics_spring.app.branch.controller;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.branch.service.BranchService;
import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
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
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rest")
public class BranchController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;

    private final BranchService branchService;
    private final BranchUtil branchUtil;
    private final TitleUtil titleUtil;

    private final EmailService emailService;
    private final TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/branch/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                          @RequestParam(required = false) Integer pageSize,
                                          @RequestBody BranchFilterDto filterDto,
                                          HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        BranchFilterDto defaultFilter = BranchFilterDto
                .builder()
                .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
                .activeStatus(filterDto.activeStatus())
                .enableStatus(filterDto.enableStatus())
                .requestFields(requestFields)
                .sorting(sorts)
                .build();

        // DATA GENERATE
        Map<String, Object> filter = branchUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = branchUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = branchUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> branches = branchService.getList(headers, filter, fields, sorting);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branches)
                .build();
    }

    @PostMapping("/v1/branch/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody BranchFilterDto filterDto,
                                       HttpServletRequest request) {


        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTBRN"), 1);

        // LOGICAL VALIDATION

        // DATA MAPPING

        // DATA GENERATE
        Map<String, Object> filter = branchUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = branchUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = branchUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> branches = branchService.getList(headers, filter, fields, sorting);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branches)
                .build();
    }

    @PostMapping("/v1/branch/detail")
    public PayloadApi<?> getDetail(@RequestBody @Valid BranchDetailFilterDto filterDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("VIWBRN", "DTLBRN"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE

        // DATA EXECUTE
        Map<String, Object> branch = branchService.getDetailByBranchId(headers, filterDto.branchId());

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(branch)
                .build();
    }



    @PostMapping("/v1/branch/create")
    public PayloadApi<?> create(@RequestBody @Valid BranchCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVBRN", "CRTBRN"), 1);

        // LOGICAL VALIDATION
        branchUtil.createValidation(headers, createDto);

        // DATA MAPPING
        Branch branch = branchUtil.branchCreateDtoToBranch(createDto);

        // DATA GENERATE
        Branch branchData = branchUtil.data(headers, branch, 0);

        // DATA EXECUTE
        UUID branchId = branchService.save(headers, branchData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("branchId", branchId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/branch/update")
    public PayloadApi<?> update(@RequestBody @Valid BranchUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVBRN", "UPDBRN"), 1);

        // LOGICAL VALIDATION
        branchUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        Branch branch = branchUtil.branchUpdateDtoToBranch(updateDto);

        // DATA GENERATE
        Branch branchData = branchUtil.data(headers, branch, 1);

        // DATA EXECUTE
        UUID branchId = branchService.save(headers, branchData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("branchId", branchId);

        // DATA RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();
    }

    @PostMapping("/v1/branch/branch-title/list")
    public PayloadApi<?> getBranchTitleList(@RequestBody @Valid TitleFilterDto filterDto,
                                               HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        List<Map<String, Object>> data = titleUtil.getList(headers, "branch_title", "branch_id", filterDto.parentId(), "branch_title");

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/branch/branch-title/save")
    public PayloadApi<?> saveBranchTitle(@RequestBody @Valid SaveTitleDto saveDto,
                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        titleUtil.save(headers, "branch_title", "branch_id", "branch_title", saveDto);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(null)
                .build();

    }

    @PostMapping("/v1/branch/report-excel/list")
    public void getReportList(@RequestBody BranchFilterDto filterDto,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // AUTHORITY CHECK
        authorityUtil.verify(headers, List.of("EXPBRN"), 1);

        // CREATE FILE NAME
        String fileName = filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = (Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp) + ".xls";

        // Export from Interface, Maximum 1000 records
        // Export and attach with email all records

        // DATA GENERATE
        Map<String, Object> filter = branchUtil.generateListingFilter(headers, null, 10, false, filterDto);
        List<String> fields = branchUtil.generateListingFields(headers, filterDto.requestFields(), filterDto.sorting(), 1);
        List<Map<String, String>> sorting = branchUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();
        columnData.add(new ColumnUtil("branch_id", "Branch ID"));
        columnData.add(new ColumnUtil("branch_code", "Branch Code"));
        columnData.add(new ColumnUtil("branch_title", "Branch Title"));
        columnData.add(new ColumnUtil("brn_created_by", "Created By"));
        columnData.add(new ColumnUtil("brn_created_by_full_name", "Created Name"));
        columnData.add(new ColumnUtil("brn_created_at", "Created Date"));

        Map<String, Object> exportData = branchService.getListingExport(headers, filter, fields, sorting, columnData);

        SheetWorkBookUtil branchListWorkBook = new SheetWorkBookUtil("Branch Detail",
                (List<ColumnUtil>) exportData.get("columnData"),
                (List<Map<String, Object>>) exportData.get("rowData"),
                new MergeCellUtil("branchCode", List.of("branchTitle")));

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(branchListWorkBook);

        // CHECK TEMPORARY DIRECTORY IF EXIST
        Path tempDirectory = Paths.get(directoryPath);
        // Create the directory if it doesn't exist
        if (!Files.exists(tempDirectory)) {
            Files.createDirectories(tempDirectory);
        }

        String pathToAttachment = directoryPath + fileName;
        String password = "123";

        ExportFileUtil exportFileUtil = new ExportFileUtil();
        exportFileUtil.exportToExcel(workBookList, pathToAttachment, password);

        // ** SET RESPONSE HEADERS
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // ** GET THE ENCRYPTED FILE AS A BYTE ARRAY
        byte[] encryptedFile = Files.readAllBytes(Paths.get(pathToAttachment));


        // ** CREATE A TEMPORARY FILE FOR THE EXCEL
        Files.write(Paths.get(pathToAttachment), encryptedFile);

        //SEND THE EMAIL WITH THE ATTACHMENT
        String recipientEmail = "hnh.namhorng@gmail.com"; // Replace with the recipient's email address
        String emailSubject = "Branch Report EXCEL";
        String emailText = "Please find the attached EXCEL file.";
        emailService.sendMessageWithAttachment(recipientEmail, emailSubject, emailText, pathToAttachment, fileName);

        //TELEGRAM CHAT ID or GROUP CHAT ID
        String chatId = "-491881698";
        String messageText = "Here is the EXCEL file you requested.";
        telegramBot.sendMessageWithDocument(chatId, messageText, encryptedFile, fileName);
        telegramBot.sendMessageWithDocument("7131152269", messageText, encryptedFile, fileName);

        // ** WRITE THE FILE CONTENT TO THE RESPONSE OUTPUT STREAM
        ServletOutputStream outputStream = response.getOutputStream();
        outputStream.write(encryptedFile);
        outputStream.close();

    }

    // EXPORT DPF
    @PostMapping("/v1/branch/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody BranchFilterDto filterDto,
                                               HttpServletRequest request) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CREATE FILE NAME
        String fileName = filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // DATA GENERATE
        Map<String, Object> filter = branchUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = branchUtil.generateListingFields(headers, filterDto.requestFields(), filterDto.sorting(), 1);
        List<Map<String, String>> sorting = branchUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();
        columnData.add(new ColumnUtil("number", "No"));
        columnData.add(new ColumnUtil("description", "Description"));
        columnData.add(new ColumnUtil("quantity", "Quantity"));
        columnData.add(new ColumnUtil("unit_price", "Unit Price"));
        columnData.add(new ColumnUtil("total_price", "Total Price"));

        List<Map<String, Object>> rowData = new ArrayList<>();

        Map<String, Object> exportData = new LinkedHashMap<>();


        // Example data for row 1
        Map<String, Object> row1 = new LinkedHashMap<>() {{

            put("number", 1);
            put("description", "Freight charge");
            put("quantity", 1);
            put("unit_price", 3457.70);
            put("total_price", 3457.70);
        }};
        rowData.add(row1);

        Map<String, Object> row2 = new LinkedHashMap<>(){{

            put("number", 2);
            put("description", "Local Delivery Fee");
            put("quantity", 1);
            put("unit_price", 2571.84);
            put("total_price", 2571.84);}};
        rowData.add(row2);

        Map<String, Object> row3 = new LinkedHashMap<>(){{

            put("number", 3);
            put("description", "Penel Charge");
            put("quantity", 1);
            put("unit_price", 6571.74);
            put("total_price", 6571.74);}};
        rowData.add(row3);


        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);


//        Map<String, Object> exportData = branchService.getListingExport(headers, filter, fields, sorting, columnData);

        SheetWorkBookUtil branchListWorkBook = new SheetWorkBookUtil(
                "Branch List",
                (List<ColumnUtil>) exportData.get("columnData"),
                (List<Map<String, Object>>) exportData.get("rowData"),
                new MergeCellUtil("branchTitle", List.of("branchTitle"))
        );

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(branchListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(branchListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "ownerpass";
        String userpass = "userpass";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(branchListWorkBook, ownerpass, userpass);

//      CHECK TEMPORARY DIRECTORY IF EXIST
        Path tempDirectory = Paths.get(directoryPath);
        // Create the directory if it doesn't exist
        if (!Files.exists(tempDirectory)) {
            Files.createDirectories(tempDirectory);
        }

        String pathToAttachment = directoryPath + fileName + ".pdf";
        Files.write(Paths.get(pathToAttachment), pdfBytes);

        // Send the email with the attachment
        String recipientEmail = "khoemradom8212@gmail.com"; // Replace with the recipient's email address
        String emailSubject = "Branch Report PDF";
        String emailText = "Please find the attached PDF file.";

        emailService.sendMessageWithAttachment(recipientEmail, emailSubject, emailText, pathToAttachment, fileName+".pdf");


        //ADD CHAT ID
        String chatId = "6179867909";
        String messageText = "Here is the PDF file you requested.";
        telegramBot.sendMessageWithDocument(chatId, messageText, pdfBytes, fileName + ".pdf");

        // Prepare response entity to return the PDF as an attachment
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);
        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName + ".pdf");

        return ResponseEntity.ok()
                .headers(header)
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(resource);
    }



}






package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.controller;

import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.service.CompanyBranchTypeService;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.util.CompanyBranchTypeUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.PayloadApi;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ExportFileUtil;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.PDFGeneratorUtil;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.SheetWorkBookUtil;
import com.backend.tl1system_fwf_logistics_spring.mail.EmailService;
import com.backend.tl1system_fwf_logistics_spring.telegram.TelegramBot;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.HeaderUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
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
public class CompanyBranchTypeController {

    private final AppUtil appUtil;
    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;

    private final CompanyBranchTypeService companyBranchTypeService;
    private final CompanyBranchTypeUtil companyBranchTypeUtil;
    private final CompanyBranchTypeMapStruct companyBranchTypeMapStruct;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/company-branch-type/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                                           @RequestParam(required = false) Integer pageSize,
                                                           @RequestBody CompanyBranchTypeFilterDto filterDto,
                                                           HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION

        //
        CompanyBranchTypeFilterDto defaultFilter = new CompanyBranchTypeFilterDto(
                Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null,
                null,
                null,
                null,
                null,
                filterDto.activeStatus(),
                filterDto.enableStatus(),
                null,
                null,
                null,
                null
        );

        // DATA GENERATE
        Map<String, Object> filter = companyBranchTypeUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = companyBranchTypeUtil.generateListingFields(headers, defaultFilter.requestFields(), defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = companyBranchTypeUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> companyBranchType = companyBranchTypeService.getListing(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyBranchType)
                .build();

    }

    @PostMapping("/v1/company-branch-type/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody CompanyBranchTypeFilterDto filterDto,
                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // LOGICAL VALIDATION
//        AuthorityValidation(['LSTBRN']);

        // LOGICAL VALIDATION
//        ListingValidation();

        // DATA GENERATE
        Map<String, Object> filter = companyBranchTypeUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = companyBranchTypeUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = companyBranchTypeUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> companyBranchType = new LinkedHashMap<>();
        try {
           companyBranchType = companyBranchTypeService.getListing(headers, filter, fields, sorting);
        }catch (Exception e){
            e.printStackTrace();
        }

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyBranchType)
                .build();

//        return null;
    }

    @PostMapping("/v1/company-branch-type/detail")
    public PayloadApi<?> getDetail(@RequestBody CompanyBranchTypeDetailDto companyBranchTypeDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);


        Map<String, Object> companyBranchType = companyBranchTypeService.getDetailById(headers, companyBranchTypeDetailDto.companyBranchTypeId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(companyBranchType)
                .build();
    }

    @PostMapping("/v1/company-branch-type/create")
    public PayloadApi<?> create(@RequestBody @Valid CompanyBranchTypeCreateDto companyBranchTypeCreateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION
        companyBranchTypeUtil.createValidation(headers, companyBranchTypeCreateDto);

        CompanyBranchType companyBranchType = companyBranchTypeMapStruct.companyBranchTypeCreateDtoToCompanyBranchType(companyBranchTypeCreateDto);

        // DATA GENERATE
        CompanyBranchType companyBranchTypeData = companyBranchTypeUtil.data(headers, companyBranchType, 0);

        // DATA EXECUTE
        UUID companyBranchTypeId = companyBranchTypeService.save(headers, companyBranchTypeData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyBranchTypeId", companyBranchTypeId);

    //    return PayloadApi.builder()
    //            .success(true)
    //            .code(200)
    //            .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
    //            .error(null)
    //            .payload(data)
    //            .build();

        return null;
    }

    @PostMapping("/v1/company-branch-type/update")
    public PayloadApi<?> update(@RequestBody @Valid CompanyBranchTypeUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // LOGICAL VALIDATION
        companyBranchTypeUtil.updateValidation(headers, updateDto);

        CompanyBranchType companyBranchType = companyBranchTypeMapStruct.companyBranchTypeUpdateDtoToCompanyBranchType(updateDto);

        // DATA GENERATE
        CompanyBranchType companyBranchTypeData = companyBranchTypeUtil.data(headers, companyBranchType, 1);

        // DATA EXECUTE
        UUID companyBranchTypeId = companyBranchTypeService.save(headers, companyBranchTypeData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("companyBranchTypeId", companyBranchTypeId);

    //    return PayloadApi.builder()
    //            .success(true)
    //            .code(200)
    //            .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
    //            .error(null)
    //            .payload(data)
    //            .build();

        return null;
    }


    @PostMapping("/v1/company-branch-type/report-excel/list")
    public void getCompanyBranchTypeReportList(@RequestBody CompanyBranchTypeFilterDto filterDto,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CREATE FILE NAME
        String fileName = null;  //String fileName = filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;


        // DATA GENERATE
        Map<String, Object> filter = companyBranchTypeUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyBranchTypeUtil.generateListingFields(headers, filterDto.requestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = companyBranchTypeUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = companyBranchTypeService.getListingExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/company-branch-type/report-pdf/list")
    public ResponseEntity<?> generateCompanyBranchTypePDF(@RequestBody CompanyBranchTypeFilterDto filterDto,
                                               HttpServletRequest request) throws IOException, MessagingException {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CREATE FILE NAME
        String fileName = null; //filterDto.fileName();
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
        fileName = Strings.isNotBlank(fileName) ? (fileName + "_" + timeStamp) : timeStamp;

        // DATA GENERATE
        Map<String, Object> filter = companyBranchTypeUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = companyBranchTypeUtil.generateListingFields(headers, filterDto.requestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = companyBranchTypeUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = companyBranchTypeService.getListingExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil companyBranchTypeListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(companyBranchTypeListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(companyBranchTypeListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(companyBranchTypeListWorkBook, ownerpass, userpass);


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

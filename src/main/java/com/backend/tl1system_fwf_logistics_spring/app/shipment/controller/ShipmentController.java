package com.backend.tl1system_fwf_logistics_spring.app.shipment.controller;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.service.ShipmentService;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.util.ShipmentUtil;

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
public class ShipmentController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final ShipmentService shipmentService;
    private final ShipmentUtil shipmentUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    @PostMapping("/v1/shipment/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize,
                                              @RequestBody ShipmentFilterDto filterDto,
                                              HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        ShipmentFilterDto defaultFilter = ShipmentFilterDto
               .builder()
               .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
               .sorting(sorts)
               .build();

        // DATA GENERATE
        Map<String, Object> filter = shipmentUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = shipmentUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = shipmentUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> shipment = shipmentService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(shipment)
                .build();

    }

    @PostMapping("/v1/shipment/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody ShipmentFilterDto filterDto,
                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTSHP"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = shipmentUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = shipmentUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = shipmentUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> shipment = shipmentService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(shipment)
                .build();

    }

    @PostMapping("/v1/shipment/statement-amount/list")
    public PayloadApi<?> getShipmentStatementAmountList(@RequestParam(required = false) Integer pageNum,
                                 @RequestParam(required = false) Integer pageSize,
                                 @RequestBody ShipmentStatementAmountFilterDto filterDto,
                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTSHP"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = shipmentUtil.generateShipmentStatementAmountListingFilter(headers, filterDto);

        // DATA EXECUTE
        List<Map<String, Object>> statementAmountList = shipmentService.getShipmentStatementAmountList(headers, filter);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(statementAmountList))
                .build();

    }

    @PostMapping("/v1/shipment/customer/bill/list")
    public PayloadApi<?> getBillList(@RequestParam(required = false) Integer pageNum,
                                 @RequestParam(required = false) Integer pageSize,
                                 @RequestBody CustomerShipmentBillFilterDto filterDto,
                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTSHP"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = shipmentUtil.generateCustomerShipmentBillFilter(headers, filterDto);

        // DATA EXECUTE
        List<Map<String, Object>> shipment = shipmentService.getCustomerBillList(headers, filter);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(shipment))
                .build();

    }


    @PostMapping("/v1/shipment/detail")
    public PayloadApi<?> getDetail(@RequestBody ShipmentDetailDto shipmentDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("DTLSHP", "VIWSHP"), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        Map<String, Object> shipment = shipmentService.getDetailByShipmentId(headers, shipmentDetailDto.shipmentId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(shipment)
                .build();

    }

    @PostMapping("/v1/shipment/create")
    public PayloadApi<?> create(@RequestBody @Valid ShipmentCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("SAVSHP", "CRTSHP"), 1);

        // LOGICAL VALIDATION
        shipmentUtil.createValidation(headers, createDto);

        // DATA MAPPING
        Shipment shipment = shipmentUtil.shipmentCreateDtoToShipment(createDto);

        // DATA GENERATE
        Shipment shipmentData = shipmentUtil.data(headers, shipment, 0);

        // DATA EXECUTE
        UUID shipmentId = shipmentService.save(headers, shipmentData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("shipmentId", shipmentId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/shipment/update")
    public PayloadApi<?> update(@RequestBody @Valid ShipmentUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSHP", "UPDSHP"), 1);

        // LOGICAL VALIDATION
        shipmentUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        Shipment shipment = shipmentUtil.shipmentUpdateDtoToShipment(updateDto);

        // DATA GENERATE
        Shipment shipmentData = shipmentUtil.data(headers, shipment, 1);

        // DATA EXECUTE
        UUID shipmentId = shipmentService.save(headers, shipmentData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("shipmentId", shipmentId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/shipment/shipment-bill/issued")
    public PayloadApi<?> issuedShipmentBill(@RequestBody @Valid IssuedShipmentBillCreateDto createDto,
                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSHP", "CRTSHP"), 1);

        // LOGICAL VALIDATION
        shipmentUtil.createIssuedShipmentBillValidation(headers, createDto);

        // DATA MAPPING
        Shipment shipment = shipmentUtil.issuedShipmentBillCreateDtoToShipment(createDto);

        // DATA GENERATE
        Shipment shipmentData = shipmentUtil.issuedShipmentBillData(headers, shipment);

        // DATA EXECUTE
        UUID shipmentId = shipmentService.issuedBill(headers, shipmentData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("shipmentId", shipmentId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/shipment/authorize")
    public PayloadApi<?> shipmentAuthorization(@RequestBody @Valid ShipmentAuthorizationDto authorizationDto,
                                            HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSHP", "CRTSHP"), 1);

        // LOGICAL VALIDATION
        shipmentUtil.shipmentAuthorizationValidation(headers, authorizationDto);

        // DATA MAPPING
        Shipment shipment = shipmentUtil.shipmentAuthorizationDtoToShipment(authorizationDto);

        // DATA GENERATE
        Shipment shipmentData = shipmentUtil.shipmentAuthorizationData(headers, shipment);

        // DATA EXECUTE
        UUID shipmentId = shipmentService.shipmentAuthorization(headers, shipmentData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("shipmentId", shipmentId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/shipment/statement-amount/create")
    public PayloadApi<?> createShipmentStatementAmount(@RequestBody @Valid ShipmentStatementAmountCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVSHP", "CRTSHP"), 1);

        // LOGICAL VALIDATION
        shipmentUtil.createShipmentStatementAmountValidation(headers, createDto);

        // DATA MAPPING
        Shipment shipment = shipmentUtil.shipmentStatementAmountCreateDtoToShipment(createDto);

        // DATA GENERATE
        Shipment shipmentData = shipmentUtil.shipmentStatementAmountData(headers, shipment);

        // DATA EXECUTE
        UUID shipmentId = shipmentService.saveShipmentStatementAmount(headers, shipmentData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("shipmentId", shipmentId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/shipment/report-excel/list")
    public void getReportList(@RequestBody ShipmentFilterDto filterDto,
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
        Map<String, Object> filter = shipmentUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = shipmentUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = shipmentUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = shipmentService.getListExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/shipment/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody ShipmentFilterDto filterDto,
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
        Map<String, Object> filter = shipmentUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = shipmentUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = shipmentUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = shipmentService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil shipmentListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(shipmentListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(shipmentListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(shipmentListWorkBook, ownerpass, userpass);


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

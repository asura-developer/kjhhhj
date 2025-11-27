package com.backend.tl1system_fwf_logistics_spring.app.quote.controller;

import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuoteDeleteDto;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuoteUpdateAwardedDto;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.service.MasterQuoteService;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quote.service.QuoteService;
import com.backend.tl1system_fwf_logistics_spring.app.quote.util.QuoteUtil;

import com.backend.tl1system_fwf_logistics_spring.base.Data;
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
public class QuoteController {

    private final HeaderUtil headerUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final AuthorityUtil authorityUtil;
    private final QuoteService quoteService;
    private final QuoteUtil quoteUtil;

    private final EmailService emailService;

    @Autowired
    private TelegramBot telegramBot;

    @Value("${file.path.localDirectory}")
    String directoryPath;
    @Autowired
    private MasterQuoteService masterQuoteService;

    @PostMapping("/v1/quote/selection/list")
    public PayloadApi<?> getSelectionList(@RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize,
                                              @RequestBody QuoteFilterDto filterDto,
                                              HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        headers.setRequestFields(List.of(""));

        List<String> requestFields = headers.getRequestFields() != null ? new ArrayList<>(headers.getRequestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
        // authorityUtil.verify(headers, List.of(""), 1);

        // LOGICAL VALIDATION

        QuoteFilterDto defaultFilter = QuoteFilterDto
               .builder()
               .search(Strings.isNotBlank(filterDto.search()) ? ("*" + filterDto.search() + "*") : null)
               .activeStatus(1)
               .enableStatus(1)
               .sorting(sorts)
               .build();

        // DATA GENERATE
        Map<String, Object> filter = quoteUtil.generateListingFilter(headers, pageNum, pageSize, false, defaultFilter);
        List<String> fields = quoteUtil.generateListingFields(headers, requestFields, defaultFilter.sorting(), 0);
        List<Map<String, String>> sorting = quoteUtil.generateListingSorting(defaultFilter.sorting());

        // DATA EXECUTE
        Map<String, Object> quote = quoteService.getList(headers, filter, fields, sorting);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(quote)
                .build();

    }

    @PostMapping("/v1/quote/list")
    public PayloadApi<?> getList(@RequestParam(required = false) Integer pageNum,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestBody QuoteFilterDto filterDto,
                                       HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);
        headers.setRequestFields(filterDto != null && filterDto.requestFields() != null ? filterDto.requestFields() : null);

        List<String> requestFields = filterDto != null && filterDto.requestFields() != null ? new ArrayList<>(filterDto.requestFields()) : new ArrayList<>();
        List<Map<String, String>> sorts = filterDto != null && filterDto.sorting() != null ? new ArrayList<>(filterDto.sorting()) : new ArrayList<>();

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("LSTQTT"), 1);

        // LOGICAL VALIDATION

        // DATA GENERATE
        Map<String, Object> filter = quoteUtil.generateListingFilter(headers, pageNum, pageSize, false, filterDto);
        List<String> fields = quoteUtil.generateListingFields(headers, requestFields, sorts, 0);
        List<Map<String, String>> sorting = quoteUtil.generateListingSorting(sorts);

        // DATA EXECUTE
        Map<String, Object> quote = quoteService.getList(headers, filter, fields, sorting);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(quote)
                .build();

    }

    @PostMapping("/v1/quote/issued/history/list")
    public PayloadApi<?> getIssuedHistoryList(@RequestBody @Valid QuoteIssuedHistoryFilterDto filterDto,
                                 HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("DTLQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.detailValidation(headers, filterDto.masterQuoteId());

        // DATA GENERATE
        Map<String, Object> filter = quoteUtil.generateIssuedHistoryFilter(headers, filterDto);

        // DATA EXECUTE
        List<Map<String, Object>> quotes = quoteService.getIssuedHistoryList(headers, filter);

        // RESPONSE
        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(quotes))
                .build();

    }

    @PostMapping("/v1/quote/bill/list")
    public PayloadApi<?> getQuoteBill(@RequestBody QuoteBillFilterDto filterDto,
                                          HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("DTLQTT", "VIWQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.billValidation(headers, filterDto.quoteIds());

        // DATA EXECUTE
        List<Map<String, Object>> quotes = quoteService.getQuoteBill(headers, filterDto.quoteIds());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(quotes))
                .build();

    }

    @PostMapping("/v1/quote/detail")
    public PayloadApi<?> getDetail(@RequestBody QuoteDetailDto quoteDetailDto,
                                HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("DTLQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.detailValidation(headers, quoteDetailDto.masterQuoteId());

        // DATA EXECUTE
        Map<String, Object> quote = quoteService.getDetailByMasterQuoteId(headers, quoteDetailDto.masterQuoteId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(quote)
                .build();

    }

    @PostMapping("/v1/quote/statement-amount/list")
    public PayloadApi<?> getInvoiceChargedShipmentList(@RequestBody @Valid QuoteShipmentFilterDto filterDto,
                                   HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.statementAmountListingValidation(headers, filterDto);

        // DATA GENERATE
        Map<String, Object> filter = quoteUtil.generateStatementAmountListingFilter(headers, filterDto);

        // DATA EXECUTE
        Map<String, Object> invoiceCharged = quoteService.getStatementAmountByShipment(headers, filter);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(invoiceCharged)
                .build();

    }

    @PostMapping("/v1/quote/shipment/available/list")
    public PayloadApi<?> getShipmentQuoteAvailableList(@RequestBody @Valid QuoteShipmentFilterDto filterDto,
                                                       HttpServletRequest request) {

        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("LSTQTT"), 1);

        // LOGICAL VALIDATION

        // DATA EXECUTE
        List<Map<String, Object>> quoteAvailableList = quoteService.getShipmentQuoteAvailableList(headers, filterDto.shipmentId());

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(new Data<>(quoteAvailableList))
                .build();

    }

    @PostMapping("/v1/quote/create")
    public PayloadApi<?> create(@RequestBody @Valid QuoteCreateDto createDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("CRTQTT", "SAVQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.createValidation(headers, createDto);

        // DATA MAPPING
        Quote quote = quoteUtil.quoteCreateDtoToQuote(createDto);

        // DATA GENERATE
        Quote quoteData = quoteUtil.data(headers, quote, 0);

        // DATA EXECUTE
        UUID masterQuoteId = quoteService.save(headers, quoteData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("masterQuoteId", masterQuoteId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/quote/update")
    public PayloadApi<?> update(@RequestBody @Valid QuoteUpdateDto updateDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
         authorityUtil.verify(headers, List.of("SAVQTT", "UPDQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.updateValidation(headers, updateDto);

        // DATA MAPPING
        Quote quote = quoteUtil.quoteUpdateDtoToQuote(updateDto);

        // DATA GENERATE
        Quote quoteData = quoteUtil.data(headers, quote, 1);

        // DATA EXECUTE
        UUID masterQuoteId = quoteService.save(headers, quoteData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("masterQuoteId", masterQuoteId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/quote/delete")
    public PayloadApi<?> delete(@RequestBody @Valid MasterQuoteDeleteDto deleteDto,
                                HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("DELQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.deleteValidation(headers, deleteDto);

        // DATA MAPPING
        MasterQuote masterQuote = quoteUtil.masterQuoteDeleteDtoToMasterQuote(deleteDto);

        // DATA GENERATE
        MasterQuote masterQuoteData = quoteUtil.delete(headers, masterQuote);

        // DATA EXECUTE
        UUID masterQuoteId = masterQuoteService.delete(headers, masterQuoteData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("masterQuoteId", masterQuoteId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/quote/update/awarded")
    public PayloadApi<?> updateToAwarded(@RequestBody @Valid MasterQuoteUpdateAwardedDto createDto,
                                      HttpServletRequest request) {

        // HEADER
        Headers headers = headerUtil.initHeader(request);

        // CHECK AUTHORITY
        authorityUtil.verify(headers, List.of("SAVQTT", "CRTQTT"), 1);

        // LOGICAL VALIDATION
        quoteUtil.updateToAwardedValidation(headers, createDto);

        // DATA MAPPING
        MasterQuote masterQuote = quoteUtil.quoteUpdateAwardedDtoToMasterQuote(createDto);

        // DATA GENERATE
        MasterQuote masterQuoteData = quoteUtil.updateToAwardedData(headers, masterQuote);

        // DATA EXECUTE
        UUID masterQuoteId = masterQuoteService.updateToAwarded(headers, masterQuoteData);

        Map<String, UUID> data = new LinkedHashMap<>();
        data.put("masterQuoteId", masterQuoteId);

        return PayloadApi.builder()
                .success(true)
                .code(200)
                .message(msgLocaleUtil.setMessage(request, "SUCCESSFUL"))
                .error(null)
                .payload(data)
                .build();

    }

    @PostMapping("/v1/quote/report-excel/list")
    public void getReportList(@RequestBody QuoteFilterDto filterDto,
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
        Map<String, Object> filter = quoteUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = quoteUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = quoteUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();


        Map<String, Object> exportData = quoteService.getListExport(headers, filter, fields, sorting, columnData);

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
    @PostMapping("/v1/quote/report-pdf/list")
    public ResponseEntity<?> generatePDF(@RequestBody QuoteFilterDto filterDto,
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
        Map<String, Object> filter = quoteUtil.generateListingFilter(headers, null, null, true, filterDto);
        List<String> fields = quoteUtil.generateListingFields(headers, headers.getRequestFields(), filterDto.sorting(), 0);
        List<Map<String, String>> sorting = quoteUtil.generateListingSorting(filterDto.sorting());

        // DATA EXECUTE
        List<ColumnUtil> columnData = new ArrayList<>();

        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = quoteService.getListExport(headers, filter, fields, sorting, columnData);

        // Adding the rowData list to the exportData map
        exportData.put("rowData", rowData);
        exportData.put("columnData", columnData);

        SheetWorkBookUtil quoteListWorkBook = new SheetWorkBookUtil(null,null,null,null);

        List<SheetWorkBookUtil> workBookList = new ArrayList<>();
        workBookList.add(quoteListWorkBook);

//        ByteArrayOutputStream outputStream = PDFGeneratorUtil.generatePDF(quoteListWorkBook);
//        byte[] bytes = outputStream.toByteArray();

        // Generate PDF bytes
        String ownerpass = "";
        String userpass = "";
        byte[] pdfBytes = PDFGeneratorUtil.generatePDF(quoteListWorkBook, ownerpass, userpass);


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

package com.backend.tl1system_fwf_logistics_spring.exportUtil;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.itextpdf.text.Element.ALIGN_BOTTOM;
import static com.itextpdf.text.Image.getInstance;

@Component
public class PDFGeneratorUtil {

    public static byte[] generatePDF(SheetWorkBookUtil workBook, String userPassword, String ownerPassword) {

        // Sheet (Columns & Data)
        List<ColumnUtil> columnData = workBook.getColumnData();
        List<Map<String, Object>> rowData = workBook.getRowData();
        MergeCellUtil mergeCols = workBook.getMergeCell();

        Document document = new Document();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        AccessPermission accessPermission = new AccessPermission();
        accessPermission.setCanPrint(false);
        accessPermission.setCanModify(false);

        try {

            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            writer.setPageEvent(new HeaderFooterPageEvent());

            // Apply encryption settings
            writer.setEncryption(userPassword.getBytes(), ownerPassword.getBytes(),
                    PdfWriter.ALLOW_PRINTING, PdfWriter.ENCRYPTION_AES_128);

            document.open();
            addTable(document, columnData, rowData);
            document.close();

        } catch (IOException | DocumentException e) {

            throw new RuntimeException("Error generating encrypted PDF", e);
        }

        return outputStream.toByteArray();
    }

    private static void addTable(Document document, List<ColumnUtil> columns, List<Map<String, Object>> data) throws DocumentException, IOException {

        PdfPTable table = new PdfPTable(columns.size());
        table.setWidthPercentage(100); // Table width will be 100% of the page width
        // Add headers
        for (ColumnUtil header : columns) {
            PdfPCell headerCell = new PdfPCell(new Phrase(header.getTitle(), FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.WHITE)));
            headerCell.setBackgroundColor(BaseColor.RED);
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            headerCell.setPaddingBottom(5);

            // Add header cell to the table
            table.addCell(headerCell);
        }

        // Define the widths for each column
        float[] columnWidths = {5f, 45f, 10f, 20f, 20f};

        // Set the widths for the table's columns
        table.setWidths(columnWidths);

        // Set font and size and color
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK);

        // Row Column Data
        for (Map<String, Object> item : data) {
            for (ColumnUtil header : columns) {
                PdfPCell dataCell = new PdfPCell(new Phrase("" + item.get(header.getField()), font));
                dataCell.setHorizontalAlignment(Element.ALIGN_CENTER);

                // Add data cell to the table
                table.addCell(dataCell);
            }
        }

        PdfPCell emptyCell = new PdfPCell(new Phrase("", FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.WHITE)));
        emptyCell.setBorder(Rectangle.NO_BORDER);
        emptyCell.setColspan(2);
        emptyCell.setRowspan(3);
        table.addCell(emptyCell);


        PdfPCell subTotalCell = new PdfPCell(new Phrase("Sub Total ", font));
        subTotalCell.setColspan(2);
        subTotalCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(subTotalCell);

        PdfPCell total = new PdfPCell(new Phrase("" + 12601.28, font));
        total.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(total);


        PdfPCell vatCell = new PdfPCell(new Phrase("VAT 10%", font));
        vatCell.setColspan(2);
        vatCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(vatCell);

        PdfPCell vatValueCell = new PdfPCell(new Phrase("" + 914.36, font));
        vatValueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(vatValueCell);

        PdfPCell grandTotalCell = new PdfPCell(new Phrase("GrandTotal", font));
        grandTotalCell.setColspan(2);
        grandTotalCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(grandTotalCell);

        PdfPCell grandTotalValue = new PdfPCell(new Phrase("" + 13515.64, font));
        grandTotalValue.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(grandTotalValue);
        document.add(table);




        PdfPTable makePayment = new PdfPTable(2);
        makePayment.setWidthPercentage(100);
        // Define the widths for each column
        float[] columnWidthsMakePayment = {65f, 35f};

        // Set the widths for the table's columns
        makePayment.setWidths(columnWidthsMakePayment);

        PdfPCell paymentTo = new PdfPCell();
        Phrase accountName = new Phrase("Account Name:      TL AIR EXPRESS CO.,LTD",font);
        paymentTo.addElement(accountName);

        Phrase accountNumber = new Phrase("Account Number:   000978790", font);
        paymentTo.addElement(accountNumber);

        Phrase bankName = new Phrase("Bank Name:            ABA BANK", font);
        paymentTo.addElement(bankName);

        Phrase bankAddress = new Phrase("Bank Address:        No.148, Preah Sihanouk Blv., Phnom Penh, Cambodia", font);
        paymentTo.addElement(bankAddress);

        Phrase swiftCode = new Phrase("Swift Code:            ABAAKHPP", font);
        paymentTo.addElement(swiftCode);

        paymentTo.setBorder(Rectangle.NO_BORDER);
        paymentTo.setVerticalAlignment(Element.ALIGN_BOTTOM);
        paymentTo.setColspan(2);
        makePayment.addCell(paymentTo);


        document.add(makePayment);


        document.add(new Paragraph("\n"));


        // Define the PdfPTable for signatures
        PdfPTable signature = new PdfPTable(2);
        signature.setWidthPercentage(100);
        // Define the widths for each column
        float[] columnWidthsSignature = {65f, 35f};

        // Set the widths for the table's columns
        signature.setWidths(columnWidthsSignature);

        // Create signature labels
        PdfPCell seller = new PdfPCell();
        Phrase sellerSignature = new Phrase("Seller Signature", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK));
        seller.addElement(sellerSignature);
        seller.setBorder(Rectangle.NO_BORDER);
        signature.addCell(seller);

        PdfPCell customer = new PdfPCell();
        Phrase customerSignature = new Phrase("Customer Signature", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK));
        customer.setBorder(Rectangle.NO_BORDER);
        customer.addElement(customerSignature);
        signature.addCell(customer);


        // Add lines for signatures
        Phrase sellerLine = new Phrase("\n\n_________________");
        PdfPCell sellerLineCell = new PdfPCell(sellerLine);
        sellerLineCell.setBorder(Rectangle.NO_BORDER);
        signature.addCell(sellerLineCell);

        Phrase customerLine = new Phrase("\n\n_________________");
        PdfPCell customerLineCell = new PdfPCell(customerLine);
        customerLineCell.setBorder(Rectangle.NO_BORDER);
        signature.addCell(customerLineCell);

        // Add the PdfPTable to the document
        document.add(signature);

        document.add(new Paragraph("\n"));

    }

    private static class HeaderFooterPageEvent extends PdfPageEventHelper {

        @Override
        public void onStartPage(PdfWriter writer, Document document) {
            try {
                header(document,"Branch Report");
            } catch (DocumentException e) {
                throw new RuntimeException(e);
            }
        }
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();

            // Header
            Phrase header = new Phrase("", FontFactory.getFont(FontFactory.HELVETICA, 8));
            float xHeader = (document.right() - document.left()) / 2 + document.leftMargin();
            float yHeader = document.top() + 10;
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, header, xHeader, yHeader, 0);

            // Footer
            float xFooter = (document.right() - document.left()) / 2 + document.leftMargin();
            float yFooter = document.bottom() - 10;

            // Create a paragraph containing both footer and copyright
            Paragraph footerParagraph = new Paragraph();
            footerParagraph.setAlignment(Element.ALIGN_CENTER);
//            footerParagraph.add(new Phrase("Page " + writer.getPageNumber(), FontFactory.getFont(FontFactory.HELVETICA, 10)));
            footerParagraph.add(new Phrase("Copyright 2024© TL Air Express. All rights reserved.", FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK)));

            // Draw the footer
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, new Phrase(footerParagraph), xFooter, yFooter, 0);
        }

    }
    private static void header(Document document, String title) throws DocumentException {
        try {
            // Create a table with two columns
            PdfPTable logoTable = new PdfPTable(3);
            logoTable.setWidthPercentage(100);

            // Define the widths for each column
            float[] columnWidths = {15f, 75f, 10f};

            // Set the widths for the table's columns
            logoTable.setWidths(columnWidths);
            // Add logo to the first column
            ClassLoader classLoader = PDFGeneratorUtil.class.getClassLoader();
            InputStream imageStream = classLoader.getResourceAsStream("images/tl_logo2.png");
            if (imageStream != null) {
                Image logo = getInstance(IOUtils.toByteArray(imageStream));
                logo.scalePercent(30);
                PdfPCell logoCell = new PdfPCell(logo);
                logoCell.setBorder(Rectangle.NO_BORDER);
                logoTable.addCell(logoCell);
            }

            Font font = FontFactory.getFont(FontFactory.HELVETICA,8, BaseColor.BLACK);


            // Add address to the 2rd column

            PdfPCell addressCell = new PdfPCell();
            Phrase company = new Phrase("TL AIR EXPRESS CO.,LTD",FontFactory.getFont(FontFactory.HELVETICA_BOLD,12, BaseColor.BLACK));
            addressCell.addElement(company);

            Phrase address = new Phrase("\nAddress: No.237, St. 150, Village 10, Sangkat Teok Laok 2, Khan Toul Kork, Phnom Penh City.",font);
            addressCell.addElement(address);

            Phrase telephone = new Phrase("Telephone: 023888911                 Email: contact@tlairexpress.com \n", font);
            addressCell.addElement(telephone);
            addressCell.setBorder(Rectangle.NO_BORDER);

            addressCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
            addressCell.setPaddingLeft(5);
            logoTable.addCell(addressCell);


            // Add QR code to the second column
            BarcodeQRCode qrCode = new BarcodeQRCode("Welcome to TL Air Express", 1000, 1000, null);
            Image qrCodeImage = qrCode.getImage();
            qrCodeImage.scalePercent(5); // Adjust the scale as needed
            PdfPCell qrCodeCell = new PdfPCell(qrCodeImage);
            qrCodeCell.setBorder(Rectangle.NO_BORDER);
            qrCodeCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            qrCodeCell.setRowspan(2);
            logoTable.addCell(qrCodeCell);

            // Add the logo and QR code table to the document
            document.add(logoTable);

            document.add(new Paragraph("\n"));
            PdfPTable headerContent = new PdfPTable(2);
            headerContent.setWidthPercentage(100);
            // Define the widths for each column
            float[] columnWidthsHeaderContent = {70f, 30f};

            // Set the widths for the table's columns
            headerContent.setWidths(columnWidthsHeaderContent);
            // Add TitleParagraph to the second column
            Paragraph titleParagraph = new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK));
            titleParagraph.setAlignment(Element.ALIGN_CENTER);
            document.add(titleParagraph);
            document.add(new Paragraph("\n"));

            PdfPCell billTo = new PdfPCell();
            Phrase customerName = new Phrase("BillTo:          SOLID TECHNOLOGY (CAMBODIA) CO.,LTD.",font);
            billTo.addElement(customerName);

            Phrase customerAddress = new Phrase("Address:       #237, Street 150, Sangkat Tuek L’ak II, Khan Tuol Kork, Phnom Penh, Cambodia", font);
            billTo.addElement(customerAddress);

            Phrase customerPhoneNumber = new Phrase("Telephone:   023888911", font);
            Phrase customerEmail = new Phrase("Email:           contact@tlairexpress.com", font);
            billTo.addElement(customerPhoneNumber);
            billTo.addElement(customerEmail);
            billTo.setBorder(Rectangle.NO_BORDER);

            billTo.setVerticalAlignment(Element.ALIGN_BOTTOM);
            headerContent.addCell(billTo);

            // Add address to the second column
            Paragraph addressParagraph = new Paragraph("Date: "+ LocalDateTime.now(),font);
            PdfPCell timestamp = new PdfPCell(addressParagraph);
            timestamp.setBorder(Rectangle.NO_BORDER);
            timestamp.setHorizontalAlignment(Element.ALIGN_RIGHT);
            timestamp.setVerticalAlignment(ALIGN_BOTTOM);
            headerContent.addCell(timestamp);

            document.add(headerContent);

            // Add space between logo and title
            document.add(new Paragraph("\n"));
        } catch (IOException | BadElementException e) {
            e.printStackTrace();
        }
    }

}

package com.backend.tl1system_fwf_logistics_spring.exportUtil;

import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackageAccess;
import org.apache.poi.poifs.crypt.EncryptionInfo;
import org.apache.poi.poifs.crypt.EncryptionMode;
import org.apache.poi.poifs.crypt.Encryptor;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@Slf4j
public class ExportFileUtil {

    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private AppUtil appUtil;

    @Value("${file.path.localDirectory}")
    String directoryPath;

    public ExportFileUtil(){
        workbook = new XSSFWorkbook();
        appUtil = new AppUtil();
    }
    private void createCell(Row row, int columnCount, Object value, CellStyle style){

        sheet.autoSizeColumn(columnCount);

        Cell cell = row.createCell(columnCount);

        if (value instanceof Integer) { cell.setCellValue((Integer) value); }
        else if (value instanceof Double) { cell.setCellValue((Double) value); }
        else if (value instanceof Boolean) { cell.setCellValue((Boolean) value); }
        else if (value instanceof Long) { cell.setCellValue((Long) value); }
        else { cell.setCellValue("" + value); }

        cell.setCellStyle(style);
    }

    public void exportToExcel(List<SheetWorkBookUtil> workBooks, String filePath, String password) throws IOException {


        for (int s = 0; s < workBooks.size(); s++) {

            SheetWorkBookUtil workBook = workBooks.get(s);

            // Create Sheet
            sheet = workbook.createSheet(workBook.getSheetName());

            // Sheet ( Columns & Data )
            List<ColumnUtil> columnData = workBook.getColumnData();
            List<Map<String, Object>> rowData = workBook.getRowData();
            MergeCellUtil mergeCols = workBook.getMergeCell();

            // Generate Column Header
            int rowNumInd = generateColumnHeader(columnData, 0);

            // Add Cell Data
            for (int rowInd = 0; rowInd < rowData.size(); rowInd++) {

                Map<String, Object> rowItem = rowData.get(rowInd);

                int rowNum = (rowNumInd + rowInd);

                Row row = sheet.createRow(rowNum);
                row.setHeightInPoints(25);

                for (int colNum = 0; colNum < columnData.size(); colNum++) {

                    ColumnUtil colItem = columnData.get(colNum);

                    // Create Columns Title
                    CellStyle cellStyle = workbook.createCellStyle();

                    XSSFFont fontColumn = workbook.createFont();
                    fontColumn.setBold(false);
                    fontColumn.setFontHeight(12);
                    fontColumn.setColor(IndexedColors.BLACK.getIndex());

                    cellStyle.setFont(fontColumn);
                    cellStyle.setAlignment(HorizontalAlignment.GENERAL);
                    cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

                    cellStyle.setFillPattern(FillPatternType.NO_FILL);
                    cellStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());

                    cellStyle.setBorderTop(BorderStyle.THIN);
                    cellStyle.setBorderBottom(BorderStyle.THIN);
                    cellStyle.setBorderLeft(BorderStyle.THIN);
                    cellStyle.setBorderRight(BorderStyle.THIN);

                    // Instance Data
                    Object cellValue = rowItem.get(colItem.getField());
                    // Add Data to Cell
                    createCell(row, colNum, cellValue != null ? cellValue : "" , cellStyle);
                }

                if(rowInd == rowData.size() - 1){

                    rowNumInd = rowNum;
                }
            }
        }


        //workbook.write(outputStream);
        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
            workbook.write(outputStream);

            //PROTECTING THE FILE WITH PASSWORD
            try (POIFSFileSystem fs = new POIFSFileSystem()) {
                EncryptionInfo info = new EncryptionInfo(EncryptionMode.agile);
                Encryptor enc = info.getEncryptor();
                enc.confirmPassword(password);

                try (OPCPackage opc = OPCPackage.open(new File(filePath), PackageAccess.READ_WRITE);

                     OutputStream os = enc.getDataStream(fs)) {
                     opc.save(os);
                }
                try (FileOutputStream fos = new FileOutputStream(filePath)) {

                    fs.writeFilesystem(fos);
                }
            }
        }
        catch (Exception e) {

            throw new RuntimeException(e);
        }

        workbook.close();
    }

    private int generateColumnHeader(List<ColumnUtil> columnData, int rowNum){

        if(rowNum > 0){ rowNum--; }

        List<Map<String, Object>> addedColumns = new ArrayList<>();

        // Row
        Row row = sheet.createRow(rowNum);
        row.setHeightInPoints(30);

        // Columns
        for (int i = 0; i < columnData.size(); i++) {

            ColumnUtil columnItem = columnData.get(i);

            // Create Columns Title
            CellStyle headerCellStyle = workbook.createCellStyle();

            XSSFFont fontColumn = workbook.createFont();
            fontColumn.setBold(true);
            fontColumn.setFontHeight(15);
            fontColumn.setColor(IndexedColors.BLACK.getIndex());

            headerCellStyle.setFont(fontColumn);
            headerCellStyle.setAlignment(HorizontalAlignment.LEFT);
            headerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());

            headerCellStyle.setBorderTop(BorderStyle.THIN);
            headerCellStyle.setBorderBottom(BorderStyle.THIN);
            headerCellStyle.setBorderLeft(BorderStyle.THIN);
            headerCellStyle.setBorderRight(BorderStyle.THIN);

            createCell(row, i, Strings.isNotBlank(columnItem.getTitle()) ? columnItem.getTitle() : "???", headerCellStyle);
        }

        return rowNum + 1;
    }

    private void writeExcelRowData(List<Map<String, Object>> rowData, boolean isAcceptMerge){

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

        for (Map<String, Object> object : rowData) {

            Row row = sheet.createRow(rowCount++);

            int columnCount = 0;

//            for (Object o : object) {

                createCell(row, columnCount++, "ABC", style);
//            }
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
}



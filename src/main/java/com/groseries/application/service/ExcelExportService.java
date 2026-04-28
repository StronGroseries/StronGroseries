package com.groseries.application.service;

import com.groseries.application.dto.MasterListDetailDto;
import com.groseries.application.dto.MasterListSummaryDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.util.List;

public class ExcelExportService {

    public void exportMasterListToExcel(List<MasterListSummaryDto> summary, List<MasterListDetailDto> details, String filePath) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            if (summary != null) {
                createSummarySheet(workbook, summary);
            }
            if (details != null) {
                createDetailSheets(workbook, details);
            }
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        }
    }

    private void createSummarySheet(Workbook workbook, List<MasterListSummaryDto> summary) {
        Sheet sheet = workbook.createSheet("Resumen");

        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle moneyStyle = createMoneyStyle(workbook);
        CellStyle thinBorderStyle = createThinBorderStyle(workbook);

        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Resumen de Listas Maeras");
        titleCell.setCellStyle(titleStyle);

        Row headerRow = sheet.createRow(2);
        headerRow.createCell(0).setCellValue("Mes");
        headerRow.createCell(1).setCellValue("Tiendas");
        headerRow.createCell(2).setCellValue("Total");
        for (int i = 0; i < 3; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
        }

        int rowIdx = 3;
        for (MasterListSummaryDto dto : summary) {
            Row row = sheet.createRow(rowIdx++);
            CellStyle rowStyle = thinBorderStyle;
            row.setRowStyle(rowStyle);
            row.createCell(0).setCellValue(dto.month());
            row.createCell(1).setCellValue(dto.storeNames());
            Cell totalCell = row.createCell(2);
            totalCell.setCellValue(dto.total().doubleValue());
            totalCell.setCellStyle(moneyStyle);
        }

        sheet.setColumnWidth(0, 4000);
        sheet.setColumnWidth(1, 8000);
        sheet.setColumnWidth(2, 4000);
    }

    private void createDetailSheets(Workbook workbook, List<MasterListDetailDto> details) {
        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle moneyStyle = createMoneyStyle(workbook);
        CellStyle storeHeaderStyle = createStoreHeaderStyle(workbook);
        CellStyle thinBorderStyle = createThinBorderStyle(workbook);
        CellStyle qtyStyle = createQtyStyle(workbook);
        CellStyle altRowStyle = createAltRowStyle(workbook);

        for (MasterListDetailDto dto : details) {
            String sheetName = dto.month().length() > 25 ? dto.month().substring(0, 25) : dto.month();
            Sheet sheet = workbook.createSheet(sheetName);

            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(dto.month());
            titleCell.setCellStyle(titleStyle);

            Row colHeaderRow = sheet.createRow(2);
            colHeaderRow.createCell(0).setCellValue("Comprado");
            colHeaderRow.createCell(1).setCellValue("Nombre del Producto");
            colHeaderRow.createCell(2).setCellValue("Cant.");
            colHeaderRow.createCell(3).setCellValue("Precio Unit.");
            colHeaderRow.createCell(4).setCellValue("Total");
            for (int i = 0; i < 5; i++) {
                colHeaderRow.getCell(i).setCellStyle(headerStyle);
            }

            int rowIdx = 3;
            boolean altRow = false;
            BigDecimal sheetTotal = BigDecimal.ZERO;
            for (MasterListDetailDto.StoreItemsDto storeGroup : dto.stores()) {
                Row storeRow = sheet.createRow(rowIdx++);
                sheet.addMergedRegion(new CellRangeAddress(rowIdx - 1, rowIdx - 1, 0, 4));
                Cell storeCell = storeRow.createCell(0);
                storeCell.setCellValue(storeGroup.storeName() + " - " + storeGroup.listName());
                CellStyle mergedStyle = createStoreColoredStyle(workbook, storeGroup.storeColor());
                storeCell.setCellStyle(mergedStyle);

                altRow = false;
                for (MasterListDetailDto.ItemDetailDto item : storeGroup.items()) {
                    Row itemRow = sheet.createRow(rowIdx++);
                    CellStyle rowStyle = altRow ? altRowStyle : thinBorderStyle;
                    altRow = !altRow;

                    Cell checkCell = itemRow.createCell(0);
                    checkCell.setCellValue("[ ]");
                    checkCell.setCellStyle(rowStyle);

                    Cell nameCell = itemRow.createCell(1);
                    nameCell.setCellValue(item.productName());
                    nameCell.setCellStyle(rowStyle);

                    Cell qtyCell = itemRow.createCell(2);
                    qtyCell.setCellValue(item.quantity());
                    qtyCell.setCellStyle(qtyStyle);

                    Cell priceCell = itemRow.createCell(3);
                    priceCell.setCellValue(item.price() != null ? item.price().doubleValue() : 0);
                    priceCell.setCellStyle(moneyStyle);

                    Cell totalCell = itemRow.createCell(4);
                    BigDecimal itemTotal = item.total() != null ? item.total() : BigDecimal.ZERO;
                    totalCell.setCellValue(itemTotal.doubleValue());
                    totalCell.setCellStyle(moneyStyle);
                    sheetTotal = sheetTotal.add(itemTotal);
                }
            }

            rowIdx++;
            Row totalRow = sheet.createRow(rowIdx);
            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("TOTAL");
            totalLabelCell.setCellStyle(createHeaderStyle(workbook));
            sheet.addMergedRegion(new CellRangeAddress(rowIdx, rowIdx, 0, 3));
            Cell totalValueCell = totalRow.createCell(4);
            totalValueCell.setCellValue(sheetTotal.doubleValue());
            totalValueCell.setCellStyle(moneyStyle);

            sheet.setColumnWidth(0, 1500);
            sheet.setColumnWidth(1, 10500);
            sheet.setColumnWidth(2, 2500);
            sheet.setColumnWidth(3, 3500);
            sheet.setColumnWidth(4, 3500);

            sheet.createFreezePane(0, 3);
        }
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.MEDIUM);
        style.setBorderTop(BorderStyle.MEDIUM);
        style.setBorderLeft(BorderStyle.MEDIUM);
        style.setBorderRight(BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createStoreHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setBorderBottom(BorderStyle.MEDIUM);
        style.setBorderTop(BorderStyle.MEDIUM);
        style.setBorderLeft(BorderStyle.MEDIUM);
        style.setBorderRight(BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle createStoreColoredStyle(Workbook workbook, String storeColor) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setBorderBottom(BorderStyle.MEDIUM);
        style.setBorderTop(BorderStyle.MEDIUM);
        style.setBorderLeft(BorderStyle.MEDIUM);
        style.setBorderRight(BorderStyle.MEDIUM);

        if (storeColor != null && !storeColor.isEmpty()) {
            try {
                if (workbook instanceof org.apache.poi.xssf.usermodel.XSSFWorkbook) {
                    int r = Integer.parseInt(storeColor.substring(1, 3), 16);
                    int g = Integer.parseInt(storeColor.substring(3, 5), 16);
                    int b = Integer.parseInt(storeColor.substring(5, 7), 16);
                    byte[] rgb = new byte[]{(byte) r, (byte) g, (byte) b};
                    var xssfColor = new org.apache.poi.xssf.usermodel.XSSFColor(rgb);
                    style.setFillForegroundColor(xssfColor);
                    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                } else {
                    style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
                    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                }
            } catch (Exception e) {
                style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
        } else {
            style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        return style;
    }

    private CellStyle createMoneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("$#,##0.00"));
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle createQtyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createThinBorderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createAltRowStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
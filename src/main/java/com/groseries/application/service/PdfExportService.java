package com.groseries.application.service;

import com.groseries.application.dto.ConsolidatedMasterItemDto;
import com.groseries.application.dto.GroceryItemDto;
import com.groseries.application.dto.GroceryListDto;
import com.groseries.application.dto.MasterListDetailDto;
import com.groseries.application.dto.MasterListDto;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfExportService {

    public void exportGroceryList(GroceryListDto list, List<GroceryItemDto> items, String filePath) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            float margin = 50;
            float yStart = 750;
            float fontSize = 12;
            float titleSize = 18;
            float lineHeight = 20;

            PDType1Font fontRegular = PDType1Font.HELVETICA;
            PDType1Font fontBold = PDType1Font.HELVETICA_BOLD;

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = yStart;

            content.beginText();
            content.setFont(fontBold, titleSize);
            content.newLineAtOffset(margin, y);
            content.showText("Lista de Compras: " + list.name());
            content.endText();
            y -= 25;

            content.beginText();
            content.setFont(fontRegular, fontSize);
            content.newLineAtOffset(margin, y);
            content.showText("Tienda: " + list.storeName());
            content.endText();
            y -= 15;

            content.beginText();
            content.setFont(fontRegular, fontSize);
            content.newLineAtOffset(margin, y);
            content.showText("Mes: " + list.month().format(DateTimeFormatter.ofPattern("MM/yyyy")));
            content.endText();
            y -= 15;

            content.beginText();
            content.setFont(fontRegular, fontSize);
            content.newLineAtOffset(margin, y);
            content.showText("Estado: " + (list.completed() ? "Completada" : "Pendiente"));
            content.endText();
            y -= 30;

            content.setLineWidth(0.5f);
            content.moveTo(margin, y);
            content.lineTo(page.getMediaBox().getWidth() - margin, y);
            content.stroke();
            y -= 20;

            content.beginText();
            content.setFont(fontBold, fontSize);
            content.newLineAtOffset(margin, y);
            content.showText("Items:");
            content.endText();
            y -= lineHeight;

            BigDecimal total = BigDecimal.ZERO;
            for (GroceryItemDto item : items) {
                if (y < 100) {
                    content.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = yStart;
                }

                String itemText = String.format("%s x%d %s", item.productName(), item.quantity(), item.unit());
                BigDecimal price = item.currentPrice() != null ? item.currentPrice() : BigDecimal.ZERO;
                String priceText = String.format("$%.2f", price);

                content.beginText();
                content.setFont(fontRegular, fontSize);
                content.newLineAtOffset(margin, y);
                String checkMark = item.checked() ? "[X]" : "[ ]";
                content.showText(checkMark + " " + itemText);
                content.endText();

                float textWidth = fontRegular.getStringWidth(itemText) / 1000 * fontSize;
                content.beginText();
                content.setFont(fontRegular, fontSize);
                content.newLineAtOffset(margin + textWidth + 20, y);
                content.showText(priceText);
                content.endText();

                total = total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
                y -= lineHeight;
            }

            y -= 10;
            content.moveTo(margin, y);
            content.lineTo(page.getMediaBox().getWidth() - margin, y);
            content.stroke();
            y -= 20;

            content.beginText();
            content.setFont(fontBold, 14);
            content.newLineAtOffset(margin, y);
            content.showText(String.format("Total Estimado: $%.2f", list.estimatedTotal()));
            content.endText();

            content.close();
            document.save(filePath);
        }
    }

    public void exportMasterList(MasterListDto master, String filePath) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            float margin = 50;
            float yStart = 750;
            float fontSize = 12;
            float titleSize = 18;
            float lineHeight = 20;

            PDType1Font fontRegular = PDType1Font.HELVETICA;
            PDType1Font fontBold = PDType1Font.HELVETICA_BOLD;

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = yStart;

            content.beginText();
            content.setFont(fontBold, titleSize);
            content.newLineAtOffset(margin, y);
            content.showText("Lista Maestra - " + master.month().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            content.endText();
            y -= 30;

            for (GroceryListDto list : master.storeLists()) {
                if (y < 150) {
                    content.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = yStart;
                }

                content.setLineWidth(1f);
                content.moveTo(margin, y);
                content.lineTo(page.getMediaBox().getWidth() - margin, y);
                content.stroke();
                y -= 5;

                content.beginText();
                content.setFont(fontBold, fontSize + 2);
                content.newLineAtOffset(margin, y);
                content.showText(list.storeName() + " - " + list.name());
                content.endText();
                y -= lineHeight;

                content.beginText();
                content.setFont(fontRegular, fontSize);
                content.newLineAtOffset(margin + 20, y);
                content.showText(String.format("Items: %d | Total Estimado: $%.2f | %s",
                    list.itemCount(), list.estimatedTotal(), list.completed() ? "Completada" : "Pendiente"));
                content.endText();
                y -= 25;
            }

            y -= 10;
            content.moveTo(margin, y);
            content.lineTo(page.getMediaBox().getWidth() - margin, y);
            content.stroke();
            y -= 20;

            content.beginText();
            content.setFont(fontBold, 16);
            content.newLineAtOffset(margin, y);
            content.showText(String.format("TOTAL GENERAL: $%.2f", master.totalEstimated()));
            content.endText();

            content.close();
            document.save(filePath);
        }
    }

    public void exportMasterListToPdf(List<com.groseries.application.dto.MasterListItemDto> items, String filePath) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            float margin = 50;
            float yStart = 750;
            float fontSize = 12;
            float titleSize = 18;
            float lineHeight = 20;

            PDType1Font fontRegular = PDType1Font.HELVETICA;
            PDType1Font fontBold = PDType1Font.HELVETICA_BOLD;

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = yStart;

            content.beginText();
            content.setFont(fontBold, titleSize);
            content.newLineAtOffset(margin, y);
            content.showText("Lista Maestra");
            content.endText();
            y -= 30;

            content.beginText();
            content.setFont(fontBold, fontSize);
            content.newLineAtOffset(margin, y);
            content.showText(String.format("%-10s %-15s %-15s %-10s %-15s", "Mes", "Tienda", "Lista", "Items", "Total"));
            content.endText();
            y -= lineHeight;

            content.setLineWidth(0.5f);
            content.moveTo(margin, y);
            content.lineTo(page.getMediaBox().getWidth() - margin, y);
            content.stroke();
            y -= 10;

            BigDecimal grandTotal = BigDecimal.ZERO;
            for (com.groseries.application.dto.MasterListItemDto item : items) {
                if (y < 100) {
                    content.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = yStart;
                }

                content.beginText();
                content.setFont(fontRegular, fontSize);
                content.newLineAtOffset(margin, y);
                content.showText(String.format("%-10s %-15s %-15s %-10d %-15.2f",
                    item.month(), item.storeName(), item.listName(), item.itemCount(), item.estimatedTotal()));
                content.endText();

                grandTotal = grandTotal.add(item.estimatedTotal());
                y -= lineHeight;
            }

            y -= 10;
            content.moveTo(margin, y);
            content.lineTo(page.getMediaBox().getWidth() - margin, y);
            content.stroke();
            y -= 20;

            content.beginText();
            content.setFont(fontBold, 14);
            content.newLineAtOffset(margin, y);
            content.showText(String.format("TOTAL GENERAL: $%.2f", grandTotal));
            content.endText();

            content.close();
            document.save(filePath);
        }
    }

    public void exportMasterListDetailToPdf(MasterListDetailDto detail, String filePath) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);

            float margin = 40;
            float pageWidth = page.getMediaBox().getWidth();
            float usableWidth = pageWidth - (2 * margin);

            float fontSize = 9;
            float titleSize = 16;
            float lineHeight = 14;

            PDType1Font fontRegular = PDType1Font.HELVETICA;
            PDType1Font fontBold = PDType1Font.HELVETICA_BOLD;

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = page.getMediaBox().getHeight() - margin;

            BigDecimal grandTotal = BigDecimal.ZERO;
            for (MasterListDetailDto.StoreItemsDto store : detail.stores()) {
                for (MasterListDetailDto.ItemDetailDto item : store.items()) {
                    grandTotal = grandTotal.add(item.total() != null ? item.total() : BigDecimal.ZERO);
                }
            }

            content.beginText();
            content.setFont(fontBold, titleSize);
            content.newLineAtOffset(margin, y);
            content.showText(detail.month());
            content.endText();
            y -= 15;

            content.beginText();
            content.setFont(fontBold, fontSize + 2);
            content.newLineAtOffset(margin, y);
            content.showText("TOTAL: " + String.format("$%.2f", grandTotal));
            content.endText();
            y -= 20;

            float colProduct = margin;
            float colQty = margin + usableWidth * 0.60f;
            float colPrice = margin + usableWidth * 0.70f;
            float colPriceStore = margin + usableWidth * 0.85f;

            content.beginText();
            content.setFont(fontBold, fontSize);
            content.newLineAtOffset(colProduct, y);
            content.showText("Nombre del Producto");
            content.newLineAtOffset(colQty - colProduct, 0);
            content.showText("Cant.");
            content.newLineAtOffset(colPrice - colQty, 0);
            content.showText("Precio");
            content.newLineAtOffset(colPriceStore - colPrice, 0);
            content.showText("Precio Tienda");
            content.endText();
            y -= 5;

            content.moveTo(margin, y);
            content.lineTo(pageWidth - margin, y);
            content.stroke();
            y -= 15;

            for (MasterListDetailDto.StoreItemsDto store : detail.stores()) {
                if (store.storeColor() != null && !store.storeColor().isEmpty()) {
                    try {
                        PDColor color = parseColor(store.storeColor());
                        content.setNonStrokingColor(color);
                    } catch (Exception ignored) {}
                }
                content.beginText();
                content.setFont(fontBold, fontSize);
                content.newLineAtOffset(colProduct, y);
                content.showText(store.storeName() + " - " + store.listName());
                content.endText();
                content.setNonStrokingColor(new PDColor(new float[]{0, 0, 0}, PDDeviceRGB.INSTANCE));
                y -= lineHeight;

                for (MasterListDetailDto.ItemDetailDto item : store.items()) {
                    if (y < 40) {
                        content.close();
                        page = new PDPage(PDRectangle.LETTER);
                        document.addPage(page);
                        content = new PDPageContentStream(document, page);
                        y = page.getMediaBox().getHeight() - margin;
                        content.setLineWidth(0.5f);
                        content.moveTo(margin, y);
                        content.lineTo(pageWidth - margin, y);
                        content.stroke();
                        y -= 15;
                    }

                    content.beginText();
                    content.setFont(fontRegular, fontSize);
                    content.newLineAtOffset(colProduct, y);
                    content.showText("[ ] " + truncate(item.productName(), 60));
                    content.newLineAtOffset(colQty - colProduct, 0);
                    content.showText(String.valueOf(item.quantity()));
                    content.newLineAtOffset(colPrice - colQty, 0);
                    content.showText(item.price() != null ? String.format("$%.2f", item.price()) : "$0.00");
                    content.newLineAtOffset(colPriceStore - colPrice, 0);
                    content.showText("");
                    content.endText();
                    y -= lineHeight;
                }
            }

            content.close();
            document.save(filePath);
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }

    private PDColor parseColor(String colorStr) {
        if (colorStr == null || colorStr.isEmpty()) return new PDColor(new float[]{0, 0, 0}, PDDeviceRGB.INSTANCE);
        if (colorStr.startsWith("#")) {
            int r = Integer.parseInt(colorStr.substring(1, 3), 16);
            int g = Integer.parseInt(colorStr.substring(3, 5), 16);
            int b = Integer.parseInt(colorStr.substring(5, 7), 16);
            return new PDColor(new float[]{r / 255f, g / 255f, b / 255f}, PDDeviceRGB.INSTANCE);
        }
        return new PDColor(new float[]{0, 0, 0}, PDDeviceRGB.INSTANCE);
    }
}
package com.euraxessafrica.export.internal;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
class XlsxContactExportWriter {

    byte[] write(List<ExportContactRow> rows) {
        try (
                XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()
        ) {
            Sheet sheet = workbook.createSheet("Contacts");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < ExportHeaders.CONTACT_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(ExportHeaders.CONTACT_HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;

            for (ExportContactRow contact : rows) {
                Row row = sheet.createRow(rowIndex++);

                set(row, 0, contact.emailAddress());
                set(row, 1, contact.firstName());
                set(row, 2, contact.lastName());
                set(row, 3, contact.countryOfOrigin());
                set(row, 4, contact.city());
                set(row, 5, contact.phoneNumber());
                set(row, 6, contact.affiliation());
                set(row, 7, contact.function());
                set(row, 8, contact.experience());
                set(row, 9, contact.facultyDepartment());
                set(row, 10, contact.researchCareerStage());
                set(row, 11, contact.tags());
            }

            sheet.createFreezePane(0, 1);

            int[] widths = {
                    32, 18, 18, 20, 24, 18,
                    36, 24, 18, 30, 28, 40
            };

            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            workbook.write(output);
            return output.toByteArray();

        } catch (Exception ex) {
            throw new ExportGenerationException(
                    "Unable to generate XLSX export",
                    ex
            );
        }
    }

    private void set(Row row, int index, String value) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value == null ? "" : value);
    }
}

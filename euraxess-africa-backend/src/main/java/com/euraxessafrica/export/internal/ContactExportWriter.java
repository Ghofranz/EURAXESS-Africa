package com.euraxessafrica.export.internal;

import com.euraxessafrica.export.ExportFormat;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class ContactExportWriter {

    private final CsvContactExportWriter csvWriter;
    private final XlsxContactExportWriter xlsxWriter;

    ContactExportWriter(
            CsvContactExportWriter csvWriter,
            XlsxContactExportWriter xlsxWriter
    ) {
        this.csvWriter = csvWriter;
        this.xlsxWriter = xlsxWriter;
    }

    byte[] write(
            ExportFormat format,
            List<ExportContactRow> rows
    ) {
        return switch (format) {
            case CSV -> csvWriter.write(rows);
            case XLSX -> xlsxWriter.write(rows);
        };
    }
}

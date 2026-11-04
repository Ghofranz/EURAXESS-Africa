package com.euraxessafrica.export.internal;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
class CsvContactExportWriter {

    byte[] write(List<ExportContactRow> rows) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();

            try (
                    OutputStreamWriter writer = new OutputStreamWriter(
                            output,
                            StandardCharsets.UTF_8
                    );
                    CSVPrinter printer = new CSVPrinter(
                            writer,
                            CSVFormat.DEFAULT.builder()
                                    .setDelimiter(';')
                                    .setHeader(ExportHeaders.CONTACT_HEADERS)
                                    .get()
                    )
            ) {
                for (ExportContactRow row : rows) {
                    printer.printRecord(
                            row.emailAddress(),
                            row.firstName(),
                            row.lastName(),
                            row.countryOfOrigin(),
                            row.city(),
                            row.phoneNumber(),
                            row.affiliation(),
                            row.function(),
                            row.experience(),
                            row.facultyDepartment(),
                            row.researchCareerStage(),
                            row.tags()
                    );
                }
            }

            return output.toByteArray();
        } catch (Exception ex) {
            throw new ExportGenerationException(
                    "Unable to generate CSV export",
                    ex
            );
        }
    }
}

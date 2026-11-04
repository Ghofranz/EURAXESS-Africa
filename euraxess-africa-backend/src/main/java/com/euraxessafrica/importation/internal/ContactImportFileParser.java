package com.euraxessafrica.importation.internal;

import com.euraxessafrica.importation.ImportFileType;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
class ContactImportFileParser {

    static final List<String> EXPECTED_HEADERS = List.of(
            "Email Address",
            "First Name",
            "Last Name",
            "Country of origin",
            "City / location where you live",
            "Phone Number",
            "Affiliation (university, institute, company...)",
            "Function",
            "Experience",
            "Faculty / Department",
            "Research career stage",
            "Tags"
    );

    List<ParsedContactRow> parse(
            MultipartFile file,
            ImportFileType fileType,
            int maxRows
    ) {
        try {
            List<ParsedContactRow> rows = switch (fileType) {
                case CSV -> parseCsv(file);
                case XLSX -> parseXlsx(file);
            };

            if (rows.size() > maxRows) {
                throw new InvalidImportFileException(
                        "File contains " + rows.size()
                                + " rows; maximum allowed is " + maxRows
                );
            }

            return rows;
        } catch (InvalidImportFileException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidImportFileException(
                    "Unable to read import file: " + ex.getMessage(),
                    ex
            );
        }
    }

    private List<ParsedContactRow> parseCsv(MultipartFile file) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get();

        try (
                Reader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
                );
                CSVParser parser = format.parse(reader)
        ) {
            Map<String, Integer> headerMap = parser.getHeaderMap();
            validateHeaders(headerMap.keySet());

            List<ParsedContactRow> result = new ArrayList<>();

            for (CSVRecord record : parser) {
                if (isCsvRecordBlank(record)) {
                    continue;
                }

                Map<String, String> values = new LinkedHashMap<>();
                for (String header : EXPECTED_HEADERS) {
                    values.put(header, safeCsvValue(record, header));
                }

                result.add(toRow(
                        Math.toIntExact(record.getRecordNumber() + 1),
                        values
                ));
            }

            return result;
        }
    }

    private List<ParsedContactRow> parseXlsx(MultipartFile file) throws IOException {
        try (
                InputStream input = file.getInputStream();
                Workbook workbook = WorkbookFactory.create(input)
        ) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new InvalidImportFileException("Excel file has no worksheet");
            }

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> iterator = sheet.rowIterator();

            if (!iterator.hasNext()) {
                throw new InvalidImportFileException("Excel file is empty");
            }

            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            Row headerRow = iterator.next();

            Map<String, Integer> indexes = new LinkedHashMap<>();
            for (Cell cell : headerRow) {
                String header = clean(formatter.formatCellValue(cell));
                if (header != null) {
                    indexes.put(header, cell.getColumnIndex());
                }
            }

            validateHeaders(indexes.keySet());

            List<ParsedContactRow> result = new ArrayList<>();

            while (iterator.hasNext()) {
                Row row = iterator.next();
                Map<String, String> values = new LinkedHashMap<>();

                for (String header : EXPECTED_HEADERS) {
                    Integer index = indexes.get(header);
                    Cell cell = index == null
                            ? null
                            : row.getCell(index, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

                    values.put(
                            header,
                            cell == null ? null : clean(formatter.formatCellValue(cell))
                    );
                }

                if (values.values().stream().allMatch(Objects::isNull)) {
                    continue;
                }

                result.add(toRow(row.getRowNum() + 1, values));
            }

            return result;
        }
    }

    private void validateHeaders(Collection<String> actualHeaders) {
        Set<String> actual = new LinkedHashSet<>(actualHeaders);
        List<String> missing = EXPECTED_HEADERS.stream()
                .filter(expected -> !actual.contains(expected))
                .toList();

        if (!missing.isEmpty()) {
            throw new InvalidImportFileException(
                    "Missing required column(s): " + String.join(", ", missing)
            );
        }
    }

    private ParsedContactRow toRow(
            int rowNumber,
            Map<String, String> values
    ) {
        return new ParsedContactRow(
                rowNumber,
                values.get("Email Address"),
                values.get("First Name"),
                values.get("Last Name"),
                values.get("Country of origin"),
                values.get("City / location where you live"),
                values.get("Phone Number"),
                values.get("Affiliation (university, institute, company...)"),
                values.get("Function"),
                values.get("Experience"),
                values.get("Faculty / Department"),
                values.get("Research career stage"),
                parseTags(values.get("Tags")),
                clip(values.toString(), 4000)
        );
    }

    private Set<String> parseTags(String rawTags) {
        if (rawTags == null || rawTags.isBlank()) {
            return Set.of();
        }

        Set<String> result = new LinkedHashSet<>();
        for (String value : rawTags.split("[;|]")) {
            String cleaned = clean(value);
            if (cleaned != null) {
                result.add(cleaned);
            }
        }
        return result;
    }

    private boolean isCsvRecordBlank(CSVRecord record) {
        for (String value : record) {
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String safeCsvValue(CSVRecord record, String header) {
        if (!record.isMapped(header) || !record.isSet(header)) {
            return null;
        }
        return clean(record.get(header));
    }

    private static String clean(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static String clip(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}

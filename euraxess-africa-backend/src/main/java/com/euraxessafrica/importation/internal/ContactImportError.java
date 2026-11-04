package com.euraxessafrica.importation.internal;

import jakarta.persistence.*;

@Entity
@Table(name = "contact_import_error")
class ContactImportError {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "import_id", nullable = false)
    private java.util.UUID importId;

    @Column(name = "row_number", nullable = false)
    private int rowNumber;

    @Column(name = "field_name", length = 100)
    private String fieldName;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "raw_data", length = 4000)
    private String rawData;

    protected ContactImportError() {
    }

    ContactImportError(
            java.util.UUID importId,
            int rowNumber,
            String fieldName,
            String message,
            String rawData
    ) {
        this.importId = importId;
        this.rowNumber = rowNumber;
        this.fieldName = fieldName;
        this.message = message;
        this.rawData = rawData;
    }

    Long getId() { return id; }
    int getRowNumber() { return rowNumber; }
    String getFieldName() { return fieldName; }
    String getMessage() { return message; }
    String getRawData() { return rawData; }
}

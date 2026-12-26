# Changelog

Versions follow [Semantic Versioning](https://semver.org).

## 3.0.0

### Breaking changes

- Java 25 and Spring Boot 4.2 are required.
- `excel-mapper` uses Jackson 3: pass a `tools.jackson.databind.ObjectMapper` instead of the Jackson 2 one.
- `DocumentProcessorService` implementations declare their type with `getDocumentType()`. `DocumentType` no longer holds
  the name of the processor class.
- PDF form fields are flattened when a document is reduced: their values stay visible but can't be edited.
- Encrypted PDF documents are rejected.

### Changed

- iText 5 (AGPL) is replaced by Apache PDFBox (Apache License 2.0).
- Images keep their transparency when they are scaled down.
- A PDF is returned untouched if the result is not smaller than the original.
- Apache POI 5.5.1.

### Fixed

- `document-toolkit` auto-configuration is now detected by Spring Boot and registers every bean it needs.
- The content of every page is compressed; the first one was skipped.
- `long`, `BigDecimal` and any other number are exported to Excel. They were exported as empty cells.
- Cell styles are shared by column, so big exports no longer hit the Excel limit of 64,000 styles.
- The Excel filter includes the last row, and every column is auto-sized.
- `headerRow` is respected when writing and reading the data rows.
- `CURRENCY_EUR` uses the euro symbol instead of the dollar one.
- Dates with time at midnight can be imported.
- `commons-compress` is now a transitive dependency of `excel-mapper`.

## 2.0.0

- New `excel-mapper` module.

## 1.0.0

- First version, with PDF size reduction.

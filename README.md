# document-manager-lib

[![CI](https://github.com/lrcortizo/document-manager-lib/actions/workflows/ci.yml/badge.svg)](https://github.com/lrcortizo/document-manager-lib/actions/workflows/ci.yml)

Java library to work with documents. It has two independent modules:

| Module | What it does |
| --- | --- |
| `document-toolkit` | Reduces the size of PDF documents. Spring Boot auto-configured. |
| `excel-mapper` | Maps annotated Java classes to Excel sheets and back. |

Requires Java 25 and Spring Boot 4.2. See the [changelog](CHANGELOG.md) to upgrade from a previous version.

## Installation

The library is not published in Maven Central. Install it in your local repository:

```bash
git clone https://github.com/lrcortizo/document-manager-lib.git
cd document-manager-lib
mvn install
```

And add the module you need:

```xml
<dependency>
    <groupId>com.lrcortizo.document.manager</groupId>
    <artifactId>document-toolkit</artifactId> <!-- or excel-mapper -->
    <version>3.0.0</version>
</dependency>
```

## document-toolkit

Inject `DocumentManagerService`:

```java
// Documents over 1 MB are reduced, with images of up to 1200 px
byte[] reduced = documentManagerService.reduceDocumentSize(pdf, DocumentType.PDF);

// Custom limits: 5 MB and 800 px
byte[] reduced = documentManagerService.reduceDocumentSize(pdf, DocumentType.PDF, 5, 800);
```

Large images are scaled down and saved as JPEG, and uncompressed content is compressed. The first limit decides whether
the document is processed; it doesn't guarantee the final size. Form fields are flattened, and encrypted documents are
rejected with a `DocumentManagerException`.

### Supporting another document type

1. Add the type to `DocumentType`.
2. Implement `DocumentProcessorService`, returning that type in `getDocumentType()`.
3. Register it as a bean in `DocumentManagerAutoConfiguration`.

## excel-mapper

### Model

Implement `SheetDTO` and annotate the class and its fields:

```java
@CellHeader(labels = {"Name", "Units", "Price"}, filterScroll = true)
public record ProductSheet(

        @CellData(name = "name", column = 0, type = CellFormatCatalog.STRING)
        String name,

        @CellData(name = "units", column = 1, type = CellFormatCatalog.NUMBER)
        int units,

        @CellData(name = "price", column = 2, type = CellFormatCatalog.CURRENCY_EUR)
        BigDecimal price
) implements SheetDTO {
}
```

A field can also be another `SheetDTO`, and its columns are added to the same sheet.

`@CellHeader`

| Attribute | Description | Default |
| --- | --- | --- |
| `labels` | Column titles, in order | Required |
| `filterScroll` | Adds a filter to the header | `false` |
| `style` | Style of the header | `HEADER` |
| `headerRow` | Row of the header, starting at 0. The data goes right below | `0` |

`@CellData`

| Attribute | Description | Default |
| --- | --- | --- |
| `name` | Unique name of the column | Required |
| `column` | Position of the column, starting at 0 | Required |
| `type` | Format of the cell, from `CellFormatCatalog` | `GENERAL` |
| `style` | Style of the cell, from `CellStyleCatalog` | `STANDARD` |
| `selectable` | Enum with the allowed values, shown as a list. Uses `toString()` | None |

### Export

```java
try (XSSFWorkbook workbook = ExcelMapper.generateWorkbook(products, "Products")) {
    workbook.write(outputStream);
}
```

The list needs at least one row.

### Import

```java
XSSFWorkbook workbook = ExcelMapper.obtainValidWorkbook(multipartFile);
List<SheetDTO> products = ExcelMapper.obtainSheets(workbook, objectMapper, ProductSheet.class);
```

It reads the first sheet and closes the workbook. `objectMapper` is a Jackson 3 `tools.jackson.databind.ObjectMapper`.

## License

[MIT](LICENSE)

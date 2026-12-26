package com.lrcortizo.document.manager.xlsx.mapper;

import com.lrcortizo.document.manager.xlsx.exception.ExcelExportException;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.test.model.ProductSheetTestDTO;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExcelMapperRoundTripTest {

    private static final String SHEET_NAME = "Products";

    @Test
    void given_exported_workbook_when_import_then_return_same_data() throws IOException {
        // Given
        final List<ProductSheetTestDTO> products = List.of(
                this.createProduct(1, LocalDateTime.of(2026, 12, 26, 18, 30)),
                this.createProduct(2, LocalDateTime.of(2026, 12, 27, 0, 0)));

        // When
        final List<SheetDTO> result = ExcelMapper.obtainSheets(
                this.export(products), JsonMapper.shared(), ProductSheetTestDTO.class);

        // Then
        assertThat(result)
                .usingRecursiveFieldByFieldElementComparatorOnFields(
                        "name", "units", "barcode", "released", "updated", "active")
                .containsExactlyElementsOf(products);
        assertThat(((ProductSheetTestDTO) result.getFirst()).price()).isEqualByComparingTo("19.95");
    }

    @Test
    void given_custom_header_row_when_generateWorkbook_then_filter_includes_every_row() throws IOException {
        try (final XSSFWorkbook workbook = this.export(this.createProducts(3))) {
            assertEquals("A3:G6", workbook.getSheetAt(0).getCTWorksheet().getAutoFilter().getRef());
            assertEquals("Name", workbook.getSheetAt(0).getRow(2).getCell(0).getStringCellValue());
        }
    }

    @Test
    void given_more_rows_when_generateWorkbook_then_use_the_same_number_of_styles() throws IOException {
        try (final XSSFWorkbook small = this.export(this.createProducts(1));
             final XSSFWorkbook big = this.export(this.createProducts(200))) {
            assertEquals(small.getNumCellStyles(), big.getNumCellStyles());
        }
    }

    @Test
    void given_no_rows_when_generateWorkbook_then_throwException() {
        final List<ProductSheetTestDTO> products = List.of();

        assertThrows(ExcelExportException.class, () -> ExcelMapper.generateWorkbook(products, SHEET_NAME));
    }

    private XSSFWorkbook export(final List<ProductSheetTestDTO> products) throws IOException {
        try (final XSSFWorkbook workbook = ExcelMapper.generateWorkbook(products, SHEET_NAME);
             final ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.write(output);
            return new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()));
        }
    }

    private List<ProductSheetTestDTO> createProducts(final int total) {
        return IntStream.range(0, total)
                .mapToObj(index -> this.createProduct(index, LocalDateTime.of(2026, 12, 26, 18, 30)))
                .toList();
    }

    private ProductSheetTestDTO createProduct(final int index, final LocalDateTime updated) {
        return new ProductSheetTestDTO("Product " + index, index, 8_400_000_000_000L + index,
                new BigDecimal("19.95"), LocalDate.of(2026, 1, 15), updated, true);
    }
}

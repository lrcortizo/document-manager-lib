package com.lrcortizo.document.manager.xlsx.test.model;

import com.lrcortizo.document.manager.xlsx.annotation.CellData;
import com.lrcortizo.document.manager.xlsx.annotation.CellHeader;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.CellFormatCatalog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@CellHeader(labels = {"Name", "Units", "Barcode", "Price", "Released", "Updated", "Active"}, filterScroll = true, headerRow = 2)
public record ProductSheetTestDTO(
        @CellData(name = "name", column = 0, type = CellFormatCatalog.STRING)
        String name,

        @CellData(name = "units", column = 1, type = CellFormatCatalog.NUMBER)
        int units,

        @CellData(name = "barcode", column = 2, type = CellFormatCatalog.NUMBER)
        long barcode,

        @CellData(name = "price", column = 3, type = CellFormatCatalog.CURRENCY_EUR)
        BigDecimal price,

        @CellData(name = "released", column = 4, type = CellFormatCatalog.DATE)
        LocalDate released,

        @CellData(name = "updated", column = 5, type = CellFormatCatalog.DATE_TIME)
        LocalDateTime updated,

        @CellData(name = "active", column = 6, type = CellFormatCatalog.BOOLEAN)
        boolean active
) implements SheetDTO {
}

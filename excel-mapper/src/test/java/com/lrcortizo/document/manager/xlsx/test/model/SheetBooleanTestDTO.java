package com.lrcortizo.document.manager.xlsx.test.model;

import com.lrcortizo.document.manager.xlsx.annotation.CellData;
import com.lrcortizo.document.manager.xlsx.annotation.CellHeader;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.CellFormatCatalog;
import com.lrcortizo.document.manager.xlsx.model.selectable.BooleanSelectable;
import lombok.Builder;

@Builder
@CellHeader(labels = {"Test1", "Test2"})
public record SheetBooleanTestDTO(
        @CellData(name = "testColumnA", column = 0, type = CellFormatCatalog.STRING)
        String testColumnA,

        @CellData(name = "testColumnB", column = 1, type = CellFormatCatalog.BOOLEAN, selectable = BooleanSelectable.class)
        Boolean testColumnB
) implements SheetDTO {
}

package com.lrcortizo.document.manager.xlsx.test.model;

import com.lrcortizo.document.manager.xlsx.annotation.CellData;
import com.lrcortizo.document.manager.xlsx.annotation.CellHeader;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.CellFormatCatalog;
import lombok.Builder;

@Builder
@CellHeader(labels = {"Parent Field"})
public record ParentSheetTestDTO(
        @CellData(name = "parentField", column = 0, type = CellFormatCatalog.STRING)
        String parentField,

        SheetTestDTO nestedSheet
) implements SheetDTO {
}

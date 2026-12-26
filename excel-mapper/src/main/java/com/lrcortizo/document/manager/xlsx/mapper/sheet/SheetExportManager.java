package com.lrcortizo.document.manager.xlsx.mapper.sheet;

import com.lrcortizo.document.manager.xlsx.annotation.CellData;
import com.lrcortizo.document.manager.xlsx.annotation.CellHeader;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.CellFormatCatalog;
import com.lrcortizo.document.manager.xlsx.model.selectable.VoidSelectable;
import com.lrcortizo.document.manager.xlsx.utils.CellDataManager;
import com.lrcortizo.document.manager.xlsx.utils.CellStyleManager;
import lombok.experimental.UtilityClass;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;


@UtilityClass
public class SheetExportManager {

    public void createHeaderRow(final XSSFWorkbook workbook,
                                final XSSFSheet sheet,
                                final List<? extends SheetDTO> dataSheets) {

        final Class<? extends SheetDTO> sheetClass = dataSheets.getFirst().getClass();
        final CellHeader cellHeader = CellDataManager.obtainCellHeader(sheetClass);
        final String[] labels = CellDataManager.obtainAllLabels(sheetClass);
        final int totalColumns = labels.length;

        final XSSFRow headerRow = sheet.createRow(cellHeader.headerRow());
        sheet.createFreezePane(0, cellHeader.headerRow() + 1);
        final XSSFCellStyle headerStyle = CellStyleManager.obtainDataCellStyle(workbook, cellHeader.style(),
                CellFormatCatalog.STRING);

        IntStream.range(0, totalColumns)
                .forEach(column -> CellDataManager.addHeaderDataCell(headerRow, headerStyle, labels[column], column));
        autosizeColumns(sheet, totalColumns);
        setColumnsFilter(sheet, cellHeader, dataSheets.size(), totalColumns);
    }

    public void createDataRows(final XSSFWorkbook workbook, final XSSFSheet sheet,
                               final List<? extends SheetDTO> dataSheets) {

        final Class<? extends SheetDTO> sheetClass = dataSheets.getFirst().getClass();
        final List<CellData> cellsData = CellDataManager.obtainCellData(sheetClass);
        final Map<Integer, XSSFCellStyle> styleByColumn = createColumnStyles(workbook, cellsData);
        final int startRow = CellDataManager.obtainDataStartRow(sheetClass);

        IntStream.range(0, dataSheets.size())
                .forEach(index -> createDataRow(
                        sheet.createRow(startRow + index), dataSheets.get(index), cellsData, styleByColumn));

        cellsData.forEach(cellData -> setValidator(sheet, cellData, startRow, startRow + dataSheets.size() - 1));
        styleByColumn.forEach(sheet.getColumnHelper()::setColDefaultStyle);
        autosizeColumns(sheet, cellsData.size());
    }

    /**
     * One style per column shared by all its cells, because a workbook only supports 64,000 styles.
     */
    private Map<Integer, XSSFCellStyle> createColumnStyles(final XSSFWorkbook workbook, final List<CellData> cellsData) {
        return cellsData.stream()
                .collect(Collectors.toMap(CellData::column, cellData -> CellStyleManager
                        .obtainDataCellStyle(workbook, cellData.style(), cellData.type()), (first, second) -> second));
    }

    private void setColumnsFilter(final XSSFSheet sheet, final CellHeader cellHeader, final int totalRows,
                                  final int totalColumns) {
        if (cellHeader.filterScroll()) {
            sheet.setAutoFilter(new CellRangeAddress(
                    cellHeader.headerRow(), cellHeader.headerRow() + totalRows, 0, totalColumns - 1));
        }
    }

    private void createDataRow(final XSSFRow row, final SheetDTO dataSheet, final List<CellData> cellsData,
                               final Map<Integer, XSSFCellStyle> styleByColumn) {
        final Map<String, Object> sheetValueByName = SheetMapper.obtainSheetValueByName(dataSheet);
        cellsData.forEach(cellData -> CellDataManager.addDataCell(
                row, cellData, styleByColumn.get(cellData.column()), sheetValueByName.get(cellData.name())));
    }

    private void setValidator(final XSSFSheet sheet, final CellData cellData, final int firstRow,
                              final int lastRow) {
        final String[] explicitConstants = Stream.of(cellData.selectable())
                .filter(Predicate.not(VoidSelectable.class::equals))
                .map(Class::getEnumConstants)
                .flatMap(selectableConstants -> Stream.of(selectableConstants).map(Enum::toString))
                .toArray(String[]::new);

        if (explicitConstants.length != 0) {
            addValidator(sheet, explicitConstants, cellData.column(), firstRow, lastRow);
        }
    }

    private void addValidator(final XSSFSheet sheet, final String[] explicitConstants, final int column,
                              final int firstRow, final int lastRow) {
        final DataValidationHelper dvHelper = sheet.getDataValidationHelper();
        final DataValidationConstraint dvConstraint = dvHelper.createExplicitListConstraint(explicitConstants);
        final CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, column, column);

        final DataValidation dataValidation = dvHelper.createValidation(dvConstraint, addressList);

        if (dataValidation instanceof final XSSFDataValidation xssfDataValidation) {
            xssfDataValidation.setSuppressDropDownArrow(true);
            xssfDataValidation.setShowErrorBox(true);
        }
        sheet.addValidationData(dataValidation);
    }

    private void autosizeColumns(final XSSFSheet sheet, final int totalColumns) {
        IntStream.range(0, totalColumns)
                .forEach(sheet::autoSizeColumn);
    }
}

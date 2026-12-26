package com.lrcortizo.document.manager.xlsx.mapper.sheet;

import com.lrcortizo.document.manager.xlsx.annotation.CellData;
import com.lrcortizo.document.manager.xlsx.exception.ExcelImportException;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.CellFormatCatalog;
import com.lrcortizo.document.manager.xlsx.utils.CellDataManager;
import com.lrcortizo.document.manager.xlsx.utils.StreamManager;
import lombok.experimental.UtilityClass;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@UtilityClass
public class SheetImportManager {

    public List<SheetDTO> obtainSheets(final Sheet sheet, final ObjectMapper objectMapper,
                                       final Class<? extends SheetDTO> sheetModel) {
        final int dataStartRow = CellDataManager.obtainDataStartRow(sheetModel);
        final List<Row> rows = StreamManager.obtainStreamFromIterator(sheet.spliterator())
                .filter(row -> row.getRowNum() >= dataStartRow)
                .toList();

        final List<CellData> cellsData = CellDataManager.obtainCellData(sheetModel);

        return rows.stream()
                .map(row -> obtainRowsData(row, cellsData))
                .map(rowsData -> SheetMapper.obtainSheet(objectMapper, rowsData, sheetModel))
                .toList();
    }

    private Map<String, Object> obtainRowsData(final Row row, final List<CellData> cellsData) {
        final Map<Integer, CellData> cellDataByColumn = obtainCellDataByColumn(cellsData);
        final Map<Integer, Object> cellByColumn = StreamManager.obtainStreamFromIterator(row.spliterator())
                .collect(Collectors.toUnmodifiableMap(Cell::getColumnIndex, SheetImportManager::convertCellValue));

        try {
            return cellByColumn.keySet().stream()
                    .collect(Collectors.toUnmodifiableMap(
                            column -> cellDataByColumn.get(column).name(),
                            column -> adaptDate(cellDataByColumn.get(column), cellByColumn.get(column))));
        } catch (final RuntimeException exception) {
            throw new ExcelImportException("Excel file doesnt match with model type", exception);
        }

    }

    private Map<Integer, CellData> obtainCellDataByColumn(final List<CellData> cellsData) {
        return cellsData.stream()
                .collect(Collectors.toUnmodifiableMap(CellData::column, Function.identity()));
    }

    /**
     * Midnight is read as a date without time, but the model still expects a date with time.
     */
    private Object adaptDate(final CellData cellData, final Object value) {
        return cellData.type() == CellFormatCatalog.DATE_TIME && value instanceof final LocalDate date
                ? date.atStartOfDay()
                : value;
    }

    private Object convertCellValue(final Cell cell) {
        return switch (cell.getCellType()) {
            case _NONE, BLANK -> "";
            case NUMERIC -> convertNumericCell(cell);
            case BOOLEAN -> cell.getBooleanCellValue();
            case STRING -> cell.getStringCellValue();
            case FORMULA -> obtainFormula(cell);
            case ERROR -> cell.getErrorCellValue();
        };
    }

    private Object convertNumericCell(final Cell cell) {
        return DateUtil.isCellDateFormatted(cell) ? convertDateCell(cell) : cell.getNumericCellValue();
    }

    private Object convertDateCell(final Cell cell) {
        final LocalDateTime dateTime = cell.getLocalDateTimeCellValue();
        // If no time component (00:00:00), return LocalDate only
        return LocalTime.MIN.equals(dateTime.toLocalTime()) ? dateTime.toLocalDate() : dateTime;
    }

    private Object obtainFormula(final Cell cell) {
        final String formula = cell.getCellFormula();
        return "TRUE()".equalsIgnoreCase(formula) || "FALSE()".equalsIgnoreCase(formula) ?
                cell.getBooleanCellValue() :
                formula;
    }
}

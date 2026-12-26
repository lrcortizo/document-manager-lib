package com.lrcortizo.document.manager.xlsx.mapper;

import com.lrcortizo.document.manager.xlsx.exception.ExcelExportException;
import com.lrcortizo.document.manager.xlsx.exception.ExcelImportException;
import com.lrcortizo.document.manager.xlsx.mapper.sheet.SheetExportManager;
import com.lrcortizo.document.manager.xlsx.mapper.sheet.SheetImportManager;
import com.lrcortizo.document.manager.xlsx.model.SheetDTO;
import com.lrcortizo.document.manager.xlsx.model.catalog.SheetConstants;
import com.lrcortizo.document.manager.xlsx.utils.SheetValidator;
import lombok.experimental.UtilityClass;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@UtilityClass
public class ExcelMapper {

    public XSSFWorkbook generateWorkbook(final List<? extends SheetDTO> sheets, final String sheetName) {
        if (sheets.isEmpty()) {
            throw new ExcelExportException("At least one row is required to generate the workbook");
        }
        try {
            final XSSFWorkbook workbook = new XSSFWorkbook();
            final XSSFSheet spreadsheet = workbook.createSheet(sheetName);
            SheetExportManager.createHeaderRow(workbook, spreadsheet, sheets);
            SheetExportManager.createDataRows(workbook, spreadsheet, sheets);

            return workbook;

        } catch (final RuntimeException re) {
            throw new ExcelExportException(re.getMessage(), re);
        }
    }

    public XSSFWorkbook obtainValidWorkbook(final MultipartFile excelFile) {
        SheetValidator.validateExcelFile(excelFile);
        return createWorkbook(excelFile);
    }

    public List<SheetDTO> obtainSheets(final XSSFWorkbook xssfWorkbook, final ObjectMapper objectMapper,
                                       final Class<? extends SheetDTO> sheetModel) {
        try (xssfWorkbook) {
            return SheetImportManager.obtainSheets(xssfWorkbook.getSheetAt(0), objectMapper, sheetModel);
        } catch (final IllegalArgumentException | JacksonException | IOException exception) {
            throw new ExcelImportException(exception.getMessage(), exception);
        }
    }

    private XSSFWorkbook createWorkbook(final MultipartFile excel) {
        try {
            ZipSecureFile.setMinInflateRatio(SheetConstants.COMPRESS_RATIO);
            return new XSSFWorkbook(excel.getInputStream());
        } catch (final IOException ioe) {
            throw new ExcelImportException(ioe.getMessage(), ioe);
        }
    }
}

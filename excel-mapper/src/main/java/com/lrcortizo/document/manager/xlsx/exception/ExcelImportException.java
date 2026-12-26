package com.lrcortizo.document.manager.xlsx.exception;

public class ExcelImportException extends ExcelMapperException {

    public ExcelImportException(final String message) {
        super(message);
    }

    public ExcelImportException(final String message, final Throwable cause) {
        super(message, cause);
    }
}


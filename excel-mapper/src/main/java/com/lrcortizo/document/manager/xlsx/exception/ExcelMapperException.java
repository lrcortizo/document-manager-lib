package com.lrcortizo.document.manager.xlsx.exception;

public class ExcelMapperException extends RuntimeException {

    public ExcelMapperException(final String message) {
        super(message);
    }

    public ExcelMapperException(final String message, final Throwable cause) {
        super(message, cause);
    }
}


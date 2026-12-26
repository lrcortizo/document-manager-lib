package com.lrcortizo.document.manager.toolkit.service.processor;

import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;

public interface DocumentProcessorService {

    DocumentType getDocumentType();

    byte[] reduceSize(byte[] document, int maxDocumentSize, int maxImageSize);
}

package com.lrcortizo.document.manager.toolkit.service.processor.pdf;

import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PdfProcessorService implements DocumentProcessorService {

    private final PdfReductionService pdfReductionService;

    @Override
    public DocumentType getDocumentType() {
        return DocumentType.PDF;
    }

    @Override
    public byte[] reduceSize(final byte[] document, final int maxDocumentSize, final int maxImageSize) {
        return maxDocumentSize < document.length
                ? this.pdfReductionService.reducePdf(document, maxImageSize)
                : document;
    }
}

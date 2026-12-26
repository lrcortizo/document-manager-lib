package com.lrcortizo.document.manager.toolkit.service;

import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorResolver;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DocumentManagerService {

    private static final int MB_SIZE = 1024 * 1024;

    private static final int DEFAULT_MAX_DOCUMENT_SIZE = 1;

    private static final int DEFAULT_MAX_IMAGE_SIZE = 1200;

    private final DocumentProcessorResolver documentProcessorResolver;

    public byte[] reduceDocumentSize(final byte[] document, final DocumentType documentType) {
        return this.reduceDocumentSize(document, documentType, DEFAULT_MAX_DOCUMENT_SIZE, DEFAULT_MAX_IMAGE_SIZE);
    }

    /**
     * Reduces a document that is larger than the given size. Smaller documents are returned untouched.
     *
     * @param maxDocumentMbSize  size in MB from which the document is reduced
     * @param maxImagePixelsSize maximum width and height, in pixels, of the images in the document
     */
    public byte[] reduceDocumentSize(final byte[] document, final DocumentType documentType,
                                     final int maxDocumentMbSize, final int maxImagePixelsSize) {
        return this.documentProcessorResolver
                .resolve(documentType)
                .reduceSize(document, Math.multiplyExact(MB_SIZE, maxDocumentMbSize), maxImagePixelsSize);
    }
}

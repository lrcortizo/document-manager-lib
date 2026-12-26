package com.lrcortizo.document.manager.toolkit.service.processor;

import com.lrcortizo.document.manager.toolkit.exception.DocumentManagerException;
import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DocumentProcessorResolver {

    private final Map<DocumentType, DocumentProcessorService> processorByType;

    public DocumentProcessorResolver(final List<DocumentProcessorService> processors) {
        this.processorByType = processors.stream()
                .collect(Collectors.toUnmodifiableMap(DocumentProcessorService::getDocumentType, Function.identity()));
    }

    public DocumentProcessorService resolve(final DocumentType documentType) {
        return Optional.ofNullable(this.processorByType.get(documentType))
                .orElseThrow(() -> new DocumentManagerException(
                        "Document processor for type %s not found".formatted(documentType)));
    }
}

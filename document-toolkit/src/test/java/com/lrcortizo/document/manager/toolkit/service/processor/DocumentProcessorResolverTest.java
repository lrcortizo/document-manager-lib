package com.lrcortizo.document.manager.toolkit.service.processor;

import com.lrcortizo.document.manager.toolkit.exception.DocumentManagerException;
import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;
import com.lrcortizo.document.manager.toolkit.service.processor.pdf.PdfProcessorService;
import com.lrcortizo.document.manager.toolkit.service.processor.pdf.PdfReductionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentProcessorResolverTest {

    @ParameterizedTest
    @EnumSource(DocumentType.class)
    void should_return_processor_for_every_documentType(final DocumentType documentType) {
        // Given
        final DocumentProcessorResolver resolver = new DocumentProcessorResolver(
                List.of(new PdfProcessorService(new PdfReductionService())));

        // When
        // Then
        assertEquals(documentType, resolver.resolve(documentType).getDocumentType());
    }

    @Test
    void given_type_without_processor_when_resolve_then_throwException() {
        // Given
        final DocumentProcessorResolver resolver = new DocumentProcessorResolver(List.of());

        // When
        // Then
        assertThrows(DocumentManagerException.class, () -> resolver.resolve(DocumentType.PDF));
    }
}

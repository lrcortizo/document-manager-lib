package com.lrcortizo.document.manager.toolkit.service;

import com.lrcortizo.document.manager.toolkit.model.catalog.DocumentType;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorResolver;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentManagerServiceTest {

    private static final int MB_SIZE = 1024 * 1024;
    private static final byte[] DOCUMENT = {1, 2, 3};
    private static final byte[] REDUCED_DOCUMENT = {1};

    @Mock
    private DocumentProcessorResolver documentProcessorResolver;

    @Mock
    private DocumentProcessorService documentProcessorService;

    @InjectMocks
    private DocumentManagerService documentManagerService;

    @BeforeEach
    void setUp() {
        when(this.documentProcessorResolver.resolve(DocumentType.PDF)).thenReturn(this.documentProcessorService);
    }

    @Test
    void given_document_when_reduceDocumentSize_then_use_default_limits() {
        // Given
        when(this.documentProcessorService.reduceSize(DOCUMENT, MB_SIZE, 1200)).thenReturn(REDUCED_DOCUMENT);

        // When
        final byte[] result = this.documentManagerService.reduceDocumentSize(DOCUMENT, DocumentType.PDF);

        // Then
        assertThat(result).isEqualTo(REDUCED_DOCUMENT);
    }

    @Test
    void given_custom_limits_when_reduceDocumentSize_then_use_them() {
        // Given
        when(this.documentProcessorService.reduceSize(DOCUMENT, 5 * MB_SIZE, 800)).thenReturn(REDUCED_DOCUMENT);

        // When
        final byte[] result = this.documentManagerService.reduceDocumentSize(DOCUMENT, DocumentType.PDF, 5, 800);

        // Then
        assertThat(result).isEqualTo(REDUCED_DOCUMENT);
    }
}

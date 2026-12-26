package com.lrcortizo.document.manager.toolkit.service.processor.pdf;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfProcessorServiceTest {

    private static final int MAX_DOCUMENT_SIZE = 10;
    private static final int MAX_IMAGE_SIZE = 1000;

    @Mock
    private PdfReductionService pdfReductionService;

    @InjectMocks
    private PdfProcessorService pdfProcessorService;

    @Test
    void given_smallPdf_when_reduceSize_then_return_same_pdf() {
        // Given
        final byte[] pdf = new byte[MAX_DOCUMENT_SIZE];

        // When
        final byte[] result = this.pdfProcessorService.reduceSize(pdf, MAX_DOCUMENT_SIZE, MAX_IMAGE_SIZE);

        // Then
        assertSame(pdf, result);
        verifyNoInteractions(this.pdfReductionService);
    }

    @Test
    void given_bigPdf_when_reduceSize_then_return_reduced_pdf() {
        // Given
        final byte[] pdf = new byte[MAX_DOCUMENT_SIZE + 1];
        final byte[] reducedPdf = new byte[1];
        when(this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE)).thenReturn(reducedPdf);

        // When
        final byte[] result = this.pdfProcessorService.reduceSize(pdf, MAX_DOCUMENT_SIZE, MAX_IMAGE_SIZE);

        // Then
        assertSame(reducedPdf, result);
    }
}

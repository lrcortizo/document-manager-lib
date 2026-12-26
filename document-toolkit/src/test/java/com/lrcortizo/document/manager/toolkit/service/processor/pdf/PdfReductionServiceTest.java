package com.lrcortizo.document.manager.toolkit.service.processor.pdf;

import com.lrcortizo.document.manager.toolkit.exception.DocumentManagerException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PdfReductionServiceTest {

    private static final int MAX_IMAGE_SIZE = 1000;
    private static final Path BIG_PDF = Path.of("src/test/resources/mocks/pdf/sample-big.pdf");

    private final PdfReductionService pdfReductionService = new PdfReductionService();

    @Test
    void given_bigPdf_when_reducePdf_then_return_smaller_pdf_with_same_text() throws IOException {
        // Given
        final byte[] pdf = Files.readAllBytes(BIG_PDF);

        // When
        final byte[] result = this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE);

        // Then
        assertThat(result).hasSizeLessThan(pdf.length);
        try (final PDDocument original = Loader.loadPDF(pdf); final PDDocument reduced = Loader.loadPDF(result)) {
            assertEquals(original.getNumberOfPages(), reduced.getNumberOfPages());
            assertEquals(new PDFTextStripper().getText(original), new PDFTextStripper().getText(reduced));
        }
    }

    @Test
    void given_big_image_when_reducePdf_then_scale_it_keeping_proportions() throws IOException {
        // Given
        final byte[] pdf = this.createPdf(this.createNoiseImage(1600, 800, BufferedImage.TYPE_INT_RGB));

        // When
        final byte[] result = this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE);

        // Then
        try (final PDDocument reduced = Loader.loadPDF(result)) {
            final PDImageXObject image = this.getImage(reduced);
            assertEquals(1000, image.getWidth());
            assertEquals(500, image.getHeight());
            assertNotNull(image.getImage());
        }
    }

    @Test
    void given_transparent_image_when_reducePdf_then_keep_transparency() throws IOException {
        // Given
        final BufferedImage transparentImage = this.createNoiseImage(1600, 800, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < transparentImage.getWidth() / 2; x++) {
            for (int y = 0; y < transparentImage.getHeight(); y++) {
                transparentImage.setRGB(x, y, 0);
            }
        }

        // When
        final byte[] result = this.pdfReductionService.reducePdf(this.createPdf(transparentImage), MAX_IMAGE_SIZE);

        // Then
        try (final PDDocument reduced = Loader.loadPDF(result)) {
            final PDImageXObject image = this.getImage(reduced);
            assertEquals(1000, image.getWidth());
            assertNotNull(image.getSoftMask());
            assertEquals(0, image.getImage().getRGB(100, 100) >>> 24);
            assertEquals(255, image.getImage().getRGB(900, 100) >>> 24);
        }
    }

    @Test
    void given_pdf_that_cant_be_reduced_when_reducePdf_then_return_same_pdf() throws IOException {
        // Given
        final byte[] pdf = this.pdfReductionService.reducePdf(Files.readAllBytes(BIG_PDF), MAX_IMAGE_SIZE);

        // When
        final byte[] result = this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE);

        // Then
        assertThat(result).hasSizeLessThanOrEqualTo(pdf.length);
    }

    @Test
    void given_uncompressed_content_when_reducePdf_then_compress_every_page() throws IOException {
        // Given
        final byte[] pdf;
        try (final PDDocument document = new PDDocument(); final ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            for (int page = 0; page < 3; page++) {
                final PDPage pdPage = new PDPage();
                document.addPage(pdPage);
                try (final PDPageContentStream content = new PDPageContentStream(document, pdPage,
                        PDPageContentStream.AppendMode.OVERWRITE, false)) {
                    for (int line = 0; line < 500; line++) {
                        content.moveTo(0, line);
                        content.lineTo(100, line);
                    }
                    content.stroke();
                }
            }
            document.save(output);
            pdf = output.toByteArray();
        }

        // When
        final byte[] result = this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE);

        // Then
        assertThat(result).hasSizeLessThan(pdf.length);
        try (final PDDocument reduced = Loader.loadPDF(result)) {
            assertThat(reduced.getPages())
                    .hasSize(3)
                    .allMatch(page -> page.getContentStreams().next().getCOSObject().containsKey(COSName.FILTER));
        }
    }

    @Test
    void given_invalid_pdf_when_reducePdf_then_throwException() {
        assertThrows(DocumentManagerException.class,
                () -> this.pdfReductionService.reducePdf(new byte[0], MAX_IMAGE_SIZE));
    }

    @Test
    void given_encrypted_pdf_when_reducePdf_then_throwException() throws IOException {
        // Given
        final byte[] pdf;
        try (final PDDocument document = new PDDocument(); final ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.protect(new StandardProtectionPolicy("owner", "", new AccessPermission()));
            document.save(output);
            pdf = output.toByteArray();
        }

        // When
        // Then
        assertThrows(DocumentManagerException.class, () -> this.pdfReductionService.reducePdf(pdf, MAX_IMAGE_SIZE));
    }

    @Test
    void given_invalid_image_size_when_reducePdf_then_throwException() {
        assertThrows(DocumentManagerException.class, () -> this.pdfReductionService.reducePdf(new byte[0], 0));
    }

    private byte[] createPdf(final BufferedImage image) throws IOException {
        try (final PDDocument document = new PDDocument(); final ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            final PDPage page = new PDPage();
            document.addPage(page);
            try (final PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.drawImage(LosslessFactory.createFromImage(document, image), 0, 0, 400, 200);
            }
            document.save(output);
            return output.toByteArray();
        }
    }

    private BufferedImage createNoiseImage(final int width, final int height, final int type) {
        final Random random = new Random(1);
        final BufferedImage image = new BufferedImage(width, height, type);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, 0xFF000000 | random.nextInt(0x1000000));
            }
        }
        return image;
    }

    private PDImageXObject getImage(final PDDocument document) throws IOException {
        final var resources = document.getPage(0).getResources();
        return (PDImageXObject) resources.getXObject(resources.getXObjectNames().iterator().next());
    }
}

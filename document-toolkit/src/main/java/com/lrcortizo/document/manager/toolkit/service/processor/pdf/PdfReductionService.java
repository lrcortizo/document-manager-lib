package com.lrcortizo.document.manager.toolkit.service.processor.pdf;

import com.lrcortizo.document.manager.toolkit.exception.DocumentManagerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDocument;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDStream;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Reduces the size of a PDF by scaling down its large images and compressing its uncompressed streams.
 * Form fields are flattened, so their values stay visible but can no longer be edited.
 */
@Slf4j
public class PdfReductionService {

    public byte[] reducePdf(final byte[] pdf, final int maxImageSize) {
        if (maxImageSize <= 0) {
            throw new DocumentManagerException("The maximum image size must be greater than 0");
        }
        try (final PDDocument document = Loader.loadPDF(pdf);
             final ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            if (document.isEncrypted()) {
                throw new DocumentManagerException("Encrypted PDF documents are not supported");
            }
            this.flattenForm(document);
            this.reduceStreams(document, maxImageSize);
            document.save(outputStream);

            return outputStream.size() < pdf.length ? outputStream.toByteArray() : pdf;
        } catch (final IOException exception) {
            throw new DocumentManagerException(exception);
        }
    }

    private void flattenForm(final PDDocument document) throws IOException {
        final PDAcroForm form = document.getDocumentCatalog().getAcroForm();
        if (form != null) {
            form.flatten();
        }
    }

    private void reduceStreams(final PDDocument document, final int maxImageSize) throws IOException {
        final List<COSStream> streams = this.findStreams(document.getDocument());
        final Set<COSBase> masks = this.findMasks(streams);

        for (final COSStream stream : streams) {
            if (this.isImage(stream)) {
                if (!masks.contains(stream) && !stream.getBoolean(COSName.IMAGE_MASK, false)) {
                    this.reduceImage(document, stream, maxImageSize);
                }
            } else if (!stream.containsKey(COSName.FILTER)) {
                this.compress(stream);
            }
        }
    }

    private List<COSStream> findStreams(final COSDocument document) {
        return List.copyOf(document.getXrefTable().keySet()).stream()
                .map(key -> document.getObjectFromPool(key).getObject())
                .filter(COSStream.class::isInstance)
                .map(COSStream.class::cast)
                .toList();
    }

    /**
     * Transparency masks are images too, but they are only valid as grayscale and belong to their parent image.
     */
    private Set<COSBase> findMasks(final List<COSStream> streams) {
        final Set<COSBase> masks = Collections.newSetFromMap(new IdentityHashMap<>());
        streams.stream()
                .filter(this::isImage)
                .flatMap(image -> Stream.of(COSName.SMASK, COSName.MASK).map(image::getDictionaryObject))
                .filter(COSStream.class::isInstance)
                .forEach(masks::add);
        return masks;
    }

    private boolean isImage(final COSStream stream) {
        return COSName.IMAGE.equals(stream.getCOSName(COSName.SUBTYPE));
    }

    private void compress(final COSStream stream) throws IOException {
        final byte[] content;
        try (final InputStream inputStream = stream.createInputStream()) {
            content = inputStream.readAllBytes();
        }
        try (final OutputStream outputStream = stream.createOutputStream(COSName.FLATE_DECODE)) {
            outputStream.write(content);
        }
    }

    private void reduceImage(final PDDocument document, final COSStream stream, final int maxImageSize) {
        final int largestSide = Math.max(stream.getInt(COSName.WIDTH), stream.getInt(COSName.HEIGHT));
        if (largestSide <= maxImageSize) {
            return;
        }
        try {
            final BufferedImage original = new PDImageXObject(new PDStream(stream), null).getImage();
            final BufferedImage scaled = this.scale(original, (double) maxImageSize / largestSide);
            final COSStream reduced = JPEGFactory.createFromImage(document, scaled).getCOSObject();
            if (this.getImageLength(reduced) < this.getImageLength(stream)) {
                this.replace(stream, reduced);
            }
        } catch (final IOException exception) {
            // An image that can't be decoded is kept as it is
            log.warn("Error processing image", exception);
        }
    }

    private BufferedImage scale(final BufferedImage image, final double factor) {
        final int width = Math.max(1, (int) (image.getWidth() * factor));
        final int height = Math.max(1, (int) (image.getHeight() * factor));
        final int type = image.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;

        final BufferedImage scaled = new BufferedImage(width, height, type);
        final Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(image, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return scaled;
    }

    private long getImageLength(final COSStream image) {
        final long maskLength = image.getDictionaryObject(COSName.SMASK) instanceof final COSStream mask
                ? mask.getLength()
                : 0;
        return image.getLength() + maskLength;
    }

    /**
     * Replaces the content in place, so every reference to the image in the document stays valid.
     */
    private void replace(final COSStream target, final COSStream source) throws IOException {
        final byte[] content;
        try (final InputStream inputStream = source.createRawInputStream()) {
            content = inputStream.readAllBytes();
        }
        target.clear();
        target.addAll(source);
        try (final OutputStream outputStream = target.createRawOutputStream()) {
            outputStream.write(content);
        }
    }
}

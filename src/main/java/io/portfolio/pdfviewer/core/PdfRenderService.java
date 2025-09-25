package io.portfolio.pdfviewer.core;

import org.apache.pdfbox.rendering.ImageType;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class PdfRenderService {

    private final PdfDocument pdf;
    /** Pure logic: render a page to a BufferedImage at a zoom scale. */
    public PdfRenderService(PdfDocument pdf) { this.pdf = pdf; }

    /** @param pageIndex zero‑based */
    public BufferedImage renderPage(int pageIndex, double zoom) throws IOException {
        if (!pdf.isOpen()) throw new IllegalStateException("Document not open");
        if (pageIndex < 0 || pageIndex >= pdf.getPageCount()) {
            throw new IndexOutOfBoundsException("Page index out of range");}

        // Base render is 72 DPI; scale with zoom (with sane limits)
        float dpi = (float) (72 * clamp(zoom, 0.25, 5.0));
        return pdf.getRenderer().renderImageWithDPI(pageIndex, dpi, ImageType.RGB);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}

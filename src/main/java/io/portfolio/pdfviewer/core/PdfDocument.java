package io.portfolio.pdfviewer.core;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;

public class PdfDocument implements Closeable {
    private PDDocument document;
    private PDFRenderer renderer;

    public void open(File file) throws IOException {
        close();
        document = Loader.loadPDF(file);
        renderer = new PDFRenderer(document);
    }

    public boolean isOpen() { return document != null; }

    public int getPageCount() {
        ensureOpen();
        return document.getNumberOfPages();
    }

    PDFRenderer getRenderer() { return renderer; }

    private void ensureOpen() {
        if (document == null) throw new IllegalStateException("No document open");
    }

    @Override
    public void close() throws IOException {
        if (document != null) {
            document.close();
            document = null;
            renderer = null;
        }
    }
}

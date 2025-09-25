package io.portfolio.pdfviewer.controller;

import io.portfolio.pdfviewer.core.PdfDocument;
import io.portfolio.pdfviewer.core.PdfRenderService;
import io.portfolio.pdfviewer.util.ImageUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.awt.image.BufferedImage;
import java.io.File;

public class ViewerController {

    @FXML private ImageView imageView;
    @FXML private Label pageInfo;
    @FXML private TextField pageInput;
    @FXML private Slider zoomSlider;

    @FXML private Button prevButton;
    @FXML private Button nextButton;

    private final PdfDocument pdf = new PdfDocument();
    private PdfRenderService renderService;
    private String currentFileName = null;
    private int currentPage = 0; // zero‑based

    @FXML
    private void initialize() {
        imageView.setPreserveRatio(true);
        zoomSlider.valueProperty().addListener((obs, o, n) -> renderCurrent());
        updatePageInfo();
        updateNavButtons();

        // also wire programmatically (robust even if FXML onAction is changed)
        if (prevButton != null) prevButton.setOnAction(e -> onPrev());
        if (nextButton != null) nextButton.setOnAction(e -> onNext());
    }

    // ===== Public actions (used by MainApp shortcuts) =====
    public void openFile() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = chooser.showOpenDialog(imageView.getScene().getWindow());
        if (file == null) return;

        try {
            pdf.open(file);
            renderService = new PdfRenderService(pdf);
            currentFileName = file.getName();
            currentPage = 0;
            updatePageInfo();
            updateNavButtons();
            renderCurrent();
        } catch (Exception ex) {
            showError("Failed to open PDF", ex);
        }
    }

    public void goPrev() { changePage(-1); }
    public void goNext() { changePage(1); }
    public void goFirst() { if (pdf.isOpen()) { currentPage = 0; renderCurrent(); updateNavButtons(); } }
    public void goLast()  { if (pdf.isOpen()) { currentPage = pdf.getPageCount() - 1; renderCurrent(); updateNavButtons(); } }

    public void focusPageInput() { pageInput.requestFocus(); pageInput.selectAll(); }
    public void jumpFromInput() { onJump(); }

    /** Release resources at app shutdown */
    public void shutdown() { try { pdf.close(); } catch (Exception ignore) {} }

    // ===== FXML event handlers =====
    @FXML private void onOpen() { openFile(); }
    @FXML private void onPrev() { goPrev(); }
    @FXML private void onNext() { goNext(); }

    @FXML
    private void onJump() {
        if (!pdf.isOpen()) return;
        try {
            int target = Integer.parseInt(pageInput.getText().trim()) - 1; // 1‑based input
            if (target >= 0 && target < pdf.getPageCount()) {
                currentPage = target;
                renderCurrent();
            } else {
                showInfo("Page out of range (1-" + pdf.getPageCount() + ")");
            }
        } catch (NumberFormatException e) {
            showInfo("Enter a valid page number");
        }
    }

    // ===== Internal helpers =====
    private void changePage(int delta) {
        if (!pdf.isOpen()) return;
        int total = pdf.getPageCount();
        int newIndex = Math.max(0, Math.min(total - 1, currentPage + delta));
        if (newIndex != currentPage) {
            currentPage = newIndex;
            renderCurrent();
            updateNavButtons();
        }
    }

    private void renderCurrent() {
        if (!pdf.isOpen()) return;
        double zoom = zoomSlider.getValue();
        try {
            BufferedImage img = renderService.renderPage(currentPage, zoom);
            imageView.setImage(ImageUtils.toFxImage(img));
            updatePageInfo();
            updateNavButtons();
            updateWindowTitle();
        } catch (Exception ex) {
            showError("Render failed", ex);
        }
    }

    private void updatePageInfo() {
        if (!pdf.isOpen()) {
            pageInfo.setText("/ 0");
            pageInput.setText("1");
            return;
        }
        int total = pdf.getPageCount();
        pageInfo.setText("/ " + total);
        pageInput.setText(String.valueOf(currentPage + 1));
    }

    private void updateNavButtons() {
        boolean hasDoc = pdf.isOpen();
        int total = hasDoc ? pdf.getPageCount() : 0;
        if (prevButton != null) prevButton.setDisable(!hasDoc || currentPage <= 0);
        if (nextButton != null) nextButton.setDisable(!hasDoc || currentPage >= total - 1);
    }

    private void updateWindowTitle() {
        if (imageView.getScene() == null) return;
        var win = imageView.getScene().getWindow();
        if (win instanceof javafx.stage.Stage && pdf.isOpen()) {
            ((javafx.stage.Stage) win).setTitle(
                    (currentFileName != null ? currentFileName : "")
            );
        }
    }

    private void showError(String msg, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg + "\n" + ex.getMessage(), ButtonType.OK);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
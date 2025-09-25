package io.portfolio.pdfviewer.util;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import java.awt.image.BufferedImage;

public class ImageUtils {
    public static Image toFxImage(BufferedImage img) {
        return SwingFXUtils.toFXImage(img, null);
    }
}

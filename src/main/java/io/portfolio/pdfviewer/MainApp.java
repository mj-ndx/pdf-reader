package io.portfolio.pdfviewer;


import io.portfolio.pdfviewer.controller.ViewerController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;


public class MainApp extends Application {


    // Keep console quiet from PDFBox/FontBox warnings without touching global handlers
    static {
        // Reset JUL handlers and keep only a SEVERE ConsoleHandler
        java.util.logging.LogManager.getLogManager().reset();
        java.util.logging.ConsoleHandler ch = new java.util.logging.ConsoleHandler();
        ch.setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger root = java.util.logging.Logger.getLogger("");
        root.setLevel(java.util.logging.Level.SEVERE);
        root.addHandler(ch);

        // Silence Apache loggers used by PDFBox/FontBox (including CFF)
        java.util.logging.Logger.getLogger("org.apache").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("org.apache.pdfbox").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("org.apache.fontbox").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("org.apache.fontbox.cff").setLevel(java.util.logging.Level.SEVERE);
    }


    private ViewerController controller;


    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/io/portfolio/pdfviewer/viewer.fxml"));
        Parent root = loader.load();
        controller = loader.getController();


        Scene scene = new Scene(root, 900, 700);


        final KeyCombination KC_OPEN = new KeyCodeCombination(KeyCode.O, KeyCombination.SHORTCUT_DOWN);
        final KeyCombination KC_FOCUS_PAGE = new KeyCodeCombination(KeyCode.L, KeyCombination.SHORTCUT_DOWN);


        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            Node focus = scene.getFocusOwner();
            boolean inText = focus instanceof TextInputControl; // let caret move inside text fields


            if (KC_OPEN.match(e)) { controller.openFile(); e.consume(); return; }
            if (KC_FOCUS_PAGE.match(e)) { controller.focusPageInput(); e.consume(); return; }

            if (!inText && e.getCode() == KeyCode.LEFT) { controller.goPrev(); e.consume(); return; }
            if (!inText && e.getCode() == KeyCode.RIGHT) { controller.goNext(); e.consume(); return; }
            if (!inText && e.getCode() == KeyCode.HOME) { controller.goFirst(); e.consume(); return; }
            if (!inText && e.getCode() == KeyCode.END) { controller.goLast(); e.consume(); return; }
        });


        stage.setTitle("PDF Reader");
        stage.setScene(scene);
        stage.show();
    }


    @Override
    public void stop() {
        if (controller != null) controller.shutdown();
    }


    public static void main(String[] args) { launch(args); }
}
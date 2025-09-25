# Java Desktop PDF Reader (JavaFX + PDFBox)

The sole purpose of this repo is to build a lightweight, cross‑platform PDF viewer using JavaFX and Apache PDFBox 3.0.2 — with a clean separation between UI and core logic.

Later I’ll add native installers via jpackage using the Beryx Runtime Plugin (MSI/EXE on Windows, DEB/RPM on Linux).

---

## Features

* Open local PDF files (File chooser)
* Render pages with PDFBox
* Navigation: Prev / Next / Jump to page
* Zoom slider
* Keyboard: Ctrl/Cmd+O (Open), Ctrl/Cmd+L (focus page), **←/→** (prev/next), **Home/End** (first/last)
* Window title shows the current filename & page

---

## Getting Started

### Prerequisites

* JDK 21
* Gradle Wrapper (included) or a local Gradle install

### Run (development)

```bash
./gradlew run
```

-> If IntelliJ shows a “JavaFX runtime not configured” warning, ignore it and run via Gradle → application → run.

### Build

```bash
./gradlew build
```

---

## Tech Stack

* Java **21**
* JavaFX (**controls**, **fxml**, **swing**)
* Apache **PDFBox 3.0.2**
* Gradle (Groovy DSL)
* IntelliJ IDEA

---

## Project Structure


src/main/java/io/portfolio/pdfviewer/
├─ MainApp.java
├─ controller/
│  └─ ViewerController.java
├─ core/
│  ├─ PdfDocument.java
│  └─ PdfRenderService.java
└─ util/
   └─ ImageUtils.java

src/main/resources/io/portfolio/pdfviewer/
└─ viewer.fxml


---

## Packaging 

I’ll add jpackage via the Beryx Runtime Plugin to create native installers:

* Windows: MSI/EXE
* Linux: DEB/RPM
* (macOS packaging is also possible)

---

## Troubleshooting

* `javafx.fxml` not found → Make sure the OpenJFX Gradle plugin is applied and reload Gradle; run via Gradle.
* Noisy PDFBox/FontBox warnings → In `MainApp`, set `org.apache.pdfbox` / `org.apache.fontbox` log levels to SEVERE (see docs/comments).


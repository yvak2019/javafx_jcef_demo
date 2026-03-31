package com.example.demo;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;

public class DocumentViewerController {
    private static final float PAGE_MARGIN = 50f;
    private static final float FONT_SIZE = 11f;
    private static final float LEADING = 16f;
    private static final PDType1Font TEXT_FONT = new PDType1Font(Standard14Fonts.FontName.COURIER);

    @FXML
    private TextField filePathField;

    @FXML
    private Label statusLabel;

    @FXML
    private Label pageLabel;

    @FXML
    private StackPane viewerContainer;

    @FXML
    private ImageView pdfImageView;

    private PDDocument currentDocument;
    private PDFRenderer pdfRenderer;
    private int currentPageIndex;

    @FXML
    private void initialize() {
        setStatus("Choose a PDF or TXT file");
    }

    @FXML
    private void onBrowseClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open PDF or TXT");
        FileChooser.ExtensionFilter supportedFilter = new FileChooser.ExtensionFilter("Supported files", "*.pdf", "*.txt");
        FileChooser.ExtensionFilter pdfFilter = new FileChooser.ExtensionFilter("PDF files", "*.pdf");
        FileChooser.ExtensionFilter txtFilter = new FileChooser.ExtensionFilter("Text files", "*.txt");
        FileChooser.ExtensionFilter allFilesFilter = new FileChooser.ExtensionFilter("All files", "*.*");
        chooser.getExtensionFilters().addAll(
                supportedFilter,
                pdfFilter,
                txtFilter,
                allFilesFilter
        );
        chooser.setSelectedExtensionFilter(supportedFilter);
        File file = chooser.showOpenDialog(viewerContainer.getScene().getWindow());
        if (file != null) {
            filePathField.setText(file.getAbsolutePath());
            loadSelectedFile();
        }
    }

    @FXML
    private void onOpenClick() {
        loadSelectedFile();
    }

    @FXML
    private void onPrevPageClick() {
        if (pdfRenderer != null && currentPageIndex > 0) {
            currentPageIndex--;
            renderCurrentPage();
        }
    }

    @FXML
    private void onNextPageClick() {
        if (currentDocument != null && currentPageIndex < currentDocument.getNumberOfPages() - 1) {
            currentPageIndex++;
            renderCurrentPage();
        }
    }

    @FXML
    private void onBackClick() throws IOException {
        closeCurrentDocument();
        HelloApplication.showHome();
    }

    private void loadSelectedFile() {
        File file = new File(filePathField.getText().trim());
        if (!file.isFile()) {
            setStatus("File not found");
            return;
        }

        String lowerName = file.getName().toLowerCase();
        try {
            if (lowerName.endsWith(".pdf")) {
                loadPdf(file);
            } else if (lowerName.endsWith(".txt")) {
                loadText(file);
            } else {
                setStatus("Only PDF and TXT files are supported");
            }
        } catch (IOException e) {
            setStatus("Failed to open file: " + e.getMessage());
        }
    }

    private void loadPdf(File file) throws IOException {
        closeCurrentDocument();
        currentDocument = Loader.loadPDF(file);
        prepareRenderedDocument();
        setStatus("Opened PDF. Copy is blocked by rendering pages as images. Print is not exposed.");
    }

    private void loadText(File file) throws IOException {
        closeCurrentDocument();
        currentDocument = createPdfFromText(file.toPath());
        prepareRenderedDocument();
        setStatus("Opened TXT after converting it to PDF pages. Copy is blocked by image rendering. Print is not exposed.");
    }

    private void renderCurrentPage() {
        try {
            pdfImageView.setImage(SwingFXUtils.toFXImage(pdfRenderer.renderImageWithDPI(currentPageIndex, 150), null));
            pageLabel.setText("Page " + (currentPageIndex + 1) + " / " + currentDocument.getNumberOfPages());
        } catch (IOException e) {
            setStatus("Failed to render PDF page: " + e.getMessage());
        }
    }

    private void closeCurrentDocument() {
        if (currentDocument != null) {
            try {
                currentDocument.close();
            } catch (IOException ignored) {
            }
        }
        currentDocument = null;
        pdfRenderer = null;
        currentPageIndex = 0;
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void prepareRenderedDocument() {
        pdfRenderer = new PDFRenderer(currentDocument);
        currentPageIndex = 0;
        renderCurrentPage();
    }

    private PDDocument createPdfFromText(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        PDDocument document = new PDDocument();
        PDPage page = null;
        PDPageContentStream contentStream = null;
        float y = 0;
        float usableWidth = PDRectangle.LETTER.getWidth() - (2 * PAGE_MARGIN);

        try {
            for (String line : lines.isEmpty() ? List.of("") : lines) {
                List<String> wrappedLines = wrapLine(line, usableWidth);
                for (String wrappedLine : wrappedLines) {
                    if (contentStream == null || y <= PAGE_MARGIN) {
                        if (contentStream != null) {
                            contentStream.endText();
                            contentStream.close();
                        }
                        page = new PDPage(PDRectangle.LETTER);
                        document.addPage(page);
                        contentStream = new PDPageContentStream(document, page);
                        contentStream.beginText();
                        contentStream.setFont(TEXT_FONT, FONT_SIZE);
                        contentStream.setLeading(LEADING);
                        contentStream.newLineAtOffset(PAGE_MARGIN, page.getMediaBox().getHeight() - PAGE_MARGIN);
                        y = page.getMediaBox().getHeight() - PAGE_MARGIN;
                    }
                    contentStream.showText(wrappedLine);
                    contentStream.newLine();
                    y -= LEADING;
                }
            }
            if (contentStream != null) {
                contentStream.endText();
                contentStream.close();
            }
            return document;
        } catch (IOException | RuntimeException e) {
            if (contentStream != null) {
                try {
                    contentStream.close();
                } catch (IOException ignored) {
                }
            }
            document.close();
            throw e;
        }
    }

    private List<String> wrapLine(String line, float usableWidth) throws IOException {
        if (line.isEmpty()) {
            return List.of("");
        }

        java.util.ArrayList<String> wrapped = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String word : line.split(" ", -1)) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            float candidateWidth = TEXT_FONT.getStringWidth(candidate) / 1000f * FONT_SIZE;
            if (candidateWidth <= usableWidth || current.isEmpty()) {
                current.setLength(0);
                current.append(candidate);
            } else {
                wrapped.add(current.toString());
                current.setLength(0);
                current.append(word);
            }
        }

        if (!current.isEmpty()) {
            wrapped.add(current.toString());
        }
        return wrapped;
    }
}

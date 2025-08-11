package PdfTranslation.service;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.TranslateOptions;
import com.google.cloud.translate.Translation;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class PdfTranslateService {

    private static final Logger LOGGER = Logger.getLogger(PdfTranslateService.class.getName());

    public File translatePdfToTelugu(MultipartFile englishPdf) throws IOException {
        File outputFile = new File("translated_telugu.pdf");

        try {
            // Step 1: Extract text
            String englishText;
            try (PDDocument document = PDDocument.load(englishPdf.getInputStream())) {
                PDFTextStripper stripper = new PDFTextStripper();
                englishText = stripper.getText(document);
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to read English PDF", e);
                throw new IOException("Failed to read English PDF: " + e.getMessage(), e);
            }

            // Step 2: Translate
            String teluguText;
            try {
                teluguText = translateToTelugu(englishText);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Translation to Telugu failed", e);
                throw new IOException("Translation to Telugu failed: " + e.getMessage(), e);
            }

            // Step 3: Create new PDF
            try (PDDocument teluguDoc = new PDDocument()) {
                PDPage page = new PDPage(PDRectangle.A4);
                teluguDoc.addPage(page);

                // Load font from resources/fonts folder
                try (InputStream fontStream = getClass().getResourceAsStream("/fonts/NotoSansTelugu-Regular.ttf")) {
                    if (fontStream == null) {
                        throw new IOException("Telugu font file not found in resources/fonts/");
                    }
                    PDType0Font teluguFont = PDType0Font.load(teluguDoc, fontStream);

                    try (PDPageContentStream contentStream = new PDPageContentStream(teluguDoc, page)) {
                        contentStream.beginText();
                        contentStream.setFont(teluguFont, 12);
                        contentStream.newLineAtOffset(50, 750);

                        float maxWidth = page.getMediaBox().getWidth() - 100;
                        List<String> lines = wrapText(teluguText, teluguFont, 12, maxWidth);

                        for (String line : lines) {
                            contentStream.showText(line);
                            contentStream.newLineAtOffset(0, -15);
                        }

                        contentStream.endText();
                    }
                }

                teluguDoc.save(outputFile);
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to create translated PDF", e);
                throw new IOException("Failed to create translated PDF: " + e.getMessage(), e);
            }

        } catch (IOException e) {
            // Rethrow so controller or global handler can handle it
            throw e;
        }

        return outputFile;
    }

    private String translateToTelugu(String englishText) {
        Translate translate = TranslateOptions.getDefaultInstance().getService();
        Translation translation = translate.translate(
                englishText,
                Translate.TranslateOption.sourceLanguage("en"),
                Translate.TranslateOption.targetLanguage("te")
        );
        return translation.getTranslatedText();
    }

    private List<String> wrapText(String text, PDType0Font font, float fontSize, float maxWidth) throws IOException {
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        java.util.List<String> lines = new java.util.ArrayList<>();

        for (String word : words) {
            String testLine = line + word + " ";
            float size = font.getStringWidth(testLine) / 1000 * fontSize;
            if (size > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder(word + " ");
            } else {
                line.append(word).append(" ");
            }
        }
        lines.add(line.toString());
        return lines;
    }
}
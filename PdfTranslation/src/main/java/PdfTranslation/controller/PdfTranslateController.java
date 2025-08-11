package PdfTranslation.controller;

import PdfTranslation.service.PdfTranslateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/pdf")
public class PdfTranslateController {

    @Autowired
    private PdfTranslateService pdfTranslateService;

    @PostMapping(value = "/translate", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Resource> translatePdf(@RequestParam("file") MultipartFile file) throws IOException {
        File translatedFile = pdfTranslateService.translatePdfToTelugu(file);
        Resource resource = new FileSystemResource(translatedFile);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=translated_telugu.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}
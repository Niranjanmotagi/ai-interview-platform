package com.aimock.interview.resume.service;

import com.aimock.interview.common.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

/** Extracts plain text from a PDF using Apache PDFBox. */
@Slf4j
@Component
public class ResumeTextExtractor {

    public String extract(byte[] pdfBytes) {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            String text = new PDFTextStripper().getText(document);
            return text == null ? "" : text.strip();
        } catch (Exception e) {
            log.warn("PDF text extraction failed: {}", e.getMessage());
            throw new BadRequestException(
                    "Could not read the PDF. Please upload a valid, text-based PDF (not a scanned image).");
        }
    }
}

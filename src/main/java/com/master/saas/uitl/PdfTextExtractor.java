package com.master.saas.uitl;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PdfTextExtractor {

    public static String extractTextFromBase64(String base64Pdf) {

        try {
            byte[] pdfBytes = Base64.getDecoder().decode(base64Pdf);

            PDDocument document = Loader.loadPDF(pdfBytes);

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            document.close();

            return text;

        } catch (Exception e) {
            throw new RuntimeException("PDF extraction failed", e);
        }
    }
    public static BigDecimal extractTotal(byte[] pdfBytes) {

        try {

            PDDocument document = Loader.loadPDF(pdfBytes);

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            document.close();

            Pattern pattern = Pattern.compile(
                    "(Total|Grand Total|Total Amount)\\s*:?\\s*\\$?([\\d,]+\\.?\\d*)",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                return new BigDecimal(matcher.group(2).replace(",", ""));
            }

            return BigDecimal.ZERO;

        } catch (Exception e) {
            throw new RuntimeException("Failed to extract invoice total", e);
        }
    }
}
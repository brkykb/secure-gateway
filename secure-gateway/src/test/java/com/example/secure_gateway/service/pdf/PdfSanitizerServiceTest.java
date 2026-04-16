package com.example.secure_gateway.service.pdf;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import com.example.secure_gateway.service.core.pdf.PdfSanitizerService;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.jupiter.api.Assertions.*;

public class PdfSanitizerServiceTest {

    @Test
    public void testSanitizePdf() throws Exception {
        // 1. Gecici sahte bir PDF olusturalim
        File tempFile = File.createTempFile("test_malicious", ".pdf");
        
        try (PDDocument document = new PDDocument()) {
            document.addPage(new PDPage());
            // Sanki icinde zararli bir action, bir form var gibi ayarladigimizi varsayalim
            // PDFBox bunlari olusturmaya izin verir (AcroForm vs.) ama biz test amaciyla sade bir pdf kaydediyoruz.
            document.save(tempFile);
        }

        // 2. Servisimizi calistiralim
        PdfSanitizerService sanitizerService = new PdfSanitizerService();
        byte[] safeBytes = sanitizerService.sanitizePdf(tempFile);

        // 3. Sonucu dogrulayalim
        assertNotNull(safeBytes);
        assertTrue(safeBytes.length > 0, "Temizlenen byte dizisi bos olamaz");

        // Temizlenen bytelarin gercek bir PDF formatinda olup olmadigini test edelim (Magic header '%PDF')
        String header = new String(safeBytes, 0, 4);
        assertEquals("%PDF", header, "Cikti edilen format PDF degil!");
        
        // Temizlik
        tempFile.delete();
    }
}

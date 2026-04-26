package com.example.secure_gateway;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionJavaScript;
import org.junit.jupiter.api.Test;

public class PdfFinalTestGenerator {

    @Test
    public void generate() {
        try {
            // 1. ZARARSIZ
            PDDocument doc1 = new PDDocument();
            doc1.addPage(new PDPage());
            doc1.save("zararsiz_egitim.pdf");
            doc1.close();

            // 2. AKTİF JS (YARA'nın yakalaması için)
            PDDocument doc2 = new PDDocument();
            doc2.addPage(new PDPage());
            
            // PDFBox ambalajı olmadan doğrudan sözlüğe ekleyelim (YARA görsün diye)
            PDActionJavaScript jsAction = new PDActionJavaScript("app.alert('TEST');");
            doc2.getDocumentCatalog().setOpenAction(jsAction);
            
            // Sıkıştırmayı kapatıyoruz ki YARA ham metni görebilsin
            doc2.save("aktif_js_test.pdf");
            doc2.close();
            
            System.out.println("DOSYALAR YUKLENDI.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

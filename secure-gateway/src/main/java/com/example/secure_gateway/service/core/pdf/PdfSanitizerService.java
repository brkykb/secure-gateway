package com.example.secure_gateway.service.core.pdf;

import org.apache.pdfbox.Loader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.File;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.cos.COSName;

@Service
public class PdfSanitizerService {

    public byte[] sanitizePdf(File targetFile) throws Exception {
        try (PDDocument document = Loader.loadPDF(targetFile)) {

            org.apache.pdfbox.pdmodel.PDDocumentCatalog catalog = document.getDocumentCatalog();

            if(catalog.getCOSObject().containsKey(org.apache.pdfbox.cos.COSName.NAMES)){
                catalog.getCOSObject().removeItem(COSName.NAMES);
            }

            if(catalog.getCOSObject().containsKey(COSName.AA)){
                catalog.getCOSObject().removeItem(COSName.AA);
            }

            catalog.setOpenAction(null);

            catalog.setAcroForm(null);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();

        }
    }

}

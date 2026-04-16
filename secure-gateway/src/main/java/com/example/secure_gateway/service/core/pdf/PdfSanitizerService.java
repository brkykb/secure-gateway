package com.example.secure_gateway.service.core.pdf;

import org.apache.pdfbox.Loader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.File;

@Service
public class PdfSanitizerService {

    public byte[] sanitizePdf(File targetFile) throws Exception{
        try(PDDocument document = Loader.loadPDF(targetFile)){

            document.getDocumentCatalog().setOpenAction(null);

            document.getDocumentCatalog().setAcroForm(null);


            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();

        }
    }

    
}

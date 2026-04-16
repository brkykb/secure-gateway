package com.example.secure_gateway.service.core.image;

import org.springframework.stereotype.Service;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Service
public class ImageSanitizerService {

    /**
     * Resmi piksellerine ayırıp tamamen yeni bir görsel olarak oluşturur.
     * Bu işlem, orijinal dosyadaki tüm zararlı metadataları (EXIF vb.) yok eder.
     */
    public byte[] sanitizeImage(File sourceFile, String format) throws IOException {

        // 1. Orijinal dosyayı RAM'e "pixel map" olarak oku
        BufferedImage original = ImageIO.read(sourceFile);

        if (original == null) {
            throw new IOException("Dosya geçerli bir resim olarak okunamadı.");
        }

        // 2. Yeni ve temiz bir buffer ayır (C'deki malloc gibi)
        // PNG ise şeffaflık (ARGB), değilse normal (RGB) seçiyoruz
        int type = format.equalsIgnoreCase("png") ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage cleanImage = new BufferedImage(original.getWidth(), original.getHeight(), type);

        // 3. Bir "ressam" (Graphics2D) yardımıyla pikselleri yeni buffer'a çiz
        Graphics2D graphics = cleanImage.createGraphics();
        graphics.drawImage(original, 0, 0, null);
        graphics.dispose(); // "Ressamı" serbest bırak (Memory cleanup)

        // 4. Sonucu byte dizisine çevir (Save as)
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(cleanImage, format, outputStream);

        return outputStream.toByteArray();
    }
}



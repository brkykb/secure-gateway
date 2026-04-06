rule PDF_Supheli_Oge_Tespit {
    meta:
        description = "PDF icindeki JavaScript ve otomatik calisan komutlari yakalar"
        author = "Berkay"
        severity = "High"

    strings:
        // PDF dosyalarında tehlikeli olabilecek anahtar kelimeler
        $js1 = "/JS"
        $js2 = "/JavaScript"
        $auto_exec = "/OpenAction" 
        $embedded = "/EmbeddedFile"
        
        // PDF dosyasının gerçek bir PDF olduğunu doğrulayan 'magic' başlık
        $pdf_header = { 25 50 44 46 } // Hex karşılığı: %PDF

    condition:
        // Dosyanın en başında %PDF ile başlaması şart (Gerçek PDF mi?)
        $pdf_header at 0 and
        
        // VE bu şüpheli kelimelerden herhangi biri dosyanın içinde var mı?
        (any of ($js*)) or $auto_exec or $embedded
}

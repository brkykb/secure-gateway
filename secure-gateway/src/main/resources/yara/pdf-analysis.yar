rule PDF_Supheli_Oge_Tespit {
    meta:
        description = "Sifir Tolerans: PDF icindeki her turlu aktif icerik, form ve makro engellenir"
    strings:
        $js = "/JS"
        $javascript = "/JavaScript"
        $auto_exec = "/OpenAction" 
        $embedded = "/EmbeddedFile"
        $acroform = "/AcroForm"      // Form dökümanı yüklenemesin
        $launch = "/Launch"          // Başka program çalıştıran kodlar
        $richmedia = "/RichMedia"    // Gömülü video/ses vb..
    condition:
        any of them
}

rule Image_Analysis{
    meta:
        description = "Image Analysis"
        author = "Antigravity Security Pipeline"
        version = "1.0"
    strings:
        $zip_header = { 50 4B 03 04 } // Resmin içine gömülü ZIP
        $rar_header = { 52 61 72 21 } // Resmin içine gömülü RAR
        $exe_header = "MZ"           // Resmin içine gömülü EXE
    condition:
        // Resmin başlangıcında değil, ilerleyen kısımlarında bu imzalar varsa yakala
        $zip_header at (filesize - 1000 .. filesize) or $exe_header in (100 .. filesize)
}
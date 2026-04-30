rule Image_Analysis{
    meta:
        description = "Image Analysis"
        author = "Antigravity Security Pipeline"
        version = "1.0"
    strings:
        $zip_header = { 50 4B 03 04 } // Resmin içine gömülü ZIP
        $rar_header = { 52 61 72 21 } // Resmin içine gömülü RAR
        $exe_header = "This program cannot be run in DOS mode" // Resmin içine gömülü EXE
    condition:
        // Resmin içinde bu imzalar varsa yakala
        $zip_header or $rar_header or $exe_header
}
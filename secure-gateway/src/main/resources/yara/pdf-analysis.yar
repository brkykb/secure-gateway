rule PDF_Advanced_Security_Analysis {
    meta:
        description = "Advanced PDF security analysis without non-ascii chars"
        author = "Antigravity"
        version = "2.0"

    strings:
        $js = "/JS" nocase
        $javascript = "/JavaScript" nocase
        $open_action = "/OpenAction" nocase
        $additional_actions = "/AA" nocase
        $launch = "/Launch" nocase
        $embedded = "/EmbeddedFile" nocase
        $template = "/XFA" nocase
        $uri = "/URI" nocase
        $submit = "/SubmitForm" nocase
        $hex_pattern = /\/JS\s*<[0-9a-fA-F\s]+>/
        $js_eval = "eval(" nocase
        $js_unescape = "unescape(" nocase
        $js_string_from_char_code = "String.fromCharCode" nocase
        $nop_sled = { 90 90 90 90 90 90 90 90 }
        $exe_header = "TVqQAAMAAAAEAAA"

    condition:
        (($js or $javascript) and ($open_action or $additional_actions)) or
        (($js or $javascript) and ($uri or $launch or $embedded)) or
        ($hex_pattern) or 
        (($js or $javascript) and ($js_eval or $js_unescape or $js_string_from_char_code)) or
        ($nop_sled or $exe_header) or
        (3 of ($template, $launch, $embedded, $uri, $submit, $additional_actions))
}

const dropZone = document.getElementById('drop-zone');
const fileInput = document.getElementById('file-input');
const browseBtn = document.getElementById('browse-btn');
const statusSection = document.getElementById('status-section');
const fileNameDisplay = document.getElementById('file-name-display');
const logoutBtn = document.getElementById('logout-btn');
const displayUsername = document.getElementById('display-username');
const displayRole = document.getElementById('display-role');

// Auth Check & Profile Setup
document.addEventListener('DOMContentLoaded', () => {
    const user = JSON.parse(localStorage.getItem('user'));
    const adminLink = document.getElementById('admin-link');

    if (user) {
        displayUsername.textContent = user.username;
        const isAdmin = user.roles.includes('ROLE_ADMIN');
        displayRole.textContent = isAdmin ? 'Sistem Yöneticisi' : 'Vatandaş';

        // Admin değilse menüden gizle
        if (!isAdmin && adminLink) {
            adminLink.style.display = 'none';
        }
    }
});

// Logout Logic
if (logoutBtn) {
    logoutBtn.addEventListener('click', () => {
        localStorage.clear();
        window.location.href = 'login.html';
    });
}

// Elements for pipeline
const stepTika = document.getElementById('step-tika');
const stepYara = document.getElementById('step-yara');
const stepSanitizer = document.getElementById('step-sanitizer');

const tikaDesc = document.getElementById('tika-desc');
const yaraDesc = document.getElementById('yara-desc');
const sanitizerDesc = document.getElementById('sanitizer-desc');

const finalResult = document.getElementById('final-result');
const overallStatus = document.getElementById('overall-status-text');

// Drag Events
['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
    dropZone.addEventListener(eventName, preventDefaults, false);
});

function preventDefaults(e) {
    e.preventDefault();
    e.stopPropagation();
}

['dragenter', 'dragover'].forEach(eventName => {
    dropZone.addEventListener(eventName, () => dropZone.classList.add('dragover'), false);
});

['dragleave', 'drop'].forEach(eventName => {
    dropZone.addEventListener(eventName, () => dropZone.classList.remove('dragover'), false);
});

// Handle dropped files
dropZone.addEventListener('drop', (e) => {
    let dt = e.dataTransfer;
    let files = dt.files;
    if(files.length > 0) handleFile(files[0]);
});

// Click to upload
browseBtn.addEventListener('click', () => fileInput.click());
fileInput.addEventListener('change', function() {
    if(this.files.length > 0) handleFile(this.files[0]);
});

function handleFile(file) {
    // UI Reset
    dropZone.classList.add('scanning');
    statusSection.classList.remove('hidden');
    finalResult.classList.add('hidden');
    fileNameDisplay.textContent = file.name;
    overallStatus.className = 'status-badge pending';
    overallStatus.textContent = 'Analiz Ediliyor...';

    resetSteps();

    // Gerçek API'ye dosyayı gönderiyoruz
    uploadToBackend(file);
}

function uploadToBackend(file) {
    const formData = new FormData();
    formData.append('file', file);

    // 1. Arayüzde Tika dönüyor (Backend isteği başladı)
    updateStepStatus(stepTika, 'scanning', tikaDesc, 'Dosya sunucuya iletiliyor...', '<i class="fa-solid fa-spinner fa-spin"></i>');

    const authHeader = localStorage.getItem('authHeader');

    fetch('/api/files/upload', {
        method: 'POST',
        headers: {
            'Authorization': authHeader
        },
        body: formData
    })
    .then(async response => {
        // Oturum süresi dolmuş veya yetkisizse
        if (response.status === 401) {
            localStorage.clear();
            window.location.href = 'login.html';
            return;
        }

        const resultText = await response.text();
        const resultNormalized = resultText.toUpperCase();
        console.log("Sunucu Cevabı:", resultText);
        
        // 2. Tika başarılı
        updateStepStatus(stepTika, 'success', tikaDesc, 'Yükleme başarılı, tarama devam ediyor', '<i class="fa-solid fa-check"></i>');
        
        // Sunucudan gelen cevaba göre YARA ve PDFBox sonuçlarını UI'a yansıt
        if (resultNormalized.includes("TEHLIKE") || resultNormalized.includes("ZARARLI")) {
            // YARA virüs buldu!
            updateStepStatus(stepYara, 'danger', yaraDesc, 'Zararlı yazılım engellendi!', '<i class="fa-solid fa-triangle-exclamation"></i>');
            updateStepStatus(stepSanitizer, '', sanitizerDesc, 'İşlem iptal edildi.', '');
            
            dropZone.classList.remove('scanning');
            overallStatus.className = 'status-badge danger';
            overallStatus.textContent = 'Engellendi';
            
            finalResult.className = 'final-result danger';
            finalResult.innerHTML = '<i class="fa-solid fa-ban"></i> ' + resultText;
        } else if (resultNormalized.includes("HATA") || resultNormalized.includes("ERROR")) {
            if (resultNormalized.includes("DEZENFEKSIYON")) {
                // PDFBox (3. Adım) patladı
                updateStepStatus(stepTika, 'success', tikaDesc, 'Geçerli', '<i class="fa-solid fa-check"></i>');
                updateStepStatus(stepYara, 'success', yaraDesc, 'Temiz', '<i class="fa-solid fa-check"></i>');
                updateStepStatus(stepSanitizer, 'danger', sanitizerDesc, 'Bozuk / Formata Aykırı Belge', '<i class="fa-solid fa-triangle-exclamation"></i>');
            } else {
                // Başka bir hata (Tika veya sunucu hatası vb)
                updateStepStatus(stepTika, 'danger', tikaDesc, 'Sistem Hatası', '<i class="fa-solid fa-xmark"></i>');
            }

            dropZone.classList.remove('scanning');
            overallStatus.className = 'status-badge danger';
            overallStatus.textContent = 'Engellendi';
            
            finalResult.className = 'final-result danger';
            finalResult.innerHTML = '<i class="fa-solid fa-circle-exclamation"></i> ' + resultText;
        } else if (resultText.trim() === "Ok" || resultNormalized.includes("TEMIZ") || resultNormalized.includes("TEMİZ") || resultNormalized.includes("GÜVENLİ")) {
            // Yara Temiz + PDFBox Temizledi
            updateStepStatus(stepYara, 'success', yaraDesc, 'Riskli patern bulunamadı', '<i class="fa-solid fa-check"></i>');
            updateStepStatus(stepSanitizer, 'success', sanitizerDesc, 'Aktif nesneler (varsa) temizlendi.', '<i class="fa-solid fa-check"></i>');
            
            dropZone.classList.remove('scanning');
            overallStatus.className = 'status-badge success';
            overallStatus.textContent = 'Güvenli (İzin Verildi)';
            
            finalResult.className = 'final-result success';
            finalResult.innerHTML = '<i class="fa-solid fa-shield-check"></i> Sistem onayladı: ' + resultText;
        } else {
            // Beklenmeyen cevap (Güvenli kabul etme, hata bas)
            dropZone.classList.remove('scanning');
            overallStatus.className = 'status-badge warning';
            overallStatus.textContent = 'Bilinmeyen Durum';
            finalResult.className = 'final-result';
            finalResult.style.color = 'var(--warning)';
            finalResult.innerHTML = '<i class="fa-solid fa-circle-question"></i> Cevap anlaşılamadı: ' + resultText;
        }
    })
    .catch(error => {
        dropZone.classList.remove('scanning');
        overallStatus.className = 'status-badge danger';
        overallStatus.textContent = 'Bağlantı Hatası';
        finalResult.className = 'final-result danger';
        finalResult.innerHTML = 'Sunucuyla iletişim kurulamadı. Backend çalışıyor mu?';
    });
}

function resetSteps() {
    [stepTika, stepYara, stepSanitizer].forEach(el => {
        el.className = 'pipeline-step';
        el.querySelector('.step-icon').innerHTML = el.id.includes('tika') ? '<i class="fa-solid fa-magnifying-glass"></i>' : 
                                                    (el.id.includes('yara') ? '<i class="fa-solid fa-bug"></i>' : '<i class="fa-solid fa-wand-magic-sparkles"></i>');
    });
    tikaDesc.textContent = 'Bekleniyor...';
    yaraDesc.textContent = 'Bekleniyor...';
    sanitizerDesc.textContent = 'Bekleniyor...';
}

function updateStepStatus(stepEl, statusClass, descEl, descText, iconHtml) {
    stepEl.className = 'pipeline-step active ' + statusClass;
    descEl.textContent = descText;
    if(iconHtml) stepEl.querySelector('.step-icon').innerHTML = iconHtml;
}

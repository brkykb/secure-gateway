document.addEventListener('DOMContentLoaded', () => {
    const user = JSON.parse(localStorage.getItem('user'));
    const authHeader = localStorage.getItem('authHeader');
    const adminLink = document.getElementById('admin-link');

    // Admin yetkisi kontrolü
    if (user && user.roles) {
        const isAdmin = user.roles.includes('ROLE_ADMIN');
        if (!isAdmin && adminLink) {
            adminLink.style.display = 'none';
        }
    }

    fetchFiles();

    async function fetchFiles() {
        const tableBody = document.getElementById('files-table-body');
        try {
            const response = await fetch('/api/files/my-files', {
                headers: {
                    'Authorization': authHeader
                }
            });

            if (response.ok) {
                const files = await response.json();
                renderFiles(files);
            } else {
                tableBody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--danger);">Veriler yüklenemedi.</td></tr>';
            }
        } catch (error) {
            console.error('Dosyalar yüklenirken hata oluştu:', error);
            tableBody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--danger);">Bir hata oluştu.</td></tr>';
        }
    }

    function renderFiles(files) {
        const tableBody = document.getElementById('files-table-body');
        if (files.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="4" style="text-align: center; padding: 2rem;">Henüz dosya yüklemediniz.</td></tr>';
            return;
        }

        tableBody.innerHTML = files.map(file => `
            <tr>
                <td>
                    <div class="file-name-cell">
                        <i class="${getFileIcon(file.originalName)}"></i>
                        <span>${file.originalName}</span>
                    </div>
                </td>
                <td>${new Date(file.uploadTime).toLocaleString('tr-TR')}</td>
                <td>
                    <span class="status-badge ${file.status.toLowerCase()}">
                        ${getStatusText(file.status)}
                    </span>
                <td>
                    <div class="action-buttons">
                        <!-- Eğer dosya durumu CLEAN ise butonu göster, değilse boş bırak -->
                        ${file.status === 'CLEAN' ? `
                            <button class="btn-action" onclick="downloadFile(${file.id})" title="İndir">
                                <i class="fa-solid fa-download"></i>
                            </button>
                        ` : `
                            <span title="Zararlı dosya indirilemez" style="color: var(--danger); cursor: not-allowed; padding: 5px;">
                                <i class="fa-solid fa-circle-xmark"></i>
                            </div>
                        `}       
                        
                        <button class="btn-action btn-delete" onclick="deleteFile(${file.id})" title="Sil">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </td>

            </tr>
        `).join('');
    }

    function getFileIcon(filename) {
        if (filename.endsWith('.pdf')) return 'fa-solid fa-file-pdf';
        if (filename.endsWith('.jpg') || filename.endsWith('.jpeg') || filename.endsWith('.png')) return 'fa-solid fa-file-image';
        return 'fa-solid fa-file';
    }

    function getStatusText(status) {
        switch (status) {
            case 'CLEAN': return 'Güvenli';
            case 'QUARANTINED': return 'Karantinada';
            case 'PROCESSING': return 'İşleniyor';
            default: return status;
        }
    }
});

// Global functions for buttons
window.downloadFile = function (id) {
    // Basic Auth ile çalıştığımız için doğrudan URL'ye yönlendirme yeterli
    window.location.href = `/api/files/download/${id}`;
};

window.deleteFile = async function (id) {
    if (!confirm('Bu dosyayı silmek istediğinize emin misiniz?')) return;

    const authHeader = localStorage.getItem('authHeader');
    try {
        const response = await fetch(`/api/files/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': authHeader
            }
        });

        if (response.ok) {
            alert('Dosya başarıyla silindi.');
            location.reload();
        } else {
            const error = await response.text();
            alert('Hata: ' + error);
        }
    } catch (error) {
        console.error('Silme hatası:', error);
        alert('Dosya silinirken bir hata oluştu.');
    }
};

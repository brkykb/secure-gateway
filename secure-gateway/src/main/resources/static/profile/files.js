document.addEventListener('DOMContentLoaded', () => {
    const authHeader = localStorage.getItem('authHeader');
    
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
                </td>
                <td>
                    <button class="btn-action" onclick="alert('Dosya indirme henüz aktif değil.')">
                        <i class="fa-solid fa-download"></i>
                    </button>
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
        switch(status) {
            case 'CLEAN': return 'Güvenli';
            case 'QUARANTINED': return 'Karantinada';
            case 'PROCESSING': return 'İşleniyor';
            default: return status;
        }
    }
});

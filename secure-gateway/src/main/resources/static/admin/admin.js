document.addEventListener('DOMContentLoaded', () => {
    const authHeader = localStorage.getItem('authHeader');

    if (!authHeader) {
        window.location.href = '../login.html';
        return;
    }

    fetch('/api/admin/files', {
        method: 'GET',
        headers: { 'Authorization': authHeader }
    })
    .then(response => {
        if (response.status === 401 || response.status === 403) {
            alert("Admin yetkisi gerekiyor!");
            window.location.href = '../index.html';
            throw new Error("Yetkisiz");
        }
        return response.json();
    })
    .then(files => {
        const tableBody = document.getElementById('file-table-body');
        files.forEach(file => {
            const tr = document.createElement('tr');
            const statusClass = file.status === 'CLEAN' ? 'status-pill status-clean' : 'status-pill status-quarantined';
            const statusText = file.status === 'CLEAN' ? 'TEMİZ' : 'KARANTİNA';

            tr.innerHTML = `
                <td>#${file.id}</td>
                <td><i class="fa-solid fa-file-shield" style="margin-right:8px; opacity:0.6"></i>${file.originalName}</td>
                <td>${file.uploaderEmail}</td>
                <td style="color:var(--text-secondary)">${new Date(file.uploadTime).toLocaleString('tr-TR')}</td>
                <td><span class="${statusClass}">${statusText}</span></td>
            `;
            tableBody.appendChild(tr);
        });
    })
    .catch(err => console.error(err));
});

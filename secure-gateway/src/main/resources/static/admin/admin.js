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
        updateDashboard(files);
        renderTable(files);
    })
    .catch(err => console.error(err));
});

function updateDashboard(files) {
    const total = files.length;
    const blocked = files.filter(f => f.status === 'QUARANTINED').length;
    const clean = total - blocked;
    const health = total > 0 ? Math.round((clean / total) * 100) : 100;

    // Update Metrics
    document.getElementById('stat-total').innerText = total;
    document.getElementById('stat-blocked').innerText = blocked;
    document.getElementById('stat-health').innerText = health + '%';

    // Chart 1: Status Distribution
    const statusCtx = document.getElementById('statusChart').getContext('2d');
    new Chart(statusCtx, {
        type: 'doughnut',
        data: {
            labels: ['Temiz', 'Karantina'],
            datasets: [{
                data: [clean, blocked],
                backgroundColor: ['#10B981', '#EF4444'],
                borderWidth: 0,
                hoverOffset: 10
            }]
        },
        options: {
            plugins: { legend: { position: 'bottom', labels: { color: '#94A3B8' } } },
            cutout: '70%'
        }
    });

    // Chart 2: File Type Distribution
    const types = {};
    files.forEach(f => {
        const ext = f.originalName.split('.').pop().toUpperCase();
        types[ext] = (types[ext] || 0) + 1;
    });

    const typeCtx = document.getElementById('typeChart').getContext('2d');
    new Chart(typeCtx, {
        type: 'bar',
        data: {
            labels: Object.keys(types),
            datasets: [{
                label: 'Dosya Sayısı',
                data: Object.values(types),
                backgroundColor: '#D4AF37',
                borderRadius: 5
            }]
        },
        options: {
            scales: {
                y: { beginAtZero: true, grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#94A3B8' } },
                x: { grid: { display: false }, ticks: { color: '#94A3B8' } }
            },
            plugins: { legend: { display: false } }
        }
    });
}

function renderTable(files) {
    const tableBody = document.getElementById('file-table-body');
    tableBody.innerHTML = '';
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
}

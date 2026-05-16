document.addEventListener('DOMContentLoaded', () => {
    const user = JSON.parse(localStorage.getItem('user'));
    const authHeader = localStorage.getItem('authHeader');
    const adminLink = document.getElementById('admin-link');
    
    if (user) {
        // Admin yetkisi kontrolü
        const isAdmin = user.roles && user.roles.includes('ROLE_ADMIN');
        if (!isAdmin && adminLink) {
            adminLink.style.display = 'none';
        }

        document.getElementById('profile-username').textContent = user.username;
        document.getElementById('profile-email').textContent = user.email || 'E-posta belirtilmemiş';
        document.getElementById('profile-role').textContent = user.roles ? user.roles.join(', ') : 'Kullanıcı';
        
        fetchStats();
    } else {
        window.location.href = '../login.html';
    }

    async function fetchStats() {
        try {
            const response = await fetch('/api/files/stats', {
                headers: {
                    'Authorization': authHeader
                }
            });
            
            if (response.ok) {
                const stats = await response.json();
                document.getElementById('stat-total-files').textContent = stats.total || 0;
                document.getElementById('stat-safe-files').textContent = stats.safe || 0;
            }
        } catch (error) {
            console.error('İstatistikler yüklenirken hata oluştu:', error);
        }
    }
});

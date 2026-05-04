// Profil sayfası mantık kodları buraya yazılacak.
document.addEventListener('DOMContentLoaded', () => {
    const user = JSON.parse(localStorage.getItem('user'));
    
    if (user) {
        // Tasarımdaki ID'lere göre verileri doldurabilirsin:
        // document.getElementById('profile-username').textContent = user.username;
        // ...
    }
});

// TKGM Secure Gateway - Auth Logic
document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');
    const errorMessage = document.getElementById('error-message');

    // Register Logic
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value;
            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;

            try {
                const response = await fetch('/api/auth/register', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, email, password })
                });

                if (response.ok) {
                    showToast('Kayıt başarılı! Giriş sayfasına yönlendiriliyorsunuz...');
                    setTimeout(() => window.location.href = 'login.html', 2000);
                } else {
                    const text = await response.text();
                    showError(text || 'Kayıt sırasında bir hata oluştu.');
                }
            } catch (err) {
                showError('Sunucu bağlantı hatası.');
            }
        });
    }

    // Login Logic
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;

            // Basic Auth Header hazırlama
            const authHeader = 'Basic ' + btoa(username + ':' + password);

            try {
                // Girişi doğrulamak için 'me' endpoint'ini çağırıyoruz
                const response = await fetch('/api/auth/me', {
                    method: 'GET',
                    headers: { 'Authorization': authHeader }
                });

                if (response.ok) {
                    const userData = await response.json();
                    // Başarılıysa kimlik bilgilerini ve kullanıcı verisini sakla
                    localStorage.setItem('authHeader', authHeader);
                    localStorage.setItem('user', JSON.stringify(userData));
                    
                    showToast('Giriş başarılı! Yönlendiriliyorsunuz...');
                    setTimeout(() => window.location.href = 'index.html', 1500);
                } else {
                    showError('Kullanıcı adı veya şifre hatalı!');
                }
            } catch (err) {
                showError('Giriş sırasında bir hata oluştu.');
            }
        });
    }
});

function showError(msg) {
    const errorDiv = document.getElementById('error-message');
    if (errorDiv) {
        errorDiv.textContent = msg;
        errorDiv.style.display = 'block';
    }
}

function showToast(msg) {
    const toast = document.getElementById('toast');
    if (toast) {
        toast.textContent = msg;
        toast.classList.add('show');
        setTimeout(() => toast.classList.remove('show'), 3000);
    }
}

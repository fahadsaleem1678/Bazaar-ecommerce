document.addEventListener('DOMContentLoaded', () => {
    // Login
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('login-username').value;
            const password = document.getElementById('login-password').value;

            try {
                const data = await apiRequest('/auth/login', 'POST', { username, password });
                saveUser(data);
                showToast('Login successful!');
                
                setTimeout(() => {
                    if (data.role === 'SELLER') window.location.href = 'dashboard.html';
                    else if (data.role === 'ADMIN') window.location.href = 'admin.html';
                    else window.location.href = 'index.html';
                }, 1000);
            } catch (e) {}
        });
    }

    // Register
    const regForm = document.getElementById('register-form');
    if (regForm) {
        regForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                fullName: document.getElementById('reg-fullname').value,
                username: document.getElementById('reg-username').value,
                email: document.getElementById('reg-email').value,
                password: document.getElementById('reg-password').value,
                role: document.getElementById('reg-role').value
            };

            try {
                const data = await apiRequest('/auth/register', 'POST', payload);
                saveUser(data); // Auto-login
                showToast('Registration successful! Welcome.');
                setTimeout(() => window.location.href = 'index.html', 1000);
            } catch (e) {}
        });
    }
});

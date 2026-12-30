document.addEventListener('DOMContentLoaded', () => {
    // Check if already logged in
    checkIfLoggedIn();
    
    // Tab switching
    setupTabs();
    
    // Form submissions
    setupLoginForm();
    setupRegisterForm();
});

async function checkIfLoggedIn() {
    try {
        const user = await api('/auth/me');
        if (user && user.roles) {
            redirectByRole(user.roles);
        }
    } catch(e) { /* Not logged in, stay on page */ }
}

function redirectByRole(roles) {
    if (roles.includes('ROLE_ADMIN')) {
        window.location.href = '/admin-dashboard.html';
    } else {
        window.location.href = '/user-dashboard.html';
    }
}

function setupTabs() {
    const tabs = document.querySelectorAll('.auth-tab');
    const forms = document.querySelectorAll('.auth-form');
    
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            tabs.forEach(t => t.classList.remove('active'));
            forms.forEach(f => f.classList.remove('active'));
            tab.classList.add('active');
            document.getElementById(tab.dataset.form).classList.add('active');
        });
    });
}

function setupLoginForm() {
    document.getElementById('login-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = e.target.querySelector('button[type="submit"]');
        btn.disabled = true;
        btn.textContent = 'Signing in...';
        
        try {
            const data = await api('/auth/login', {
                method: 'POST',
                body: {
                    username: document.getElementById('login-username').value,
                    password: document.getElementById('login-password').value
                }
            });
            if (data && data.roles) {
                showToast('Login successful!', 'success');
                setTimeout(() => redirectByRole(data.roles), 500);
            } else {
                throw new Error('Authentication failed');
            }
        } catch(err) {
            showToast(err.data?.error || err.data?.message || 'Invalid credentials', 'error');
            btn.disabled = false;
            btn.textContent = 'Sign In';
        }
    });
}

function setupRegisterForm() {
    document.getElementById('register-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = e.target.querySelector('button[type="submit"]');
        btn.disabled = true;
        btn.textContent = 'Creating account...';
        
        try {
            await api('/auth/register', {
                method: 'POST',
                body: {
                    fullName: document.getElementById('reg-fullname').value,
                    username: document.getElementById('reg-username').value,
                    email: document.getElementById('reg-email').value,
                    password: document.getElementById('reg-password').value,
                    phone: document.getElementById('reg-phone').value,
                    department: document.getElementById('reg-department').value
                }
            });
            showToast('Account created! Please sign in.', 'success');
            // Switch to login tab
            document.querySelector('[data-form="login-form"]').click();
            e.target.reset();
        } catch(err) {
            showToast(err.data?.error || err.data?.message || 'Registration failed', 'error');
        }
        btn.disabled = false;
        btn.textContent = 'Create Account';
    });
}

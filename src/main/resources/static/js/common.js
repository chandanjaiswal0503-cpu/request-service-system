// API base URL
const API_BASE = '/api';

// API helper - wraps fetch with defaults
async function api(endpoint, options = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json' },
        ...options
    };
    // If body is an object, stringify it
    if (config.body && typeof config.body === 'object') {
        config.body = JSON.stringify(config.body);
    }
    const response = await fetch(`${API_BASE}${endpoint}`, config);
    
    // Handle 401 - redirect to login
    if (response.status === 401) {
        if (!window.location.pathname.endsWith('/index.html') && window.location.pathname !== '/') {
            window.location.href = '/index.html';
        }
        return null;
    }
    
    // Try to parse JSON
    const text = await response.text();
    let data = null;
    try { data = JSON.parse(text); } catch(e) { data = text; }
    
    if (!response.ok) {
        throw { status: response.status, data: data };
    }
    return data;
}

// Check auth status - call on page load for protected pages
async function checkAuth(requiredRole) {
    try {
        const user = await api('/auth/me');
        if (!user) {
            window.location.href = '/index.html';
            return null;
        }
        if (requiredRole && !user.roles.includes(requiredRole)) {
            window.location.href = '/index.html';
            return null;
        }
        return user;
    } catch(e) {
        window.location.href = '/index.html';
        return null;
    }
}

// Toast notifications
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        // Add toast container styles dynamically if not in css
        container.style.position = 'fixed';
        container.style.top = '20px';
        container.style.right = '20px';
        container.style.zIndex = '9999';
        container.style.display = 'flex';
        container.style.flexDirection = 'column';
        container.style.gap = '10px';
        document.body.appendChild(container);
    }
    
    const toast = document.createElement('div');
    toast.className = `toast toast-${type} glass-panel`;
    toast.style.padding = '1rem 1.5rem';
    toast.style.borderRadius = '8px';
    toast.style.minWidth = '250px';
    toast.style.display = 'flex';
    toast.style.alignItems = 'center';
    toast.style.gap = '10px';
    toast.style.boxShadow = 'var(--shadow-premium)';
    toast.style.animation = 'slideInRight 0.3s ease forwards';
    
    const colors = {
        success: { bg: 'rgba(16, 185, 129, 0.2)', border: '1px solid #10b981', color: '#10b981', icon: '✓' },
        error: { bg: 'rgba(244, 63, 94, 0.2)', border: '1px solid #f43f5e', color: '#f43f5e', icon: '✕' },
        info: { bg: 'rgba(99, 102, 241, 0.2)', border: '1px solid #6366f1', color: '#6366f1', icon: 'ℹ' }
    };
    
    const style = colors[type] || colors.info;
    toast.style.backgroundColor = style.bg;
    toast.style.border = style.border;
    toast.style.color = '#fff';
    
    toast.innerHTML = `
        <span style="color: ${style.color}; font-weight: bold; font-size: 1.2rem;">${style.icon}</span>
        <span class="toast-message">${message}</span>
    `;
    
    container.appendChild(toast);
    
    setTimeout(() => {
        toast.style.animation = 'fadeOut 0.5s ease forwards';
        setTimeout(() => toast.remove(), 500);
    }, 3500);
}

// Modal helper
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        modal.style.display = 'flex';
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        modal.style.display = 'none';
    }
}

// Close modal when clicking overlay
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal-overlay')) {
        e.target.classList.remove('active');
        e.target.style.display = 'none';
    }
});

// Format date nicely
function formatDate(dateStr) {
    if (!dateStr) return '—';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', {
        year: 'numeric', month: 'short', day: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

// Get status badge HTML
function statusBadge(status) {
    const map = {
        'PENDING': 'pending',
        'IN_PROGRESS': 'progress',
        'RESOLVED': 'resolved'
    };
    const label = status.replace('_', ' ');
    return `<span class="badge badge-${map[status] || 'pending'}">${label}</span>`;
}

// Get priority badge HTML
function priorityBadge(priority) {
    const p = priority.toUpperCase();
    const map = {
        'LOW': 'priority-low',
        'MEDIUM': 'priority-medium',
        'HIGH': 'priority-high',
        'CRITICAL': 'priority-critical'
    };
    return `<span class="${map[p] || 'priority-medium'}">${p}</span>`;
}

// Logout function
async function logout() {
    try {
        await api('/auth/logout', { method: 'POST' });
    } catch(e) {}
    window.location.href = '/index.html';
}

// Escape HTML to prevent XSS
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

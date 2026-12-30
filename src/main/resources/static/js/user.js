let currentUser = null;
let userRequests = [];

document.addEventListener('DOMContentLoaded', async () => {
    // 1. Authenticate user
    currentUser = await checkAuth('ROLE_USER');
    if (!currentUser) return;
    
    // 2. Setup user info in sidebar
    setupUserProfileHeader();
    
    // 3. Load user requests
    await loadRequests();
    
    // 4. Setup navigation
    setupSectionNavigation();
    
    // 5. Setup event listeners
    setupForms();
});

function setupUserProfileHeader() {
    const avatar = document.getElementById('user-avatar');
    const nameDisplay = document.getElementById('user-display-name');
    
    if (avatar && nameDisplay && currentUser) {
        nameDisplay.textContent = currentUser.fullName;
        
        // Get initials
        const parts = currentUser.fullName.split(' ');
        const initials = parts.map(p => p[0]).join('').substring(0, 2).toUpperCase();
        avatar.textContent = initials;
    }
}

async function loadRequests() {
    const tableBody = document.querySelector('#requests-table tbody');
    if (!tableBody) return;
    
    try {
        userRequests = await api('/user/requests');
        if (!userRequests || userRequests.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="7" style="text-align: center; color: var(--text-muted); padding: 3rem 1rem;">
                        <div style="font-size: 2.5rem; margin-bottom: 1rem;">📋</div>
                        <div style="font-weight: 600; font-size: 1.1rem; color: #fff;">No Service Requests Found</div>
                        <div style="font-size: 0.9rem; margin-top: 0.25rem;">You haven't submitted any support requests yet.</div>
                    </td>
                </tr>
            `;
            updateStats();
            return;
        }
        
        tableBody.innerHTML = '';
        userRequests.forEach(req => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td style="font-weight: 500;">${escapeHtml(req.title)}</td>
                <td>${escapeHtml(req.category)}</td>
                <td>${priorityBadge(req.priority)}</td>
                <td>${statusBadge(req.status)}</td>
                <td>${formatDate(req.createdDate)}</td>
                <td>${req.assignedTo ? escapeHtml(req.assignedTo) : '<span style="color: var(--text-muted); font-style: italic;">Unassigned</span>'}</td>
                <td>
                    <button class="btn btn-secondary btn-sm btn-view-details" data-id="${req.id}">View Details</button>
                </td>
            `;
            tableBody.appendChild(tr);
        });
        
        // Setup detail triggers
        document.querySelectorAll('.btn-view-details').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const reqId = e.target.dataset.id;
                showRequestDetails(reqId);
            });
        });
        
        updateStats();
    } catch(err) {
        showToast('Failed to load service requests', 'error');
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" style="text-align: center; color: var(--accent); padding: 2rem;">Error loading requests.</td>
            </tr>
        `;
    }
}

function updateStats() {
    const statTotal = document.getElementById('stat-total');
    const statPending = document.getElementById('stat-pending');
    const statProgress = document.getElementById('stat-progress');
    const statResolved = document.getElementById('stat-resolved');
    
    if (!statTotal) return;
    
    const total = userRequests.length;
    const pending = userRequests.filter(r => r.status === 'PENDING').length;
    const progress = userRequests.filter(r => r.status === 'IN_PROGRESS').length;
    const resolved = userRequests.filter(r => r.status === 'RESOLVED').length;
    
    statTotal.textContent = total;
    statPending.textContent = pending;
    statProgress.textContent = progress;
    statResolved.textContent = resolved;
}

function showRequestDetails(id) {
    const req = userRequests.find(r => r.id === id);
    if (!req) return;
    
    document.getElementById('detail-title').textContent = req.title;
    document.getElementById('detail-category').textContent = req.category;
    document.getElementById('detail-priority').innerHTML = priorityBadge(req.priority);
    document.getElementById('detail-status').innerHTML = statusBadge(req.status);
    document.getElementById('detail-date').textContent = formatDate(req.createdDate);
    document.getElementById('detail-desc').textContent = req.description;
    document.getElementById('detail-assignee').textContent = req.assignedTo ? req.assignedTo : 'Unassigned';
    document.getElementById('detail-updated').textContent = formatDate(req.updatedDate);
    
    const adminNoteContainer = document.getElementById('detail-admin-note-container');
    const adminNote = document.getElementById('detail-admin-note');
    
    if (req.adminNote && req.adminNote.trim() !== '') {
        adminNote.textContent = req.adminNote;
        adminNoteContainer.style.display = 'flex';
    } else {
        adminNoteContainer.style.display = 'none';
    }
    
    openModal('details-modal');
}

function setupSectionNavigation() {
    const links = document.querySelectorAll('.nav-item-link[data-section]');
    const sections = document.querySelectorAll('.dashboard-section');
    
    links.forEach(link => {
        link.addEventListener('click', () => {
            links.forEach(l => l.classList.remove('active'));
            sections.forEach(s => s.classList.remove('active'));
            
            link.classList.add('active');
            const targetSection = link.dataset.section;
            document.getElementById(targetSection).classList.add('active');
            
            // If going back to dashboard, reload
            if (targetSection === 'section-dashboard') {
                loadRequests();
            } else if (targetSection === 'section-profile') {
                loadProfileData();
            }
        });
    });
}

function loadProfileData() {
    if (!currentUser) return;
    document.getElementById('profile-name').value = currentUser.fullName || '';
    document.getElementById('profile-email').value = currentUser.email || '';
    document.getElementById('profile-phone').value = currentUser.phone || '';
    document.getElementById('profile-dept').value = currentUser.department || '';
}

function setupForms() {
    // New Request Triggers
    document.getElementById('nav-new-request-trigger').addEventListener('click', () => {
        openModal('new-request-modal');
    });
    
    document.getElementById('dashboard-new-request-btn').addEventListener('click', () => {
        openModal('new-request-modal');
    });
    
    // New Request Form Submission
    document.getElementById('new-request-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = e.target.querySelector('button[type="submit"]');
        btn.disabled = true;
        btn.textContent = 'Submitting...';
        
        try {
            await api('/user/requests', {
                method: 'POST',
                body: {
                    title: document.getElementById('req-title').value,
                    category: document.getElementById('req-category').value,
                    priority: document.getElementById('req-priority').value,
                    description: document.getElementById('req-desc').value
                }
            });
            showToast('Service request submitted successfully!', 'success');
            closeModal('new-request-modal');
            e.target.reset();
            await loadRequests();
        } catch(err) {
            showToast(err.data?.error || err.data?.message || 'Submission failed', 'error');
        }
        btn.disabled = false;
        btn.textContent = 'Submit Request';
    });
    
    // Profile Update Form
    document.getElementById('profile-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            const updated = await api('/user/profile', {
                method: 'PUT',
                body: {
                    fullName: document.getElementById('profile-name').value,
                    email: document.getElementById('profile-email').value,
                    phone: document.getElementById('profile-phone').value,
                    department: document.getElementById('profile-dept').value
                }
            });
            if (updated) {
                currentUser = updated;
                setupUserProfileHeader();
                showToast('Profile updated successfully!', 'success');
            }
        } catch(err) {
            showToast(err.data?.error || err.data?.message || 'Profile update failed', 'error');
        }
    });
    
    // Password Change Form
    document.getElementById('password-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const oldPass = document.getElementById('password-old').value;
        const newPass = document.getElementById('password-new').value;
        const confirmPass = document.getElementById('password-confirm').value;
        
        if (newPass !== confirmPass) {
            showToast('New passwords do not match!', 'error');
            return;
        }
        
        try {
            await api('/user/password', {
                method: 'PUT',
                body: {
                    oldPassword: oldPass,
                    newPassword: newPass
                }
            });
            showToast('Password updated successfully!', 'success');
            e.target.reset();
        } catch(err) {
            showToast(err.data?.error || err.data?.message || 'Password update failed', 'error');
        }
    });
    
    // Logout btn
    document.getElementById('logout-btn').addEventListener('click', logout);
}

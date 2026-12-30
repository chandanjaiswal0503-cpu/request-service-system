let currentAdmin = null;
let allRequests = [];
let allUsers = [];
let deleteTargetType = null; // 'request' or 'user'
let deleteTargetId = null;

document.addEventListener('DOMContentLoaded', async () => {
    // 1. Authenticate user as admin
    currentAdmin = await checkAuth('ROLE_ADMIN');
    if (!currentAdmin) return;

    // 2. Setup admin profile header
    setupAdminProfileHeader();

    // 3. Load overview data (default view)
    await loadOverview();

    // 4. Setup navigation
    setupSectionNavigation();

    // 5. Setup event listeners
    setupEventListeners();
});

function setupAdminProfileHeader() {
    const avatar = document.getElementById('admin-avatar');
    const nameDisplay = document.getElementById('admin-display-name');

    if (avatar && nameDisplay && currentAdmin) {
        nameDisplay.textContent = currentAdmin.fullName;
        const parts = currentAdmin.fullName.split(' ');
        const initials = parts.map(p => p[0]).join('').substring(0, 2).toUpperCase();
        avatar.textContent = initials;
    }
}

async function loadOverview() {
    try {
        const dashboardData = await api('/admin/dashboard');
        if (!dashboardData) return;

        // Populate Stats
        const stats = dashboardData.stats;
        document.getElementById('stats-total').textContent = stats.total || 0;
        document.getElementById('stats-pending').textContent = stats.pending || 0;
        document.getElementById('stats-progress').textContent = stats.inProgress || 0;
        document.getElementById('stats-users').textContent = dashboardData.totalUsers || 0;

        // Populate Recent Requests Feed
        const recentRequestsTable = document.querySelector('#recent-requests-table tbody');
        if (recentRequestsTable) {
            const recent = dashboardData.recentRequests || [];
            if (recent.length === 0) {
                recentRequestsTable.innerHTML = `
                    <tr>
                        <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 1.5rem;">No recent activities.</td>
                    </tr>
                `;
            } else {
                recentRequestsTable.innerHTML = '';
                recent.forEach(req => {
                    const tr = document.createElement('tr');
                    tr.innerHTML = `
                        <td style="font-weight: 500;">${escapeHtml(req.title)}</td>
                        <td>${escapeHtml(req.userName)} (${escapeHtml(req.userEmail)})</td>
                        <td>${escapeHtml(req.category)}</td>
                        <td>${statusBadge(req.status)}</td>
                        <td>${formatDate(req.createdDate)}</td>
                    `;
                    recentRequestsTable.appendChild(tr);
                });
            }
        }
    } catch (err) {
        showToast('Failed to load dashboard overview data', 'error');
    }
}

async function loadRequests(statusFilter = 'ALL') {
    const tableBody = document.querySelector('#all-requests-table tbody');
    if (!tableBody) return;

    try {
        allRequests = await api(`/admin/requests?status=${statusFilter}`);
        if (!allRequests || allRequests.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="8" style="text-align: center; color: var(--text-muted); padding: 3rem 1rem;">No service requests found.</td>
                </tr>
            `;
            return;
        }

        tableBody.innerHTML = '';
        allRequests.forEach(req => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td style="font-weight: 500;">${escapeHtml(req.title)}</td>
                <td>
                    <div style="font-weight: 500;">${escapeHtml(req.userName)}</div>
                    <div style="font-size: 0.8rem; color: var(--text-muted);">${escapeHtml(req.userEmail)}</div>
                </td>
                <td>${escapeHtml(req.category)}</td>
                <td>${priorityBadge(req.priority)}</td>
                <td>${statusBadge(req.status)}</td>
                <td>${req.assignedTo ? escapeHtml(req.assignedTo) : '<span style="color: var(--text-muted); font-style: italic;">Unassigned</span>'}</td>
                <td>${formatDate(req.createdDate)}</td>
                <td>
                    <div class="action-buttons-group">
                        <button class="btn btn-secondary btn-sm assign-trigger-btn" data-id="${req.id}">Assign</button>
                        <button class="btn btn-secondary btn-sm status-trigger-btn" data-id="${req.id}">Status</button>
                        <button class="btn btn-secondary btn-sm btn-logout delete-request-trigger-btn" data-id="${req.id}" style="background: rgba(244, 63, 94, 0.1); color: var(--accent);">Delete</button>
                    </div>
                </td>
            `;
            tableBody.appendChild(tr);
        });

        // Event listeners for inline actions
        document.querySelectorAll('.assign-trigger-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const reqId = e.target.dataset.id;
                openAssignModal(reqId);
            });
        });

        document.querySelectorAll('.status-trigger-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const reqId = e.target.dataset.id;
                openStatusModal(reqId);
            });
        });

        document.querySelectorAll('.delete-request-trigger-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const reqId = e.target.dataset.id;
                triggerDelete('request', reqId);
            });
        });

    } catch (err) {
        showToast('Failed to load requests list', 'error');
    }
}

async function loadUsers() {
    const tableBody = document.querySelector('#users-table tbody');
    if (!tableBody) return;

    try {
        allUsers = await api('/admin/users');
        if (!allUsers || allUsers.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="7" style="text-align: center; color: var(--text-muted); padding: 3rem 1rem;">No user accounts found.</td>
                </tr>
            `;
            return;
        }

        tableBody.innerHTML = '';
        allUsers.forEach(user => {
            const isSelf = user.username === currentAdmin.username;
            const statusText = user.active ? '<span style="color: var(--secondary);">Active</span>' : '<span style="color: var(--text-muted);">Inactive</span>';
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td style="font-weight: 500;">${escapeHtml(user.fullName)}</td>
                <td>${escapeHtml(user.username)}</td>
                <td>${escapeHtml(user.email)}</td>
                <td>${user.department ? escapeHtml(user.department) : '—'}</td>
                <td><span style="font-size: 0.85rem; padding: 0.2rem 0.5rem; background: rgba(255,255,255,0.05); border-radius: 4px;">${user.roles.join(', ')}</span></td>
                <td>${statusText}</td>
                <td>
                    <div class="action-buttons-group">
                        <button class="btn btn-secondary btn-sm edit-user-btn" data-id="${user.id}">Edit</button>
                        ${!isSelf ? `<button class="btn btn-secondary btn-sm btn-logout delete-user-btn" data-id="${user.id}">Delete</button>` : '<span style="font-size: 0.85rem; color: var(--text-muted); padding: 0.25rem;">(Self)</span>'}
                    </div>
                </td>
            `;
            tableBody.appendChild(tr);
        });

        // Event listeners for user actions
        document.querySelectorAll('.edit-user-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const userId = e.target.dataset.id;
                openUserEditModal(userId);
            });
        });

        document.querySelectorAll('.delete-user-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const userId = e.target.dataset.id;
                triggerDelete('user', userId);
            });
        });

    } catch (err) {
        showToast('Failed to load user records', 'error');
    }
}

// Modal populator for Assigning
async function openAssignModal(reqId) {
    document.getElementById('assign-request-id').value = reqId;
    const select = document.getElementById('assign-person');
    if (select) {
        select.innerHTML = '';
        
        // Ensure user accounts are loaded to populate technicians list
        if (allUsers.length === 0) {
            try { allUsers = await api('/admin/users'); } catch(e) {}
        }
        
        // Filter users that could act as support personnel
        allUsers.forEach(u => {
            const opt = document.createElement('option');
            opt.value = u.username;
            opt.textContent = `${u.fullName} (${u.username})`;
            select.appendChild(opt);
        });
    }
    openModal('assign-modal');
}

// Modal populator for Status update
function openStatusModal(reqId) {
    document.getElementById('status-request-id').value = reqId;
    const req = allRequests.find(r => r.id === reqId);
    if (req) {
        document.getElementById('status-select').value = req.status;
        document.getElementById('status-admin-note').value = req.adminNote || '';
    }
    openModal('status-modal');
}

// Modal populator for user edit
function openUserEditModal(userId) {
    document.getElementById('user-modal-title').textContent = 'Modify User Account';
    const user = allUsers.find(u => u.id === userId);
    if (user) {
        document.getElementById('user-edit-id').value = user.id;
        document.getElementById('user-fullname').value = user.fullName;
        document.getElementById('user-username').value = user.username;
        document.getElementById('user-email').value = user.email;
        document.getElementById('user-phone').value = user.phone || '';
        document.getElementById('user-dept').value = user.department || '';
        document.getElementById('user-role').value = user.roles.includes('ROLE_ADMIN') ? 'ROLE_ADMIN' : 'ROLE_USER';
        document.getElementById('user-active').checked = user.active;
        
        // Make username readonly in edit mode
        document.getElementById('user-username').readOnly = true;
        // Make password optional
        document.getElementById('user-password').placeholder = 'Leave blank to keep password';
        document.getElementById('user-password').required = false;
    }
    openModal('user-modal');
}

function openUserCreateModal() {
    document.getElementById('user-modal-title').textContent = 'Add New User Account';
    document.getElementById('user-edit-id').value = '';
    document.getElementById('user-form').reset();
    document.getElementById('user-username').readOnly = false;
    document.getElementById('user-password').placeholder = 'Enter account password';
    document.getElementById('user-password').required = true;
    document.getElementById('user-active').checked = true;
    openModal('user-modal');
}

// Delete Warning modal trigger
function triggerDelete(type, id) {
    deleteTargetType = type;
    deleteTargetId = id;
    
    const message = type === 'request' 
        ? 'Are you sure you want to delete this service request ticket?' 
        : 'Are you sure you want to delete this user account?';
    
    document.getElementById('confirm-message').textContent = message;
    openModal('confirm-modal');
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

            if (targetSection === 'section-overview') {
                loadOverview();
            } else if (targetSection === 'section-requests') {
                loadRequests(document.getElementById('request-filter-status').value);
            } else if (targetSection === 'section-users') {
                loadUsers();
            }
        });
    });
}

function setupEventListeners() {
    // Logout
    document.getElementById('logout-btn').addEventListener('click', logout);

    // Request filter dropdown
    const filterSelect = document.getElementById('request-filter-status');
    if (filterSelect) {
        filterSelect.addEventListener('change', (e) => {
            loadRequests(e.target.value);
        });
    }

    // Allocate assign form
    document.getElementById('assign-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            await api('/admin/requests/assign', {
                method: 'POST',
                body: {
                    requestId: document.getElementById('assign-request-id').value,
                    assignedTo: document.getElementById('assign-person').value
                }
            });
            showToast('Service ticket allocated successfully!', 'success');
            closeModal('assign-modal');
            loadRequests(document.getElementById('request-filter-status').value);
        } catch (err) {
            showToast('Allocation failed: ' + (err.data?.error || err.data?.message || 'Error'), 'error');
        }
    });

    // Update Status form
    document.getElementById('status-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            await api('/admin/requests/status', {
                method: 'PUT',
                body: {
                    requestId: document.getElementById('status-request-id').value,
                    status: document.getElementById('status-select').value,
                    adminNote: document.getElementById('status-admin-note').value
                }
            });
            showToast('Ticket status updated successfully!', 'success');
            closeModal('status-modal');
            loadRequests(document.getElementById('request-filter-status').value);
        } catch (err) {
            showToast('Status update failed: ' + (err.data?.error || err.data?.message || 'Error'), 'error');
        }
    });

    // Add User Trigger
    document.getElementById('btn-add-user-trigger').addEventListener('click', openUserCreateModal);

    // User Save form (adds or edits)
    document.getElementById('user-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const userId = document.getElementById('user-edit-id').value;
        const passVal = document.getElementById('user-password').value;
        
        const payload = {
            fullName: document.getElementById('user-fullname').value,
            username: document.getElementById('user-username').value,
            email: document.getElementById('user-email').value,
            phone: document.getElementById('user-phone').value,
            department: document.getElementById('user-dept').value,
            roles: [document.getElementById('user-role').value],
            active: document.getElementById('user-active').checked
        };
        
        if (userId) {
            payload.id = userId;
        }
        if (passVal) {
            payload.password = passVal;
        }

        try {
            await api('/admin/users', {
                method: 'POST',
                body: payload
            });
            showToast('User account saved successfully!', 'success');
            closeModal('user-modal');
            loadUsers();
        } catch (err) {
            showToast('Operation failed: ' + (err.data?.error || err.data?.message || 'Error'), 'error');
        }
    });

    // Confirm Delete Click
    document.getElementById('confirm-yes-btn').addEventListener('click', async () => {
        if (!deleteTargetId || !deleteTargetType) return;
        
        try {
            if (deleteTargetType === 'request') {
                await api(`/admin/requests/${deleteTargetId}`, { method: 'DELETE' });
                showToast('Request ticket deleted successfully.', 'success');
                loadRequests(document.getElementById('request-filter-status').value);
            } else if (deleteTargetType === 'user') {
                await api(`/admin/users/${deleteTargetId}`, { method: 'DELETE' });
                showToast('User account removed.', 'success');
                loadUsers();
            }
            closeModal('confirm-modal');
        } catch (err) {
            showToast('Deletion failed: ' + (err.data?.error || err.data?.message || 'Error'), 'error');
        }
    });
}

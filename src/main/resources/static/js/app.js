// ============================================================
//  Service & Request Tracking System — Client Interactions
// ============================================================

document.addEventListener('DOMContentLoaded', () => {

    // 1. Auto-dismiss Alert banners after 4 seconds
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(() => alert.remove(), 600);
        }, 4000);
    });

    // 2. Client Side Confirmation for Delete Actions
    const deleteForms = document.querySelectorAll('form[action*="delete"]');
    deleteForms.forEach(form => {
        form.addEventListener('submit', (e) => {
            const confirmed = confirm('Are you sure you want to perform this deletion? This action cannot be undone.');
            if (!confirmed) {
                e.preventDefault();
            }
        });
    });

    // 3. Highlight rows in tables dynamically
    const tableRows = document.querySelectorAll('.custom-table tbody tr');
    tableRows.forEach(row => {
        row.addEventListener('mouseenter', () => {
            row.style.cursor = 'pointer';
        });
    });

    // 4. Quick status selector redirect (if active on admin page)
    const statusFilter = document.getElementById('statusFilter');
    if (statusFilter) {
        statusFilter.addEventListener('change', (e) => {
            const val = e.target.value;
            if (val) {
                window.location.href = `/admin/requests?status=${val}`;
            } else {
                window.location.href = '/admin/requests';
            }
        });
    }

});

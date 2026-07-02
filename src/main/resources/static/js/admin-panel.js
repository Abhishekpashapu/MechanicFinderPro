/* =============================================================================
   MechanicFinderPro - Admin Panel
   ============================================================================= */

let adminState = {
    currentSection: 'dashboard',
    usersPage: 0,
    mechanicsPage: 0,
    bookingsPage: 0,
    reviewsPage: 0
};

// =============================================================================
// Initialization
// =============================================================================
document.addEventListener('DOMContentLoaded', () => {
    if (!AppState.isAuthenticated || AppState.user?.role !== 'ADMIN') {
        window.location.href = '/dashboard';
        return;
    }

    const savedTheme = localStorage.getItem('dashboard-theme') || 'dark';
    if (savedTheme === 'light') {
        document.body.classList.remove('dark-mode');
        document.body.classList.add('light-mode');
    }

    document.getElementById('admin-user-label').textContent = '👋 ' + (AppState.user?.fullName || 'Admin');

    // Load initial dashboard
    loadDashboard();
});

// =============================================================================
// Section Switching
// =============================================================================
function switchSection(section) {
    adminState.currentSection = section;

    // Update nav
    document.querySelectorAll('.admin-nav-item').forEach(n => n.classList.remove('active'));
    const navItem = document.querySelector(`.admin-nav-item[data-section="${section}"]`);
    if (navItem) navItem.classList.add('active');

    // Update sections
    document.querySelectorAll('.admin-section').forEach(s => s.classList.remove('active'));
    const sectionEl = document.getElementById(`section-${section}`);
    if (sectionEl) sectionEl.classList.add('active');

    // Update title
    const titles = {
        'dashboard': '📊 Dashboard',
        'users': '👥 Manage Users',
        'mechanics': '🔧 Manage Mechanics',
        'bookings': '📅 Manage Bookings',
        'reviews': '⭐ Manage Reviews',
        'bike-companies': '🏍️ Bike Companies',
        'bike-models': '🏍️ Bike Models',
        'bike-issues': '⚠️ Bike Issues',
        'car-companies': '🚗 Car Companies',
        'car-models': '🚗 Car Models',
        'car-issues': '⚠️ Car Issues',
        'reports': '📈 Reports'
    };
    document.getElementById('admin-page-title').textContent = titles[section] || section;

    // Load section data
    switch (section) {
        case 'dashboard': loadDashboard(); break;
        case 'users': loadUsers(); break;
        case 'mechanics': loadMechanics(); break;
        case 'bookings': loadBookings(); break;
        case 'reviews': loadReviews(); break;
        case 'bike-companies': loadBikeCompanies(); break;
        case 'bike-models': loadBikeModels(); break;
        case 'bike-issues': loadBikeIssues(); break;
        case 'car-companies': loadCarCompanies(); break;
        case 'car-models': loadCarModels(); break;
        case 'car-issues': loadCarIssues(); break;
    }

    // Close sidebar on mobile
    document.getElementById('admin-sidebar').classList.remove('open');
}

function toggleAdminSidebar() {
    document.getElementById('admin-sidebar').classList.toggle('open');
}

// =============================================================================
// DASHBOARD
// =============================================================================
async function loadDashboard() {
    try {
        const data = await apiCall('/api/admin/analytics/dashboard');
        renderStatCards(data);
        renderBookingChart(data.bookingsOverTime || []);
        renderStatusChart(data.bookingsByStatus || {});
        renderUserGrowthChart(data.userGrowth || []);
        renderTopMechanics(data.topMechanics || []);
    } catch (e) {
        showToast('Failed to load dashboard data', 'error');
    }
}

function renderStatCards(data) {
    const grid = document.getElementById('admin-stats-grid');
    const cards = [
        { icon: '👥', label: 'Total Users', value: data.totalUsers || 0, color: '#6C63FF' },
        { icon: '🔧', label: 'Active Mechanics', value: data.activeMechanics || 0, color: '#00E676' },
        { icon: '📅', label: 'Total Bookings', value: data.totalBookings || 0, color: '#00D2FF' },
        { icon: '⭐', label: 'Total Reviews', value: data.totalReviews || 0, color: '#FFD600' }
    ];
    grid.innerHTML = cards.map(c => `
        <div class="admin-stat-card glass">
            <div class="stat-icon" style="background:${c.color}22;color:${c.color};">${c.icon}</div>
            <div class="stat-info">
                <span class="stat-value">${c.value.toLocaleString()}</span>
                <span class="stat-label">${c.label}</span>
            </div>
        </div>
    `).join('');
}

function renderBookingChart(data) {
    const canvas = document.getElementById('chart-bookings');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const labels = data.map(d => d.label);
    const values = data.map(d => d.value);
    drawBarChart(ctx, labels, values, '#6C63FF', 'Bookings');
}

function renderStatusChart(data) {
    const canvas = document.getElementById('chart-status');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const labels = Object.keys(data);
    const values = Object.values(data);
    const colors = ['#FFD600', '#6C63FF', '#00D2FF', '#00E676', '#FF6584'];
    drawPieChart(ctx, labels, values, colors);
}

function renderUserGrowthChart(data) {
    const canvas = document.getElementById('chart-users');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const labels = data.map(d => d.label);
    const values = data.map(d => d.value);
    drawBarChart(ctx, labels, values, '#00E676', 'New Users');
}

function renderTopMechanics(data) {
    const container = document.getElementById('admin-top-mechanics');
    if (!data || data.length === 0) {
        container.innerHTML = '<div style="text-align:center;color:var(--text-muted);padding:2rem;">No data yet</div>';
        return;
    }
    container.innerHTML = data.map((m, i) => `
        <div class="top-mech-row">
            <span class="top-mech-rank">#${i + 1}</span>
            <span class="top-mech-name">${m.shopName}</span>
            <span class="top-mech-stats">📊 ${m.bookingCount} bookings • ⭐ ${m.averageRating.toFixed(1)}</span>
        </div>
    `).join('');
}

// =============================================================================
// CHARTS (Canvas-based)
// =============================================================================
function drawBarChart(ctx, labels, values, color, label) {
    const w = ctx.canvas.width;
    const h = ctx.canvas.height;
    ctx.clearRect(0, 0, w, h);

    if (!values || values.length === 0) {
        ctx.fillStyle = '#666';
        ctx.font = '14px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText('No data', w/2, h/2);
        return;
    }

    const max = Math.max(...values, 1);
    const padding = { top: 20, bottom: 30, left: 10, right: 10 };
    const chartW = w - padding.left - padding.right;
    const chartH = h - padding.top - padding.bottom;
    const barW = Math.min(chartW / labels.length * 0.7, 20);

    values.forEach((v, i) => {
        const x = padding.left + (chartW / labels.length) * i + (chartW / labels.length - barW) / 2;
        const barH = (v / max) * chartH;
        const y = padding.top + chartH - barH;

        // Bar
        ctx.fillStyle = color;
        ctx.globalAlpha = 0.8;
        ctx.beginPath();
        ctx.roundRect(x, y, barW, barH, [3, 3, 0, 0]);
        ctx.fill();
        ctx.globalAlpha = 1;

        // Label
        ctx.fillStyle = '#888';
        ctx.font = '9px sans-serif';
        ctx.textAlign = 'center';
        if (i % 3 === 0 || labels.length < 15) {
            ctx.fillText(labels[i], x + barW / 2, h - 5);
        }

        // Value
        ctx.fillStyle = '#ccc';
        ctx.font = 'bold 9px sans-serif';
        ctx.fillText(v, x + barW / 2, y - 4);
    });
}

function drawPieChart(ctx, labels, values, colors) {
    const w = ctx.canvas.width;
    const h = ctx.canvas.height;
    ctx.clearRect(0, 0, w, h);

    const total = values.reduce((a, b) => a + b, 0);
    if (total === 0) {
        ctx.fillStyle = '#666';
        ctx.font = '14px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText('No data', w / 2, h / 2);
        return;
    }

    const cx = w * 0.35;
    const cy = h / 2;
    const radius = Math.min(cx, cy) - 20;
    let startAngle = -Math.PI / 2;

    values.forEach((v, i) => {
        const sliceAngle = (v / total) * 2 * Math.PI;
        ctx.beginPath();
        ctx.moveTo(cx, cy);
        ctx.arc(cx, cy, radius, startAngle, startAngle + sliceAngle);
        ctx.closePath();
        ctx.fillStyle = colors[i % colors.length];
        ctx.fill();
        startAngle += sliceAngle;
    });

    // Legend on right
    let legendY = 30;
    labels.forEach((label, i) => {
        const pct = total > 0 ? ((values[i] / total) * 100).toFixed(1) : 0;
        ctx.fillStyle = colors[i % colors.length];
        ctx.fillRect(w * 0.6, legendY, 12, 12);
        ctx.fillStyle = '#ccc';
        ctx.font = '11px sans-serif';
        ctx.textAlign = 'left';
        ctx.fillText(`${label} (${pct}%)`, w * 0.6 + 18, legendY + 10);
        legendY += 22;
    });
}

// =============================================================================
// USERS
// =============================================================================
async function loadUsers(page = adminState.usersPage) {
    adminState.usersPage = page;
    const tbody = document.getElementById('users-tbody');
    const pagination = document.getElementById('users-pagination');
    const search = document.getElementById('users-search')?.value?.trim();

    tbody.innerHTML = '<tr><td colspan="8" style="text-align:center;padding:2rem;color:var(--text-muted);">Loading...</td></tr>';

    try {
        let url = `/api/admin/users?page=${page}&size=15`;
        if (search) url += `&search=${encodeURIComponent(search)}`;
        const data = await apiCall(url);

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" style="text-align:center;padding:2rem;color:var(--text-muted);">No users found</td></tr>';
            pagination.innerHTML = '';
            return;
        }

        tbody.innerHTML = data.content.map(u => `
            <tr>
                <td>${u.id}</td>
                <td><strong>${escapeHtml(u.fullName)}</strong></td>
                <td>${escapeHtml(u.email)}</td>
                <td>${u.phone || '—'}</td>
                <td><span class="status-badge" style="background:${u.roles?.includes('ROLE_ADMIN') ? '#FF6584' : '#6C63FF'}">${(u.roles || ['USER']).join(', ').replace(/ROLE_/g, '')}</span></td>
                <td><span class="status-badge ${u.active ? 'status-active' : 'status-inactive'}">${u.active ? '🟢 Active' : '🔴 Inactive'}</span></td>
                <td style="font-size:0.8rem;color:var(--text-muted);">${u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="changeUserRole(${u.id})" title="Change Role">👤</button>
                    <button class="btn-sm" onclick="toggleUserStatus(${u.id})" title="Toggle Status">${u.active ? '🔴' : '🟢'}</button>
                </td>
            </tr>
        `).join('');

        renderPagination(pagination, data, (p) => loadUsers(p));
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="8" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function changeUserRole(userId) {
    const newRole = prompt('Enter new role (USER, ADMIN, MECHANIC):');
    if (!newRole) return;
    try {
        await apiCall(`/api/admin/users/${userId}/role`, {
            method: 'PUT',
            body: JSON.stringify({ role: newRole.toUpperCase() })
        });
        showToast('✅ Role updated', 'success');
        loadUsers();
    } catch (e) {
        showToast(e.message || 'Failed to update role', 'error');
    }
}

async function toggleUserStatus(userId) {
    try {
        await apiCall(`/api/admin/users/${userId}/status`, { method: 'PUT' });
        showToast('✅ Status toggled', 'success');
        loadUsers();
    } catch (e) {
        showToast(e.message || 'Failed', 'error');
    }
}

// =============================================================================
// MECHANICS
// =============================================================================
async function loadMechanics(page = adminState.mechanicsPage) {
    adminState.mechanicsPage = page;
    const tbody = document.getElementById('mechanics-tbody');
    const pagination = document.getElementById('mechanics-pagination');
    const search = document.getElementById('mechanics-search')?.value?.trim();

    tbody.innerHTML = '<tr><td colspan="9" style="text-align:center;padding:2rem;color:var(--text-muted);">Loading...</td></tr>';

    try {
        let url = `/api/admin/mechanics?page=${page}&size=15`;
        if (search) url += `&search=${encodeURIComponent(search)}`;
        const data = await apiCall(url);

        if (!data || data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" style="text-align:center;padding:2rem;color:var(--text-muted);">No mechanics found</td></tr>';
            pagination.innerHTML = '';
            return;
        }

        tbody.innerHTML = data.map(m => `
            <tr>
                <td>${m.id}</td>
                <td><strong>${escapeHtml(m.shopName)}</strong></td>
                <td>${escapeHtml(m.ownerName || '—')}</td>
                <td>${m.phone || '—'}</td>
                <td>${escapeHtml(m.city || '')}</td>
                <td>⭐ ${m.averageRating?.toFixed(1) || '0.0'}</td>
                <td><span class="status-badge ${m.verified ? 'status-active' : 'status-inactive'}">${m.verified ? '✅' : '❌'}</span></td>
                <td><span class="status-badge ${m.active ? 'status-active' : 'status-inactive'}">${m.active ? '🟢' : '🔴'}</span></td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="toggleMechanicStatus(${m.id})" title="Toggle Active">${m.active ? '🔴' : '🟢'}</button>
                    <button class="btn-sm" onclick="verifyMechanic(${m.id})" title="Toggle Verify">${m.verified ? '❌' : '✅'}</button>
                </td>
            </tr>
        `).join('');

        pagination.innerHTML = '';
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="9" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function toggleMechanicStatus(id) {
    try {
        await apiCall(`/api/admin/mechanics/${id}/status`, { method: 'PUT' });
        showToast('✅ Status toggled', 'success');
        loadMechanics();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function verifyMechanic(id) {
    try {
        await apiCall(`/api/admin/mechanics/${id}/verify`, { method: 'PUT' });
        showToast('✅ Verification toggled', 'success');
        loadMechanics();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// BOOKINGS
// =============================================================================
async function loadBookings(page = adminState.bookingsPage) {
    adminState.bookingsPage = page;
    const tbody = document.getElementById('bookings-tbody');
    const pagination = document.getElementById('bookings-pagination');
    const statusFilter = document.getElementById('bookings-status-filter')?.value || '';

    tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">Loading...</td></tr>';

    try {
        let url = `/api/admin/bookings?page=${page}&size=15`;
        if (statusFilter) url += `&status=${statusFilter}`;
        const data = await apiCall(url);

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">No bookings found</td></tr>';
            pagination.innerHTML = '';
            return;
        }

        const statusColors = { PENDING:'#FFD600', CONFIRMED:'#6C63FF', IN_PROGRESS:'#00D2FF', COMPLETED:'#00E676', CANCELLED:'#FF6584' };

        tbody.innerHTML = data.content.map(b => `
            <tr>
                <td>${b.id}</td>
                <td>${escapeHtml(b.user?.fullName || '—')}</td>
                <td>${escapeHtml(b.mechanic?.shopName || '—')}</td>
                <td>${b.vehicleType || ''} ${b.vehicleModel || ''}</td>
                <td style="font-size:0.8rem;">${b.bookingDate ? new Date(b.bookingDate).toLocaleDateString() : '—'}</td>
                <td><span class="status-badge" style="background:${statusColors[b.status] || '#666'};color:#000;">${b.status || 'PENDING'}</span></td>
                <td class="actions-cell">
                    <select class="glass-input" style="padding:0.25rem 0.4rem;font-size:0.75rem;" onchange="updateBookingStatus(${b.id}, this.value)">
                        <option value="">Change</option>
                        <option value="CONFIRMED">Confirm</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="COMPLETED">Complete</option>
                        <option value="CANCELLED">Cancel</option>
                    </select>
                </td>
            </tr>
        `).join('');

        renderPagination(pagination, data, (p) => loadBookings(p));
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function updateBookingStatus(id, status) {
    if (!status) return;
    try {
        await apiCall(`/api/admin/bookings/${id}/status`, {
            method: 'PUT',
            body: JSON.stringify({ status })
        });
        showToast('✅ Booking status updated', 'success');
        loadBookings();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// REVIEWS
// =============================================================================
async function loadReviews(page = adminState.reviewsPage) {
    adminState.reviewsPage = page;
    const tbody = document.getElementById('reviews-tbody');
    const pagination = document.getElementById('reviews-pagination');

    tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">Loading...</td></tr>';

    try {
        const data = await apiCall(`/api/admin/reviews?page=${page}&size=15`);

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">No reviews found</td></tr>';
            pagination.innerHTML = '';
            return;
        }

        tbody.innerHTML = data.content.map(r => `
            <tr>
                <td>${r.id}</td>
                <td>${escapeHtml(r.user?.fullName || '—')}</td>
                <td>${escapeHtml(r.mechanic?.shopName || '—')}</td>
                <td>⭐ ${r.rating}</td>
                <td style="max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">${escapeHtml(r.comment || '—')}</td>
                <td style="font-size:0.8rem;color:var(--text-muted);">${r.createdAt ? new Date(r.createdAt).toLocaleDateString() : '—'}</td>
                <td><button class="btn-sm btn-sm-danger" onclick="deleteReview(${r.id})">🗑️</button></td>
            </tr>
        `).join('');

        renderPagination(pagination, data, (p) => loadReviews(p));
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function deleteReview(id) {
    if (!confirm('Delete this review?')) return;
    try {
        await apiCall(`/api/admin/reviews/${id}`, { method: 'DELETE' });
        showToast('✅ Review deleted', 'success');
        loadReviews();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// BIKE COMPANIES
// =============================================================================
async function loadBikeCompanies() {
    const tbody = document.getElementById('bike-companies-tbody');
    try {
        const data = await apiCall('/api/admin/bike/companies');
        if (!data || data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" style="text-align:center;padding:2rem;color:var(--text-muted);">No companies found</td></tr>';
            return;
        }
        tbody.innerHTML = data.map(c => `
            <tr>
                <td>${c.id}</td>
                <td>${escapeHtml(c.name)}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showBikeCompanyModal(${c.id}, '${escapeHtml(c.name)}')">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteBikeCompany(${c.id})">🗑️</button>
                </td>
            </tr>
        `).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="3" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

function showBikeCompanyModal(id, name) {
    const isEdit = !!id;
    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Bike Company' : '🏍️ Add Bike Company';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group">
            <label>Company Name</label>
            <input type="text" id="modal-input" class="glass-input" value="${name || ''}" placeholder="e.g., Honda, Yamaha" />
        </div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateBikeCompany(${id})` : 'createBikeCompany()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createBikeCompany() {
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!name) { showToast('Name is required', 'error'); return; }
    try {
        await apiCall('/api/admin/bike/companies', { method: 'POST', body: JSON.stringify({ name }) });
        showToast('✅ Company created', 'success');
        closeAdminModal();
        loadBikeCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateBikeCompany(id) {
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!name) { showToast('Name is required', 'error'); return; }
    try {
        await apiCall(`/api/admin/bike/companies/${id}`, { method: 'PUT', body: JSON.stringify({ name }) });
        showToast('✅ Company updated', 'success');
        closeAdminModal();
        loadBikeCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteBikeCompany(id) {
    if (!confirm('Delete this company? This may affect related models.')) return;
    try {
        await apiCall(`/api/admin/bike/companies/${id}`, { method: 'DELETE' });
        showToast('✅ Deleted', 'success');
        loadBikeCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// BIKE MODELS
// =============================================================================
async function loadBikeModels() {
    const tbody = document.getElementById('bike-models-tbody');
    try {
        const data = await apiCall('/api/admin/bike/models');
        if (!data || data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" style="text-align:center;padding:2rem;color:var(--text-muted);">No models found</td></tr>';
            return;
        }
        tbody.innerHTML = data.map(m => `
            <tr>
                <td>${m.id}</td>
                <td>${escapeHtml(m.companyName || '—')}</td>
                <td>${escapeHtml(m.name)}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showBikeModelModal(${m.id}, '${escapeHtml(m.name || '')}', ${m.companyId || 0})">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteBikeModel(${m.id})">🗑️</button>
                </td>
            </tr>
        `).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="4" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function showBikeModelModal(id, name, companyId) {
    const isEdit = !!id;
    const companies = await apiCall('/api/admin/bike/companies') || [];
    const opts = companies.map(c => `<option value="${c.id}" ${c.id === companyId ? 'selected' : ''}>${escapeHtml(c.name)}</option>`).join('');

    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Bike Model' : '🏍️ Add Bike Model';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group">
            <label>Company</label>
            <select id="modal-company" class="glass-input"><option value="">Select company</option>${opts}</select>
        </div>
        <div class="form-group">
            <label>Model Name</label>
            <input type="text" id="modal-input" class="glass-input" value="${name || ''}" placeholder="e.g., CBR 650R" />
        </div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateBikeModel(${id})` : 'createBikeModel()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createBikeModel() {
    const companyId = parseInt(document.getElementById('modal-company')?.value);
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!companyId || !name) { showToast('Company and model name required', 'error'); return; }
    try {
        await apiCall('/api/admin/bike/models', { method: 'POST', body: JSON.stringify({ name, companyId }) });
        showToast('✅ Model created', 'success');
        closeAdminModal();
        loadBikeModels();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateBikeModel(id) {
    const companyId = parseInt(document.getElementById('modal-company')?.value);
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!companyId || !name) { showToast('All fields required', 'error'); return; }
    try {
        await apiCall(`/api/admin/bike/models/${id}`, { method: 'PUT', body: JSON.stringify({ name, companyId }) });
        showToast('✅ Model updated', 'success');
        closeAdminModal();
        loadBikeModels();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteBikeModel(id) {
    if (!confirm('Delete this model?')) return;
    try {
        await apiCall(`/api/admin/bike/models/${id}`, { method: 'DELETE' });
        showToast('✅ Deleted', 'success');
        loadBikeModels();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// BIKE ISSUES
// =============================================================================
async function loadBikeIssues() {
    const tbody = document.getElementById('bike-issues-tbody');
    try {
        const data = await apiCall('/api/admin/bike/problems');
        if (!data || data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text-muted);">No issues found</td></tr>';
            return;
        }
        tbody.innerHTML = data.map(p => `
            <tr>
                <td>${p.id}</td>
                <td>${escapeHtml(p.problemName)}</td>
                <td>${escapeHtml(p.category || '—')}</td>
                <td>${escapeHtml(p.severity || '—')}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showBikeIssueModal(${p.id}, '${escapeHtml(p.problemName || '')}', '${escapeHtml(p.category || '')}', '${escapeHtml(p.severity || '')}')">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteBikeIssue(${p.id})">🗑️</button>
                </td>
            </tr>
        `).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text-muted);">Error: ${e.message}</td></tr>`;
    }
}

async function showBikeIssueModal(id, problemName, category, severity) {
    const isEdit = !!id;
    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Bike Issue' : '⚠️ Add Bike Issue';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group"><label>Problem Name</label><input type="text" id="modal-input" class="glass-input" value="${problemName || ''}" /></div>
        <div class="form-group"><label>Category</label><input type="text" id="modal-category" class="glass-input" value="${category || ''}" placeholder="e.g., Engine, Electrical" /></div>
        <div class="form-group"><label>Severity</label>
            <select id="modal-severity" class="glass-input">
                <option value="LOW" ${severity === 'LOW' ? 'selected' : ''}>Low</option>
                <option value="MEDIUM" ${severity === 'MEDIUM' ? 'selected' : ''}>Medium</option>
                <option value="HIGH" ${severity === 'HIGH' ? 'selected' : ''}>High</option>
                <option value="CRITICAL" ${severity === 'CRITICAL' ? 'selected' : ''}>Critical</option>
            </select>
        </div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateBikeIssue(${id})` : 'createBikeIssue()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createBikeIssue() {
    const problemName = document.getElementById('modal-input')?.value?.trim();
    const category = document.getElementById('modal-category')?.value?.trim();
    const severity = document.getElementById('modal-severity')?.value;
    if (!problemName) { showToast('Problem name is required', 'error'); return; }
    try {
        await apiCall('/api/admin/bike/problems', { method: 'POST', body: JSON.stringify({ problemName, category, severity }) });
        showToast('✅ Issue created', 'success');
        closeAdminModal();
        loadBikeIssues();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateBikeIssue(id) {
    const problemName = document.getElementById('modal-input')?.value?.trim();
    const category = document.getElementById('modal-category')?.value?.trim();
    const severity = document.getElementById('modal-severity')?.value;
    if (!problemName) { showToast('Problem name is required', 'error'); return; }
    try {
        await apiCall(`/api/admin/bike/problems/${id}`, { method: 'PUT', body: JSON.stringify({ problemName, category, severity }) });
        showToast('✅ Issue updated', 'success');
        closeAdminModal();
        loadBikeIssues();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteBikeIssue(id) {
    if (!confirm('Delete this issue?')) return;
    try {
        await apiCall(`/api/admin/bike/problems/${id}`, { method: 'DELETE' });
        showToast('✅ Deleted', 'success');
        loadBikeIssues();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// CAR COMPANIES (reuses patterns from bike companies)
// =============================================================================
async function loadCarCompanies() {
    const tbody = document.getElementById('car-companies-tbody');
    try {
        const data = await apiCall('/api/admin/car/companies');
        tbody.innerHTML = (!data || data.length === 0)
            ? '<tr><td colspan="3" style="text-align:center;padding:2rem;color:var(--text-muted);">No companies found</td></tr>'
            : data.map(c => `<tr><td>${c.id}</td><td>${escapeHtml(c.name)}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showCarCompanyModal(${c.id}, '${escapeHtml(c.name)}')">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteCarCompany(${c.id})">🗑️</button>
                </td></tr>`).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="3" style="text-align:center;padding:2rem;color:var(--text-muted);">Error</td></tr>`;
    }
}

function showCarCompanyModal(id, name) {
    const isEdit = !!id;
    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Car Company' : '🚗 Add Car Company';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group"><label>Company Name</label>
            <input type="text" id="modal-input" class="glass-input" value="${name || ''}" placeholder="e.g., Toyota, Honda" /></div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateCarCompany(${id})` : 'createCarCompany()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createCarCompany() {
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!name) { showToast('Name required', 'error'); return; }
    try {
        await apiCall('/api/admin/car/companies', { method: 'POST', body: JSON.stringify({ name }) });
        showToast('✅ Created', 'success');
        closeAdminModal();
        loadCarCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateCarCompany(id) {
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!name) { showToast('Name required', 'error'); return; }
    try {
        await apiCall(`/api/admin/car/companies/${id}`, { method: 'PUT', body: JSON.stringify({ name }) });
        showToast('✅ Updated', 'success');
        closeAdminModal();
        loadCarCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteCarCompany(id) {
    if (!confirm('Delete this company?')) return;
    try {
        await apiCall(`/api/admin/car/companies/${id}`, { method: 'DELETE' });
        showToast('✅ Deleted', 'success');
        loadCarCompanies();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// CAR MODELS
// =============================================================================
async function loadCarModels() {
    const tbody = document.getElementById('car-models-tbody');
    try {
        const data = await apiCall('/api/admin/car/models');
        tbody.innerHTML = (!data || data.length === 0)
            ? '<tr><td colspan="4" style="text-align:center;padding:2rem;color:var(--text-muted);">No models found</td></tr>'
            : data.map(m => `<tr><td>${m.id}</td><td>${escapeHtml(m.companyName || '—')}</td><td>${escapeHtml(m.name)}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showCarModelModal(${m.id}, '${escapeHtml(m.name || '')}', ${m.companyId || 0})">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteCarModel(${m.id})">🗑️</button>
                </td></tr>`).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="4" style="text-align:center;padding:2rem;color:var(--text-muted);">Error</td></tr>`;
    }
}

async function showCarModelModal(id, name, companyId) {
    const isEdit = !!id;
    const companies = await apiCall('/api/admin/car/companies') || [];
    const opts = companies.map(c => `<option value="${c.id}" ${c.id === companyId ? 'selected' : ''}>${escapeHtml(c.name)}</option>`).join('');
    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Car Model' : '🚗 Add Car Model';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group"><label>Company</label><select id="modal-company" class="glass-input"><option value="">Select</option>${opts}</select></div>
        <div class="form-group"><label>Model Name</label><input type="text" id="modal-input" class="glass-input" value="${name || ''}" /></div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateCarModel(${id})` : 'createCarModel()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createCarModel() {
    const companyId = parseInt(document.getElementById('modal-company')?.value);
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!companyId || !name) { showToast('All fields required', 'error'); return; }
    try {
        await apiCall('/api/admin/car/models', { method: 'POST', body: JSON.stringify({ name, companyId }) });
        showToast('✅ Created', 'success');
        closeAdminModal();
        loadCarModels();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateCarModel(id) {
    const companyId = parseInt(document.getElementById('modal-company')?.value);
    const name = document.getElementById('modal-input')?.value?.trim();
    if (!companyId || !name) { showToast('All fields required', 'error'); return; }
    try {
        await apiCall(`/api/admin/car/models/${id}`, { method: 'PUT', body: JSON.stringify({ name, companyId }) });
        showToast('✅ Updated', 'success');
        closeAdminModal();
        loadCarModels();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteCarModel(id) {
    if (!confirm('Delete this model?')) return;
    try { await apiCall(`/api/admin/car/models/${id}`, { method: 'DELETE' }); showToast('✅ Deleted', 'success'); loadCarModels(); }
    catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// CAR ISSUES
// =============================================================================
async function loadCarIssues() {
    const tbody = document.getElementById('car-issues-tbody');
    try {
        const data = await apiCall('/api/admin/car/problems');
        tbody.innerHTML = (!data || data.length === 0)
            ? '<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text-muted);">No issues found</td></tr>'
            : data.map(p => `<tr><td>${p.id}</td><td>${escapeHtml(p.problemName)}</td><td>${escapeHtml(p.category || '—')}</td><td>${escapeHtml(p.severity || '—')}</td>
                <td class="actions-cell">
                    <button class="btn-sm" onclick="showCarIssueModal(${p.id}, '${escapeHtml(p.problemName || '')}', '${escapeHtml(p.category || '')}', '${escapeHtml(p.severity || '')}')">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="deleteCarIssue(${p.id})">🗑️</button>
                </td></tr>`).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text-muted);">Error</td></tr>`;
    }
}

async function showCarIssueModal(id, problemName, category, severity) {
    const isEdit = !!id;
    document.getElementById('admin-modal-title').textContent = isEdit ? '✏️ Edit Car Issue' : '⚠️ Add Car Issue';
    document.getElementById('admin-modal-body').innerHTML = `
        <div class="form-group"><label>Problem Name</label><input type="text" id="modal-input" class="glass-input" value="${problemName || ''}" /></div>
        <div class="form-group"><label>Category</label><input type="text" id="modal-category" class="glass-input" value="${category || ''}" /></div>
        <div class="form-group"><label>Severity</label>
            <select id="modal-severity" class="glass-input">
                <option value="LOW" ${severity === 'LOW' ? 'selected' : ''}>Low</option>
                <option value="MEDIUM" ${severity === 'MEDIUM' ? 'selected' : ''}>Medium</option>
                <option value="HIGH" ${severity === 'HIGH' ? 'selected' : ''}>High</option>
                <option value="CRITICAL" ${severity === 'CRITICAL' ? 'selected' : ''}>Critical</option>
            </select>
        </div>
        <div style="display:flex;gap:0.75rem;margin-top:1.5rem;">
            <button class="btn-primary" onclick="${isEdit ? `updateCarIssue(${id})` : 'createCarIssue()'}" style="flex:1;">💾 Save</button>
            <button class="btn-secondary" onclick="closeAdminModal()" style="flex:1;">Cancel</button>
        </div>
    `;
    document.getElementById('admin-crud-modal').classList.add('active');
    document.body.style.overflow = 'hidden';
}

async function createCarIssue() {
    const problemName = document.getElementById('modal-input')?.value?.trim();
    const category = document.getElementById('modal-category')?.value?.trim();
    const severity = document.getElementById('modal-severity')?.value;
    if (!problemName) { showToast('Problem name required', 'error'); return; }
    try {
        await apiCall('/api/admin/car/problems', { method: 'POST', body: JSON.stringify({ problemName, category, severity }) });
        showToast('✅ Created', 'success'); closeAdminModal(); loadCarIssues();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function updateCarIssue(id) {
    const problemName = document.getElementById('modal-input')?.value?.trim();
    const category = document.getElementById('modal-category')?.value?.trim();
    const severity = document.getElementById('modal-severity')?.value;
    if (!problemName) { showToast('Problem name required', 'error'); return; }
    try {
        await apiCall(`/api/admin/car/problems/${id}`, { method: 'PUT', body: JSON.stringify({ problemName, category, severity }) });
        showToast('✅ Updated', 'success'); closeAdminModal(); loadCarIssues();
    } catch (e) { showToast(e.message || 'Failed', 'error'); }
}

async function deleteCarIssue(id) {
    if (!confirm('Delete this issue?')) return;
    try { await apiCall(`/api/admin/car/problems/${id}`, { method: 'DELETE' }); showToast('✅ Deleted', 'success'); loadCarIssues(); }
    catch (e) { showToast(e.message || 'Failed', 'error'); }
}

// =============================================================================
// MODAL
// =============================================================================
function closeAdminModal() {
    document.getElementById('admin-crud-modal').classList.remove('active');
    document.body.style.overflow = '';
}

// =============================================================================
// PAGINATION
// =============================================================================
function renderPagination(container, pageData, loadFn) {
    if (!pageData || !pageData.totalPages || pageData.totalPages <= 1) {
        container.innerHTML = '';
        return;
    }

    const current = pageData.number || 0;
    const total = pageData.totalPages;
    let html = '';

    if (current > 0) html += `<button class="btn-sm" onclick="(${loadFn})(${current - 1})">← Prev</button>`;

    for (let i = Math.max(0, current - 2); i < Math.min(total, current + 3); i++) {
        html += `<button class="btn-sm ${i === current ? 'btn-primary' : ''}" onclick="(${loadFn})(${i})">${i + 1}</button>`;
    }

    if (current < total - 1) html += `<button class="btn-sm" onclick="(${loadFn})(${current + 1})">Next →</button>`;

    container.innerHTML = html;
}

// =============================================================================
// REPORTS
// =============================================================================
async function exportReport(type) {
    try {
        let data, filename, csv;

        switch (type) {
            case 'bookings':
                data = await apiCall('/api/admin/bookings?page=0&size=10000');
                csv = 'ID,Customer,Mechanic,Vehicle,Date,Status,Created\n';
                (data.content || []).forEach(b => {
                    csv += `${b.id},"${b.user?.fullName || ''}","${b.mechanic?.shopName || ''}","${b.vehicleType || ''} ${b.vehicleModel || ''}",${b.bookingDate || ''},${b.status || ''},${b.createdAt || ''}\n`;
                });
                filename = 'bookings-report.csv';
                break;
            case 'mechanics':
                data = await apiCall('/api/admin/mechanics?page=0&size=10000');
                csv = 'ID,Shop,Owner,Phone,City,Rating,Verified\n';
                (data || []).forEach(m => {
                    csv += `${m.id},"${m.shopName || ''}","${m.ownerName || ''}","${m.phone || ''}","${m.city || ''}",${m.averageRating || 0},${m.verified || false}\n`;
                });
                filename = 'mechanics-report.csv';
                break;
            case 'users':
                data = await apiCall('/api/admin/users?page=0&size=10000');
                csv = 'ID,Name,Email,Phone,Role,Active,Created\n';
                (data.content || []).forEach(u => {
                    csv += `${u.id},"${u.fullName || ''}","${u.email || ''}","${u.phone || ''}","${(u.roles || []).join(';')}",${u.active || false},${u.createdAt || ''}\n`;
                });
                filename = 'users-report.csv';
                break;
            case 'reviews':
                data = await apiCall('/api/admin/reviews?page=0&size=10000');
                csv = 'ID,User,Mechanic,Rating,Comment,Date\n';
                (data.content || []).forEach(r => {
                    csv += `${r.id},"${r.user?.fullName || ''}","${r.mechanic?.shopName || ''}",${r.rating},"${(r.comment || '').replace(/"/g, '""')}",${r.createdAt || ''}\n`;
                });
                filename = 'reviews-report.csv';
                break;
            default:
                return;
        }

        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = filename;
        link.click();
        URL.revokeObjectURL(link.href);
        showToast(`📥 ${filename} downloaded`, 'success');
    } catch (e) {
        showToast('Failed to generate report', 'error');
    }
}

// =============================================================================
// THEME
// =============================================================================
function toggleTheme() {
    const body = document.body;
    const isDark = body.classList.contains('dark-mode');
    if (isDark) {
        body.classList.remove('dark-mode');
        body.classList.add('light-mode');
        localStorage.setItem('dashboard-theme', 'light');
    } else {
        body.classList.remove('light-mode');
        body.classList.add('dark-mode');
        localStorage.setItem('dashboard-theme', 'dark');
    }
    document.getElementById('theme-icon').textContent = isDark ? '☀️' : '🌙';
}

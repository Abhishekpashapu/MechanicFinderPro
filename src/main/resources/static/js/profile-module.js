/* =============================================================================
   MechanicFinderPro - User Profile Module
   Edit Profile, Saved Vehicles, Booking History, Favorite Mechanics, Settings
   ============================================================================= */

// =============================================================================
// PROFILE MODULE
// =============================================================================
const ProfileModule = (function () {
    'use strict';

    let currentTab = 'edit-profile';
    let userData = null;
    let vehicles = [];
    let favorites = [];
    let bookings = [];
    let settings = null;
    let bookingsPage = 0;
    let bookingsHasMore = true;

    // =========================================================================
    // SHOW / HIDE PROFILE SECTION
    // =========================================================================
    function showProfile() {
        const section = document.getElementById('profile-section');
        const main = document.querySelector('.dashboard-main');
        if (section) {
            // Hide main content, show profile
            main.style.display = 'none';
            section.style.display = 'block';
            loadProfile();
        }
    }

    function hideProfile() {
        const section = document.getElementById('profile-section');
        const main = document.querySelector('.dashboard-main');
        if (section) {
            section.style.display = 'none';
            main.style.display = 'block';
        }
    }

    // =========================================================================
    // LOAD PROFILE
    // =========================================================================
    async function loadProfile() {
        const loading = document.getElementById('profile-loading');
        const content = document.getElementById('profile-content');
        if (loading) loading.style.display = 'flex';
        if (content) content.style.display = 'none';

        try {
            userData = await apiCall('/api/profile');
            settings = await apiCall('/api/profile/settings');
            vehicles = await apiCall('/api/profile/vehicles');
            favorites = await apiCall('/api/profile/favorites');
            bookings = [];
            bookingsPage = 0;
            bookingsHasMore = true;
            await loadMoreBookings();

            if (loading) loading.style.display = 'none';
            if (content) content.style.display = 'block';

            renderProfile();
            switchTab('edit-profile');
        } catch (e) {
            if (loading) {
                loading.innerHTML = `
                    <div style="text-align:center;color:var(--text-muted);padding:3rem;">
                        <div style="font-size:3rem;margin-bottom:0.5rem;">😕</div>
                        <p>${e.message || 'Failed to load profile'}</p>
                        <button class="btn-primary" onclick="ProfileModule.showProfile()" style="margin-top:1rem;">Retry</button>
                    </div>
                `;
            }
        }
    }

    // =========================================================================
    // SWITCH TAB
    // =========================================================================
    function switchTab(tabName) {
        currentTab = tabName;
        document.querySelectorAll('.profile-tab').forEach(t => t.classList.remove('active'));
        document.querySelectorAll('.profile-tab-content').forEach(c => c.classList.remove('active'));

        const tab = document.querySelector(`.profile-tab[data-tab="${tabName}"]`);
        if (tab) tab.classList.add('active');

        const content = document.getElementById(`profile-${tabName}`);
        if (content) content.classList.add('active');

        // Render specific tab
        switch (tabName) {
            case 'edit-profile': renderEditProfile(); break;
            case 'vehicles': renderVehicles(); break;
            case 'bookings': renderBookings(); break;
            case 'favorites': renderFavorites(); break;
            case 'payments': PaymentModule.loadPayments(); break;
            case 'settings': renderSettings(); break;
        }
    }

    // =========================================================================
    // RENDER PROFILE HEADER
    // =========================================================================
    function renderProfile() {
        if (!userData) return;
        const header = document.getElementById('profile-header');
        if (!header) return;

        const initials = (userData.fullName || 'U').charAt(0).toUpperCase();
        const avatarUrl = userData.profilePictureUrl;

        header.innerHTML = `
            <div class="profile-avatar-section">
                ${avatarUrl
                    ? `<img src="${avatarUrl}" alt="Profile" class="profile-avatar-img" onerror="this.parentElement.innerHTML='<div class=profile-avatar>${initials}</div>'" />`
                    : `<div class="profile-avatar">${initials}</div>`}
                <div class="profile-info">
                    <h2>${escapeHtml(userData.fullName || 'User')}</h2>
                    <p>${escapeHtml(userData.email || '')}</p>
                    ${userData.bio ? `<p class="profile-bio">${escapeHtml(userData.bio)}</p>` : ''}
                </div>
            </div>
        `;
    }

    // =========================================================================
    // TAB: EDIT PROFILE
    // =========================================================================
    function renderEditProfile() {
        if (!userData) return;
        document.getElementById('ep-fullName').value = userData.fullName || '';
        document.getElementById('ep-email').value = userData.email || '';
        document.getElementById('ep-phone').value = userData.phone || '';
        document.getElementById('ep-address').value = userData.address || '';
        document.getElementById('ep-bio').value = userData.bio || '';
        document.getElementById('ep-picture-preview').src = userData.profilePictureUrl || '';
        document.getElementById('ep-picture-preview').style.display = userData.profilePictureUrl ? 'block' : 'none';
    }

    async function saveProfile() {
        const btn = document.getElementById('ep-save-btn');
        try {
            btn.disabled = true;
            btn.textContent = '⏳ Saving...';
            const updated = await apiCall('/api/profile', {
                method: 'PUT',
                body: JSON.stringify({
                    fullName: document.getElementById('ep-fullName').value.trim(),
                    phone: document.getElementById('ep-phone').value.trim(),
                    address: document.getElementById('ep-address').value.trim(),
                    bio: document.getElementById('ep-bio').value.trim()
                })
            });
            userData = updated;
            renderProfile();
            showToast('✅ Profile updated successfully', 'success');
        } catch (e) {
            showToast(e.message || 'Failed to update profile', 'error');
        } finally {
            btn.disabled = false;
            btn.textContent = '💾 Save Changes';
        }
    }

    function handleProfilePictureUpload(event) {
        const file = event.target.files[0];
        if (!file) return;

        const formData = new FormData();
        formData.append('file', file);

        fetch('/api/profile/picture', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${localStorage.getItem('jwt_token')}` },
            body: formData
        })
        .then(r => r.json())
        .then(data => {
            if (data.url) {
                document.getElementById('ep-picture-preview').src = data.url;
                document.getElementById('ep-picture-preview').style.display = 'block';
                userData.profilePictureUrl = data.url;
                renderProfile();
                showToast('✅ Profile picture updated', 'success');
            }
        })
        .catch(e => showToast('Failed to upload picture', 'error'));
    }

    async function changePassword() {
        const current = document.getElementById('ep-current-pw').value;
        const newPw = document.getElementById('ep-new-pw').value;
        const confirm = document.getElementById('ep-confirm-pw').value;

        if (!current || !newPw) {
            showToast('Please fill in all password fields', 'error');
            return;
        }
        if (newPw !== confirm) {
            showToast('New passwords do not match', 'error');
            return;
        }
        if (newPw.length < 6) {
            showToast('Password must be at least 6 characters', 'error');
            return;
        }

        try {
            await apiCall('/api/profile/change-password', {
                method: 'POST',
                body: JSON.stringify({ currentPassword: current, newPassword: newPw })
            });
            showToast('✅ Password changed successfully', 'success');
            document.getElementById('ep-current-pw').value = '';
            document.getElementById('ep-new-pw').value = '';
            document.getElementById('ep-confirm-pw').value = '';
        } catch (e) {
            showToast(e.message || 'Failed to change password', 'error');
        }
    }

    // =========================================================================
    // TAB: SAVED VEHICLES
    // =========================================================================
    function renderVehicles() {
        const list = document.getElementById('pv-list');
        if (!list) return;

        if (vehicles.length === 0) {
            list.innerHTML = `
                <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                    <div style="font-size:2.5rem;margin-bottom:0.5rem;">🚗</div>
                    <p>No vehicles saved yet. Add your first vehicle!</p>
                </div>
            `;
            return;
        }

        list.innerHTML = vehicles.map(v => `
            <div class="pv-card glass-light ${v.isPrimary ? 'pv-primary' : ''}">
                <div class="pv-icon">${v.vehicleType === 'BIKE' ? '🏍️' : '🚗'}</div>
                <div class="pv-info">
                    <div class="pv-name">${escapeHtml(v.companyName)} ${escapeHtml(v.modelName)}</div>
                    ${v.variantName ? `<div class="pv-variant">${escapeHtml(v.variantName)}</div>` : ''}
                    ${v.registrationNumber ? `<div class="pv-reg">📋 ${escapeHtml(v.registrationNumber)}</div>` : ''}
                    ${v.isPrimary ? '<span class="pv-primary-badge">⭐ Primary</span>' : ''}
                </div>
                <div class="pv-actions">
                    ${!v.isPrimary ? `<button class="btn-sm" onclick="ProfileModule.setPrimary(${v.id})" title="Set as primary">⭐</button>` : ''}
                    <button class="btn-sm" onclick="ProfileModule.editVehicle(${v.id})" title="Edit">✏️</button>
                    <button class="btn-sm btn-sm-danger" onclick="ProfileModule.deleteVehicle(${v.id})" title="Delete">🗑️</button>
                </div>
            </div>
        `).join('');
    }

    function showAddVehicle() {
        document.getElementById('pv-modal-title').textContent = 'Add Vehicle';
        document.getElementById('pv-id').value = '';
        document.getElementById('pv-type').value = 'CAR';
        document.getElementById('pv-company').value = '';
        document.getElementById('pv-model').value = '';
        document.getElementById('pv-variant').value = '';
        document.getElementById('pv-reg').value = '';
        document.getElementById('pv-primary').checked = false;
        document.getElementById('pv-modal').classList.add('active');
    }

    function editVehicle(id) {
        const v = vehicles.find(x => x.id === id);
        if (!v) return;
        document.getElementById('pv-modal-title').textContent = 'Edit Vehicle';
        document.getElementById('pv-id').value = v.id;
        document.getElementById('pv-type').value = v.vehicleType;
        document.getElementById('pv-company').value = v.companyName;
        document.getElementById('pv-model').value = v.modelName;
        document.getElementById('pv-variant').value = v.variantName || '';
        document.getElementById('pv-reg').value = v.registrationNumber || '';
        document.getElementById('pv-primary').checked = v.isPrimary;
        document.getElementById('pv-modal').classList.add('active');
    }

    function closeVehicleModal() {
        document.getElementById('pv-modal').classList.remove('active');
    }

    async function saveVehicle() {
        const id = document.getElementById('pv-id').value;
        const dto = {
            vehicleType: document.getElementById('pv-type').value,
            companyName: document.getElementById('pv-company').value.trim(),
            modelName: document.getElementById('pv-model').value.trim(),
            variantName: document.getElementById('pv-variant').value.trim(),
            registrationNumber: document.getElementById('pv-reg').value.trim(),
            isPrimary: document.getElementById('pv-primary').checked
        };

        if (!dto.companyName || !dto.modelName) {
            showToast('Company and model are required', 'error');
            return;
        }

        try {
            if (id) {
                await apiCall(`/api/profile/vehicles/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
                showToast('✅ Vehicle updated', 'success');
            } else {
                await apiCall('/api/profile/vehicles', { method: 'POST', body: JSON.stringify(dto) });
                showToast('✅ Vehicle added', 'success');
            }
            closeVehicleModal();
            vehicles = await apiCall('/api/profile/vehicles');
            renderVehicles();
        } catch (e) {
            showToast(e.message || 'Failed to save vehicle', 'error');
        }
    }

    async function deleteVehicle(id) {
        if (!confirm('Delete this vehicle?')) return;
        try {
            await apiCall(`/api/profile/vehicles/${id}`, { method: 'DELETE' });
            vehicles = await apiCall('/api/profile/vehicles');
            renderVehicles();
            showToast('🗑️ Vehicle deleted', 'info');
        } catch (e) {
            showToast(e.message || 'Failed to delete', 'error');
        }
    }

    async function setPrimary(id) {
        try {
            await apiCall(`/api/profile/vehicles/${id}/primary`, { method: 'PUT' });
            vehicles = await apiCall('/api/profile/vehicles');
            renderVehicles();
            showToast('⭐ Primary vehicle updated', 'success');
        } catch (e) {
            showToast(e.message || 'Failed to set primary', 'error');
        }
    }

    // =========================================================================
    // TAB: BOOKING HISTORY
    // =========================================================================
    async function loadMoreBookings() {
        if (!bookingsHasMore) return;
        try {
            const data = await apiCall(`/api/bookings?page=${bookingsPage}&size=10`);
            const newItems = data.content || [];
            bookings = bookings.concat(newItems);
            bookingsPage++;
            if (data.last) bookingsHasMore = false;
            renderBookings();
        } catch (e) {
            console.warn('Failed to load bookings', e);
        }
    }

    function renderBookings() {
        const list = document.getElementById('pb-list');
        if (!list) return;

        if (bookings.length === 0) {
            list.innerHTML = `
                <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                    <div style="font-size:2.5rem;margin-bottom:0.5rem;">📅</div>
                    <p>No bookings yet.</p>
                </div>
            `;
            return;
        }

        list.innerHTML = bookings.map(b => `
            <div class="pb-card glass-light">
                <div class="pb-header">
                    <span class="pb-shop">🔧 ${escapeHtml(b.mechanicShopName || 'Shop')}</span>
                    <span class="pb-status status-badge ${getBookingStatusClass(b.status)}">${b.status}</span>
                </div>
                <div class="pb-details">
                    <span>📅 ${b.bookingDate || '—'}</span>
                    ${b.vehicleModel ? `<span>🚗 ${escapeHtml(b.vehicleModel)}</span>` : ''}
                    ${b.vehicleNumber ? `<span>📋 ${escapeHtml(b.vehicleNumber)}</span>` : ''}
                </div>
                ${b.description ? `<div class="pb-desc">${escapeHtml(b.description)}</div>` : ''}
                <div class="pb-footer">
                    <span class="pb-date">${b.createdAt ? formatDate(b.createdAt) : ''}</span>
                    <div style="display:flex;gap:0.5rem;">
                        ${b.status === 'PENDING' ? `<button class="btn-sm btn-sm-danger" onclick="ProfileModule.cancelBooking(${b.id})">Cancel</button>` : ''}
                        ${['PENDING', 'CONFIRMED'].includes(b.status) && !b.paid ? `
                            <button class="btn-sm btn-sm-primary" onclick="PaymentModule.openPaymentModal(${b.id}, ${b.cost || 0}, '${escapeHtml(b.mechanicShopName || 'Shop')}')">💳 Pay</button>
                        ` : ''}
                        ${b.paid ? `<span class="btn-sm" style="cursor:default;opacity:0.7;background:rgba(0,230,118,0.15);color:#00E676;">✅ Paid</span>` : ''}
                    </div>
                </div>
            </div>
        `).join('');

        if (bookingsHasMore) {
            const btn = document.createElement('button');
            btn.className = 'btn-primary';
            btn.textContent = '📄 Load More';
            btn.style.margin = '1rem auto 0';
            btn.style.display = 'block';
            btn.onclick = loadMoreBookings;
            list.appendChild(btn);
        }
    }

    async function cancelBooking(id) {
        if (!confirm('Cancel this booking?')) return;
        try {
            await apiCall(`/api/bookings/${id}`, { method: 'DELETE' });
            // Reload from current page
            bookings = [];
            bookingsPage = 0;
            bookingsHasMore = true;
            await loadMoreBookings();
            showToast('✅ Booking cancelled', 'info');
        } catch (e) {
            showToast(e.message || 'Failed to cancel', 'error');
        }
    }

    function getBookingStatusClass(status) {
        const map = {
            'PENDING': 'status-pending',
            'CONFIRMED': 'status-active',
            'IN_PROGRESS': 'status-pending',
            'COMPLETED': 'status-active',
            'CANCELLED': 'status-inactive'
        };
        return map[status] || '';
    }

    // =========================================================================
    // TAB: FAVORITE MECHANICS
    // =========================================================================
    function renderFavorites() {
        const list = document.getElementById('pf-list');
        if (!list) return;

        if (favorites.length === 0) {
            list.innerHTML = `
                <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                    <div style="font-size:2.5rem;margin-bottom:0.5rem;">❤️</div>
                    <p>No favorite mechanics yet. Browse mechanics and add your favorites!</p>
                </div>
            `;
            return;
        }

        list.innerHTML = favorites.map(f => `
            <div class="pf-card glass-light">
                <div class="pf-icon">${f.mechanicShopName ? f.mechanicShopName.charAt(0).toUpperCase() : '🔧'}</div>
                <div class="pf-info">
                    <div class="pf-name">${escapeHtml(f.mechanicShopName || 'Shop')}</div>
                    <div class="pf-meta">${escapeHtml(f.mechanicSpecialty || 'General')} • ${escapeHtml(f.mechanicCity || '')}</div>
                    <div class="pf-rating">⭐ ${f.mechanicRating ? f.mechanicRating.toFixed(1) : '—'} (${f.mechanicTotalReviews || 0} reviews)</div>
                </div>
                <div class="pf-actions">
                    <button class="btn-sm" onclick="window.location.href='/mechanic/${f.mechanicId}'" title="View">👁️</button>
                    <button class="btn-sm btn-sm-danger" onclick="ProfileModule.removeFavorite(${f.mechanicId})" title="Remove">❤️</button>
                </div>
            </div>
        `).join('');
    }

    async function removeFavorite(mechanicId) {
        try {
            await apiCall(`/api/profile/favorites/${mechanicId}`, { method: 'DELETE' });
            favorites = await apiCall('/api/profile/favorites');
            renderFavorites();
            showToast('❤️ Removed from favorites', 'info');
        } catch (e) {
            showToast(e.message || 'Failed to remove', 'error');
        }
    }

    // =========================================================================
    // TAB: SETTINGS
    // =========================================================================
    function renderSettings() {
        if (!settings) return;
        document.getElementById('ps-theme').value = settings.theme || 'DARK';
        document.getElementById('ps-language').value = settings.language || 'en';
        document.getElementById('ps-email').checked = settings.emailNotifications !== false;
        document.getElementById('ps-sms').checked = settings.smsNotifications !== false;
        document.getElementById('ps-push').checked = settings.pushNotifications !== false;
        document.getElementById('ps-reminders').checked = settings.bookingReminders !== false;
    }

    async function saveSettings() {
        const btn = document.getElementById('ps-save-btn');
        try {
            btn.disabled = true;
            btn.textContent = '⏳ Saving...';
            const dto = {
                theme: document.getElementById('ps-theme').value,
                language: document.getElementById('ps-language').value,
                emailNotifications: document.getElementById('ps-email').checked,
                smsNotifications: document.getElementById('ps-sms').checked,
                pushNotifications: document.getElementById('ps-push').checked,
                bookingReminders: document.getElementById('ps-reminders').checked
            };
            settings = await apiCall('/api/profile/settings', {
                method: 'PUT',
                body: JSON.stringify(dto)
            });
            showToast('✅ Settings saved', 'success');
        } catch (e) {
            showToast(e.message || 'Failed to save settings', 'error');
        } finally {
            btn.disabled = false;
            btn.textContent = '💾 Save Settings';
        }
    }

    // =========================================================================
    // UTILITY
    // =========================================================================
    function escapeHtml(str) {
        if (!str) return '';
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function formatDate(dateStr) {
        if (!dateStr) return '';
        const d = new Date(dateStr);
        return d.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
    }

    // =========================================================================
    // PUBLIC API
    // =========================================================================
    return {
        showProfile,
        hideProfile,
        switchTab,
        saveProfile,
        handleProfilePictureUpload,
        changePassword,
        showAddVehicle,
        editVehicle,
        closeVehicleModal,
        saveVehicle,
        deleteVehicle,
        setPrimary,
        loadMoreBookings,
        cancelBooking,
        removeFavorite,
        saveSettings
    };
})();

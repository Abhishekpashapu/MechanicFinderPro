/* =============================================================================
   MechanicFinderPro - Dashboard JavaScript
   ============================================================================= */

// =============================================================================
// Theme State
// =============================================================================
const ThemeState = {
    current: localStorage.getItem('dashboard-theme') || 'dark',

    init() {
        this.apply(this.current);
    },

    toggle() {
        this.current = this.current === 'dark' ? 'light' : 'dark';
        localStorage.setItem('dashboard-theme', this.current);
        this.apply(this.current);
        updateThemeIcon();
    },

    apply(theme) {
        const body = document.body;
        if (theme === 'light') {
            body.classList.remove('dark-mode');
            body.classList.add('light-mode');
        } else {
            body.classList.remove('light-mode');
            body.classList.add('dark-mode');
        }
    }
};

// =============================================================================
// Dashboard Initialization
// =============================================================================
document.addEventListener('DOMContentLoaded', () => {
    // Check authentication
    if (!AppState.isAuthenticated) {
        window.location.href = '/';
        return;
    }

    // Init theme
    ThemeState.init();

    // Load user data
    loadDashboardUser();

    // Detect location
    detectLocation();

    // Load popular mechanics
    loadPopularMechanics();

    // Update greeting
    updateGreeting();

    // Init mobile menu
    initDashboardMobileMenu();

    // Keyboard shortcut: Enter on search
    const searchInput = $('#vehicle-search-input');
    if (searchInput) {
        searchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') handleVehicleSearch();
        });
    }

    // Animate cards on scroll
    initDashboardAnimations();

    // Init Google Maps module (will wait for location detection)
    initMapModule();

    // Init Bike Module (wizard)
    initBikeModule();

    // Init Bike Admin Panel (if admin)
    if (AppState.user?.role === 'ADMIN') {
        const adminPanel = $('#bike-admin-panel');
        if (adminPanel) adminPanel.style.display = 'block';
        initBikeAdmin();
    }

    // Init Car Module (wizard)
    initCarModule();

    // Init Car Admin Panel (if admin)
    if (AppState.user?.role === 'ADMIN') {
        const adminPanel = $('#car-admin-panel');
        if (adminPanel) adminPanel.style.display = 'block';
        initCarAdmin();
    }

    console.log('%c Dashboard Loaded ', 'background: #6C63FF; color: white; padding: 4px 8px; border-radius: 4px;');
});

// =============================================================================
// Load Dashboard User Info
// =============================================================================
async function loadDashboardUser() {
    const nameEl = $('#welcome-name');
    const avatarEl = $('#welcome-avatar');
    const userNameEl = $('#dashboard-user-name');
    const greetingEl = $('#welcome-greeting');
    const subtitleEl = $('#welcome-subtitle');

    if (!AppState.user) {
        try {
            const user = await API.getCurrentUser();
            AppState.user = user;
            localStorage.setItem('user', JSON.stringify(user));
        } catch (e) {
            // ignore
        }
    }

    const user = AppState.user;
    if (user) {
        const firstName = user.fullName ? user.fullName.split(' ')[0] : 'there';
        if (nameEl) nameEl.textContent = `${firstName}! 👋`;
        if (avatarEl) avatarEl.textContent = user.fullName ? user.fullName.charAt(0).toUpperCase() : '👤';
        if (userNameEl) userNameEl.innerHTML = `👋 ${firstName}`;
        if (subtitleEl) subtitleEl.textContent = 'Ready to find a mechanic today?';
    }
}

// =============================================================================
// Dynamic Greeting
// =============================================================================
function updateGreeting() {
    const greetingEl = $('#welcome-greeting');
    if (!greetingEl) return;

    const hour = new Date().getHours();
    let greeting;
    if (hour < 12) greeting = '🌅 Good Morning!';
    else if (hour < 17) greeting = '☀️ Good Afternoon!';
    else if (hour < 21) greeting = '🌆 Good Evening!';
    else greeting = '🌙 Good Night!';

    greetingEl.textContent = greeting;
}

// =============================================================================
// Location Detection
// =============================================================================
let currentLocation = {
    lat: null,
    lng: null,
    city: 'Detecting...',
    state: ''
};
// Expose globally so maps.js can access it
window.currentLocation = currentLocation;

function detectLocation() {
    const locName = $('#location-name');
    const locCoords = $('#location-coords');
    const locTime = $('#location-time');

    if (!navigator.geolocation) {
        if (locName) locName.textContent = '📍 Location not available';
        if (locCoords) locCoords.textContent = 'Enable location services in your browser';
        return;
    }

    navigator.geolocation.getCurrentPosition(
        async (position) => {
            currentLocation.lat = position.coords.latitude;
            currentLocation.lng = position.coords.longitude;
            // Keep global reference in sync
            window.currentLocation = currentLocation;

            if (locCoords) {
                locCoords.textContent = `${currentLocation.lat.toFixed(4)}°N, ${currentLocation.lng.toFixed(4)}°E`;
            }

            // Update time
            if (locTime) {
                locTime.textContent = `Updated: ${new Date().toLocaleTimeString()}`;
            }

            // Update map location name
            const mapLocName = $('#map-location-name');
            if (mapLocName) {
                mapLocName.textContent = `${currentLocation.lat.toFixed(4)}°, ${currentLocation.lng.toFixed(4)}°`;
            }

            // Reverse geocode using a free service
            try {
                const response = await fetch(
                    `https://nominatim.openstreetmap.org/reverse?format=json&lat=${currentLocation.lat}&lon=${currentLocation.lng}&addressdetails=1`
                );
                const data = await response.json();
                if (data && data.address) {
                    const city = data.address.city || data.address.town || data.address.village || data.address.county || 'Unknown';
                    const state = data.address.state || '';
                    const country = data.address.country || '';
                    currentLocation.city = city;
                    currentLocation.state = state;

                    if (locName) {
                        locName.innerHTML = `📍 ${city}, ${state}`;
                        locName.style.color = 'var(--text-light)';
                    }

                    // Update map location name with city
                    if (mapLocName) {
                        mapLocName.textContent = `${city}, ${state}`;
                    }
                }
            } catch (e) {
                if (locName) {
                    locName.textContent = `📍 ${currentLocation.lat.toFixed(2)}°, ${currentLocation.lng.toFixed(2)}°`;
                    locName.style.color = 'var(--text-light)';
                }
            }

            // Refresh map if already initialized
            if (window.MAPS_CONFIG && MAPS_CONFIG.map) {
                MAPS_CONFIG.userLocation = { lat: currentLocation.lat, lng: currentLocation.lng };
                recenterMap();
                await findNearbyMechanicsOnMap();
            }
        },
        (error) => {
            if (locName) locName.textContent = '📍 Location access denied';
            if (locCoords) locCoords.textContent = 'Please allow location access in browser settings';
        },
        { enableHighAccuracy: true, timeout: 10000 }
    );
}

function refreshLocation() {
    const btn = event?.target?.closest?.('.btn-location') || document.querySelector('.btn-location');
    if (btn) {
        btn.innerHTML = '<span class="loader" style="width:14px;height:14px;border-width:2px;"></span> Detecting...';
        setTimeout(() => {
            btn.innerHTML = '<span>🔄</span> Refresh';
        }, 3000);
    }
    detectLocation();
}

function searchNearby() {
    if (currentLocation.lat && currentLocation.lng) {
        window.location.href = `/#mechanics-section?lat=${currentLocation.lat}&lng=${currentLocation.lng}`;
    } else {
        showToast('Please enable location to search nearby', 'info');
    }
}

// =============================================================================
// Vehicle Selection
// =============================================================================
let selectedVehicle = localStorage.getItem('selectedVehicle') || null;

function selectVehicle(type) {
    selectedVehicle = type;
    localStorage.setItem('selectedVehicle', type);

    // Update UI
    const bikeCard = $('#vehicle-bike');
    const carCard = $('#vehicle-car');
    const bikeBtn = $('#btn-select-bike');
    const carBtn = $('#btn-select-car');
    const bikeBadge = $('#badge-bike');
    const carBadge = $('#badge-car');

    if (type === 'bike') {
        bikeCard?.classList.add('selected');
        carCard?.classList.remove('selected');
        if (bikeBtn) bikeBtn.innerHTML = '<span>✓ Selected</span>';
        if (carBtn) carBtn.innerHTML = '<span>Select Car</span><span class="btn-arrow">→</span>';
        if (bikeBadge) bikeBadge.style.display = 'flex';
        if (carBadge) carBadge.style.display = 'none';
        showToast('🏍️ Bike selected! Search for two-wheeler services.', 'success');
    } else {
        carCard?.classList.add('selected');
        bikeCard?.classList.remove('selected');
        if (carBtn) carBtn.innerHTML = '<span>✓ Selected</span>';
        if (bikeBtn) bikeBtn.innerHTML = '<span>Select Bike</span><span class="btn-arrow">→</span>';
        if (carBadge) carBadge.style.display = 'flex';
        if (bikeBadge) bikeBadge.style.display = 'none';
        showToast('🚗 Car selected! Search for car services.', 'success');
    }
}

function handleVehicleSearch() {
    const input = $('#vehicle-search-input');
    if (!input) return;

    const query = input.value.trim();
    if (!query) {
        showToast('Please enter a service you need', 'info');
        input.focus();
        return;
    }

    const vehicleType = selectedVehicle || 'car';
    showToast(`🔍 Searching for "${query}" for ${vehicleType}s...`, 'info');

    // Redirect to mechanics section with search params
    window.location.href = `/#mechanics-section?search=${encodeURIComponent(query)}&vehicle=${vehicleType}`;
}

// =============================================================================
// Load Popular Mechanics
// =============================================================================
async function loadPopularMechanics() {
    const grid = $('#dashboard-mechanics-grid');
    if (!grid) return;

    try {
        const data = await API.getTopRated(4);
        if (data && data.length > 0) {
            renderMechanics(data, 'dashboard-mechanics-grid');
        } else {
            grid.innerHTML = `
                <div class="glass-light" style="grid-column: 1/-1; padding: 2rem; text-align: center;">
                    <p style="color: var(--text-muted);">No mechanics available yet.</p>
                </div>
            `;
        }
    } catch (error) {
        grid.innerHTML = `
            <div class="glass-light" style="grid-column: 1/-1; padding: 2rem; text-align: center;">
                <p style="color: var(--text-muted);">Unable to load mechanics. Please try again.</p>
            </div>
        `;
    }
}

// =============================================================================
// Theme Toggle
// =============================================================================
function toggleTheme() {
    ThemeState.toggle();
}

function updateThemeIcon() {
    const icon = $('#theme-icon');
    if (icon) {
        icon.textContent = ThemeState.current === 'dark' ? '🌙' : '☀️';
    }
}

// =============================================================================
// Dashboard Logout
// =============================================================================
async function handleDashboardLogout() {
    try {
        await API.logout();
    } catch (e) { /* ignore */ }

    AppState.clearAuth();
    localStorage.removeItem('selectedVehicle');
    localStorage.removeItem('dashboard-theme');
    if (window.NotificationClient) {
        NotificationClient.logout();
    }
    showToast('Logged out successfully', 'info');
    setTimeout(() => {
        window.location.href = '/';
    }, 800);
}

// =============================================================================
// Profile Modal
// =============================================================================
async function showProfile() {
    if (!AppState.isAuthenticated) {
        showToast('Please login to view profile', 'info');
        return;
    }

    // Create modal if it doesn't exist
    let modal = $('#profile-modal');
    if (!modal) {
        const div = document.createElement('div');
        div.className = 'modal-overlay';
        div.id = 'profile-modal';
        document.body.appendChild(div);
        modal = div;
    }

    // Fetch fresh user data
    let user = AppState.user;
    try {
        user = await apiCall('/api/profile');
        AppState.user = user;
        localStorage.setItem('user', JSON.stringify(user));
    } catch (e) {
        // Use cached user
    }

    modal.innerHTML = `
        <div class="modal glass" style="max-width:550px;">
            <button class="modal-close" onclick="closeProfileModal()">✕</button>
            <div style="text-align:center;margin-bottom:1.5rem;">
                <div style="font-size:3rem;margin-bottom:0.5rem;">👤</div>
                <h2>My Profile</h2>
                <p style="color:var(--text-muted);font-size:0.9rem;">Manage your account information</p>
            </div>

            <!-- Profile Form -->
            <div class="profile-form" id="profile-form-content">
                <div class="form-group">
                    <label>Full Name</label>
                    <input type="text" id="pf-name" class="glass-input" value="${escapeHtml(user?.fullName || '')}" />
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" class="glass-input" value="${escapeHtml(user?.email || '')}" disabled style="opacity:0.6;" />
                </div>
                <div class="form-group">
                    <label>Phone</label>
                    <input type="text" id="pf-phone" class="glass-input" value="${escapeHtml(user?.phone || '')}" />
                </div>
                <div class="form-group">
                    <label>Address</label>
                    <textarea id="pf-address" class="glass-input" rows="2">${escapeHtml(user?.address || '')}</textarea>
                </div>
                <div class="form-group">
                    <label>Member Since</label>
                    <input type="text" class="glass-input" value="${user?.createdAt ? new Date(user.createdAt).toLocaleDateString('en-IN', { year: 'numeric', month: 'long', day: 'numeric' }) : 'N/A'}" disabled style="opacity:0.6;" />
                </div>
                <div class="form-group">
                    <label>Role</label>
                    <input type="text" class="glass-input" value="${(user?.roles || []).join(', ').replace('ROLE_', '')}" disabled style="opacity:0.6;" />
                </div>

                <div style="display:flex;gap:1rem;margin-top:1.5rem;">
                    <button class="btn-primary" onclick="saveProfile()" style="flex:1;">
                        💾 Save Changes
                    </button>
                    <button class="btn-secondary" onclick="closeProfileModal()" style="flex:1;">
                        Cancel
                    </button>
                </div>

                <div style="margin-top:1.5rem;padding-top:1.5rem;border-top:1px solid rgba(255,255,255,0.1);">
                    <h4 style="margin-bottom:0.75rem;">🔒 Change Password</h4>
                    <div class="form-group">
                        <label>Current Password</label>
                        <input type="password" id="pf-current-pw" class="glass-input" placeholder="Enter current password" />
                    </div>
                    <div class="form-group">
                        <label>New Password</label>
                        <input type="password" id="pf-new-pw" class="glass-input" placeholder="Enter new password (min 6 chars)" />
                    </div>
                    <button class="btn-primary" onclick="changeProfilePassword()" style="width:100%;">
                        🔑 Update Password
                    </button>
                </div>
            </div>
        </div>
    `;

    modal.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function closeProfileModal() {
    const modal = $('#profile-modal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

async function saveProfile() {
    const name = $('#pf-name')?.value?.trim();
    const phone = $('#pf-phone')?.value?.trim();
    const address = $('#pf-address')?.value?.trim();

    if (!name) {
        showToast('Name is required', 'error');
        return;
    }

    try {
        const updated = await apiCall('/api/profile', {
            method: 'PUT',
            body: JSON.stringify({ fullName: name, phone, address })
        });
        AppState.user = updated;
        localStorage.setItem('user', JSON.stringify(updated));

        // Update dashboard display
        const nameEl = $('#welcome-name');
        const avatarEl = $('#welcome-avatar');
        const userNameEl = $('#dashboard-user-name');
        if (nameEl) nameEl.textContent = `${updated.fullName.split(' ')[0]}! 👋`;
        if (avatarEl) avatarEl.textContent = updated.fullName.charAt(0).toUpperCase();
        if (userNameEl) userNameEl.innerHTML = `👋 ${updated.fullName.split(' ')[0]}`;

        showToast('✅ Profile updated successfully!', 'success');
        closeProfileModal();
    } catch (error) {
        showToast(error.message || 'Failed to update profile', 'error');
    }
}

async function changeProfilePassword() {
    const currentPw = $('#pf-current-pw')?.value;
    const newPw = $('#pf-new-pw')?.value;

    if (!currentPw || !newPw) {
        showToast('Please fill in both password fields', 'error');
        return;
    }
    if (newPw.length < 6) {
        showToast('New password must be at least 6 characters', 'error');
        return;
    }

    try {
        await apiCall('/api/profile/change-password', {
            method: 'POST',
            body: JSON.stringify({ currentPassword: currentPw, newPassword: newPw })
        });
        showToast('✅ Password changed successfully!', 'success');
        $('#pf-current-pw').value = '';
        $('#pf-new-pw').value = '';
    } catch (error) {
        showToast(error.message || 'Failed to change password', 'error');
    }
}

// =============================================================================
// Bookings Modal
// =============================================================================
async function showMyBookings() {
    if (!AppState.isAuthenticated) {
        showToast('Please login to view bookings', 'info');
        return;
    }

    // Create modal if it doesn't exist
    let modal = $('#bookings-modal');
    if (!modal) {
        const div = document.createElement('div');
        div.className = 'modal-overlay';
        div.id = 'bookings-modal';
        document.body.appendChild(div);
        modal = div;
    }

    modal.innerHTML = `
        <div class="modal glass" style="max-width:700px;max-height:80vh;overflow-y:auto;">
            <button class="modal-close" onclick="closeBookingsModal()">✕</button>
            <div style="text-align:center;margin-bottom:1.5rem;">
                <div style="font-size:3rem;margin-bottom:0.5rem;">📅</div>
                <h2>My Bookings</h2>
                <p style="color:var(--text-muted);font-size:0.9rem;">View and manage your service appointments</p>
            </div>
            <div id="bookings-list-content">
                <div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading bookings...</p></div>
            </div>
        </div>
    `;

    modal.classList.add('active');
    document.body.style.overflow = 'hidden';

    // Load bookings
    await loadUserBookings();
}

function closeBookingsModal() {
    const modal = $('#bookings-modal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

async function loadUserBookings() {
    const content = $('#bookings-list-content');
    if (!content) return;

    try {
        const data = await apiCall('/api/bookings?page=0&size=20');
        const bookings = data?.content || data || [];

        const statusColors = {
            PENDING: '#FFD600',
            CONFIRMED: '#6C63FF',
            IN_PROGRESS: '#00D2FF',
            COMPLETED: '#00E676',
            CANCELLED: '#FF6584'
        };

        if (!bookings || bookings.length === 0) {
            content.innerHTML = `
                <div style="text-align:center;padding:2rem;">
                    <div style="font-size:3rem;margin-bottom:1rem;">📭</div>
                    <h3>No Bookings Yet</h3>
                    <p style="color:var(--text-muted);">You haven't made any service bookings yet.</p>
                    <button class="btn-primary" onclick="closeBookingsModal()" style="margin-top:1rem;">
                        Close
                    </button>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="bookings-list">
                ${bookings.map(b => `
                    <div class="booking-card glass" style="padding:1rem;margin-bottom:0.75rem;">
                        <div style="display:flex;justify-content:space-between;align-items:start;flex-wrap:wrap;gap:0.5rem;">
                            <div>
                                <div style="font-weight:600;font-size:1rem;">${b.vehicleType || 'Vehicle'} Service</div>
                                <div style="color:var(--text-muted);font-size:0.85rem;">
                                    ${b.mechanicShopName || 'Mechanic'} ${b.mechanicCity ? '• ' + b.mechanicCity : ''}
                                </div>
                                ${b.vehicleModel ? `<div style="color:var(--text-muted);font-size:0.8rem;">${b.vehicleModel} ${b.vehicleNumber ? '• ' + b.vehicleNumber : ''}</div>` : ''}
                                ${b.description ? `<div style="color:var(--text-muted);font-size:0.85rem;margin-top:0.25rem;">${b.description}</div>` : ''}
                            </div>
                            <div style="text-align:right;">
                                <span class="status-badge" style="background:${statusColors[b.status] || '#666'};color:#000;padding:0.2rem 0.6rem;border-radius:4px;font-size:0.75rem;font-weight:600;">
                                    ${b.status || 'PENDING'}
                                </span>
                                <div style="color:var(--text-muted);font-size:0.75rem;margin-top:0.25rem;">
                                    ${b.createdAt ? new Date(b.createdAt).toLocaleDateString('en-IN') : ''}
                                </div>
                            </div>
                        </div>
                        ${b.status === 'PENDING' ? `
                            <div style="margin-top:0.75rem;padding-top:0.75rem;border-top:1px solid rgba(255,255,255,0.08);text-align:right;">
                                <button class="btn-sm btn-sm-danger" onclick="cancelBooking(${b.id})">
                                    Cancel Booking
                                </button>
                            </div>
                        ` : ''}
                    </div>
                `).join('')}
            </div>
        `;
    } catch (error) {
        content.innerHTML = `
            <div style="text-align:center;padding:2rem;">
                <p style="color:var(--text-muted);">Unable to load bookings. ${error.message}</p>
                <button class="btn-secondary" onclick="loadUserBookings()" style="margin-top:0.5rem;">Retry</button>
            </div>
        `;
    }
}

async function cancelBooking(id) {
    if (!confirm('Are you sure you want to cancel this booking?')) return;
    try {
        await apiCall(`/api/bookings/${id}`, { method: 'DELETE' });
        showToast('✅ Booking cancelled', 'success');
        loadUserBookings();
    } catch (error) {
        showToast(error.message || 'Failed to cancel booking', 'error');
    }
}

// =============================================================================
// Utility: Escape HTML
// =============================================================================
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

// =============================================================================
// Dashboard Mobile Menu
// =============================================================================
function initDashboardMobileMenu() {
    const toggle = $('#dashboard-menu-toggle');
    const navLinks = $('#dashboard-nav-links');
    const navCta = $('#dashboard-nav-cta');

    if (!toggle) return;

    toggle.addEventListener('click', () => {
        toggle.classList.toggle('active');
        navLinks?.classList.toggle('active');
        navCta?.classList.toggle('active');
    });
}

// =============================================================================
// Scroll Animations for Dashboard
// =============================================================================
function initDashboardAnimations() {
    const elements = document.querySelectorAll('.fade-in-visible');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
            }
        });
    }, { threshold: 0.1 });

    elements.forEach(el => observer.observe(el));

    // Make already visible elements visible immediately
    elements.forEach(el => {
        const rect = el.getBoundingClientRect();
        if (rect.top < window.innerHeight) {
            el.classList.add('visible');
        }
    });
}

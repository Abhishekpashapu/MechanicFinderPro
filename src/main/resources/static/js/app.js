/* =============================================================================
   MechanicFinderPro - Application JavaScript
   ============================================================================= */

const API_BASE = '';

// =============================================================================
// State Management
// =============================================================================
const AppState = {
    token: localStorage.getItem('token'),
    refreshToken: localStorage.getItem('refreshToken'),
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    isAuthenticated: !!localStorage.getItem('token'),
    rememberMe: localStorage.getItem('rememberMe') === 'true',

    setAuth(token, refreshToken, user, rememberMe = false) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
        this.isAuthenticated = true;
        this.rememberMe = rememberMe;
        localStorage.setItem('token', token);
        if (refreshToken) localStorage.setItem('refreshToken', refreshToken);
        localStorage.setItem('user', JSON.stringify(user));
        localStorage.setItem('rememberMe', rememberMe ? 'true' : 'false');
    },

    clearAuth() {
        this.token = null;
        this.refreshToken = null;
        this.user = null;
        this.isAuthenticated = false;
        this.rememberMe = false;
        localStorage.removeItem('token');
        localStorage.removeItem('refreshToken');
        localStorage.removeItem('user');
        localStorage.removeItem('rememberMe');
    },

    getStoredToken() {
        return this.token || localStorage.getItem('token');
    }
};

// OTP Session Data
let OtpSession = {
    phone: null,
    normalizedPhone: null,
    timerInterval: null,
    timerSeconds: 300, // 5 minutes
};

// =============================================================================
// Utility Functions
// =============================================================================
function $(selector) {
    return document.querySelector(selector);
}

function $$(selector) {
    return document.querySelectorAll(selector);
}

function showToast(message, type = 'info') {
    const container = $('#toast-container');
    if (!container) return;

    const icons = {
        success: '✓',
        error: '✗',
        info: 'ℹ'
    };

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span>${icons[type] || 'ℹ'}</span><span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('fade-out');
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}

async function apiCall(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };

    const token = AppState.getStoredToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    try {
        const response = await fetch(`${API_BASE}${url}`, {
            ...options,
            headers
        });

        if (response.status === 204) return null;

        const data = await response.json();

        if (!response.ok) {
            const errorMsg = data.message || data.error || 'Request failed';
            throw new Error(errorMsg);
        }

        return data;
    } catch (error) {
        if (error.message.includes('Failed to fetch') || error.message.includes('NetworkError')) {
            throw new Error('Unable to connect to server. Please try again.');
        }
        throw error;
    }
}

/**
 * Normalize phone to E.164 format.
 */
function normalizePhone(phone) {
    if (!phone) return '';
    let cleaned = phone.trim().replace(/[^+\d]/g, '');
    if (cleaned.startsWith('+')) return cleaned;
    if (cleaned.startsWith('00')) return '+' + cleaned.substring(2);
    return '+91' + cleaned;
}

/**
 * Mask phone for display: +919876****10
 */
function maskPhone(phone) {
    if (!phone || phone.length < 6) return phone;
    return phone.slice(0, phone.length - 4) + '****' + phone.slice(-2);
}

// =============================================================================
// API Functions
// =============================================================================
const API = {
    // Email Auth
    async login(email, password) {
        return apiCall('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });
    },

    async register(userData) {
        return apiCall('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify(userData)
        });
    },

    // Phone / OTP Auth
    async sendOtp(phone) {
        return apiCall('/api/auth/send-otp', {
            method: 'POST',
            body: JSON.stringify({ phone })
        });
    },

    async verifyOtp(phone, otp, rememberMe = false) {
        return apiCall('/api/auth/verify-otp', {
            method: 'POST',
            body: JSON.stringify({ phone, otp, rememberMe })
        });
    },

    async refreshToken(refreshToken) {
        return apiCall('/api/auth/refresh', {
            method: 'POST',
            body: JSON.stringify({ refreshToken })
        });
    },

    async logout() {
        return apiCall('/api/auth/logout', {
            method: 'POST'
        });
    },

    // User
    async getCurrentUser() {
        return apiCall('/api/auth/me');
    },

    // Mechanics
    async getMechanics(page = 0, size = 12) {
        return apiCall(`/api/mechanics?page=${page}&size=${size}`);
    },

    async searchMechanics(params) {
        const query = new URLSearchParams(params).toString();
        return apiCall(`/api/mechanics/search?${query}`);
    },

    async getTopRated(limit = 6) {
        return apiCall(`/api/mechanics/top-rated?limit=${limit}`);
    },

    // Bookings
    async createBooking(data) {
        return apiCall('/api/bookings', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    async getMyBookings(page = 0, size = 10) {
        return apiCall(`/api/bookings?page=${page}&size=${size}`);
    },

    async cancelBooking(id) {
        return apiCall(`/api/bookings/${id}`, { method: 'DELETE' });
    },

    // Reviews
    async getReviews(mechanicId, page = 0, size = 10) {
        return apiCall(`/api/mechanics/${mechanicId}/reviews?page=${page}&size=${size}`);
    },

    async createReview(mechanicId, data) {
        return apiCall(`/api/mechanics/${mechanicId}/reviews`, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }
};

// =============================================================================
// UI Rendering Functions
// =============================================================================
function renderMechanics(mechanics, containerId = 'mechanics-grid') {
    const container = $(`#${containerId}`);
    if (!container) return;

    if (!mechanics || mechanics.length === 0) {
        container.innerHTML = `
            <div class="glass-light" style="grid-column: 1/-1; padding: 3rem; text-align: center;">
                <p style="color: var(--text-muted); font-size: 1.1rem;">No mechanics found. Try a different search.</p>
            </div>
        `;
        return;
    }

    const colors = ['#6C63FF', '#FF6584', '#00D2FF', '#00C853', '#FFD600', '#FF6B35'];

    container.innerHTML = mechanics.map((mech, i) => `
        <div class="mechanic-card glass" onclick="showMechanicDetail(${mech.id})">
            <div class="mechanic-card-header">
                <div class="avatar-lg" style="background: linear-gradient(135deg, ${colors[i % colors.length]}, ${colors[(i + 1) % colors.length]});">
                    ${mech.shopName.charAt(0)}
                </div>
                <div class="info">
                    <div class="name">${mech.shopName}</div>
                    <div class="specialty">${mech.specialty || 'General Service'}</div>
                </div>
            </div>
            <p style="color: var(--text-muted); font-size: 0.85rem; margin-bottom: 1rem; line-height: 1.6;">
                ${mech.description || 'Expert mechanic service with quality guaranteed.'}
            </p>
            <div class="mechanic-card-body">
                <div class="detail">
                    <span>📍</span>
                    <span>${mech.city}, ${mech.state}</span>
                </div>
                <div class="rating-badge">
                    <span>⭐</span>
                    <span>${mech.averageRating.toFixed(1)}</span>
                </div>
            </div>
        </div>
    `).join('');
}

function showMechanicDetail(id) {
    const lat = currentLocation && currentLocation.lat ? currentLocation.lat : '';
    const lng = currentLocation && currentLocation.lng ? currentLocation.lng : '';
    let url = `/mechanic/${id}`;
    if (lat && lng) url += `?lat=${lat}&lng=${lng}`;
    window.location.href = url;
}

// =============================================================================
// AUTH MODAL - Tabbed Login (Email | Phone)
// =============================================================================
function openModal(mode = 'login') {
    const overlay = $('#auth-modal');
    if (!overlay) return;
    overlay.classList.add('active');
    document.body.style.overflow = 'hidden';
    showAuthForm(mode);
}

function closeModal() {
    const overlay = $('#auth-modal');
    if (!overlay) return;
    overlay.classList.remove('active');
    document.body.style.overflow = '';
}

function showAuthForm(mode) {
    const formContainer = $('#auth-form-container');
    if (!formContainer) return;

    // Check if first tab should be email or phone
    const activeTab = mode === 'phone-login' ? 'phone' : mode === 'register' ? 'register' : 'email';

    formContainer.innerHTML = `
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
            <h2 id="auth-modal-title">
                ${activeTab === 'register' ? 'Create Account' : 'Welcome Back'}
            </h2>
            <button class="modal-close" onclick="closeModal()">✕</button>
        </div>
        <p class="subtitle" id="auth-modal-subtitle">
            ${activeTab === 'register'
                ? 'Join MechanicFinderPro and find the best mechanics near you'
                : 'Login to book mechanics and manage your appointments'}
        </p>

        ${activeTab === 'register' ? `
        <div style="background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.1); border-radius: 0.6rem; padding: 0.6rem 0.8rem; margin-bottom: 1rem; font-size: 0.85rem; display: flex; align-items: center; gap: 0.5rem;">
            <span>🔑</span>
            <span>Already registered? <a onclick="showAuthForm('login')" style="color: var(--accent); font-weight: 600; cursor: pointer; text-decoration: underline;">Login here</a> instead.</span>
        </div>
        ` : ''}

        <!-- Tab Switcher -->
        <div class="auth-tabs" id="auth-tabs" style="${activeTab === 'register' ? 'display:none;' : ''}">
            <button class="auth-tab ${activeTab === 'email' ? 'active' : ''}" onclick="switchAuthTab('email')">
                <span class="tab-icon">📧</span> Email
            </button>
            <button class="auth-tab ${activeTab === 'phone' ? 'active' : ''}" onclick="switchAuthTab('phone')">
                <span class="tab-icon">📱</span> Phone
            </button>
        </div>

        <div id="auth-form-body">
            ${activeTab === 'register'
                ? getRegisterFormHTML()
                : activeTab === 'phone'
                    ? getPhoneLoginFormHTML()
                    : getEmailLoginFormHTML()
            }
        </div>
    `;
}

function switchAuthTab(tab) {
    // Update tab buttons
    $$('.auth-tab').forEach(btn => btn.classList.remove('active'));
    const tabs = $$('.auth-tab');
    if (tab === 'email') tabs[0].classList.add('active');
    else tabs[1].classList.add('active');

    // Update form body
    const formBody = $('#auth-form-body');
    if (!formBody) return;

    if (tab === 'email') {
        formBody.innerHTML = getEmailLoginFormHTML();
        $('#auth-modal-title').textContent = 'Welcome Back';
        $('#auth-modal-subtitle').textContent = 'Login to book mechanics and manage your appointments';
    } else {
        formBody.innerHTML = getPhoneLoginFormHTML();
        $('#auth-modal-title').textContent = 'Phone Login';
        $('#auth-modal-subtitle').textContent = 'Enter your phone number to receive an OTP';
    }
}

// =============================================================================
// Form HTML Generators
// =============================================================================
function getEmailLoginFormHTML() {
    return `
        <form id="login-form" onsubmit="handleLogin(event)">
            <div class="demo-notice" style="margin-bottom:1rem;padding:0.6rem;font-size:0.82rem;">
                <span>🔬</span>
                <span>Demo: <strong>user@mechanicfinder.com</strong> / <strong>user123</strong></span>
            </div>
            <div class="form-group">
                <label for="login-email">Email</label>
                <input type="email" id="login-email" placeholder="Enter your email" required>
                <span class="error-text"></span>
            </div>
            <div class="form-group">
                <label for="login-password">Password</label>
                <input type="password" id="login-password" placeholder="Enter your password" required>
                <span class="error-text"></span>
            </div>
            <button type="submit" class="btn-submit" id="login-btn">Login</button>
        </form>
        <p class="modal-footer-text">
            Don't have an account? <a onclick="showAuthForm('register')">Register</a>
        </p>
    `;
}

function getPhoneLoginFormHTML() {
    return `
        <form id="phone-login-form" onsubmit="handlePhoneLogin(event)">
            <div class="demo-notice" style="margin-bottom:1rem;padding:0.6rem;font-size:0.82rem;">
                <span>🔬</span>
                <span>Demo: Enter any phone → OTP: <strong>123456</strong></span>
            </div>
            <div class="form-group">
                <label for="phone-input">Phone Number</label>
                <div class="phone-input-group">
                    <div class="country-code">🇮🇳 +91</div>
                    <input type="tel" id="phone-input" placeholder="9876543210"
                           maxlength="10" inputmode="numeric" pattern="[0-9]*" required>
                </div>
                <span class="error-text"></span>
            </div>
            <button type="submit" class="btn-submit" id="send-otp-btn">
                <span id="send-otp-text">Send OTP</span>
            </button>
        </form>
        <p class="modal-footer-text">
            ${'Have an account? <a onclick="switchAuthTab(\'email\')">Login with Email</a>'}
        </p>
        <p class="modal-footer-text">
            New here? <a onclick="showAuthForm('register')">Create Account</a>
        </p>
    `;
}

function getRegisterFormHTML() {
    return `
        <form id="register-form" onsubmit="handleRegister(event)">
            <div style="background: rgba(255, 200, 0, 0.08); border: 1px solid rgba(255, 200, 0, 0.2); border-radius: 0.5rem; padding: 0.6rem 0.8rem; margin-bottom: 1rem; font-size: 0.82rem;">
                <span>🧪 Demo mode</span>
                <span style="display:block;margin-top:0.3rem;">Use <strong>any</strong> name, email &amp; password to create a test account right now. No confirmation needed.</span>
            </div>
            <div class="form-group">
                <label for="reg-name">Full Name</label>
                <input type="text" id="reg-name" placeholder="Enter your full name" required>
                <span class="error-text"></span>
            </div>
            <div class="form-group">
                <label for="reg-email">Email</label>
                <input type="email" id="reg-email" placeholder="Enter your email" required>
                <span class="error-text"></span>
            </div>
            <div class="form-group">
                <label for="reg-phone">Phone</label>
                <div class="phone-input-group">
                    <div class="country-code">🇮🇳 +91</div>
                    <input type="tel" id="reg-phone" placeholder="9876543210"
                           maxlength="10" inputmode="numeric" required>
                </div>
                <span class="error-text"></span>
            </div>
            <div class="form-group">
                <label for="reg-password">Password</label>
                <input type="password" id="reg-password" placeholder="Min 6 characters" required>
                <span class="error-text"></span>
            </div>
            <div class="form-group">
                <label for="reg-address">Address (Optional)</label>
                <input type="text" id="reg-address" placeholder="Enter your address">
            </div>
            <button type="submit" class="btn-submit" id="register-btn">Create Account</button>
        </form>
        <p class="modal-footer-text">
            Already have an account? <a onclick="showAuthForm('login')">Login</a>
        </p>
    `;
}

// =============================================================================
// Auth Handlers
// =============================================================================

// --- Email Login ---
async function handleLogin(event) {
    event.preventDefault();
    const btn = $('#login-btn');
    if (!btn) return;

    const email = $('#login-email')?.value?.trim();
    const password = $('#login-password')?.value;

    if (!email || !password) {
        showToast('Please fill in all fields', 'error');
        return;
    }

    btn.disabled = true;
    btn.innerHTML = '<span class="loader"></span> Logging in...';

    try {
        const data = await API.login(email, password);
        AppState.setAuth(data.token, data.refreshToken, data.user);
        closeModal();
        showToast(`Welcome back, ${data.user.fullName}!`, 'success');
        // Redirect to dashboard
        window.location.href = '/dashboard';
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Login';
    }
}

// --- Register ---
async function handleRegister(event) {
    event.preventDefault();
    const btn = $('#register-btn');
    if (!btn) return;

    const fullName = $('#reg-name')?.value?.trim();
    const email = $('#reg-email')?.value?.trim();
    const phone = '+91' + ($('#reg-phone')?.value?.trim().replace(/\D/g, '') || '');
    const password = $('#reg-password')?.value;
    const address = $('#reg-address')?.value?.trim();

    if (!fullName || !email || !phone || !password) {
        showToast('Please fill in all required fields', 'error');
        return;
    }

    if (password.length < 6) {
        showToast('Password must be at least 6 characters', 'error');
        return;
    }

    btn.disabled = true;
    btn.innerHTML = '<span class="loader"></span> Creating account...';

    try {
        const data = await API.register({ fullName, email, phone, password, address });
        AppState.setAuth(data.token, data.refreshToken, data.user);
        closeModal();
        showToast(`Welcome, ${data.user.fullName}!`, 'success');
        // Redirect to dashboard
        window.location.href = '/dashboard';
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Create Account';
    }
}

// --- Phone Login (Send OTP) ---
async function handlePhoneLogin(event) {
    event.preventDefault();
    const btn = $('#send-otp-btn');
    const text = $('#send-otp-text');
    if (!btn || !text) return;

    let phoneDigits = $('#phone-input')?.value?.trim().replace(/\D/g, '') || '';
    if (!phoneDigits) {
        showToast('Please enter your phone number', 'error');
        return;
    }

    if (phoneDigits.length < 10) {
        showToast('Please enter a valid 10-digit phone number', 'error');
        return;
    }

    const fullPhone = '+91' + phoneDigits;

    btn.disabled = true;
    text.innerHTML = '<span class="loader"></span> Sending...';

    try {
        const data = await API.sendOtp(fullPhone);
        showToast('OTP sent successfully!', 'success');

        // Store OTP session
        OtpSession.phone = fullPhone;
        OtpSession.normalizedPhone = data.phone || maskPhone(fullPhone);

        // Close auth modal, open OTP modal
        closeModal();
        openOtpModal();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        btn.disabled = false;
        text.textContent = 'Send OTP';
    }
}

// =============================================================================
// OTP VERIFICATION MODAL
// =============================================================================
function openOtpModal() {
    const overlay = $('#otp-modal');
    if (!overlay) return;
    overlay.classList.add('active');
    document.body.style.overflow = 'hidden';

    // Update phone display
    const display = $('#otp-phone-display');
    if (display) display.textContent = OtpSession.normalizedPhone || maskPhone(OtpSession.phone);

    // Reset OTP inputs
    const inputs = $$('.otp-input');
    inputs.forEach(inp => {
        inp.value = '';
        inp.classList.remove('filled', 'error');
    });

    // Focus first input
    setTimeout(() => inputs[0]?.focus(), 300);

    // Clear errors
    const errorEl = $('#otp-error');
    if (errorEl) {
        errorEl.textContent = '';
        errorEl.classList.remove('visible');
    }

    // Start timer
    startOtpTimer();
}

function closeOtpModal() {
    const overlay = $('#otp-modal');
    if (!overlay) return;
    overlay.classList.remove('active');
    document.body.style.overflow = '';
    stopOtpTimer();
}

// --- OTP Input Auto-Focus Logic ---
function initOtpInputs() {
    const inputs = $$('.otp-input');
    if (!inputs.length) return;

    inputs.forEach((input, index) => {
        // Auto-focus next input
        input.addEventListener('input', (e) => {
            const value = e.target.value;
            // Allow only digits
            if (value && !/^\d$/.test(value)) {
                e.target.value = '';
                return;
            }

            if (value) {
                input.classList.add('filled');
                input.classList.remove('error');
                // Move to next
                if (index < inputs.length - 1) {
                    inputs[index + 1].focus();
                } else {
                    // Last input - auto submit
                    inputs[index].blur();
                    handleVerifyOtp();
                }
            } else {
                input.classList.remove('filled');
            }
        });

        // Backspace to go to previous
        input.addEventListener('keydown', (e) => {
            if (e.key === 'Backspace' && !e.target.value && index > 0) {
                inputs[index - 1].focus();
                inputs[index - 1].value = '';
                inputs[index - 1].classList.remove('filled');
            }
            // Enter to submit
            if (e.key === 'Enter') {
                handleVerifyOtp();
            }
            // Allow pasting
            if (e.key === 'v' && (e.ctrlKey || e.metaKey)) {
                // Let paste happen naturally but we'll handle it in paste event
            }
        });

        // Handle paste for OTP
        input.addEventListener('paste', (e) => {
            e.preventDefault();
            const pasteData = (e.clipboardData || window.clipboardData).getData('text');
            const digits = pasteData.replace(/\D/g, '').substring(0, 6).split('');
            digits.forEach((digit, i) => {
                if (inputs[i]) {
                    inputs[i].value = digit;
                    inputs[i].classList.add('filled');
                }
            });
            // Focus after last filled
            const nextIndex = Math.min(digits.length, inputs.length - 1);
            inputs[nextIndex]?.focus();
        });
    });
}

// --- Get OTP from inputs ---
function getOtpFromInputs() {
    const inputs = $$('.otp-input');
    return Array.from(inputs).map(inp => inp.value).join('');
}

// --- Verify OTP ---
async function handleVerifyOtp() {
    const otp = getOtpFromInputs();
    const errorEl = $('#otp-error');
    const btn = $('#verify-otp-btn');

    if (otp.length < 6) {
        if (errorEl) {
            errorEl.textContent = 'Please enter the complete 6-digit OTP';
            errorEl.classList.add('visible');
        }
        // Highlight empty inputs
        $$('.otp-input').forEach(inp => {
            if (!inp.value) inp.classList.add('error');
        });
        return;
    }

    if (!OtpSession.phone) {
        showToast('Session expired. Please request a new OTP.', 'error');
        closeOtpModal();
        openModal('phone-login');
        return;
    }

    if (!btn) return;
    btn.disabled = true;
    btn.innerHTML = '<span class="loader"></span> Verifying...';

    if (errorEl) {
        errorEl.textContent = '';
        errorEl.classList.remove('visible');
    }

    const rememberMe = $('#otp-remember-me')?.checked || false;

    try {
        const data = await API.verifyOtp(OtpSession.phone, otp, rememberMe);
        AppState.setAuth(data.token, data.refreshToken, data.user, data.rememberMe || rememberMe);
        closeOtpModal();
        showToast(`Welcome${data.user?.fullName ? ', ' + data.user.fullName : ''}!`, 'success');
        // Redirect to dashboard
        window.location.href = '/dashboard';
    } catch (error) {
        if (errorEl) {
            errorEl.textContent = error.message;
            errorEl.classList.add('visible');
        }
        // Shake inputs on error
        $$('.otp-input').forEach(inp => {
            inp.classList.add('error');
            setTimeout(() => inp.classList.remove('error'), 500);
        });
        showToast(error.message, 'error');
    } finally {
        if (btn) {
            btn.disabled = false;
            btn.textContent = 'Verify & Login';
        }
    }
}

// --- Resend OTP ---
async function handleResendOtp() {
    const link = $('#otp-resend-link');
    if (!link || link.classList.contains('disabled')) return;

    if (!OtpSession.phone) {
        showToast('Session expired. Please go back and try again.', 'error');
        return;
    }

    link.classList.add('disabled');
    link.textContent = 'Sending...';

    try {
        await API.sendOtp(OtpSession.phone);
        showToast('OTP resent successfully!', 'success');
        resetOtpTimer();
        // Clear inputs
        $$('.otp-input').forEach(inp => {
            inp.value = '';
            inp.classList.remove('filled');
        });
        setTimeout(() => $$('.otp-input')[0]?.focus(), 200);
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        link.classList.remove('disabled');
        link.textContent = 'Resend OTP';
    }
}

// --- OTP Timer ---
function startOtpTimer() {
    stopOtpTimer();
    OtpSession.timerSeconds = 300; // 5 minutes

    const fill = $('#otp-timer-fill');
    const text = $('#otp-timer-text');
    const link = $('#otp-resend-link');

    if (fill) fill.style.width = '100%';

    OtpSession.timerInterval = setInterval(() => {
        OtpSession.timerSeconds--;
        const pct = (OtpSession.timerSeconds / 300) * 100;
        if (fill) fill.style.width = Math.max(0, pct) + '%';

        // After 30 seconds, allow resend
        if (OtpSession.timerSeconds <= 270 && link) {
            link.classList.remove('disabled');
            link.textContent = 'Resend OTP';
        }

        if (OtpSession.timerSeconds <= 0) {
            stopOtpTimer();
            if (text) text.innerHTML = 'OTP expired. <a id="otp-resend-link" onclick="handleResendOtp()">Resend OTP</a>';
            if (fill) fill.style.width = '0%';
            showToast('OTP expired. Please request a new one.', 'info');
        }
    }, 1000);
}

function stopOtpTimer() {
    if (OtpSession.timerInterval) {
        clearInterval(OtpSession.timerInterval);
        OtpSession.timerInterval = null;
    }
}

function resetOtpTimer() {
    stopOtpTimer();
    startOtpTimer();
}

// =============================================================================
// LOGOUT
// =============================================================================
async function logout() {
    try {
        await API.logout();
    } catch (e) {
        // Logout even if API call fails (clean local state)
    }

    // Also logout by phone if logged in via phone
    if (OtpSession.phone) {
        try {
            await fetch(`${API_BASE}/api/auth/logout/phone`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ phone: OtpSession.phone })
            });
        } catch (e) { /* ignore */ }
    }

    AppState.clearAuth();
    OtpSession.phone = null;
    updateAuthUI();
    showToast('Logged out successfully', 'info');
}

// =============================================================================
// Update UI based on Auth
// =============================================================================
function updateAuthUI() {
    const authButtons = $$('.nav-cta');
    // Show/hide Dashboard link in nav
    const dashLink = $('#nav-dashboard-link');
    if (dashLink) {
        dashLink.style.display = AppState.isAuthenticated ? 'inline-block' : 'none';
    }
    authButtons.forEach(container => {
        if (AppState.isAuthenticated && AppState.user) {
            container.innerHTML = `
                <span style="color: var(--text-muted); font-size: 0.9rem; display: flex; align-items: center; gap: 0.4rem;">
                    👋 ${AppState.user.fullName || 'User'}
                </span>
                <button class="btn-login" onclick="logout()">Logout</button>
            `;
        } else {
            container.innerHTML = `
                <button class="btn-login" onclick="openModal('login')">Login</button>
                <button class="btn-signup" onclick="openModal('register')">Sign Up</button>
            `;
        }
    });
}

// =============================================================================
// Load User Data
// =============================================================================
async function loadUserData() {
    if (!AppState.isAuthenticated) return;

    try {
        const user = await API.getCurrentUser();
        AppState.user = user;
        localStorage.setItem('user', JSON.stringify(user));
    } catch (error) {
        if (error.message.includes('401') || error.message.includes('Unauthorized')) {
            // Try refreshing the token
            if (AppState.refreshToken) {
                try {
                    const data = await API.refreshToken(AppState.refreshToken);
                    AppState.setAuth(data.token, data.refreshToken, data.user);
                } catch (refreshError) {
                    AppState.clearAuth();
                    updateAuthUI();
                }
            } else {
                AppState.clearAuth();
                updateAuthUI();
            }
        }
    }
}

// =============================================================================
// Search Mechanics
// =============================================================================
async function searchMechanics() {
    const searchInput = $('#hero-search');
    if (!searchInput) return;

    const query = searchInput.value.trim();

    try {
        let data;
        if (query) {
            data = await API.searchMechanics({
                specialty: query,
                city: query,
                page: 0,
                size: 12
            });
        } else {
            data = await API.getMechanics(0, 12);
        }

        if (data && data.content) {
            renderMechanics(data.content, 'mechanics-grid');
            $('#mechanics-section')?.scrollIntoView({ behavior: 'smooth' });
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// =============================================================================
// Load Top Mechanics on Homepage
// =============================================================================
async function loadTopMechanics() {
    try {
        const data = await API.getTopRated(6);
        if (data) {
            renderMechanics(data, 'mechanics-grid');
        }
    } catch (error) {
        console.error('Failed to load mechanics:', error);
    }
}

// =============================================================================
// Scroll Animation (Intersection Observer)
// =============================================================================
function initScrollAnimations() {
    const elements = $$('.fade-in');
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
            }
        });
    }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });
    elements.forEach(el => observer.observe(el));
}

// =============================================================================
// Navbar Scroll Effect
// =============================================================================
function initNavbarScroll() {
    const navbar = $('.navbar');
    if (!navbar) return;
    window.addEventListener('scroll', () => {
        navbar.classList.toggle('scrolled', window.scrollY > 50);
    });
}

// =============================================================================
// Mobile Menu
// =============================================================================
function initMobileMenu() {
    const toggle = $('.menu-toggle');
    const navLinks = $('.nav-links');
    const navCta = $('.nav-cta');
    if (!toggle) return;

    toggle.addEventListener('click', () => {
        toggle.classList.toggle('active');
        navLinks?.classList.toggle('active');
        navCta?.classList.toggle('active');
    });
}

// =============================================================================
// Modal Close Handlers
// =============================================================================
function initModalClose() {
    // Auth modal
    const authOverlay = $('#auth-modal');
    if (authOverlay) {
        authOverlay.addEventListener('click', (e) => {
            if (e.target === authOverlay) closeModal();
        });
    }

    // OTP modal
    const otpOverlay = $('#otp-modal');
    if (otpOverlay) {
        otpOverlay.addEventListener('click', (e) => {
            if (e.target === otpOverlay) closeOtpModal();
        });
    }

    // Escape key for both modals
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            closeModal();
            closeOtpModal();
        }
    });
}

// =============================================================================
// Initialize Application
// =============================================================================
document.addEventListener('DOMContentLoaded', () => {
    updateAuthUI();
    loadTopMechanics();
    initScrollAnimations();
    initNavbarScroll();
    initMobileMenu();
    initModalClose();
    initOtpInputs();

    // Search on Enter key
    const searchInput = $('#hero-search');
    if (searchInput) {
        searchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') searchMechanics();
        });
    }

    // Auto-load user data if token exists
    if (AppState.isAuthenticated) {
        loadUserData();
    }

    // Restore remember-me state
    if (AppState.rememberMe) {
        // Auto-refresh token on page load if remember me
        if (AppState.refreshToken) {
            API.refreshToken(AppState.refreshToken)
                .then(data => AppState.setAuth(data.token, data.refreshToken, data.user, true))
                .catch(() => { /* ignore */ });
        }
    }

    console.log('%c MechanicFinderPro v1.0.0 ',
        'background: #6C63FF; color: white; padding: 4px 8px; border-radius: 4px; font-weight: bold;');
    console.log('%c Phone Login + OTP Module Active ', 'color: #00D2FF; font-style: italic;');
    console.log('%c Built by Java_Babu ', 'color: #8B85FF; font-style: italic;');
});

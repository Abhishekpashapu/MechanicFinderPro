/* =============================================================================
   MechanicFinderPro - Notification Client
   WebSocket + REST-based notification system with real-time push.
   ============================================================================= */

const NotificationClient = (function () {
    'use strict';

    let stompClient = null;
    let isConnected = false;
    let reconnectTimer = null;
    let unreadCount = 0;
    let notifications = [];
    let onUnreadChangeCallback = null;

    // =========================================================================
    // INIT
    // =========================================================================
    function init() {
        if (!AppState.isAuthenticated) {
            console.log('🔔 Notifications: user not authenticated, skipping');
            return;
        }
        loadUnreadCount();
        loadNotifications();
        connectWebSocket();
    }

    // =========================================================================
    // WEB SOCKET CONNECTION
    // =========================================================================
    function connectWebSocket() {
        if (stompClient && stompClient.connected) return;
        if (!AppState.isAuthenticated) return;

        const token = localStorage.getItem('jwt_token');
        if (!token) return;

        try {
            const socket = new SockJS('/ws');
            stompClient = Stomp.over(socket);
            stompClient.connect({}, onConnected, onError);
        } catch (e) {
            console.warn('🔔 WebSocket connection failed, will retry:', e.message);
            scheduleReconnect();
        }
    }

    function onConnected() {
        isConnected = true;
        console.log('🔔 WebSocket connected for notifications');

        // Subscribe to user-specific queue
        stompClient.subscribe('/user/queue/notifications', onNotificationReceived);

        // Also subscribe to global booking updates
        stompClient.subscribe('/topic/bookings', onNotificationReceived);
    }

    function onError(error) {
        console.warn('🔔 WebSocket error:', error);
        isConnected = false;
        scheduleReconnect();
    }

    function scheduleReconnect() {
        if (reconnectTimer) clearTimeout(reconnectTimer);
        reconnectTimer = setTimeout(() => {
            console.log('🔔 Reconnecting WebSocket...');
            connectWebSocket();
        }, 10000);
    }

    function disconnectWebSocket() {
        if (stompClient) {
            try { stompClient.disconnect(); } catch (e) {}
            stompClient = null;
        }
        isConnected = false;
        if (reconnectTimer) {
            clearTimeout(reconnectTimer);
            reconnectTimer = null;
        }
    }

    // =========================================================================
    // NOTIFICATION RECEIVED
    // =========================================================================
    function onNotificationReceived(message) {
        try {
            const notification = JSON.parse(message.body);
            console.log('🔔 New notification:', notification.title);

            // Add to top of list
            notifications.unshift(notification);
            unreadCount++;
            updateUI();

            // Show toast for real-time notification
            showNotificationToast(notification);

            if (onUnreadChangeCallback) {
                onUnreadChangeCallback(unreadCount);
            }
        } catch (e) {
            console.warn('Failed to parse notification:', e);
        }
    }

    // =========================================================================
    // REST API
    // =========================================================================
    async function loadNotifications() {
        try {
            const data = await apiCall('/api/notifications?page=0&size=50');
            notifications = data.content || [];
            updateUI();
        } catch (e) {
            console.warn('Failed to load notifications:', e.message);
        }
    }

    async function loadUnreadCount() {
        try {
            const data = await apiCall('/api/notifications/unread-count');
            unreadCount = data.count || 0;
            updateUI();
            if (onUnreadChangeCallback) {
                onUnreadChangeCallback(unreadCount);
            }
        } catch (e) {
            console.warn('Failed to load unread count:', e.message);
        }
    }

    async function markAsRead(notificationId) {
        try {
            await apiCall(`/api/notifications/${notificationId}/read`, {
                method: 'PUT'
            });
            const notif = notifications.find(n => n.id === notificationId);
            if (notif) {
                notif.isRead = true;
                unreadCount = Math.max(0, unreadCount - 1);
                updateUI();
                if (onUnreadChangeCallback) onUnreadChangeCallback(unreadCount);
            }
        } catch (e) {
            console.warn('Failed to mark as read:', e.message);
        }
    }

    async function markAllAsRead() {
        try {
            await apiCall('/api/notifications/read-all', {
                method: 'PUT'
            });
            notifications.forEach(n => n.isRead = true);
            unreadCount = 0;
            updateUI();
            if (onUnreadChangeCallback) onUnreadChangeCallback(0);
        } catch (e) {
            console.warn('Failed to mark all as read:', e.message);
        }
    }

    // =========================================================================
    // UI UPDATE
    // =========================================================================
    function updateUI() {
        const badge = document.getElementById('notif-badge');
        const dropdown = document.getElementById('notif-dropdown');
        const list = document.getElementById('notif-list');

        // Update badge
        if (badge) {
            if (unreadCount > 0) {
                badge.textContent = unreadCount > 99 ? '99+' : unreadCount;
                badge.style.display = 'flex';
            } else {
                badge.style.display = 'none';
            }
        }

        // Update dropdown list
        if (list) {
            if (notifications.length === 0) {
                list.innerHTML = `
                    <div style="text-align:center;padding:2rem 1rem;color:var(--text-muted);">
                        <div style="font-size:2rem;margin-bottom:0.5rem;">🔔</div>
                        <p style="font-size:0.85rem;margin:0;">No notifications yet</p>
                    </div>
                `;
            } else {
                list.innerHTML = notifications.slice(0, 20).map(n => `
                    <div class="notif-item ${n.isRead ? '' : 'notif-unread'}" onclick="NotificationClient.handleNotifClick(${n.id}, '${n.relatedEntityType || ''}', ${n.relatedEntityId || 'null'})">
                        <div class="notif-icon">${getNotifIcon(n.type)}</div>
                        <div class="notif-content">
                            <div class="notif-title">${escapeHtml(n.title)}</div>
                            <div class="notif-msg">${escapeHtml(n.message || '')}</div>
                            <div class="notif-time">${formatNotifTime(n.createdAt)}</div>
                        </div>
                        ${n.isRead ? '' : '<div class="notif-dot"></div>'}
                    </div>
                `).join('');
            }
        }
    }

    function handleNotifClick(id, entityType, entityId) {
        markAsRead(id);
        // Close dropdown
        const dropdown = document.getElementById('notif-dropdown');
        if (dropdown) dropdown.classList.remove('active');

        // Navigate based on entity type
        if (entityType === 'BOOKING' && entityId) {
            // Show bookings panel
            if (window.showMyBookings) showMyBookings();
        }
    }

    // =========================================================================
    // TOAST
    // =========================================================================
    function showNotificationToast(n) {
        const container = document.getElementById('toast-container');
        if (!container) return;

        const toast = document.createElement('div');
        toast.className = 'toast toast-notif';
        toast.innerHTML = `
            <div style="display:flex;align-items:flex-start;gap:0.6rem;">
                <span style="font-size:1.2rem;">${getNotifIcon(n.type)}</span>
                <div style="flex:1;min-width:0;">
                    <div style="font-weight:600;font-size:0.85rem;">${escapeHtml(n.title)}</div>
                    ${n.message ? `<div style="font-size:0.78rem;color:var(--text-muted);margin-top:2px;">${escapeHtml(n.message.substring(0, 100))}</div>` : ''}
                </div>
            </div>
        `;
        toast.style.borderLeft = `4px solid ${getNotifColor(n.type)}`;
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            setTimeout(() => toast.remove(), 300);
        }, 5000);
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    function getNotifIcon(type) {
        const icons = {
            'BOOKING_CONFIRMATION': '✅',
            'BOOKING_STATUS_UPDATE': '🔄',
            'BOOKING_REMINDER': '⏰',
            'MECHANIC_UPDATE': '🔧',
            'REVIEW_RESPONSE': '💬',
            'PROMOTION': '🎉',
            'SYSTEM': 'ℹ️'
        };
        return icons[type] || '🔔';
    }

    function getNotifColor(type) {
        const colors = {
            'BOOKING_CONFIRMATION': '#00E676',
            'BOOKING_STATUS_UPDATE': '#FFC107',
            'BOOKING_REMINDER': '#00BCD4',
            'MECHANIC_UPDATE': '#6C63FF',
            'REVIEW_RESPONSE': '#FF6584',
            'PROMOTION': '#FF9800',
            'SYSTEM': '#9E9E9E'
        };
        return colors[type] || '#6C63FF';
    }

    function formatNotifTime(dateStr) {
        if (!dateStr) return '';
        const d = new Date(dateStr);
        const now = new Date();
        const diffMs = now - d;
        const diffMins = Math.floor(diffMs / 60000);
        const diffHours = Math.floor(diffMs / 3600000);
        const diffDays = Math.floor(diffMs / 86400000);

        if (diffMins < 1) return 'Just now';
        if (diffMins < 60) return `${diffMins}m ago`;
        if (diffHours < 24) return `${diffHours}h ago`;
        if (diffDays < 7) return `${diffDays}d ago`;
        return d.toLocaleDateString('en-IN', { month: 'short', day: 'numeric' });
    }

    function escapeHtml(str) {
        if (!str) return '';
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    // =========================================================================
    // PUBLIC API
    // =========================================================================

    /** Toggle notification dropdown */
    function toggleDropdown() {
        const dropdown = document.getElementById('notif-dropdown');
        if (dropdown) {
            const isActive = dropdown.classList.contains('active');
            dropdown.classList.toggle('active');
            if (!isActive) {
                // Refresh notifications when opening
                loadUnreadCount();
            }
        }
    }

    /** Open notification preferences modal */
    async function openPreferences() {
        const modal = document.getElementById('notif-pref-modal');
        if (!modal) return;

        try {
            const prefs = await apiCall('/api/notifications/preferences');
            document.getElementById('pref-sms').checked = prefs.smsEnabled;
            document.getElementById('pref-email').checked = prefs.emailEnabled;
            document.getElementById('pref-push').checked = prefs.pushEnabled;
            document.getElementById('pref-booking-updates').checked = prefs.bookingUpdates;
            document.getElementById('pref-booking-reminders').checked = prefs.bookingReminders;
            document.getElementById('pref-mechanic').checked = prefs.mechanicNotifications;
            document.getElementById('pref-promotions').checked = prefs.promotions;
            modal.classList.add('active');
        } catch (e) {
            showToast('Failed to load preferences', 'error');
        }
    }

    function closePreferences() {
        const modal = document.getElementById('notif-pref-modal');
        if (modal) modal.classList.remove('active');
    }

    async function savePreferences() {
        const dto = {
            smsEnabled: document.getElementById('pref-sms').checked,
            emailEnabled: document.getElementById('pref-email').checked,
            pushEnabled: document.getElementById('pref-push').checked,
            bookingUpdates: document.getElementById('pref-booking-updates').checked,
            bookingReminders: document.getElementById('pref-booking-reminders').checked,
            mechanicNotifications: document.getElementById('pref-mechanic').checked,
            promotions: document.getElementById('pref-promotions').checked
        };

        try {
            await apiCall('/api/notifications/preferences', {
                method: 'PUT',
                body: JSON.stringify(dto)
            });
            showToast('✅ Preferences saved', 'success');
            closePreferences();
        } catch (e) {
            showToast(e.message || 'Failed to save preferences', 'error');
        }
    }

    /** Register callback for unread count changes */
    function onUnreadChange(callback) {
        onUnreadChangeCallback = callback;
    }

    // Cleanup on logout
    function logout() {
        disconnectWebSocket();
        notifications = [];
        unreadCount = 0;
        updateUI();
    }

    // Expose public methods
    return {
        init,
        toggleDropdown,
        openPreferences,
        closePreferences,
        savePreferences,
        markAsRead,
        markAllAsRead,
        handleNotifClick,
        onUnreadChange,
        logout,
        disconnectWebSocket
    };
})();

// Auto-init when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    setTimeout(() => {
        if (AppState && AppState.isAuthenticated) {
            NotificationClient.init();
        }
    }, 500);
});

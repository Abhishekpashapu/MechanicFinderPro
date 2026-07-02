/* =============================================================================
   MechanicFinderPro - Payment Module
   UPI, Card, Cash payments + History + Invoice preview
   ============================================================================= */

const PaymentModule = (function () {
    'use strict';

    let payments = [];
    let paymentsPage = 0;
    let paymentsHasMore = true;

    // =========================================================================
    // OPEN PAYMENT MODAL FOR A BOOKING
    // =========================================================================
    function openPaymentModal(bookingId, amount, shopName) {
        const modal = document.getElementById('payment-modal');
        if (!modal) return;

        document.getElementById('pay-booking-id').value = bookingId;
        document.getElementById('pay-shop-name').textContent = shopName || 'Shop';
        document.getElementById('pay-amount').value = amount || '';

        // Reset form
        document.querySelectorAll('.pay-method-tab').forEach(t => t.classList.remove('active'));
        document.querySelectorAll('.pay-method-form').forEach(f => f.classList.remove('active'));
        document.querySelector('.pay-method-tab[data-method="UPI"]').classList.add('active');
        document.getElementById('pay-form-upi').classList.add('active');
        document.getElementById('pay-upi-id').value = '';
        document.getElementById('pay-card-number').value = '';
        document.getElementById('pay-card-name').value = '';
        document.getElementById('pay-card-type').value = 'CREDIT';
        document.getElementById('pay-error').style.display = 'none';
        document.getElementById('pay-submit-btn').disabled = false;
        document.getElementById('pay-submit-btn').textContent = '💳 Pay Now';

        modal.classList.add('active');
    }

    function closePaymentModal() {
        document.getElementById('payment-modal').classList.remove('active');
    }

    function switchPaymentMethod(method) {
        document.querySelectorAll('.pay-method-tab').forEach(t => t.classList.remove('active'));
        document.querySelectorAll('.pay-method-form').forEach(f => f.classList.remove('active'));

        document.querySelector(`.pay-method-tab[data-method="${method}"]`).classList.add('active');
        document.getElementById(`pay-form-${method.toLowerCase()}`).classList.add('active');
    }

    // =========================================================================
    // SUBMIT PAYMENT
    // =========================================================================
    async function submitPayment() {
        const bookingId = document.getElementById('pay-booking-id').value;
        const amount = document.getElementById('pay-amount').value;
        const activeMethod = document.querySelector('.pay-method-tab.active');
        if (!activeMethod) { showToast('Select a payment method', 'error'); return; }

        const method = activeMethod.dataset.method;
        const btn = document.getElementById('pay-submit-btn');
        const errorEl = document.getElementById('pay-error');

        // Build request
        const request = {
            bookingId: parseInt(bookingId),
            paymentMethod: method,
            amount: parseFloat(amount) || 0
        };

        if (method === 'UPI') {
            const upiId = document.getElementById('pay-upi-id').value.trim();
            if (!upiId || !upiId.includes('@')) {
                errorEl.textContent = 'Please enter a valid UPI ID (e.g., name@upi)';
                errorEl.style.display = 'block';
                return;
            }
            request.upiId = upiId;
        } else if (method === 'CARD') {
            const cardNum = document.getElementById('pay-card-number').value.trim();
            const cardName = document.getElementById('pay-card-name').value.trim();
            if (cardNum.length < 4) {
                errorEl.textContent = 'Please enter at least the last 4 digits of your card';
                errorEl.style.display = 'block';
                return;
            }
            if (!cardName) {
                errorEl.textContent = 'Please enter the cardholder name';
                errorEl.style.display = 'block';
                return;
            }
            request.cardLastFour = cardNum.slice(-4);
            request.cardHolderName = cardName;
            request.cardType = document.getElementById('pay-card-type').value;
        }

        errorEl.style.display = 'none';
        btn.disabled = true;
        btn.textContent = '⏳ Processing...';

        try {
            const result = await apiCall('/api/payments', {
                method: 'POST',
                body: JSON.stringify(request)
            });

            showToast(`✅ Payment of ₹${result.amount} completed! Receipt: ${result.receiptNumber}`, 'success');
            closePaymentModal();

            // Refresh payment history if visible
            if (document.getElementById('profile-payments').classList.contains('active')) {
                loadPayments();
            }

        } catch (e) {
            errorEl.textContent = e.message || 'Payment failed';
            errorEl.style.display = 'block';
        } finally {
            btn.disabled = false;
            btn.textContent = '💳 Pay Now';
        }
    }

    // =========================================================================
    // PAYMENT HISTORY (for profile page)
    // =========================================================================
    async function loadPayments() {
        try {
            const data = await apiCall('/api/payments?page=0&size=50');
            payments = data.content || [];
            renderPayments();
        } catch (e) {
            console.warn('Failed to load payments', e);
        }
    }

    function renderPayments() {
        const list = document.getElementById('pp-list');
        if (!list) return;

        if (payments.length === 0) {
            list.innerHTML = `
                <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                    <div style="font-size:2.5rem;margin-bottom:0.5rem;">💳</div>
                    <p>No payments yet. Make a payment from your bookings.</p>
                </div>
            `;
            return;
        }

        list.innerHTML = payments.map(p => `
            <div class="pp-card glass-light">
                <div class="pp-header">
                    <span class="pp-shop">🔧 ${escapeHtml(p.mechanicShopName || 'Shop')}</span>
                    <span class="pp-amount">₹${p.amount || 0}</span>
                </div>
                <div class="pp-meta">
                    <span class="pp-method">${getMethodIcon(p.paymentMethod)} ${p.paymentMethod}</span>
                    <span class="pp-status status-badge ${getPayStatusClass(p.paymentStatus)}">${p.paymentStatus}</span>
                    <span class="pp-receipt">🧾 ${p.receiptNumber || '—'}</span>
                </div>
                <div class="pp-footer">
                    <span class="pp-date">${formatDate(p.createdAt)}</span>
                    <div class="pp-actions">
                        ${p.paymentStatus === 'COMPLETED' && p.invoiceUrl ? `
                            <button class="btn-sm" onclick="window.open('${p.invoiceUrl}', '_blank')" title="View Invoice">📄 Invoice</button>
                        ` : ''}
                        ${p.paymentStatus === 'COMPLETED' ? `
                            <button class="btn-sm" onclick="PaymentModule.viewReceipt(${p.id})" title="View Receipt">🧾 Receipt</button>
                        ` : ''}
                    </div>
                </div>
            </div>
        `).join('');
    }

    // =========================================================================
    // VIEW RECEIPT (inline modal)
    // =========================================================================
    async function viewReceipt(paymentId) {
        try {
            const payment = await apiCall(`/api/payments/${paymentId}`);
            const modal = document.getElementById('receipt-modal');
            if (!modal) return;

            document.getElementById('receipt-content').innerHTML = `
                <div style="text-align:center;margin-bottom:1rem;">
                    <div style="font-size:2.5rem;margin-bottom:0.5rem;">🧾</div>
                    <h3 style="margin:0;">Payment Receipt</h3>
                </div>
                <div class="receipt-details">
                    <div class="receipt-row"><span>Receipt No:</span><strong>${payment.receiptNumber || '—'}</strong></div>
                    <div class="receipt-row"><span>Transaction ID:</span><strong>${payment.transactionId || '—'}</strong></div>
                    <div class="receipt-row"><span>Shop:</span><strong>${escapeHtml(payment.mechanicShopName || '—')}</strong></div>
                    <div class="receipt-row"><span>Amount:</span><strong style="color:var(--primary);font-size:1.1rem;">₹${payment.amount || 0}</strong></div>
                    <div class="receipt-row"><span>Method:</span><strong>${getMethodIcon(payment.paymentMethod)} ${payment.paymentMethod}</strong></div>
                    ${payment.upiId ? `<div class="receipt-row"><span>UPI ID:</span><strong>${escapeHtml(payment.upiId)}</strong></div>` : ''}
                    ${payment.cardLastFour ? `<div class="receipt-row"><span>Card:</span><strong>•••• ${payment.cardLastFour}</strong></div>` : ''}
                    <div class="receipt-row"><span>Status:</span><strong style="color:#00E676;">${payment.paymentStatus}</strong></div>
                    <div class="receipt-row"><span>Date:</span><strong>${formatDate(payment.paidAt || payment.createdAt)}</strong></div>
                </div>
            `;

            document.getElementById('receipt-invoice-link').href = payment.invoiceUrl || '#';
            document.getElementById('receipt-invoice-link').style.display = payment.invoiceUrl ? 'inline-flex' : 'none';

            modal.classList.add('active');
        } catch (e) {
            showToast('Failed to load receipt', 'error');
        }
    }

    function closeReceiptModal() {
        document.getElementById('receipt-modal').classList.remove('active');
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    function getMethodIcon(method) {
        const icons = { 'UPI': '📱', 'CARD': '💳', 'CASH': '💵' };
        return icons[method] || '💳';
    }

    function getPayStatusClass(status) {
        const map = {
            'COMPLETED': 'status-active',
            'PENDING': 'status-pending',
            'FAILED': 'status-inactive',
            'REFUNDED': 'status-pending'
        };
        return map[status] || '';
    }

    function escapeHtml(str) {
        if (!str) return '';
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    function formatDate(dateStr) {
        if (!dateStr) return '';
        const d = new Date(dateStr);
        return d.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
    }

    // =========================================================================
    // PUBLIC API
    // =========================================================================
    return {
        openPaymentModal,
        closePaymentModal,
        switchPaymentMethod,
        submitPayment,
        loadPayments,
        viewReceipt,
        closeReceiptModal,
        renderPayments
    };
})();

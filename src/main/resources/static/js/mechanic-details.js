/* =============================================================================
   MechanicFinderPro - Mechanic Details Page
   ============================================================================= */

let mechanicData = null;
let currentMechanicId = null;
let userLat = null;
let userLng = null;

// =============================================================================
// Initialize
// =============================================================================
document.addEventListener('DOMContentLoaded', () => {
    // Extract mechanic ID from URL path: /mechanic/{id}
    const pathParts = window.location.pathname.split('/');
    const idIdx = pathParts.indexOf('mechanic');
    if (idIdx !== -1 && idIdx + 1 < pathParts.length) {
        currentMechanicId = pathParts[idIdx + 1];
    }

    // Get user location from URL params or global
    const urlParams = new URLSearchParams(window.location.search);
    userLat = parseFloat(urlParams.get('lat')) || (window.currentLocation ? window.currentLocation.lat : null);
    userLng = parseFloat(urlParams.get('lng')) || (window.currentLocation ? window.currentLocation.lng : null);

    // Init theme
    const savedTheme = localStorage.getItem('dashboard-theme') || 'dark';
    if (savedTheme === 'light') {
        document.body.classList.remove('dark-mode');
        document.body.classList.add('light-mode');
    }

    if (currentMechanicId) {
        loadMechanicDetails(currentMechanicId);
    } else {
        showError('Invalid mechanic ID');
    }
});

// =============================================================================
// Load Mechanic Details
// =============================================================================
async function loadMechanicDetails(id) {
    const loading = $('#details-loading');
    const content = $('#details-content');
    const error = $('#details-error');

    try {
        let url = `/api/mechanics/${id}/details`;
        if (userLat && userLng) {
            url += `?userLat=${userLat}&userLng=${userLng}`;
        }
        mechanicData = await apiCall(url);
        if (!mechanicData) throw new Error('No data returned');

        loading.style.display = 'none';
        content.style.display = 'block';
        error.style.display = 'none';

        renderHero(mechanicData);
        renderServices(mechanicData.services || []);
        renderAvailability(mechanicData.availability || []);
        renderReviews(mechanicData);
        renderAbout(mechanicData);
        renderMap(mechanicData);
        updatePageTitle(mechanicData);
    } catch (e) {
        loading.style.display = 'none';
        content.style.display = 'none';
        error.style.display = 'block';
        $('#details-error-msg').textContent = e.message || 'Unable to load mechanic details. Please try again.';
    }
}

function showError(msg) {
    const loading = $('#details-loading');
    const content = $('#details-content');
    const error = $('#details-error');
    loading.style.display = 'none';
    content.style.display = 'none';
    error.style.display = 'block';
    $('#details-error-msg').textContent = msg;
}

// =============================================================================
// Render Hero Section
// =============================================================================
function renderHero(m) {
    $('#md-shop-name').textContent = m.shopName || 'Mechanic Shop';

    // Shop image
    const imgContainer = $('#md-shop-image');
    if (m.shopImageUrl) {
        imgContainer.innerHTML = `<img src="${m.shopImageUrl}" alt="${m.shopName}" onerror="this.parentElement.innerHTML='<div class=md-shop-image-placeholder>🔧</div>'" />`;
    } else {
        imgContainer.innerHTML = `<div class="md-shop-image-placeholder">🔧</div>`;
    }

    // Badges
    if (m.verified) {
        $('#md-badge-verified').style.display = 'inline-flex';
    }
    if (m.homeServiceAvailable) {
        $('#md-badge-home').style.display = 'inline-flex';
    }

    // Rating
    const rating = m.averageRating || 0;
    const totalReviews = m.totalReviews || 0;
    $('#md-stars').textContent = getStars(rating);
    $('#md-rating-num').textContent = rating.toFixed(1);
    $('#md-review-count').textContent = `(${totalReviews} ${totalReviews === 1 ? 'review' : 'reviews'})`;

    // Open/Closed status
    const openStatus = $('#md-open-status');
    if (m.openNow) {
        openStatus.innerHTML = '🟢 Open now';
        openStatus.style.color = '#00E676';
    } else {
        openStatus.innerHTML = '🔴 Closed';
        openStatus.style.color = '#FF6584';
    }

    // Info row
    $('#md-owner').innerHTML = `<strong>👤 Owner:</strong> ${m.ownerName || 'N/A'}`;
    $('#md-experience').innerHTML = `<strong>⏳ Experience:</strong> ${m.experienceYears != null ? m.experienceYears + ' years' : 'N/A'}`;
    $('#md-specialty').innerHTML = `<strong>🔧 Specialty:</strong> ${m.specialty || 'General'}`;

    // Address
    $('#md-address').textContent = `📍 ${m.address || ''}, ${m.city || ''}, ${m.state || ''}`;

    // Distance
    if (m.distance) {
        const distEl = $('#md-distance');
        distEl.style.display = 'block';
        distEl.innerHTML = `📏 <span>${m.distance} away</span>`;
    }

    // Action buttons
    if (m.phone) {
        $('#md-action-call').href = `tel:${m.phone}`;
    } else {
        $('#md-action-call').style.opacity = '0.4';
        $('#md-action-call').style.pointerEvents = 'none';
    }

    if (m.directionsUrl) {
        $('#md-action-dir').href = m.directionsUrl;
    } else {
        $('#md-action-dir').style.opacity = '0.4';
        $('#md-action-dir').style.pointerEvents = 'none';
    }
}

// =============================================================================
// Render Services
// =============================================================================
function renderServices(services) {
    const container = $('#md-services-list');
    if (!services || services.length === 0) {
        container.innerHTML = `
            <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                <div style="font-size:2.5rem;margin-bottom:0.5rem;">🛠️</div>
                <p>No services listed yet. Contact the mechanic for service details.</p>
            </div>
        `;
        return;
    }

    // Group by category
    const grouped = {};
    services.forEach(s => {
        const cat = s.category || 'Other';
        if (!grouped[cat]) grouped[cat] = [];
        grouped[cat].push(s);
    });

    let html = '';
    for (const [category, items] of Object.entries(grouped)) {
        html += `<div class="md-service-category">
            <h4 class="md-service-cat-title">${category}</h4>
            <div class="md-service-items">`;
        items.forEach(s => {
            const price = s.price != null ? `₹${Number(s.price).toLocaleString('en-IN')}` : '—';
            const duration = s.durationMinutes ? `${s.durationMinutes} min` : '';
            html += `
                <div class="md-service-item glass-light">
                    <div class="md-service-info">
                        <span class="md-service-name">${s.serviceName}</span>
                        ${s.description ? `<span class="md-service-desc">${s.description}</span>` : ''}
                    </div>
                    <div class="md-service-meta">
                        ${duration ? `<span class="md-service-duration">⏱️ ${duration}</span>` : ''}
                        <span class="md-service-price">${price}</span>
                    </div>
                </div>
            `;
        });
        html += `</div></div>`;
    }
    container.innerHTML = html;

    const note = $('#md-services-note');
    if (note) note.style.display = 'block';
}

// =============================================================================
// Render Availability
// =============================================================================
function renderAvailability(availability) {
    const grid = $('#md-availability-grid');
    if (!availability || availability.length === 0) {
        grid.innerHTML = `
            <div style="text-align:center;padding:2rem;color:var(--text-muted);grid-column:1/-1;">
                <p>No availability information provided.</p>
            </div>
        `;
        return;
    }

    const dayOrder = ['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'];
    const today = new Date().toLocaleDateString('en-US', { weekday: 'long' }).toUpperCase();

    // Create lookup
    const availMap = {};
    availability.forEach(a => { availMap[a.dayOfWeek] = a; });

    let html = '';
    dayOrder.forEach(day => {
        const a = availMap[day];
        const isToday = day === today;
        const isOpen = a && a.isAvailable;
        const timeStr = isOpen ? `${formatTime(a.startTime)} — ${formatTime(a.endTime)}` : 'Closed';
        const cls = isToday ? 'md-avail-day md-avail-today' : 'md-avail-day';

        html += `
            <div class="${cls}">
                <div class="md-avail-day-name">${capitalize(day.substring(0,3))}</div>
                <div class="md-avail-time">${timeStr}</div>
                <div class="md-avail-indicator ${isOpen ? 'md-avail-open' : 'md-avail-closed'}">
                    ${isOpen ? '🟢' : '🔴'}
                </div>
            </div>
        `;
    });
    grid.innerHTML = html;

    // Update status
    const statusEl = $('#md-avail-status');
    if (mechanicData && mechanicData.openNow) {
        statusEl.innerHTML = '🟢 Open now';
        statusEl.style.color = '#00E676';
    } else {
        statusEl.innerHTML = '🔴 Currently closed';
        statusEl.style.color = '#FF6584';
    }
}

function formatTime(t) {
    if (!t) return '—';
    const parts = t.split(':');
    if (parts.length < 2) return t;
    let h = parseInt(parts[0]);
    const m = parts[1];
    const ampm = h >= 12 ? 'PM' : 'AM';
    if (h > 12) h -= 12;
    if (h === 0) h = 12;
    return `${h}:${m} ${ampm}`;
}

function capitalize(str) {
    return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();
}

// =============================================================================
// Render Reviews
// =============================================================================
function renderReviews(m) {
    const reviews = m.recentReviews || [];

    // Rating score
    const rating = m.averageRating || 0;
    const total = m.totalReviews || 0;
    $('#md-review-score-num').textContent = rating.toFixed(1);
    $('#md-review-score-stars').textContent = getStars(rating);
    $('#md-review-score-count').textContent = `${total} ${total === 1 ? 'review' : 'reviews'}`;

    // Rating distribution bars (compute from ALL reviews, not just recent page)
    if (reviews.length > 0) {
        const dist = {5:0,4:0,3:0,2:0,1:0};
        reviews.forEach(r => { if (r.rating >=1 && r.rating <=5) dist[r.rating]++; });
        const barContainer = $('#md-review-bars');
        let barHtml = '';
        for (let i = 5; i >= 1; i--) {
            const pct = total > 0 ? (dist[i] / total * 100) : 0;
            barHtml += `
                <div class="md-review-bar-row">
                    <span>${i} ★</span>
                    <div class="md-bar"><div class="md-bar-fill" style="width:${pct}%"></div></div>
                    <span class="md-bar-pct">${Math.round(pct)}%</span>
                </div>
            `;
        }
        barContainer.innerHTML = barHtml;
    }

    // Show review submission form if authenticated
    const reviewForm = $('#md-review-form');
    if (reviewForm) {
        reviewForm.style.display = AppState.isAuthenticated ? 'block' : 'none';
    }

    // Reviews list
    const list = $('#md-reviews-list');
    if (reviews.length === 0) {
        list.innerHTML = `
            <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                <div style="font-size:2.5rem;margin-bottom:0.5rem;">💬</div>
                <p>No reviews yet. Be the first to review!</p>
            </div>
        `;
        return;
    }

    list.innerHTML = reviews.map(r => `
        <div class="md-review-card glass-light ${r.reported ? 'md-review-reported' : ''}">
            <div class="md-review-header">
                <div class="md-review-avatar" style="background:${getAvatarColor(r.userFullName)};">${(r.userFullName || 'A').charAt(0).toUpperCase()}</div>
                <div class="md-review-user">
                    <span class="md-review-name">${r.userFullName || 'Anonymous'}</span>
                    <span class="md-review-date">${r.createdAt ? formatDate(r.createdAt) : ''}</span>
                </div>
                <div class="md-review-rating">${getStars(r.rating || 0)}</div>
            </div>
            ${r.comment ? `<div class="md-review-comment">${escapeHtml(r.comment)}</div>` : ''}
            ${r.imageUrls && r.imageUrls.length > 0 ? `
                <div class="md-review-images">
                    ${r.imageUrls.map(url => `<img src="${url}" alt="Review image" class="md-review-img" onclick="openReviewImage(this)" loading="lazy" />`).join('')}
                </div>
            ` : ''}
            ${r.reply ? `
                <div class="md-review-reply">
                    <div class="md-reply-header">
                        <span class="md-reply-icon">🔧</span>
                        <span class="md-reply-author">Mechanic Reply</span>
                        ${r.replyDate ? `<span class="md-reply-date">${formatDate(r.replyDate)}</span>` : ''}
                    </div>
                    <div class="md-reply-text">${escapeHtml(r.reply)}</div>
                </div>
            ` : ''}
            <div class="md-review-footer">
                ${r.reported ? `
                    <span class="md-review-flagged">🚩 Flagged</span>
                ` : `
                    <button class="md-review-report-btn" onclick="reportReview(${r.id})" title="Report this review">🚩 Report</button>
                `}
            </div>
        </div>
    `).join('');
}

// =============================================================================
// Avatar Color Helper
// =============================================================================
function getAvatarColor(name) {
    const colors = ['#6C63FF','#FF6584','#00E676','#FFC107','#FF5722','#9C27B0','#00BCD4','#FF9800'];
    if (!name) return colors[0];
    let hash = 0;
    for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash);
    }
    return colors[Math.abs(hash) % colors.length];
}

// =============================================================================
// Star Selector (for review form)
// =============================================================================
let selectedRating = 0;

document.addEventListener('DOMContentLoaded', () => {
    // Re-bind star selector after DOM is ready
    setTimeout(initStarSelector, 100);
});

function initStarSelector() {
    const stars = document.querySelectorAll('.md-star');
    const label = $('#md-rating-select-label');
    if (!stars.length || !label) return;

    stars.forEach(star => {
        star.addEventListener('mouseenter', () => {
            const val = parseInt(star.dataset.value);
            highlightStars(val);
            label.textContent = getStarLabel(val);
        });
        star.addEventListener('mouseleave', () => {
            highlightStars(selectedRating);
            label.textContent = selectedRating > 0 ? getStarLabel(selectedRating) : 'Select rating';
        });
        star.addEventListener('click', () => {
            selectedRating = parseInt(star.dataset.value);
            highlightStars(selectedRating);
            label.textContent = getStarLabel(selectedRating);
        });
    });
}

function highlightStars(count) {
    document.querySelectorAll('.md-star').forEach(s => {
        const val = parseInt(s.dataset.value);
        s.textContent = val <= count ? '★' : '☆';
        s.style.color = val <= count ? '#FFC107' : 'var(--text-muted)';
    });
}

function getStarLabel(val) {
    const labels = ['', 'Poor', 'Fair', 'Good', 'Very Good', 'Excellent'];
    return labels[val] || '';
}

// =============================================================================
// Review Image Upload Handling
// =============================================================================
let pendingReviewFiles = [];
let pendingReviewUrls = [];

function handleReviewImageSelect(event) {
    pendingReviewFiles = Array.from(event.target.files);
    const namesEl = $('#md-review-file-names');
    if (pendingReviewFiles.length === 0) {
        namesEl.textContent = '';
        return;
    }
    namesEl.textContent = `${pendingReviewFiles.length} file(s) selected: ${pendingReviewFiles.map(f => f.name).join(', ')}`;
}

// =============================================================================
// Submit Review
// =============================================================================
async function submitReview() {
    const comment = $('#md-review-comment')?.value?.trim();
    const errorEl = $('#md-review-form-error');

    if (!errorEl) return;

    if (selectedRating < 1) {
        errorEl.textContent = 'Please select a rating';
        errorEl.style.display = 'block';
        return;
    }

    if (!comment || comment.length < 10) {
        errorEl.textContent = 'Please write a review comment (at least 10 characters)';
        errorEl.style.display = 'block';
        return;
    }

    errorEl.style.display = 'none';

    const submitBtn = $('#md-review-submit-btn');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = '⏳ Submitting...';
    }

    try {
        // Step 1: Create the review
        const review = await apiCall(`/api/mechanics/${mechanicData.id}/reviews`, {
            method: 'POST',
            body: JSON.stringify({
                rating: selectedRating,
                comment: comment
            })
        });

        // Step 2: Upload images if any
        let imageUrls = [];
        if (pendingReviewFiles.length > 0) {
            const formData = new FormData();
            pendingReviewFiles.forEach(file => formData.append('files', file));

            const response = await fetch(`/api/mechanics/${mechanicData.id}/reviews/${review.id}/images`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('jwt_token')}`
                },
                body: formData
            });
            if (response.ok) {
                imageUrls = await response.json();
            }
        }

        // Step 3: Reload mechanic details to show the new review
        await loadMechanicDetails(currentMechanicId);

        // Reset form
        selectedRating = 0;
        highlightStars(0);
        $('#md-review-comment').value = '';
        pendingReviewFiles = [];
        $('#md-review-file-names').textContent = '';
        document.getElementById('md-review-images').value = '';

        showToast('✅ Review submitted successfully!', 'success');

    } catch (e) {
        errorEl.textContent = e.message || 'Failed to submit review';
        errorEl.style.display = 'block';
    } finally {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.textContent = '⭐ Submit Review';
        }
    }
}

// =============================================================================
// Report Review
// =============================================================================
async function reportReview(reviewId) {
    if (!AppState.isAuthenticated) {
        showToast('Please login to report a review', 'info');
        return;
    }

    const reason = prompt('Why are you reporting this review? (optional)');
    if (reason === null) return; // user cancelled

    try {
        await apiCall(`/api/mechanics/${mechanicData.id}/reviews/${reviewId}/report`, {
            method: 'POST',
            body: JSON.stringify({ reason: reason || 'Not specified' })
        });
        showToast('🚩 Review reported. Thank you.', 'success');
        // Reload to reflect reported state
        await loadMechanicDetails(currentMechanicId);
    } catch (e) {
        showToast(e.message || 'Failed to report review', 'error');
    }
}

// =============================================================================
// Review Image Lightbox
// =============================================================================
function openReviewImage(img) {
    // Simple lightbox - could be enhanced with a modal
    const overlay = document.createElement('div');
    overlay.style.cssText = 'position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(0,0,0,0.9);display:flex;align-items:center;justify-content:center;z-index:10000;cursor:pointer;';
    overlay.onclick = () => overlay.remove();

    const largeImg = document.createElement('img');
    largeImg.src = img.src;
    largeImg.style.cssText = 'max-width:90%;max-height:90%;border-radius:12px;object-fit:contain;';
    overlay.appendChild(largeImg);
    document.body.appendChild(overlay);
}

// =============================================================================
// Load Full Reviews (paginated) - called from a "View All" style action
// =============================================================================
let allReviewsPage = 0;
let allReviewsLoading = false;
let allReviewsHasMore = true;
let allReviews = [];

async function loadMoreReviews() {
    if (allReviewsLoading || !allReviewsHasMore) return;
    allReviewsLoading = true;

    try {
        const data = await apiCall(`/api/mechanics/${mechanicData.id}/reviews?page=${allReviewsPage}&size=10`);
        const newReviews = data.content || [];
        if (newReviews.length === 0 || data.last) {
            allReviewsHasMore = false;
        }
        allReviews = allReviews.concat(newReviews);
        allReviewsPage++;
        // Re-render with all reviews
        const m = { ...mechanicData, recentReviews: allReviews };
        // Update only the list, not the whole section
        renderReviewList(allReviews);
    } catch (e) {
        console.error('Failed to load more reviews', e);
    } finally {
        allReviewsLoading = false;
    }
}

function renderReviewList(reviews) {
    const list = $('#md-reviews-list');
    if (reviews.length === 0) {
        list.innerHTML = `
            <div style="text-align:center;padding:2rem;color:var(--text-muted);">
                <div style="font-size:2.5rem;margin-bottom:0.5rem;">💬</div>
                <p>No reviews yet. Be the first to review!</p>
            </div>
        `;
        return;
    }

    list.innerHTML = reviews.map(r => `
        <div class="md-review-card glass-light ${r.reported ? 'md-review-reported' : ''}">
            <div class="md-review-header">
                <div class="md-review-avatar" style="background:${getAvatarColor(r.userFullName)};">${(r.userFullName || 'A').charAt(0).toUpperCase()}</div>
                <div class="md-review-user">
                    <span class="md-review-name">${r.userFullName || 'Anonymous'}</span>
                    <span class="md-review-date">${r.createdAt ? formatDate(r.createdAt) : ''}</span>
                </div>
                <div class="md-review-rating">${getStars(r.rating || 0)}</div>
            </div>
            ${r.comment ? `<div class="md-review-comment">${escapeHtml(r.comment)}</div>` : ''}
            ${r.imageUrls && r.imageUrls.length > 0 ? `
                <div class="md-review-images">
                    ${r.imageUrls.map(url => `<img src="${url}" alt="Review image" class="md-review-img" onclick="openReviewImage(this)" loading="lazy" />`).join('')}
                </div>
            ` : ''}
            ${r.reply ? `
                <div class="md-review-reply">
                    <span class="md-reply-icon">🔧</span>
                    <strong>Mechanic Reply:</strong> ${escapeHtml(r.reply)}
                </div>
            ` : ''}
            <div class="md-review-footer">
                ${r.reported ? `
                    <span class="md-review-flagged">🚩 Flagged</span>
                ` : `
                    <button class="md-review-report-btn" onclick="reportReview(${r.id})" title="Report this review">🚩 Report</button>
                `}
            </div>
        </div>
    `).join('');

    if (allReviewsHasMore) {
        const loadMoreBtn = document.createElement('button');
        loadMoreBtn.className = 'btn-primary';
        loadMoreBtn.textContent = '📄 Load More Reviews';
        loadMoreBtn.style.margin = '1rem auto 0';
        loadMoreBtn.style.display = 'block';
        loadMoreBtn.onclick = loadMoreReviews;
        list.appendChild(loadMoreBtn);
    }
}

// =============================================================================
// Initialize star selector on page load (separate from DOMContentLoaded above)
// =============================================================================
// The initStarSelector is called via setTimeout in DOMContentLoaded above
// Also re-init when tab switches to reviews
function initReviewFeatures() {
    initStarSelector();
}

// =============================================================================
// Render About Section
// =============================================================================
function renderAbout(m) {
    $('#md-about-name').textContent = m.shopName || '—';
    $('#md-about-owner').textContent = m.ownerName || '—';
    $('#md-about-phone').textContent = m.phone || '—';
    $('#md-about-email').textContent = m.email || '—';
    $('#md-about-specialty').textContent = m.specialty || '—';
    $('#md-about-experience').textContent = m.experienceYears != null ? `${m.experienceYears} years` : '—';
    $('#md-about-address').textContent = `${m.address || ''}, ${m.city || ''}, ${m.state || ''} ${m.pincode || ''}`;
    $('#md-about-home').textContent = m.homeServiceAvailable ? '✅ Available' : '❌ Not available';
    $('#md-about-desc').textContent = m.description || 'No description provided.';

    // Map action buttons
    if (m.directionsUrl) $('#md-map-dir').href = m.directionsUrl;
    if (m.phone) $('#md-map-call').href = `tel:${m.phone}`;
}

// =============================================================================
// Render Map
// =============================================================================
function renderMap(m) {
    const container = $('#md-map-container');
    if (!container) return;

    if (!m.latitude || !m.longitude) {
        container.innerHTML = `
            <div class="static-map-fallback" style="height:100%;display:flex;align-items:center;justify-content:center;flex-direction:column;gap:0.5rem;">
                <div style="font-size:3rem;">🗺️</div>
                <p style="color:var(--text-muted);">Location not available</p>
            </div>
        `;
        return;
    }

    const position = { lat: m.latitude, lng: m.longitude };

    // Try Google Maps
    if (window.google && window.google.maps) {
        const map = new google.maps.Map(container, {
            center: position,
            zoom: 15,
            mapTypeControl: false,
            streetViewControl: false,
            fullscreenControl: true,
            zoomControl: true,
            styles: getDetailMapStyles()
        });

        new google.maps.Marker({
            position,
            map,
            title: m.shopName,
            icon: {
                path: 'M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z',
                fillColor: '#6C63FF',
                fillOpacity: 1,
                strokeColor: '#ffffff',
                strokeWeight: 2,
                scale: 1.5,
                anchor: new google.maps.Point(12, 24)
            }
        });

        // Show mechanic location name
        if (m.shopName) {
            const infoWindow = new google.maps.InfoWindow({
                content: `<div style="padding:6px;font-family:Inter,sans-serif;"><strong>${m.shopName}</strong><br>${m.address || ''}</div>`
            });
            infoWindow.open(map);
            setTimeout(() => infoWindow.close(), 3000);
        }

        // If user location, show route
        if (userLat && userLng) {
            new google.maps.Marker({
                position: { lat: userLat, lng: userLng },
                map,
                title: 'You are here',
                icon: {
                    path: google.maps.SymbolPath.CIRCLE,
                    scale: 8,
                    fillColor: '#4285F4',
                    fillOpacity: 1,
                    strokeColor: '#ffffff',
                    strokeWeight: 3
                }
            });
        }
    } else {
        // Static fallback
        container.innerHTML = `
            <div class="static-map-fallback" style="height:100%;display:flex;align-items:center;justify-content:center;flex-direction:column;gap:0.5rem;background:var(--dark-light);border-radius:14px;">
                <div style="font-size:3rem;">🗺️</div>
                <p style="color:var(--text-muted);font-size:0.9rem;">📍 ${m.latitude.toFixed(4)}°N, ${m.longitude.toFixed(4)}°E</p>
                <p style="color:var(--text-muted);font-size:0.8rem;">${m.shopName}</p>
                <a href="${m.directionsUrl || '#'}" target="_blank" class="btn-primary" style="padding:0.5rem 1.5rem;font-size:0.85rem;">
                    🗺️ Open in Google Maps
                </a>
            </div>
        `;
    }
}

function getDetailMapStyles() {
    const isDark = document.body.classList.contains('dark-mode');
    if (isDark) {
        return [
            { elementType: 'geometry', stylers: [{ color: '#242f3e' }] },
            { elementType: 'labels.text.stroke', stylers: [{ color: '#242f3e' }] },
            { elementType: 'labels.text.fill', stylers: [{ color: '#746855' }] },
            { featureType: 'road', elementType: 'geometry', stylers: [{ color: '#38414e' }] },
            { featureType: 'road', elementType: 'labels.text.fill', stylers: [{ color: '#9ca5b3' }] },
            { featureType: 'poi', elementType: 'labels.text.fill', stylers: [{ color: '#d59563' }] },
            { featureType: 'water', elementType: 'geometry', stylers: [{ color: '#17263c' }] }
        ];
    }
    return [];
}

// =============================================================================
// Tab Switching
// =============================================================================
function switchTab(tabName) {
    document.querySelectorAll('.md-tab').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.md-tab-content').forEach(c => c.classList.remove('active'));

    const tab = document.querySelector(`.md-tab[data-tab="${tabName}"]`);
    if (tab) tab.classList.add('active');

    const content = $(`#tab-${tabName}`);
    if (content) content.classList.add('active');

    // Re-init star selector when switching to reviews tab
    if (tabName === 'reviews') {
        setTimeout(initStarSelector, 50);
    }
}

// =============================================================================
// Booking Modal
// =============================================================================
function openBookingModal() {
    if (!AppState.isAuthenticated) {
        showToast('Please login to book a service', 'info');
        return;
    }

    const modal = $('#booking-modal');
    if (!modal) return;

    // Set shop name
    $('#booking-modal-shop').innerHTML = `Booking at <strong>${mechanicData.shopName || 'Shop'}</strong>`;

    // Populate services dropdown
    const select = $('#booking-service');
    select.innerHTML = '<option value="">— Select a service —</option>';
    if (mechanicData.services && mechanicData.services.length > 0) {
        mechanicData.services.forEach(s => {
            const opt = document.createElement('option');
            opt.value = s.serviceName;
            const price = s.price != null ? ` — ₹${Number(s.price).toLocaleString('en-IN')}` : '';
            opt.textContent = `${s.serviceName}${price}`;
            select.appendChild(opt);
        });
    } else {
        select.innerHTML += '<option value="General Service">General Service</option>';
    }

    // Set default date to tomorrow
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const dateInput = $('#booking-date');
    if (dateInput) {
        dateInput.value = tomorrow.toISOString().split('T')[0];
        dateInput.min = new Date().toISOString().split('T')[0];
    }

    modal.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function closeBookingModal() {
    const modal = $('#booking-modal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

async function submitBooking() {
    const service = $('#booking-service')?.value;
    const vehicleType = document.querySelector('input[name="vehicleType"]:checked')?.value || 'CAR';
    const vehicleModel = $('#booking-vehicle-model')?.value?.trim();
    const vehicleNumber = $('#booking-vehicle-number')?.value?.trim();
    const date = $('#booking-date')?.value;
    const description = $('#booking-desc')?.value?.trim();

    if (!service) {
        showToast('Please select a service', 'error');
        return;
    }
    if (!date) {
        showToast('Please select a date', 'error');
        return;
    }

    try {
        await apiCall('/api/bookings', {
            method: 'POST',
            body: JSON.stringify({
                mechanicId: mechanicData.id,
                vehicleType,
                vehicleModel,
                vehicleNumber,
                description,
                bookingDate: date
            })
        });
        showToast('✅ Booking request sent! The mechanic will confirm shortly.', 'success');
        closeBookingModal();
    } catch (e) {
        showToast(e.message || 'Failed to create booking', 'error');
    }
}

// =============================================================================
// Chat Modal
// =============================================================================
function openChatModal() {
    const modal = $('#chat-modal');
    if (!modal) return;

    $('#chat-shop-name').textContent = mechanicData.shopName || 'Mechanic';
    $('#chat-greeting-name').textContent = mechanicData.shopName || 'Mechanic Shop';

    // Reset chat messages (keep greeting)
    const msgs = $('#chat-messages');
    msgs.innerHTML = `
        <div class="chat-msg chat-msg-system">
            <div class="chat-msg-text">👋 Hello! Welcome to <strong>${mechanicData.shopName || 'Mechanic Shop'}</strong>. How can we help you today?</div>
            <div class="chat-msg-time">Just now</div>
        </div>
    `;

    modal.classList.add('active');
    document.body.style.overflow = 'hidden';

    setTimeout(() => {
        const input = $('#chat-input');
        if (input) input.focus();
    }, 300);
}

function closeChatModal() {
    const modal = $('#chat-modal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

function sendChatMessage() {
    const input = $('#chat-input');
    const msgs = $('#chat-messages');
    if (!input || !msgs) return;

    const text = input.value.trim();
    if (!text) return;

    // User message
    const userMsg = document.createElement('div');
    userMsg.className = 'chat-msg chat-msg-user';
    userMsg.innerHTML = `<div class="chat-msg-text">${escapeHtml(text)}</div><div class="chat-msg-time">Just now</div>`;
    msgs.appendChild(userMsg);
    input.value = '';
    msgs.scrollTop = msgs.scrollHeight;

    // Simulate reply
    setTimeout(() => {
        const replies = [
            `Thanks for reaching out! We'll get back to you shortly.`,
            `Sure! We can help with that. Please visit our shop or book an appointment.`,
            `Great question! Our team can assist you with that service.`,
            `Thank you for your interest in ${mechanicData.shopName || 'our shop'}. We'll respond soon!`,
            `We'd love to help! Feel free to call us directly at ${mechanicData.phone || 'our number'} for immediate assistance.`
        ];
        const reply = replies[Math.floor(Math.random() * replies.length)];
        const botMsg = document.createElement('div');
        botMsg.className = 'chat-msg chat-msg-bot';
        botMsg.innerHTML = `<div class="chat-msg-text">${reply}</div><div class="chat-msg-time">Just now</div>`;
        msgs.appendChild(botMsg);
        msgs.scrollTop = msgs.scrollHeight;
    }, 800 + Math.random() * 1200);
}

// =============================================================================
// Utility Functions
// =============================================================================
function getStars(rating) {
    const full = Math.floor(rating);
    const half = rating - full >= 0.5 ? 1 : 0;
    const empty = 5 - full - half;
    return '⭐'.repeat(full) + (half ? '⭐' : '') + '☆'.repeat(empty);
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
}

function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

function goBack() {
    window.history.back();
}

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
    $('#theme-icon').textContent = isDark ? '☀️' : '🌙';
}

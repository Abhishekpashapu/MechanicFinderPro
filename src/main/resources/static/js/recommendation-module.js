/* =============================================================================
   MechanicFinderPro - AI Recommendation Module
   Suggests fixes, estimates cost/time, recommends mechanics
   ============================================================================= */

const AiRecommendation = (function () {
    'use strict';

    let lastResult = null;
    let selectedVehicleType = null;

    // =========================================================================
    // INIT
    // =========================================================================
    function init() {
        // Nothing special needed
    }

    // =========================================================================
    // SET VEHICLE TYPE FROM OUTSIDE (bike/car wizards)
    // =========================================================================
    function setVehicleType(type) {
        selectedVehicleType = type;
        document.getElementById('ai-vehicle-type').value = type.toUpperCase();
    }

    // =========================================================================
    // ANALYZE PROBLEM – FULL RECOMMENDATION
    // =========================================================================
    async function analyzeProblem() {
        const vehicleType = document.getElementById('ai-vehicle-type').value;
        const problem = document.getElementById('ai-problem-input').value.trim();

        if (!vehicleType) { showToast('Please select a vehicle type first', 'error'); return; }
        if (!problem || problem.length < 5) {
            showToast('Please describe your problem in detail (min 5 characters)', 'error');
            return;
        }

        const resultsEl = document.getElementById('ai-results');
        const loadingEl = document.getElementById('ai-loading');
        const btn = document.getElementById('ai-analyze-btn');

        // Show loading
        loadingEl.style.display = 'block';
        resultsEl.style.display = 'none';
        btn.disabled = true;
        btn.textContent = '⏳ Analyzing...';

        try {
            // Get user location if available
            let lat = null, lng = null;
            if (typeof currentLatitude !== 'undefined' && currentLatitude) {
                lat = currentLatitude;
                lng = currentLongitude;
            }

            const request = {
                vehicleType: vehicleType,
                problemDescription: problem,
                userLatitude: lat,
                userLongitude: lng,
                maxMechanics: 5
            };

            const result = await apiCall('/api/ai/recommend', {
                method: 'POST',
                body: JSON.stringify(request)
            });

            lastResult = result;
            renderResults(result);
            resultsEl.style.display = 'block';
            resultsEl.scrollIntoView({ behavior: 'smooth', block: 'start' });

        } catch (e) {
            showToast(e.message || 'Analysis failed. Please try again.', 'error');
        } finally {
            loadingEl.style.display = 'none';
            btn.disabled = false;
            btn.textContent = '🔍 Analyze with AI';
        }
    }

    // =========================================================================
    // RENDER RESULTS
    // =========================================================================
    function renderResults(result) {
        // --- Best Match ---
        const bestMatchEl = document.getElementById('ai-best-match');
        if (result.hasMatch && result.bestMatch) {
            const bm = result.bestMatch;
            bestMatchEl.innerHTML = `
                <div class="ai-match-header">
                    <span class="ai-category-badge">${escapeHtml(bm.problemCategory)}</span>
                    <span class="ai-confidence">${Math.round(bm.confidenceScore * 100)}% match</span>
                </div>
                <h4 class="ai-match-title">${escapeHtml(bm.problemDescription)}</h4>
                <div class="ai-fix-section">
                    <h5>🛠️ Suggested Fix</h5>
                    <p>${escapeHtml(bm.suggestedFix)}</p>
                </div>
                ${bm.requiredParts ? `
                    <div class="ai-parts-section">
                        <h5>🔧 Required Parts</h5>
                        <p>${escapeHtml(bm.requiredParts)}</p>
                    </div>
                ` : ''}
                <div class="ai-difficulty">
                    <span class="ai-diff-badge ${(bm.difficultyLevel || '').toLowerCase()}">${bm.difficultyLevel || 'N/A'}</span>
                </div>
            `;
        } else {
            bestMatchEl.innerHTML = `
                <div class="ai-no-match">
                    <p>${escapeHtml(result.fallbackMessage || 'No exact match found.')}</p>
                </div>
            `;
        }

        // --- Cost Estimate ---
        const costEl = document.getElementById('ai-cost-estimate');
        if (result.costEstimate && result.hasMatch) {
            const ce = result.costEstimate;
            costEl.innerHTML = `
                <div class="ai-cost-value">₹${formatCurrency(ce.estimatedCostMin)} – ₹${formatCurrency(ce.estimatedCostMax)}</div>
                <div class="ai-cost-avg">Average: ₹${formatCurrency(ce.estimatedCostAverage)}</div>
                <div class="ai-cost-range">${ce.priceRange || 'Standard'} Range</div>
                <div class="ai-cost-note">${escapeHtml(ce.note || '')}</div>
            `;
        } else {
            costEl.innerHTML = `<div class="ai-no-data">Unable to estimate cost. Please consult a mechanic.</div>`;
        }

        // --- Time Estimate ---
        const timeEl = document.getElementById('ai-time-estimate');
        if (result.timeEstimate && result.hasMatch) {
            const te = result.timeEstimate;
            timeEl.innerHTML = `
                <div class="ai-time-value">${escapeHtml(te.estimatedTimeRange)}</div>
                <div class="ai-time-diff">Difficulty: ${te.difficultyLevel || 'N/A'}</div>
                <div class="ai-time-note">${escapeHtml(te.note || '')}</div>
            `;
        } else {
            timeEl.innerHTML = `<div class="ai-no-data">Unable to estimate time. Please consult a mechanic.</div>`;
        }

        // --- All Suggestions ---
        const allSuggestionsEl = document.getElementById('ai-all-suggestions');
        if (result.allSuggestions && result.allSuggestions.length > 1) {
            allSuggestionsEl.innerHTML = `
                <h4 style="margin-bottom:0.75rem;">🔄 Other Possible Issues</h4>
                ${result.allSuggestions.slice(1).map(s => `
                    <div class="ai-alt-item glass-light">
                        <div class="ai-alt-header">
                            <span class="ai-alt-cat">${escapeHtml(s.problemCategory)}</span>
                            <span class="ai-alt-conf">${Math.round(s.confidenceScore * 100)}%</span>
                        </div>
                        <p class="ai-alt-desc">${escapeHtml(s.problemDescription)}</p>
                        <p class="ai-alt-fix"><strong>Fix:</strong> ${escapeHtml(s.suggestedFix)}</p>
                    </div>
                `).join('')}
            `;
            allSuggestionsEl.style.display = 'block';
        } else {
            allSuggestionsEl.style.display = 'none';
        }

        // --- Mechanic Recommendations ---
        const mechsEl = document.getElementById('ai-mechanics');
        if (result.recommendedMechanics && result.recommendedMechanics.length > 0) {
            mechsEl.innerHTML = result.recommendedMechanics.map(m => `
                <div class="ai-mech-card glass-light">
                    <div class="ai-mech-header">
                        <span class="ai-mech-shop">🔧 ${escapeHtml(m.shopName)}</span>
                        <span class="ai-mech-score">${m.score} score</span>
                    </div>
                    <div class="ai-mech-meta">
                        <span class="ai-mech-rating">⭐ ${m.rating || 'N/A'} (${m.reviewCount || 0} reviews)</span>
                        <span class="ai-mech-dist">📍 ${m.distanceKm || '?'} km</span>
                        <span class="ai-mech-city">${escapeHtml(m.city || '')}</span>
                    </div>
                    <div class="ai-mech-reason">🎯 ${escapeHtml(m.recommendationReason || '')}</div>
                    <div class="ai-mech-actions">
                        <button class="btn-sm" onclick="window.location.href='/mechanic/${m.id}'">View Profile</button>
                        <button class="btn-sm" onclick="window.open('https://www.google.com/maps/dir/?api=1&destination=${escapeHtml(m.address)},${escapeHtml(m.city)}', '_blank')">📍 Directions</button>
                    </div>
                </div>
            `).join('');
        } else {
            mechsEl.innerHTML = `
                <div class="ai-no-data">Enable location services or search for mechanics manually.</div>
            `;
        }
    }

    // =========================================================================
    // SHOW IN MODAL (for use from bike/car wizards)
    // =========================================================================
    function showAiModal(vehicleType, problemDesc) {
        document.getElementById('ai-vehicle-type').value = vehicleType.toUpperCase();
        document.getElementById('ai-problem-input').value = problemDesc;
        document.getElementById('ai-results').style.display = 'none';
        document.getElementById('ai-loading').style.display = 'none';

        const modal = document.getElementById('ai-modal');
        if (modal) {
            modal.classList.add('active');
        }

        // Auto-analyze after a short delay
        setTimeout(() => analyzeProblem(), 300);
    }

    function closeAiModal() {
        const modal = document.getElementById('ai-modal');
        if (modal) modal.classList.remove('active');
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    function formatCurrency(val) {
        if (val === null || val === undefined) return '0';
        const num = typeof val === 'number' ? val : parseFloat(val);
        if (isNaN(num)) return '0';
        return num.toLocaleString('en-IN', { maximumFractionDigits: 0 });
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
    return {
        init,
        setVehicleType,
        analyzeProblem,
        showAiModal,
        closeAiModal
    };
})();

// Auto-init
document.addEventListener('DOMContentLoaded', () => AiRecommendation.init());

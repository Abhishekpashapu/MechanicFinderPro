/* =============================================================================
   MechanicFinderPro - Bike Module (Wizard + Admin)
   ============================================================================= */

// =============================================================================
// Bike Wizard State
// =============================================================================
const BikeWizard = {
    step: 0,
    steps: ['company', 'model', 'fuel', 'year', 'problems', 'confirm'],
    data: {
        company: null,
        model: null,
        fuelType: null,
        year: null,
        variant: null,
        problems: [],
        selectedProblem: null
    }
};

// =============================================================================
// Initialize Bike Module
// =============================================================================
function initBikeModule() {
    const section = $('#bike-module-section');
    if (!section) return;
    renderBikeWizard();
    loadCompanies();
}

// =============================================================================
// Render Wizard Shell
// =============================================================================
function renderBikeWizard() {
    const section = $('#bike-module-section');
    if (!section) return;

    section.innerHTML = `
        <div class="dashboard-section">
            <div class="section-header">
                <h2>🏍️ <span class="gradient-text">Bike Problem Finder</span></h2>
                <p>Select your bike to find common problems and estimated repair costs</p>
            </div>

            <!-- Step Indicators -->
            <div class="bike-wizard-steps" id="bike-wizard-steps">
                <div class="bws-step active" data-step="0">
                    <div class="bws-circle">1</div>
                    <div class="bws-label">Company</div>
                </div>
                <div class="bws-connector"></div>
                <div class="bws-step" data-step="1">
                    <div class="bws-circle">2</div>
                    <div class="bws-label">Model</div>
                </div>
                <div class="bws-connector"></div>
                <div class="bws-step" data-step="2">
                    <div class="bws-circle">3</div>
                    <div class="bws-label">Fuel</div>
                </div>
                <div class="bws-connector"></div>
                <div class="bws-step" data-step="3">
                    <div class="bws-circle">4</div>
                    <div class="bws-label">Year</div>
                </div>
                <div class="bws-connector"></div>
                <div class="bws-step" data-step="4">
                    <div class="bws-circle">5</div>
                    <div class="bws-label">Problems</div>
                </div>
            </div>

            <!-- Wizard Content Area -->
            <div class="bike-wizard-content glass" id="bike-wizard-content">
                <div class="wizard-loader">
                    <div class="loader" style="width:40px;height:40px;border-width:3px;margin:0 auto 1rem;"></div>
                    <p style="color:var(--text-muted);">Loading companies...</p>
                </div>
            </div>

            <!-- Navigation Buttons -->
            <div class="bike-wizard-nav" id="bike-wizard-nav">
                <button class="btn-secondary" id="bike-wiz-prev" onclick="bikeWizardPrev()" style="visibility:hidden;">
                    ← Back
                </button>
                <div style="flex:1;"></div>
                <button class="btn-primary" id="bike-wiz-next" onclick="bikeWizardNext()" style="display:none;">
                    Next →
                </button>
            </div>
        </div>

        <!-- Confirmation Modal -->
        <div class="modal-overlay" id="bike-confirm-modal">
            <div class="modal glass" style="max-width:500px;">
                <button class="modal-close" onclick="closeBikeConfirmModal()">✕</button>
                <div style="text-align:center;margin-bottom:1.5rem;">
                    <div style="font-size:3rem;margin-bottom:0.5rem;">🔧</div>
                    <h2>Confirm Your Problem</h2>
                </div>
                <div id="bike-confirm-details" class="bike-confirm-details"></div>
                <div style="display:flex;gap:1rem;margin-top:1.5rem;">
                    <button class="btn-secondary" onclick="closeBikeConfirmModal()" style="flex:1;">Cancel</button>
                    <button class="btn-primary" onclick="bikeConfirmBooking()" style="flex:1;">
                        Confirm & Find Mechanic →
                    </button>
                </div>
            </div>
        </div>
    `;
}

// =============================================================================
// Step 1: Load Companies
// =============================================================================
async function loadCompanies() {
    const content = $('#bike-wizard-content');
    if (!content) return;

    try {
        const companies = await apiCall('/api/bike/companies');
        if (!companies || companies.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <div style="font-size:3rem;margin-bottom:1rem;">🏍️</div>
                    <h3>No Bike Companies Available</h3>
                    <p style="color:var(--text-muted);">Please check back later. New companies are added regularly.</p>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 1</span>
                <h3>Select Your Bike Company</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">Choose the manufacturer of your bike</p>
            </div>
            <div class="bike-grid" id="company-grid">
                ${companies.map(c => `
                    <div class="bike-select-card glass" onclick="selectCompany(${c.id}, '${c.name}')">
                        <div class="bsc-icon">🏢</div>
                        <div class="bsc-name">${c.name}</div>
                        <div class="bsc-count">${c.modelCount} models</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateStepIndicator(0);
    } catch (error) {
        content.innerHTML = `
            <div class="wizard-empty">
                <div style="font-size:3rem;margin-bottom:1rem;">⚠️</div>
                <h3>Unable to Load Companies</h3>
                <p style="color:var(--text-muted);">${error.message}</p>
                <button class="btn-primary" onclick="loadCompanies()" style="margin-top:1rem;">Retry</button>
            </div>
        `;
    }
}

// =============================================================================
// Step 2: Select Company → Load Models
// =============================================================================
function selectCompany(id, name) {
    BikeWizard.data.company = { id, name };
    BikeWizard.step = 0;
    loadModels();
}

async function loadModels() {
    const content = $('#bike-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader" style="width:40px;height:40px;border-width:3px;margin:0 auto 1rem;"></div><p style="color:var(--text-muted);">Loading models...</p></div>`;

    try {
        const models = await apiCall(`/api/bike/companies/${BikeWizard.data.company.id}/models`);
        if (!models || models.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No models available for ${BikeWizard.data.company.name}.</p>
                    <button class="btn-secondary" onclick="loadCompanies()">← Back to Companies</button>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 2</span>
                <h3>Select Model</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCompanies()">${BikeWizard.data.company.name}</span>
                    <span> → Choose your model</span>
                </p>
            </div>
            <div class="bike-grid" id="model-grid">
                ${models.map(m => `
                    <div class="bike-select-card glass" onclick="selectModel(${m.id}, '${m.name}')">
                        <div class="bsc-icon">🏍️</div>
                        <div class="bsc-name">${m.name}</div>
                        <div class="bsc-count">${m.variantCount} variants</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateStepIndicator(1);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadCompanies()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 3: Select Model → Load Fuel Types
// =============================================================================
function selectModel(id, name) {
    BikeWizard.data.model = { id, name };
    BikeWizard.step = 1;
    loadFuelTypes();
}

async function loadFuelTypes() {
    const content = $('#bike-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading fuel options...</p></div>`;

    try {
        const fuelTypes = await apiCall(`/api/bike/models/${BikeWizard.data.model.id}/fuel-types`);
        if (!fuelTypes || fuelTypes.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No fuel type data for ${BikeWizard.data.model.name}.</p>
                    <button class="btn-secondary" onclick="loadModels()">← Back to Models</button>
                </div>
            `;
            return;
        }

        const fuelIcons = { Petrol: '⛽', Diesel: '🛢️', Electric: '⚡', CNG: '🔥' };

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 3</span>
                <h3>Select Fuel Type</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCompanies()">${BikeWizard.data.company.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadModels()">${BikeWizard.data.model.name}</span>
                    <span> → Choose fuel type</span>
                </p>
            </div>
            <div class="bike-grid bike-grid-sm" id="fuel-grid">
                ${fuelTypes.map(ft => `
                    <div class="bike-select-card bike-select-sm glass" onclick="selectFuelType('${ft}')">
                        <div class="bsc-icon">${fuelIcons[ft] || '⛽'}</div>
                        <div class="bsc-name">${ft}</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateStepIndicator(2);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadModels()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 4: Select Fuel Type → Load Years
// =============================================================================
function selectFuelType(fuelType) {
    BikeWizard.data.fuelType = fuelType;
    BikeWizard.step = 2;
    loadYears();
}

async function loadYears() {
    const content = $('#bike-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading available years...</p></div>`;

    try {
        const years = await apiCall(`/api/bike/models/${BikeWizard.data.model.id}/years?fuelType=${BikeWizard.data.fuelType}`);
        if (!years || years.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No ${BikeWizard.data.fuelType} variants found for ${BikeWizard.data.model.name}.</p>
                    <button class="btn-secondary" onclick="loadFuelTypes()">← Back to Fuel Types</button>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 4</span>
                <h3>Select Manufacturing Year</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCompanies()">${BikeWizard.data.company.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadModels()">${BikeWizard.data.model.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadFuelTypes()">${BikeWizard.data.fuelType}</span>
                    <span> → Choose year</span>
                </p>
            </div>
            <div class="bike-grid bike-grid-years" id="year-grid">
                ${years.map(y => `
                    <div class="bike-select-card bike-select-year glass" onclick="selectYear(${y})">
                        <div class="bsc-icon">📅</div>
                        <div class="bsc-name">${y}</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateStepIndicator(3);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadFuelTypes()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 5: Select Year → Resolve Variant → Load Problems
// =============================================================================
async function selectYear(year) {
    BikeWizard.data.year = year;
    BikeWizard.step = 3;
    await loadProblems();
}

async function loadProblems() {
    const content = $('#bike-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Finding common problems...</p></div>`;

    try {
        // Resolve variant first
        const variant = await apiCall(`/api/bike/variants/resolve?modelId=${BikeWizard.data.model.id}&fuelType=${BikeWizard.data.fuelType}&year=${BikeWizard.data.year}`);
        BikeWizard.data.variant = variant;

        // Get problems
        const problems = await apiCall(`/api/bike/variants/${variant.id}/problems`);
        BikeWizard.data.problems = problems || [];

        if (!problems || problems.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <div style="font-size:3rem;margin-bottom:1rem;">✅</div>
                    <h3>No Common Problems Listed</h3>
                    <p style="color:var(--text-muted);">No known common issues for ${BikeWizard.data.company.name} ${BikeWizard.data.model.name} (${BikeWizard.data.fuelType}, ${BikeWizard.data.year}).</p>
                    <p style="color:var(--text-muted);font-size:0.85rem;">You can still search for a mechanic to inspect your bike.</p>
                    <button class="btn-primary" onclick="skipToMechanic()" style="margin-top:1rem;">
                        Find a Mechanic →
                    </button>
                    <button class="btn-secondary" onclick="loadYears()" style="margin-top:0.5rem;">← Change Year</button>
                </div>
            `;
            updateStepIndicator(4);
            return;
        }

        const severityColors = { low: '#00D2FF', medium: '#FFD600', high: '#FF6584' };
        const severityLabels = { low: 'Low', medium: 'Medium', high: 'High' };

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 5</span>
                <h3>Common Problems</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    ${BikeWizard.data.company.name} ${BikeWizard.data.model.name} • ${BikeWizard.data.fuelType} • ${BikeWizard.data.year}
                    <span style="cursor:pointer;color:var(--primary-light);margin-left:0.5rem;" onclick="loadYears()">[Change]</span>
                </p>
            </div>
            <div class="bike-problems-list" id="problems-list">
                ${problems.map((p, i) => `
                    <div class="bike-problem-card glass" onclick="selectProblem(${i})" id="problem-${i}">
                        <div class="bpc-left">
                            <div class="bpc-severity" style="background:${severityColors[p.severity] || '#6C63FF'}">
                                ${p.severity === 'high' ? '!' : p.severity === 'medium' ? '!!' : 'i'}
                            </div>
                            <div class="bpc-info">
                                <div class="bpc-name">${p.problemName}</div>
                                <div class="bpc-desc">${p.description || 'No description available.'}</div>
                            </div>
                        </div>
                        <div class="bpc-right">
                            <div class="bpc-severity-label" style="color:${severityColors[p.severity] || '#6C63FF'}">
                                ${severityLabels[p.severity] || 'Medium'}
                            </div>
                            ${p.estimatedCost ? `<div class="bpc-cost">₹${Number(p.estimatedCost).toLocaleString('en-IN')}</div>` : ''}
                            <div class="bpc-select-icon">○</div>
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
        updateStepIndicator(4);
    } catch (error) {
        content.innerHTML = `
            <div class="wizard-empty">
                <p>${error.message}</p>
                <button class="btn-secondary" onclick="loadYears()">← Change Year</button>
            </div>
        `;
    }
}

// =============================================================================
// Select Problem → Show Confirm Button
// =============================================================================
function selectProblem(index) {
    BikeWizard.data.selectedProblem = BikeWizard.data.problems[index];
    BikeWizard.step = 4;

    // Highlight selected
    document.querySelectorAll('.bike-problem-card').forEach(el => el.classList.remove('selected'));
    const card = $(`#problem-${index}`);
    if (card) card.classList.add('selected');

    // Update select icon
    document.querySelectorAll('.bpc-select-icon').forEach(el => el.textContent = '○');
    const icon = card?.querySelector('.bpc-select-icon');
    if (icon) icon.textContent = '●';

    // Show next button
    const nextBtn = $('#bike-wiz-next');
    if (nextBtn) {
        nextBtn.style.display = 'flex';
        nextBtn.innerHTML = 'Confirm & Continue →';
        nextBtn.onclick = openBikeConfirmModal;
    }
}

// =============================================================================
// Confirmation Modal
// =============================================================================
function openBikeConfirmModal() {
    const overlay = $('#bike-confirm-modal');
    const details = $('#bike-confirm-details');
    if (!overlay || !details) return;

    const p = BikeWizard.data.selectedProblem;
    if (!p) return;

    const severityColors = { low: '#00D2FF', medium: '#FFD600', high: '#FF6584' };

    details.innerHTML = `
        <div class="confirm-section">
            <div class="confirm-row">
                <span class="confirm-label">Bike</span>
                <span class="confirm-value">${BikeWizard.data.company.name} ${BikeWizard.data.model.name}</span>
            </div>
            <div class="confirm-row">
                <span class="confirm-label">Fuel</span>
                <span class="confirm-value">${BikeWizard.data.fuelType}</span>
            </div>
            <div class="confirm-row">
                <span class="confirm-label">Year</span>
                <span class="confirm-value">${BikeWizard.data.year}</span>
            </div>
            <div class="confirm-divider"></div>
            <div class="confirm-row">
                <span class="confirm-label">Problem</span>
                <span class="confirm-value" style="font-weight:700;">${p.problemName}</span>
            </div>
            ${p.description ? `<div class="confirm-row"><span class="confirm-label">Details</span><span class="confirm-value" style="color:var(--text-muted);font-size:0.9rem;">${p.description}</span></div>` : ''}
            <div class="confirm-row">
                <span class="confirm-label">Severity</span>
                <span class="confirm-value" style="color:${severityColors[p.severity] || '#6C63FF'};font-weight:600;">${p.severity.toUpperCase()}</span>
            </div>
            ${p.estimatedCost ? `<div class="confirm-row"><span class="confirm-label">Est. Cost</span><span class="confirm-value" style="font-size:1.3rem;font-weight:800;color:var(--primary-light);">₹${Number(p.estimatedCost).toLocaleString('en-IN')}</span></div>` : ''}
        </div>
    `;

    overlay.classList.add('active');
    document.body.style.overflow = 'hidden';
}

function closeBikeConfirmModal() {
    const overlay = $('#bike-confirm-modal');
    if (overlay) overlay.classList.remove('active');
    document.body.style.overflow = '';
}

function bikeConfirmBooking() {
    closeBikeConfirmModal();
    showToast('🔧 Problem confirmed! Finding mechanics near you...', 'success');
    // Redirect to mechanics section with search context
    setTimeout(() => {
        window.location.href = `/#mechanics-section?search=${encodeURIComponent(BikeWizard.data.selectedProblem.problemName)}&vehicle=bike`;
    }, 1000);
}

function skipToMechanic() {
    showToast('🔍 Finding mechanics for your bike...', 'info');
    setTimeout(() => {
        window.location.href = `/#mechanics-section?vehicle=bike&q=${encodeURIComponent(BikeWizard.data.model.name)}`;
    }, 800);
}

// =============================================================================
// Navigation
// =============================================================================
function bikeWizardPrev() {
    if (BikeWizard.step <= 0) return;
    BikeWizard.step--;

    switch (BikeWizard.step) {
        case 0: loadCompanies(); break;
        case 1: loadModels(); break;
        case 2: loadFuelTypes(); break;
        case 3: loadYears(); break;
        case 4: loadProblems(); break;
    }

    const nextBtn = $('#bike-wiz-next');
    if (nextBtn) {
        nextBtn.style.display = 'none';
        nextBtn.onclick = bikeWizardNext;
    }
}

function bikeWizardNext() {
    // Handled by individual step selections
}

// =============================================================================
// Update Step Indicator
// =============================================================================
function updateStepIndicator(activeStep) {
    const steps = document.querySelectorAll('.bws-step');
    const connectors = document.querySelectorAll('.bws-connector');

    steps.forEach((step, i) => {
        step.classList.remove('active', 'completed');
        if (i < activeStep) {
            step.classList.add('completed');
            step.querySelector('.bws-circle').textContent = '✓';
        } else if (i === activeStep) {
            step.classList.add('active');
        }
    });

    connectors.forEach((conn, i) => {
        conn.classList.toggle('completed', i < activeStep);
    });

    // Show/hide prev button
    const prevBtn = $('#bike-wiz-prev');
    if (prevBtn) {
        prevBtn.style.visibility = activeStep > 0 ? 'visible' : 'hidden';
    }
}

// =============================================================================
// ADMIN: Bike Management Panel (for admin users)
// =============================================================================
let bikeAdminState = {
    companies: [],
    models: [],
    variants: [],
    problems: [],
    activeTab: 'companies'
};

async function initBikeAdmin() {
    if (!AppState.isAuthenticated || AppState.user?.role !== 'ADMIN') return;

    const panel = $('#bike-admin-panel');
    if (!panel) return;

    renderAdminPanel();
    await loadAdminCompanies();
}

function renderAdminPanel() {
    const panel = $('#bike-admin-panel');
    if (!panel) return;

    panel.innerHTML = `
        <div class="dashboard-section">
            <div class="section-header" style="display:flex;justify-content:space-between;align-items:center;">
                <div>
                    <h2>⚙️ <span class="gradient-text">Bike Admin Panel</span></h2>
                    <p style="color:var(--text-muted);font-size:0.9rem;">Manage bike companies, models, variants, and common problems</p>
                </div>
            </div>

            <!-- Admin Tabs -->
            <div class="admin-tabs">
                <button class="admin-tab active" data-tab="companies" onclick="switchAdminTab('companies')">🏢 Companies</button>
                <button class="admin-tab" data-tab="models" onclick="switchAdminTab('models')">🏍️ Models</button>
                <button class="admin-tab" data-tab="variants" onclick="switchAdminTab('variants')">🔧 Variants</button>
                <button class="admin-tab" data-tab="problems" onclick="switchAdminTab('problems')">🛡️ Problems</button>
            </div>

            <!-- Admin Content -->
            <div class="admin-content glass" id="admin-content">
                <div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading...</p></div>
            </div>
        </div>
    `;
}

function switchAdminTab(tab) {
    bikeAdminState.activeTab = tab;
    document.querySelectorAll('.admin-tab').forEach(t => t.classList.toggle('active', t.dataset.tab === tab));

    switch (tab) {
        case 'companies': loadAdminCompanies(); break;
        case 'models': loadAdminModels(); break;
        case 'variants': loadAdminVariants(); break;
        case 'problems': loadAdminProblems(); break;
    }
}

// -- Admin: Companies --
async function loadAdminCompanies() {
    const content = $('#admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const companies = await apiCall('/api/admin/bike/companies');
        bikeAdminState.companies = companies || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Companies (${companies.length})</h3>
                <button class="btn-primary" onclick="showAddCompanyForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Company</button>
            </div>
            <div class="admin-table-container">
                <table class="admin-table">
                    <thead><tr><th>ID</th><th>Name</th><th>Slug</th><th>Active</th><th>Models</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${companies.map(c => `
                            <tr>
                                <td>${c.id}</td>
                                <td><strong>${c.name}</strong></td>
                                <td style="color:var(--text-muted);font-size:0.85rem;">${c.slug}</td>
                                <td>${c.isActive ? '✅' : '❌'}</td>
                                <td>${c.modelCount}</td>
                                <td>
                                    <button class="btn-sm" onclick="editCompany(${c.id},'${c.name}')">✏️</button>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteCompany(${c.id})">🗑️</button>
                                </td>
                            </tr>
                        `).join('')}
                        ${companies.length === 0 ? '<tr><td colspan="6" style="text-align:center;color:var(--text-muted);padding:2rem;">No companies yet.</td></tr>' : ''}
                    </tbody>
                </table>
            </div>
        `;
    } catch (error) {
        content.innerHTML = `<p style="color:var(--text-muted);text-align:center;padding:2rem;">Error: ${error.message}</p>`;
    }
}

function showAddCompanyForm() {
    const name = prompt('Enter company name:');
    if (!name || !name.trim()) return;
    createCompany(name.trim());
}

async function createCompany(name) {
    try {
        await apiCall('/api/admin/bike/companies', {
            method: 'POST',
            body: JSON.stringify({ name, isActive: true })
        });
        showToast('✅ Company created!', 'success');
        loadAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function editCompany(id, currentName) {
    const name = prompt('Edit company name:', currentName);
    if (!name || !name.trim()) return;
    updateCompany(id, name.trim());
}

async function updateCompany(id, name) {
    try {
        await apiCall(`/api/admin/bike/companies/${id}`, {
            method: 'PUT',
            body: JSON.stringify({ name, isActive: true })
        });
        showToast('✅ Company updated!', 'success');
        loadAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteCompany(id) {
    if (!confirm('Are you sure you want to deactivate this company?')) return;
    try {
        await apiCall(`/api/admin/bike/companies/${id}`, { method: 'DELETE' });
        showToast('✅ Company deactivated', 'success');
        loadAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Models --
async function loadAdminModels() {
    const content = $('#admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const models = await apiCall('/api/admin/bike/models');
        bikeAdminState.models = models || [];

        // Get companies for the form dropdown
        const companies = bikeAdminState.companies.length > 0
            ? bikeAdminState.companies
            : await apiCall('/api/admin/bike/companies');

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Models (${models.length})</h3>
                <button class="btn-primary" onclick="showAddModelForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Model</button>
            </div>
            <div class="admin-table-container">
                <table class="admin-table">
                    <thead><tr><th>ID</th><th>Company</th><th>Name</th><th>Active</th><th>Variants</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${models.map(m => `
                            <tr>
                                <td>${m.id}</td>
                                <td>${m.companyName || 'N/A'}</td>
                                <td><strong>${m.name}</strong></td>
                                <td>${m.isActive ? '✅' : '❌'}</td>
                                <td>${m.variantCount || 0}</td>
                                <td>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteModel(${m.id})">🗑️</button>
                                </td>
                            </tr>
                        `).join('')}
                        ${models.length === 0 ? '<tr><td colspan="6" style="text-align:center;color:var(--text-muted);padding:2rem;">No models yet.</td></tr>' : ''}
                    </tbody>
                </table>
            </div>
        `;
    } catch (error) {
        content.innerHTML = `<p style="color:var(--text-muted);text-align:center;padding:2rem;">Error: ${error.message}</p>`;
    }
}

function showAddModelForm() {
    const companies = bikeAdminState.companies;
    if (!companies || companies.length === 0) {
        showToast('Please add a company first', 'info');
        return;
    }

    const companyOptions = companies.map(c => `${c.id}: ${c.name}`).join('\n');
    const companyInput = prompt(`Enter Company ID:\n${companyOptions}`);
    if (!companyInput) return;
    const companyId = parseInt(companyInput);
    if (!companies.find(c => c.id === companyId)) {
        showToast('Invalid company ID', 'error');
        return;
    }

    const name = prompt('Enter model name:');
    if (!name || !name.trim()) return;

    createModel(companyId, name.trim());
}

async function createModel(companyId, name) {
    try {
        await apiCall('/api/admin/bike/models', {
            method: 'POST',
            body: JSON.stringify({ companyId, name, isActive: true })
        });
        showToast('✅ Model created!', 'success');
        loadAdminModels();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteModel(id) {
    if (!confirm('Deactivate this model?')) return;
    try {
        await apiCall(`/api/admin/bike/models/${id}`, { method: 'DELETE' });
        showToast('✅ Model deactivated', 'success');
        loadAdminModels();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Variants --
async function loadAdminVariants() {
    const content = $('#admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const variants = await apiCall('/api/admin/bike/variants');
        bikeAdminState.variants = variants || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Variants (${variants.length})</h3>
                <button class="btn-primary" onclick="showAddVariantForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Variant</button>
            </div>
            <div class="admin-table-container" style="max-height:400px;overflow-y:auto;">
                <table class="admin-table">
                    <thead><tr><th>ID</th><th>Model</th><th>Fuel</th><th>Year</th><th>Active</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${variants.map(v => `
                            <tr>
                                <td>${v.id}</td>
                                <td>${v.modelName || 'N/A'}</td>
                                <td>${v.fuelType}</td>
                                <td>${v.year}</td>
                                <td>${v.isActive ? '✅' : '❌'}</td>
                                <td>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteVariant(${v.id})">🗑️</button>
                                </td>
                            </tr>
                        `).join('')}
                        ${variants.length === 0 ? '<tr><td colspan="6" style="text-align:center;color:var(--text-muted);padding:2rem;">No variants yet.</td></tr>' : ''}
                    </tbody>
                </table>
            </div>
        `;
    } catch (error) {
        content.innerHTML = `<p style="color:var(--text-muted);text-align:center;padding:2rem;">Error: ${error.message}</p>`;
    }
}

function showAddVariantForm() {
    const models = bikeAdminState.models;
    if (!models || models.length === 0) {
        showToast('Please add a model first', 'info');
        return;
    }

    const modelId = prompt('Enter Model ID:');
    if (!modelId) return;
    const fuelType = prompt('Enter fuel type (Petrol/Diesel/Electric/CNG):');
    if (!fuelType) return;
    const year = prompt('Enter year (e.g., 2024):');
    if (!year) return;

    createVariant(parseInt(modelId), fuelType.trim(), parseInt(year));
}

async function createVariant(modelId, fuelType, year) {
    try {
        await apiCall('/api/admin/bike/variants', {
            method: 'POST',
            body: JSON.stringify({ modelId, fuelType, year, isActive: true })
        });
        showToast('✅ Variant created!', 'success');
        loadAdminVariants();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteVariant(id) {
    if (!confirm('Deactivate this variant?')) return;
    try {
        await apiCall(`/api/admin/bike/variants/${id}`, { method: 'DELETE' });
        showToast('✅ Variant deactivated', 'success');
        loadAdminVariants();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Problems --
async function loadAdminProblems() {
    const content = $('#admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const problems = await apiCall('/api/admin/bike/problems');
        bikeAdminState.problems = problems || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Problems (${problems.length})</h3>
                <button class="btn-primary" onclick="showAddProblemForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Problem</button>
            </div>
            <div class="admin-table-container" style="max-height:400px;overflow-y:auto;">
                <table class="admin-table">
                    <thead><tr><th>ID</th><th>Variant</th><th>Problem</th><th>Severity</th><th>Est. Cost</th><th>Active</th><th>Actions</th></tr></thead>
                    <tbody>
                        ${problems.map(p => `
                            <tr>
                                <td>${p.id}</td>
                                <td style="font-size:0.85rem;">#${p.variantId}</td>
                                <td><strong>${p.problemName}</strong></td>
                                <td><span style="color:${p.severity === 'high' ? '#FF6584' : p.severity === 'medium' ? '#FFD600' : '#00D2FF'}">${p.severity}</span></td>
                                <td>${p.estimatedCost ? '₹' + Number(p.estimatedCost).toLocaleString('en-IN') : '-'}</td>
                                <td>${p.isActive ? '✅' : '❌'}</td>
                                <td>
                                    <button class="btn-sm" onclick="editProblem(${p.id})">✏️</button>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteProblem(${p.id})">🗑️</button>
                                </td>
                            </tr>
                        `).join('')}
                        ${problems.length === 0 ? '<tr><td colspan="7" style="text-align:center;color:var(--text-muted);padding:2rem;">No problems yet.</td></tr>' : ''}
                    </tbody>
                </table>
            </div>
        `;
    } catch (error) {
        content.innerHTML = `<p style="color:var(--text-muted);text-align:center;padding:2rem;">Error: ${error.message}</p>`;
    }
}

function showAddProblemForm() {
    const variantId = prompt('Enter Variant ID:');
    if (!variantId) return;
    const problemName = prompt('Enter problem name:');
    if (!problemName) return;
    const description = prompt('Enter description (optional):') || '';
    const severity = prompt('Enter severity (low/medium/high):') || 'medium';
    const costStr = prompt('Enter estimated cost in ₹ (optional):');
    const estimatedCost = costStr ? parseFloat(costStr) : null;

    createProblem(parseInt(variantId), problemName.trim(), description, severity, estimatedCost);
}

async function createProblem(variantId, problemName, description, severity, estimatedCost) {
    try {
        await apiCall('/api/admin/bike/problems', {
            method: 'POST',
            body: JSON.stringify({ variantId, problemName, description, severity, estimatedCost, isActive: true })
        });
        showToast('✅ Problem created!', 'success');
        loadAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function editProblem(id) {
    const problem = bikeAdminState.problems.find(p => p.id === id);
    if (!problem) return;

    const problemName = prompt('Problem name:', problem.problemName);
    if (!problemName) return;
    const severity = prompt('Severity (low/medium/high):', problem.severity) || 'medium';
    const costStr = prompt('Estimated cost in ₹:', problem.estimatedCost || '');
    const estimatedCost = costStr ? parseFloat(costStr) : null;

    updateProblem(id, problemName.trim(), severity, estimatedCost);
}

async function updateProblem(id, problemName, severity, estimatedCost) {
    try {
        await apiCall(`/api/admin/bike/problems/${id}`, {
            method: 'PUT',
            body: JSON.stringify({ problemName, severity, estimatedCost, isActive: true })
        });
        showToast('✅ Problem updated!', 'success');
        loadAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteProblem(id) {
    if (!confirm('Deactivate this problem?')) return;
    try {
        await apiCall(`/api/admin/bike/problems/${id}`, { method: 'DELETE' });
        showToast('✅ Problem deactivated', 'success');
        loadAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

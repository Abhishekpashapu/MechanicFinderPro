/* =============================================================================
   MechanicFinderPro - Car Module (Wizard + Admin)
   ============================================================================= */

// =============================================================================
// Car Wizard State
// =============================================================================
const CarWizard = {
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
// Initialize Car Module
// =============================================================================
function initCarModule() {
    const section = $('#car-module-section');
    if (!section) return;
    renderCarWizard();
    loadCarCompanies();
}

// =============================================================================
// Render Wizard Shell
// =============================================================================
function renderCarWizard() {
    const section = $('#car-module-section');
    if (!section) return;

    section.innerHTML = `
        <div class="dashboard-section">
            <div class="section-header">
                <h2>🚗 <span class="gradient-text">Car Problem Finder</span></h2>
                <p>Select your car to find common problems and estimated repair costs</p>
            </div>

            <!-- Step Indicators -->
            <div class="bike-wizard-steps" id="car-wizard-steps">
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
            <div class="bike-wizard-content glass" id="car-wizard-content">
                <div class="wizard-loader">
                    <div class="loader" style="width:40px;height:40px;border-width:3px;margin:0 auto 1rem;"></div>
                    <p style="color:var(--text-muted);">Loading companies...</p>
                </div>
            </div>

            <!-- Navigation Buttons -->
            <div class="bike-wizard-nav" id="car-wizard-nav">
                <button class="btn-secondary" id="car-wiz-prev" onclick="carWizardPrev()" style="visibility:hidden;">
                    ← Back
                </button>
                <div style="flex:1;"></div>
                <button class="btn-primary" id="car-wiz-next" onclick="carWizardNext()" style="display:none;">
                    Next →
                </button>
            </div>
        </div>

        <!-- Confirmation Modal -->
        <div class="modal-overlay" id="car-confirm-modal">
            <div class="modal glass" style="max-width:500px;">
                <button class="modal-close" onclick="closeCarConfirmModal()">✕</button>
                <div style="text-align:center;margin-bottom:1.5rem;">
                    <div style="font-size:3rem;margin-bottom:0.5rem;">🔧</div>
                    <h2>Confirm Your Problem</h2>
                </div>
                <div id="car-confirm-details" class="bike-confirm-details"></div>
                <div style="display:flex;gap:1rem;margin-top:1.5rem;">
                    <button class="btn-secondary" onclick="closeCarConfirmModal()" style="flex:1;">Cancel</button>
                    <button class="btn-primary" onclick="carConfirmBooking()" style="flex:1;">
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
async function loadCarCompanies() {
    const content = $('#car-wizard-content');
    if (!content) return;

    try {
        const companies = await apiCall('/api/car/companies');
        if (!companies || companies.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <div style="font-size:3rem;margin-bottom:1rem;">🚗</div>
                    <h3>No Car Companies Available</h3>
                    <p style="color:var(--text-muted);">Please check back later. New companies are added regularly.</p>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 1</span>
                <h3>Select Your Car Company</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">Choose the manufacturer of your car</p>
            </div>
            <div class="bike-grid" id="car-company-grid">
                ${companies.map(c => `
                    <div class="bike-select-card glass" onclick="selectCarCompany(${c.id}, '${c.name}')">
                        <div class="bsc-icon">🏢</div>
                        <div class="bsc-name">${c.name}</div>
                        <div class="bsc-count">${c.modelCount} models</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateCarStepIndicator(0);
    } catch (error) {
        content.innerHTML = `
            <div class="wizard-empty">
                <div style="font-size:3rem;margin-bottom:1rem;">⚠️</div>
                <h3>Unable to Load Companies</h3>
                <p style="color:var(--text-muted);">${error.message}</p>
                <button class="btn-primary" onclick="loadCarCompanies()" style="margin-top:1rem;">Retry</button>
            </div>
        `;
    }
}

// =============================================================================
// Step 2: Select Company → Load Models
// =============================================================================
function selectCarCompany(id, name) {
    CarWizard.data.company = { id, name };
    CarWizard.step = 0;
    loadCarModels();
}

async function loadCarModels() {
    const content = $('#car-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader" style="width:40px;height:40px;border-width:3px;margin:0 auto 1rem;"></div><p style="color:var(--text-muted);">Loading models...</p></div>`;

    try {
        const models = await apiCall(`/api/car/companies/${CarWizard.data.company.id}/models`);
        if (!models || models.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No models available for ${CarWizard.data.company.name}.</p>
                    <button class="btn-secondary" onclick="loadCarCompanies()">← Back to Companies</button>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 2</span>
                <h3>Select Model</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarCompanies()">${CarWizard.data.company.name}</span>
                    <span> → Choose your model</span>
                </p>
            </div>
            <div class="bike-grid" id="car-model-grid">
                ${models.map(m => `
                    <div class="bike-select-card glass" onclick="selectCarModel(${m.id}, '${m.name}')">
                        <div class="bsc-icon">🚗</div>
                        <div class="bsc-name">${m.name}</div>
                        <div class="bsc-count">${m.variantCount} variants</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateCarStepIndicator(1);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadCarCompanies()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 3: Select Model → Load Fuel Types
// =============================================================================
function selectCarModel(id, name) {
    CarWizard.data.model = { id, name };
    CarWizard.step = 1;
    loadCarFuelTypes();
}

async function loadCarFuelTypes() {
    const content = $('#car-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading fuel options...</p></div>`;

    try {
        const fuelTypes = await apiCall(`/api/car/models/${CarWizard.data.model.id}/fuel-types`);
        if (!fuelTypes || fuelTypes.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No fuel type data for ${CarWizard.data.model.name}.</p>
                    <button class="btn-secondary" onclick="loadCarModels()">← Back to Models</button>
                </div>
            `;
            return;
        }

        const fuelIcons = { Petrol: '⛽', Diesel: '🛢️', Electric: '⚡', CNG: '🔥', Hybrid: '🔋' };

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 3</span>
                <h3>Select Fuel Type</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarCompanies()">${CarWizard.data.company.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarModels()">${CarWizard.data.model.name}</span>
                    <span> → Choose fuel type</span>
                </p>
            </div>
            <div class="bike-grid bike-grid-sm" id="car-fuel-grid">
                ${fuelTypes.map(ft => `
                    <div class="bike-select-card bike-select-sm glass" onclick="selectCarFuelType('${ft}')">
                        <div class="bsc-icon">${fuelIcons[ft] || '⛽'}</div>
                        <div class="bsc-name">${ft}</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateCarStepIndicator(2);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadCarModels()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 4: Select Fuel Type → Load Years
// =============================================================================
function selectCarFuelType(fuelType) {
    CarWizard.data.fuelType = fuelType;
    CarWizard.step = 2;
    loadCarYears();
}

async function loadCarYears() {
    const content = $('#car-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading available years...</p></div>`;

    try {
        const years = await apiCall(`/api/car/models/${CarWizard.data.model.id}/years?fuelType=${CarWizard.data.fuelType}`);
        if (!years || years.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <p>No ${CarWizard.data.fuelType} variants found for ${CarWizard.data.model.name}.</p>
                    <button class="btn-secondary" onclick="loadCarFuelTypes()">← Back to Fuel Types</button>
                </div>
            `;
            return;
        }

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 4</span>
                <h3>Select Manufacturing Year</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarCompanies()">${CarWizard.data.company.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarModels()">${CarWizard.data.model.name}</span>
                    <span> → </span>
                    <span style="cursor:pointer;color:var(--primary-light);" onclick="loadCarFuelTypes()">${CarWizard.data.fuelType}</span>
                    <span> → Choose year</span>
                </p>
            </div>
            <div class="bike-grid bike-grid-years" id="car-year-grid">
                ${years.map(y => `
                    <div class="bike-select-card bike-select-year glass" onclick="selectCarYear(${y})">
                        <div class="bsc-icon">📅</div>
                        <div class="bsc-name">${y}</div>
                    </div>
                `).join('')}
            </div>
        `;
        updateCarStepIndicator(3);
    } catch (error) {
        content.innerHTML = `<div class="wizard-empty"><p>${error.message}</p><button class="btn-secondary" onclick="loadCarFuelTypes()">← Back</button></div>`;
    }
}

// =============================================================================
// Step 5: Select Year → Resolve Variant → Load Problems
// =============================================================================
async function selectCarYear(year) {
    CarWizard.data.year = year;
    CarWizard.step = 3;
    await loadCarProblems();
}

async function loadCarProblems() {
    const content = $('#car-wizard-content');
    if (!content) return;

    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Finding common problems...</p></div>`;

    try {
        // Resolve variant first
        const variant = await apiCall(`/api/car/variants/resolve?modelId=${CarWizard.data.model.id}&fuelType=${CarWizard.data.fuelType}&year=${CarWizard.data.year}`);
        CarWizard.data.variant = variant;

        // Get problems
        const problems = await apiCall(`/api/car/variants/${variant.id}/problems`);
        CarWizard.data.problems = problems || [];

        if (!problems || problems.length === 0) {
            content.innerHTML = `
                <div class="wizard-empty">
                    <div style="font-size:3rem;margin-bottom:1rem;">✅</div>
                    <h3>No Common Problems Listed</h3>
                    <p style="color:var(--text-muted);">No known common issues for ${CarWizard.data.company.name} ${CarWizard.data.model.name} (${CarWizard.data.fuelType}, ${CarWizard.data.year}).</p>
                    <p style="color:var(--text-muted);font-size:0.85rem;">You can still search for a mechanic to inspect your car.</p>
                    <button class="btn-primary" onclick="carSkipToMechanic()" style="margin-top:1rem;">
                        Find a Mechanic →
                    </button>
                    <button class="btn-secondary" onclick="loadCarYears()" style="margin-top:0.5rem;">← Change Year</button>
                </div>
            `;
            updateCarStepIndicator(4);
            return;
        }

        const severityColors = { low: '#00D2FF', medium: '#FFD600', high: '#FF6584' };
        const severityLabels = { low: 'Low', medium: 'Medium', high: 'High' };

        content.innerHTML = `
            <div class="wizard-step-title">
                <span class="step-badge">Step 5</span>
                <h3>Common Problems</h3>
                <p style="color:var(--text-muted);font-size:0.9rem;">
                    ${CarWizard.data.company.name} ${CarWizard.data.model.name} • ${CarWizard.data.fuelType} • ${CarWizard.data.year}
                    <span style="cursor:pointer;color:var(--primary-light);margin-left:0.5rem;" onclick="loadCarYears()">[Change]</span>
                </p>
            </div>
            <div class="bike-problems-list" id="car-problems-list">
                ${problems.map((p, i) => `
                    <div class="bike-problem-card glass" onclick="selectCarProblem(${i})" id="car-problem-${i}">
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
        updateCarStepIndicator(4);
    } catch (error) {
        content.innerHTML = `
            <div class="wizard-empty">
                <p>${error.message}</p>
                <button class="btn-secondary" onclick="loadCarYears()">← Change Year</button>
            </div>
        `;
    }
}

// =============================================================================
// Select Problem → Show Confirm Button
// =============================================================================
function selectCarProblem(index) {
    CarWizard.data.selectedProblem = CarWizard.data.problems[index];
    CarWizard.step = 4;

    // Highlight selected
    document.querySelectorAll('#car-problems-list .bike-problem-card').forEach(el => el.classList.remove('selected'));
    const card = $(`#car-problem-${index}`);
    if (card) card.classList.add('selected');

    // Update select icon
    document.querySelectorAll('#car-problems-list .bpc-select-icon').forEach(el => el.textContent = '○');
    const icon = card?.querySelector('.bpc-select-icon');
    if (icon) icon.textContent = '●';

    // Show next button
    const nextBtn = $('#car-wiz-next');
    if (nextBtn) {
        nextBtn.style.display = 'flex';
        nextBtn.innerHTML = 'Confirm & Continue →';
        nextBtn.onclick = openCarConfirmModal;
    }
}

// =============================================================================
// Confirmation Modal
// =============================================================================
function openCarConfirmModal() {
    const overlay = $('#car-confirm-modal');
    const details = $('#car-confirm-details');
    if (!overlay || !details) return;

    const p = CarWizard.data.selectedProblem;
    if (!p) return;

    const severityColors = { low: '#00D2FF', medium: '#FFD600', high: '#FF6584' };

    details.innerHTML = `
        <div class="confirm-section">
            <div class="confirm-row">
                <span class="confirm-label">Car</span>
                <span class="confirm-value">${CarWizard.data.company.name} ${CarWizard.data.model.name}</span>
            </div>
            <div class="confirm-row">
                <span class="confirm-label">Fuel</span>
                <span class="confirm-value">${CarWizard.data.fuelType}</span>
            </div>
            <div class="confirm-row">
                <span class="confirm-label">Year</span>
                <span class="confirm-value">${CarWizard.data.year}</span>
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

function closeCarConfirmModal() {
    const overlay = $('#car-confirm-modal');
    if (overlay) overlay.classList.remove('active');
    document.body.style.overflow = '';
}

function carConfirmBooking() {
    closeCarConfirmModal();
    showToast('🔧 Problem confirmed! Finding mechanics near you...', 'success');
    // Redirect to mechanics section with search context
    setTimeout(() => {
        window.location.href = `/#mechanics-section?search=${encodeURIComponent(CarWizard.data.selectedProblem.problemName)}&vehicle=car`;
    }, 1000);
}

function carSkipToMechanic() {
    showToast('🔍 Finding mechanics for your car...', 'info');
    setTimeout(() => {
        window.location.href = `/#mechanics-section?vehicle=car&q=${encodeURIComponent(CarWizard.data.model.name)}`;
    }, 800);
}

// =============================================================================
// Navigation
// =============================================================================
function carWizardPrev() {
    if (CarWizard.step <= 0) return;
    CarWizard.step--;

    switch (CarWizard.step) {
        case 0: loadCarCompanies(); break;
        case 1: loadCarModels(); break;
        case 2: loadCarFuelTypes(); break;
        case 3: loadCarYears(); break;
        case 4: loadCarProblems(); break;
    }

    const nextBtn = $('#car-wiz-next');
    if (nextBtn) {
        nextBtn.style.display = 'none';
        nextBtn.onclick = carWizardNext;
    }
}

function carWizardNext() {
    // Handled by individual step selections
}

// =============================================================================
// Update Step Indicator
// =============================================================================
function updateCarStepIndicator(activeStep) {
    const steps = document.querySelectorAll('#car-wizard-steps .bws-step');
    const connectors = document.querySelectorAll('#car-wizard-steps .bws-connector');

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
    const prevBtn = $('#car-wiz-prev');
    if (prevBtn) {
        prevBtn.style.visibility = activeStep > 0 ? 'visible' : 'hidden';
    }
}

// =============================================================================
// ADMIN: Car Management Panel (for admin users)
// =============================================================================
let carAdminState = {
    companies: [],
    models: [],
    variants: [],
    problems: [],
    activeTab: 'companies'
};

async function initCarAdmin() {
    if (!AppState.isAuthenticated || AppState.user?.role !== 'ADMIN') return;

    const panel = $('#car-admin-panel');
    if (!panel) return;

    renderCarAdminPanel();
    await loadCarAdminCompanies();
}

function renderCarAdminPanel() {
    const panel = $('#car-admin-panel');
    if (!panel) return;

    panel.innerHTML = `
        <div class="dashboard-section">
            <div class="section-header" style="display:flex;justify-content:space-between;align-items:center;">
                <div>
                    <h2>⚙️ <span class="gradient-text">Car Admin Panel</span></h2>
                    <p style="color:var(--text-muted);font-size:0.9rem;">Manage car companies, models, variants, and common problems</p>
                </div>
            </div>

            <!-- Admin Tabs -->
            <div class="admin-tabs">
                <button class="admin-tab active" data-tab="companies" onclick="switchCarAdminTab('companies')">🏢 Companies</button>
                <button class="admin-tab" data-tab="models" onclick="switchCarAdminTab('models')">🚗 Models</button>
                <button class="admin-tab" data-tab="variants" onclick="switchCarAdminTab('variants')">🔧 Variants</button>
                <button class="admin-tab" data-tab="problems" onclick="switchCarAdminTab('problems')">🛡️ Problems</button>
            </div>

            <!-- Admin Content -->
            <div class="admin-content glass" id="car-admin-content">
                <div class="wizard-loader"><div class="loader"></div><p style="color:var(--text-muted);">Loading...</p></div>
            </div>
        </div>
    `;
}

function switchCarAdminTab(tab) {
    carAdminState.activeTab = tab;
    document.querySelectorAll('#car-admin-panel .admin-tab').forEach(t => t.classList.toggle('active', t.dataset.tab === tab));

    switch (tab) {
        case 'companies': loadCarAdminCompanies(); break;
        case 'models': loadCarAdminModels(); break;
        case 'variants': loadCarAdminVariants(); break;
        case 'problems': loadCarAdminProblems(); break;
    }
}

// -- Admin: Companies --
async function loadCarAdminCompanies() {
    const content = $('#car-admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const companies = await apiCall('/api/admin/car/companies');
        carAdminState.companies = companies || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Companies (${companies.length})</h3>
                <button class="btn-primary" onclick="showCarAddCompanyForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Company</button>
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
                                    <button class="btn-sm" onclick="editCarCompany(${c.id},'${c.name}')">✏️</button>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteCarCompany(${c.id})">🗑️</button>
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

function showCarAddCompanyForm() {
    const name = prompt('Enter company name:');
    if (!name || !name.trim()) return;
    createCarCompany(name.trim());
}

async function createCarCompany(name) {
    try {
        await apiCall('/api/admin/car/companies', {
            method: 'POST',
            body: JSON.stringify({ name, isActive: true })
        });
        showToast('✅ Company created!', 'success');
        loadCarAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function editCarCompany(id, currentName) {
    const name = prompt('Edit company name:', currentName);
    if (!name || !name.trim()) return;
    updateCarCompany(id, name.trim());
}

async function updateCarCompany(id, name) {
    try {
        await apiCall(`/api/admin/car/companies/${id}`, {
            method: 'PUT',
            body: JSON.stringify({ name, isActive: true })
        });
        showToast('✅ Company updated!', 'success');
        loadCarAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteCarCompany(id) {
    if (!confirm('Are you sure you want to deactivate this company?')) return;
    try {
        await apiCall(`/api/admin/car/companies/${id}`, { method: 'DELETE' });
        showToast('✅ Company deactivated', 'success');
        loadCarAdminCompanies();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Models --
async function loadCarAdminModels() {
    const content = $('#car-admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const models = await apiCall('/api/admin/car/models');
        carAdminState.models = models || [];

        // Get companies for the form dropdown
        const companies = carAdminState.companies.length > 0
            ? carAdminState.companies
            : await apiCall('/api/admin/car/companies');

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Models (${models.length})</h3>
                <button class="btn-primary" onclick="showCarAddModelForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Model</button>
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
                                    <button class="btn-sm btn-sm-danger" onclick="deleteCarModel(${m.id})">🗑️</button>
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

function showCarAddModelForm() {
    const companies = carAdminState.companies;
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

    createCarModel(companyId, name.trim());
}

async function createCarModel(companyId, name) {
    try {
        await apiCall('/api/admin/car/models', {
            method: 'POST',
            body: JSON.stringify({ companyId, name, isActive: true })
        });
        showToast('✅ Model created!', 'success');
        loadCarAdminModels();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteCarModel(id) {
    if (!confirm('Deactivate this model?')) return;
    try {
        await apiCall(`/api/admin/car/models/${id}`, { method: 'DELETE' });
        showToast('✅ Model deactivated', 'success');
        loadCarAdminModels();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Variants --
async function loadCarAdminVariants() {
    const content = $('#car-admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const variants = await apiCall('/api/admin/car/variants');
        carAdminState.variants = variants || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Variants (${variants.length})</h3>
                <button class="btn-primary" onclick="showCarAddVariantForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Variant</button>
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
                                    <button class="btn-sm btn-sm-danger" onclick="deleteCarVariant(${v.id})">🗑️</button>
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

function showCarAddVariantForm() {
    const models = carAdminState.models;
    if (!models || models.length === 0) {
        showToast('Please add a model first', 'info');
        return;
    }

    const modelId = prompt('Enter Model ID:');
    if (!modelId) return;
    const fuelType = prompt('Enter fuel type (Petrol/Diesel/Electric/CNG/Hybrid):');
    if (!fuelType) return;
    const year = prompt('Enter year (e.g., 2024):');
    if (!year) return;

    createCarVariant(parseInt(modelId), fuelType.trim(), parseInt(year));
}

async function createCarVariant(modelId, fuelType, year) {
    try {
        await apiCall('/api/admin/car/variants', {
            method: 'POST',
            body: JSON.stringify({ modelId, fuelType, year, isActive: true })
        });
        showToast('✅ Variant created!', 'success');
        loadCarAdminVariants();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteCarVariant(id) {
    if (!confirm('Deactivate this variant?')) return;
    try {
        await apiCall(`/api/admin/car/variants/${id}`, { method: 'DELETE' });
        showToast('✅ Variant deactivated', 'success');
        loadCarAdminVariants();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// -- Admin: Problems --
async function loadCarAdminProblems() {
    const content = $('#car-admin-content');
    if (!content) return;
    content.innerHTML = `<div class="wizard-loader"><div class="loader"></div></div>`;

    try {
        const problems = await apiCall('/api/admin/car/problems');
        carAdminState.problems = problems || [];

        content.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;">
                <h3 style="font-size:1.1rem;">All Problems (${problems.length})</h3>
                <button class="btn-primary" onclick="showCarAddProblemForm()" style="padding:0.5rem 1rem;font-size:0.85rem;">+ Add Problem</button>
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
                                    <button class="btn-sm" onclick="editCarProblem(${p.id})">✏️</button>
                                    <button class="btn-sm btn-sm-danger" onclick="deleteCarProblem(${p.id})">🗑️</button>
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

function showCarAddProblemForm() {
    const variantId = prompt('Enter Variant ID:');
    if (!variantId) return;
    const problemName = prompt('Enter problem name:');
    if (!problemName) return;
    const description = prompt('Enter description (optional):') || '';
    const severity = prompt('Enter severity (low/medium/high):') || 'medium';
    const costStr = prompt('Enter estimated cost in ₹ (optional):');
    const estimatedCost = costStr ? parseFloat(costStr) : null;

    createCarProblem(parseInt(variantId), problemName.trim(), description, severity, estimatedCost);
}

async function createCarProblem(variantId, problemName, description, severity, estimatedCost) {
    try {
        await apiCall('/api/admin/car/problems', {
            method: 'POST',
            body: JSON.stringify({ variantId, problemName, description, severity, estimatedCost, isActive: true })
        });
        showToast('✅ Problem created!', 'success');
        loadCarAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function editCarProblem(id) {
    const problem = carAdminState.problems.find(p => p.id === id);
    if (!problem) return;

    const problemName = prompt('Problem name:', problem.problemName);
    if (!problemName) return;
    const severity = prompt('Severity (low/medium/high):', problem.severity) || 'medium';
    const costStr = prompt('Estimated cost in ₹:', problem.estimatedCost || '');
    const estimatedCost = costStr ? parseFloat(costStr) : null;

    updateCarProblem(id, problemName.trim(), severity, estimatedCost);
}

async function updateCarProblem(id, problemName, severity, estimatedCost) {
    try {
        await apiCall(`/api/admin/car/problems/${id}`, {
            method: 'PUT',
            body: JSON.stringify({ problemName, severity, estimatedCost, isActive: true })
        });
        showToast('✅ Problem updated!', 'success');
        loadCarAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteCarProblem(id) {
    if (!confirm('Deactivate this problem?')) return;
    try {
        await apiCall(`/api/admin/car/problems/${id}`, { method: 'DELETE' });
        showToast('✅ Problem deactivated', 'success');
        loadCarAdminProblems();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

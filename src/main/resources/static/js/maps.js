/* =============================================================================
   MechanicFinderPro - Google Maps Integration (Dashboard Map)
   ============================================================================= */

/**
 * Configuration: Set your Google Maps API key here or via the backend.
 * In production, this should be restricted by HTTP referrer.
 */
const MAPS_CONFIG = {
    apiKey: null,             // Will be fetched from backend
    mapElementId: 'map-container',
    defaultZoom: 14,
    markerIcon: null,
    userLocation: null,
    map: null,
    markers: [],
    infoWindow: null,
    mechanicsData: []
};

// =============================================================================
// Initialize Map Module
// =============================================================================
async function initMapModule() {
    const mapContainer = $(`#${MAPS_CONFIG.mapElementId}`);
    if (!mapContainer) return;

    // Show loading state
    mapContainer.innerHTML = `
        <div class="map-loading">
            <div class="loader" style="width:40px;height:40px;border-width:3px;margin:0 auto 1rem;"></div>
            <p style="color:var(--text-muted);">Loading map...</p>
        </div>
    `;

    // Try to get API key from backend
    try {
        const config = await apiCall('/api/maps/config');
        MAPS_CONFIG.apiKey = config.apiKey || null;
    } catch (e) {
        // Use a fallback demo mode
        MAPS_CONFIG.apiKey = null;
    }

    // Get user location from currentLocation (set in dashboard.js)
    if (window.currentLocation && window.currentLocation.lat) {
        MAPS_CONFIG.userLocation = {
            lat: window.currentLocation.lat,
            lng: window.currentLocation.lng
        };
    }

    // If no user location, try to get it
    if (!MAPS_CONFIG.userLocation) {
        try {
            const pos = await new Promise((resolve, reject) => {
                navigator.geolocation.getCurrentPosition(resolve, reject, {
                    enableHighAccuracy: true,
                    timeout: 10000
                });
            });
            MAPS_CONFIG.userLocation = {
                lat: pos.coords.latitude,
                lng: pos.coords.longitude
            };
        } catch (e) {
            // Default to India center
            MAPS_CONFIG.userLocation = { lat: 20.5937, lng: 78.9629 };
        }
    }

    // Load Google Maps API
    await loadGoogleMapsApi();

    // Initialize the map
    initMap();
}

// =============================================================================
// Load Google Maps JavaScript API
// =============================================================================
function loadGoogleMapsApi() {
    return new Promise((resolve) => {
        // Check if already loaded
        if (window.google && window.google.maps) {
            resolve();
            return;
        }

        // If API key not available, use a simple canvas-based map fallback
        if (!MAPS_CONFIG.apiKey) {
            console.warn('Google Maps API key not configured. Using static map fallback.');
            resolve();
            return;
        }

        // Create callback function
        window._mapsCallback = () => {
            delete window._mapsCallback;
            resolve();
        };

        // Load the script
        const script = document.createElement('script');
        script.src = `https://maps.googleapis.com/maps/api/js?key=${MAPS_CONFIG.apiKey}&libraries=places&callback=_mapsCallback`;
        script.async = true;
        script.defer = true;
        script.onerror = () => {
            console.error('Failed to load Google Maps API');
            resolve(); // Resolve anyway to show fallback
        };
        document.head.appendChild(script);
    });
}

// =============================================================================
// Initialize Map
// =============================================================================
function initMap() {
    const mapContainer = $(`#${MAPS_CONFIG.mapElementId}`);
    if (!mapContainer) return;

    const location = MAPS_CONFIG.userLocation;

    // If Google Maps loaded, use it
    if (window.google && window.google.maps) {
        MAPS_CONFIG.map = new google.maps.Map(mapContainer, {
            center: location,
            zoom: MAPS_CONFIG.defaultZoom,
            mapTypeControl: false,
            fullscreenControl: true,
            streetViewControl: false,
            zoomControl: true,
            styles: getMapStyles()
        });

        MAPS_CONFIG.infoWindow = new google.maps.InfoWindow({
            maxWidth: 350
        });

        // Add user location marker
        addUserMarker(location);

        // Auto-find nearby mechanics
        findNearbyMechanicsOnMap();

    } else {
        // Fallback: Show static map
        showStaticMapFallback(mapContainer, location);
    }
}

// =============================================================================
// Add User Location Marker
// =============================================================================
function addUserMarker(location) {
    if (!MAPS_CONFIG.map) return;

    // Custom user marker (blue dot)
    const userMarker = new google.maps.Marker({
        position: location,
        map: MAPS_CONFIG.map,
        title: 'You are here',
        icon: {
            path: google.maps.SymbolPath.CIRCLE,
            scale: 10,
            fillColor: '#4285F4',
            fillOpacity: 1,
            strokeColor: '#ffffff',
            strokeWeight: 3
        },
        zIndex: 1000
    });

    const userInfo = new google.maps.InfoWindow({
        content: `
            <div style="padding:8px;text-align:center;">
                <strong style="font-size:16px;">📍 Your Location</strong>
            </div>
        `
    });

    userMarker.addListener('click', () => userInfo.open(MAPS_CONFIG.map, userMarker));
}

// =============================================================================
// Find Nearby Mechanics and Display on Map
// =============================================================================
async function findNearbyMechanicsOnMap() {
    const location = MAPS_CONFIG.userLocation;
    if (!location) return;

    try {
        const mechanics = await apiCall(`/api/mechanics/nearby?lat=${location.lat}&lng=${location.lng}&radius=5000`);
        MAPS_CONFIG.mechanicsData = mechanics || [];

        if (MAPS_CONFIG.map && window.google && window.google.maps) {
            addMechanicMarkers(mechanics);
        } else {
            // Update the static fallback with mechanic list
            updateStaticMapWithMechanics(mechanics);
        }
    } catch (error) {
        console.error('Failed to find nearby mechanics:', error);
        showToast('Could not find nearby mechanics. Please try again.', 'error');
    }
}

// =============================================================================
// Add Mechanic Markers to Map
// =============================================================================
function addMechanicMarkers(mechanics) {
    // Clear existing markers
    MAPS_CONFIG.markers.forEach(m => m.setMap(null));
    MAPS_CONFIG.markers = [];

    if (!mechanics || mechanics.length === 0) {
        showToast('No mechanics found nearby. Try expanding your search radius.', 'info');
        return;
    }

    const bounds = new google.maps.LatLngBounds();
    bounds.extend(MAPS_CONFIG.userLocation);

    mechanics.forEach((mech, index) => {
        const position = { lat: mech.latitude, lng: mech.longitude };
        bounds.extend(position);

        // Color based on rating
        const color = mech.rating >= 4.5 ? '#00E676' :
                      mech.rating >= 4.0 ? '#6C63FF' :
                      mech.rating >= 3.5 ? '#FFD600' : '#FF6584';

        const marker = new google.maps.Marker({
            position,
            map: MAPS_CONFIG.map,
            title: mech.name,
            icon: getMarkerIcon(color),
            animation: google.maps.Animation.DROP,
            zIndex: 100 - index
        });

        // Info window content
        const infoContent = buildInfoWindowContent(mech);

        marker.addListener('click', () => {
            MAPS_CONFIG.infoWindow.setContent(infoContent);
            MAPS_CONFIG.infoWindow.open(MAPS_CONFIG.map, marker);
        });

        MAPS_CONFIG.markers.push(marker);
    });

    // Fit bounds with padding
    MAPS_CONFIG.map.fitBounds(bounds, 80);
}

// =============================================================================
// Build Info Window HTML
// =============================================================================
function buildInfoWindowContent(mech) {
    const openStatus = mech.openNow
        ? '<span style="color:#00E676;font-weight:600;">● Open</span>'
        : '<span style="color:#FF6584;font-weight:600;">● Closed</span>';

    const stars = mech.rating ? '⭐'.repeat(Math.round(mech.rating)) : '';
    const photoHtml = mech.photoUrl
        ? `<img src="${mech.photoUrl}" alt="${mech.name}" style="width:100%;height:120px;object-fit:cover;border-radius:8px;margin-bottom:10px;" onerror="this.style.display='none'">`
        : '';

    const hoursHtml = mech.weekdayTexts && mech.weekdayTexts.length > 0
        ? `<div style="margin-top:8px;padding-top:8px;border-top:1px solid #eee;">
             <details style="font-size:12px;color:#666;cursor:pointer;">
               <summary style="font-weight:600;">Opening Hours</summary>
               ${mech.weekdayTexts.map(d => `<div style="padding:2px 0;">${d}</div>`).join('')}
             </details>
           </div>`
        : '';

    return `
        <div style="font-family:'Inter',sans-serif;padding:4px;max-width:320px;">
            ${photoHtml}
            <div style="display:flex;justify-content:space-between;align-items:start;margin-bottom:6px;">
                <h3 style="margin:0;font-size:16px;font-weight:700;color:#222;">${mech.name}</h3>
                ${openStatus}
            </div>
            <div style="font-size:13px;color:#555;margin-bottom:4px;">
                📍 ${mech.address || 'Address not available'}
            </div>
            <div style="display:flex;gap:12px;font-size:13px;color:#555;margin-bottom:8px;">
                ${mech.rating ? `<span>⭐ ${mech.rating.toFixed(1)} (${mech.totalRatings || 0})</span>` : ''}
                ${mech.distance ? `<span>📏 ${mech.distance}</span>` : ''}
            </div>
            ${mech.phone ? `<div style="font-size:13px;color:#555;margin-bottom:4px;">📞 ${mech.phone}</div>` : ''}
            ${hoursHtml}
            <div style="display:flex;gap:8px;margin-top:10px;">
                <a href="${mech.directionsUrl}" target="_blank" 
                   style="flex:1;text-align:center;padding:8px 12px;background:#6C63FF;color:white;border-radius:8px;text-decoration:none;font-size:13px;font-weight:600;">
                   🗺️ Navigate
                </a>
                ${mech.phone ? `
                    <a href="tel:${mech.phone}" 
                       style="flex:1;text-align:center;padding:8px 12px;background:#00E676;color:white;border-radius:8px;text-decoration:none;font-size:13px;font-weight:600;">
                       📞 Call
                    </a>
                ` : ''}
            </div>
        </div>
    `;
}

// =============================================================================
// Get Marker Icon (SVG-based)
// =============================================================================
function getMarkerIcon(color) {
    return {
        path: 'M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z',
        fillColor: color,
        fillOpacity: 1,
        strokeColor: '#ffffff',
        strokeWeight: 2,
        scale: 1.5,
        labelOrigin: new google.maps.Point(12, 9),
        anchor: new google.maps.Point(12, 24)
    };
}

// =============================================================================
// Google Maps Dark/Light Mode Styles
// =============================================================================
function getMapStyles() {
    const isDark = document.body.classList.contains('dark-mode');
    if (isDark) {
        return [
            { elementType: 'geometry', stylers: [{ color: '#242f3e' }] },
            { elementType: 'labels.text.stroke', stylers: [{ color: '#242f3e' }] },
            { elementType: 'labels.text.fill', stylers: [{ color: '#746855' }] },
            {
                featureType: 'administrative.locality',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#d59563' }]
            },
            {
                featureType: 'poi',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#d59563' }]
            },
            {
                featureType: 'poi.park',
                elementType: 'geometry',
                stylers: [{ color: '#263c3f' }]
            },
            {
                featureType: 'poi.park',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#6b9a76' }]
            },
            {
                featureType: 'road',
                elementType: 'geometry',
                stylers: [{ color: '#38414e' }]
            },
            {
                featureType: 'road',
                elementType: 'geometry.stroke',
                stylers: [{ color: '#212a37' }]
            },
            {
                featureType: 'road',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#9ca5b3' }]
            },
            {
                featureType: 'road.highway',
                elementType: 'geometry',
                stylers: [{ color: '#746855' }]
            },
            {
                featureType: 'road.highway',
                elementType: 'geometry.stroke',
                stylers: [{ color: '#1f2835' }]
            },
            {
                featureType: 'road.highway',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#f3d19c' }]
            },
            {
                featureType: 'transit',
                elementType: 'geometry',
                stylers: [{ color: '#2f3948' }]
            },
            {
                featureType: 'transit.station',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#d59563' }]
            },
            {
                featureType: 'water',
                elementType: 'geometry',
                stylers: [{ color: '#17263c' }]
            },
            {
                featureType: 'water',
                elementType: 'labels.text.fill',
                stylers: [{ color: '#515c6d' }]
            },
            {
                featureType: 'water',
                elementType: 'labels.text.stroke',
                stylers: [{ color: '#17263c' }]
            }
        ];
    }
    // Light mode - default Google Maps style
    return [];
}

// =============================================================================
// Static Map Fallback (when no API key / no internet)
// =============================================================================
function showStaticMapFallback(container, location) {
    container.innerHTML = `
        <div class="static-map-fallback" style="
            width:100%;height:100%;display:flex;flex-direction:column;
            align-items:center;justify-content:center;
            background:linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
            border-radius:16px;padding:2rem;text-align:center;gap:1rem;
        ">
            <div style="font-size:4rem;">🗺️</div>
            <h3 style="color:white;margin:0;">Nearby Mechanics Map</h3>
            <p style="color:rgba(255,255,255,0.6);max-width:400px;margin:0;">
                Google Maps API key not configured. 
                Set <code style="background:rgba(255,255,255,0.1);padding:2px 6px;border-radius:4px;">GOOGLE_MAPS_API_KEY</code> 
                in your environment to enable interactive maps.
            </p>
            <div style="display:flex;gap:8px;font-size:13px;color:rgba(255,255,255,0.5);">
                <span>📍 ${location.lat.toFixed(4)}°N, ${location.lng.toFixed(4)}°E</span>
            </div>
            <button class="btn-primary" onclick="findNearbyMechanicsOnMap()" style="margin-top:0.5rem;">
                🔍 Show Nearby Mechanics (List)
            </button>
            <div id="static-mechanics-list" style="width:100%;max-width:500px;margin-top:0.5rem;"></div>
        </div>
    `;
}

function updateStaticMapWithMechanics(mechanics) {
    const listContainer = $('#static-mechanics-list');
    if (!listContainer) return;

    if (!mechanics || mechanics.length === 0) {
        listContainer.innerHTML = '<p style="color:rgba(255,255,255,0.5);">No mechanics found nearby.</p>';
        return;
    }

    // Show in the dashboard mechanics section instead
    if (window.loadPopularMechanics) {
        // We'll show in the existing mechanics grid
        showToast(`Found ${mechanics.length} nearby mechanics!`, 'success');
    }

    listContainer.innerHTML = `
        <div style="display:flex;flex-direction:column;gap:8px;max-height:400px;overflow-y:auto;padding:4px;">
            ${mechanics.map((m, i) => `
                <div class="glass" style="padding:12px;border-radius:12px;display:flex;justify-content:space-between;align-items:center;gap:8px;"
                     onclick="window.open('${m.directionsUrl}', '_blank')">
                    <div style="text-align:left;min-width:0;">
                        <div style="font-weight:600;color:white;font-size:14px;">${m.name}</div>
                        <div style="color:rgba(255,255,255,0.6);font-size:12px;">${m.address || ''}</div>
                        <div style="display:flex;gap:12px;font-size:12px;color:rgba(255,255,255,0.5);margin-top:4px;">
                            ${m.rating ? `<span>⭐ ${m.rating.toFixed(1)}</span>` : ''}
                            ${m.distance ? `<span>📏 ${m.distance}</span>` : ''}
                            <span>${m.openNow ? '🟢 Open' : '🔴 Closed'}</span>
                        </div>
                    </div>
                    <div style="display:flex;gap:6px;flex-shrink:0;">
                        ${m.phone ? `<a href="tel:${m.phone}" class="btn-sm" style="text-decoration:none;padding:6px 10px;">📞</a>` : ''}
                        <a href="${m.directionsUrl}" target="_blank" class="btn-sm" style="text-decoration:none;padding:6px 10px;">🗺️</a>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

// =============================================================================
// Re-center Map to User Location
// =============================================================================
function recenterMap() {
    if (MAPS_CONFIG.map && MAPS_CONFIG.userLocation) {
        MAPS_CONFIG.map.setCenter(MAPS_CONFIG.userLocation);
        MAPS_CONFIG.map.setZoom(MAPS_CONFIG.defaultZoom);
    }
}

// =============================================================================
// Refresh Nearby Mechanics
// =============================================================================
async function refreshNearbyMechanics() {
    showToast('🔍 Searching for nearby mechanics...', 'info');

    // Re-detect location
    if (window.detectLocation) {
        window.detectLocation();
    }

    // Wait a bit for location update
    await new Promise(r => setTimeout(r, 1500));

    // Update user location
    if (window.currentLocation && window.currentLocation.lat) {
        MAPS_CONFIG.userLocation = {
            lat: window.currentLocation.lat,
            lng: window.currentLocation.lng
        };
    }

    // Find mechanics
    await findNearbyMechanicsOnMap();

    if (MAPS_CONFIG.map && MAPS_CONFIG.userLocation) {
        MAPS_CONFIG.map.setCenter(MAPS_CONFIG.userLocation);
    }
}

// =============================================================================
// Maps Configuration Endpoint (returns API key for frontend)
// =============================================================================
// Backend endpoint: GET /api/maps/config → { apiKey: "..." }
// This is defined in MapsController.java

// =============================================================================
// Initialize on DOM ready (when loaded on dashboard)
// =============================================================================
document.addEventListener('DOMContentLoaded', () => {
    // maps.js loaded; initMapModule is called from dashboard.js after location detection
});

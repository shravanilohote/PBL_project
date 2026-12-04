/* ==========================================================================
   CAMPUS RIDE - Runtime Configuration & Session Management
   ========================================================================== */

(function () {
  // Set DEPLOYED_BACKEND_URL when hosting the Spring Boot backend on Render/Railway/AWS/etc.
  const DEPLOYED_BACKEND_URL = '';

  const host = window.location.hostname;
  const port = window.location.port;
  const isLocal = host === 'localhost' || host === '127.0.0.1';
  const isSpringBootOrigin = isLocal && port === '8080';

  let apiBase = DEPLOYED_BACKEND_URL;
  if (isSpringBootOrigin) {
    apiBase = '';
  } else if (isLocal) {
    apiBase = 'http://localhost:8080';
  } else if (!DEPLOYED_BACKEND_URL && !host.endsWith('github.io')) {
    apiBase = '';
  }

  window.CAMPUS_RIDE_CONFIG = {
    API_BASE: apiBase,
    WS_URL: (apiBase || '') + '/ws',
    IS_STATIC_GITHUB_PAGES: host.endsWith('github.io') && !DEPLOYED_BACKEND_URL,
    DEFAULT_CAMPUS_LAT: 18.4485,
    DEFAULT_CAMPUS_LNG: 73.8242
  };
})();

const STORAGE_KEYS = {
  TOKEN: 'campusRide_token',
  USER: 'campusRide_user',
  REMEMBER: 'campusRide_remember'
};

function saveAuthSession(authData, rememberMe) {
  clearAuthSession();
  const store = rememberMe ? localStorage : sessionStorage;
  store.setItem(STORAGE_KEYS.TOKEN, authData.token);
  store.setItem(
    STORAGE_KEYS.USER,
    JSON.stringify({
      userId: authData.userId,
      fullName: authData.fullName,
      email: authData.email,
      role: authData.role
    })
  );
  if (rememberMe) {
    localStorage.setItem(STORAGE_KEYS.REMEMBER, 'true');
  }
}

function getAuthToken() {
  return localStorage.getItem(STORAGE_KEYS.TOKEN) || sessionStorage.getItem(STORAGE_KEYS.TOKEN) || '';
}

function getCurrentUser() {
  const raw = localStorage.getItem(STORAGE_KEYS.USER) || sessionStorage.getItem(STORAGE_KEYS.USER);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch (e) {
    return null;
  }
}

function clearAuthSession() {
  localStorage.removeItem(STORAGE_KEYS.TOKEN);
  localStorage.removeItem(STORAGE_KEYS.USER);
  localStorage.removeItem(STORAGE_KEYS.REMEMBER);
  sessionStorage.removeItem(STORAGE_KEYS.TOKEN);
  sessionStorage.removeItem(STORAGE_KEYS.USER);
}

function requireAuth(allowedRoles) {
  const token = getAuthToken();
  const user = getCurrentUser();
  if (!token || !user) {
    window.location.href = 'index.html';
    return null;
  }
  if (Array.isArray(allowedRoles) && allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
    redirectToDashboard(user.role);
    return null;
  }
  return user;
}

function redirectToDashboard(role) {
  if (role === 'DRIVER') {
    window.location.href = 'driver-dashboard.html';
  } else if (role === 'ADMIN') {
    window.location.href = 'admin-dashboard.html';
  } else {
    window.location.href = 'student-dashboard.html';
  }
}

function logoutAndClearSession() {
  clearAuthSession();
  window.location.href = 'index.html?loggedOut=1';
}

function openGoogleMapsNative(lat, lng) {
  const targetLat = lat || window.CAMPUS_RIDE_CONFIG.DEFAULT_CAMPUS_LAT;
  const targetLng = lng || window.CAMPUS_RIDE_CONFIG.DEFAULT_CAMPUS_LNG;
  window.open(`https://www.google.com/maps/search/?api=1&query=${targetLat},${targetLng}`, '_blank');
}

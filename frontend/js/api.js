/* ==========================================================================
   CAMPUS RIDE - Fetch API Wrapper & File Download Helpers
   ========================================================================== */

async function apiFetch(path, options = {}) {
  if (window.CAMPUS_RIDE_CONFIG.IS_STATIC_GITHUB_PAGES && typeof window.handleStaticDemoApi === 'function') {
    return await window.handleStaticDemoApi(path, options);
  }
  const base = window.CAMPUS_RIDE_CONFIG.API_BASE;
  const token = getAuthToken();

  const headers = Object.assign(
    { 'Content-Type': 'application/json' },
    options.headers || {}
  );

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${base}${path}`, {
      ...options,
      headers
    });
  } catch (networkErr) {
    throw new Error('Cannot connect to Campus Ride backend server. Make sure Spring Boot is running on port 8080.');
  }

  if (response.status === 401) {
    clearAuthSession();
    if (!window.location.pathname.endsWith('index.html') && window.location.pathname !== '/') {
      window.location.href = 'index.html';
    }
    throw new Error('Session expired. Please sign in again.');
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await response.json().catch(() => ({}))
    : await response.text().catch(() => '');

  if (!response.ok) {
    const errMsg = (data && data.error) || (data && data.message) || (typeof data === 'string' && data) || `Request failed (${response.status})`;
    throw new Error(errMsg);
  }

  return data;
}

async function downloadProtectedFile(path, filename) {
  if (window.CAMPUS_RIDE_CONFIG.IS_STATIC_GITHUB_PAGES && typeof window.handleStaticDemoDownload === 'function') {
    return window.handleStaticDemoDownload(path, filename);
  }
  const base = window.CAMPUS_RIDE_CONFIG.API_BASE;
  const token = getAuthToken();
  const res = await fetch(`${base}${path}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  });
  if (!res.ok) {
    throw new Error(`Download failed (${res.status})`);
  }
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

function getQrImageUrl(qrContent, size = 180) {
  const code = encodeURIComponent(qrContent || 'PASS_INVALID');
  if (window.CAMPUS_RIDE_CONFIG.IS_STATIC_GITHUB_PAGES) {
    return `https://api.qrserver.com/v1/create-qr-code/?size=${size}x${size}&data=${code}`;
  }
  const base = window.CAMPUS_RIDE_CONFIG.API_BASE;
  const token = encodeURIComponent(getAuthToken());
  return `${base}/api/passes/qr?code=${code}&size=${size}&token=${token}`;
}

let cachedPublicConfig = null;
async function loadPublicConfig() {
  if (cachedPublicConfig) return cachedPublicConfig;
  try {
    cachedPublicConfig = await apiFetch('/api/auth/config', { method: 'GET' });
  } catch (e) {
    cachedPublicConfig = {
      googleSignInEnabled: false,
      googleClientId: '',
      googleMapsEnabled: false,
      googleMapsApiKey: ''
    };
  }
  return cachedPublicConfig;
}

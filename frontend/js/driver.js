/* ==========================================================================
   CAMPUS RIDE - Driver Console Logic, GPS Streaming & QR Verification
   ========================================================================== */

let driverData = null;
let geoWatchId = null;
let demoIntervalId = null;
let driverMap = null;
let driverBusMarker = null;
let cameraStream = null;
let cameraScanTimer = null;

// Pure in-memory UI state (resets on every page reload; never stored in localStorage/sessionStorage/DB)
const driverUiState = {
  activeTab: 'trip',
  gpsMode: 'OFFLINE', // OFFLINE | DEVICE_GPS | DEMO_MODE
  isSharingGps: false,
  isDemoMode: false,
  demoStepIndex: 0,
  tripActiveInSession: false,
  transientAlerts: []
};

function resetDriverTemporaryUi() {
  stopLocationWatchers();
  stopCameraScanner();

  driverUiState.activeTab = 'trip';
  driverUiState.gpsMode = 'OFFLINE';
  driverUiState.isSharingGps = false;
  driverUiState.isDemoMode = false;
  driverUiState.demoStepIndex = 0;
  driverUiState.tripActiveInSession = false;
  driverUiState.transientAlerts = [];

  updateGpsUI('OFFLINE');
  const tripBadge = document.getElementById('driverTripBadge');
  if (tripBadge) {
    tripBadge.innerText = 'STANDBY';
    tripBadge.className = 'status-badge warn';
  }
  const demoBtn = document.getElementById('demoGpsToggleBtn');
  if (demoBtn) {
    demoBtn.innerText = 'DEMO GPS MODE';
  }

  const qrInput = document.getElementById('qrTokenInput');
  if (qrInput) qrInput.value = '';
  const qrResult = document.getElementById('qrVerifyResultBox');
  if (qrResult) {
    qrResult.style.display = 'none';
    qrResult.innerHTML = '';
  }

  closeModal('qrScannerModal');
  closeModal('driverMapModal');
  closeModal('sosModal');
  switchDriverTab('trip');
}

window.addEventListener('beforeunload', () => {
  stopLocationWatchers();
  stopCameraScanner();
});

window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    resetDriverTemporaryUi();
  }
});

document.addEventListener('DOMContentLoaded', async () => {
  const user = requireAuth(['DRIVER', 'ADMIN']);
  if (!user) return;
  resetDriverTemporaryUi();
  await loadDriverDashboard();
  connectDriverRealtime();
});

async function loadDriverDashboard() {
  try {
    driverData = await apiFetch('/api/driver/dashboard');
    renderDriverDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to load driver console.', 'error');
  }
}

function renderDriverDashboard() {
  if (!driverData) return;

  document.getElementById('driverGreeting').innerText = `${driverData.fullName} (Driver)`;
  document.getElementById('driverSubGreeting').innerText =
    `Assigned: ${driverData.busNumber || 'No Bus'} • ${driverData.routeName || 'No Route'}`;

  document.getElementById('driverPassengerCount').innerText =
    `${driverData.passengerCount ?? 0} / ${driverData.busCapacity ?? 45}`;

  const tripBadge = document.getElementById('driverTripBadge');
  tripBadge.innerText = driverUiState.tripActiveInSession ? 'IN PROGRESS' : 'STANDBY';
  tripBadge.className = driverUiState.tripActiveInSession ? 'status-badge' : 'status-badge warn';

  updateGpsUI(driverUiState.gpsMode);

  if (driverData.currentLatitude && driverData.currentLongitude) {
    document.getElementById('driverCoordsText').innerText =
      `${driverData.currentLatitude.toFixed(4)}, ${driverData.currentLongitude.toFixed(4)}`;
  }

  renderRoster(driverData.roster || []);
  renderAbsentees(driverData.absentees || []);
  renderBroadcasts(driverData.alerts || []);
}

function updateGpsUI(mode) {
  driverUiState.gpsMode = mode;
  const statusEl = document.getElementById('driverGpsStatus');
  const subEl = document.getElementById('driverGpsSourceSub');
  const btn = document.getElementById('driverBroadcastBtn');
  const demoBtn = document.getElementById('demoGpsToggleBtn');

  if (mode === 'DEVICE_GPS') {
    statusEl.innerText = 'LIVE GPS';
    statusEl.style.color = '#10b981';
    subEl.innerText = 'Device Geolocation Active';
    btn.innerHTML = '<i class="fa-solid fa-circle-stop"></i> STOP GPS SHARING';
    if (demoBtn) demoBtn.innerText = 'DEMO GPS MODE';
    driverUiState.isSharingGps = true;
    driverUiState.isDemoMode = false;
  } else if (mode === 'DEMO_MODE') {
    statusEl.innerText = 'DEMO MODE';
    statusEl.style.color = '#f59e0b';
    subEl.innerText = 'Simulated Route (In-Memory Demo)';
    btn.innerHTML = '<i class="fa-solid fa-circle-stop"></i> STOP DEMO TRIP';
    if (demoBtn) demoBtn.innerText = 'STOP DEMO MODE';
    driverUiState.isSharingGps = true;
    driverUiState.isDemoMode = true;
  } else {
    statusEl.innerText = 'OFFLINE';
    statusEl.style.color = '#ef4444';
    subEl.innerText = 'GPS Sharing Inactive';
    btn.innerHTML = '<i class="fa-solid fa-satellite-dish"></i> START TRIP (GPS ON)';
    if (demoBtn) demoBtn.innerText = 'DEMO GPS MODE';
    driverUiState.isSharingGps = false;
    driverUiState.isDemoMode = false;
  }
}

function renderRoster(roster) {
  const container = document.getElementById('driverRosterList');
  document.getElementById('driverRosterTitle').innerHTML =
    `<i class="fa-solid fa-list-check"></i> ${escapeHtml(driverData.routeName || 'Route')} Roster (${roster.length} Enrolled)`;

  if (!roster.length) {
    container.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No students enrolled on this bus yet.</div>';
    return;
  }

  container.innerHTML = roster.map((s) => {
    let badgeStyle = 'background:rgba(59,130,246,0.2);color:#3b82f6;';
    if (s.boardingStatus === 'ONBOARD') badgeStyle = 'background:rgba(16,185,129,0.2);color:var(--accent-green);';
    if (s.boardingStatus === 'NOT_COMING') badgeStyle = 'background:rgba(245,158,11,0.2);color:var(--accent-amber);';

    return `
      <div style="border-bottom:1px solid rgba(255,255,255,0.1);padding:10px 0;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <div>
            <strong style="font-size:13px;">${escapeHtml(s.fullName)}</strong>
            ${s.qrVerified ? '<i class="fa-solid fa-circle-check" style="color:#10b981;font-size:11px;margin-left:4px;" title="QR Verified"></i>' : ''}
            <br><span style="font-size:10px;color:#94a3b8;">Stop: ${escapeHtml(s.stopName || '-')} • ${escapeHtml(s.scheduledTime || '07:30 AM')}</span>
          </div>
          <span style="font-size:10px;padding:4px 8px;border-radius:8px;font-weight:700;${badgeStyle}">${escapeHtml(s.boardingStatus.replace('_', ' '))}</span>
        </div>
        <div style="display:flex;gap:6px;margin-top:8px;">
          <button class="mini-pill-btn green" onclick="updateStudentStatus(${s.studentId}, 'ONBOARD')">Onboard</button>
          <button class="mini-pill-btn blue" onclick="updateStudentStatus(${s.studentId}, 'WAITING')">Waiting</button>
          <button class="mini-pill-btn amber" onclick="updateStudentStatus(${s.studentId}, 'NOT_COMING')">Not Coming</button>
        </div>
      </div>
    `;
  }).join('');
}

function renderAbsentees(absentees) {
  const badge = document.getElementById('absentBadgeCount');
  if (badge) badge.innerText = absentees.length;

  const list = document.getElementById('driverAbsenteesList');
  if (!absentees.length) {
    list.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No students marked Not Coming Today.</div>';
    return;
  }

  list.innerHTML = absentees.map((a) => `
    <div style="display:flex;align-items:center;gap:10px;margin-bottom:8px;border-bottom:1px solid rgba(255,255,255,0.08);padding-bottom:8px;">
      <i class="fa-solid fa-user-slash" style="color:var(--accent-amber);font-size:16px;"></i>
      <div>
        <h4 style="font-size:13px;font-weight:700;">${escapeHtml(a.fullName)}</h4>
        <p style="font-size:10px;color:#94a3b8;">Stop: ${escapeHtml(a.stopName || 'Campus Gate')} • ${escapeHtml(a.scheduledTime || '')}</p>
      </div>
    </div>
  `).join('');
}

function renderBroadcasts(alerts) {
  const box = document.getElementById('driverBroadcastList');
  if (!alerts.length) {
    box.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No campus broadcasts yet.</div>';
    return;
  }
  box.innerHTML = alerts.slice(0, 6).map((n) => `
    <div style="border-bottom:1px solid rgba(255,255,255,0.08);padding:6px 0;">
      <strong style="font-size:12px;color:white;">${escapeHtml(n.title)}</strong>
      <p style="font-size:10px;color:#94a3b8;">${escapeHtml(n.message)}</p>
    </div>
  `).join('');
}

async function updateStudentStatus(studentId, boardingStatus) {
  try {
    await apiFetch('/api/driver/boarding', {
      method: 'POST',
      body: JSON.stringify({ studentId, boardingStatus })
    });
    showToast(`Updated boarding status to ${boardingStatus.replace('_', ' ')}`, 'success');
    await loadDriverDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to update status.', 'error');
  }
}

async function toggleDriverBroadcast() {
  if (driverUiState.isSharingGps) {
    stopLocationWatchers();
    updateGpsUI('OFFLINE');
    showToast('GPS sharing paused.', 'info');
    return;
  }

  if (!navigator.geolocation) {
    showToast('Device Geolocation is not supported in this browser. Use Demo GPS Mode to simulate.', 'warning');
    return;
  }

  showToast('Requesting browser GPS permission...', 'info');
  navigator.geolocation.getCurrentPosition(
    async (pos) => {
      await apiFetch('/api/driver/trip/start?gpsMode=DEVICE_GPS', { method: 'POST' });
      driverUiState.tripActiveInSession = true;
      updateGpsUI('DEVICE_GPS');
      document.getElementById('driverTripBadge').innerText = 'IN PROGRESS';
      document.getElementById('driverTripBadge').className = 'status-badge';
      await pushLocationToServer(pos.coords.latitude, pos.coords.longitude, pos.coords.speed ? pos.coords.speed * 3.6 : 32, 'DEVICE_GPS');

      geoWatchId = navigator.geolocation.watchPosition(
        (updatePos) => {
          const speed = updatePos.coords.speed ? updatePos.coords.speed * 3.6 : 36;
          pushLocationToServer(updatePos.coords.latitude, updatePos.coords.longitude, speed, 'DEVICE_GPS');
        },
        () => {},
        { enableHighAccuracy: true, maximumAge: 5000 }
      );
      showToast('Live Device GPS trip started!', 'success');
    },
    () => {
      showToast('Location permission denied/unavailable. Click "DEMO GPS MODE" if you want to demonstrate simulated route movement.', 'warning', 5000);
    },
    { enableHighAccuracy: true, timeout: 7000 }
  );
}

async function toggleDemoGpsMode() {
  if (driverUiState.isDemoMode) {
    stopLocationWatchers();
    driverUiState.tripActiveInSession = false;
    document.getElementById('driverTripBadge').innerText = 'STANDBY';
    document.getElementById('driverTripBadge').className = 'status-badge warn';
    updateGpsUI('OFFLINE');
    showToast('Demo GPS route stopped.', 'info');
    return;
  }

  stopLocationWatchers();
  driverUiState.tripActiveInSession = true;
  driverUiState.demoStepIndex = 0;
  updateGpsUI('DEMO_MODE');
  document.getElementById('driverTripBadge').innerText = 'DEMO ACTIVE';
  document.getElementById('driverTripBadge').className = 'status-badge';

  const stops = driverData?.stops && driverData.stops.length > 0
    ? driverData.stops
    : [
        { stopName: 'Shivaji Nagar Gate', latitude: 18.5204, longitude: 73.8567 },
        { stopName: 'Swargate Chowk', latitude: 18.5018, longitude: 73.8636 },
        { stopName: 'Katraj Chowk', latitude: 18.4575, longitude: 73.8677 },
        { stopName: 'Zeal College Campus', latitude: 18.4485, longitude: 73.8242 }
      ];

  const sendDemoPoint = () => {
    const stop = stops[driverUiState.demoStepIndex % stops.length];
    const nextStop = stops[(driverUiState.demoStepIndex + 1) % stops.length];
    driverUiState.demoStepIndex++;
    pushDemoLocationToServer(stop.latitude, stop.longitude, 40, nextStop.stopName);
  };
  sendDemoPoint();
  demoIntervalId = setInterval(sendDemoPoint, 4500);
  showToast('Demo GPS Mode active (in-memory only; resets on reload).', 'warning');
}

async function pushDemoLocationToServer(lat, lng, speedKmh, nextStopName) {
  try {
    await apiFetch('/api/driver/demo-location', {
      method: 'POST',
      body: JSON.stringify({
        latitude: lat,
        longitude: lng,
        speedKmh: Math.round(speedKmh),
        nextStopName: nextStopName || 'Campus Gate',
        etaMinutes: 4,
        gpsSource: 'DEMO_MODE'
      })
    });
    document.getElementById('driverCoordsText').innerText = `${lat.toFixed(4)}, ${lng.toFixed(4)} (DEMO_MODE)`;
    if (driverBusMarker) driverBusMarker.setLatLng([lat, lng]);
  } catch (e) {}
}

async function pushLocationToServer(lat, lng, speedKmh, gpsSource, nextStopName) {
  try {
    await apiFetch('/api/driver/location', {
      method: 'POST',
      body: JSON.stringify({
        latitude: lat,
        longitude: lng,
        speedKmh: Math.round(speedKmh),
        nextStopName: nextStopName || (driverData?.stops?.[1]?.stopName || 'Campus Gate'),
        etaMinutes: 4,
        gpsSource
      })
    });
    document.getElementById('driverCoordsText').innerText = `${lat.toFixed(4)}, ${lng.toFixed(4)} (${gpsSource})`;
    if (driverBusMarker) driverBusMarker.setLatLng([lat, lng]);
  } catch (e) {}
}

function stopLocationWatchers() {
  if (geoWatchId !== null && navigator.geolocation) {
    navigator.geolocation.clearWatch(geoWatchId);
    geoWatchId = null;
  }
  if (demoIntervalId !== null) {
    clearInterval(demoIntervalId);
    demoIntervalId = null;
  }
}

async function endDriverTrip() {
  stopLocationWatchers();
  const wasDemo = driverUiState.isDemoMode;
  driverUiState.tripActiveInSession = false;
  if (wasDemo) {
    updateGpsUI('OFFLINE');
    document.getElementById('driverTripBadge').innerText = 'STANDBY';
    document.getElementById('driverTripBadge').className = 'status-badge warn';
    showToast('Demo trip ended.', 'info');
    return;
  }
  try {
    const res = await apiFetch('/api/driver/trip/end', { method: 'POST' });
    updateGpsUI('OFFLINE');
    showToast(res.message || 'Trip Ended! Daily log saved to database.', 'success');
    await loadDriverDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to end trip.', 'error');
  }
}

function switchDriverTab(subTab) {
  driverUiState.activeTab = subTab;
  document.querySelectorAll('.driver-subview').forEach((el) => (el.style.display = 'none'));
  ['driverTabBtnTrip', 'driverTabBtnStudents', 'driverTabBtnAlerts'].forEach((id) => {
    const btn = document.getElementById(id);
    btn.style.background = 'transparent';
    btn.style.color = 'rgba(255,255,255,0.6)';
  });

  if (subTab === 'trip') {
    document.getElementById('driverViewTrip').style.display = 'block';
    document.getElementById('driverTabBtnTrip').style.background = 'var(--primary-blue)';
    document.getElementById('driverTabBtnTrip').style.color = 'white';
  } else if (subTab === 'students') {
    document.getElementById('driverViewStudents').style.display = 'block';
    document.getElementById('driverTabBtnStudents').style.background = 'var(--primary-blue)';
    document.getElementById('driverTabBtnStudents').style.color = 'white';
  } else {
    document.getElementById('driverViewAlerts').style.display = 'block';
    document.getElementById('driverTabBtnAlerts').style.background = 'var(--primary-blue)';
    document.getElementById('driverTabBtnAlerts').style.color = 'white';
  }
}

// QR Verification
function openQrScannerModal() {
  document.getElementById('qrVerifyResultBox').style.display = 'none';
  document.getElementById('qrTokenInput').value = '';
  openModal('qrScannerModal');
}

function closeQrScannerModal() {
  stopCameraScanner();
  closeModal('qrScannerModal');
}

async function startCameraScanner() {
  if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
    showToast('Camera access unavailable. Enter Pass Code or PRN below.', 'warning');
    return;
  }
  try {
    cameraStream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
    const video = document.getElementById('qrVideo');
    video.srcObject = cameraStream;
    document.getElementById('cameraPreviewWrap').style.display = 'block';

    if ('BarcodeDetector' in window) {
      const detector = new BarcodeDetector({ formats: ['qr_code'] });
      cameraScanTimer = setInterval(async () => {
        try {
          const codes = await detector.detect(video);
          if (codes.length > 0 && codes[0].rawValue) {
            document.getElementById('qrTokenInput').value = codes[0].rawValue;
            stopCameraScanner();
            await submitQrVerification(codes[0].rawValue);
          }
        } catch (e) {}
      }, 600);
    } else {
      showToast('Camera active. If auto-decode is unsupported in this browser, enter Pass Code/PRN below.', 'info');
    }
  } catch (err) {
    showToast('Camera permission denied. Enter Pass Code or PRN manually below.', 'warning');
  }
}

function stopCameraScanner() {
  if (cameraScanTimer) {
    clearInterval(cameraScanTimer);
    cameraScanTimer = null;
  }
  if (cameraStream) {
    cameraStream.getTracks().forEach((t) => t.stop());
    cameraStream = null;
  }
  document.getElementById('cameraPreviewWrap').style.display = 'none';
}

async function verifyPassManually(event) {
  event.preventDefault();
  const code = document.getElementById('qrTokenInput').value.trim();
  if (!code) return;
  await submitQrVerification(code);
}

async function submitQrVerification(tokenOrCode) {
  const btn = document.getElementById('verifyQrBtn');
  setButtonLoading(btn, true, 'Verifying...');
  try {
    const res = await apiFetch('/api/passes/verify', {
      method: 'POST',
      body: JSON.stringify({ tokenOrCode })
    });
    const box = document.getElementById('qrVerifyResultBox');
    box.style.display = 'block';
    box.style.borderColor = res.valid ? 'var(--accent-green)' : 'var(--accent-red)';
    box.innerHTML = res.valid
      ? `<strong style="color:var(--accent-green);font-size:13px;"><i class="fa-solid fa-circle-check"></i> ${escapeHtml(res.message)}</strong>
         <div style="font-size:11px;color:#cbd5e1;margin-top:6px;">
           PRN: ${escapeHtml(res.prnNumber)} • ${escapeHtml(res.departmentYear)}<br>
           Stop: ${escapeHtml(res.boardingStop)} • Valid Until: ${escapeHtml(res.validUntil)}
         </div>`
      : `<strong style="color:var(--accent-red);font-size:13px;"><i class="fa-solid fa-circle-xmark"></i> ${escapeHtml(res.message)}</strong>`;

    if (res.valid) {
      showToast(res.message, 'success');
      await loadDriverDashboard();
    }
  } catch (err) {
    showToast(err.message || 'Verification failed.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

// Route Map Modal
function openDriverMapModal() {
  openModal('driverMapModal');
  setTimeout(() => {
    const stops = driverData?.stops || [];
    const lat = driverData?.currentLatitude || 18.4620;
    const lng = driverData?.currentLongitude || 73.8510;
    if (!driverMap) {
      driverMap = L.map('driverMapContainer').setView([lat, lng], 12);
      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(driverMap);
      if (stops.length > 0) {
        L.polyline(stops.map((s) => [s.latitude, s.longitude]), { color: '#0f62fe', weight: 5 }).addTo(driverMap);
        stops.forEach((s) => {
          L.marker([s.latitude, s.longitude]).addTo(driverMap).bindPopup(`<b>${escapeHtml(s.stopName)}</b> (${escapeHtml(s.scheduledTime)})`);
        });
      }
      driverBusMarker = L.marker([lat, lng]).addTo(driverMap).bindPopup(`<b>${escapeHtml(driverData?.busNumber || 'Bus')}</b>`).openPopup();
    } else {
      driverMap.invalidateSize();
      if (driverBusMarker) driverBusMarker.setLatLng([lat, lng]);
    }
  }, 250);
}

async function sendDriverSos() {
  const btn = document.getElementById('driverSosBtn');
  setButtonLoading(btn, true, 'Sending SOS...');
  try {
    const res = await apiFetch('/api/sos', {
      method: 'POST',
      body: JSON.stringify({
        latitude: driverData?.currentLatitude || 18.4485,
        longitude: driverData?.currentLongitude || 73.8242,
        message: `Driver Emergency SOS from ${driverData?.fullName} (${driverData?.busNumber || 'Bus'})`
      })
    });
    closeModal('sosModal');
    showToast(res.message || 'Driver SOS sent to Admin!', 'error', 5000);
  } catch (err) {
    showToast(err.message || 'Failed to send SOS.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

function connectDriverRealtime() {
  window.campusSocket.connect({
    '/topic/attendance': (msg) => {
      if (!driverData || msg.busId === driverData.busId || msg.busId === 0) {
        showToast(`${msg.studentName}: ${msg.boardingStatus.replace('_', ' ')} (${msg.stopName})`, 'warning');
        loadDriverDashboard();
      }
    },
    '/topic/notifications': (n) => {
      if (n.targetRole === 'ALL' || n.targetRole === 'DRIVER') {
        showToast(`${n.title}: ${n.message}`, 'info');
        loadDriverDashboard();
      }
    }
  });
}

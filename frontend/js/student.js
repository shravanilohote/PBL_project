/* ==========================================================================
   CAMPUS RIDE - Student Portal Logic, Live Map & WebSocket Updates
   ========================================================================== */

let studentData = null;
let leafletMap = null;
let googleMap = null;
let busMarker = null;
let userMarker = null;
let useGoogleMaps = false;

// Pure in-memory UI state (resets on every page reload; never stored in localStorage/sessionStorage/DB)
const studentUiState = {
  activeScreen: 'studentHome',
  notComingNotified: false,
  boardingConfirmed: false,
  nearStopDismissed: false,
  stopsExpanded: false,
  liveStreamMode: 'STANDBY',
  transientNotifications: []
};

function resetStudentTemporaryUi() {
  studentUiState.activeScreen = 'studentHome';
  studentUiState.notComingNotified = false;
  studentUiState.boardingConfirmed = false;
  studentUiState.nearStopDismissed = false;
  studentUiState.stopsExpanded = false;
  studentUiState.liveStreamMode = 'STANDBY';
  studentUiState.transientNotifications = [];

  // Reset NOT COMING TODAY card & button back to initial interactive state
  const notComingBtn = document.getElementById('notComingBtn');
  if (notComingBtn) {
    notComingBtn.disabled = false;
    notComingBtn.innerText = 'NOT COMING TODAY';
    notComingBtn.style.background = 'var(--accent-amber)';
    delete notComingBtn.dataset.origHtml;
  }
  const absentTitle = document.getElementById('absentCardTitle');
  if (absentTitle) absentTitle.innerText = 'RIDE STATUS FOR TODAY';
  const absentDesc = document.getElementById('absentCardDesc');
  if (absentDesc) absentDesc.innerText = 'Not taking the campus bus today? Notify your driver.';

  // Reset BOARDING NOW button & near-stop banner
  const boardBtn = document.getElementById('boardingNowBtn');
  if (boardBtn) {
    boardBtn.disabled = false;
    boardBtn.innerText = 'BOARDING NOW';
    delete boardBtn.dataset.origHtml;
  }
  showNearStopAlert();

  // Reset accordion, stream badge, modals, and active screen
  const stopsAcc = document.getElementById('stopsAccordionList');
  if (stopsAcc) stopsAcc.style.display = 'none';
  updateGpsBadge('STANDBY');
  closeModal('qrModal');
  closeModal('sosModal');
  closeModal('scheduleModal');
  switchStudentScreen('studentHome');
}

window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    resetStudentTemporaryUi();
  }
});

document.addEventListener('DOMContentLoaded', async () => {
  const user = requireAuth(['STUDENT', 'ADMIN']);
  if (!user) return;

  resetStudentTemporaryUi();
  document.getElementById('timeGreeting').innerText = getDynamicGreeting();
  await loadStudentDashboard();
  loadPuneWeather();
  connectStudentRealtime();
});

async function loadStudentDashboard() {
  try {
    studentData = await apiFetch('/api/student/dashboard');
    renderStudentDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to load student dashboard.', 'error');
  }
}

function renderStudentDashboard() {
  if (!studentData) return;

  document.getElementById('studentAvatar').innerText = (studentData.fullName || 'S').charAt(0).toUpperCase();
  document.getElementById('studentGreeting').innerText = `Hello, ${studentData.fullName}`;
  document.getElementById('studentSubText').innerText = studentData.departmentYear || 'Campus Student';

  document.getElementById('studentBusNumber').innerText = studentData.busNumber || 'Bus #04';
  document.getElementById('studentDriverName').innerText = `Driver: ${studentData.driverName || 'Assigned Driver'}`;

  const statusBadge = document.getElementById('studentBusStatusBadge');
  statusBadge.innerText = studentData.runningStatus === 'RUNNING' ? 'ON ROUTE' : (studentData.runningStatus || 'IDLE');
  statusBadge.className = studentData.runningStatus === 'RUNNING' ? 'status-badge' : 'status-badge warn';

  document.getElementById('studentEtaVal').innerText = `${studentData.etaMinutes || 5} Mins`;
  document.getElementById('studentNextStopVal').innerText = studentData.nextStopName || studentData.defaultStopName || 'Campus Gate';
  document.getElementById('speedVal').innerText = `${Math.round(studentData.speedKmh || 0)} km/h`;

  // Temporary UI button states use in-memory state ONLY (not hydrated from DB across reloads)
  if (studentUiState.notComingNotified) {
    updateAttendanceButtonUI('NOT_COMING');
  } else if (studentUiState.boardingConfirmed) {
    updateAttendanceButtonUI('ONBOARD');
  } else {
    updateAttendanceButtonUI('DEFAULT');
  }

  // Live tracking metadata (starts in STANDBY on reload until live stream updates arrive)
  document.getElementById('liveRouteHeaderTitle').innerText = `${studentData.busNumber || 'Bus #04'} Live Route`;
  updateGpsBadge(studentUiState.liveStreamMode);

  document.getElementById('nearStopDesc').innerText =
    `${studentData.busNumber || 'Bus #04'} is ${studentData.etaMinutes || 5} mins away from your stop (${studentData.defaultStopName || 'Campus Gate'}).`;

  // Timeline
  document.getElementById('timelineDuration').innerText = `${studentData.estimatedDurationMins || 34} min`;
  document.getElementById('timelineOriginDest').innerText = `${studentData.routeOrigin || 'Shivaji Nagar Hub'} — ${studentData.routeDestination || 'Zeal College'}`;
  document.getElementById('timelineRouteLabel').innerText = studentData.routeName || 'Route A (Zeal College Express)';
  document.getElementById('timelineNextStop').innerText = studentData.nextStopName || 'Swargate Chowk';
  document.getElementById('timelineEtaBadge').innerText = `ETA ${studentData.etaMinutes || 5} mins`;
  document.getElementById('timelineFreqPill').innerText = `Every ${studentData.frequencyMins || 10} min`;

  const stops = studentData.stops || [];
  if (stops.length > 0) {
    document.getElementById('timelineStartStop').innerText = stops[0].stopName;
    document.getElementById('timelineStartTime').innerText = stops[0].scheduledTime;
    const last = stops[stops.length - 1];
    document.getElementById('timelineDestStop').innerText = last.stopName;
    document.getElementById('timelineDestTime').innerText = last.scheduledTime;
    document.getElementById('stopsAccordionLabel').innerText = `${stops.length} Stops • Scheduled Route`;
    document.getElementById('stopsAccordionList').innerHTML = stops
      .map((s) => `<div>${s.stopOrder}. ${escapeHtml(s.stopName)} • ${escapeHtml(s.scheduledTime)}</div>`)
      .join('');
    document.getElementById('scheduleStopsList').innerHTML = stops
      .map((s) => `<div style="display:flex;justify-content:space-between;border-bottom:1px solid rgba(255,255,255,0.08);padding:5px 0;"><span>${s.stopOrder}. ${escapeHtml(s.stopName)}</span><strong>${escapeHtml(s.scheduledTime)}</strong></div>`)
      .join('');
  }

  // Notifications feed
  renderNotificationsFeed(studentData.recentNotifications || []);
}

function updateGpsBadge(gpsSource) {
  const badge = document.getElementById('liveStreamBadge');
  if (!badge) return;
  if (gpsSource === 'DEVICE_GPS') {
    badge.className = 'gps-mode-pill real';
    badge.innerText = '● STREAMING LIVE GPS';
  } else if (gpsSource === 'DEMO_MODE') {
    badge.className = 'gps-mode-pill demo';
    badge.innerText = '● DEMO ROUTE MODE';
  } else {
    badge.className = 'gps-mode-pill offline';
    badge.innerText = '● GPS STANDBY';
  }
}

function updateAttendanceButtonUI(status) {
  const btn = document.getElementById('notComingBtn');
  const title = document.getElementById('absentCardTitle');
  const desc = document.getElementById('absentCardDesc');
  const boardBtn = document.getElementById('boardingNowBtn');

  if (status === 'NOT_COMING') {
    btn.innerText = 'NOTIFIED ✓';
    btn.style.background = '#64748b';
    btn.disabled = true;
    title.innerText = 'ABSENCE NOTIFIED';
    desc.innerText = 'Your driver has been notified that you are not coming today.';
  } else if (status === 'ONBOARD') {
    btn.innerText = 'ONBOARD ✓';
    btn.style.background = 'var(--accent-green)';
    btn.disabled = true;
    title.innerText = 'BOARDED TODAY';
    desc.innerText = 'You are marked ONBOARD for today’s campus ride.';
    if (boardBtn) {
      boardBtn.innerText = 'BOARDED ✓';
      boardBtn.disabled = true;
    }
  } else {
    btn.innerText = 'NOT COMING TODAY';
    btn.style.background = 'var(--accent-amber)';
    btn.disabled = false;
    title.innerText = 'RIDE STATUS FOR TODAY';
    desc.innerText = 'Not taking the campus bus today? Notify your driver.';
    if (boardBtn) {
      boardBtn.innerText = 'BOARDING NOW';
      boardBtn.disabled = false;
    }
  }
}

function renderNotificationsFeed(items) {
  const feed = document.getElementById('studentAlertsFeed');
  if (!feed) return;
  const combined = [...studentUiState.transientNotifications, ...(items || [])];
  if (combined.length === 0) {
    feed.innerHTML = '<div style="color:#94a3b8;">No recent alerts.</div>';
    return;
  }
  feed.innerHTML = combined.slice(0, 4).map((n) => `
    <div style="border-bottom:1px solid rgba(255,255,255,0.08);padding-bottom:6px;">
      <strong style="color:white;">${escapeHtml(n.title)}</strong>
      <div style="color:#94a3b8;font-size:10px;">${escapeHtml(n.message)}</div>
    </div>
  `).join('');
}

async function markNotComingToday() {
  const btn = document.getElementById('notComingBtn');
  setButtonLoading(btn, true, 'Sending...');
  try {
    await apiFetch('/api/student/attendance', {
      method: 'POST',
      body: JSON.stringify({
        boardingStatus: 'NOT_COMING',
        stopName: studentData ? studentData.defaultStopName : 'Campus Gate'
      })
    });
    studentUiState.notComingNotified = true;
    updateAttendanceButtonUI('NOT_COMING');
    showToast('Absence alert sent to your driver console.', 'warning');
  } catch (err) {
    setButtonLoading(btn, false);
    showToast(err.message || 'Could not update ride status.', 'error');
  }
}

async function confirmBoardingNow() {
  const btn = document.getElementById('boardingNowBtn');
  setButtonLoading(btn, true, 'Confirming...');
  try {
    await apiFetch('/api/student/attendance', {
      method: 'POST',
      body: JSON.stringify({
        boardingStatus: 'ONBOARD',
        stopName: studentData ? studentData.defaultStopName : 'Campus Gate'
      })
    });
    studentUiState.boardingConfirmed = true;
    updateAttendanceButtonUI('ONBOARD');
    closeNearStopAlert();
    showToast(`Boarding confirmed for ${studentData?.busNumber || 'Bus #04'}!`, 'success');
  } catch (err) {
    setButtonLoading(btn, false);
    showToast(err.message || 'Failed to confirm boarding.', 'error');
  }
}

function switchStudentScreen(screenId) {
  studentUiState.activeScreen = screenId;
  document.querySelectorAll('.view-screen').forEach((el) => el.classList.remove('active'));
  document.getElementById(screenId).classList.add('active');

  document.getElementById('navHome').classList.toggle('active', screenId === 'studentHome');
  document.getElementById('navTrack').classList.toggle('active', screenId === 'liveTracking');

  if (screenId === 'liveTracking') {
    initStudentMap();
    setTimeout(() => {
      if (leafletMap) leafletMap.invalidateSize();
    }, 300);
  }
}

function closeNearStopAlert() {
  studentUiState.nearStopDismissed = true;
  document.getElementById('nearStopBanner').style.display = 'none';
  document.getElementById('map').style.height = '420px';
  document.getElementById('reopenAlertBtn').style.display = 'inline-flex';
  if (leafletMap) setTimeout(() => leafletMap.invalidateSize(), 300);
}

function showNearStopAlert() {
  studentUiState.nearStopDismissed = false;
  document.getElementById('nearStopBanner').style.display = 'flex';
  document.getElementById('map').style.height = '300px';
  document.getElementById('reopenAlertBtn').style.display = 'none';
  if (leafletMap) setTimeout(() => leafletMap.invalidateSize(), 300);
}

function toggleStopsAccordion() {
  const el = document.getElementById('stopsAccordionList');
  const nextExpanded = el.style.display === 'none';
  studentUiState.stopsExpanded = nextExpanded;
  el.style.display = nextExpanded ? 'block' : 'none';
}

async function initStudentMap() {
  if (leafletMap || googleMap) return;

  const cfg = await loadPublicConfig();
  const busLat = (studentData && studentData.busLatitude) || 18.4620;
  const busLng = (studentData && studentData.busLongitude) || 73.8510;
  const stops = (studentData && studentData.stops && studentData.stops.length > 0)
    ? studentData.stops
    : [
        { stopName: 'Shivaji Nagar Gate', latitude: 18.5204, longitude: 73.8567 },
        { stopName: 'Swargate Chowk', latitude: 18.5018, longitude: 73.8636 },
        { stopName: 'Katraj Chowk', latitude: 18.4575, longitude: 73.8677 },
        { stopName: 'Zeal College Campus', latitude: 18.4485, longitude: 73.8242 }
      ];

  // Try Google Maps JS API if configured in backend
  if (cfg.googleMapsEnabled && cfg.googleMapsApiKey) {
    try {
      await loadGoogleMapsScript(cfg.googleMapsApiKey);
      useGoogleMaps = true;
      initGoogleMap(busLat, busLng, stops);
      requestUserGeolocationPin();
      return;
    } catch (e) {
      useGoogleMaps = false;
    }
  }

  // Fallback / default Leaflet interactive map (matching original visual map)
  leafletMap = L.map('map').setView([busLat, busLng], 13);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(leafletMap);

  const routeCoords = stops.map((s) => [s.latitude, s.longitude]);
  L.polyline(routeCoords, { color: '#0f62fe', weight: 6, opacity: 0.85, dashArray: '10, 8' }).addTo(leafletMap);

  const stopIcon = L.divIcon({
    className: 'custom-stop-icon',
    html: '<div style="background:#f59e0b;border:2px solid white;border-radius:50%;width:22px;height:22px;display:flex;align-items:center;justify-content:center;box-shadow:0 0 8px #f59e0b;"><i class="fa-solid fa-map-pin" style="color:white;font-size:10px;"></i></div>',
    iconSize: [22, 22],
    iconAnchor: [11, 11]
  });

  stops.forEach((s, idx) => {
    L.marker([s.latitude, s.longitude], { icon: stopIcon })
      .addTo(leafletMap)
      .bindPopup(`<b>Stop ${idx + 1}: ${escapeHtml(s.stopName)}</b>`);
  });

  const busIcon = L.divIcon({
    className: 'custom-bus-icon',
    html: '<div style="background:#10b981;border:2px solid white;border-radius:50%;width:34px;height:34px;display:flex;align-items:center;justify-content:center;box-shadow:0 0 14px #10b981;"><i class="fa-solid fa-bus" style="color:white;font-size:16px;"></i></div>',
    iconSize: [34, 34],
    iconAnchor: [17, 17]
  });

  busMarker = L.marker([busLat, busLng], { icon: busIcon })
    .addTo(leafletMap)
    .bindPopup(`<b>${escapeHtml(studentData?.busNumber || 'Bus #04')}</b><br>Driver: ${escapeHtml(studentData?.driverName || 'Driver')}`)
    .openPopup();

  requestUserGeolocationPin();
}

function requestUserGeolocationPin() {
  if (!navigator.geolocation) return;
  navigator.geolocation.getCurrentPosition(
    (pos) => {
      const lat = pos.coords.latitude;
      const lng = pos.coords.longitude;
      if (useGoogleMaps && googleMap) {
        new google.maps.Marker({
          position: { lat, lng },
          map: googleMap,
          title: 'Your Live Device Location'
        });
      } else if (leafletMap) {
        userMarker = L.circleMarker([lat, lng], {
          color: '#0f62fe',
          fillColor: '#38bdf8',
          fillOpacity: 0.85,
          radius: 8
        }).addTo(leafletMap).bindPopup('<b>Your Live Device Location</b>');
      }
    },
    () => {
      // Permission declined or unavailable: do not fabricate device GPS
    },
    { enableHighAccuracy: true, timeout: 6000 }
  );
}

function loadGoogleMapsScript(apiKey) {
  return new Promise((resolve, reject) => {
    if (window.google && window.google.maps) {
      resolve();
      return;
    }
    const script = document.createElement('script');
    script.src = `https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(apiKey)}`;
    script.async = true;
    script.onload = resolve;
    script.onerror = reject;
    document.head.appendChild(script);
  });
}

function initGoogleMap(busLat, busLng, stops) {
  const el = document.getElementById('map');
  googleMap = new google.maps.Map(el, {
    center: { lat: busLat, lng: busLng },
    zoom: 13
  });
  const path = stops.map((s) => ({ lat: s.latitude, lng: s.longitude }));
  new google.maps.Polyline({
    path,
    geodesic: true,
    strokeColor: '#0f62fe',
    strokeOpacity: 0.9,
    strokeWeight: 5,
    map: googleMap
  });
  stops.forEach((s, idx) => {
    new google.maps.Marker({
      position: { lat: s.latitude, lng: s.longitude },
      map: googleMap,
      title: `Stop ${idx + 1}: ${s.stopName}`
    });
  });
  busMarker = new google.maps.Marker({
    position: { lat: busLat, lng: busLng },
    map: googleMap,
    title: studentData?.busNumber || 'Bus #04'
  });
}

function updateBusMarkerPosition(lat, lng, busNumber, speedKmh, gpsSource) {
  if (busMarker) {
    if (useGoogleMaps) {
      busMarker.setPosition({ lat, lng });
    } else {
      busMarker.setLatLng([lat, lng]);
      busMarker.setPopupContent(`<b>${escapeHtml(busNumber)}</b><br>Speed: ${Math.round(speedKmh)} km/h (${escapeHtml(gpsSource)})`);
    }
  }
}

function connectStudentRealtime() {
  window.campusSocket.connect(
    {
      '/topic/bus-location': (msg) => {
        if (!studentData || msg.busId === studentData.busId || msg.busNumber === studentData.busNumber) {
          studentData.busLatitude = msg.latitude;
          studentData.busLongitude = msg.longitude;
          studentData.speedKmh = msg.speedKmh;
          studentData.nextStopName = msg.nextStopName;
          studentData.etaMinutes = msg.etaMinutes;
          studentData.gpsSource = msg.gpsSource;
          studentUiState.liveStreamMode = msg.gpsSource || 'DEVICE_GPS';

          document.getElementById('speedVal').innerText = `${Math.round(msg.speedKmh)} km/h`;
          document.getElementById('studentNextStopVal').innerText = msg.nextStopName;
          document.getElementById('studentEtaVal').innerText = `${msg.etaMinutes} Mins`;
          document.getElementById('studentBusStatusBadge').innerText = 'ON ROUTE';
          document.getElementById('studentBusStatusBadge').className = 'status-badge';
          updateGpsBadge(studentUiState.liveStreamMode);
          updateBusMarkerPosition(msg.latitude, msg.longitude, msg.busNumber, msg.speedKmh, msg.gpsSource);
        }
      },
      '/topic/notifications': (n) => {
        if (n.targetRole === 'ALL' || n.targetRole === 'STUDENT') {
          studentUiState.transientNotifications.unshift(n);
          renderNotificationsFeed(studentData?.recentNotifications || []);
          showToast(`${n.title}: ${n.message}`, 'info');
        }
      }
    },
    (connected) => {
      const pill = document.getElementById('wsStatusPill');
      if (pill) {
        if (connected) {
          pill.style.display = 'inline-flex';
          pill.className = 'gps-mode-pill real';
          pill.innerText = '● LIVE SYNC';
        } else {
          pill.style.display = 'none';
        }
      }
    }
  );
}

function openQRModal() {
  if (studentData) {
    document.getElementById('qrModalName').innerText = studentData.fullName;
    document.getElementById('qrModalSub').innerText = `PRN: ${studentData.prnNumber} • ${studentData.departmentYear}`;
    document.getElementById('qrModalCode').innerText = `Pass Code: ${studentData.passCode} (Valid until ${studentData.passValidUntil})`;
    document.getElementById('qrModalImg').src = getQrImageUrl(studentData.qrToken, 170);
  }
  openModal('qrModal');
}

function openSOSModal() {
  openModal('sosModal');
}

async function sendSosAlert() {
  const btn = document.getElementById('sendSosBtn');
  setButtonLoading(btn, true, 'Broadcasting SOS...');
  let lat = studentData?.busLatitude || 18.4485;
  let lng = studentData?.busLongitude || 73.8242;

  if (navigator.geolocation) {
    try {
      const pos = await new Promise((res, rej) =>
        navigator.geolocation.getCurrentPosition(res, rej, { timeout: 3000 })
      );
      lat = pos.coords.latitude;
      lng = pos.coords.longitude;
    } catch (e) {}
  }

  try {
    const res = await apiFetch('/api/sos', {
      method: 'POST',
      body: JSON.stringify({
        latitude: lat,
        longitude: lng,
        message: `Student Emergency SOS from ${studentData?.fullName || 'Student'}`
      })
    });
    closeModal('sosModal');
    showToast(res.message || 'Emergency SOS broadcasted to Admin!', 'error', 5000);
  } catch (err) {
    showToast(err.message || 'Failed to send SOS alert.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

function openScheduleModal() {
  openModal('scheduleModal');
}

function openBusInGoogleMaps() {
  openGoogleMapsNative(studentData?.busLatitude, studentData?.busLongitude);
}

async function loadPuneWeather() {
  try {
    const res = await fetch('https://api.open-meteo.com/v1/forecast?latitude=18.4485&longitude=73.8242&current_weather=true');
    if (!res.ok) return;
    const json = await res.json();
    if (json && json.current_weather) {
      const temp = Math.round(json.current_weather.temperature);
      document.getElementById('weatherTempText').innerText = `${temp}°C Campus Live`;
      document.getElementById('weatherDescText').innerText = `Wind ${json.current_weather.windspeed} km/h • Pune Campus`;
    }
  } catch (e) {
    // Keep clean default weather status if offline
  }
}

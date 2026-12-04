/* ==========================================================================
   CAMPUS RIDE - Admin Command Center Logic
   ========================================================================== */

let adminOverview = null;
let allStudents = [];
let allDrivers = [];
let allBuses = [];
let allRoutes = [];
let allSos = [];
let allNotifications = [];
let fleetMap = null;

// Pure in-memory UI state (resets on every page reload)
const adminUiState = {
  activeTab: 'overview',
  studentSearchQuery: ''
};

function resetAdminTemporaryUi() {
  adminUiState.activeTab = 'overview';
  adminUiState.studentSearchQuery = '';

  const searchInput = document.getElementById('studentSearchInput');
  if (searchInput) searchInput.value = '';
  const pushInput = document.getElementById('pushInput');
  if (pushInput) pushInput.value = '';
  const pushTarget = document.getElementById('pushTargetRole');
  if (pushTarget) pushTarget.value = 'ALL';

  ['studentModal', 'driverModal', 'busModal', 'routeModal', 'stopModal', 'fleetMapModal'].forEach((id) => {
    closeModal(id);
    const form = document.querySelector(`#${id} form`);
    if (form) form.reset();
  });

  switchAdminTab('overview');
}

window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    resetAdminTemporaryUi();
    renderAdminStudents();
  }
});

document.addEventListener('DOMContentLoaded', async () => {
  const user = requireAuth(['ADMIN']);
  if (!user) return;
  resetAdminTemporaryUi();
  await refreshAllAdminData();
  connectAdminRealtime();
});

async function refreshAllAdminData() {
  try {
    const [overview, students, drivers, buses, routes, weekly, sos, notifs] = await Promise.all([
      apiFetch('/api/admin/overview'),
      apiFetch('/api/admin/students'),
      apiFetch('/api/admin/drivers'),
      apiFetch('/api/admin/buses'),
      apiFetch('/api/routes'),
      apiFetch('/api/admin/reports/weekly'),
      apiFetch('/api/admin/sos'),
      apiFetch('/api/admin/notifications')
    ]);

    adminOverview = overview;
    allStudents = students;
    allDrivers = drivers;
    allBuses = buses;
    allRoutes = routes;
    allSos = sos;
    allNotifications = notifs;

    renderOverview();
    renderAdminStudents();
    renderAdminDrivers();
    renderAdminBuses();
    renderAdminReports(weekly);
    renderAdminRoutes();
    renderAdminAlerts();
    populateSelectDropdowns();
  } catch (err) {
    showToast(err.message || 'Failed to load Admin Command Center.', 'error');
  }
}

function switchAdminTab(tab) {
  adminUiState.activeTab = tab;
  document.querySelectorAll('.admin-subview').forEach((el) => (el.style.display = 'none'));
  document.querySelectorAll('.admin-sidebar-btn').forEach((b) => b.classList.remove('active'));

  const map = {
    overview: ['adminOverview', 'sideBtnOverview'],
    students: ['adminStudents', 'sideBtnStudents'],
    drivers: ['adminDrivers', 'sideBtnDrivers'],
    buses: ['adminBuses', 'sideBtnBuses'],
    reports: ['adminReports', 'sideBtnReports'],
    routes: ['adminRoutes', 'sideBtnRoutes'],
    alerts: ['adminAlerts', 'sideBtnAlerts']
  };
  const pair = map[tab];
  if (pair) {
    document.getElementById(pair[0]).style.display = 'block';
    document.getElementById(pair[1]).classList.add('active');
  }
}

function renderOverview() {
  if (!adminOverview) return;
  document.getElementById('statActiveBuses').innerText = adminOverview.activeBuses;
  document.getElementById('statTotalDrivers').innerText = adminOverview.totalDrivers;
  document.getElementById('statTotalStudents').innerText = adminOverview.totalStudents;

  const badge = document.getElementById('adminSystemBadge');
  const sub = document.getElementById('adminSystemSub');
  const card = document.getElementById('adminSystemCard');

  if (adminOverview.activeSosAlerts > 0) {
    badge.innerText = `${adminOverview.activeSosAlerts} SOS ACTIVE`;
    badge.style.background = 'rgba(239,68,68,0.2)';
    badge.style.color = 'var(--accent-red)';
    card.style.borderColor = 'rgba(239,68,68,0.5)';
    sub.innerText = 'Emergency SOS alert requires immediate attention in Alerts tab.';
  } else {
    badge.innerText = 'SYSTEM OK';
    badge.style.background = 'rgba(16,185,129,0.2)';
    badge.style.color = '#10b981';
    card.style.borderColor = 'rgba(16,185,129,0.3)';
    sub.innerText = `All ${adminOverview.totalRoutes} routes operating normally. No active SOS alerts.`;
  }
}

function renderAdminStudents() {
  adminUiState.studentSearchQuery = (document.getElementById('studentSearchInput')?.value || '').trim().toLowerCase();
  const q = adminUiState.studentSearchQuery;
  const filtered = allStudents.filter(
    (s) => !q || s.fullName.toLowerCase().includes(q) || s.prnNumber.toLowerCase().includes(q)
  );
  const pendingCount = allStudents.filter((s) => s.approvalStatus === 'PENDING').length;

  document.getElementById('adminStudentHeader').innerHTML =
    `<i class="fa-solid fa-users"></i> Student Roster (${allStudents.length} Enrolled)`;
  document.getElementById('approvePendingBtn').innerHTML =
    `<i class="fa-solid fa-check"></i> APPROVE (${pendingCount})`;

  const list = document.getElementById('adminStudentsList');
  if (!filtered.length) {
    list.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No matching students.</div>';
    return;
  }

  list.innerHTML = filtered.map((s) => {
    const color = s.approvalStatus === 'APPROVED' ? 'var(--accent-green)' : s.approvalStatus === 'PENDING' ? 'var(--accent-amber)' : 'var(--accent-red)';
    return `
      <div style="border-bottom:1px solid rgba(255,255,255,0.1);padding:8px 0;">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:6px;">
          <div>
            <strong style="font-size:13px;">${escapeHtml(s.fullName)}</strong>
            <div style="font-size:10px;color:#94a3b8;">${escapeHtml(s.prnNumber)} • ${escapeHtml(s.departmentYear)}</div>
            <div style="font-size:10px;color:var(--sky-blue);">${escapeHtml(s.assignedBus?.busNumber || 'Unassigned')} • ${escapeHtml(s.defaultStopName || '-')}</div>
          </div>
          <span style="font-size:10px;color:${color};font-weight:bold;white-space:nowrap;">${escapeHtml(s.approvalStatus)}</span>
        </div>
        <div style="display:flex;gap:6px;margin-top:6px;">
          <button class="mini-pill-btn blue" onclick="openStudentModal(${s.id})">Edit / Assign</button>
          <button class="mini-pill-btn red" onclick="deleteStudent(${s.id})">Delete</button>
        </div>
      </div>
    `;
  }).join('');
}

function renderAdminDrivers() {
  document.getElementById('adminDriversHeader').innerHTML =
    `<i class="fa-solid fa-id-card"></i> Assigned Drivers (${allDrivers.length} Total)`;
  const list = document.getElementById('adminDriversList');
  if (!allDrivers.length) {
    list.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No drivers found.</div>';
    return;
  }

  list.innerHTML = allDrivers.map((d) => `
    <div style="border-bottom:1px solid rgba(255,255,255,0.1);padding:8px 0;">
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <strong style="font-size:12px;">${escapeHtml(d.fullName)} (${escapeHtml(d.badgeId)})</strong>
        <span style="font-size:10px;color:${d.gpsOnline ? '#10b981' : '#94a3b8'};font-weight:700;">
          ${d.gpsOnline ? '● GPS ONLINE' : '● OFFLINE'}
        </span>
      </div>
      <p style="font-size:10px;color:#94a3b8;margin:3px 0 6px 0;">
        ${escapeHtml(d.assignedBus?.busNumber || 'No Bus')} • ${escapeHtml(d.assignedRoute?.routeName || 'No Route')} • Lic: ${escapeHtml(d.licenseNumber)}
      </p>
      <button class="mini-pill-btn amber" onclick="openDriverModal(${d.id})">Edit / Assign Route</button>
    </div>
  `).join('');
}

function renderAdminBuses() {
  const list = document.getElementById('adminBusesList');
  if (!allBuses.length) {
    list.innerHTML = '<div class="glass-card" style="font-size:12px;color:#94a3b8;">No buses configured.</div>';
    return;
  }

  list.innerHTML = allBuses.map((b) => {
    const running = b.runningStatus === 'RUNNING';
    return `
      <div class="glass-card" style="padding:12px;margin-bottom:10px;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong style="font-size:13px;">${escapeHtml(b.busNumber)} • ${escapeHtml(b.route?.routeName || 'Unassigned')}</strong>
          <span style="font-size:10px;color:${running ? 'var(--accent-green)' : 'var(--accent-amber)'};font-weight:bold;">
            ${escapeHtml(b.runningStatus)} (${Math.round(b.currentSpeedKmh || 0)} km/h)
          </span>
        </div>
        <p style="font-size:10px;color:#94a3b8;margin-top:4px;">
          Capacity: ${b.currentOccupancy}/${b.capacity} • Fuel: ${b.fuelPercentage}% • Next Stop: ${escapeHtml(b.nextStopName || '-')} • GPS: ${escapeHtml(b.gpsSource)}
        </p>
        <div style="margin-top:6px;">
          <button class="mini-pill-btn blue" onclick="openBusModal(${b.id})">Edit Bus</button>
        </div>
      </div>
    `;
  }).join('');
}

function renderAdminReports(weekly) {
  if (!weekly) return;
  document.getElementById('repWeeklyTrips').innerText = `${weekly.totalWeeklyTrips} Trips`;
  document.getElementById('repAttRate').innerText = `${weekly.weeklyAttendanceRate}%`;
  document.getElementById('repAvgDelay').innerText = `${weekly.averageRouteDelayMins} Mins`;
  document.getElementById('repTotalRides').innerText = `${weekly.totalStudentRides} Rides`;
}

function renderAdminRoutes() {
  const list = document.getElementById('adminRoutesList');
  if (!allRoutes.length) {
    list.innerHTML = '<div class="glass-card">No routes configured.</div>';
    return;
  }
  list.innerHTML = allRoutes.map((r) => {
    const stopsText = (r.stops || []).map((s) => `${s.stopOrder}. ${s.stopName}`).join(' → ');
    return `
      <div class="glass-card" style="margin-bottom:10px;padding:12px;">
        <div style="display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid rgba(255,255,255,0.1);padding-bottom:6px;margin-bottom:6px;">
          <strong style="font-size:12px;color:var(--sky-blue);">${escapeHtml(r.routeName)}</strong>
          <span style="font-size:10px;color:#10b981;font-weight:700;">${(r.stops || []).length} STOPS</span>
        </div>
        <p style="font-size:10px;color:#94a3b8;">${escapeHtml(stopsText || `${r.origin} → ${r.destination}`)}</p>
      </div>
    `;
  }).join('');
}

function renderAdminAlerts() {
  const activeCount = allSos.filter((a) => a.status === 'ACTIVE').length;
  const badge = document.getElementById('adminSosCountBadge');
  if (activeCount > 0) {
    badge.style.display = 'inline-block';
    badge.innerText = activeCount;
  } else {
    badge.style.display = 'none';
  }

  const sosBox = document.getElementById('adminSosList');
  if (!allSos.length) {
    sosBox.innerHTML = '<div style="font-size:12px;color:#94a3b8;">No SOS alerts recorded.</div>';
  } else {
    sosBox.innerHTML = allSos.map((a) => {
      const color = a.status === 'ACTIVE' ? 'var(--accent-red)' : a.status === 'ACKNOWLEDGED' ? 'var(--accent-amber)' : 'var(--accent-green)';
      return `
        <div style="border-bottom:1px solid rgba(255,255,255,0.1);padding:8px 0;">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong style="font-size:12px;">${escapeHtml(a.reporterName)} (${escapeHtml(a.reporterRole)})</strong>
            <span style="font-size:10px;color:${color};font-weight:700;">${escapeHtml(a.status)}</span>
          </div>
          <p style="font-size:10px;color:#94a3b8;margin:3px 0;">${escapeHtml(a.message || '')}</p>
          <div style="display:flex;gap:6px;margin-top:4px;">
            ${a.status === 'ACTIVE' ? `<button class="mini-pill-btn amber" onclick="updateSosStatus(${a.id}, 'ACKNOWLEDGED')">Acknowledge</button>` : ''}
            ${a.status !== 'RESOLVED' ? `<button class="mini-pill-btn green" onclick="updateSosStatus(${a.id}, 'RESOLVED')">Resolve</button>` : ''}
          </div>
        </div>
      `;
    }).join('');
  }

  const histBox = document.getElementById('adminNotifHistory');
  histBox.innerHTML = allNotifications.slice(0, 12).map((n) => `
    <div style="border-bottom:1px solid rgba(255,255,255,0.08);padding:6px 0;">
      <strong style="font-size:11px;color:white;">${escapeHtml(n.title)}</strong>
      <div style="font-size:10px;color:#94a3b8;">${escapeHtml(n.message)}</div>
    </div>
  `).join('') || '<div style="font-size:11px;color:#94a3b8;">No notifications yet.</div>';
}

function populateSelectDropdowns() {
  const busOpts = '<option value="">-- Select Bus --</option>' +
    allBuses.map((b) => `<option value="${b.id}">${escapeHtml(b.busNumber)} (${escapeHtml(b.registrationNumber)})</option>`).join('');
  const routeOpts = '<option value="">-- Select Route --</option>' +
    allRoutes.map((r) => `<option value="${r.id}">${escapeHtml(r.routeName)}</option>`).join('');

  ['stuBusId', 'drvBusId'].forEach((id) => {
    const el = document.getElementById(id);
    if (el) el.innerHTML = busOpts;
  });
  ['stuRouteId', 'drvRouteId', 'busRouteField', 'stpRouteId'].forEach((id) => {
    const el = document.getElementById(id);
    if (el) el.innerHTML = routeOpts;
  });
}

async function sendAdminPush() {
  const msg = document.getElementById('pushInput').value.trim();
  const targetRole = document.getElementById('pushTargetRole').value;
  if (!msg) {
    showToast('Please enter a notification message.', 'warning');
    return;
  }
  const btn = document.getElementById('sendPushBtn');
  setButtonLoading(btn, true, 'Broadcasting...');
  try {
    await apiFetch('/api/admin/notifications/broadcast', {
      method: 'POST',
      body: JSON.stringify({ title: 'Campus Ride Broadcast', message: msg, targetRole })
    });
    document.getElementById('pushInput').value = '';
    showToast('Push notification broadcasted via WebSocket!', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Broadcast failed.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

async function approvePendingStudents() {
  try {
    const res = await apiFetch('/api/admin/students/approve-pending', { method: 'POST' });
    showToast(res.message || 'Approved pending students.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Approval failed.', 'error');
  }
}

function openStudentModal(studentId) {
  const s = studentId ? allStudents.find((x) => x.id === studentId) : null;
  document.getElementById('studentModalTitle').innerText = s ? 'Edit / Assign Student' : 'Add New Student';
  document.getElementById('stuId').value = s ? s.id : '';
  document.getElementById('stuName').value = s ? s.fullName : '';
  document.getElementById('stuEmail').value = s ? s.email : '';
  document.getElementById('stuPrn').value = s ? s.prnNumber : '';
  document.getElementById('stuDept').value = s ? s.departmentYear : '';
  document.getElementById('stuPhone').value = s ? (s.phone || '') : '';
  document.getElementById('stuBusId').value = s?.assignedBus?.id || '';
  document.getElementById('stuRouteId').value = s?.assignedRoute?.id || '';
  document.getElementById('stuStop').value = s?.defaultStopName || '';
  document.getElementById('stuStatus').value = s?.approvalStatus || 'APPROVED';
  openModal('studentModal');
}

async function saveStudentForm(event) {
  event.preventDefault();
  const id = document.getElementById('stuId').value;
  const payload = {
    fullName: document.getElementById('stuName').value.trim(),
    email: document.getElementById('stuEmail').value.trim(),
    prnNumber: document.getElementById('stuPrn').value.trim(),
    departmentYear: document.getElementById('stuDept').value.trim(),
    phone: document.getElementById('stuPhone').value.trim(),
    assignedBusId: document.getElementById('stuBusId').value ? Number(document.getElementById('stuBusId').value) : null,
    assignedRouteId: document.getElementById('stuRouteId').value ? Number(document.getElementById('stuRouteId').value) : null,
    defaultStopName: document.getElementById('stuStop').value.trim(),
    approvalStatus: document.getElementById('stuStatus').value
  };
  try {
    await apiFetch(id ? `/api/admin/students/${id}` : '/api/admin/students', {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    closeModal('studentModal');
    showToast('Student saved to MySQL database.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to save student.', 'error');
  }
}

async function deleteStudent(id) {
  if (!confirm('Delete this student record from the database?')) return;
  try {
    await apiFetch(`/api/admin/students/${id}`, { method: 'DELETE' });
    showToast('Student deleted.', 'info');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Delete failed.', 'error');
  }
}

function openAssignRouteFirstDriver() {
  if (allDrivers.length > 0) openDriverModal(allDrivers[0].id);
  else openDriverModal();
}

function openDriverModal(driverId) {
  const d = driverId ? allDrivers.find((x) => x.id === driverId) : null;
  document.getElementById('driverModalTitle').innerText = d ? 'Edit Driver & Route' : 'Add New Driver';
  document.getElementById('drvId').value = d ? d.id : '';
  document.getElementById('drvName').value = d ? d.fullName : '';
  document.getElementById('drvEmail').value = d ? d.email : '';
  document.getElementById('drvBadge').value = d ? d.badgeId : '';
  document.getElementById('drvLicense').value = d ? d.licenseNumber : '';
  document.getElementById('drvPhone').value = d ? (d.phone || '') : '';
  document.getElementById('drvBusId').value = d?.assignedBus?.id || '';
  document.getElementById('drvRouteId').value = d?.assignedRoute?.id || '';
  openModal('driverModal');
}

async function saveDriverForm(event) {
  event.preventDefault();
  const id = document.getElementById('drvId').value;
  const payload = {
    fullName: document.getElementById('drvName').value.trim(),
    email: document.getElementById('drvEmail').value.trim(),
    badgeId: document.getElementById('drvBadge').value.trim(),
    licenseNumber: document.getElementById('drvLicense').value.trim(),
    phone: document.getElementById('drvPhone').value.trim(),
    assignedBusId: document.getElementById('drvBusId').value ? Number(document.getElementById('drvBusId').value) : null,
    assignedRouteId: document.getElementById('drvRouteId').value ? Number(document.getElementById('drvRouteId').value) : null
  };
  try {
    await apiFetch(id ? `/api/admin/drivers/${id}` : '/api/admin/drivers', {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    closeModal('driverModal');
    showToast('Driver updated successfully.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to save driver.', 'error');
  }
}

function openBusModal(busId) {
  const b = busId ? allBuses.find((x) => x.id === busId) : null;
  document.getElementById('busModalTitle').innerText = b ? `Edit ${b.busNumber}` : 'Add New Bus';
  document.getElementById('busIdField').value = b ? b.id : '';
  document.getElementById('busNumField').value = b ? b.busNumber : '';
  document.getElementById('busRegField').value = b ? b.registrationNumber : '';
  document.getElementById('busRouteField').value = b?.route?.id || '';
  document.getElementById('busCapField').value = b ? b.capacity : 45;
  document.getElementById('busFuelField').value = b ? b.fuelPercentage : 85;
  document.getElementById('busStatusField').value = b ? b.runningStatus : 'IDLE';
  document.getElementById('busNextStopField').value = b ? (b.nextStopName || '') : '';
  openModal('busModal');
}

async function saveBusForm(event) {
  event.preventDefault();
  const id = document.getElementById('busIdField').value;
  const payload = {
    busNumber: document.getElementById('busNumField').value.trim(),
    registrationNumber: document.getElementById('busRegField').value.trim(),
    routeId: document.getElementById('busRouteField').value ? Number(document.getElementById('busRouteField').value) : null,
    capacity: Number(document.getElementById('busCapField').value || 45),
    fuelPercentage: Number(document.getElementById('busFuelField').value || 85),
    runningStatus: document.getElementById('busStatusField').value,
    nextStopName: document.getElementById('busNextStopField').value.trim()
  };
  try {
    await apiFetch(id ? `/api/admin/buses/${id}` : '/api/admin/buses', {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    closeModal('busModal');
    showToast('Bus saved successfully.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to save bus.', 'error');
  }
}

function openRouteModal() {
  openModal('routeModal');
}

async function saveRouteForm(event) {
  event.preventDefault();
  const payload = {
    routeCode: document.getElementById('rtCode').value.trim(),
    routeName: document.getElementById('rtName').value.trim(),
    origin: document.getElementById('rtOrigin').value.trim(),
    destination: document.getElementById('rtDest').value.trim(),
    estimatedDurationMins: Number(document.getElementById('rtDur').value || 35)
  };
  try {
    await apiFetch('/api/admin/routes', { method: 'POST', body: JSON.stringify(payload) });
    closeModal('routeModal');
    showToast('Route added successfully.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to add route.', 'error');
  }
}

function openStopModal() {
  openModal('stopModal');
}

async function saveStopForm(event) {
  event.preventDefault();
  const payload = {
    routeId: Number(document.getElementById('stpRouteId').value),
    stopName: document.getElementById('stpName').value.trim(),
    stopOrder: Number(document.getElementById('stpOrder').value),
    scheduledTime: document.getElementById('stpTime').value.trim(),
    latitude: Number(document.getElementById('stpLat').value),
    longitude: Number(document.getElementById('stpLng').value)
  };
  try {
    await apiFetch('/api/admin/stops', { method: 'POST', body: JSON.stringify(payload) });
    closeModal('stopModal');
    showToast('Bus stop added to route.', 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to add bus stop.', 'error');
  }
}

async function updateSosStatus(id, status) {
  try {
    await apiFetch(`/api/admin/sos/${id}/status?status=${status}`, { method: 'PATCH' });
    showToast(`SOS Alert marked ${status}.`, 'success');
    await refreshAllAdminData();
  } catch (err) {
    showToast(err.message || 'Failed to update SOS.', 'error');
  }
}

async function downloadWeeklyPdf() {
  const btn = document.getElementById('downloadPdfBtn');
  setButtonLoading(btn, true, 'Generating PDF...');
  try {
    await downloadProtectedFile('/api/admin/reports/weekly/pdf', 'campus-ride-weekly-report.pdf');
    showToast('Weekly PDF report downloaded!', 'success');
  } catch (err) {
    showToast(err.message || 'PDF export failed.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

async function exportRosterCsv() {
  const btn = document.getElementById('exportCsvBtn');
  setButtonLoading(btn, true, 'Exporting CSV...');
  try {
    await downloadProtectedFile('/api/admin/reports/roster/csv', 'campus-ride-roster.csv');
    showToast('System roster CSV exported!', 'success');
  } catch (err) {
    showToast(err.message || 'CSV export failed.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

function openFleetMapModal() {
  openModal('fleetMapModal');
  setTimeout(() => {
    if (!fleetMap) {
      fleetMap = L.map('adminFleetMap').setView([18.4680, 73.8450], 11);
      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(fleetMap);
    } else {
      fleetMap.invalidateSize();
    }
    allBuses.forEach((b) => {
      if (b.currentLatitude && b.currentLongitude) {
        L.marker([b.currentLatitude, b.currentLongitude])
          .addTo(fleetMap)
          .bindPopup(`<b>${escapeHtml(b.busNumber)}</b><br>${escapeHtml(b.route?.routeName || '')}<br>Status: ${escapeHtml(b.runningStatus)}`);
      }
    });
  }, 250);
}

function connectAdminRealtime() {
  window.campusSocket.connect({
    '/topic/sos': (alert) => {
      showToast(`EMERGENCY SOS: ${alert.reporterName} (${alert.reporterRole}) on ${alert.busNumber}`, 'error', 7000);
      refreshAllAdminData();
    },
    '/topic/bus-location': () => {
      refreshAllAdminData();
    }
  });
}

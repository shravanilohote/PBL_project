/* ==========================================================================
   CAMPUS RIDE - Role-Aware Profile Management
   ========================================================================== */

let profileData = null;

function resetProfileTemporaryUi() {
  closeModal('editProfileModal');
  closeModal('profileQrModal');
  closeModal('hotlineModal');
  const editForm = document.querySelector('#editProfileModal form');
  if (editForm) editForm.reset();
}

window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    resetProfileTemporaryUi();
  }
});

document.addEventListener('DOMContentLoaded', async () => {
  const user = requireAuth(['STUDENT', 'DRIVER', 'ADMIN']);
  if (!user) return;
  resetProfileTemporaryUi();
  await loadProfile();
});

async function loadProfile() {
  try {
    profileData = await apiFetch('/api/profile');
    renderProfile(profileData);
  } catch (err) {
    showToast(err.message || 'Failed to load profile.', 'error');
  }
}

function renderProfile(data) {
  if (!data) return;
  const role = data.role;

  document.getElementById('studentProfileSection').style.display = role === 'STUDENT' ? 'block' : 'none';
  document.getElementById('driverProfileSection').style.display = role === 'DRIVER' ? 'block' : 'none';
  document.getElementById('adminProfileSection').style.display = role === 'ADMIN' ? 'block' : 'none';

  const badge = document.getElementById('profileRoleBadge');
  if (role === 'DRIVER') {
    badge.innerText = 'DRIVER CONSOLE';
    badge.style.color = 'var(--accent-amber)';
    badge.style.borderColor = 'var(--accent-amber)';
    badge.style.background = 'rgba(245,158,11,0.15)';
  } else if (role === 'ADMIN') {
    badge.innerText = 'ADMIN COMMAND CENTER';
    badge.style.color = 'var(--accent-green)';
    badge.style.borderColor = 'var(--accent-green)';
    badge.style.background = 'rgba(16,185,129,0.15)';
  } else {
    badge.innerText = 'STUDENT PORTAL';
    badge.style.color = 'var(--sky-blue)';
    badge.style.borderColor = 'var(--sky-blue)';
    badge.style.background = 'rgba(56,189,248,0.15)';
  }

  const initial = (data.fullName || 'U').charAt(0).toUpperCase();

  if (role === 'STUDENT') {
    document.getElementById('studentProfileAvatar').innerText = initial;
    document.getElementById('studentProfileName').innerHTML = `${escapeHtml(data.fullName)} <i class="fa-solid fa-circle-check" style="color: #38bdf8; font-size: 16px;"></i>`;
    document.getElementById('studentProfileSub').innerText = `PRN: ${data.code} • ${data.department}`;
    document.getElementById('studentProfileEmail').innerText = data.email;
    document.getElementById('studentProfilePhone').innerText = data.phone || '-';
    document.getElementById('studentProfileRoute').innerText = data.routeName || '-';
    document.getElementById('studentProfileStop').innerText = data.stopName || '-';
    document.getElementById('studentStatAttendance').innerText = `${data.attendancePercentage ?? 0}%`;
    document.getElementById('studentStatRides').innerText = data.monthlyRides ?? 0;
    document.getElementById('studentStatRoute').innerText = data.busNumber || '#04';
    document.getElementById('studentPassCode').innerText = data.passCode || '-';
    document.getElementById('studentPassStatus').innerText = data.passStatus || 'ACTIVE';
    document.getElementById('studentPassValid').innerText = data.passValidUntil || '-';

    const qrUrl = getQrImageUrl(data.qrToken, 160);
    document.getElementById('studentProfileQrImg').src = qrUrl;
    document.getElementById('profileFullQrImg').src = qrUrl;
    document.getElementById('profileFullQrName').innerText = data.fullName;
    document.getElementById('profileFullQrSub').innerText = `PRN: ${data.code} • ${data.passCode}`;

    const notifBadge = document.getElementById('studentNotifBadge');
    if (data.notificationsEnabled) {
      notifBadge.innerText = 'ENABLED';
      notifBadge.style.color = 'var(--accent-green)';
      notifBadge.style.background = 'rgba(16,185,129,0.2)';
    } else {
      notifBadge.innerText = 'PAUSED';
      notifBadge.style.color = 'var(--accent-amber)';
      notifBadge.style.background = 'rgba(245,158,11,0.2)';
    }
  } else if (role === 'DRIVER') {
    document.getElementById('driverProfileAvatar').innerText = initial;
    document.getElementById('driverProfileName').innerHTML = `${escapeHtml(data.fullName)} <i class="fa-solid fa-circle-check" style="color: var(--accent-amber); font-size: 16px;"></i>`;
    document.getElementById('driverProfileSub').innerText = `MH-12 Driver Badge: ${data.code} • ${data.routeName}`;
    document.getElementById('driverProfileVehicle').innerText = `Assigned Bus: ${data.vehicleRegistration || '-'} (${data.busNumber || '-'})`;
    document.getElementById('driverDutyShift').innerText = data.dutyShift || '07:30 AM – 06:15 PM';
    document.getElementById('driverProfileEmail').innerText = data.email;
    document.getElementById('driverProfilePhone').innerText = data.phone || '-';
    document.getElementById('driverProfileRoute').innerText = data.routeName || '-';
    document.getElementById('driverProfileStop').innerText = data.stopName || '-';
    document.getElementById('driverStatOnTime').innerText = `${data.onTimeRate ?? 100}%`;
    document.getElementById('driverStatTrips').innerText = data.totalTrips ?? 0;
    document.getElementById('driverStatHealth').innerText = data.vehicleHealth || 'GOOD';
  } else {
    document.getElementById('adminProfileAvatar').innerText = initial;
    document.getElementById('adminProfileName').innerHTML = `${escapeHtml(data.fullName)} <i class="fa-solid fa-circle-check" style="color: var(--accent-green); font-size: 16px;"></i>`;
    document.getElementById('adminProfileSub').innerText = `Staff Code: ${data.code} • ${data.department}`;
    document.getElementById('adminClearanceBadge').innerText = `SECURITY CLEARANCE ${data.clearanceLevel || 'LEVEL 4'}`;
    document.getElementById('adminProfileEmail').innerText = data.email;
    document.getElementById('adminProfilePhone').innerText = data.phone || '-';
    document.getElementById('adminProfileRoute').innerText = data.routeName || '-';
    document.getElementById('adminProfileStop').innerText = data.stopName || '-';
    document.getElementById('adminStatStudents').innerText = data.totalStudents ?? 0;
    document.getElementById('adminStatBuses').innerText = data.totalBuses ?? 0;
    document.getElementById('adminStatRoutes').innerText = data.totalRoutes ?? 0;
  }
}

function navigateBackFromProfile() {
  const role = profileData?.role || getCurrentUser()?.role || 'STUDENT';
  redirectToDashboard(role);
}

function openEditProfileModal() {
  if (!profileData) return;
  const role = profileData.role;

  if (role === 'DRIVER') {
    document.getElementById('editCodeLabel').innerText = 'DRIVER BADGE ID (MH-12)';
    document.getElementById('editDeptLabel').innerText = 'COMMERCIAL LICENSE NO.';
    document.getElementById('editRouteLabel').innerText = 'ASSIGNED FLEET BUS ROUTE';
    document.getElementById('editStopLabel').innerText = 'DUTY DEPOT / PARKING BASE';
  } else if (role === 'ADMIN') {
    document.getElementById('editCodeLabel').innerText = 'ADMIN STAFF CODE';
    document.getElementById('editDeptLabel').innerText = 'TRANSPORT DIRECTORATE / DEPT';
    document.getElementById('editRouteLabel').innerText = 'GOVERNED FLEET SCOPE';
    document.getElementById('editStopLabel').innerText = 'CAMPUS ADMIN HQ OFFICE';
  } else {
    document.getElementById('editCodeLabel').innerText = 'PRN / ROLL NUMBER';
    document.getElementById('editDeptLabel').innerText = 'DEPARTMENT & YEAR';
    document.getElementById('editRouteLabel').innerText = 'ASSIGNED CAMPUS BUS ROUTE';
    document.getElementById('editStopLabel').innerText = 'BOARDING STOP / CAMPUS GATE';
  }

  document.getElementById('editProfileName').value = profileData.fullName || '';
  document.getElementById('editProfilePhone').value = profileData.phone || '';
  document.getElementById('editProfileCode').value = profileData.code || '';
  document.getElementById('editProfileDept').value = profileData.department || '';
  document.getElementById('editProfileRoute').value = profileData.routeName || '';
  document.getElementById('editProfileStop').value = profileData.stopName || '';
  openModal('editProfileModal');
}

async function saveProfileEdits(event) {
  event.preventDefault();
  const btn = document.getElementById('saveProfileBtn');
  setButtonLoading(btn, true, 'Saving...');

  const payload = {
    fullName: document.getElementById('editProfileName').value.trim(),
    phone: document.getElementById('editProfilePhone').value.trim(),
    code: document.getElementById('editProfileCode').value.trim(),
    department: document.getElementById('editProfileDept').value.trim(),
    routeName: document.getElementById('editProfileRoute').value.trim(),
    stopName: document.getElementById('editProfileStop').value.trim()
  };

  try {
    profileData = await apiFetch('/api/profile', {
      method: 'PUT',
      body: JSON.stringify(payload)
    });
    renderProfile(profileData);
    closeModal('editProfileModal');
    showToast('Profile updated & saved to MySQL database!', 'success');
  } catch (err) {
    showToast(err.message || 'Failed to update profile.', 'error');
  } finally {
    setButtonLoading(btn, false);
  }
}

async function toggleStudentNotifications() {
  if (!profileData || profileData.role !== 'STUDENT') return;
  try {
    profileData = await apiFetch('/api/profile', {
      method: 'PUT',
      body: JSON.stringify({
        fullName: profileData.fullName,
        notificationsEnabled: !profileData.notificationsEnabled
      })
    });
    renderProfile(profileData);
    showToast(`Bus Alert Notifications ${profileData.notificationsEnabled ? 'ENABLED' : 'PAUSED'}.`, 'info');
  } catch (err) {
    showToast(err.message || 'Failed to update notification setting.', 'error');
  }
}

async function exportCsvFromProfile() {
  try {
    await downloadProtectedFile('/api/admin/reports/roster/csv', 'campus-ride-roster.csv');
    showToast('System roster CSV downloaded!', 'success');
  } catch (err) {
    showToast(err.message || 'Export failed.', 'error');
  }
}

/* ==========================================================================
   CAMPUS RIDE - Authentication, Registration & Splash Logic
   ========================================================================== */

const authUiState = {
  currentLoginRole: 'STUDENT',
  activeRegRole: 'STUDENT',
  publicAuthConfig: null
};

let currentLoginRole = 'STUDENT';
let activeRegRole = 'STUDENT';
let publicAuthConfig = null;

function resetAuthTemporaryUi() {
  authUiState.currentLoginRole = 'STUDENT';
  authUiState.activeRegRole = 'STUDENT';
  currentLoginRole = 'STUDENT';
  activeRegRole = 'STUDENT';

  const loginForm = document.getElementById('loginForm');
  if (loginForm) loginForm.reset();
  const regForm = document.getElementById('registerForm');
  if (regForm) regForm.reset();
  const forgotForm = document.querySelector('#forgotPasswordModal form');
  if (forgotForm) forgotForm.reset();

  showFormAlert('loginAlert', '');
  showFormAlert('registerAlert', '');
  showFormAlert('forgotAlert', '');
  closeModal('forgotPasswordModal');
  selectRoleTab('STUDENT');
}

window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    resetAuthTemporaryUi();
  }
});

document.addEventListener('DOMContentLoaded', async () => {
  const existingUser = getCurrentUser();
  const existingToken = getAuthToken();

  if (existingUser && existingToken) {
    setTimeout(() => {
      redirectToDashboard(existingUser.role);
    }, 650);
    return;
  }

  resetAuthTemporaryUi();

  const params = new URLSearchParams(window.location.search);
  if (params.get('loggedOut') === '1') {
    if (window.history && window.history.replaceState) {
      window.history.replaceState({}, document.title, window.location.pathname);
    }
    showToast('Signed out cleanly. Please sign in again.', 'info');
  }

  setTimeout(() => {
    showAuthScreen('roleScreen');
  }, 1800);

  publicAuthConfig = await loadPublicConfig();
  authUiState.publicAuthConfig = publicAuthConfig;
  const googleBtn = document.getElementById('googleSignInBtn');
  if (googleBtn && publicAuthConfig.googleSignInEnabled) {
    googleBtn.style.display = 'flex';
  }
});

function showAuthScreen(screenId, event) {
  if (event) event.preventDefault();
  document.querySelectorAll('.view-screen').forEach((s) => s.classList.remove('active'));
  const target = document.getElementById(screenId);
  if (target) target.classList.add('active');
}

function selectRoleTab(role) {
  currentLoginRole = role;
  ['STUDENT', 'DRIVER', 'ADMIN'].forEach((r) => {
    const tab = document.getElementById('tab' + r);
    if (!tab) return;
    if (r === role) {
      tab.style.background = 'var(--primary-blue)';
      tab.style.color = 'white';
    } else {
      tab.style.background = 'transparent';
      tab.style.color = 'rgba(255,255,255,0.6)';
    }
  });

  const emailInput = document.getElementById('loginEmail');
  const pwdInput = document.getElementById('loginPassword');
  if (emailInput) emailInput.value = '';
  if (pwdInput) pwdInput.value = '';
  showFormAlert('loginAlert', '');

  const badge = document.getElementById('loginRoleBadge');
  const title = document.getElementById('loginRoleTitle');
  const sub = document.getElementById('loginRoleSub');

  if (role === 'STUDENT') {
    badge.innerHTML = '<i class="fa-solid fa-user-graduate"></i> STUDENT PORTAL';
    badge.style.borderColor = 'var(--sky-blue)';
    badge.style.color = 'var(--sky-blue)';
    title.innerText = 'Student Login';
    sub.innerText = 'Enter your institutional email & password.';
    emailInput.placeholder = 'Student Email or PRN (e.g., shravani@campus.edu)';
    pwdInput.placeholder = 'Password';
  } else if (role === 'DRIVER') {
    badge.innerHTML = '<i class="fa-solid fa-id-card"></i> DRIVER CONSOLE';
    badge.style.borderColor = 'var(--accent-amber)';
    badge.style.color = 'var(--accent-amber)';
    title.innerText = 'Driver Console Login';
    sub.innerText = 'Staff only. Enter Driver Badge ID / Email & Password.';
    emailInput.placeholder = 'Driver ID / Email (e.g., driver@campus.edu)';
    pwdInput.placeholder = 'Security Password';
  } else {
    badge.innerHTML = '<i class="fa-solid fa-shield-halved"></i> ADMIN COMMAND CENTER';
    badge.style.borderColor = 'var(--accent-green)';
    badge.style.color = 'var(--accent-green)';
    title.innerText = 'Admin Command Center';
    sub.innerText = 'Campus Transport Administrator Authorization.';
    emailInput.placeholder = 'Admin Staff Code / Email';
    pwdInput.placeholder = 'Admin Key Password';
  }
}

function togglePasswordVisibility(inputId, iconEl) {
  const input = document.getElementById(inputId);
  if (!input) return;
  if (input.type === 'password') {
    input.type = 'text';
    iconEl.classList.remove('fa-eye');
    iconEl.classList.add('fa-eye-slash');
  } else {
    input.type = 'password';
    iconEl.classList.add('fa-eye');
    iconEl.classList.remove('fa-eye-slash');
  }
}

function fillDemoCredentials(role) {
  selectRoleTab(role);
  const emailInput = document.getElementById('loginEmail');
  const pwdInput = document.getElementById('loginPassword');
  if (role === 'STUDENT') {
    emailInput.value = 'shravani@campus.edu';
    pwdInput.value = 'Student@123';
  } else if (role === 'DRIVER') {
    emailInput.value = 'driver@campus.edu';
    pwdInput.value = 'Driver@123';
  } else {
    emailInput.value = 'admin@campus.edu';
    pwdInput.value = 'Admin@123';
  }
  showToast(`Filled ${role} sample demo credentials.`, 'info', 2500);
}

async function attemptUnifiedLogin(event) {
  event.preventDefault();
  showFormAlert('loginAlert', '');
  const identifier = document.getElementById('loginEmail').value.trim();
  const password = document.getElementById('loginPassword').value;
  const rememberMe = document.getElementById('rememberMeCheck').checked;
  const btn = document.getElementById('loginSubmitBtn');

  if (!identifier || !password) {
    showFormAlert('loginAlert', 'Please enter both your registered email/ID and password.');
    return;
  }

  setButtonLoading(btn, true, 'Signing In...');
  try {
    const authRes = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ identifier, password, role: currentLoginRole })
    });
    saveAuthSession(authRes, rememberMe);
    showToast(`Welcome back, ${authRes.fullName}!`, 'success');
    redirectToDashboard(authRes.role);
  } catch (err) {
    showFormAlert('loginAlert', err.message || 'Sign in failed.');
  } finally {
    setButtonLoading(btn, false);
  }
}

function handleGoogleSignIn() {
  if (!publicAuthConfig || !publicAuthConfig.googleSignInEnabled) {
    showToast('Google Sign-In is disabled because Google OAuth Client ID is not configured.', 'warning');
    return;
  }
  showToast('Google OAuth Client ID detected. Redirecting to Google authentication...', 'info');
}

function openRegister(role, event) {
  if (event) event.preventDefault();
  switchRegRole(role || 'STUDENT');
  showAuthScreen('registerScreen');
}

function switchRegRole(role) {
  activeRegRole = role;
  const pretty = role.charAt(0) + role.slice(1).toLowerCase();
  document.getElementById('regRoleTitle').innerText = `Create ${pretty} Account`;
  showFormAlert('registerAlert', '');

  ['STUDENT', 'DRIVER', 'ADMIN'].forEach((r) => {
    const tab = document.getElementById('regTab' + r);
    const fields = document.getElementById('regFields' + r);
    if (r === role) {
      const color = r === 'DRIVER' ? 'var(--accent-amber)' : r === 'ADMIN' ? 'var(--accent-green)' : 'var(--primary-blue)';
      tab.style.background = color;
      tab.style.color = 'white';
      fields.style.display = 'block';
    } else {
      tab.style.background = 'transparent';
      tab.style.color = 'rgba(255,255,255,0.6)';
      fields.style.display = 'none';
    }
  });

  const banner = document.getElementById('regRoleBanner');
  const bannerText = document.getElementById('regRoleBannerText');
  const emailLabel = document.getElementById('regEmailLabel');
  const emailInput = document.getElementById('regEmail');

  if (role === 'STUDENT') {
    emailLabel.innerHTML = 'STUDENT COLLEGE EMAIL <span style="color: #ef4444;">*</span>';
    emailInput.placeholder = 'shravani@campus.edu';
    banner.style.borderColor = 'var(--sky-blue)';
    banner.style.color = 'var(--sky-blue)';
    bannerText.innerText = 'Registering as Student. Requires institutional college email.';
  } else if (role === 'DRIVER') {
    emailLabel.innerHTML = 'DRIVER STAFF EMAIL / ID <span style="color: #ef4444;">*</span>';
    emailInput.placeholder = 'driver.name@campus.edu';
    banner.style.borderColor = 'var(--accent-amber)';
    banner.style.color = 'var(--accent-amber)';
    bannerText.innerText = 'Registering as Driver. Requires MH-12 Badge ID & verified license.';
  } else {
    emailLabel.innerHTML = 'ADMIN USERNAME / EMAIL <span style="color: #ef4444;">*</span>';
    emailInput.placeholder = 'admin@campus.edu';
    banner.style.borderColor = 'var(--accent-green)';
    banner.style.color = 'var(--accent-green)';
    bannerText.innerText = 'Registering as Admin. Requires campus transport administrator key.';
  }
}

async function submitRegistration(event) {
  event.preventDefault();
  showFormAlert('registerAlert', '');

  const fullName = document.getElementById('regName').value.trim();
  const email = document.getElementById('regEmail').value.trim().toLowerCase();
  const phone = document.getElementById('regPhone').value.trim();
  const password = document.getElementById('regPassword').value;
  const confirmPassword = document.getElementById('regConfirmPassword').value;

  if (!fullName || !email || !password) {
    showFormAlert('registerAlert', 'Please complete Full Name, Email, and Password.');
    return;
  }
  if (password.length < 6) {
    showFormAlert('registerAlert', 'Password must be at least 6 characters long.');
    return;
  }
  if (password !== confirmPassword) {
    showFormAlert('registerAlert', 'Passwords do not match. Please confirm carefully.');
    return;
  }

  const payload = { fullName, email, phone, password, role: activeRegRole };

  if (activeRegRole === 'STUDENT') {
    payload.prnNumber = document.getElementById('regPRN').value.trim();
    payload.departmentYear = document.getElementById('regDept').value.trim();
    payload.defaultStop = document.getElementById('regStop').value;
    if (!payload.prnNumber || !payload.departmentYear) {
      showFormAlert('registerAlert', 'PRN / Roll Number and Department & Year are required.');
      return;
    }
  } else if (activeRegRole === 'DRIVER') {
    payload.badgeId = document.getElementById('regBadge').value.trim();
    payload.licenseNumber = document.getElementById('regLicense').value.trim();
    payload.assignedRoute = document.getElementById('regRoute').value;
    if (!payload.badgeId || !payload.licenseNumber) {
      showFormAlert('registerAlert', 'Driver Badge ID and Driving License Number are required.');
      return;
    }
  } else {
    payload.staffCode = document.getElementById('regStaffCode').value.trim();
    payload.adminSecurityKey = document.getElementById('regAdminKey').value.trim();
    if (!payload.staffCode || !payload.adminSecurityKey) {
      showFormAlert('registerAlert', 'Admin Staff Code and Authorization Security Key are required.');
      return;
    }
  }

  const btn = document.getElementById('regSubmitBtn');
  setButtonLoading(btn, true, 'Creating Account...');
  try {
    const authRes = await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    saveAuthSession(authRes, false);
    showToast(authRes.message || 'Account created successfully!', 'success');
    redirectToDashboard(authRes.role);
  } catch (err) {
    showFormAlert('registerAlert', err.message || 'Registration failed.');
  } finally {
    setButtonLoading(btn, false);
  }
}

function openForgotModal(event) {
  if (event) event.preventDefault();
  document.getElementById('forgotRole').value = currentLoginRole;
  showFormAlert('forgotAlert', '');
  openModal('forgotPasswordModal');
}

async function submitForgotPassword(event) {
  event.preventDefault();
  showFormAlert('forgotAlert', '');
  const btn = document.getElementById('forgotSubmitBtn');
  const payload = {
    role: document.getElementById('forgotRole').value,
    email: document.getElementById('forgotEmail').value.trim(),
    verificationCode: document.getElementById('forgotCode').value.trim(),
    newPassword: document.getElementById('forgotNewPwd').value
  };

  setButtonLoading(btn, true, 'Updating...');
  try {
    const res = await apiFetch('/api/auth/forgot-password', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    showFormAlert('forgotAlert', res.message || 'Password updated!', false);
    setTimeout(() => closeModal('forgotPasswordModal'), 1200);
  } catch (err) {
    showFormAlert('forgotAlert', err.message || 'Password reset failed.');
  } finally {
    setButtonLoading(btn, false);
  }
}

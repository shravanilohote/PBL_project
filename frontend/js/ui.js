/* ==========================================================================
   CAMPUS RIDE - UI Feedback, Modals, and Loading Helpers
   ========================================================================== */

function ensureToastContainer() {
  let container = document.getElementById('toastContainer');
  if (!container) {
    const phone = document.querySelector('.phone-container') || document.body;
    container = document.createElement('div');
    container.id = 'toastContainer';
    container.className = 'toast-container';
    phone.appendChild(container);
  }
  return container;
}

function showToast(message, type = 'info', duration = 3800) {
  const container = ensureToastContainer();
  const item = document.createElement('div');
  item.className = `toast-item ${type}`;

  const iconMap = {
    success: 'fa-circle-check',
    error: 'fa-circle-exclamation',
    warning: 'fa-triangle-exclamation',
    info: 'fa-bell'
  };
  const iconColor = {
    success: '#10b981',
    error: '#ef4444',
    warning: '#f59e0b',
    info: '#38bdf8'
  };

  item.innerHTML = `
    <div style="display:flex;align-items:center;gap:8px;">
      <i class="fa-solid ${iconMap[type] || iconMap.info}" style="color:${iconColor[type] || iconColor.info};"></i>
      <span>${escapeHtml(message)}</span>
    </div>
    <button onclick="this.parentElement.remove()" style="background:none;border:none;color:#94a3b8;cursor:pointer;font-size:14px;">&times;</button>
  `;
  container.appendChild(item);

  setTimeout(() => {
    if (item.parentElement) item.remove();
  }, duration);
}

function openModal(modalId) {
  const el = document.getElementById(modalId);
  if (el) el.classList.add('active');
}

function closeModal(modalId) {
  const el = document.getElementById(modalId);
  if (el) el.classList.remove('active');
}

function showFormAlert(elId, message, isError = true) {
  const el = document.getElementById(elId);
  if (!el) return;
  if (!message) {
    el.className = 'form-alert';
    el.textContent = '';
    return;
  }
  el.className = `form-alert ${isError ? 'error' : 'success'}`;
  el.textContent = message;
}

function setButtonLoading(btn, isLoading, loadingText = 'Please wait...') {
  if (!btn) return;
  if (isLoading) {
    btn.dataset.origHtml = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = `<i class="fa-solid fa-spinner fa-spin"></i> ${escapeHtml(loadingText)}`;
  } else {
    btn.disabled = false;
    if (btn.dataset.origHtml) {
      btn.innerHTML = btn.dataset.origHtml;
    }
  }
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function getDynamicGreeting() {
  const hr = new Date().getHours();
  if (hr < 12) return 'Good Morning,';
  if (hr < 17) return 'Good Afternoon,';
  return 'Good Evening,';
}

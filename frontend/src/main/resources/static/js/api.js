const API_BASE = '/api';

const Api = {
  getToken: () => localStorage.getItem('ec_token'),
  getUser: () => { try { return JSON.parse(localStorage.getItem('ec_user')); } catch { return null; } },
  setAuth: (data) => { localStorage.setItem('ec_token', data.token); localStorage.setItem('ec_user', JSON.stringify(data)); },
  clearAuth: () => { localStorage.removeItem('ec_token'); localStorage.removeItem('ec_user'); },
  isLoggedIn: () => !!localStorage.getItem('ec_token'),

  headers: () => {
    const h = { 'Content-Type': 'application/json' };
    const t = localStorage.getItem('ec_token');
    if (t) h['Authorization'] = 'Bearer ' + t;
    return h;
  },

  async request(method, url, body = null) {
    const opts = { method, headers: Api.headers() };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(API_BASE + url, opts);
    if (res.status === 401) { Api.clearAuth(); window.location.href = '/pages/public/login.html'; return; }
    if (!res.ok) {
      let msg = 'Request failed';
      try { const e = await res.json(); msg = e.message || (e.errors ? Object.values(e.errors).join(', ') : msg); } catch {}
      throw new Error(msg);
    }
    if (res.status === 204) return null;
    return res.json();
  },

  get:    (url)       => Api.request('GET', url),
  post:   (url, body) => Api.request('POST', url, body),
  put:    (url, body) => Api.request('PUT', url, body),
  patch:  (url, body) => Api.request('PATCH', url, body),
  delete: (url)       => Api.request('DELETE', url),

  async uploadFile(url, file) {
    const fd = new FormData(); fd.append('file', file);
    const res = await fetch(API_BASE + url, { method: 'POST', headers: { 'Authorization': 'Bearer ' + Api.getToken() }, body: fd });
    if (!res.ok) { const e = await res.json(); throw new Error(e.message || 'Upload failed'); }
    return res.json();
  }
};

function showToast(msg, type = 'success') {
  const c = document.getElementById('toastContainer') || (() => {
    const d = document.createElement('div'); d.id = 'toastContainer';
    d.className = 'toast-container'; document.body.appendChild(d); return d;
  })();
  const t = document.createElement('div');
  t.className = 'toast show align-items-center text-white bg-' + (type === 'success' ? 'success' : 'danger') + ' border-0 mb-2';
  t.role = 'alert';
  t.innerHTML = '<div class="d-flex"><div class="toast-body fw-semibold">' + msg + '</div><button type="button" class="btn-close btn-close-white me-2 m-auto" onclick="this.closest(\'.toast\').remove()"></button></div>';
  c.appendChild(t); setTimeout(() => t.remove(), 4000);
}

function requireAuth(role) {
  if (!Api.isLoggedIn()) { window.location.href = '/pages/public/login.html'; return false; }
  const user = Api.getUser();
  if (role && user.role !== role) { window.location.href = '/index.html'; return false; }
  return true;
}

function updateNavbar() {
  const user = Api.getUser();
  const nav = document.getElementById('navAuthArea');
  if (!nav) return;
  if (user) {
    const dash = user.role === 'ADMIN' ? '/pages/admin/admin-dashboard.html' : user.role === 'EMPLOYER' ? '/pages/employer/employer-dashboard.html' : '/pages/jobseeker/jobseeker-dashboard.html';
    nav.innerHTML = '<a href="' + dash + '" class="btn btn-outline-light btn-sm me-2"><i class="bi bi-grid me-1"></i>Dashboard</a><button class="btn btn-light btn-sm text-primary fw-bold" onclick="logout()">Logout</button>';
  } else {
    nav.innerHTML = '<a href="/pages/public/login.html" class="btn btn-outline-light btn-sm me-2">Login</a><a href="/pages/public/register.html" class="btn btn-light btn-sm text-primary fw-bold">Register</a>';
  }
}

function logout() { Api.clearAuth(); window.location.href = '/index.html'; }

function formatDate(d) { if (!d) return 'N/A'; return new Date(d).toLocaleDateString('en-ET', { year: 'numeric', month: 'short', day: 'numeric' }); }
function statusBadge(s) {
  const m = { 'PENDING': 'badge-pending', 'ACCEPTED': 'badge-accepted', 'REJECTED': 'badge-rejected', 'OPEN': 'badge-status-open', 'CLOSED': 'badge-status-closed' };
  return '<span class="' + (m[s] || 'badge bg-secondary') + '">' + s + '</span>';
}
function getQueryParam(key) { return new URLSearchParams(window.location.search).get(key); }
/* ==========================================================================
   API Client - Handles Session Cookies, CSRF Tokens, and Structured Errors
   ========================================================================== */

const API = (() => {
  const BASE = '/api';

  function getCookie(name) {
    const match = document.cookie.match(new RegExp('(?:^|; )' + name.replace(/[-[\]{}()*+?.,\\^$|#\s]/g, '\\$&') + '=([^;]*)'));
    return match ? decodeURIComponent(match[1]) : null;
  }

  async function ensureCsrfToken() {
    let token = getCookie('XSRF-TOKEN');
    if (!token) {
      await fetch(`${BASE}/auth/csrf`, { credentials: 'include' });
      token = getCookie('XSRF-TOKEN');
    }
    return token;
  }

  async function request(path, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const headers = new Headers(options.headers || {});
    const isFormData = options.body instanceof FormData;

    if (!isFormData && options.body && !headers.has('Content-Type')) {
      headers.set('Content-Type', 'application/json');
    }

    if (method !== 'GET' && method !== 'HEAD') {
      const token = await ensureCsrfToken();
      if (token) {
        headers.set('X-XSRF-TOKEN', token);
      }
    }

    const res = await fetch(`${BASE}${path}`, {
      ...options,
      method,
      headers,
      credentials: 'include',
      body: isFormData ? options.body : (options.body ? JSON.stringify(options.body) : undefined)
    });

    if (res.status === 204) {
      return null;
    }

    let payload = null;
    const ct = res.headers.get('content-type') || '';
    if (ct.includes('application/json')) {
      payload = await res.json();
    } else {
      const text = await res.text();
      payload = text ? { message: text } : null;
    }

    if (!res.ok) {
      const err = new Error(payload?.message || `Request failed (${res.status})`);
      err.status = res.status;
      err.fieldErrors = payload?.fieldErrors || null;
      if (res.status === 401 && !path.startsWith('/auth/')) {
        location.replace('login.html?next=' + encodeURIComponent(location.pathname + location.search));
      }
      throw err;
    }
    return payload;
  }

  return {
    get: (path) => request(path, { method: 'GET' }),
    post: (path, body) => request(path, { method: 'POST', body }),
    put: (path, body) => request(path, { method: 'PUT', body }),
    patch: (path, body) => request(path, { method: 'PATCH', body }),
    del: (path) => request(path, { method: 'DELETE' }),
    upload: (path, formData) => request(path, { method: 'POST', body: formData })
  };
})();

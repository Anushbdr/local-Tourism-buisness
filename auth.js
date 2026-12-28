/* ==========================================================================
   Auth & Shared Header/Footer Rendering
   ========================================================================== */

const Auth = (() => {
  let cachedUser = null;
  let loaded = false;

  async function getCurrentUser(force = false) {
    if (loaded && !force) return cachedUser;
    try {
      const data = await API.get('/auth/me');
      cachedUser = data && data.authenticated ? data.user : null;
    } catch {
      cachedUser = null;
    }
    loaded = true;
    return cachedUser;
  }

  function dashboardPath(role) {
    if (role === 'ADMIN') return 'admin-dashboard.html';
    if (role === 'BUSINESS_OWNER') return 'owner-dashboard.html';
    return 'tourist-dashboard.html';
  }

  async function logout() {
    try {
      await API.post('/auth/logout');
    } catch {
      UI.toast('Could not sign out. Please try again.', 'error');
      return;
    }
    cachedUser = null;
    loaded = true;
    UI.toast('You have been logged out.', 'success');
    setTimeout(() => { window.location.href = 'index.html'; }, 300);
  }

  async function requireAuth(allowedRoles = null) {
    const user = await getCurrentUser(true);
    if (!user) {
      window.location.href = `login.html?next=${encodeURIComponent(window.location.pathname + window.location.search)}`;
      return null;
    }
    if (allowedRoles && !allowedRoles.includes(user.role)) {
      UI.toast('You do not have access to this page.', 'error');
      window.location.href = dashboardPath(user.role);
      return null;
    }
    return user;
  }

  async function initChrome(activeNav = '') {
    const header = document.getElementById('site-header');
    const footer = document.getElementById('site-footer');
    const user = await getCurrentUser();

    const brand = `<a class="brand" href="index.html"><img src="assets/trails.svg" alt="" width="47" height="42"><span>Karnataka <em>Trails</em></span></a>`;
    const dashboard = user ? dashboardPath(user.role) : 'login.html';
    if (header) {
      const items = [
        ['home','index.html','Home'],
        ['destinations','destinations.html','Destinations'],
        ['businesses','businesses.html','Experiences'],
        user ? ['dashboard',dashboard,'Dashboard'] : ['how','index.html#how-it-works','How it works']
      ];
      header.className = 'site-header';
      header.innerHTML = `<div class="container nav-inner">
        ${brand}
        <nav class="nav-links" id="nav-links" aria-label="Main">
          ${items.map(([key,url,text]) => `<a href="${url}" class="nav-link ${activeNav===key?'active':''}" ${activeNav===key?'aria-current="page"':''}>${text}</a>`).join('')}
          ${user ? '<a class="nav-link mobile-only" href="profile.html">My profile</a>' : '<a class="nav-link mobile-only" href="login.html">Log in</a>'}
        </nav>
        <div class="nav-actions">
          ${user ? `<a href="profile.html" class="user-pill" aria-label="Manage your profile">
            <span class="user-avatar">${UI.escapeHtml(user.fullName[0].toUpperCase())}</span>
            <span>${UI.escapeHtml(user.fullName.split(' ')[0])}</span></a>
            <button class="btn btn-outline btn-sm" id="nav-logout-btn">Log out</button>` :
            `<a href="login.html" class="btn btn-ghost">Log in</a>
             <a href="register.html" class="btn btn-primary">Sign up ${UI.icon('up')}</a>`}
          <button class="nav-toggle" aria-controls="nav-links" aria-expanded="false" aria-label="Navigation menu">${UI.icon('menu')}</button>
        </div>
      </div>`;
      const toggle = header.querySelector('.nav-toggle');
      const links = header.querySelector('nav');
      function setMenu(open) {
        links.classList.toggle('open',open);
        toggle.setAttribute('aria-expanded',String(open));
      }
      toggle.onclick = () => setMenu(!links.classList.contains('open'));
      document.addEventListener('click',e => { if (!toggle.contains(e.target)) setMenu(false); });
      document.addEventListener('keydown',e => {
        if (e.key === 'Escape' && links.classList.contains('open')) {
          setMenu(false);
          toggle.focus();
        }
      });
      document.getElementById('nav-logout-btn')?.addEventListener('click',logout);
    }

    if (footer) {
      footer.className = 'site-footer';
      footer.innerHTML = `<div class="container">
        <div class="footer-grid">
          <div>${brand}<p>Find places to stay, people to guide you and new ways to see Karnataka.</p></div>
          <div><h4>Explore</h4><a href="destinations.html">Destinations</a><a href="businesses.html">Local experiences</a><a href="index.html#how-it-works">How it works</a></div>
          <div><h4>Account</h4>
            <a href="${dashboard}">${user?'Dashboard':'Log in'}</a>
            ${user ? '<a href="profile.html">Profile</a>' : '<a href="register.html">Sign up</a><a href="register.html?role=BUSINESS_OWNER">List your business</a>'}
            ${user?.role==='TOURIST'?'<a href="bookings.html">My bookings</a><a href="favorites.html">Favorites</a>':''}
          </div>
        </div>
        <div class="footer-bottom"><span>© ${new Date().getFullYear()} Karnataka Trails</span><span>Karnataka, India</span></div>
      </div>`;
    }

    return user;
  }

  return { getCurrentUser, dashboardPath, logout, requireAuth, initChrome };
})();

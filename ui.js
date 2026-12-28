/* ==========================================================================
   UI Helpers - Icons, Formatters, Toasts, Escaping, Shared Components
   ========================================================================== */

const UI = (() => {
  const stroke = path => '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="' + path + '"/></svg>';
  const ICONS = {
    right: stroke('M4 12h16m-7-7 7 7-7 7'),
    left: stroke('M20 12H4m7-7-7 7 7 7'),
    up: stroke('M5 19 19 5M6 5h13v13'),
    down: stroke('M6 9l6 6 6-6'),
    calendar: stroke('M5 5h14q2 0 2 2v12q0 2-2 2H5q-2 0-2-2V7q0-2 2-2M3 10h18M8 3v4m8-4v4'),
    search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="10.8" cy="10.8" r="7.6"/><path d="m16.6 16.6 4.6 4.6"/></svg>',
    compass: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/></svg>',
    building: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="2" width="16" height="20" rx="2"/><path d="M9 22v-4h6v4M8 6h.01M16 6h.01M12 6h.01M12 10h.01M12 14h.01M16 10h.01M16 14h.01M8 10h.01M8 14h.01"/></svg>',
    home: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 10.5 12 3l9 7.5"/><path d="M5 10v10a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V10"/></svg>',
    utensils: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2"/><path d="M7 2v20"/><path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7"/></svg>',
    map: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="1 6 1 22 8 18 16 22 23 18 23 2 16 6 8 2 1 6"/><line x1="8" y1="2" x2="8" y2="18"/><line x1="16" y1="6" x2="16" y2="22"/></svg>',
    car: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 17h2c.6 0 1-.4 1-1v-3c0-.9-.7-1.7-1.5-1.9L18 10l-2-4H8L6 10l-2.5 1.1C2.7 11.3 2 12.1 2 13v3c0 .6.4 1 1 1h2"/><circle cx="7" cy="17" r="2"/><circle cx="17" cy="17" r="2"/></svg>',
    mountain: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m8 3 4 8 5-5 5 15H2L8 3z"/></svg>',
    star: '<svg viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>',
    heart: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"/></svg>',
    pin: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg>',
    menu: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>',
    shield: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>'
  };

  function icon(name) {
    return Object.hasOwn(ICONS, name) ? ICONS[name] : ICONS.compass;
  }

  function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function formatINR(value) {
    const num = Number(value || 0);
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0, maximumFractionDigits: 2
    }).format(num);
  }

  function formatDate(iso) {
    if (!iso) return '—';
    const d = new Date(/^\d{4}-\d{2}-\d{2}$/.test(iso) ? iso + 'T00:00:00' : iso);
    if (Number.isNaN(d.getTime())) return iso;
    return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
  }

  function statusBadge(status) {
    const map = {
      APPROVED: 'badge-success',
      CONFIRMED: 'badge-success',
      COMPLETED: 'badge-forest',
      PENDING: 'badge-warning',
      REJECTED: 'badge-danger',
      CANCELLED: 'badge-danger',
      ACTIVE: 'badge-success',
      INACTIVE: 'badge-danger'
    };
    const cls = map[status] || 'badge-info';
    return `<span class="badge ${cls}">${escapeHtml(String(status).replace(/_/g, ' '))}</span>`;
  }

  function categoryLabel(cat) {
    return String(cat || '').toLowerCase().replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
  }

  // Support existing demo databases while preserving custom URLs and host uploads.
  const demoPhotos = {
    '1600100397608':'hampi', '1582510003544':'mysuru', '1593693397690':'coorg',
    '1512343879784':'gokarna', '1506744038136':'chikmagalur', '1599661046289':'badami',
    '1432405972618':'jog', '1507525428034':'udupi', '1544551763-46a013bb70d5':'murudeshwar',
    '1596176530529':'bengaluru', '1587061949409':'estate', '1566073771259':'retreat',
    '1520250497591':'coastal', '1524492412937':'chariot', '1517248135467':'thali',
    '1544551763-77ef2d0cfc6c':'scuba', '1449965408869':'chikmagalur', '1500375592092':'udupi'
  };

  function fallbackImg() { return 'assets/hampi.jpg'; }

  function photo(value) {
    if (!value) return fallbackImg();
    try {
      const url = new URL(value, document.baseURI);
      if (!['https:', 'http:'].includes(url.protocol)) return fallbackImg();
      if (url.hostname === 'images.unsplash.com') {
        const key = Object.keys(demoPhotos).find(k => url.pathname.startsWith('/photo-' + k));
        if (key) return 'assets/' + demoPhotos[key] + '.jpg';
      }
      return url.href.replaceAll("'", '%27');
    } catch { return fallbackImg(); }
  }

  document.addEventListener('error', e => {
    if (e.target instanceof HTMLImageElement && e.target.src !== new URL(fallbackImg(), document.baseURI).href)
      e.target.src = fallbackImg();
  }, true);

  function toast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.setAttribute("role","status");
      container.id = 'toast-container';
      document.body.appendChild(container);
    }
    const el = document.createElement('div');
    el.className = `toast ${type === 'error' ? 'toast-error' : type === 'success' ? 'toast-success' : ''}`;
    el.textContent = message;
    container.appendChild(el);
    setTimeout(() => {
      el.style.opacity = '0';
      el.style.transform = 'translateY(8px)';
      setTimeout(() => el.remove(), 250);
    }, 3600);
  }

  function loadingHtml(label = 'Loading…') {
    return `<div class="state-box"><div class="spinner"></div><p class="mb-0">${escapeHtml(label)}</p></div>`;
  }

  function emptyHtml(title, message, actionHtml = '') {
    return `<div class="state-box"><h3>${escapeHtml(title)}</h3><p>${escapeHtml(message)}</p>${actionHtml}</div>`;
  }

  function starsHtml(rating) {
    const rounded = Math.round(Number(rating || 0));
    let out = '';
    for (let i = 1; i <= 5; i++) {
      out += `<span style="color:${i <= rounded ? 'var(--color-gold-500)' : 'var(--color-charcoal-300)'};fill:currentColor;display:inline-flex;width:15px;height:15px;">${ICONS.star}</span>`;
    }
    return out;
  }

  function businessCard(b) {
    const img = escapeHtml(photo(b.primaryImageUrl));
    const rating = Number(b.averageRating || 0).toFixed(1);
    return `
      <a href="business-detail.html?id=${encodeURIComponent(b.id)}" class="card">
        <div class="card-media">
          <img src="${img}" alt="${escapeHtml(b.name)}" loading="lazy">
          <span class="badge badge-gold card-media-badge">${escapeHtml(b.categoryName)}</span>
        </div>
        <div class="card-body">
          <div class="card-meta">
            <span>${escapeHtml(b.destinationName)}, ${escapeHtml(b.district)}</span>
            <span class="rating-pill">${b.reviewCount ? ICONS.star + ' ' + rating + ' (' + b.reviewCount + ')' : 'New'}</span>
          </div>
          <div class="card-title">${escapeHtml(b.name)}</div>
          <div class="card-footer">
            <div class="price-tag">
              <strong>${formatINR(b.basePrice)}</strong>
              <span>${escapeHtml(b.priceUnit)}</span>
            </div>
            <span class="text-sm font-semibold" style="color:var(--color-forest-800)">View details &rarr;</span>
          </div>
        </div>
      </a>`;
  }

  function destinationCard(d) {
    const isHome = !!document.getElementById('featured-destinations');
    const image = photo(d.imageUrl);
    const cover = isHome && image.endsWith('assets/hampi.jpg') ? 'assets/chariot.jpg' : image;
    return `<a class="destination" href="destination-detail.html?id=${encodeURIComponent(d.id)}">
      <img src="${escapeHtml(cover)}" alt="" loading="lazy">
      <span class="place-type">${escapeHtml(categoryLabel(d.category))}</span>
      <span class="place-title">${escapeHtml(d.name)}
        <small>${icon('pin')} ${escapeHtml(d.district)}</small>
      </span>
      <span class="place-arrow">${icon('up')}</span>
    </a>`;
  }

  function queryParam(key) {
    return new URLSearchParams(window.location.search).get(key);
  }

  return {
    icon, escapeHtml, formatINR, formatDate, statusBadge, categoryLabel,
    photo, fallbackImg, toast, loadingHtml, emptyHtml, starsHtml,
    businessCard, destinationCard, queryParam
  };
})();

// Keep the desktop column labels with each value in the stacked phone layout.
function labelTables(root) {
  for (const table of root.querySelectorAll('.table-wrap table')) {
    const fields = Array.from(table.querySelectorAll('th'), th => th.textContent);
    table.querySelectorAll('tbody tr').forEach(row => {
      Array.from(row.cells).forEach((cell,i) => cell.dataset.field = fields[i] || '');
    });
  }
}
if (document.querySelector('.dashboard-shell')) {
  const shell = document.querySelector('.dashboard-shell');
  labelTables(shell);
  new MutationObserver(() => labelTables(shell)).observe(shell,{childList:true,subtree:true});
}
document.addEventListener('keydown', event => {
  if (event.key === 'Escape') document.querySelector('.modal-backdrop:not(.hidden) .modal-close')?.click();
});
window.addEventListener('unhandledrejection', event => {
  if (event.reason?.status || event.reason?.message === 'Failed to fetch')
    UI.toast(event.reason.message, 'error');
});

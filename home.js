(() => {
  const find = selector => document.querySelector(selector);
  document.querySelectorAll('[data-icon]').forEach(el => el.innerHTML = UI.icon(el.dataset.icon));
  Auth.initChrome('home').then(user => {
    if (user?.role === 'BUSINESS_OWNER') {
      find('#host-action').href = 'owner-dashboard.html';
      find('#host-action').textContent = 'Manage your listings';
    } else if (user) find('.host-invite').hidden = true;
  });

  const destinations = find('#featured-destinations');
  const businesses = find('#featured-businesses');
  const categories = find('#category-grid');
  const form = find('.hero-search');
  const landscape = find('#landscape');
  let places = [];
  let slides = [];
  let index = 0;

  function showSlide(step) {
    if (!slides.length) return;
    index = (index + step + slides.length) % slides.length;
    const d = slides[index];
    landscape.src = UI.photo(d.imageUrl);
    landscape.classList.toggle('square', !landscape.src.endsWith('/hampi.jpg'));
    find('#position').textContent = String(index + 1).padStart(2, '0');
    find('#count').textContent = String(slides.length).padStart(2, '0');
    find('.track').style.setProperty('--progress', (index + 1) / slides.length * 100 + '%');
    find('#place-link').href = 'destination-detail.html?id=' + d.id;
    find('#place').textContent = d.name + ', ' + d.state;
  }
  find('#previous').onclick = () => showSlide(-1);
  find('#next').onclick = () => showSlide(1);
  destinations.innerHTML = UI.loadingHtml();
  API.get('/destinations').then(list => {
    places = list;
    list.forEach(d => find('#places').append(new Option(d.district, d.name)));
    const order = ['Coorg','Mysuru','Gokarna','Hampi','Jog Falls'];
    const rank = d => order.includes(d.name) ? order.indexOf(d.name) : order.length;
    const featured = list.filter(d => d.featured).sort((a,b) => rank(a)-rank(b));
    const picks = featured.length ? featured : list;
    destinations.innerHTML = picks.slice(0,4).map(UI.destinationCard).join('') ||
      UI.emptyHtml('No destinations yet', 'New travel guides will appear here.');
    slides = [...picks].sort((a,b) => Number(b.name==='Hampi')-Number(a.name==='Hampi')).slice(0,4);
    find('.slide-controls').hidden = slides.length < 2;
    find('#place-link').hidden = !slides.length;
    showSlide(0);
  }).catch(err => {
    destinations.innerHTML = UI.emptyHtml('Could not load destinations', err.message, '<a href="destinations.html">Try the directory →</a>');
    find('.slide-controls').hidden = true;
  });

  form.onsubmit = e => {
    e.preventDefault();
    const q = form.elements.q.value.trim();
    const category = form.elements.categoryId.value;
    const place = q && places.find(d => d.name.toLowerCase() === q.toLowerCase());
    const district = q && places.find(d => d.district.toLowerCase() === q.toLowerCase());
    if (!place && district && !category) {
      location.href = 'destinations.html?district=' + encodeURIComponent(district.district);
      return;
    }
    if (place && !category) {
      location.href = 'destination-detail.html?id=' + place.id;
      return;
    }
    const params = new URLSearchParams();
    if (place) params.set('destinationId',place.id);
    else if (q) params.set('q',q);
    if (category) params.set('categoryId',category);
    location.href = 'businesses.html?' + params;
  };

  let request = 0;
  async function listBusinesses(id = '') {
    const current = ++request;
    businesses.innerHTML = UI.loadingHtml();
    const query = id ? '&categoryId=' + encodeURIComponent(id) : '';
    find('#experiences .more').href = 'businesses.html' + (id ? '?categoryId=' + id : '');
    try {
      const page = await API.get('/businesses?size=3&sort=rating' + query);
      if (request !== current) return;
      businesses.innerHTML = page.content.map(UI.businessCard).join('') ||
        UI.emptyHtml('No verified listings yet', 'Try another category.');
    } catch (err) {
      if (request === current) businesses.innerHTML = UI.emptyHtml('Could not load experiences', err.message);
    }
  }
  listBusinesses();
  API.get('/businesses/categories').then(list => {
    list.forEach(c => form.elements.categoryId.add(new Option(c.name,c.id)));
    for (const c of [{id:'',name:'All'}, ...list]) {
      const button = document.createElement('button');
      button.innerHTML = (c.id ? UI.icon(c.iconName) : '') + UI.escapeHtml(c.name);
      button.setAttribute('aria-pressed',String(!c.id));
      categories.append(button);
      button.onclick = () => {
        for (const chip of categories.children) chip.setAttribute('aria-pressed',String(chip === button));
        listBusinesses(c.id);
      };
    }
  }).catch(() => UI.toast('Category filters are temporarily unavailable.', 'error'));
})();

(async () => {
  const form = document.querySelector('.filter-bar');
  const listings = form.id === 'biz-filter-form';
  const grid = document.querySelector(listings ? '#biz-grid' : '#dest-grid');
  const meta = document.querySelector('#results-meta');
  const pagination = document.querySelector('#pagination');
  Auth.initChrome(listings ? 'businesses' : 'destinations');
  const params = new URLSearchParams(location.search);
  const fields = listings
    ? {q:'q',destinationId:'place',district:'district',categoryId:'cat',minPrice:'min',maxPrice:'max',sort:'sort'}
    : {q:'q',category:'cat',district:'district'};
  const control = id => document.getElementById('f-' + id);
  grid.innerHTML = UI.loadingHtml();
  const [districts,places,categories] = await Promise.all([
    API.get('/destinations/districts?state=Karnataka'),
    listings ? API.get('/destinations') : [],
    listings ? API.get('/businesses/categories') : []
  ]);
  districts.forEach(d => control('district').add(new Option(d,d)));
  places.forEach(d => control('place').add(new Option(d.name,d.id)));
  categories.forEach(c => control('cat').add(new Option(c.name,c.id)));
  for (const [key,id] of Object.entries(fields)) {
    const field = control(id);
    if (params.has(key)) field.value = params.get(key);
    if (field.selectedIndex === -1) field.selectedIndex = 0;
  }
  const toggle = document.createElement('button');
  toggle.type = 'button';
  toggle.className = 'filter-toggle';
  toggle.setAttribute('aria-controls',form.id);
  form.before(toggle);
  function setExpanded(open) {
    toggle.setAttribute('aria-expanded',String(open));
    form.classList.toggle('collapsed', !open);
    const summary = [];
    for (const [key,id] of Object.entries(fields)) {
      const input = control(id);
      if (!input.value || (key === 'sort' && input.value === 'rating')) continue;
      if (input.selectedOptions) summary.push(input.selectedOptions[0].text);
      else if (key === 'q') summary.push(input.value);
      else summary.push((key === 'minPrice' ? 'From ' : 'Up to ') + UI.formatINR(input.value));
    }
    toggle.innerHTML = UI.icon('search') + '<span>' + (open ? 'Hide filters' : 'Search & filters') +
      (!open && summary.length ? '<small>' + UI.escapeHtml(summary.join(' · ')) + '</small>' : '') +
      '</span>' + UI.icon('down');
  }
  toggle.onclick = () => setExpanded(form.classList.contains('collapsed'));
  setExpanded(false);
  let latest = 0;
  async function load(page = 0) {
    const query = new URLSearchParams();
    for (const [key,id] of Object.entries(fields)) {
      const value = control(id).value.trim();
      if (value) query.set(key, value);
    }
    if (query.has('minPrice') && query.has('maxPrice') && +query.get('minPrice') > +query.get('maxPrice')) {
      UI.toast('Minimum price must be less than or equal to maximum price.', 'error');
      control('min').focus();
      return;
    }
    if (toggle.getAttribute('aria-expanded') === 'true') {
      setExpanded(false);
      if (toggle.offsetWidth) {
        toggle.focus({preventScroll:true});
        toggle.scrollIntoView({block:'start'});
      }
    }
    if (listings && page) query.set('page', page);
    history.replaceState(null,'',location.pathname + (query.size ? '?' + query : ''));
    const request = ++latest;
    grid.innerHTML = UI.loadingHtml('Searching…');
    meta.textContent = '';
    if (pagination) pagination.replaceChildren();
    if (listings) query.set('size',9);
    try {
      const res = await API.get((listings ? '/businesses?' : '/destinations?') + query);
      if (latest !== request) return;
      const list = listings ? res.content : res;
      const count = listings ? res.totalElements : list.length;
      const noun = listings ? 'verified listing' : 'destination';
      meta.textContent = `${count} ${noun}${count===1?'':'s'}${listings && res.totalPages>1 ? ' · Page '+(res.page+1)+' of '+res.totalPages:''}`;
      if (!list.length && page > 0) return load();
      grid.innerHTML = list.map(listings ? UI.businessCard : UI.destinationCard).join('') ||
        UI.emptyHtml('No matches found', 'Try another place or broaden your filters.', '<a class="btn btn-outline" href="'+location.pathname+'">Clear filters</a>');
      if (listings && res.totalPages > 1) {
        for (const [label,delta,disabled] of [['← Previous',-1,res.first],['Next →',1,res.last]]) {
          const button = document.createElement('button');
          button.className = 'btn btn-outline btn-sm';
          button.textContent = label;
          button.disabled = disabled;
          button.onclick = () => { load(page+delta); meta.scrollIntoView(); };
          pagination.append(button);
        }
      }
    } catch (err) {
      if (latest === request) grid.innerHTML = UI.emptyHtml('Search failed',err.message);
    }
  }
  form.onsubmit = e => { e.preventDefault(); load(); };
  await load(Math.max(0,parseInt(params.get('page'),10)||0));
})().catch(err => {
  document.querySelector('#biz-grid, #dest-grid').innerHTML = UI.emptyHtml('Unable to load the directory',err.message,'<a href="">Try again</a>');
});

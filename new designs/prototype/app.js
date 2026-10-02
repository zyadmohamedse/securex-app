(() => {
  'use strict';
  const pages = window.SECUREX_SCREENS || [];
  const byId = new Map(pages.map(page => [page.id, page]));
  const categoryNames = {onboarding:'البداية',main:'الأقسام الرئيسية',health:'حالة الهاتف',privacy:'الخصوصية والتطبيقات',analyze:'التحليل',awareness:'دليل الأمان',settings:'الإعدادات'};
  const title = document.getElementById('screen-title');
  const category = document.getElementById('screen-category');
  const screenImage = document.getElementById('screen-image');
  const hotspotLayer = document.getElementById('hotspot-layer');
  const routeLinks = document.getElementById('route-links');
  const screenList = document.getElementById('screen-list');
  const search = document.getElementById('screen-search');
  const toggle = document.getElementById('show-hotspots');
  const backButton = document.getElementById('back-button');
  let current = null;

  function idFromHash() { return decodeURIComponent(location.hash.slice(1)) || 'home'; }
  function go(id) { if (byId.has(id)) location.hash = id; }

  function renderIndex(query = '') {
    screenList.replaceChildren();
    for (const [key, groupTitle] of Object.entries(categoryNames)) {
      const matches = pages.filter(page => page.category === key && `${page.title} ${page.id}`.toLocaleLowerCase().includes(query.toLocaleLowerCase()));
      if (!matches.length) continue;
      const group = document.createElement('div'); group.className = 'screen-group';
      const heading = document.createElement('h3'); heading.textContent = groupTitle; group.append(heading);
      for (const page of matches) {
        const button = document.createElement('button'); button.type = 'button'; button.className = `screen-link${page.id === current?.id ? ' active' : ''}`;
        button.textContent = page.title; button.addEventListener('click', () => go(page.id)); group.append(button);
      }
      screenList.append(group);
    }
  }

  function render() {
    current = byId.get(idFromHash()) || byId.get('home');
    title.textContent = current.title;
    category.textContent = categoryNames[current.category] || current.category;
    screenImage.src = current.image;
    screenImage.alt = `تصميم شاشة ${current.title}`;
    hotspotLayer.replaceChildren(); routeLinks.replaceChildren();
    const unique = new Map();
    for (const area of current.hotspots) {
      const [x0,y0,x1,y1] = area.rect;
      const target = byId.get(area.target);
      const hotspot = document.createElement('button'); hotspot.type = 'button'; hotspot.className = 'hotspot';
      hotspot.style.left = `${x0 / 390 * 100}%`; hotspot.style.top = `${y0 / 844 * 100}%`;
      hotspot.style.width = `${(x1-x0) / 390 * 100}%`; hotspot.style.height = `${(y1-y0) / 844 * 100}%`;
      hotspot.title = area.label || target.title; hotspot.setAttribute('aria-label', `${area.label || target.title} ← ${target.title}`);
      hotspot.addEventListener('click', () => go(area.target)); hotspotLayer.append(hotspot);
      if (!['home','analyze','settings'].includes(area.target) && !unique.has(area.target)) unique.set(area.target,target);
    }
    for (const [id,page] of unique) {
      const chip = document.createElement('button'); chip.type = 'button'; chip.className = 'route-chip'; chip.textContent = page.title;
      chip.addEventListener('click', () => go(id)); routeLinks.append(chip);
    }
    if (!unique.size) {
      const chip = document.createElement('span'); chip.textContent = 'استخدم عناصر الشاشة أو الشريط السفلي.'; routeLinks.append(chip);
    }
    backButton.disabled = !current.parent;
    renderIndex(search.value);
    document.title = `${current.title} · SecureX`;
  }

  search.addEventListener('input', () => renderIndex(search.value));
  toggle.addEventListener('change', () => document.getElementById('phone').classList.toggle('show-hotspots', toggle.checked));
  backButton.addEventListener('click', () => { if (current.parent) go(current.parent); });
  window.addEventListener('hashchange', render);
  document.addEventListener('keydown', event => { if (event.key === 'Escape' && current.parent) go(current.parent); });
  render();
})();

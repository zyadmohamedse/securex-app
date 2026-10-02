function showPage() {
  const page = ['health', 'analyze', 'settings'].includes(location.hash.slice(1)) ? location.hash.slice(1) : 'health';
  document.querySelectorAll('.page').forEach(el => el.classList.toggle('active', el.dataset.page === page));
  document.querySelectorAll('.bottom-nav a').forEach(el => {
    const active = el.dataset.tab === page;
    el.classList.toggle('active', active);
    if (active) el.setAttribute('aria-current', 'page'); else el.removeAttribute('aria-current');
  });
}
addEventListener('hashchange', showPage);
showPage();

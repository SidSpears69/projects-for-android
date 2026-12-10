const filters = document.querySelectorAll('[data-filter]');
const filterItems = document.querySelectorAll('[data-category]');
for (const filter of filters) {
  filter.addEventListener('click', () => {
    const category = filter.dataset.filter;
    for (const button of filters) button.setAttribute('aria-pressed', String(button === filter));
    for (const item of filterItems) item.hidden = category !== 'all' && item.dataset.category !== category;
  });
}
const linkedRoute = document.getElementById(location.hash.slice(1));
if (linkedRoute instanceof HTMLDetailsElement) linkedRoute.open = true;

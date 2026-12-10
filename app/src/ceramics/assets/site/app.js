const filters = document.querySelectorAll('[data-filter]');
const filterItems = document.querySelectorAll('[data-category]');
for (const filter of filters) {
  filter.addEventListener('click', () => {
    const category = filter.dataset.filter;
    for (const button of filters) button.setAttribute('aria-pressed', String(button === filter));
    for (const item of filterItems) item.hidden = category !== 'all' && item.dataset.category !== category;
  });
}
const cartItems = {
  cup: { title: 'Чашка «Овёс»', price: 1490 },
  bowl: { title: 'Пиала «Туман»', price: 1690 },
  vase: { title: 'Ваза «Шалфей»', price: 2390 },
};
const orderList = document.querySelector('#order');
if (orderList) {
  const storageKey = 'ceramics-demo-cart';
  let cart = {};
  try { cart = JSON.parse(localStorage.getItem(storageKey) || '{}') || {}; }
  catch { cart = {}; }
  const empty = document.querySelector('#empty');
  const totalLine = document.querySelector('#total');
  const clear = document.querySelector('#clear');
  const money = new Intl.NumberFormat('ru-RU');

  function updateOrder() {
    orderList.replaceChildren();
    let total = 0;
    for (const [id, item] of Object.entries(cartItems)) {
      const quantity = cart[id];
      if (!Number.isSafeInteger(quantity) || quantity <= 0) continue;
      const line = document.createElement('li');
      line.textContent = item.title + ' × ' + quantity;
      orderList.append(line);
      total += quantity * item.price;
    }
    empty.hidden = total > 0;
    orderList.hidden = clear.hidden = total === 0;
    totalLine.hidden = total === 0;
    totalLine.textContent = 'Итого ' + money.format(total) + ' ₽';
    try { localStorage.setItem(storageKey, JSON.stringify(cart)); } catch {}
  }

  for (const button of document.querySelectorAll('[data-product]')) {
    button.addEventListener('click', () => {
      const id = button.dataset.product;
      cart[id] = (cart[id] || 0) + 1;
      updateOrder();
    });
  }
  clear.addEventListener('click', () => {
    cart = {};
    updateOrder();
  });
  updateOrder();
}

const booking = document.querySelector('#booking');
if (booking) {
  const confirmation = document.querySelector('#confirmation');
  booking.addEventListener('submit', (event) => {
    event.preventDefault();
    const selection = new FormData(booking);
    confirmation.textContent = 'Демозапись подтверждена. Суббота, ' + selection.get('slot') + ' · ' + selection.get('service');
    confirmation.hidden = false;
  });
  booking.addEventListener('change', () => { confirmation.hidden = true; });
}

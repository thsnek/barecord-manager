const strip = document.querySelector('.facts');
const entries = strip.querySelectorAll('.entries span');
const rotate = strip.querySelector('.rotate');
let current = 0;
let timer;

function advance() {
  entries[current].hidden = true;
  current = (current + 1) % entries.length;
  entries[current].hidden = false;
}

function setRotation(enabled) {
  clearInterval(timer);
  timer = enabled ? setInterval(advance, 10000) : null;
  rotate.textContent = enabled ? 'Pause' : 'Play';
  strip.querySelector('.entries').setAttribute('aria-live', enabled ? 'off' : 'polite');
}

strip.querySelector('.controls').hidden = false;
rotate.addEventListener('click', () => setRotation(!timer));
strip.querySelector('.next').addEventListener('click', () => {
  setRotation(false);
  advance();
});
setRotation(!matchMedia('(prefers-reduced-motion: reduce)').matches);

let currentMode = 'text';
let lastPreset = 'stagger';
let lastSvg = 'orbit';

document.querySelectorAll('.tab-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    currentMode = btn.dataset.mode;
    document.querySelectorAll('.controls').forEach(c => c.classList.add('hidden'));
    document.getElementById('controls-' + currentMode).classList.remove('hidden');
    replayActive();
  });
});

function hasAnime() {
  return typeof anime !== 'undefined';
}

function playTextPreset(preset) {
  lastPreset = preset;
  const stage = document.getElementById('stage');
  const txt = document.getElementById('text-input').value || 'KITBOX';
  const chars = [...txt].map(c => `<span class="kinetic-char">${c === ' ' ? '&nbsp;' : c}</span>`).join('');
  stage.innerHTML = `<div class="kinetic-word">${chars}</div>`;
  if (!hasAnime()) return;
  if (preset === 'stagger') {
    anime({
      targets: '.kinetic-char',
      scale: [0.2, 1],
      opacity: [0, 1],
      translateY: [24, 0],
      delay: anime.stagger(45),
      duration: 700,
      easing: 'easeOutElastic(1, .6)'
    });
  } else if (preset === 'wave') {
    anime({
      targets: '.kinetic-char',
      translateY: [-14, 14],
      direction: 'alternate',
      loop: true,
      delay: anime.stagger(60),
      duration: 600,
      easing: 'easeInOutSine'
    });
  } else {
    anime({
      targets: '.kinetic-char',
      translateY: [32, 0],
      opacity: [0, 1],
      delay: anime.stagger(35),
      duration: 450,
      easing: 'easeOutCubic'
    });
  }
}

function playSvgDraw(shape) {
  lastSvg = shape;
  const stage = document.getElementById('stage');
  const paths = {
    orbit: '<circle cx="100" cy="70" r="46" /><ellipse cx="100" cy="70" rx="80" ry="26" />',
    wave: '<path d="M15 80 Q 45 20, 75 80 T 135 80 T 195 80" />',
    hex: '<polygon points="100,15 155,45 155,105 100,135 45,105 45,45" />'
  };
  stage.innerHTML = `<svg id="draw-svg" width="210" height="150" viewBox="0 0 210 150" fill="none" stroke="#73a2fa" stroke-width="4" stroke-linecap="round">${paths[shape] || paths.orbit}</svg>`;
  if (!hasAnime()) return;
  anime({
    targets: '#draw-svg path, #draw-svg circle, #draw-svg ellipse, #draw-svg polygon',
    strokeDashoffset: [anime.setDashoffset, 0],
    easing: 'easeInOutSine',
    duration: 1400,
    delay: anime.stagger(180)
  });
}

function renderCsvChart() {
  const raw = document.getElementById('csv-input').value.trim();
  const rows = raw.split('\n').map(l => l.split(',')).filter(r => r.length >= 2 && !isNaN(parseFloat(r[1])));
  const maxVal = Math.max(...rows.map(r => parseFloat(r[1])), 1);
  const w = 280, h = 160, barW = Math.max(18, Math.floor((w - 30) / Math.max(rows.length, 1)) - 8);
  const bars = rows.map((r, i) => {
    const val = parseFloat(r[1]);
    const barH = Math.round((val / maxVal) * 110);
    const x = 16 + i * (barW + 8);
    const y = 130 - barH;
    return `<rect class="chart-bar" x="${x}" y="130" width="${barW}" height="0" rx="4" fill="#73a2fa" data-y="${y}" data-h="${barH}" />` +
           `<text x="${x + barW / 2}" y="148" font-size="11" fill="#9ca3af" text-anchor="middle">${r[0].slice(0, 5)}</text>`;
  }).join('');
  document.getElementById('stage').innerHTML = `<svg id="csv-svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">${bars}</svg>`;
  if (!hasAnime()) return;
  document.querySelectorAll('.chart-bar').forEach((el, idx) => {
    anime({
      targets: el,
      y: parseFloat(el.dataset.y),
      height: parseFloat(el.dataset.h),
      duration: 750,
      delay: idx * 80,
      easing: 'easeOutExpo'
    });
  });
}

function loadExternalCsv(csvText) {
  document.getElementById('csv-input').value = csvText;
  document.querySelector('[data-mode="chart"]').click();
}

function replayActive() {
  if (currentMode === 'text') playTextPreset(lastPreset);
  else if (currentMode === 'svg') playSvgDraw(lastSvg);
  else renderCsvChart();
}

function exportStagePng() {
  const svg = document.querySelector('#stage svg');
  const canvas = document.createElement('canvas');
  canvas.width = 900;
  canvas.height = 540;
  const ctx = canvas.getContext('2d');
  ctx.fillStyle = '#161a22';
  ctx.fillRect(0, 0, canvas.width, canvas.height);
  if (svg) {
    const xml = new XMLSerializer().serializeToString(svg);
    const img = new Image();
    img.onload = () => {
      ctx.drawImage(img, 120, 60, 660, 420);
      if (window.KitBoxBridge) window.KitBoxBridge.savePngDataUrl(canvas.toDataURL('image/png'));
    };
    img.src = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(xml)));
  } else {
    ctx.fillStyle = '#73a2fa';
    ctx.font = 'bold 52px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(document.getElementById('text-input').value || 'KITBOX', 450, 285);
    if (window.KitBoxBridge) window.KitBoxBridge.savePngDataUrl(canvas.toDataURL('image/png'));
  }
}

playTextPreset('stagger');

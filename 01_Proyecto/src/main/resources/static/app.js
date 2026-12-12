document.querySelectorAll('[data-confirm]').forEach(b=>b.addEventListener('click',e=>{if(!confirm(b.dataset.confirm))e.preventDefault()}));

// Shared navigation works for both listings and their detail/form routes.
const currentPath = window.location.pathname;
document.querySelectorAll('.sidebar nav a').forEach(link => {
  if (link.pathname === '/' ? currentPath === '/' : currentPath.startsWith(link.pathname)) {
    link.classList.add('active');
    link.setAttribute('aria-current', 'page');
    const title = document.querySelector('[data-page-title]');
    if (title) title.textContent = link.textContent.trim();
  }
});
const today = document.getElementById('today');
if (today) today.textContent = new Intl.DateTimeFormat('es-PE', {
  day: 'numeric', month: 'short', year: 'numeric', timeZone: 'America/Lima'
}).format(new Date());

const stateColors = {
  REGISTRADA: '#a9b99a', ASIGNADA: '#e1bd78', EN_ATENCION: '#648b81',
  EN_ESPERA: '#c7ad85', RESUELTA: '#35654e', CANCELADA: '#d7dcd2'
};
const stateLabels = {
  REGISTRADA: 'Registrada', ASIGNADA: 'Asignada', EN_ATENCION: 'En atención',
  EN_ESPERA: 'En espera', RESUELTA: 'Resuelta', CANCELADA: 'Cancelada'
};
const stateRows = [...document.querySelectorAll('.state-row')];
const total = stateRows.reduce((sum, row) => sum + Number(row.dataset.count || 0), 0);
const segments = document.getElementById('donut-segments');
const circumference = 2 * Math.PI * 86;
let offset = 0;
stateRows.forEach(row => {
  const state = row.dataset.state;
  const value = Number(row.dataset.count || 0);
  const color = stateColors[state] || '#a9b99a';
  const label = stateLabels[state] || state;
  row.style.setProperty('--state-color', color);
  row.querySelector('.state-name').textContent = label;
  if (segments && total > 0 && value > 0) {
    const length = value / total * circumference;
    const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
    Object.entries({cx:110, cy:110, r:86, fill:'none', stroke:color,
      'stroke-width':25, 'stroke-dasharray':`${Math.max(0, length - 3)} ${circumference}`,
      'stroke-dashoffset':-offset}).forEach(([key, val]) => circle.setAttribute(key, val));
    const title = document.createElementNS('http://www.w3.org/2000/svg', 'title');
    title.textContent = `${label}: ${value} solicitudes`;
    circle.append(title);
    segments.append(circle);
    offset += length;
  }
});
const chart = document.querySelector('.donut-chart');
if (chart) chart.setAttribute('aria-label', total === 0 ? 'Sin solicitudes registradas' :
  `Distribución de ${total} solicitudes. ` + stateRows.map(row =>
    `${stateLabels[row.dataset.state]}: ${row.dataset.count}`).join('. '));

const teamRows = [...document.querySelectorAll('.team-row')];
const maximumLoad = Math.max(1, ...teamRows.map(row => Number(row.dataset.load || 0)));
teamRows.forEach(row => {
  const load = Number(row.dataset.load || 0);
  row.querySelector('.team-track i').style.width = `${load / maximumLoad * 100}%`;
  const name = row.querySelector('.team-info span').textContent.trim();
  row.querySelector('.team-avatar').textContent = name.split(/\s+/).slice(0, 2).map(part => part[0]).join('');
  row.setAttribute('aria-label', `${name}: ${load} solicitudes activas. Ver solicitudes.`);
});

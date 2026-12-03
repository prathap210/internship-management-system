/* =============================================
   INTERNSHIP MANAGEMENT SYSTEM – MAIN JS
   ============================================= */

document.addEventListener('DOMContentLoaded', function () {

  // ── Auto-dismiss alerts ──
  document.querySelectorAll('.alert').forEach(alert => {
    setTimeout(() => {
      alert.style.transition = 'opacity 0.5s';
      alert.style.opacity = '0';
      setTimeout(() => alert.remove(), 500);
    }, 4500);
  });

  // ── Table sorting ──
  document.querySelectorAll('.table thead th').forEach((th, idx) => {
    if (th.classList.contains('no-sort')) return;
    th.style.cursor = 'pointer';
    th.title = 'Click to sort';
    th.addEventListener('click', function () {
      sortTable(this.closest('table'), idx);
    });
  });

  // ── Confirm delete forms ──
  document.querySelectorAll('form[data-confirm]').forEach(form => {
    form.addEventListener('submit', function (e) {
      if (!confirm(this.dataset.confirm)) {
        e.preventDefault();
      }
    });
  });

  // ── Active nav link highlight ──
  const currentPath = window.location.pathname;
  document.querySelectorAll('.nav-item').forEach(link => {
    if (link.getAttribute('href') === currentPath) {
      document.querySelectorAll('.nav-item').forEach(l => l.classList.remove('active'));
      link.classList.add('active');
    }
  });
});

// ── Table sort utility ──
function sortTable(table, colIdx) {
  const tbody = table.querySelector('tbody');
  const rows = Array.from(tbody.querySelectorAll('tr'));
  const th = table.querySelectorAll('thead th')[colIdx];
  const asc = th.dataset.sortDir !== 'asc';
  th.dataset.sortDir = asc ? 'asc' : 'desc';

  // Reset all headers
  table.querySelectorAll('thead th').forEach(h => {
    h.dataset.sortDir = '';
    h.querySelector('.sort-icon') && h.querySelector('.sort-icon').remove();
  });
  th.dataset.sortDir = asc ? 'asc' : 'desc';

  rows.sort((a, b) => {
    const aText = (a.cells[colIdx]?.textContent || '').trim().toLowerCase();
    const bText = (b.cells[colIdx]?.textContent || '').trim().toLowerCase();
    const aNum = parseFloat(aText.replace(/[^0-9.]/g, ''));
    const bNum = parseFloat(bText.replace(/[^0-9.]/g, ''));
    if (!isNaN(aNum) && !isNaN(bNum)) return asc ? aNum - bNum : bNum - aNum;
    return asc ? aText.localeCompare(bText) : bText.localeCompare(aText);
  });

  rows.forEach(row => tbody.appendChild(row));
}

// ── Debounce utility ──
function debounce(fn, delay = 500) {
  let timer;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => fn(...args), delay);
  };
}

// ── Generic table search ──
function initTableSearch(inputId, tableId) {
  const input = document.getElementById(inputId);
  const table = document.getElementById(tableId);
  if (!input || !table) return;

  input.addEventListener('keyup', debounce(() => {
    const filter = input.value.toLowerCase();
    table.querySelectorAll('tbody tr').forEach(row => {
      row.style.display = row.textContent.toLowerCase().includes(filter) ? '' : 'none';
    });
  }, 300));
}

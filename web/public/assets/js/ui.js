export function setAlert(container, { type = "danger", message = "" } = {}) {
  if (!container) return;
  if (!message) {
    container.innerHTML = "";
    return;
  }
  container.innerHTML = `
    <div class="alert alert-${type} mb-3" role="alert">
      ${escapeHtml(message)}
    </div>
  `;
}

export function escapeHtml(s) {
  return String(s)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll("\"", "&quot;")
    .replaceAll("'", "&#039;");
}


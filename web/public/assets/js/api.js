import { CONFIG } from "./config.js";
import { getAccessToken } from "./storage.js";

async function readJson(resp) {
  const text = await resp.text();
  if (!text) {
    return null;
  }
  try {
    return JSON.parse(text);
  } catch {
    return { raw: text };
  }
}

export async function apiFetch(path, { method = "GET", body, headers = {} } = {}) {
  const token = getAccessToken();
  const url = `${CONFIG.API_BASE_URL}${path}`;
  const finalHeaders = {
    "Content-Type": "application/json",
    ...headers
  };
  if (token) {
    finalHeaders["Authorization"] = `Bearer ${token}`;
  }

  const resp = await fetch(url, {
    method,
    headers: finalHeaders,
    body: body ? JSON.stringify(body) : undefined
  });

  const payload = await readJson(resp);
  if (!resp.ok) {
    const msg = payload?.message || payload?.raw || `HTTP ${resp.status}`;
    const err = new Error(msg);
    err.status = resp.status;
    err.payload = payload;
    throw err;
  }

  if (payload && payload.success === false) {
    const err = new Error(payload.message || "请求失败");
    err.status = resp.status;
    err.payload = payload;
    throw err;
  }

  return payload;
}


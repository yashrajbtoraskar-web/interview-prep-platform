// In local development, VITE_API_URL is unset, so these stay as relative paths
// ('/api', '/ws') and Vite's dev-server proxy (see vite.config.js) forwards them
// to http://localhost:8080. In production (Vercel), set VITE_API_URL to your
// deployed Railway backend URL, e.g. https://your-backend.up.railway.app
const API_BASE = import.meta.env.VITE_API_URL || ''

export const API_URL = `${API_BASE}/api`
export const WS_URL = `${API_BASE}/ws`

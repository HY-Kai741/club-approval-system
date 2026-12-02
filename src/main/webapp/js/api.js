const API_BASE = 'api';
const TOKEN_KEY = 'club_token';

function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

function setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
}

function clearSession() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem('club_session');
}

async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    const token = getToken();
    if (token) {
        headers.set('Authorization', `Bearer ${token}`);
    }
    if (options.body && !(options.body instanceof FormData)) {
        headers.set('Content-Type', 'application/json');
    }
    const response = await fetch(`${API_BASE}${path}`, {...options, headers});
    if (response.status === 401) {
        clearSession();
        if (!location.pathname.endsWith('/login.html')) {
            location.replace('login.html');
        }
        throw new Error('登录已过期，请重新登录');
    }
    const contentType = response.headers.get('content-type') || '';
    const payload = contentType.includes('application/json') ? await response.json() : null;
    if (!response.ok || (payload && payload.code !== 0)) {
        throw new Error(payload?.message || `请求失败（${response.status}）`);
    }
    return payload ? payload.data : null;
}

async function downloadFile(id, filename) {
    const response = await fetch(`${API_BASE}/files/${id}/download`, {
        headers: {Authorization: `Bearer ${getToken()}`}
    });
    if (!response.ok) {
        let message = '文件下载失败';
        try {
            const payload = await response.json();
            message = payload.message || message;
        } catch (ignored) {
        }
        throw new Error(message);
    }
    const blob = await response.blob();
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = filename || 'download';
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    URL.revokeObjectURL(url);
}

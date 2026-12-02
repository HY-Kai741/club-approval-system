const state = {
    session: null,
    route: '/dashboard',
    renderSeq: 0
};

const ROLE_LABELS = {
    ADMIN: '系统管理员',
    CLUB_ADMIN: '社团管理员',
    STUDENT: '学生',
    CLUB_LEADER: '社团负责人',
    ADVISOR: '指导教师',
    EDITOR: '宣传与档案管理员'
};

const STATUS_LABELS = {
    DRAFT: '草稿',
    PENDING_LEADER: '待负责人初审',
    PENDING_ADVISOR: '待教师终审',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELLED: '已撤回'
};

const STATUS_CLASSES = {
    DRAFT: 'status-draft',
    PENDING_LEADER: 'status-pending-leader',
    PENDING_ADVISOR: 'status-pending-advisor',
    APPROVED: 'status-approved',
    REJECTED: 'status-rejected',
    CANCELLED: 'status-cancelled'
};

const BUSINESS_LABELS = {
    application: '活动申请',
    activity: '活动档案',
    notice: '公告通知',
    profile: '个人资料',
    other: '其他'
};

const ICONS = {
    dashboard: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
    users: '<path d="M16 21v-1.6a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4V21"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-1.6a4 4 0 0 0-3-3.9M16 3.1a4 4 0 0 1 0 7.8"/>',
    club: '<path d="M3 21h18M5 21V8l7-4 7 4v13"/><path d="M9 21v-6h6v6M8 10h.01M12 10h.01M16 10h.01"/>',
    file: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8Z"/><path d="M14 2v6h6M8 13h8M8 17h6"/>',
    approve: '<path d="M22 11.1V12a10 10 0 1 1-5.9-9.1"/><path d="m22 4-10 10-3-3"/>',
    calendar: '<rect x="3" y="4" width="18" height="17" rx="2"/><path d="M16 2v4M8 2v4M3 10h18M8 14h.01M12 14h.01M16 14h.01M8 18h.01M12 18h.01"/>',
    chart: '<path d="M3 3v18h18"/><path d="M7 16v-5M12 16V7M17 16v-8"/>',
    bell: '<path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4"/>',
    folder: '<path d="M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z"/>',
    user: '<circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/>',
    setting: '<circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1-2.8 2.8-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.6v.2h-4V21a1.7 1.7 0 0 0-1-1.6 1.7 1.7 0 0 0-1.9.3l-.1.1L4.2 17l.1-.1a1.7 1.7 0 0 0 .3-1.9A1.7 1.7 0 0 0 3 14H2.8v-4H3a1.7 1.7 0 0 0 1.6-1 1.7 1.7 0 0 0-.3-1.9L4.2 7 7 4.2l.1.1A1.7 1.7 0 0 0 9 4.6 1.7 1.7 0 0 0 10 3v-.2h4V3a1.7 1.7 0 0 0 1 1.6 1.7 1.7 0 0 0 1.9-.3l.1-.1L19.8 7l-.1.1a1.7 1.7 0 0 0-.3 1.9 1.7 1.7 0 0 0 1.6 1h.2v4H21a1.7 1.7 0 0 0-1.6 1Z"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>',
    edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L8 18l-4 1 1-4Z"/>',
    trash: '<path d="M3 6h18M8 6V4h8v2M19 6l-1 15H6L5 6M10 11v5M14 11v5"/>',
    close: '<path d="M18 6 6 18M6 6l12 12"/>',
    check: '<path d="m20 6-11 11-5-5"/>',
    alert: '<circle cx="12" cy="12" r="9"/><path d="M12 8v5M12 16h.01"/>',
    clip: '<path d="m21.4 11.6-8.9 8.9a6 6 0 0 1-8.5-8.5l9.2-9.2a4 4 0 0 1 5.7 5.7l-9.2 9.2a2 2 0 0 1-2.8-2.8l8.5-8.5"/>',
    download: '<path d="M12 3v12M7 10l5 5 5-5M4 21h16"/>',
    upload: '<path d="M12 21V9M7 14l5-5 5 5M4 3h16"/>',
    arrow: '<path d="M5 12h14M14 7l5 5-5 5"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
    layers: '<path d="m12 2 9 5-9 5-9-5 9-5Z"/><path d="m3 12 9 5 9-5M3 17l9 5 9-5"/>',
    eye: '<path d="M2 12s3.8-6 10-6 10 6 10 6-3.8 6-10 6S2 12 2 12Z"/><circle cx="12" cy="12" r="2.6"/>',
    shield: '<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10Z"/><path d="m9 12 2 2 4-4"/>',
    chevron: '<path d="m9 18 6-6-6-6"/>',
    menu: '<path d="M4 6h16M4 12h16M4 18h16"/>'
};

function icon(name, size = 20) {
    return `<svg viewBox="0 0 24 24" width="${size}" height="${size}" aria-hidden="true">${ICONS[name] || ICONS.file}</svg>`;
}

function esc(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function can(permission) {
    return state.session?.permissions?.includes(permission);
}

function roleName(role) {
    return ROLE_LABELS[role] || role || '';
}

function currentUser() {
    return state.session?.user || {};
}

function formatDate(value, withTime = true) {
    if (!value) return '—';
    const normalized = String(value).replace(' ', 'T');
    const date = new Date(normalized);
    if (Number.isNaN(date.getTime())) return esc(value);
    const pad = (number) => String(number).padStart(2, '0');
    const day = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
    return withTime ? `${day} ${pad(date.getHours())}:${pad(date.getMinutes())}` : day;
}

function formatMoney(value) {
    const number = Number(value || 0);
    return number.toLocaleString('zh-CN', {minimumFractionDigits: 2, maximumFractionDigits: 2});
}

function fileSize(bytes) {
    const size = Number(bytes || 0);
    if (size < 1024) return `${size} B`;
    if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
    return `${(size / 1024 / 1024).toFixed(1)} MB`;
}

function statusBadge(status) {
    return `<span class="status ${STATUS_CLASSES[status] || 'status-draft'}">${STATUS_LABELS[status] || status}</span>`;
}

function statusChip(active, labels = ['停用', '启用']) {
    return `<span class="status ${active ? 'status-on' : 'status-off'}">${active ? labels[1] : labels[0]}</span>`;
}

function toInputDate(value) {
    if (!value) return '';
    return String(value).replace(' ', 'T').slice(0, 16);
}

function toast(message, type = 'success') {
    const root = document.getElementById('toastRoot');
    const element = document.createElement('div');
    element.className = `toast ${type}`;
    element.innerHTML = `${icon(type === 'error' ? 'alert' : 'check', 17)}<div>${esc(message)}</div>`;
    root.appendChild(element);
    setTimeout(() => {
        element.style.opacity = '0';
        element.style.transform = 'translateY(5px)';
        element.style.transition = '.2s ease';
        setTimeout(() => element.remove(), 220);
    }, 2800);
}

function emptyState(title = '暂无数据', message = '当前筛选条件下没有记录') {
    return `<div class="empty-state">
        <span class="empty-icon">${icon('layers', 23)}</span>
        <b>${esc(title)}</b>
        <p>${esc(message)}</p>
    </div>`;
}

function tableSkeleton(rows = 5, columns = 6) {
    return `<div style="padding:20px">
        ${Array.from({length: rows}, () => `<div style="display:grid;grid-template-columns:repeat(${columns},1fr);gap:18px;padding:11px 0">
            ${Array.from({length: columns}, () => '<span class="skeleton" style="height:11px"></span>').join('')}
        </div>`).join('')}
    </div>`;
}

function paginationHtml(total, page, size) {
    const pages = Math.max(1, Math.ceil(total / size));
    const start = Math.max(1, Math.min(page - 2, pages - 4));
    const end = Math.min(pages, Math.max(start + 4, 5));
    let buttons = '';
    for (let index = start; index <= end; index++) {
        buttons += `<button type="button" data-page="${index}" class="${index === page ? 'active' : ''}">${index}</button>`;
    }
    return `<div class="pagination">
        <span class="pagination-info">共 ${total} 条记录，第 ${page} / ${pages} 页</span>
        <div class="pager">
            <button type="button" data-page="${page - 1}" ${page <= 1 ? 'disabled' : ''}>上一页</button>
            ${buttons}
            <button type="button" data-page="${page + 1}" ${page >= pages ? 'disabled' : ''}>下一页</button>
        </div>
    </div>`;
}

function bindPager(root, callback) {
    root.querySelectorAll('.pager button[data-page]').forEach((button) => {
        button.addEventListener('click', () => {
            const next = Number(button.dataset.page);
            if (next > 0 && !button.disabled) callback(next);
        });
    });
}

function openModal({title, subtitle = '', body, footer = '', size = '', onMount, onClose}) {
    const overlay = document.createElement('div');
    overlay.className = 'modal-overlay';
    overlay.innerHTML = `<section class="modal ${size}" role="dialog" aria-modal="true">
        <header class="modal-head">
            <div><h3>${esc(title)}</h3>${subtitle ? `<p>${esc(subtitle)}</p>` : ''}</div>
            <button class="close-button" type="button" aria-label="关闭">${icon('close', 17)}</button>
        </header>
        <div class="modal-body">${body}</div>
        ${footer ? `<footer class="modal-foot">${footer}</footer>` : ''}
    </section>`;
    document.getElementById('modalRoot').appendChild(overlay);
    let closed = false;
    const close = () => {
        if (closed) return;
        closed = true;
        overlay.remove();
        document.removeEventListener('keydown', onKey);
        onClose?.();
    };
    const onKey = (event) => {
        if (event.key === 'Escape') close();
    };
    document.addEventListener('keydown', onKey);
    overlay.querySelector('.close-button').addEventListener('click', close);
    overlay.addEventListener('click', (event) => {
        if (event.target === overlay) close();
    });
    onMount?.(overlay, close);
    return {element: overlay, close};
}

function confirmDialog({title, message, confirmText = '确认', danger = false}) {
    return new Promise((resolve) => {
        let result = false;
        const modal = openModal({
            title,
            body: `<div style="display:flex;gap:13px;align-items:flex-start">
                <span class="dialog-icon ${danger ? 'is-danger' : ''}">${icon(danger ? 'alert' : 'check', 18)}</span>
                <div class="confirm-copy">${esc(message)}</div>
            </div>`,
            footer: `<button class="button" type="button" data-close>取消</button>
                <button class="button ${danger ? 'button-danger' : 'button-primary'}" type="button" data-confirm>${esc(confirmText)}</button>`,
            onMount(element, close) {
                element.querySelector('[data-close]').addEventListener('click', close);
                element.querySelector('[data-confirm]').addEventListener('click', () => {
                    result = true;
                    close();
                });
            },
            onClose() {
                resolve(result);
            }
        });
    });
}

function routeAllowed(path) {
    const allowed = new Set();
    const walk = (menus) => {
        (menus || []).forEach((menu) => {
            if (menu.path) allowed.add(menu.path);
            if (menu.children?.length) walk(menu.children);
        });
    };
    walk(state.session?.menus);
    return allowed.has(path);
}

const ROUTES = {
    '/dashboard': {title: '工作台', render: renderDashboard},
    '/clubs': {title: '社团管理', render: renderClubs},
    '/applications': {title: '活动申请', render: renderApplications},
    '/approvals': {title: '审批中心', render: renderApprovals},
    '/activities': {title: '活动档案', render: renderActivities},
    '/stats': {title: '数据驾驶舱', render: renderStats},
    '/notices': {title: '公告通知', render: renderNotices},
    '/files': {title: '文件中心', render: renderFiles},
    '/profile': {title: '个人中心', render: renderProfile},
    '/system/users': {title: '用户管理', render: renderUsers},
    '/system/roles': {title: '角色管理', render: renderRoles},
    '/system/menus': {title: '菜单权限', render: renderMenus}
};

const NAV_ICONS = {
    '/dashboard': 'dashboard',
    '/clubs': 'club',
    '/applications': 'file',
    '/approvals': 'approve',
    '/activities': 'calendar',
    '/stats': 'chart',
    '/notices': 'bell',
    '/files': 'folder',
    '/profile': 'user',
    '/system': 'setting',
    '/system/users': 'users',
    '/system/roles': 'shield',
    '/system/menus': 'layers'
};

function buildNav() {
    const nav = document.getElementById('sideNav');
    nav.innerHTML = '';
    const current = state.route;
    (state.session.menus || []).forEach((menu) => {
        if (menu.children?.length) {
            const hasActiveChild = menu.children.some((child) => child.path === current);
            const group = document.createElement('div');
            group.innerHTML = `<button class="nav-item ${hasActiveChild ? 'active' : ''}" type="button" data-group>
                <span class="nav-icon">${icon(NAV_ICONS[menu.path] || 'layers')}</span>
                <span class="nav-text">${esc(menu.menuName)}</span>
                <span class="nav-caret">${icon('chevron', 13)}</span>
            </button>
            <div class="nav-children" ${hasActiveChild ? '' : 'hidden'}>
                ${menu.children.map((child) => `<button class="nav-subitem ${child.path === current ? 'active' : ''}" type="button" data-route="${esc(child.path)}">${esc(child.menuName)}</button>`).join('')}
            </div>`;
            nav.appendChild(group);
            group.querySelector('[data-group]').addEventListener('click', () => {
                const children = group.querySelector('.nav-children');
                children.hidden = !children.hidden;
            });
        } else if (menu.path) {
            const button = document.createElement('button');
            button.type = 'button';
            button.className = `nav-item ${menu.path === current ? 'active' : ''}`;
            button.dataset.route = menu.path;
            button.innerHTML = `<span class="nav-icon">${icon(NAV_ICONS[menu.path] || 'file')}</span>
                <span class="nav-text">${esc(menu.menuName)}</span>`;
            if (menu.path === '/approvals') {
                button.innerHTML += '<span class="nav-badge" data-approval-badge hidden>0</span>';
            }
            nav.appendChild(button);
        }
    });
    nav.querySelectorAll('[data-route]').forEach((button) => {
        button.addEventListener('click', () => {
            navigate(button.dataset.route, true);
        });
    });
}

function refreshTopbar() {
    const user = currentUser();
    document.getElementById('userName').textContent = user.realName || user.username || '';
    document.getElementById('userAvatar').textContent = (user.realName || user.username || 'U').slice(0, 1);
    const role = state.session.roles?.[0];
    document.getElementById('userRole').textContent = roleName(role);
    document.getElementById('roleBadge').textContent = roleName(role);
}

function navigate(path, closeMobile = false) {
    if (closeMobile) {
        const sidebar = document.querySelector('.sidebar');
        sidebar.classList.remove('is-open');
        document.getElementById('mobileBackdrop').hidden = true;
    }
    if (location.hash === `#${path}`) {
        renderRoute();
    } else {
        location.hash = path;
    }
}

function renderRoute() {
    let path = (location.hash || '#/dashboard').slice(1);
    if (!path || !ROUTES[path] || !routeAllowed(path)) {
        path = '/dashboard';
        if (location.hash !== '#/dashboard') {
            history.replaceState(null, '', '#/dashboard');
        }
    }
    state.route = path;
    const route = ROUTES[path];
    document.getElementById('pageTitle').textContent = route.title;
    document.title = `${route.title} · 社团活动审批平台`;
    buildNav();
    const main = document.getElementById('mainContent');
    main.scrollTop = 0;
    const seq = ++state.renderSeq;
    Promise.resolve(route.render(main, seq)).catch((error) => {
        if (seq !== state.renderSeq) return;
        main.innerHTML = `<div class="card">${emptyState('页面加载失败', error.message)}</div>`;
        toast(error.message, 'error');
    });
}

function handleRoute() {
    renderRoute();
}

async function refreshSession() {
    const session = await api('/auth/me');
    state.session = session;
    localStorage.setItem('club_session', JSON.stringify(session));
    refreshTopbar();
    buildNav();
    return session;
}

async function initApp() {
    if (!getToken()) {
        location.replace('login.html');
        return;
    }
    try {
        const cached = localStorage.getItem('club_session');
        if (cached) {
            state.session = JSON.parse(cached);
        }
        state.session = await api('/auth/me');
        localStorage.setItem('club_session', JSON.stringify(state.session));
        document.getElementById('appLoading').hidden = true;
        document.getElementById('appShell').hidden = false;
        refreshTopbar();
        bindShellEvents();
        renderRoute();
    } catch (error) {
        clearSession();
        location.replace('login.html');
    }
}

function bindShellEvents() {
    window.addEventListener('hashchange', handleRoute);
    const dropdown = document.getElementById('userDropdown');
    document.getElementById('userMenuButton').addEventListener('click', (event) => {
        event.stopPropagation();
        dropdown.hidden = !dropdown.hidden;
    });
    document.addEventListener('click', () => {
        dropdown.hidden = true;
    });
    dropdown.addEventListener('click', (event) => event.stopPropagation());
    dropdown.querySelector('[data-route]').addEventListener('click', () => {
        dropdown.hidden = true;
        navigate('/profile');
    });
    document.getElementById('logoutButton').addEventListener('click', async () => {
        try {
            await api('/auth/logout', {method: 'POST'});
        } catch (ignored) {
        }
        clearSession();
        location.replace('login.html');
    });
    const sidebar = document.querySelector('.sidebar');
    const backdrop = document.getElementById('mobileBackdrop');
    document.getElementById('menuToggle').addEventListener('click', () => {
        sidebar.classList.add('is-open');
        backdrop.hidden = false;
    });
    backdrop.addEventListener('click', () => {
        sidebar.classList.remove('is-open');
        backdrop.hidden = true;
    });
}

function updatePendingBadge(count) {
    const badge = document.querySelector('[data-approval-badge]');
    if (badge) {
        badge.textContent = count;
        badge.hidden = !count;
    }
}

// ---------- Charts ----------
function prepareCanvas(canvas) {
    const rect = canvas.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    canvas.width = Math.max(1, Math.floor(rect.width * dpr));
    canvas.height = Math.max(1, Math.floor(rect.height * dpr));
    const context = canvas.getContext('2d');
    context.scale(dpr, dpr);
    return {context, width: rect.width, height: rect.height};
}

function drawBars(canvas, data, valueKey = 'total', labelKey = 'clubName') {
    if (!canvas) return;
    const {context, width, height} = prepareCanvas(canvas);
    context.clearRect(0, 0, width, height);
    if (!data?.length) {
        context.fillStyle = '#7c857d';
        context.font = '12px "Microsoft YaHei"';
        context.textAlign = 'center';
        context.fillText('暂无统计数据', width / 2, height / 2);
        return;
    }
    const pad = {left: 31, right: 12, top: 20, bottom: 38};
    const chartW = width - pad.left - pad.right;
    const chartH = height - pad.top - pad.bottom;
    const max = Math.max(1, ...data.map((item) => Number(item[valueKey]) || 0));
    const roundedMax = Math.ceil(max / 5) * 5 || 1;
    context.strokeStyle = '#e7e1d4';
    context.lineWidth = 1;
    context.fillStyle = '#7c857d';
    context.font = '11px "Microsoft YaHei"';
    context.textAlign = 'right';
    for (let i = 0; i <= 4; i++) {
        const y = pad.top + chartH - chartH * i / 4;
        context.beginPath();
        context.moveTo(pad.left, y);
        context.lineTo(width - pad.right, y);
        context.stroke();
        context.fillText(String(Math.round(roundedMax * i / 4)), pad.left - 8, y + 3);
    }
    const slot = chartW / data.length;
    const barW = Math.min(38, slot * .42);
    const maxValue = Math.max(0, ...data.map((item) => Number(item[valueKey]) || 0));
    data.forEach((item, index) => {
        const value = Number(item[valueKey]) || 0;
        const barH = chartH * value / roundedMax;
        const x = pad.left + slot * index + (slot - barW) / 2;
        const y = pad.top + chartH - barH;
        context.fillStyle = value === maxValue && value > 0 ? '#9c3d32' : '#1f4d3f';
        context.beginPath();
        context.roundRect(x, y, barW, barH, [5, 5, 2, 2]);
        context.fill();
        context.fillStyle = '#5f6a61';
        context.font = '11px "Microsoft YaHei"';
        context.textAlign = 'center';
        const name = String(item[labelKey] || '');
        context.fillText(name.length > 6 ? `${name.slice(0, 6)}…` : name, x + barW / 2, height - 16);
    });
}

function drawLine(canvas, data) {
    if (!canvas) return;
    const {context, width, height} = prepareCanvas(canvas);
    context.clearRect(0, 0, width, height);
    const months = Array.from({length: 12}, (_, index) => {
        const found = data.find((item) => Number(item.month) === index + 1);
        return {month: index + 1, total: Number(found?.total || 0), approved: Number(found?.approved || 0)};
    });
    const pad = {left: 31, right: 14, top: 20, bottom: 30};
    const chartW = width - pad.left - pad.right;
    const chartH = height - pad.top - pad.bottom;
    const max = Math.max(4, ...months.map((item) => item.total));
    const roundedMax = Math.ceil(max / 4) * 4;
    context.strokeStyle = '#e7e1d4';
    context.fillStyle = '#7c857d';
    context.font = '11px "Microsoft YaHei"';
    context.textAlign = 'right';
    for (let i = 0; i <= 4; i++) {
        const y = pad.top + chartH - chartH * i / 4;
        context.beginPath();
        context.moveTo(pad.left, y);
        context.lineTo(width - pad.right, y);
        context.stroke();
        context.fillText(String(Math.round(roundedMax * i / 4)), pad.left - 8, y + 3);
    }
    const point = (index, value) => ({
        x: pad.left + chartW * index / 11,
        y: pad.top + chartH - chartH * value / roundedMax
    });
    const drawSeries = (key, color, fill) => {
        const points = months.map((item, index) => point(index, item[key]));
        if (fill) {
            const gradient = context.createLinearGradient(0, pad.top, 0, pad.top + chartH);
            gradient.addColorStop(0, 'rgba(31, 77, 63, .07)');
            gradient.addColorStop(1, 'rgba(31, 77, 63, 0)');
            context.fillStyle = gradient;
            context.beginPath();
            context.moveTo(points[0].x, pad.top + chartH);
            points.forEach((item) => context.lineTo(item.x, item.y));
            context.lineTo(points[points.length - 1].x, pad.top + chartH);
            context.closePath();
            context.fill();
        }
        context.strokeStyle = color;
        context.lineWidth = 2;
        context.beginPath();
        points.forEach((item, index) => index === 0 ? context.moveTo(item.x, item.y) : context.lineTo(item.x, item.y));
        context.stroke();
        points.forEach((item) => {
            context.fillStyle = '#fff';
            context.strokeStyle = color;
            context.lineWidth = 1.5;
            context.beginPath();
            context.arc(item.x, item.y, 2.8, 0, Math.PI * 2);
            context.fill();
            context.stroke();
        });
    };
    drawSeries('total', '#1e2622', true);
    drawSeries('approved', '#2a674d', false);
    context.fillStyle = '#7c857d';
    context.textAlign = 'center';
    context.font = '11px "Microsoft YaHei"';
    months.forEach((item, index) => {
        if (index % 2 === 0) {
            context.fillText(`${item.month}月`, point(index, 0).x, height - 9);
        }
    });
}

// ---------- Dashboard ----------
async function renderDashboard(main, seq) {
    main.innerHTML = `<div class="page">
        <div class="card" style="padding:22px">${tableSkeleton(5, 4)}</div>
    </div>`;
    const data = await api('/dashboard');
    if (seq !== state.renderSeq) return;
    const overview = data.overview || {};
    const student = overview.student;
    const role = state.session.roles?.[0];
    const pendingMine = Number(overview.leaderPending || 0) + Number(overview.advisorPending || 0);
    updatePendingBadge(pendingMine);
    let monthly = [];
    if (can('stats:view')) {
        monthly = await api(`/stats/monthly?year=${new Date().getFullYear()}`);
        if (seq !== state.renderSeq) return;
    }
    const cards = student
        ? [
            {label: '我的申请', value: overview.myApplications, meta: '累计提交', icon: 'file'},
            {label: '审批进行中', value: overview.myPending, meta: '等待处理', icon: 'clock'},
            {label: '已通过申请', value: overview.myApproved, meta: '可以执行', icon: 'approve'},
            {label: '可申请社团', value: overview.clubs, meta: '全校社团', icon: 'club'}
        ]
        : role === 'CLUB_LEADER' || role === 'ADVISOR'
            ? [
                {label: '待我审批', value: pendingMine, meta: '需要处理', icon: 'clock'},
                {label: '全校申请', value: overview.applications, meta: '已提交', icon: 'file'},
                {label: '审批通过', value: overview.approved, meta: '累计', icon: 'approve'},
                {label: '活动档案', value: overview.activities, meta: '已归档', icon: 'calendar'}
            ]
            : role === 'EDITOR'
                ? [
                    {label: '已发布公告', value: overview.notices, meta: '面向全校', icon: 'bell'},
                    {label: '活动申请', value: overview.applications, meta: '已提交', icon: 'file'},
                    {label: '活动档案', value: overview.activities, meta: '已归档', icon: 'calendar'},
                    {label: '社团数量', value: overview.clubs, meta: '正常运行', icon: 'club'}
                ]
                : [
                    {label: '社团总数', value: overview.clubs, meta: '正常运行', icon: 'club'},
                    {label: '活动申请', value: overview.applications, meta: '已提交', icon: 'file'},
                    {label: '待审批', value: overview.pending, meta: '全校待办', icon: 'clock'},
                    {label: '活动档案', value: overview.activities, meta: '已生成', icon: 'calendar'}
                ];
    const now = new Date();
    const greeting = now.getHours() < 6 ? '夜深了' : now.getHours() < 12 ? '上午好' : now.getHours() < 18 ? '下午好' : '晚上好';
    const quick = can('application:add')
        ? {label: '新建活动申请', route: '/applications', action: 'new'}
        : can('approval:list')
            ? {label: '进入审批中心', route: '/approvals'}
            : can('notice:add')
                ? {label: '发布公告', route: '/notices'}
                : {label: '查看公告', route: '/notices'};
    main.innerHTML = `<div class="page">
        <section class="dashboard-hero">
            <div class="hero-copy">
                <p class="hero-meta">${now.getFullYear()} 年 ${now.getMonth() + 1} 月 ${now.getDate()} 日 · 周${'日一二三四五六'[now.getDay()]}</p>
                <h2>${greeting}，${esc(currentUser().realName || currentUser().username)}</h2>
                <p>${student ? '你的活动申请正在按流程推进，共有' : '当前有'} ${student ? overview.myPending : pendingMine} 项${student ? '申请待处理' : '审批待办'}。</p>
            </div>
            <div class="hero-side">
                <button class="hero-action" type="button" data-quick-route="${quick.route}" ${quick.action ? `data-quick-action="${quick.action}"` : ''}>
                    ${esc(quick.label)} ${icon('arrow', 14)}
                </button>
            </div>
        </section>

        <div class="kpi-grid">
            ${cards.map((card) => `<article class="card kpi-card">
                <div class="kpi-top"><span class="kpi-label">${esc(card.label)}</span><span class="kpi-icon">${icon(card.icon, 18)}</span></div>
                <div class="kpi-value">${Number(card.value || 0)}</div>
                <div class="kpi-meta"><span>${esc(card.meta)}</span></div>
            </article>`).join('')}
        </div>

        <div class="dashboard-grid">
            <article class="card">
                <div class="card-head">
                    <div><h3>各社团活动申报</h3></div>
                    <div class="chart-legend"><span class="legend-dot"><i></i>申请数量</span></div>
                </div>
                <div class="card-body"><div class="chart-box"><canvas id="clubChart"></canvas></div></div>
            </article>
            <article class="card">
                <div class="card-head">
                    <div><h3>最新公告</h3></div>
                    <button class="link-action" type="button" data-route="/notices">查看全部</button>
                </div>
                <div class="card-body notice-list">
                    ${(data.latestNotices || []).length ? data.latestNotices.map((notice, index) => `
                        <div class="notice-item" data-notice="${notice.id}">
                            <span class="notice-index">${String(index + 1).padStart(2, '0')}</span>
                            <div class="notice-copy"><b>${esc(notice.title)}</b><span>${formatDate(notice.publishTime, false)}</span></div>
                        </div>`).join('') : `<div class="empty-state" style="min-height:160px">${icon('bell')}<b>暂无公告</b><p>发布后的公告会出现在这里</p></div>`}
                </div>
            </article>
        </div>

        <div class="dashboard-grid">
            <article class="card process-card">
                <div class="card-head" style="padding:0 0 14px;border:0">
                    <div><h3>活动审批流程</h3></div>
                </div>
                <div class="process-line">
                    <div class="process-step done"><i>01</i><b>学生提交</b></div>
                    <div class="process-step ${overview.pending > 0 || overview.approved > 0 ? 'done' : ''}"><i>02</i><b>负责人初审</b></div>
                    <div class="process-step ${overview.approved > 0 ? 'done' : ''}"><i>03</i><b>教师终审</b></div>
                    <div class="process-step ${overview.activities > 0 ? 'done' : ''}"><i>04</i><b>生成档案</b></div>
                </div>
            </article>
            <article class="card">
                <div class="card-head">
                    <div><h3>本月活动趋势</h3></div>
                    <span class="meta-text">${new Date().getFullYear()} 年</span>
                </div>
                <div class="card-body"><div class="chart-box" style="height:160px"><canvas id="trendChart"></canvas></div></div>
            </article>
        </div>
    </div>`;
    requestAnimationFrame(() => {
        drawBars(document.getElementById('clubChart'), data.byClub || []);
        drawLine(document.getElementById('trendChart'), monthly);
    });
    main.querySelectorAll('[data-route]').forEach((button) => button.addEventListener('click', () => navigate(button.dataset.route)));
    main.querySelector('.hero-action').addEventListener('click', () => {
        navigate(quick.route);
        if (quick.action === 'new') {
            setTimeout(() => document.querySelector('[data-new-application]')?.click(), 120);
        }
    });
}

// ---------- Clubs ----------
async function renderClubs(main, seq) {
    const filter = {keyword: '', status: '', page: 1, size: 10};
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="clubFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索社团名称、编号或类别"></div>
                <select class="field-inline" name="status">
                    <option value="">全部状态</option>
                    <option value="1">正常运行</option>
                    <option value="0">已停用</option>
                </select>
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="clubCount" class="result-count"></span>
                ${can('club:add') ? `<button class="button button-primary button-sm" type="button" data-add-club>${icon('plus', 14)}新增社团</button>` : ''}
            </form>
            <div id="clubTable">${tableSkeleton(6, 6)}</div>
            <div id="clubPager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#clubTable');
    const pagerHost = main.querySelector('#clubPager');
    main.querySelector('[data-add-club]')?.addEventListener('click', () => openClubForm(null, () => load(filter.page)));
    main.querySelector('#clubFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filter.keyword = String(data.get('keyword') || '').trim();
        filter.status = String(data.get('status') || '');
        filter.page = 1;
        load(1);
    });
    main.querySelector('#clubFilter select').addEventListener('change', () => {
        main.querySelector('#clubFilter').requestSubmit();
    });

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            if (filter.status !== '') params.set('status', filter.status);
            const result = await api(`/clubs?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#clubCount').textContent = `共 ${result.total} 个社团`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('没有找到社团', '换个关键词或筛选条件试试');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>社团</th><th>类别</th><th>负责人</th><th>指导教师</th><th>成员</th><th>状态</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((club) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${esc(club.clubCode.slice(-2))}</span>
                        <div class="title-copy"><b>${esc(club.name)}</b><span>${esc(club.clubCode)} · 创建于 ${formatDate(club.createdAt, false)}</span></div></div></td>
                    <td>${esc(club.category)}</td>
                    <td>${esc(club.leaderName)}</td>
                    <td>${esc(club.advisorName)}</td>
                    <td><span class="count-text">${club.memberCount} 人</span></td>
                    <td>${statusChip(club.status === 1, ['已停用', '正常'])}</td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        ${can('club:member') ? `<button class="link-action" type="button" data-members="${club.id}">成员</button>` : ''}
                        ${can('club:edit') ? `<button class="link-action" type="button" data-edit="${club.id}">编辑</button>` : ''}
                        ${can('club:delete') ? `<button class="link-action danger" type="button" data-delete="${club.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-edit]').forEach((button) => {
                button.addEventListener('click', () => {
                    const club = result.list.find((item) => item.id === Number(button.dataset.edit));
                    openClubForm(club, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-members]').forEach((button) => {
                button.addEventListener('click', () => {
                    const club = result.list.find((item) => item.id === Number(button.dataset.members));
                    openMemberManager(club, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    const club = result.list.find((item) => item.id === Number(button.dataset.delete));
                    if (!await confirmDialog({
                        title: '删除社团',
                        message: `确定删除“${club.name}”吗？已有成员或活动申请时，系统会阻止删除。`,
                        confirmText: '删除',
                        danger: true
                    })) return;
                    try {
                        await api(`/clubs/${club.id}`, {method: 'DELETE'});
                        toast('社团已删除');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

async function openClubForm(club, onSaved) {
    try {
        const [leaders, advisors] = await Promise.all([
            api('/users/options?role=CLUB_LEADER'),
            api('/users/options?role=ADVISOR')
        ]);
        const categories = ['文化艺术', '体育竞技', '志愿公益', '学术科技', '创新创业', '其他'];
        openModal({
            title: club ? '编辑社团' : '新增社团',
            size: 'modal-lg',
            body: `<form id="clubForm" class="form-grid">
                <label class="form-field"><span>社团编号<em>*</em></span>
                    <input class="form-control" name="clubCode" maxlength="20" value="${esc(club?.clubCode || '')}" placeholder="如 C004" required></label>
                <label class="form-field"><span>社团名称<em>*</em></span>
                    <input class="form-control" name="name" maxlength="50" value="${esc(club?.name || '')}" placeholder="请输入社团名称" required></label>
                <label class="form-field"><span>社团类别<em>*</em></span>
                    <select class="form-control" name="category" required>
                        ${categories.map((item) => `<option ${club?.category === item ? 'selected' : ''}>${item}</option>`).join('')}
                    </select></label>
                <label class="form-field"><span>运行状态</span>
                    <select class="form-control" name="status">
                        <option value="1" ${club?.status !== 0 ? 'selected' : ''}>正常运行</option>
                        <option value="0" ${club?.status === 0 ? 'selected' : ''}>停用</option>
                    </select></label>
                <label class="form-field"><span>负责人<em>*</em></span>
                    <select class="form-control" name="leaderId" required>
                        <option value="">请选择负责人</option>
                        ${leaders.map((user) => `<option value="${user.id}" ${club?.leaderId === user.id ? 'selected' : ''}>${esc(user.realName)}（${esc(user.username)}）</option>`).join('')}
                    </select></label>
                <label class="form-field"><span>指导教师<em>*</em></span>
                    <select class="form-control" name="advisorId" required>
                        <option value="">请选择指导教师</option>
                        ${advisors.map((user) => `<option value="${user.id}" ${club?.advisorId === user.id ? 'selected' : ''}>${esc(user.realName)}（${esc(user.username)}）</option>`).join('')}
                    </select></label>
                <label class="form-field full"><span>社团简介</span>
                    <textarea class="form-control" name="description" maxlength="500" placeholder="简要描述社团方向与主要活动">${esc(club?.description || '')}</textarea></label>
            </form>`,
            footer: `<button class="button" type="button" data-cancel>取消</button>
                <button class="button button-primary" type="submit" form="clubForm">保存社团</button>`,
            onMount(element, close) {
                element.querySelector('[data-cancel]').addEventListener('click', close);
                element.querySelector('#clubForm').addEventListener('submit', async (event) => {
                    event.preventDefault();
                    const form = event.currentTarget;
                    const payload = Object.fromEntries(new FormData(form));
                    payload.leaderId = Number(payload.leaderId);
                    payload.advisorId = Number(payload.advisorId);
                    payload.status = Number(payload.status);
                    if (!payload.leaderId || !payload.advisorId) {
                        toast('请选择负责人和指导教师', 'error');
                        return;
                    }
                    const submit = element.querySelector('button[type="submit"][form="clubForm"]');
                    submit.disabled = true;
                    try {
                        await api(club ? `/clubs/${club.id}` : '/clubs', {
                            method: club ? 'PUT' : 'POST',
                            body: JSON.stringify(payload)
                        });
                        toast(club ? '社团信息已更新' : '社团已创建');
                        close();
                        onSaved?.();
                    } catch (error) {
                        toast(error.message, 'error');
                        submit.disabled = false;
                    }
                });
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

async function openMemberManager(club, onChanged) {
    try {
        const [initialMembers, users] = await Promise.all([
            api(`/clubs/${club.id}/members`),
            api('/users/options')
        ]);
        let members = initialMembers;
        openModal({
            title: `${club.name} · 成员`,
            size: 'modal-lg',
            body: `<div style="display:flex;gap:9px;margin-bottom:16px">
                <select class="form-control" id="memberSelect" style="flex:1"></select>
                <button class="button button-primary" type="button" id="addMember">${icon('plus', 15)}添加成员</button>
            </div>
            <div id="memberList"></div>`,
            footer: `<button class="button" type="button" data-cancel>关闭</button>`,
            onMount(element, close) {
                element.querySelector('[data-cancel]').addEventListener('click', close);
                const select = element.querySelector('#memberSelect');
                const list = element.querySelector('#memberList');
                const draw = () => {
                    const memberIds = new Set(members.map((item) => item.userId));
                    const available = users.filter((user) => !memberIds.has(user.id));
                    select.innerHTML = available.length
                        ? `<option value="">选择要添加的用户</option>${available.map((user) => `<option value="${user.id}">${esc(user.realName)} · ${esc(user.username)}${user.studentNo ? ` · ${esc(user.studentNo)}` : ''}</option>`).join('')}`
                        : '<option value="">没有可添加的用户</option>';
                    select.disabled = !available.length;
                    list.innerHTML = members.length ? `<div class="table-wrap"><table class="data-table">
                        <thead><tr><th>成员</th><th>账号</th><th>学号</th><th>加入时间</th><th style="text-align:right">操作</th></tr></thead>
                        <tbody>${members.map((member) => `<tr>
                            <td class="cell-main">${esc(member.realName)}</td>
                            <td>${esc(member.username)}</td>
                            <td>${esc(member.studentNo || '—')}</td>
                            <td>${formatDate(member.joinedAt)}</td>
                            <td><div class="row-actions" style="justify-content:flex-end"><button class="link-action danger" type="button" data-remove-member="${member.userId}">移出</button></div></td>
                        </tr>`).join('')}</tbody></table></div>`
                        : emptyState('暂无成员', '从上方选择用户并添加');
                    list.querySelectorAll('[data-remove-member]').forEach((button) => {
                        button.addEventListener('click', async () => {
                            const member = members.find((item) => item.userId === Number(button.dataset.removeMember));
                            if (!await confirmDialog({title: '移出成员', message: `确定将 ${member.realName} 移出该社团吗？`, confirmText: '移出', danger: true})) return;
                            try {
                                await api(`/clubs/${club.id}/members/${member.userId}`, {method: 'DELETE'});
                                members = members.filter((item) => item.userId !== member.userId);
                                draw();
                                toast('成员已移出');
                                onChanged?.();
                            } catch (error) {
                                toast(error.message, 'error');
                            }
                        });
                    });
                };
                element.querySelector('#addMember').addEventListener('click', async () => {
                    if (!select.value) {
                        toast('请先选择用户', 'error');
                        return;
                    }
                    try {
                        await api(`/clubs/${club.id}/members`, {
                            method: 'POST',
                            body: JSON.stringify({userId: Number(select.value)})
                        });
                        const user = users.find((item) => item.id === Number(select.value));
                        members = [{
                            id: 0, clubId: club.id, userId: user.id, username: user.username,
                            realName: user.realName, studentNo: user.studentNo, status: 1,
                            joinedAt: new Date().toISOString()
                        }, ...members];
                        draw();
                        toast('成员已添加');
                        onChanged?.();
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
                draw();
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Applications ----------
async function renderApplications(main, seq) {
    const filter = {keyword: '', status: '', clubId: '', page: 1, size: 10};
    let clubOptions = [];
    try {
        clubOptions = await api('/clubs/options');
    } catch (ignored) {
    }
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="applicationFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索活动名称、编号或社团"></div>
                <select class="field-inline" name="status">
                    <option value="">全部状态</option>
                    ${Object.entries(STATUS_LABELS).map(([key, label]) => `<option value="${key}">${label}</option>`).join('')}
                </select>
                <select class="field-inline" name="clubId">
                    <option value="">全部社团</option>
                    ${clubOptions.map((club) => `<option value="${club.id}">${esc(club.name)}</option>`).join('')}
                </select>
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="applicationCount" class="result-count"></span>
                ${can('application:add') ? `<button class="button button-primary button-sm" type="button" data-new-application>${icon('plus', 14)}新建申请</button>` : ''}
            </form>
            <div id="applicationTable">${tableSkeleton(6, 7)}</div>
            <div id="applicationPager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#applicationTable');
    const pagerHost = main.querySelector('#applicationPager');
    main.querySelector('[data-new-application]')?.addEventListener('click', () => openApplicationForm(null, () => load(1)));
    main.querySelector('#applicationFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filter.keyword = String(data.get('keyword') || '').trim();
        filter.status = String(data.get('status') || '');
        filter.clubId = String(data.get('clubId') || '');
        load(1);
    });
    main.querySelectorAll('#applicationFilter select').forEach((select) => {
        select.addEventListener('change', () => main.querySelector('#applicationFilter').requestSubmit());
    });

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            if (filter.status) params.set('status', filter.status);
            if (filter.clubId) params.set('clubId', filter.clubId);
            const result = await api(`/applications?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#applicationCount').textContent = `共 ${result.total} 条申请`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('还没有活动申请', '新建申请后会显示在这里');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>活动名称</th><th>所属社团</th><th>活动时间</th><th>预算</th><th>申请人</th><th>状态</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((app) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${esc(app.typeName.slice(0, 2))}</span>
                        <div class="title-copy"><b>${esc(app.title)}</b><span>${esc(app.applicationNo)} · ${esc(app.location)}</span></div></div></td>
                    <td><span class="cell-main">${esc(app.clubName)}</span><span class="cell-sub">${esc(app.typeName)}</span></td>
                    <td>${formatDate(app.startTime)}<span class="cell-sub">至 ${formatDate(app.endTime)}</span></td>
                    <td class="money">¥ ${formatMoney(app.budget)}</td>
                    <td>${esc(app.applicantName)}</td>
                    <td>${statusBadge(app.status)}</td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        <button class="link-action" type="button" data-detail="${app.id}">详情</button>
                        ${can('application:edit') && app.status === 'DRAFT' ? `<button class="link-action" type="button" data-edit-application="${app.id}">编辑</button>` : ''}
                        ${can('application:submit') && app.status === 'DRAFT' ? `<button class="link-action" type="button" data-submit="${app.id}">提交</button>` : ''}
                        ${can('application:cancel') && app.status === 'PENDING_LEADER' ? `<button class="link-action muted" type="button" data-cancel="${app.id}">撤回</button>` : ''}
                        ${can('application:delete') && ['DRAFT', 'CANCELLED', 'REJECTED'].includes(app.status) ? `<button class="link-action danger" type="button" data-delete="${app.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-detail]').forEach((button) => {
                button.addEventListener('click', () => openApplicationDetail(Number(button.dataset.detail), () => load(filter.page)));
            });
            tableHost.querySelectorAll('[data-edit-application]').forEach((button) => {
                button.addEventListener('click', () => {
                    const app = result.list.find((item) => item.id === Number(button.dataset.editApplication));
                    openApplicationForm(app, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-submit]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '提交申请', message: '提交后将进入社团负责人初审，确认继续吗？', confirmText: '提交'})) return;
                    try {
                        await api(`/applications/${button.dataset.submit}/submit`, {method: 'POST'});
                        toast('申请已提交，等待负责人初审');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
            tableHost.querySelectorAll('[data-cancel]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '撤回申请', message: '撤回后该申请将结束，不能再次提交。确认撤回吗？', confirmText: '撤回', danger: true})) return;
                    try {
                        await api(`/applications/${button.dataset.cancel}/cancel`, {method: 'POST'});
                        toast('申请已撤回');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '删除申请', message: '删除后不可恢复，确认删除这条申请吗？', confirmText: '删除', danger: true})) return;
                    try {
                        await api(`/applications/${button.dataset.delete}`, {method: 'DELETE'});
                        toast('申请已删除');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

async function openApplicationForm(application, onSaved) {
    try {
        const [clubs, types] = await Promise.all([api('/clubs/options'), api('/activity-types')]);
        const now = new Date();
        const tomorrow = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1, 14, 0);
        const tomorrowEnd = new Date(tomorrow.getTime() + 3 * 60 * 60 * 1000);
        const localValue = (date) => {
            const pad = (number) => String(number).padStart(2, '0');
            return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
        };
        openModal({
            title: application ? '编辑活动申请' : '新建活动申请',
            size: 'modal-lg',
            body: `<form id="applicationForm" class="form-grid">
                <label class="form-field full"><span>活动名称<em>*</em></span>
                    <input class="form-control" name="title" maxlength="80" value="${esc(application?.title || '')}" placeholder="请输入清晰的活动名称" required></label>
                <label class="form-field"><span>所属社团<em>*</em></span>
                    <select class="form-control" name="clubId" required>
                        <option value="">请选择社团</option>
                        ${clubs.map((club) => `<option value="${club.id}" ${application?.clubId === club.id ? 'selected' : ''}>${esc(club.name)}</option>`).join('')}
                    </select></label>
                <label class="form-field"><span>活动类型<em>*</em></span>
                    <select class="form-control" name="typeId" required>
                        <option value="">请选择类型</option>
                        ${types.map((type) => `<option value="${type.id}" ${application?.typeId === type.id ? 'selected' : ''}>${esc(type.typeName)}</option>`).join('')}
                    </select></label>
                <label class="form-field full"><span>活动地点<em>*</em></span>
                    <input class="form-control" name="location" maxlength="100" value="${esc(application?.location || '')}" placeholder="如 大学生活动中心 301" required></label>
                <label class="form-field"><span>开始时间<em>*</em></span>
                    <input class="form-control" type="datetime-local" name="startTime" value="${application ? toInputDate(application.startTime) : localValue(tomorrow)}" required></label>
                <label class="form-field"><span>结束时间<em>*</em></span>
                    <input class="form-control" type="datetime-local" name="endTime" value="${application ? toInputDate(application.endTime) : localValue(tomorrowEnd)}" required></label>
                <label class="form-field"><span>预计人数<em>*</em></span>
                    <input class="form-control" type="number" min="1" name="expectedPeople" value="${application?.expectedPeople || 30}" required></label>
                <label class="form-field"><span>预算（元）<em>*</em></span>
                    <input class="form-control" type="number" min="0" step="0.01" name="budget" value="${application?.budget ?? 0}" required></label>
                <label class="form-field full"><span>活动内容<em>*</em></span>
                    <textarea class="form-control" name="content" maxlength="1000" placeholder="说明活动目的、流程、人员安排和安全预案" required>${esc(application?.content || '')}</textarea></label>
            </form>`,
            footer: `<button class="button" type="button" data-cancel>取消</button>
                ${application ? '' : '<button class="button" type="button" data-save-draft>保存草稿</button>'}
                <button class="button button-primary" type="button" data-submit-application>${application ? '保存修改' : '提交审批'}</button>`,
            onMount(element, close) {
                const form = element.querySelector('#applicationForm');
                element.querySelector('[data-cancel]').addEventListener('click', close);
                const collect = () => {
                    const payload = Object.fromEntries(new FormData(form));
                    payload.clubId = Number(payload.clubId);
                    payload.typeId = Number(payload.typeId);
                    payload.expectedPeople = Number(payload.expectedPeople);
                    payload.budget = Number(payload.budget);
                    return payload;
                };
                const submit = async (mode) => {
                    if (!form.reportValidity()) return;
                    const payload = collect();
                    payload.submit = mode === 'submit';
                    const buttons = [...element.querySelectorAll('button')];
                    buttons.forEach((button) => button.disabled = true);
                    try {
                        await api(application ? `/applications/${application.id}` : '/applications', {
                            method: application ? 'PUT' : 'POST',
                            body: JSON.stringify(payload)
                        });
                        toast(application ? '申请内容已保存' : payload.submit ? '申请已提交，等待负责人初审' : '草稿已保存');
                        close();
                        onSaved?.();
                    } catch (error) {
                        toast(error.message, 'error');
                        buttons.forEach((button) => button.disabled = false);
                    }
                };
                element.querySelector('[data-save-draft]')?.addEventListener('click', () => submit('draft'));
                element.querySelector('[data-submit-application]').addEventListener('click', () => submit(application ? 'draft' : 'submit'));
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

async function openApplicationDetail(id, onChanged) {
    try {
        const detail = await api(`/applications/${id}`);
        const app = detail.application;
        const approvals = detail.approvals || [];
        const stageLabels = {LEADER: '社团负责人初审', ADVISOR: '指导教师终审'};
        const decisionLabels = {APPROVED: '通过', REJECTED: '驳回'};
        let files = [];
        if (can('file:list')) {
            try {
                files = (await api(`/files?businessType=application&businessId=${id}&page=1&size=20`)).list || [];
            } catch (ignored) {
            }
        }
        const modal = openModal({
            title: '活动申请详情',
            subtitle: app.applicationNo,
            size: 'modal-xl',
            body: `<div class="detail-summary">
                <div class="detail-main">
                    ${statusBadge(app.status)}
                    <h4>${esc(app.title)}</h4>
                    <p>${esc(app.clubName)} · ${esc(app.typeName)} · 申请人 ${esc(app.applicantName)}</p>
                </div>
                <div class="detail-grid">
                    <div class="detail-item"><span>活动地点</span><b>${esc(app.location)}</b></div>
                    <div class="detail-item"><span>预计人数</span><b>${app.expectedPeople} 人</b></div>
                    <div class="detail-item"><span>开始时间</span><b>${formatDate(app.startTime)}</b></div>
                    <div class="detail-item"><span>结束时间</span><b>${formatDate(app.endTime)}</b></div>
                    <div class="detail-item"><span>活动预算</span><b>¥ ${formatMoney(app.budget)}</b></div>
                    <div class="detail-item"><span>提交时间</span><b>${formatDate(app.submittedAt) || '尚未提交'}</b></div>
                </div>
            </div>
            <div class="content-block"><h5>活动内容</h5><div class="content-text">${esc(app.content)}</div></div>
            <div class="content-block"><h5>审批记录</h5>
                ${approvals.length ? `<div class="timeline">${approvals.map((record) => `<div class="timeline-item ${record.decision === 'REJECTED' ? 'danger' : 'success'}">
                    <div class="timeline-head"><b>${stageLabels[record.stage] || record.stage} · ${esc(record.approverName)}</b><span>${formatDate(record.createdAt)}</span></div>
                    <p>${decisionLabels[record.decision] || esc(record.decision)}${record.comment ? `：${esc(record.comment)}` : ''}</p>
                </div>`).join('')}</div>` : '<div class="content-text text-muted">尚未产生审批记录。</div>'}
            </div>
            <div class="content-block"><h5>附件材料</h5><div id="applicationFiles"></div>
                ${can('file:upload') ? `<input type="file" id="applicationFileInput" hidden accept=".pdf,.doc,.docx,.xls,.xlsx,.png,.jpg,.jpeg,.zip">
                <button class="button button-sm button-soft" type="button" id="uploadApplicationFile" style="margin-top:10px">${icon('upload', 14)}上传附件</button>` : ''}
            </div>`,
            footer: `<button class="button" type="button" data-close>关闭</button>
                ${can('application:edit') && app.status === 'DRAFT' ? '<button class="button" type="button" data-edit>编辑草稿</button>' : ''}
                ${can('application:submit') && app.status === 'DRAFT' ? '<button class="button button-primary" type="button" data-submit>提交审批</button>' : ''}`,
            onMount(element, close) {
                element.querySelector('[data-close]').addEventListener('click', close);
                const drawFiles = () => {
                    const host = element.querySelector('#applicationFiles');
                    host.innerHTML = files.length ? `<div class="table-wrap"><table class="data-table">
                        <thead><tr><th>文件</th><th>大小</th><th>上传人</th><th>时间</th><th style="text-align:right">操作</th></tr></thead>
                        <tbody>${files.map((file) => `<tr>
                            <td><div class="file-name"><span class="file-icon">${icon('file', 15)}</span><span class="cell-main">${esc(file.originalName)}</span></div></td>
                            <td>${fileSize(file.fileSize)}</td><td>${esc(file.uploaderName)}</td><td>${formatDate(file.createdAt)}</td>
                            <td><div class="row-actions" style="justify-content:flex-end">${can('file:download') ? `<button class="link-action" type="button" data-file-download="${file.id}" data-file-name="${esc(file.originalName)}">下载</button>` : ''}</div></td>
                        </tr>`).join('')}</tbody></table></div>` : '<div class="content-text text-muted">暂无附件。</div>';
                    host.querySelectorAll('[data-file-download]').forEach((button) => {
                        button.addEventListener('click', async () => {
                            try {
                                await downloadFile(button.dataset.fileDownload, button.dataset.fileName);
                            } catch (error) {
                                toast(error.message, 'error');
                            }
                        });
                    });
                };
                drawFiles();
                const fileInput = element.querySelector('#applicationFileInput');
                element.querySelector('#uploadApplicationFile')?.addEventListener('click', () => fileInput.click());
                fileInput?.addEventListener('change', async () => {
                    if (!fileInput.files[0]) return;
                    const formData = new FormData();
                    formData.append('file', fileInput.files[0]);
                    formData.append('businessType', 'application');
                    formData.append('businessId', String(app.id));
                    try {
                        const uploaded = await api('/files', {method: 'POST', body: formData});
                        files = [uploaded, ...files];
                        fileInput.value = '';
                        drawFiles();
                        toast('附件已上传');
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
                element.querySelector('[data-submit]')?.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '提交申请', message: '提交后将进入负责人初审，确认继续吗？', confirmText: '提交'})) return;
                    try {
                        await api(`/applications/${app.id}/submit`, {method: 'POST'});
                        toast('申请已提交');
                        close();
                        onChanged?.();
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
                element.querySelector('[data-edit]')?.addEventListener('click', () => {
                    close();
                    openApplicationForm(app, onChanged);
                });
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Approvals ----------
async function renderApprovals(main, seq) {
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="approvalFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索活动名称、编号或社团"></div>
                <button class="button button-sm" type="submit">搜索</button>
                <div class="toolbar-spacer"></div>
                <span id="approvalCount" class="result-count"></span>
                <button class="button button-sm" type="button" data-refresh>${icon('clock', 14)}刷新待办</button>
            </form>
            <div id="approvalTable">${tableSkeleton(5, 6)}</div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#approvalTable');
    const refresh = main.querySelector('[data-refresh]');
    main.querySelector('#approvalFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        load(new FormData(event.currentTarget).get('keyword') || '');
    });
    refresh.addEventListener('click', () => load(main.querySelector('#approvalFilter input').value));

    async function load(keyword = '') {
        try {
            const result = await api(`/approvals/pending?keyword=${encodeURIComponent(keyword)}`);
            if (seq !== state.renderSeq) return;
            updatePendingBadge(result.length);
            main.querySelector('#approvalCount').textContent = `${result.length} 项待处理`;
            if (!result.length) {
                tableHost.innerHTML = emptyState('待办已清空');
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>活动申请</th><th>所属社团</th><th>申请人</th><th>活动时间</th><th>预算 / 人数</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.map((app) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${esc(app.typeName.slice(0, 2))}</span>
                        <div class="title-copy"><b>${esc(app.title)}</b><span>${esc(app.applicationNo)} · 提交于 ${formatDate(app.submittedAt)}</span></div></div></td>
                    <td><span class="cell-main">${esc(app.clubName)}</span><span class="cell-sub">${esc(app.location)}</span></td>
                    <td>${esc(app.applicantName)}</td>
                    <td>${formatDate(app.startTime)}<span class="cell-sub">至 ${formatDate(app.endTime)}</span></td>
                    <td>¥ ${formatMoney(app.budget)}<span class="cell-sub">${app.expectedPeople} 人</span></td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        <button class="link-action" type="button" data-review="${app.id}">查看并审批</button>
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            tableHost.querySelectorAll('[data-review]').forEach((button) => {
                button.addEventListener('click', () => openApprovalDetail(Number(button.dataset.review), () => load(keyword)));
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load('');
}

async function openApprovalDetail(id, onReviewed) {
    try {
        const detail = await api(`/applications/${id}`);
        const app = detail.application;
        const approvals = detail.approvals || [];
        const role = state.session.roles?.includes('CLUB_LEADER') ? 'LEADER' : 'ADVISOR';
        const stageLabel = role === 'LEADER' ? '社团负责人初审' : '指导教师终审';
        const decisionLabels = {APPROVED: '通过', REJECTED: '驳回'};
        openModal({
            title: '审批活动申请',
            subtitle: `${stageLabel} · ${app.applicationNo}`,
            size: 'modal-xl',
            body: `<div class="detail-summary">
                <div class="detail-main">
                    ${statusBadge(app.status)}
                    <h4>${esc(app.title)}</h4>
                    <p>${esc(app.clubName)} · ${esc(app.typeName)} · ${esc(app.applicantName)} 提交</p>
                </div>
                <div class="detail-grid">
                    <div class="detail-item"><span>活动地点</span><b>${esc(app.location)}</b></div>
                    <div class="detail-item"><span>预计人数</span><b>${app.expectedPeople} 人</b></div>
                    <div class="detail-item"><span>开始时间</span><b>${formatDate(app.startTime)}</b></div>
                    <div class="detail-item"><span>结束时间</span><b>${formatDate(app.endTime)}</b></div>
                    <div class="detail-item"><span>活动预算</span><b>¥ ${formatMoney(app.budget)}</b></div>
                    <div class="detail-item"><span>当前环节</span><b>${stageLabel}</b></div>
                </div>
            </div>
            <div class="content-block"><h5>活动内容</h5><div class="content-text">${esc(app.content)}</div></div>
            <div class="content-block"><h5>审批记录</h5>
                ${approvals.length ? `<div class="timeline">${approvals.map((record) => `<div class="timeline-item ${record.decision === 'REJECTED' ? 'danger' : 'success'}">
                    <div class="timeline-head"><b>${record.stage === 'LEADER' ? '负责人初审' : '教师终审'} · ${esc(record.approverName)}</b><span>${formatDate(record.createdAt)}</span></div>
                    <p>${decisionLabels[record.decision] || esc(record.decision)}${record.comment ? `：${esc(record.comment)}` : ''}</p>
                </div>`).join('')}</div>` : '<div class="content-text text-muted">这是第一道审批环节。</div>'}
            </div>
            <div class="review-box">
                <h5>审批意见</h5>
                <textarea id="reviewComment" class="form-control" maxlength="500" placeholder="通过时可选填；驳回时请说明具体原因"></textarea>
                <div class="review-actions">
                    <button class="button button-primary" type="button" data-approve>${icon('check', 15)}通过申请</button>
                    <button class="button button-danger" type="button" data-reject>驳回申请</button>
                </div>
            </div>`,
            footer: `<button class="button" type="button" data-close>取消</button>`,
            onMount(element, close) {
                element.querySelector('[data-close]').addEventListener('click', close);
                const review = async (decision, button) => {
                    const comment = element.querySelector('#reviewComment').value.trim();
                    if (decision === 'REJECTED' && !comment) {
                        toast('驳回申请时必须填写审批意见', 'error');
                        element.querySelector('#reviewComment').focus();
                        return;
                    }
                    if (decision === 'APPROVED' && !await confirmDialog({
                        title: role === 'LEADER' ? '通过初审' : '通过终审',
                        message: role === 'LEADER' ? '通过后将流转给指导教师终审。确认通过吗？' : '终审通过后将生成活动档案，确认通过吗？',
                        confirmText: '通过'
                    })) return;
                    button.disabled = true;
                    try {
                        await api(`/approvals/${app.id}/review`, {
                            method: 'POST',
                            body: JSON.stringify({decision, comment})
                        });
                        toast(decision === 'APPROVED' ? '审批已通过' : '申请已驳回');
                        close();
                        onReviewed?.();
                    } catch (error) {
                        toast(error.message, 'error');
                        button.disabled = false;
                    }
                };
                element.querySelector('[data-approve]').addEventListener('click', (event) => review('APPROVED', event.currentTarget));
                element.querySelector('[data-reject]').addEventListener('click', (event) => review('REJECTED', event.currentTarget));
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Activities ----------
async function renderActivities(main, seq) {
    const filter = {keyword: '', page: 1, size: 10};
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="activityFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索活动名称、社团或申请编号"></div>
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="activityCount" class="result-count"></span>
                <button class="button button-sm" type="button" data-refresh>${icon('clock', 14)}刷新</button>
            </form>
            <div id="activityTable">${tableSkeleton(5, 6)}</div>
            <div id="activityPager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#activityTable');
    const pagerHost = main.querySelector('#activityPager');
    main.querySelector('[data-refresh]').addEventListener('click', () => load(filter.page));
    main.querySelector('#activityFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        filter.keyword = String(new FormData(event.currentTarget).get('keyword') || '').trim();
        load(1);
    });

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            const result = await api(`/activities?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#activityCount').textContent = `共 ${result.total} 份档案`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('暂无活动档案');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>活动档案</th><th>所属社团</th><th>实际时间</th><th>活动总结</th><th>归档人</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((activity) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${icon('calendar', 16)}</span>
                        <div class="title-copy"><b>${esc(activity.activityName)}</b><span>${esc(activity.applicationNo)}</span></div></div></td>
                    <td>${esc(activity.clubName)}</td>
                    <td>${activity.actualStartTime ? formatDate(activity.actualStartTime) : '<span class="text-muted">待补充</span>'}<span class="cell-sub">${activity.actualEndTime ? `至 ${formatDate(activity.actualEndTime)}` : ''}</span></td>
                    <td class="cell-wrap">${activity.summary ? esc(activity.summary) : '<span class="text-muted">尚未填写总结</span>'}</td>
                    <td>${esc(activity.createdByName)}<span class="cell-sub">${formatDate(activity.createdAt, false)}</span></td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        ${can('activity:edit') ? `<button class="link-action" type="button" data-edit-activity="${activity.id}">补充档案</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-edit-activity]').forEach((button) => {
                button.addEventListener('click', () => {
                    const activity = result.list.find((item) => item.id === Number(button.dataset.editActivity));
                    openActivityForm(activity, () => load(filter.page));
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

function openActivityForm(activity, onSaved) {
    openModal({
        title: '补充活动档案',
        subtitle: activity.activityName,
        body: `<form id="activityForm" class="form-grid">
            <label class="form-field"><span>实际开始时间</span>
                <input class="form-control" type="datetime-local" name="actualStartTime" value="${toInputDate(activity.actualStartTime)}"></label>
            <label class="form-field"><span>实际结束时间</span>
                <input class="form-control" type="datetime-local" name="actualEndTime" value="${toInputDate(activity.actualEndTime)}"></label>
            <label class="form-field full"><span>活动总结</span>
                <textarea class="form-control" name="summary" maxlength="500" placeholder="记录活动执行情况、参与人数和成果">${esc(activity.summary || '')}</textarea></label>
        </form>`,
        footer: `<button class="button" type="button" data-cancel>取消</button>
            <button class="button button-primary" type="submit" form="activityForm">保存档案</button>`,
        onMount(element, close) {
            element.querySelector('[data-cancel]').addEventListener('click', close);
            element.querySelector('#activityForm').addEventListener('submit', async (event) => {
                event.preventDefault();
                const submit = element.querySelector('button[type="submit"]');
                submit.disabled = true;
                const payload = Object.fromEntries(new FormData(event.currentTarget));
                try {
                    await api(`/activities/${activity.id}`, {method: 'PUT', body: JSON.stringify(payload)});
                    toast('活动档案已更新');
                    close();
                    onSaved?.();
                } catch (error) {
                    toast(error.message, 'error');
                    submit.disabled = false;
                }
            });
        }
    });
}

// ---------- Stats ----------
async function renderStats(main, seq) {
    let clubOptions = [];
    try {
        clubOptions = await api('/clubs/options');
    } catch (ignored) {
    }
    const now = new Date();
    const defaultYear = now.getFullYear();
    const startDate = `${defaultYear}-01-01`;
    const today = `${defaultYear}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    const filters = {year: defaultYear, from: startDate, to: today, clubId: ''};
    main.innerHTML = `<div class="page">
        <section class="card" style="margin-bottom:18px">
            <form id="statsFilter" class="card-body stats-filters">
                <label class="stats-filter"><span>统计年份</span><select class="field-inline" name="year">${[0, 1, 2].map((offset) => `<option value="${defaultYear - offset}" ${offset === 0 ? 'selected' : ''}>${defaultYear - offset} 年</option>`).join('')}</select></label>
                <label class="stats-filter"><span>审批通过率 · 起</span><input class="field-inline" type="date" name="from" value="${startDate}"></label>
                <label class="stats-filter"><span>审批通过率 · 止</span><input class="field-inline" type="date" name="to" value="${today}"></label>
                <label class="stats-filter"><span>社团范围</span><select class="field-inline" name="clubId"><option value="">全部社团</option>${clubOptions.map((club) => `<option value="${club.id}">${esc(club.name)}</option>`).join('')}</select></label>
                <div class="stats-actions">
                    <button class="button button-sm button-primary" type="submit">应用筛选</button>
                    <button class="button button-sm" type="button" data-print>${icon('download', 14)}打印</button>
                </div>
            </form>
        </section>
        <div id="statsBody">${tableSkeleton(4, 4)}</div>
    </div>`;
    main.querySelector('[data-print]').addEventListener('click', () => window.print());
    main.querySelector('#statsFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filters.year = Number(data.get('year'));
        filters.from = data.get('from');
        filters.to = data.get('to');
        filters.clubId = data.get('clubId');
        load();
    });

    async function load() {
        try {
            const rateQuery = new URLSearchParams();
            if (filters.from) rateQuery.set('from', filters.from);
            if (filters.to) rateQuery.set('to', filters.to);
            if (filters.clubId) rateQuery.set('clubId', filters.clubId);
            const [overview, byClub, monthly, rate] = await Promise.all([
                api('/stats/overview'),
                api('/stats/by-club'),
                api(`/stats/monthly?year=${filters.year}`),
                api(`/stats/approval-rate?${rateQuery}`)
            ]);
            if (seq !== state.renderSeq) return;
            const totalRate = Number(rate.rate || 0);
            const maxClub = Math.max(1, ...byClub.map((item) => Number(item.total || 0)));
            main.querySelector('#statsBody').innerHTML = `
                <div class="kpi-grid">
                    ${[
                        {label: '已提交申请', value: overview.applications, meta: '不含草稿', icon: 'file'},
                        {label: '已通过', value: overview.approved, meta: '终审通过', icon: 'approve'},
                        {label: '进行中', value: overview.pending, meta: '两级审批中', icon: 'clock'},
                        {label: '通过率', value: `${totalRate}%`, meta: `${rate.approved} / ${rate.total}`, icon: 'chart'}
                    ].map((card) => `<article class="card kpi-card">
                        <div class="kpi-top"><span class="kpi-label">${card.label}</span><span class="kpi-icon">${icon(card.icon, 18)}</span></div>
                        <div class="kpi-value">${card.value}</div>
                        <div class="kpi-meta"><span>${card.meta}</span></div>
                    </article>`).join('')}
                </div>
                <div class="stats-grid" style="margin-bottom:18px">
                    <article class="card">
                        <div class="card-head"><div><h3>月度活动申请趋势</h3></div>
                            <div class="chart-legend"><span class="legend-dot"><i></i>申请</span><span class="legend-dot"><i style="background:#2a674d"></i>通过</span></div>
                        </div>
                        <div class="card-body"><div class="chart-box"><canvas id="monthlyChart"></canvas></div></div>
                    </article>
                    <article class="card">
                        <div class="card-head"><div><h3>审批结论分布</h3></div></div>
                        <div class="card-body donut-wrap">
                            <div class="donut" style="background:conic-gradient(#2a674d 0 ${totalRate}%, #e9e4d8 ${totalRate}% 100%)">
                                <div class="donut-value"><b>${totalRate}%</b><span>通过率</span></div>
                            </div>
                            <div class="donut-legend">
                                <div><i style="background:#2a674d"></i><span>审批通过</span><b>${rate.approved}</b></div>
                                <div><i style="background:#a33a31"></i><span>审批驳回</span><b>${rate.rejected}</b></div>
                                <div><i style="background:#e9e4d8"></i><span>样本合计</span><b>${rate.total}</b></div>
                            </div>
                        </div>
                    </article>
                </div>
                <article class="card">
                    <div class="card-head"><div><h3>各社团活动申报对比</h3></div></div>
                    <div class="card-body">
                        ${byClub.length ? `<div class="bar-list">${byClub.map((item) => `<div class="bar-row">
                            <span title="${esc(item.clubName)}">${esc(item.clubName)}</span>
                            <div class="bar-track"><i style="width:${Math.max(4, Number(item.total) / maxClub * 100)}%"></i></div>
                            <b>${item.total}</b>
                        </div>`).join('')}</div>` : emptyState('暂无对比数据')}
                    </div>
                </article>`;
            requestAnimationFrame(() => drawLine(document.getElementById('monthlyChart'), monthly));
        } catch (error) {
            if (seq !== state.renderSeq) return;
            main.querySelector('#statsBody').innerHTML = `<div class="card">${emptyState('统计加载失败', error.message)}</div>`;
            toast(error.message, 'error');
        }
    }

    load();
}

// ---------- Notices ----------
async function renderNotices(main, seq) {
    const manager = can('notice:add');
    const filter = {keyword: '', status: '', page: 1, size: 10};
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="noticeFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索公告标题或内容"></div>
                ${manager ? `<select class="field-inline" name="status"><option value="">全部状态</option><option value="1">已发布</option><option value="0">草稿</option></select>` : ''}
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="noticeCount" class="result-count"></span>
                ${manager ? `<button class="button button-primary button-sm" type="button" data-add-notice>${icon('plus', 14)}新建公告</button>` : ''}
            </form>
            <div id="noticeTable">${tableSkeleton(5, 5)}</div>
            <div id="noticePager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#noticeTable');
    const pagerHost = main.querySelector('#noticePager');
    main.querySelector('[data-add-notice]')?.addEventListener('click', () => openNoticeForm(null, () => load(1)));
    main.querySelector('#noticeFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filter.keyword = String(data.get('keyword') || '').trim();
        filter.status = String(data.get('status') || '');
        load(1);
    });
    main.querySelector('#noticeFilter select')?.addEventListener('change', () => main.querySelector('#noticeFilter').requestSubmit());

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            if (manager && filter.status !== '') params.set('status', filter.status);
            const result = await api(`/notices?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#noticeCount').textContent = `共 ${result.total} 条公告`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('暂无公告');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>公告标题</th><th>发布人</th><th>发布时间</th><th>状态</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((notice) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${icon('bell', 15)}</span>
                        <div class="title-copy"><b>${esc(notice.title)}</b><span>${esc(notice.content.slice(0, 48))}${notice.content.length > 48 ? '…' : ''}</span></div></div></td>
                    <td>${esc(notice.publisherName)}</td>
                    <td>${notice.publishTime ? formatDate(notice.publishTime) : '<span class="text-muted">尚未发布</span>'}</td>
                    <td><span class="status ${notice.status === 1 ? 'status-approved' : 'status-draft'}">${notice.status === 1 ? '已发布' : '草稿'}</span></td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        <button class="link-action" type="button" data-view="${notice.id}">查看</button>
                        ${manager ? `<button class="link-action" type="button" data-edit="${notice.id}">编辑</button>` : ''}
                        ${manager && notice.status === 0 ? `<button class="link-action" type="button" data-publish="${notice.id}">发布</button>` : ''}
                        ${manager ? `<button class="link-action danger" type="button" data-delete="${notice.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-view]').forEach((button) => {
                button.addEventListener('click', () => openNoticeDetail(Number(button.dataset.view), () => load(filter.page)));
            });
            tableHost.querySelectorAll('[data-edit]').forEach((button) => {
                button.addEventListener('click', () => {
                    const notice = result.list.find((item) => item.id === Number(button.dataset.edit));
                    openNoticeForm(notice, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-publish]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '发布公告', message: '发布后全校用户均可查看，确认发布吗？', confirmText: '发布'})) return;
                    try {
                        await api(`/notices/${button.dataset.publish}/publish`, {method: 'PUT'});
                        toast('公告已发布');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '删除公告', message: '删除后无法恢复，确认删除这条公告吗？', confirmText: '删除', danger: true})) return;
                    try {
                        await api(`/notices/${button.dataset.delete}`, {method: 'DELETE'});
                        toast('公告已删除');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

function openNoticeForm(notice, onSaved) {
    const manager = can('notice:add');
    openModal({
        title: notice ? '编辑公告' : '新建公告',
        size: 'modal-lg',
        body: `<form id="noticeForm" class="form-grid one">
            <label class="form-field"><span>公告标题<em>*</em></span>
                <input class="form-control" name="title" maxlength="80" value="${esc(notice?.title || '')}" placeholder="请输入公告标题" required></label>
            <label class="form-field"><span>公告内容<em>*</em></span>
                <textarea class="form-control" name="content" maxlength="1500" style="min-height:220px" placeholder="请输入公告正文" required>${esc(notice?.content || '')}</textarea></label>
        </form>`,
        footer: `<button class="button" type="button" data-cancel>取消</button>
            ${notice ? '' : '<button class="button" type="button" data-draft>保存草稿</button>'}
            <button class="button button-primary" type="button" data-save>${notice ? '保存修改' : '发布公告'}</button>`,
        onMount(element, close) {
            const form = element.querySelector('#noticeForm');
            element.querySelector('[data-cancel]').addEventListener('click', close);
            const save = async (publish, button) => {
                if (!form.reportValidity()) return;
                button.disabled = true;
                const payload = Object.fromEntries(new FormData(form));
                payload.publish = publish;
                try {
                    await api(notice ? `/notices/${notice.id}` : '/notices', {
                        method: notice ? 'PUT' : 'POST',
                        body: JSON.stringify(payload)
                    });
                    toast(publish ? '公告已发布' : '公告草稿已保存');
                    close();
                    onSaved?.();
                } catch (error) {
                    toast(error.message, 'error');
                    button.disabled = false;
                }
            };
            element.querySelector('[data-draft]')?.addEventListener('click', (event) => save(false, event.currentTarget));
            element.querySelector('[data-save]').addEventListener('click', (event) => save(notice ? notice.status === 1 : true, event.currentTarget));
        }
    });
}

async function openNoticeDetail(id, onChanged) {
    try {
        const notice = await api(`/notices/${id}`);
        openModal({
            title: notice.title,
            subtitle: `${notice.publisherName} · ${formatDate(notice.publishTime || notice.createdAt)}`,
            size: 'modal-lg',
            body: `<div class="content-text" style="min-height:180px;font-size:12px">${esc(notice.content)}</div>`,
            footer: `<button class="button" type="button" data-close>关闭</button>
                ${can('notice:edit') ? '<button class="button" type="button" data-edit>编辑</button>' : ''}
                ${can('notice:publish') && notice.status === 0 ? '<button class="button button-primary" type="button" data-publish>发布公告</button>' : ''}`,
            onMount(element, close) {
                element.querySelector('[data-close]').addEventListener('click', close);
                element.querySelector('[data-edit]')?.addEventListener('click', () => {
                    close();
                    openNoticeForm(notice, onChanged);
                });
                element.querySelector('[data-publish]')?.addEventListener('click', async () => {
                    try {
                        await api(`/notices/${notice.id}/publish`, {method: 'PUT'});
                        toast('公告已发布');
                        close();
                        onChanged?.();
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Files ----------
async function renderFiles(main, seq) {
    const filter = {keyword: '', businessType: '', page: 1, size: 10};
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="fileFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索文件名"></div>
                <select class="field-inline" name="businessType">
                    <option value="">全部业务类型</option>
                    ${Object.entries(BUSINESS_LABELS).map(([key, label]) => `<option value="${key}">${label}</option>`).join('')}
                </select>
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="fileCount" class="result-count"></span>
                ${can('file:upload') ? `<button class="button button-primary button-sm" type="button" data-upload>${icon('upload', 14)}上传文件</button>` : ''}
            </form>
            <div id="fileTable">${tableSkeleton(5, 6)}</div>
            <div id="filePager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#fileTable');
    const pagerHost = main.querySelector('#filePager');
    main.querySelector('[data-upload]')?.addEventListener('click', () => openUploadForm(() => load(1)));
    main.querySelector('#fileFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filter.keyword = String(data.get('keyword') || '').trim();
        filter.businessType = String(data.get('businessType') || '');
        load(1);
    });
    main.querySelector('#fileFilter select').addEventListener('change', () => main.querySelector('#fileFilter').requestSubmit());

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            if (filter.businessType) params.set('businessType', filter.businessType);
            const result = await api(`/files?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#fileCount').textContent = `共 ${result.total} 个文件`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('暂无文件');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>文件名称</th><th>业务类型</th><th>大小</th><th>上传人</th><th>上传时间</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((file) => `<tr>
                    <td><div class="file-name"><span class="file-icon">${icon('file', 15)}</span>
                        <div class="title-copy"><b>${esc(file.originalName)}</b><span>${esc(file.fileType || '未知类型')}</span></div></div></td>
                    <td><span class="type-text">${BUSINESS_LABELS[file.businessType] || esc(file.businessType || '其他')}</span>${file.businessId ? `<span class="cell-sub">关联 #${file.businessId}</span>` : ''}</td>
                    <td>${fileSize(file.fileSize)}</td>
                    <td>${esc(file.uploaderName)}</td>
                    <td>${formatDate(file.createdAt)}</td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        ${can('file:download') ? `<button class="link-action" type="button" data-download="${file.id}" data-name="${esc(file.originalName)}">下载</button>` : ''}
                        ${can('file:delete') ? `<button class="link-action danger" type="button" data-delete="${file.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-download]').forEach((button) => {
                button.addEventListener('click', async () => {
                    try {
                        await downloadFile(button.dataset.download, button.dataset.name);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    if (!await confirmDialog({title: '删除文件', message: '文件元数据和物理文件都会被删除，确认继续吗？', confirmText: '删除', danger: true})) return;
                    try {
                        await api(`/files/${button.dataset.delete}`, {method: 'DELETE'});
                        toast('文件已删除');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

function openUploadForm(onUploaded) {
    openModal({
        title: '上传文件',
        subtitle: 'PDF / Word / Excel / 图片 / ZIP，单文件不超过 5MB',
        body: `<form id="uploadForm" class="form-grid">
            <label class="form-field full"><span>选择文件<em>*</em></span>
                <label class="upload-drop" style="width:100%">
                    <input type="file" name="file" hidden accept=".pdf,.doc,.docx,.xls,.xlsx,.png,.jpg,.jpeg,.zip" required>
                    ${icon('upload', 25)}
                    <b id="uploadFileName">点击选择文件</b>
                </label></label>
            <label class="form-field"><span>关联业务</span>
                <select class="form-control" name="businessType">
                    <option value="other">其他</option>
                    <option value="application">活动申请</option>
                    <option value="activity">活动档案</option>
                    <option value="notice">公告通知</option>
                </select></label>
            <label class="form-field"><span>关联记录 ID</span>
                <input class="form-control" type="number" min="1" name="businessId" placeholder="选填，如申请编号对应 ID"></label>
        </form>`,
        footer: `<button class="button" type="button" data-cancel>取消</button>
            <button class="button button-primary" type="button" data-confirm-upload>${icon('upload', 14)}开始上传</button>`,
        onMount(element, close) {
            const form = element.querySelector('#uploadForm');
            const input = form.querySelector('input[type="file"]');
            element.querySelector('[data-cancel]').addEventListener('click', close);
            input.addEventListener('change', () => {
                element.querySelector('#uploadFileName').textContent = input.files[0]?.name || '点击选择文件';
            });
            element.querySelector('[data-confirm-upload]').addEventListener('click', async (event) => {
                if (!form.reportValidity()) return;
                const button = event.currentTarget;
                button.disabled = true;
                const data = new FormData();
                data.append('file', input.files[0]);
                data.append('businessType', form.elements.businessType.value);
                if (form.elements.businessId.value) data.append('businessId', form.elements.businessId.value);
                try {
                    await api('/files', {method: 'POST', body: data});
                    toast('文件上传成功');
                    close();
                    onUploaded?.();
                } catch (error) {
                    toast(error.message, 'error');
                    button.disabled = false;
                }
            });
        }
    });
}

// ---------- Profile ----------
async function renderProfile(main, seq) {
    main.innerHTML = `<div class="page">
        <div class="card" style="padding:22px">${tableSkeleton(4, 4)}</div>
    </div>`;
    const user = await api('/profile');
    if (seq !== state.renderSeq) return;
    const roles = state.session.roles || [];
    main.innerHTML = `<div class="page">
        <div class="profile-layout">
            <aside class="card profile-card">
                <div class="profile-avatar">${esc((user.realName || user.username).slice(0, 1))}</div>
                <h3>${esc(user.realName)}</h3>
                <p>@${esc(user.username)}</p>
                <div class="role-list">${roles.map((role) => `<span class="role-chip">${roleName(role)}</span>`).join('')}</div>
                <div class="profile-meta">
                    <div><span>学号 / 工号</span><b>${esc(user.studentNo || '—')}</b></div>
                    <div><span>手机</span><b>${esc(user.phone || '—')}</b></div>
                    <div><span>邮箱</span><b>${esc(user.email || '—')}</b></div>
                    <div><span>账号状态</span><b>${user.status === 1 ? '正常' : '已停用'}</b></div>
                </div>
            </aside>
            <div style="display:flex;flex-direction:column;gap:18px">
                <section class="card profile-form">
                    <h3>基本资料</h3>
                    <form id="profileForm" class="form-grid">
                        <label class="form-field"><span>账号</span><input class="form-control" value="${esc(user.username)}" disabled></label>
                        <label class="form-field"><span>姓名<em>*</em></span><input class="form-control" name="realName" value="${esc(user.realName)}" required></label>
                        <label class="form-field"><span>手机</span><input class="form-control" name="phone" value="${esc(user.phone || '')}"></label>
                        <label class="form-field"><span>邮箱</span><input class="form-control" type="email" name="email" value="${esc(user.email || '')}"></label>
                        <div class="form-actions full"><button class="button button-primary" type="submit">保存资料</button></div>
                    </form>
                </section>
                <section class="card profile-form">
                    <h3>修改密码</h3>
                    <form id="passwordForm" class="form-grid">
                        <label class="form-field full"><span>原密码<em>*</em></span><input class="form-control" type="password" name="oldPassword" autocomplete="current-password" required></label>
                        <label class="form-field"><span>新密码<em>*</em></span><input class="form-control" type="password" name="newPassword" minlength="6" autocomplete="new-password" required></label>
                        <label class="form-field"><span>确认新密码<em>*</em></span><input class="form-control" type="password" name="confirmPassword" minlength="6" autocomplete="new-password" required></label>
                        <div class="form-actions full"><button class="button button-primary" type="submit">更新密码</button></div>
                    </form>
                </section>
            </div>
        </div>
    </div>`;
    main.querySelector('#profileForm').addEventListener('submit', async (event) => {
        event.preventDefault();
        const button = event.currentTarget.querySelector('button[type="submit"]');
        button.disabled = true;
        try {
            const payload = Object.fromEntries(new FormData(event.currentTarget));
            await api('/profile', {method: 'PUT', body: JSON.stringify(payload)});
            toast('个人资料已保存');
            await refreshSession();
            renderProfile(main, ++state.renderSeq);
        } catch (error) {
            toast(error.message, 'error');
            button.disabled = false;
        }
    });
    main.querySelector('#passwordForm').addEventListener('submit', async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const data = Object.fromEntries(new FormData(form));
        if (data.newPassword !== data.confirmPassword) {
            toast('两次输入的新密码不一致', 'error');
            return;
        }
        const button = form.querySelector('button[type="submit"]');
        button.disabled = true;
        try {
            await api('/auth/password', {
                method: 'POST',
                body: JSON.stringify({oldPassword: data.oldPassword, newPassword: data.newPassword})
            });
            toast('密码已更新');
            form.reset();
            button.disabled = false;
        } catch (error) {
            toast(error.message, 'error');
            button.disabled = false;
        }
    });
}

// ---------- Users ----------
async function renderUsers(main, seq) {
    const filter = {keyword: '', status: '', page: 1, size: 10};
    let roles = [];
    try {
        roles = await api('/roles');
    } catch (ignored) {
    }
    main.innerHTML = `<div class="page">
        <section class="card">
            <form id="userFilter" class="toolbar">
                <div class="search-box">${icon('search')}<input name="keyword" placeholder="搜索账号、姓名或学号"></div>
                <select class="field-inline" name="status"><option value="">全部状态</option><option value="1">正常</option><option value="0">已停用</option></select>
                <button class="button button-sm" type="submit">筛选</button>
                <div class="toolbar-spacer"></div>
                <span id="userCount" class="result-count"></span>
                ${can('system:user:add') ? `<button class="button button-primary button-sm" type="button" data-add-user>${icon('plus', 14)}新增用户</button>` : ''}
            </form>
            <div id="userTable">${tableSkeleton(6, 6)}</div>
            <div id="userPager"></div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#userTable');
    const pagerHost = main.querySelector('#userPager');
    main.querySelector('[data-add-user]')?.addEventListener('click', () => openUserForm(null, roles, () => load(1)));
    main.querySelector('#userFilter').addEventListener('submit', (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        filter.keyword = String(data.get('keyword') || '').trim();
        filter.status = String(data.get('status') || '');
        load(1);
    });
    main.querySelector('#userFilter select').addEventListener('change', () => main.querySelector('#userFilter').requestSubmit());

    async function load(page = 1) {
        try {
            const params = new URLSearchParams({page, size: filter.size});
            if (filter.keyword) params.set('keyword', filter.keyword);
            if (filter.status !== '') params.set('status', filter.status);
            const result = await api(`/users?${params}`);
            if (seq !== state.renderSeq) return;
            filter.page = page;
            main.querySelector('#userCount').textContent = `共 ${result.total} 个账号`;
            if (!result.list.length) {
                tableHost.innerHTML = emptyState('没有找到用户');
                pagerHost.innerHTML = '';
                return;
            }
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>用户</th><th>角色</th><th>联系方式</th><th>状态</th><th>创建时间</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${result.list.map((user) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${esc(user.realName.slice(0, 1))}</span>
                        <div class="title-copy"><b>${esc(user.realName)}</b><span>@${esc(user.username)}${user.studentNo ? ` · ${esc(user.studentNo)}` : ''}</span></div></div></td>
                    <td>${user.roleNames.length ? user.roleNames.map((name) => `<span class="role-chip">${esc(name)}</span>`).join(' ') : '<span class="text-muted">未分配</span>'}</td>
                    <td>${esc(user.phone || '—')}<span class="cell-sub">${esc(user.email || '')}</span></td>
                    <td>${statusChip(user.status === 1)}</td>
                    <td>${formatDate(user.createdAt, false)}</td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        ${can('system:user:assign') ? `<button class="link-action" type="button" data-roles="${user.id}">角色</button>` : ''}
                        ${can('system:user:edit') ? `<button class="link-action" type="button" data-edit="${user.id}">编辑</button>` : ''}
                        ${can('system:user:status') ? `<button class="link-action ${user.status === 1 ? 'danger' : ''}" type="button" data-status="${user.id}" data-active="${user.status}">${user.status === 1 ? '停用' : '启用'}</button>` : ''}
                        ${can('system:user:delete') ? `<button class="link-action danger" type="button" data-delete="${user.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            pagerHost.innerHTML = paginationHtml(result.total, page, filter.size);
            bindPager(pagerHost, (next) => load(next));
            tableHost.querySelectorAll('[data-edit]').forEach((button) => {
                button.addEventListener('click', () => {
                    const user = result.list.find((item) => item.id === Number(button.dataset.edit));
                    openUserForm(user, roles, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-roles]').forEach((button) => {
                button.addEventListener('click', () => {
                    const user = result.list.find((item) => item.id === Number(button.dataset.roles));
                    openRoleAssign(user, roles, () => load(filter.page));
                });
            });
            tableHost.querySelectorAll('[data-status]').forEach((button) => {
                button.addEventListener('click', async () => {
                    const user = result.list.find((item) => item.id === Number(button.dataset.status));
                    const next = user.status === 1 ? 0 : 1;
                    if (!await confirmDialog({
                        title: next === 1 ? '启用账号' : '停用账号',
                        message: next === 1 ? `确定启用 ${user.realName} 的账号吗？` : `停用后 ${user.realName} 将无法登录，确认继续吗？`,
                        confirmText: next === 1 ? '启用' : '停用',
                        danger: next === 0
                    })) return;
                    try {
                        await api(`/users/${user.id}/status`, {method: 'PUT', body: JSON.stringify({status: next})});
                        toast(next === 1 ? '账号已启用' : '账号已停用');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    const user = result.list.find((item) => item.id === Number(button.dataset.delete));
                    if (!await confirmDialog({title: '删除用户', message: `确定删除 ${user.realName}（${user.username}）吗？已有业务数据时系统会阻止删除。`, confirmText: '删除', danger: true})) return;
                    try {
                        await api(`/users/${user.id}`, {method: 'DELETE'});
                        toast('用户已删除');
                        load(filter.page);
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load(1);
}

function openUserForm(user, roles, onSaved) {
    const editing = Boolean(user);
    openModal({
        title: editing ? '编辑用户' : '新增用户',
        size: 'modal-lg',
        body: `<form id="userForm" class="form-grid">
            <label class="form-field"><span>登录账号<em>*</em></span>
                <input class="form-control" name="username" value="${esc(user?.username || '')}" ${editing ? 'disabled' : 'required'} maxlength="30" placeholder="4-30 位字母、数字或下划线"></label>
            ${editing ? '' : `<label class="form-field"><span>初始密码<em>*</em></span><input class="form-control" type="password" name="password" minlength="6" required placeholder="至少 6 位"></label>`}
            <label class="form-field"><span>姓名<em>*</em></span>
                <input class="form-control" name="realName" value="${esc(user?.realName || '')}" required maxlength="30"></label>
            <label class="form-field"><span>学号 / 工号</span>
                <input class="form-control" name="studentNo" value="${esc(user?.studentNo || '')}" maxlength="20"></label>
            <label class="form-field"><span>手机号</span>
                <input class="form-control" name="phone" value="${esc(user?.phone || '')}" maxlength="20"></label>
            <label class="form-field"><span>邮箱</span>
                <input class="form-control" type="email" name="email" value="${esc(user?.email || '')}" maxlength="80"></label>
            <label class="form-field"><span>账号状态</span>
                <select class="form-control" name="status"><option value="1" ${user?.status !== 0 ? 'selected' : ''}>正常</option><option value="0" ${user?.status === 0 ? 'selected' : ''}>停用</option></select></label>
            ${editing ? '' : `<div class="form-field full"><span>分配角色<em>*</em></span>
                <div class="checkbox-grid">${roles.map((role) => `<label class="check-card"><input type="checkbox" name="roleIds" value="${role.id}"><span>${esc(role.roleName)}<br><small class="check-meta">${esc(role.roleCode)}</small></span></label>`).join('')}</div></div>`}
        </form>`,
        footer: `<button class="button" type="button" data-cancel>取消</button>
            <button class="button button-primary" type="submit" form="userForm">${editing ? '保存修改' : '创建账号'}</button>`,
        onMount(element, close) {
            element.querySelector('[data-cancel]').addEventListener('click', close);
            element.querySelector('#userForm').addEventListener('submit', async (event) => {
                event.preventDefault();
                const form = event.currentTarget;
                if (!form.reportValidity()) return;
                const data = new FormData(form);
                const payload = {
                    realName: data.get('realName'),
                    studentNo: data.get('studentNo'),
                    phone: data.get('phone'),
                    email: data.get('email'),
                    status: Number(data.get('status'))
                };
                if (!editing) {
                    payload.username = data.get('username');
                    payload.password = data.get('password');
                    payload.roleIds = [...form.querySelectorAll('input[name="roleIds"]:checked')].map((input) => Number(input.value));
                    if (!payload.roleIds.length) {
                        toast('请至少选择一个角色', 'error');
                        return;
                    }
                }
                const button = element.querySelector('button[type="submit"]');
                button.disabled = true;
                try {
                    await api(editing ? `/users/${user.id}` : '/users', {
                        method: editing ? 'PUT' : 'POST',
                        body: JSON.stringify(payload)
                    });
                    toast(editing ? '用户信息已更新' : '用户已创建');
                    close();
                    onSaved?.();
                } catch (error) {
                    toast(error.message, 'error');
                    button.disabled = false;
                }
            });
        }
    });
}

async function openRoleAssign(user, roles, onSaved) {
    try {
        const selected = await api(`/users/${user.id}/roles`);
        openModal({
            title: `分配角色 · ${user.realName}`,
            body: `<div class="checkbox-grid">
                ${roles.map((role) => `<label class="check-card"><input type="checkbox" value="${role.id}" ${selected.includes(role.id) ? 'checked' : ''}><span>${esc(role.roleName)}<br><small class="check-meta">${esc(role.roleCode)}</small></span></label>`).join('')}
            </div>`,
            footer: `<button class="button" type="button" data-cancel>取消</button>
                <button class="button button-primary" type="button" data-save>保存角色</button>`,
            onMount(element, close) {
                element.querySelector('[data-cancel]').addEventListener('click', close);
                element.querySelector('[data-save]').addEventListener('click', async (event) => {
                    const roleIds = [...element.querySelectorAll('input[type="checkbox"]:checked')].map((input) => Number(input.value));
                    if (!roleIds.length) {
                        toast('请至少选择一个角色', 'error');
                        return;
                    }
                    event.currentTarget.disabled = true;
                    try {
                        await api(`/users/${user.id}/roles`, {method: 'PUT', body: JSON.stringify({roleIds})});
                        toast('角色分配已保存');
                        close();
                        onSaved?.();
                    } catch (error) {
                        toast(error.message, 'error');
                        event.currentTarget.disabled = false;
                    }
                });
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Roles ----------
async function renderRoles(main, seq) {
    main.innerHTML = `<div class="page">
        <section class="card">
            <div class="toolbar">
                <div class="toolbar-spacer"></div>
                <button class="button button-sm" type="button" data-refresh>${icon('clock', 14)}刷新</button>
                ${can('system:role:add') ? `<button class="button button-primary button-sm" type="button" data-add-role>${icon('plus', 14)}新增角色</button>` : ''}
            </div>
            <div id="roleTable">${tableSkeleton(5, 5)}</div>
        </section>
    </div>`;
    const tableHost = main.querySelector('#roleTable');
    main.querySelector('[data-refresh]').addEventListener('click', load);
    main.querySelector('[data-add-role]')?.addEventListener('click', () => openRoleForm(null, load));

    async function load() {
        try {
            const roles = await api('/roles');
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = `<div class="table-wrap"><table class="data-table">
                <thead><tr><th>角色</th><th>角色编码</th><th>说明</th><th>用户数</th><th>状态</th><th style="text-align:right">操作</th></tr></thead>
                <tbody>${roles.map((role) => `<tr>
                    <td><div class="cell-title"><span class="title-index">${icon('shield', 15)}</span><div class="title-copy"><b>${esc(role.roleName)}</b><span>创建于 ${formatDate(role.createdAt, false)}</span></div></div></td>
                    <td><code>${esc(role.roleCode)}</code></td>
                    <td style="max-width:260px;white-space:normal">${esc(role.remark || '—')}</td>
                    <td>${role.userCount} 人</td>
                    <td>${statusChip(role.status === 1)}</td>
                    <td><div class="row-actions" style="justify-content:flex-end">
                        <button class="link-action" type="button" data-permissions="${role.id}" ${role.roleCode === 'ADMIN' ? 'disabled title="管理员默认拥有全部权限"' : ''}>分配权限</button>
                        ${can('system:role:edit') ? `<button class="link-action" type="button" data-edit="${role.id}">编辑</button>` : ''}
                        ${can('system:role:delete') ? `<button class="link-action danger" type="button" data-delete="${role.id}">删除</button>` : ''}
                    </div></td>
                </tr>`).join('')}</tbody>
            </table></div>`;
            tableHost.querySelectorAll('[data-permissions]').forEach((button) => {
                button.addEventListener('click', () => {
                    const role = roles.find((item) => item.id === Number(button.dataset.permissions));
                    openPermissionEditor(role, load);
                });
            });
            tableHost.querySelectorAll('[data-edit]').forEach((button) => {
                button.addEventListener('click', () => {
                    const role = roles.find((item) => item.id === Number(button.dataset.edit));
                    openRoleForm(role, load);
                });
            });
            tableHost.querySelectorAll('[data-delete]').forEach((button) => {
                button.addEventListener('click', async () => {
                    const role = roles.find((item) => item.id === Number(button.dataset.delete));
                    if (!await confirmDialog({title: '删除角色', message: `确定删除角色“${role.roleName}”吗？仍有用户使用时系统会阻止删除。`, confirmText: '删除', danger: true})) return;
                    try {
                        await api(`/roles/${role.id}`, {method: 'DELETE'});
                        toast('角色已删除');
                        load();
                    } catch (error) {
                        toast(error.message, 'error');
                    }
                });
            });
        } catch (error) {
            if (seq !== state.renderSeq) return;
            tableHost.innerHTML = emptyState('加载失败', error.message);
            toast(error.message, 'error');
        }
    }

    load();
}

function openRoleForm(role, onSaved) {
    const editing = Boolean(role);
    openModal({
        title: editing ? '编辑角色' : '新增角色',
        body: `<form id="roleForm" class="form-grid">
            <label class="form-field"><span>角色编码<em>*</em></span>
                <input class="form-control" name="roleCode" value="${esc(role?.roleCode || '')}" ${editing ? 'disabled' : 'required'} maxlength="30" placeholder="如 EVENT_REVIEWER"></label>
            <label class="form-field"><span>角色名称<em>*</em></span>
                <input class="form-control" name="roleName" value="${esc(role?.roleName || '')}" required maxlength="30"></label>
            <label class="form-field"><span>状态</span>
                <select class="form-control" name="status"><option value="1" ${role?.status !== 0 ? 'selected' : ''}>启用</option><option value="0" ${role?.status === 0 ? 'selected' : ''}>停用</option></select></label>
            <label class="form-field full"><span>说明</span>
                <textarea class="form-control" name="remark" maxlength="200" style="min-height:80px">${esc(role?.remark || '')}</textarea></label>
        </form>`,
        footer: `<button class="button" type="button" data-cancel>取消</button>
            <button class="button button-primary" type="submit" form="roleForm">保存角色</button>`,
        onMount(element, close) {
            element.querySelector('[data-cancel]').addEventListener('click', close);
            element.querySelector('#roleForm').addEventListener('submit', async (event) => {
                event.preventDefault();
                const form = event.currentTarget;
                const payload = Object.fromEntries(new FormData(form));
                payload.status = Number(payload.status);
                const button = element.querySelector('button[type="submit"]');
                button.disabled = true;
                try {
                    await api(editing ? `/roles/${role.id}` : '/roles', {
                        method: editing ? 'PUT' : 'POST',
                        body: JSON.stringify(payload)
                    });
                    toast(editing ? '角色已更新' : '角色已创建');
                    close();
                    onSaved?.();
                } catch (error) {
                    toast(error.message, 'error');
                    button.disabled = false;
                }
            });
        }
    });
}

async function openPermissionEditor(role, onSaved) {
    try {
        const [menus, selected] = await Promise.all([api('/menus'), api(`/roles/${role.id}/menus`)]);
        const selectedSet = new Set(selected);
        const renderNode = (menu) => {
            const children = menu.children || [];
            if (children.length) {
                return `<div class="permission-group">
                    <label class="permission-parent"><input type="checkbox" value="${menu.id}" ${selectedSet.has(menu.id) ? 'checked' : ''}><span>${esc(menu.menuName)}</span><small class="permission-code">${esc(menu.permission || '菜单组')}</small></label>
                    <div class="permission-children">${children.map(renderLeaf).join('')}</div>
                </div>`;
            }
            return `<div class="permission-group"><label class="permission-parent"><input type="checkbox" value="${menu.id}" ${selectedSet.has(menu.id) ? 'checked' : ''}><span>${esc(menu.menuName)}</span><small class="permission-code">${esc(menu.permission || '')}</small></label></div>`;
        };
        const renderLeaf = (menu) => {
            const children = menu.children || [];
            if (children.length) {
                return `<label class="permission-leaf-heading"><input type="checkbox" value="${menu.id}" ${selectedSet.has(menu.id) ? 'checked' : ''}>${esc(menu.menuName)}</label>${children.map((child) => `<label><input type="checkbox" value="${child.id}" ${selectedSet.has(child.id) ? 'checked' : ''}>${esc(child.menuName)}</label>`).join('')}`;
            }
            return `<label><input type="checkbox" value="${menu.id}" ${selectedSet.has(menu.id) ? 'checked' : ''}>${esc(menu.menuName)}</label>`;
        };
        openModal({
            title: `分配权限 · ${role.roleName}`,
            size: 'modal-lg',
            body: `<div class="permission-tree">${menus.map(renderNode).join('')}</div>`,
            footer: `<span class="result-count" style="margin-right:auto">角色编码 ${esc(role.roleCode)}</span>
                <button class="button" type="button" data-cancel>取消</button>
                <button class="button button-primary" type="button" data-save>保存权限</button>`,
            onMount(element, close) {
                element.querySelector('[data-cancel]').addEventListener('click', close);
                element.querySelector('[data-save]').addEventListener('click', async (event) => {
                    const menuIds = [...element.querySelectorAll('input[type="checkbox"]:checked')].map((input) => Number(input.value));
                    event.currentTarget.disabled = true;
                    try {
                        await api(`/roles/${role.id}/menus`, {method: 'PUT', body: JSON.stringify({menuIds})});
                        toast('角色权限已保存');
                        close();
                        onSaved?.();
                    } catch (error) {
                        toast(error.message, 'error');
                        event.currentTarget.disabled = false;
                    }
                });
            }
        });
    } catch (error) {
        toast(error.message, 'error');
    }
}

// ---------- Menus ----------
async function renderMenus(main, seq) {
    main.innerHTML = `<div class="page">
        <section class="card">
            <div id="menuTable">${tableSkeleton(8, 4)}</div>
        </section>
    </div>`;
    try {
        const tree = await api('/menus');
        if (seq !== state.renderSeq) return;
        const rows = [];
        const walk = (menus, depth = 0) => {
            menus.forEach((menu) => {
                rows.push({menu, depth});
                if (menu.children?.length) walk(menu.children, depth + 1);
            });
        };
        walk(tree);
        main.querySelector('#menuTable').innerHTML = `<div class="table-wrap"><table class="data-table menu-tree-table">
            <thead><tr><th>菜单名称</th><th>类型</th><th>路由</th><th>权限标识</th><th>排序</th></tr></thead>
            <tbody>${rows.map(({menu, depth}) => `<tr>
                <td><div class="tree-name" style="padding-left:${depth * 20}px">${depth ? '<span class="tree-indent"></span>' : ''}<span class="cell-main">${esc(menu.menuName)}</span></div></td>
                <td><span class="menu-type">${menu.menuType === 'M' ? '菜单' : '按钮'}</span></td>
                <td>${menu.path ? `<code>${esc(menu.path)}</code>` : '—'}</td>
                <td>${menu.permission ? `<code>${esc(menu.permission)}</code>` : '—'}</td>
                <td>${menu.sortNo}</td>
            </tr>`).join('')}</tbody>
        </table></div>`;
    } catch (error) {
        if (seq !== state.renderSeq) return;
        main.querySelector('#menuTable').innerHTML = emptyState('加载失败', error.message);
        toast(error.message, 'error');
    }
}

// ===== PAGE_MODULES =====

initApp();

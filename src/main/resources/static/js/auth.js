// ==================== 角色菜单配置（按项目文档要求） ====================

const ROLE_MENUS = {
    ADMIN: {
        name: '系统管理员',
        badgeClass: 'role-admin',
        menu: [
            { id: 'dashboard', icon: 'ri-dashboard-line', title: '控制台', url: '/dashboard.html' },
            { id: 'lab-manage', icon: 'ri-building-line', title: '实验室管理', url: '/lab/list.html' },
            { id: 'equipment', icon: 'ri-tools-line', title: '设备管理', url: '/equipment/list.html' },
            { id: 'equipment-repair', icon: 'ri-alert-line', title: '设备报修', url: '/equipment/repair.html' },
            { id: 'reservation-review', icon: 'ri-shield-check-line', title: '预约审核', url: '/reservation/review.html' },
            { id: 'users', icon: 'ri-user-settings-line', title: '用户管理', url: '/dashboard.html', section: 'users' },
            { id: 'profile', icon: 'ri-settings-3-line', title: '个人设置', url: '/dashboard.html', section: 'profile' }
        ],
        dashboardSections: ['dashboard', 'users', 'profile']
    },
    LAB_ADMIN: {
        name: '实验室管理员',
        badgeClass: 'role-lab-admin',
        menu: [
            { id: 'dashboard', icon: 'ri-dashboard-line', title: '控制台', url: '/dashboard.html' },
            { id: 'lab-manage', icon: 'ri-building-line', title: '实验室管理', url: '/lab/list.html' },
            { id: 'equipment', icon: 'ri-tools-line', title: '设备管理', url: '/equipment/list.html' },
            { id: 'equipment-repair', icon: 'ri-alert-line', title: '设备报修', url: '/equipment/repair.html' },
            { id: 'reservation-review', icon: 'ri-shield-check-line', title: '预约审核', url: '/reservation/review.html' },
            { id: 'profile', icon: 'ri-settings-3-line', title: '个人设置', url: '/dashboard.html', section: 'profile' }
        ],
        dashboardSections: ['dashboard', 'profile']
    },
    TEACHER: {
        name: '教师',
        badgeClass: 'role-teacher',
        menu: [
            { id: 'dashboard', icon: 'ri-dashboard-line', title: '控制台', url: '/dashboard.html' },
            { id: 'lab-list', icon: 'ri-building-line', title: '实验室列表', url: '/lab/list.html' },
            { id: 'equipment-list', icon: 'ri-tools-line', title: '设备列表', url: '/equipment/list.html' },
            { id: 'reservation-book', icon: 'ri-calendar-check-line', title: '预约实验室', url: '/reservation/book.html' },
            { id: 'my-reservation', icon: 'ri-file-list-line', title: '我的预约', url: '/reservation/my.html' },
            { id: 'equipment-repair', icon: 'ri-alert-line', title: '设备报修', url: '/equipment/repair.html' },
            { id: 'profile', icon: 'ri-settings-3-line', title: '个人设置', url: '/dashboard.html', section: 'profile' }
        ],
        dashboardSections: ['dashboard', 'profile']
    },
    STUDENT: {
        name: '学生',
        badgeClass: 'role-student',
        menu: [
            { id: 'dashboard', icon: 'ri-dashboard-line', title: '控制台', url: '/dashboard.html' },
            { id: 'lab-list', icon: 'ri-building-line', title: '实验室列表', url: '/lab/list.html' },
            { id: 'equipment-list', icon: 'ri-tools-line', title: '设备列表', url: '/equipment/list.html' },
            { id: 'reservation-book', icon: 'ri-calendar-check-line', title: '预约实验室', url: '/reservation/book.html' },
            { id: 'my-reservation', icon: 'ri-file-list-line', title: '我的预约', url: '/reservation/my.html' },
            { id: 'equipment-repair', icon: 'ri-alert-line', title: '设备报修', url: '/equipment/repair.html' },
            { id: 'profile', icon: 'ri-settings-3-line', title: '个人设置', url: '/dashboard.html', section: 'profile' }
        ],
        dashboardSections: ['dashboard', 'profile']
    },
    REPAIR: {
        name: '维修人员',
        badgeClass: 'role-repair',
        menu: [
            { id: 'dashboard', icon: 'ri-dashboard-line', title: '控制台', url: '/dashboard.html' },
            { id: 'equipment-repair', icon: 'ri-alert-line', title: '维修任务', url: '/equipment/repair.html' },
            { id: 'profile', icon: 'ri-settings-3-line', title: '个人设置', url: '/dashboard.html', section: 'profile' }
        ],
        dashboardSections: ['dashboard', 'profile']
    }
};

// ==================== 页面权限配置 ====================

const PAGE_PERMISSIONS = {
    '/dashboard.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT', 'REPAIR'],
    '/lab/list.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT'],
    '/lab/detail.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT'],
    '/equipment/list.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT'],
    '/equipment/detail.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT'],
    '/equipment/repair.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT', 'REPAIR'],
    '/reservation/book.html': ['TEACHER', 'STUDENT'],
    '/reservation/my.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT'],
    '/reservation/review.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER'],
    '/login.html': ['ADMIN', 'LAB_ADMIN', 'TEACHER', 'STUDENT', 'REPAIR']
};

// ==================== JWT 工具函数 ====================

function parseJwt(token) {
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(
            atob(base64).split('').map(function(c) {
                return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join('')
        );
        return JSON.parse(jsonPayload);
    } catch (e) {
        console.error('JWT解析失败:', e);
        return null;
    }
}

function getCurrentUser() {
    const token = localStorage.getItem('token');
    if (!token) return null;
    const payload = parseJwt(token);
    if (!payload) return null;
    if (payload.exp && payload.exp * 1000 < Date.now()) {
        console.warn('Token已过期');
        return null;
    }
    return {
        userId: payload.sub || payload.userId || payload.id,
        username: payload.username || payload.sub,
        role: payload.role || payload.authorities,
        realName: payload.realName || payload.name,
        exp: payload.exp
    };
}

function getCurrentRole() {
    const user = getCurrentUser();
    return user ? user.role : null;
}

function hasRole(role) {
    return getCurrentRole() === role;
}

function hasAnyRole(roles) {
    const currentRole = getCurrentRole();
    return roles.includes(currentRole);
}

function isAuthenticated() {
    return getCurrentUser() !== null;
}

// ==================== 菜单渲染 ====================

function renderSidebarMenu() {
    const role = getCurrentRole();
    const menuConfig = ROLE_MENUS[role];
    if (!menuConfig) {
        console.error('未知角色:', role);
        return;
    }

    // 兼容两种选择器：#navMenu（dashboard）或 .nav-menu（其他页面）
    const navMenu = document.getElementById('navMenu') || document.querySelector('ul.nav-menu');
    if (!navMenu) return;

    // 清空原有内容（覆盖硬编码的菜单项）
    navMenu.innerHTML = '';

    const currentPath = window.location.pathname;

    menuConfig.menu.forEach(item => {
        const li = document.createElement('li');
        const a = document.createElement('a');

        // 高亮规则：URL 完全匹配，或当前路径是该项 URL 的子路径
        // 例：/lab/detail.html 会高亮 url='/lab/list.html' 的项
        // 例：/equipment/repair.html 只高亮 url='/equipment/repair.html'，不会误高亮 equipment
        let isActive = currentPath === item.url;
        if (!isActive && item.url !== '/dashboard.html' && currentPath.endsWith('.html')) {
            const itemBase = item.url.substring(0, item.url.lastIndexOf('/'));
            // 仅当 itemBase 非根且与当前路径同模块才视为高亮
            if (itemBase && currentPath.startsWith(itemBase + '/')) {
                // 排除兄弟子页（如 equipment 与 equipment-repair 在同一模块）
                // 若 item.url 自身就是某个具体子页，而当前路径是另一具体子页，则不高亮
                const currentDir = currentPath.substring(0, currentPath.lastIndexOf('/'));
                if (currentDir === itemBase) isActive = true;
            }
        }

        if (isActive) {
            a.classList.add('active');
        }

        if (item.section) {
            // 始终以 URL 形式带 section 参数，跨页面跳转也能定位
            a.setAttribute('href', item.url + '?section=' + item.section);
            a.onclick = function(e) {
                if (window.location.pathname === '/dashboard.html' && typeof showSection === 'function') {
                    e.preventDefault();
                    showSection(item.section);
                }
            };
        } else {
            a.setAttribute('href', item.url);
        }

        a.innerHTML = '<i class="' + item.icon + '"></i> ' + item.title;
        li.appendChild(a);
        navMenu.appendChild(li);
    });
}

// ==================== 页面访问控制 ====================

function checkPagePermission() {
    const currentPath = window.location.pathname;
    const role = getCurrentRole();

    if (currentPath.startsWith('/css/') ||
        currentPath.startsWith('/js/') ||
        currentPath.startsWith('/images/') ||
        currentPath.startsWith('/static/')) {
        return true;
    }

    if (!role) {
        window.location.href = '/login.html';
        return false;
    }

    const allowedRoles = PAGE_PERMISSIONS[currentPath];
    if (allowedRoles && !allowedRoles.includes(role)) {
        console.warn('角色 ' + role + ' 无权访问 ' + currentPath);
        showToast('您没有权限访问此页面', 'warning');
        setTimeout(function() {
            window.location.href = '/dashboard.html';
        }, 1500);
        return false;
    }

    return true;
}

// ==================== Dashboard Section 权限控制 ====================

function applyDashboardSectionPermissions() {
    const role = getCurrentRole();
    if (!role) return;

    const menuConfig = ROLE_MENUS[role];
    if (!menuConfig) return;

    const urlParams = new URLSearchParams(window.location.search);
    const sectionParam = urlParams.get('section');

    document.querySelectorAll('[id$="-section"]').forEach(function(el) {
        el.classList.add('hidden');
    });

    const allowedSections = menuConfig.dashboardSections;

    if (sectionParam && allowedSections.includes(sectionParam)) {
        const sectionEl = document.getElementById(sectionParam + '-section');
        if (sectionEl) {
            sectionEl.classList.remove('hidden');
        }
        const titles = { 'dashboard': '控制台', 'users': '用户管理', 'profile': '个人设置' };
        const pageTitle = document.getElementById('pageTitle');
        if (pageTitle) pageTitle.textContent = titles[sectionParam] || '控制台';
    } else {
        const dashboardSection = document.getElementById('dashboard-section');
        if (dashboardSection) {
            dashboardSection.classList.remove('hidden');
        }
        const pageTitle = document.getElementById('pageTitle');
        if (pageTitle) pageTitle.textContent = '控制台';
    }
}

// ==================== 元素级权限控制 ====================

function applyElementPermissions() {
    const role = getCurrentRole();
    if (!role) return;

    document.querySelectorAll('[data-role]').forEach(function(el) {
        const allowedRoles = el.getAttribute('data-role').split(',');
        if (!allowedRoles.includes(role)) {
            el.style.display = 'none';
        } else {
            el.style.display = '';
        }
    });

    document.querySelectorAll('[data-role-hide]').forEach(function(el) {
        const hiddenRoles = el.getAttribute('data-role-hide').split(',');
        if (hiddenRoles.includes(role)) {
            el.style.display = 'none';
        }
    });
}

// ==================== 请求工具 ====================

function getAuthHeaders() {
    const token = localStorage.getItem('token');
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + token
    };
}

async function authFetch(url, options) {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/login.html';
        return null;
    }

    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token
        }
    };

    const mergedOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...(options.headers || {})
        }
    };

    if (options.body && typeof options.body === 'object' && !(options.body instanceof FormData)) {
        mergedOptions.body = JSON.stringify(options.body);
    }

    try {
        const response = await fetch(url, mergedOptions);
        if (response.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('role');
            showToast('登录已过期，请重新登录', 'error');
            setTimeout(function() {
                window.location.href = '/login.html';
            }, 1500);
            return null;
        }
        if (response.status === 403) {
            showToast('您没有权限执行此操作', 'warning');
            return null;
        }
        return response;
    } catch (error) {
        console.error('请求失败:', error);
        showToast('网络请求失败', 'error');
        return null;
    }
}

// ==================== 角色名称和样式 ====================

function getRoleName(role) {
    const names = {
        'ADMIN': '系统管理员',
        'LAB_ADMIN': '实验室管理员',
        'TEACHER': '教师',
        'STUDENT': '学生',
        'REPAIR': '维修人员'
    };
    return names[role] || role;
}

function getRoleBadgeClass(role) {
    const classes = {
        'ADMIN': 'role-admin',
        'LAB_ADMIN': 'role-lab-admin',
        'TEACHER': 'role-teacher',
        'STUDENT': 'role-student',
        'REPAIR': 'role-repair'
    };
    return classes[role] || '';
}

// ==================== 初始化 ====================

function initAuth() {
    // 防止重复初始化
    if (window.__authInitialized) {
        return;
    }
    window.__authInitialized = true;

    const token = localStorage.getItem('token');
    if (!token) {
        window.location.replace('/login.html');
        return;
    }

    if (!checkPagePermission()) {
        return;
    }

    // 把当前用户信息挂到 window，方便各页面直接使用 currentUser
    try {
        const u = getCurrentUser();
        if (u) window.currentUser = u;
    } catch (e) { /* ignore */ }

    renderSidebarMenu();

    if (window.location.pathname === '/dashboard.html') {
        applyDashboardSectionPermissions();
    }

    applyElementPermissions();
    updateUserDisplay();
}

// ==================== 更新用户显示（关键修改）====================

function updateUserDisplay() {
    // 优先使用全局 currentUser 变量（dashboard.html 中设置）
    var user = (typeof currentUser !== 'undefined' && currentUser && currentUser.role)
        ? currentUser
        : getCurrentUser();

    if (!user) {
        console.warn('updateUserDisplay: 没有用户信息');
        return;
    }

    const name = user.realName || user.username || '用户';
    const roleName = getRoleName(user.role);
    const roleClass = getRoleBadgeClass(user.role);
    const initial = name.charAt(0).toUpperCase();

    const userNameEl = document.getElementById('userName');
    const userAvatarEl = document.getElementById('userAvatar');
    const userRoleBadgeEl = document.getElementById('userRoleBadge');

    if (userNameEl) userNameEl.textContent = name;
    if (userAvatarEl) userAvatarEl.textContent = initial;
    if (userRoleBadgeEl) {
        userRoleBadgeEl.textContent = roleName;
        userRoleBadgeEl.className = 'user-role-badge ' + roleClass;
    }

    const profileNameEl = document.getElementById('profileName');
    const profileAvatarEl = document.getElementById('profileAvatar');
    const profileRoleBadgeEl = document.getElementById('profileRoleBadge');

    if (profileNameEl) profileNameEl.textContent = name;
    if (profileAvatarEl) profileAvatarEl.textContent = initial;
    if (profileRoleBadgeEl) {
        profileRoleBadgeEl.textContent = roleName;
        profileRoleBadgeEl.className = 'role-badge ' + roleClass;
    }

    const profileUsernameEl = document.getElementById('profileUsername');
    const profileEmailEl = document.getElementById('profileEmail');
    const profilePhoneEl = document.getElementById('profilePhone');

    if (profileUsernameEl) profileUsernameEl.textContent = user.username || '-';
    if (profileEmailEl) profileEmailEl.textContent = user.email || '-';
    if (profilePhoneEl) profilePhoneEl.textContent = user.phone || '-';
}

// ==================== 退出登录 ====================

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('saved_username');
    showToast('已退出登录', 'info');
    setTimeout(function() {
        window.location.href = '/login.html';
    }, 500);
}

// ==================== Toast 提示兜底 ====================

if (typeof showToast !== 'function') {
    window.showToast = function(message, type) {
        type = type || 'info';
        var container = document.getElementById('toastContainer');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toastContainer';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        var toast = document.createElement('div');
        toast.className = 'toast toast-' + type;
        var icons = { success: '✓', error: '✗', warning: '⚠', info: 'ℹ' };
        toast.innerHTML = icons[type] + ' ' + message;
        container.appendChild(toast);
        setTimeout(function() { toast.remove(); }, 3500);
    };
}

// ==================== showSection 兜底 ====================

if (typeof showSection !== 'function') {
    window.showSection = function(section) {
        const role = getCurrentRole();
        if (!role) return;

        const menuConfig = ROLE_MENUS[role];
        if (menuConfig && menuConfig.dashboardSections &&
            !menuConfig.dashboardSections.includes(section)) {
            showToast('您没有权限访问此功能', 'warning');
            return;
        }

        if (window.location.pathname !== '/dashboard.html') {
            window.location.href = '/dashboard.html?section=' + section;
            return;
        }

        document.querySelectorAll('[id$="-section"]').forEach(function(el) {
            el.classList.add('hidden');
        });
        var target = document.getElementById(section + '-section');
        if (target) target.classList.remove('hidden');

        var titles = { 'dashboard': '控制台', 'users': '用户管理', 'profile': '个人设置' };
        var pageTitle = document.getElementById('pageTitle');
        if (pageTitle) pageTitle.textContent = titles[section] || '控制台';

        document.querySelectorAll('.nav-menu a').forEach(function(link) {
            link.classList.remove('active');
            var onclickStr = link.getAttribute('onclick') || '';
            if (onclickStr.indexOf("'" + section + "'") !== -1) {
                link.classList.add('active');
            }
        });

        if (section === 'dashboard') {
            history.replaceState(null, '', '/dashboard.html');
        } else {
            history.replaceState(null, '', '/dashboard.html?section=' + section);
        }
    };
}

// ==================== 全局 UI 增强（进度条 + 返回顶部 + tooltip）====================

(function injectGlobalUI() {
    if (window.__globalUIInjected) return;
    window.__globalUIInjected = true;

    // 注入样式
    var style = document.createElement('style');
    style.textContent = [
        '.top-progress{position:fixed;top:0;left:0;right:0;height:3px;background:linear-gradient(90deg,#ec4899,#8b5cf6,#3b82f6,#22d3ee);transform:translateX(-100%);z-index:9999;transition:transform .4s ease;pointer-events:none}',
        '.top-progress.active{transform:translateX(0)}',
        '.back-to-top{position:fixed;right:24px;bottom:24px;width:48px;height:48px;border-radius:14px;background:linear-gradient(135deg,#ec4899,#8b5cf6);color:#fff;border:none;cursor:pointer;display:flex;align-items:center;justify-content:center;font-size:22px;box-shadow:0 8px 24px rgba(236,72,153,.4);opacity:0;transform:translateY(20px);transition:all .3s;z-index:50}',
        '.back-to-top.visible{opacity:1;transform:translateY(0)}',
        '.back-to-top:hover{transform:translateY(-4px);box-shadow:0 12px 30px rgba(236,72,153,.6)}',
        '[data-tip]{position:relative}',
        '[data-tip]:hover::after{content:attr(data-tip);position:absolute;bottom:calc(100% + 8px);left:50%;transform:translateX(-50%);background:rgba(20,20,30,.95);color:#fff;font-size:12px;padding:6px 12px;border-radius:8px;white-space:nowrap;pointer-events:none;z-index:100;box-shadow:0 4px 15px rgba(0,0,0,.4);border:1px solid rgba(255,255,255,.1);animation:tipIn .2s ease}',
        '@keyframes tipIn{from{opacity:0;transform:translateX(-50%) translateY(4px)}to{opacity:1;transform:translateX(-50%) translateY(0)}}',
        '@media(max-width:768px){.back-to-top{right:16px;bottom:16px;width:42px;height:42px}}'
    ].join('');
    document.head.appendChild(style);

    // 注入进度条
    var bar = document.createElement('div');
    bar.className = 'top-progress';
    bar.id = 'topProgress';
    document.body.appendChild(bar);

    // 注入返回顶部
    var btn = document.createElement('button');
    btn.className = 'back-to-top';
    btn.id = 'backToTop';
    btn.setAttribute('data-tip', '返回顶部');
    btn.innerHTML = '<i class="ri-arrow-up-line"></i>';
    btn.onclick = function() { window.scrollTo({ top: 0, behavior: 'smooth' }); };
    document.body.appendChild(btn);

    // 页面卸载时显示进度条（导航过渡用）
    window.addEventListener('beforeunload', function() { bar.classList.add('active'); });
    window.addEventListener('pageshow', function() { bar.classList.remove('active'); });

    // 滚动显隐
    var ticking = false;
    window.addEventListener('scroll', function() {
        if (!ticking) {
            requestAnimationFrame(function() {
                btn.classList.toggle('visible', window.scrollY > 300);
                ticking = false;
            });
            ticking = true;
        }
    }, { passive: true });
})();

// ==================== 导出 ====================

window.Auth = {
    getCurrentUser,
    getCurrentRole,
    hasRole,
    hasAnyRole,
    isAuthenticated,
    parseJwt,
    getAuthHeaders,
    authFetch,
    getRoleName,
    getRoleBadgeClass,
    ROLE_MENUS,
    PAGE_PERMISSIONS
};

// ==================== 自动初始化（无需各页面手动调用）====================

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function() {
        if (typeof initAuth === 'function') initAuth();
    });
} else {
    if (typeof initAuth === 'function') initAuth();
}
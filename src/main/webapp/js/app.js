/**
 * Shared frontend utilities for MyFinance (Personal Finance Management System).
 * Works seamlessly whether deployed at "/" or "/<context-path>/".
 */
(function (window) {
    'use strict';

    function detectContextPath() {
        const path = window.location.pathname;
        const markers = ['/admin/', '/advisor/', '/user/', '/login.html', '/register.html', '/index.html', '/index.jsp'];
        for (const marker of markers) {
            const idx = path.indexOf(marker);
            if (idx !== -1) {
                return path.substring(0, idx);
            }
        }
        if (path !== '/' && path.endsWith('/')) {
            return path.slice(0, -1);
        }
        return '';
    }

    const APP_CTX = detectContextPath();

    function url(path) {
        if (!path.startsWith('/')) {
            return APP_CTX + '/' + path;
        }
        return APP_CTX + path;
    }

    async function apiFetch(path, options = {}) {
        const response = await fetch(url(path), options);
        if (response.status === 401) {
            window.location.href = url('/login.html');
            throw new Error('Authentication required');
        }
        let data = {};
        try {
            data = await response.json();
        } catch (e) {
            data = { success: false, message: 'Unexpected server response.' };
        }
        return { ok: response.ok && data.success !== false, status: response.status, data };
    }

    function showAlert(containerOrId, message, type = 'success') {
        const container = typeof containerOrId === 'string'
            ? document.getElementById(containerOrId)
            : containerOrId;
        if (!container) return;

        container.className = `alert alert-${type}`;
        container.textContent = message;
        container.style.display = 'flex';

        if (container._hideTimer) {
            clearTimeout(container._hideTimer);
        }
        container._hideTimer = setTimeout(() => {
            container.style.display = 'none';
        }, 4500);
    }

    function formatCurrency(amount) {
        const num = Number(amount) || 0;
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(num);
    }

    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function initUserBadge() {
        const fullName = sessionStorage.getItem('fullName') || 'User';
        const nameEl = document.getElementById('topbarUserName');
        const avatarEl = document.getElementById('topbarAvatar');
        if (nameEl) nameEl.textContent = fullName;
        if (avatarEl) {
            const initials = fullName
                .split(/\s+/)
                .filter(Boolean)
                .slice(0, 2)
                .map(p => p[0].toUpperCase())
                .join('');
            avatarEl.textContent = initials || 'U';
        }
    }

    function initSectionTabs(defaultSectionId) {
        const links = document.querySelectorAll('.sidebar-nav a[data-section]');
        const sections = document.querySelectorAll('.dashboard-section');

        function activate(sectionId) {
            links.forEach(a => a.classList.toggle('active', a.dataset.section === sectionId));
            sections.forEach(s => {
                s.style.display = s.id === sectionId ? 'block' : 'none';
            });
            const activeLink = document.querySelector(`.sidebar-nav a[data-section="${sectionId}"]`);
            const titleEl = document.getElementById('pageTitle');
            if (activeLink && titleEl) {
                titleEl.textContent = activeLink.dataset.title || activeLink.textContent.trim();
            }
            const sidebar = document.querySelector('.sidebar');
            if (sidebar) sidebar.classList.remove('open');
        }

        links.forEach(link => {
            link.addEventListener('click', function (e) {
                e.preventDefault();
                activate(this.dataset.section);
            });
        });

        if (defaultSectionId) {
            activate(defaultSectionId);
        }

        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', async function (e) {
                e.preventDefault();
                try {
                    await fetch(url('/logout'), { method: 'POST' });
                } finally {
                    sessionStorage.clear();
                    window.location.href = url('/login.html');
                }
            });
        }

        const menuToggle = document.getElementById('menuToggle');
        const sidebar = document.querySelector('.sidebar');
        if (menuToggle && sidebar) {
            menuToggle.addEventListener('click', () => sidebar.classList.toggle('open'));
        }
    }

    window.MyFinance = {
        APP_CTX,
        url,
        apiFetch,
        showAlert,
        formatCurrency,
        escapeHtml,
        initUserBadge,
        initSectionTabs
    };
})(window);

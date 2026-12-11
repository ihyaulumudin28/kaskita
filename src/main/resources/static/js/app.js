/* app.js - bootstrap: login, navigasi (sidebar desktop + menu bawah HP), router berbasis #hash */
(function () {
    const KK = window.KK;
    const { esc, icon, $, $$ } = KK;

    const ROUTES = [
        { id: 'beranda', title: 'Beranda', short: 'Beranda', icon: 'grid', page: 'beranda', group: 'main' },
        { id: 'status-iuran', title: 'Status Iuran', short: 'Iuran', icon: 'users', page: 'statusIuran', group: 'main' },
        { id: 'riwayat-kas', title: 'Riwayat Kas', short: 'Riwayat', icon: 'wallet', page: 'riwayatKas', group: 'main' },
        { id: 'laporan-bulanan', title: 'Laporan Bulanan', short: 'Laporan', icon: 'chart', page: 'laporanBulanan', group: 'main' },
        { id: 'kelola-iuran', title: 'Kelola Iuran', icon: 'receipt', page: 'kelolaIuran', group: 'admin', admin: true },
        { id: 'catat-transaksi', title: 'Catat Transaksi', icon: 'plus', page: 'catatTransaksi', group: 'admin', admin: true },
        { id: 'kelola-anggota', title: 'Kelola Anggota', icon: 'user-plus', page: 'kelolaAnggota', group: 'admin', admin: true },
        { id: 'log-aktivitas', title: 'Log Aktivitas', icon: 'activity', page: 'logAktivitas', group: 'admin', admin: true }
    ];
    const isAdmin = () => KK.state.user && KK.state.user.role === 'ADMIN';
    const visible = () => ROUTES.filter((r) => !r.admin || isAdmin());
    let renderToken = 0;

    // ---------------------------------------------------------------- login
    let chosenRole = 'ADMIN';

    function showLogin() {
        $('#app').hidden = true;
        $('#login-screen').hidden = false;
        $('#login-choose').hidden = false;
        $('#login-form').hidden = true;
        document.title = 'KasKita - Kas organisasi mahasiswa';
    }

    function openLoginForm(role) {
        chosenRole = role;
        const admin = role === 'ADMIN';
        $('#login-role-label').textContent = admin ? 'Admin' : 'Anggota';
        $('#login-form-title').textContent = 'Masuk sebagai ' + (admin ? 'Admin' : 'Anggota');
        $('#login-username').value = '';
        $('#login-password').value = '';
        $('#login-error').hidden = true;
        $('#login-choose').hidden = true;
        $('#login-form').hidden = false;

        const demo = $('#login-demo');
        const acc = KK.state.info && KK.state.info.demoMode && (KK.state.info.demoAccounts || []).find((a) => a.role === role);
        if (acc) {
            demo.hidden = false;
            demo.innerHTML = '<strong>Akun demo</strong><button type="button" id="demo-fill">Username <code>' + esc(acc.username) + '</code> · Password <code>' + esc(acc.password) + '</code><br><span style="font-size:12.5px">Ketuk untuk mengisi otomatis</span></button>';
            $('#demo-fill').addEventListener('click', () => { $('#login-username').value = acc.username; $('#login-password').value = acc.password; $('#login-submit').focus(); });
        } else { demo.hidden = true; demo.innerHTML = ''; }
        setTimeout(() => $('#login-username').focus(), 30);
    }

    function bindLogin() {
        $$('.role-card').forEach((b) => b.addEventListener('click', () => openLoginForm(b.dataset.role)));
        $('#login-back').addEventListener('click', () => { $('#login-form').hidden = true; $('#login-choose').hidden = false; });
        $('#login-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const err = $('#login-error'), btn = $('#login-submit');
            err.hidden = true;
            const username = $('#login-username').value.trim(), password = $('#login-password').value;
            if (!username || !password) { err.textContent = 'Isi username dan password terlebih dahulu.'; err.hidden = false; return; }
            KK.setBusy(btn, true, 'Memeriksa...');
            try {
                const user = await KK.api('/api/auth/login', { method: 'POST', form: { username: username, password: password } });
                if (user.role !== chosenRole) {
                    await KK.api('/api/auth/logout', { method: 'POST' }).catch(() => {});
                    throw new KK.ApiError(chosenRole === 'ADMIN' ? 'Akun ini bukan akun Admin. Pilih "Masuk sebagai Anggota".' : 'Akun ini adalah akun Admin. Pilih "Masuk sebagai Admin".', 403);
                }
                KK.state.user = user;
                KK.setBusy(btn, false);
                await startApp();
            } catch (ex) {
                KK.setBusy(btn, false);
                err.textContent = ex.message;
                err.hidden = false;
            }
        });
    }

    async function logout() {
        try { await KK.api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* abaikan */ }
        KK.state.user = null;
        history.replaceState(null, '', location.pathname);
        showLogin();
    }

    // ---------------------------------------------------------------- kerangka
    function buildNav() {
        const u = KK.state.user;
        const link = (r) => '<a class="nav-link" href="#/' + r.id + '" data-route="' + r.id + '">' + icon(r.icon) + '<span>' + esc(r.title) + '</span></a>';
        const main = ROUTES.filter((r) => r.group === 'main').map(link).join('');
        const adm = ROUTES.filter((r) => r.group === 'admin').map(link).join('');
        $('#side-nav').innerHTML = '<div class="nav-group"><p class="nav-label">Menu utama</p>' + main + '</div>' + (isAdmin() ? '<div class="nav-group"><p class="nav-label">Administrasi</p>' + adm + '</div>' : '');
        $('#side-user').innerHTML = '<div class="side-user-row">' + KK.avatar(u.displayName, 'avatar-lime') + '<div><div class="side-user-name">' + esc(u.displayName) + '</div><div class="side-user-role">' + (isAdmin() ? 'Admin' : 'Anggota · Hanya lihat') + '</div></div></div>' +
            '<button type="button" class="btn btn-ghost btn-sm" id="side-logout">' + icon('logout', 18) + ' Keluar</button>';
        $('#side-logout').addEventListener('click', logout);

        const items = ROUTES.filter((r) => r.group === 'main').map((r) => '<a class="bn-item" href="#/' + r.id + '" data-route="' + r.id + '"><span class="bn-ic">' + icon(r.icon, 22) + '</span><span>' + esc(r.short) + '</span></a>').join('');
        $('#bottom-nav').innerHTML = items + (isAdmin() ? '<button type="button" class="bn-item" id="bn-admin" aria-haspopup="dialog" data-admin-tab><span class="bn-ic">' + icon('settings', 22) + '</span><span>Admin</span></button>' : '');
        const adminBtn = $('#bn-admin');
        if (adminBtn) adminBtn.addEventListener('click', openAdminMenu);

        const chip = $('#user-chip');
        chip.innerHTML = KK.avatar(u.displayName) + '<span>' + (isAdmin() ? 'Admin' : 'Hanya lihat') + '</span>';
        chip.setAttribute('aria-label', 'Akun ' + u.displayName + '. Buka menu akun');
    }

    function openAdminMenu() {
        const tiles = ROUTES.filter((r) => r.group === 'admin').map((r) => '<a class="menu-tile" href="#/' + r.id + '" data-close>' + icon(r.icon, 24) + '<span>' + esc(r.title) + '</span></a>').join('');
        KK.sheet('Administrasi', '<div class="sheet-menu">' + tiles + '</div>');
    }

    function openAccountMenu() {
        const u = KK.state.user;
        const sh = KK.sheet('Akun', '<div class="sheet-summary"><strong>' + esc(u.displayName) + '</strong><span class="muted">' + (isAdmin() ? 'Admin · dapat mengelola data kas' : 'Anggota · hanya dapat melihat') + '</span></div>' +
            '<div class="sheet-actions"><button type="button" class="btn btn-ghost" data-close>Tutup</button><button type="button" class="btn btn-primary" id="acc-logout">' + icon('logout', 18) + ' Keluar</button></div>');
        $('#acc-logout', sh.el).addEventListener('click', () => { sh.close(); logout(); });
    }

    // ---------------------------------------------------------------- router
    KK.showPageError = (err) => {
        const view = $('#view');
        const msg = err && err.message ? err.message : 'Terjadi kesalahan.';
        view.innerHTML = '<div class="card">' + KK.empty('Gagal memuat halaman', msg, '<button type="button" class="btn btn-primary" id="retry">Coba lagi</button>') + '</div>';
        const retry = $('#retry');
        if (retry) retry.addEventListener('click', route);
    };

    async function route() {
        if (!KK.state.user) return;
        const id = (location.hash.replace(/^#\/?/, '').split('?')[0]) || 'beranda';
        let r = visible().find((x) => x.id === id);
        if (!r) { location.replace('#/beranda'); return; }

        $$('[data-route]').forEach((a) => (a.dataset.route === r.id ? a.setAttribute('aria-current', 'page') : a.removeAttribute('aria-current')));
        const adminTab = $('#bn-admin');
        if (adminTab) (r.admin ? adminTab.setAttribute('aria-current', 'page') : adminTab.removeAttribute('aria-current'));
        $('#page-title').textContent = r.title;
        $('#page-sub').textContent = 'Data per ' + KK.state.meta.hariIniLabel;
        document.title = r.title + ' · KasKita';

        const view = $('#view');
        const token = ++renderToken;
        // Halaman dirender ke wadah yang sudah berada di dokumen; skeleton tampil sampai wadah terisi.
        const holder = document.createElement('div');
        holder.className = 'page-holder';
        const sk = document.createElement('div');
        sk.id = 'page-skeleton';
        sk.innerHTML = KK.skeleton(r.id === 'beranda' ? 'home' : '');
        view.replaceChildren(holder, sk);
        window.scrollTo(0, 0);
        try {
            await KK.pages[r.page](holder);
            if (token === renderToken) sk.remove();
        } catch (e) {
            if (token !== renderToken) return;
            if (e && e.status === 401) return;
            KK.showPageError(e);
        }
    }

    async function startApp() {
        KK.state.meta = await KK.api('/api/meta');
        KK.hydrateIcons(document);
        buildNav();
        $('#login-screen').hidden = true;
        $('#app').hidden = false;
        if (!location.hash || location.hash === '#') location.replace('#/beranda');
        await route();
    }

    // ---------------------------------------------------------------- mulai
    KK.onUnauthorized = () => {
        if (KK.state.user) {
            KK.state.user = null;
            showLogin();
            KK.toast('Sesi berakhir. Silakan masuk kembali.', 'error');
        }
    };

    async function boot() {
        KK.hydrateIcons(document);
        bindLogin();
        $('#user-chip').addEventListener('click', openAccountMenu);
        window.addEventListener('hashchange', route);
        try { KK.state.info = await KK.api('/api/auth/info'); } catch (e) { KK.state.info = null; }
        try {
            KK.state.user = await KK.api('/api/auth/me');
            await startApp();
        } catch (e) {
            KK.state.user = null;
            showLogin();
            if (e.status === 0) KK.toast(e.message, 'error');
        }
    }
    boot();
})();

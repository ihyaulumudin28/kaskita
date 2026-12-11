/* utils.js - fungsi bantu: format rupiah/tanggal, escape HTML, ikon */
(function () {
    const KK = (window.KK = window.KK || {});
    KK.pages = {};
    KK.state = { user: null, meta: null, info: null };

    const BULAN = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
    const BULAN3 = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

    // Semua teks dari server/pengguna WAJIB lewat esc() sebelum dimasukkan ke innerHTML
    KK.esc = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    KK.rp = (n) => 'Rp ' + Number(n || 0).toLocaleString('id-ID');
    KK.rpShort = (n) => {
        n = Number(n || 0);
        if (n >= 1e6) return (n / 1e6).toFixed(n % 1e6 === 0 ? 0 : 1).replace('.', ',') + 'jt';
        if (n >= 1e3) return Math.round(n / 1e3) + 'rb';
        return String(n);
    };
    KK.parseIso = (iso) => { const p = String(iso).slice(0, 10).split('-').map(Number); return { y: p[0], m: p[1], d: p[2] }; };
    KK.tgl = (iso) => { if (!iso) return '—'; const p = KK.parseIso(iso); return p.d + ' ' + BULAN3[p.m - 1] + ' ' + p.y; };
    KK.tglPanjang = (iso) => { const p = KK.parseIso(iso); return p.d + ' ' + BULAN[p.m - 1] + ' ' + p.y; };
    KK.waktu = (iso) => { if (!iso) return ''; return KK.tgl(iso) + ', ' + String(iso).slice(11, 16).replace(':', '.'); };
    KK.bulanLabel = (periode) => { const p = String(periode).split('-').map(Number); return BULAN[p[1] - 1] + ' ' + p[0]; };
    KK.bulanNama = (periode) => BULAN[Number(String(periode).split('-')[1]) - 1];
    KK.initials = (name) => {
        const parts = String(name || '?').trim().split(/\s+/);
        return (parts.length === 1 ? parts[0].slice(0, 2) : parts[0][0] + parts[1][0]).toUpperCase();
    };
    KK.$ = (sel, root) => (root || document).querySelector(sel);
    KK.$$ = (sel, root) => Array.from((root || document).querySelectorAll(sel));
    KK.digits = (s) => String(s || '').replace(/\D/g, '');

    // ---- ikon (garis, gaya konsisten) ----
    const ICONS = {
        grid: '<rect x="3" y="3" width="7.5" height="7.5" rx="2"/><rect x="13.5" y="3" width="7.5" height="7.5" rx="2"/><rect x="3" y="13.5" width="7.5" height="7.5" rx="2"/><rect x="13.5" y="13.5" width="7.5" height="7.5" rx="2"/>',
        users: '<circle cx="9" cy="8" r="3.6"/><path d="M2.5 20c0-3.7 2.9-6 6.5-6s6.5 2.3 6.5 6"/><path d="M16 4.6a3.6 3.6 0 0 1 0 6.8M18.3 14.3c2.2.7 3.4 2.5 3.4 5.7"/>',
        wallet: '<rect x="2.5" y="5.5" width="19" height="14" rx="3.5"/><path d="M2.5 10.5h19"/><circle cx="17" cy="15" r="1.1" fill="currentColor"/>',
        chart: '<path d="M3.5 3.5v17h17"/><path d="M7.5 15.5l3.8-4 3 2.8 5-6"/>',
        receipt: '<path d="M6 3.5h12v17l-3-2-3 2-3-2-3 2z"/><path d="M9.5 8.5h5M9.5 12.5h5"/>',
        plus: '<path d="M12 5v14M5 12h14"/>',
        'user-plus': '<circle cx="9" cy="8" r="3.6"/><path d="M2.5 20c0-3.7 2.9-6 6.5-6s6.5 2.3 6.5 6"/><path d="M19 8v6M16 11h6"/>',
        activity: '<path d="M3 12h4l3-8 4 16 3-8h4"/>',
        filter: '<path d="M4 6.5h16M7 12h10M10 17.5h4"/>',
        search: '<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>',
        logout: '<path d="M9 4H5.5a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2H9"/><path d="M16 8l4 4-4 4M20 12H9"/>',
        'chevron-right': '<path d="M9 6l6 6-6 6"/>',
        'chevron-left': '<path d="M15 6l-6 6 6 6"/>',
        'arrow-up': '<path d="M12 19V5.5M6 11l6-6 6 6"/>',
        'arrow-down': '<path d="M12 5v13.5M6 13l6 6 6-6"/>',
        clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5.2l3.2 2"/>',
        check: '<path d="M5 12.5l4.5 4.5L19 7.5"/>',
        alert: '<circle cx="12" cy="12" r="9"/><path d="M12 7.5v5.5M12 16.5v.2"/>',
        settings: '<circle cx="12" cy="12" r="3"/><path d="M12 2.5v3M12 18.5v3M2.5 12h3M18.5 12h3M5.3 5.3l2.1 2.1M16.6 16.6l2.1 2.1M5.3 18.7l2.1-2.1M16.6 7.4l2.1-2.1"/>',
        eye: '<path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
        x: '<path d="M6 6l12 12M18 6L6 18"/>',
        more: '<circle cx="5.5" cy="12" r="1.6" fill="currentColor"/><circle cx="12" cy="12" r="1.6" fill="currentColor"/><circle cx="18.5" cy="12" r="1.6" fill="currentColor"/>',
        edit: '<path d="M4 20h4L19 9a2.8 2.8 0 0 0-4-4L4 16z"/>',
        info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5.5M12 7.8v.2"/>'
    };
    KK.icon = (name, size) => {
        const s = size || 20;
        return '<svg class="ic" width="' + s + '" height="' + s + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">' + (ICONS[name] || '') + '</svg>';
    };
    // Mengganti <span data-icon="nama"> pada HTML statis dengan ikon SVG
    KK.hydrateIcons = (root) => {
        KK.$$('[data-icon]', root).forEach((el) => {
            if (el.dataset.done) return;
            const big = el.classList.contains('brand-mark') || el.classList.contains('role-ic');
            el.insertAdjacentHTML('afterbegin', KK.icon(el.dataset.icon, big ? 24 : 20));
            el.dataset.done = '1';
        });
    };
})();

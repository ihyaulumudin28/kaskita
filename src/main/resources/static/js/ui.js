/* ui.js - komponen UI bersama: toast, dialog/panel, chip, baris transaksi, filter */
(function () {
    const KK = window.KK;
    const { esc, icon, rp, tgl } = KK;

    KK.toast = (message, type) => {
        const root = KK.$('#toast-root');
        const el = document.createElement('div');
        const err = type === 'error';
        el.className = 'toast ' + (err ? 'toast-error' : 'toast-ok');
        el.setAttribute('role', err ? 'alert' : 'status');
        el.innerHTML = icon(err ? 'alert' : 'check', 20) + '<span>' + esc(message) + '</span>';
        root.appendChild(el);
        setTimeout(() => { el.classList.add('out'); setTimeout(() => el.remove(), 320); }, err ? 5200 : 3600);
    };

    // Dialog (desktop) yang menjadi panel dari bawah di HP. Mengembalikan { el, close }.
    KK.sheet = (title, bodyHtml) => {
        const root = KK.$('#overlay-root');
        const opener = document.activeElement;
        const overlay = document.createElement('div');
        overlay.className = 'overlay';
        const id = 'sheet-title-' + Date.now();
        overlay.innerHTML = '<div class="sheet" role="dialog" aria-modal="true" aria-labelledby="' + id + '">' +
            '<div class="sheet-head"><h2 id="' + id + '">' + esc(title) + '</h2>' +
            '<button type="button" class="icon-btn" data-close aria-label="Tutup">' + icon('x', 22) + '</button></div>' +
            '<div class="sheet-body">' + bodyHtml + '</div></div>';
        root.appendChild(overlay);
        document.body.classList.add('no-scroll');
        KK.hydrateIcons(overlay);
        const close = () => {
            overlay.remove();
            document.removeEventListener('keydown', onKey);
            if (!root.children.length) document.body.classList.remove('no-scroll');
            if (opener && opener.focus) opener.focus();
        };
        const onKey = (e) => { if (e.key === 'Escape') close(); };
        document.addEventListener('keydown', onKey);
        overlay.addEventListener('click', (e) => { if (e.target === overlay || e.target.closest('[data-close]')) close(); });
        const first = overlay.querySelector('input, select, button:not([data-close])');
        if (first) setTimeout(() => first.focus(), 30);
        return { el: overlay, close };
    };

    KK.statusChip = (status) => {
        const map = {
            LUNAS: ['chip-ok', 'check', 'Lunas'],
            BELUM_BAYAR: ['chip-wait', 'clock', 'Belum bayar'],
            TERLAMBAT: ['chip-late', 'alert', 'Terlambat']
        };
        const m = map[status] || map.BELUM_BAYAR;
        return '<span class="chip ' + m[0] + '">' + icon(m[1], 14) + m[2] + '</span>';
    };
    KK.avatar = (nama, cls) => '<span class="avatar ' + (cls || '') + '" aria-hidden="true">' + esc(KK.initials(nama)) + '</span>';

    KK.empty = (title, text, actionHtml) =>
        '<div class="empty"><strong>' + esc(title) + '</strong><span>' + esc(text || '') + '</span>' + (actionHtml || '') + '</div>';

    KK.skeleton = (kind) => {
        if (kind === 'home') return '<div class="skeleton sk-hero"></div><div class="stat-grid"><div class="skeleton sk-block" style="height:110px"></div><div class="skeleton sk-block" style="height:110px"></div><div class="skeleton sk-block" style="height:110px"></div></div><div class="skeleton sk-block" style="margin-top:18px"></div>';
        return '<div class="card card-pad"><div class="skeleton sk-line"></div><div class="skeleton sk-line"></div><div class="skeleton sk-line"></div><div class="skeleton sk-line"></div></div>';
    };

    KK.txRow = (t, compact) => {
        const masuk = t.jenis === 'MASUK';
        let bukti = '';
        if (t.bukti && !compact) {
            const isUrl = /^https?:\/\//i.test(t.bukti);
            bukti = '<div class="tx-bukti">Bukti: ' + (isUrl ? '<a href="' + esc(t.bukti) + '" target="_blank" rel="noopener noreferrer">' + esc(t.bukti) + '</a>' : esc(t.bukti)) + '</div>';
        }
        return '<li class="tx-row"><span class="tx-ic ' + (masuk ? 'in' : 'out') + '">' + icon(masuk ? 'arrow-up' : 'arrow-down', 20) + '</span>' +
            '<div class="tx-main"><div class="tx-title">' + esc(t.keterangan) + '</div>' +
            '<div class="tx-meta">' + esc(t.kategori) + ' · ' + tgl(t.tanggal) + ' · ' + esc(t.dicatatOleh) + '</div>' + bukti + '</div>' +
            '<div class="tx-amt ' + (masuk ? 'in' : 'out') + '">' + (masuk ? '+' : '−') + rp(t.nominal) + '</div></li>';
    };

    // Kotak filter: inline di desktop, panel dari bawah di HP. Mengembalikan HTML.
    KK.filterBox = (fieldsHtml) =>
        '<button type="button" class="btn btn-ghost filters-toggle" data-filter-open aria-expanded="false" aria-controls="filters">' + icon('filter', 20) + ' Cari dan filter</button>' +
        '<div class="filter-backdrop" data-filter-close></div>' +
        '<div class="card filters" id="filters" role="group" aria-label="Filter data">' +
        '<div class="filter-head"><h2>Filter data</h2><button type="button" class="icon-btn" data-filter-close aria-label="Tutup filter">' + icon('x', 22) + '</button></div>' +
        fieldsHtml +
        '<button type="button" class="btn btn-primary filter-head" style="justify-content:center" data-filter-close>Terapkan</button></div>';

    KK.bindFilterBox = (root) => {
        const box = KK.$('#filters', root), back = KK.$('.filter-backdrop', root), open = KK.$('[data-filter-open]', root);
        if (!box) return;
        const set = (on) => { box.classList.toggle('open', on); back.classList.toggle('open', on); open.setAttribute('aria-expanded', String(on)); };
        open.addEventListener('click', () => set(true));
        KK.$$('[data-filter-close]', root).forEach((b) => b.addEventListener('click', () => set(false)));
    };

    // Kolom nominal: tampil berformat 1.550.000, nilai angka lewat .dataset.value
    KK.bindMoneyInput = (input, onChange) => {
        input.addEventListener('input', () => {
            const d = KK.digits(input.value).replace(/^0+/, '').slice(0, 12);
            input.value = d ? Number(d).toLocaleString('id-ID') : '';
            input.dataset.value = d || '0';
            if (onChange) onChange(Number(input.dataset.value));
        });
        input.dataset.value = '0';
    };

    KK.setBusy = (btn, busy, label) => {
        if (busy) { btn.dataset.label = btn.innerHTML; btn.disabled = true; btn.innerHTML = '<span class="spin"></span> ' + esc(label || 'Memproses...'); }
        else { btn.disabled = false; if (btn.dataset.label) btn.innerHTML = btn.dataset.label; }
    };
})();

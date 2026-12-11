/* pages.js - isi tiap halaman. Setiap fungsi menerima elemen #view dan mengisinya. */
(function () {
    const KK = window.KK;
    const { esc, icon, rp, rpShort, tgl, $, $$ } = KK;
    const api = (p, o) => KK.api(p, o);

    // ======================================================================
    // BERANDA
    // ======================================================================
    function ubahText(r) {
        const b = r.bulanLaluNama;
        if (r.perubahanPersen == null) return 'Belum ada data pembanding bulan ' + b;
        if (r.perubahanPersen === 0) return 'Sama dengan ' + b;
        return (r.perubahanPersen > 0 ? 'Naik ' : 'Turun ') + Math.abs(r.perubahanPersen) + '% dari ' + b;
    }

    function chartHtml(arus) {
        const max = Math.max(1, ...arus.flatMap((a) => [a.pemasukan, a.pengeluaran]));
        const bar = (v, cls) => '<div class="bar-wrap"><span class="bar-val">' + (v ? rpShort(v) : '') + '</span><div class="bar ' + cls + '" style="--h:' + (v / max).toFixed(3) + '"></div></div>';
        return '<div class="chart" role="img" aria-label="Grafik pemasukan dan pengeluaran empat bulan terakhir">' +
            arus.map((a) => '<div class="chart-col"><div class="chart-bars">' + bar(a.pemasukan, 'in') + bar(a.pengeluaran, 'out') + '</div><div class="chart-label">' + esc(a.label) + '</div></div>').join('') + '</div>';
    }

    function donutHtml(s, label) {
        if (!s.periodeDibuat) {
            const admin = KK.state.user.role === 'ADMIN';
            return KK.empty('Tagihan ' + label + ' belum dibuat', admin ? 'Buat periode iuran agar status pembayaran anggota muncul di sini.' : 'Admin belum membuat tagihan untuk bulan ini.',
                admin ? '<a class="btn btn-soft btn-sm" href="#/kelola-iuran">Buat periode</a>' : '');
        }
        const r = 70, c = 2 * Math.PI * r, total = Math.max(1, s.total);
        const segs = [[s.lunas, '#2d7467'], [s.belumBayar, '#e8a35f'], [s.terlambat, '#d64565']];
        let offset = 0;
        const circles = segs.filter((x) => x[0] > 0).map((x) => {
            const len = (x[0] / total) * c;
            const html = '<circle cx="92" cy="92" r="' + r + '" fill="none" stroke="' + x[1] + '" stroke-width="20" stroke-dasharray="' + len.toFixed(2) + ' ' + (c - len).toFixed(2) + '" stroke-dashoffset="' + (-offset).toFixed(2) + '"/>';
            offset += len;
            return html;
        }).join('');
        return '<div class="donut-box"><div class="donut"><svg width="184" height="184" viewBox="0 0 184 184" role="img" aria-label="' + s.lunas + ' dari ' + s.total + ' anggota sudah lunas"><circle cx="92" cy="92" r="' + r + '" fill="none" stroke="#e8eeeb" stroke-width="20"/>' + circles + '</svg>' +
            '<div class="donut-center"><strong>' + s.lunas + '/' + s.total + '</strong><span>sudah lunas</span></div></div>' +
            '<div class="donut-stats"><div><strong class="c-ok">' + s.lunas + '</strong><span>Lunas</span></div><div><strong class="c-wait">' + s.belumBayar + '</strong><span>Belum bayar</span></div><div><strong class="c-late">' + s.terlambat + '</strong><span>Terlambat</span></div></div></div>';
    }

    KK.pages.beranda = async (view) => {
        const d = await api('/api/dashboard');
        const admin = KK.state.user.role === 'ADMIN';
        const s = d.statusIuran;
        const belumLunas = s.belumBayar + s.terlambat;
        let belumNote = s.belumBayar + ' belum bayar · ' + s.terlambat + ' terlambat';
        if (s.tunggakanLalu > 0) belumNote += ' · ' + s.tunggakanLalu + ' tunggakan bulan lalu';
        view.innerHTML =
            '<section class="hero"><div><p class="eyebrow">Saldo kas saat ini</p><div class="hero-amount">' + rp(d.saldo) + '</div>' +
            '<p class="hero-note"><i class="dot"></i> Dihitung dari seluruh riwayat transaksi</p></div>' +
            (admin ? '<a class="btn btn-lime" href="#/catat-transaksi">' + icon('plus') + ' Catat transaksi</a>' : '') + '</section>' +
            '<section class="stat-grid">' +
            '<div class="card stat"><p class="stat-label">Pemasukan bulan ini</p><p class="stat-value">' + rp(d.pemasukanBulanIni.nominal) + '</p><p class="stat-note">' + esc(ubahText(d.pemasukanBulanIni)) + '</p><span class="stat-ic in">' + icon('arrow-up') + '</span></div>' +
            '<div class="card stat"><p class="stat-label">Pengeluaran bulan ini</p><p class="stat-value">' + rp(d.pengeluaranBulanIni.nominal) + '</p><p class="stat-note">' + esc(ubahText(d.pengeluaranBulanIni)) + '</p><span class="stat-ic out">' + icon('arrow-down') + '</span></div>' +
            '<div class="card stat"><p class="stat-label">Belum lunas</p><p class="stat-value">' + (s.periodeDibuat ? belumLunas + ' anggota' : '—') + '</p><p class="stat-note">' + (s.periodeDibuat ? esc(belumNote) : 'Tagihan bulan ini belum dibuat') + '</p><span class="stat-ic wait">' + icon('clock') + '</span></div></section>' +
            '<section class="grid-2">' +
            '<div class="card"><div class="card-head"><div><h2 class="card-title">Arus kas 4 bulan</h2><p class="card-sub">Pemasukan dan pengeluaran per bulan</p></div></div>' +
            '<div class="legend" style="padding:0 24px 6px"><span><i class="i-in"></i>Pemasukan</span><span><i class="i-out"></i>Pengeluaran</span></div>' + chartHtml(d.arusKas) + '</div>' +
            '<div class="card"><div class="card-head"><div><h2 class="card-title">Status iuran</h2><p class="card-sub">' + esc(d.periodeAktifLabel) + '</p></div><a class="link-more" href="#/status-iuran">Lihat semua</a></div>' + donutHtml(s, d.periodeAktifLabel) + '</div></section>' +
            '<section class="card" style="margin-top:18px"><div class="card-head"><div><h2 class="card-title">Transaksi terbaru</h2><p class="card-sub">' + d.transaksiTerbaru.length + ' transaksi ditampilkan</p></div><a class="link-more" href="#/riwayat-kas">Lihat semua</a></div>' +
            (d.transaksiTerbaru.length ? '<ul class="tx-list">' + d.transaksiTerbaru.map((t) => KK.txRow(t, true)).join('') + '</ul>' : KK.empty('Belum ada transaksi', 'Transaksi akan muncul di sini setelah dicatat.')) + '</section>';
    };

    // ======================================================================
    // STATUS IURAN (semua anggota boleh melihat)
    // ======================================================================
    KK.pages.statusIuran = async (view) => {
        const periodes = (await api('/api/iuran/periode')).filter((p) => p.dibuat);
        if (!periodes.length) {
            const admin = KK.state.user.role === 'ADMIN';
            view.innerHTML = '<div class="card">' + KK.empty('Belum ada tagihan iuran', admin ? 'Buat periode iuran pertama dari menu Kelola Iuran.' : 'Admin belum membuat tagihan iuran.', admin ? '<a class="btn btn-soft" href="#/kelola-iuran">Buka Kelola Iuran</a>' : '') + '</div>';
            return;
        }
        const st = { periode: (periodes.find((p) => p.aktif) || periodes[0]).value, q: '', status: '' };
        view.innerHTML = '<div class="intro"><span>Informasi pembayaran terbuka untuk seluruh anggota.</span><span class="tag-date" id="si-due"></span></div>' +
            KK.filterBox(
                '<div class="search">' + icon('search', 18) + '<input type="search" id="si-q" placeholder="Cari nama anggota..." aria-label="Cari nama anggota" autocomplete="off"></div>' +
                '<select id="si-status" aria-label="Filter status"><option value="">Semua status</option><option value="LUNAS">Lunas</option><option value="BELUM_BAYAR">Belum bayar</option><option value="TERLAMBAT">Terlambat</option></select>' +
                '<select id="si-periode" aria-label="Periode">' + periodes.map((p) => '<option value="' + p.value + '"' + (p.value === st.periode ? ' selected' : '') + '>' + esc(p.label) + '</option>').join('') + '</select>') +
            '<div class="card table" id="si-list"></div>';
        KK.bindFilterBox(view);
        let data = [];
        const render = () => {
            const q = st.q.trim().toLowerCase();
            const rows = data.filter((d) => (!st.status || d.status === st.status) && (!q || d.nama.toLowerCase().includes(q) || d.nim.includes(q)));
            $('#si-due').textContent = data.length ? 'Jatuh tempo ' + tgl(data[0].jatuhTempo) : '';
            $('#si-list').innerHTML = rows.length
                ? '<div class="row-head cols-4"><span>Anggota</span><span>Status</span><span>Tanggal bayar</span><span>Nominal</span></div>' +
                  rows.map((d) => '<div class="row cols-4"><div class="cell cell-name">' + KK.avatar(d.nama) + '<div><div class="name">' + esc(d.nama) + '</div><div class="sub">' + esc(d.nim) + '</div></div></div>' +
                      '<div class="cell cell-chip">' + KK.statusChip(d.status) + '</div>' +
                      '<div class="cell" data-label="Tanggal bayar">' + tgl(d.tanggalBayar) + '</div>' +
                      '<div class="cell cell-amt" data-label="Nominal">' + rp(d.nominal) + '</div></div>').join('')
                : KK.empty('Tidak ada data', 'Tidak ada anggota yang cocok dengan filter.');
        };
        const load = async () => { $('#si-list').innerHTML = KK.skeleton(); data = await api('/api/iuran?periode=' + st.periode); render(); };
        $('#si-q').addEventListener('input', (e) => { st.q = e.target.value; render(); });
        $('#si-status').addEventListener('change', (e) => { st.status = e.target.value; render(); });
        $('#si-periode').addEventListener('change', (e) => { st.periode = e.target.value; load().catch(KK.showPageError); });
        await load();
    };

    // ======================================================================
    // RIWAYAT KAS
    // ======================================================================
    KK.pages.riwayatKas = async (view) => {
        const [laporan, meta] = [await api('/api/laporan/bulanan'), KK.state.meta];
        const st = { jenis: '', kategori: '', periode: laporan.length ? laporan[0].periode : 'semua' };
        view.innerHTML = '<p class="intro"><span>Jejak lengkap setiap uang yang masuk dan keluar.</span></p>' +
            KK.filterBox(
                '<select id="rk-jenis" aria-label="Jenis"><option value="">Semua jenis</option><option value="MASUK">Pemasukan</option><option value="KELUAR">Pengeluaran</option></select>' +
                '<select id="rk-kategori" aria-label="Kategori"><option value="">Semua kategori</option>' + meta.kategoriSemua.map((k) => '<option>' + esc(k) + '</option>').join('') + '</select>' +
                '<select id="rk-periode" aria-label="Periode">' + laporan.map((l) => '<option value="' + l.periode + '">' + esc(l.label) + '</option>').join('') + '<option value="semua">Semua periode</option></select>') +
            '<div class="card" id="rk-card"></div>';
        KK.bindFilterBox(view);
        const label = () => (st.periode === 'semua' ? 'Semua transaksi' : 'Transaksi ' + KK.bulanLabel(st.periode));
        const load = async () => {
            $('#rk-card').innerHTML = KK.skeleton();
            const list = await api('/api/transaksi?jenis=' + st.jenis + '&kategori=' + encodeURIComponent(st.kategori) + '&periode=' + st.periode);
            $('#rk-card').innerHTML = '<div class="card-head"><div><h2 class="card-title">' + esc(label()) + '</h2><p class="card-sub">' + list.length + ' transaksi ditampilkan</p></div></div>' +
                (list.length ? '<ul class="tx-list">' + list.map((t) => KK.txRow(t, false)).join('') + '</ul>' : KK.empty('Belum ada transaksi', 'Tidak ada transaksi yang cocok dengan filter.'));
        };
        $('#rk-jenis').addEventListener('change', (e) => { st.jenis = e.target.value; load().catch(KK.showPageError); });
        $('#rk-kategori').addEventListener('change', (e) => { st.kategori = e.target.value; load().catch(KK.showPageError); });
        $('#rk-periode').addEventListener('change', (e) => { st.periode = e.target.value; load().catch(KK.showPageError); });
        await load();
    };

    // ======================================================================
    // LAPORAN BULANAN
    // ======================================================================
    KK.pages.laporanBulanan = async (view) => {
        const [lap, pen] = await Promise.all([api('/api/laporan/bulanan'), api('/api/laporan/penunggak')]);
        const meta = KK.state.meta;
        const hariIni = KK.parseIso(meta.hariIni);
        const lewat = hariIni.d > meta.jatuhTempoHari;
        const bulanIni = lap.length ? KK.bulanNama(lap[0].periode) : '';
        view.innerHTML = '<p class="intro"><span>Ringkasan kondisi kas setiap periode, dihitung langsung dari riwayat transaksi.</span></p>' +
            '<div class="card table"><div class="row-head cols-lap"><span>Periode</span><span>Pemasukan</span><span>Pengeluaran</span><span>Saldo akhir</span><span>Status</span></div>' +
            lap.map((l) => '<div class="row cols-lap"><div class="cell name">' + esc(l.label) + '</div>' +
                '<div class="cell num-in" data-label="Pemasukan">' + rp(l.pemasukan) + '</div>' +
                '<div class="cell num-out" data-label="Pengeluaran">' + rp(l.pengeluaran) + '</div>' +
                '<div class="cell cell-amt" data-label="Saldo akhir">' + rp(l.saldoAkhir) + '</div>' +
                '<div class="cell" data-label="Status"><span class="chip ' + (l.status === 'Berjalan' ? 'chip-run' : 'chip-done') + '">' + esc(l.status) + '</span></div></div>').join('') + '</div>' +
            '<div class="note" style="margin-top:16px">' + icon('info', 20) + '<span><strong>Catatan:</strong> Per ' + esc(meta.hariIniLabel) + ', iuran ' + esc(bulanIni) + (lewat ? ' sudah melewati' : ' belum melewati') + ' jatuh tempo. Status Terlambat hanya berlaku setelah tanggal ' + meta.jatuhTempoHari + ' pada setiap periode.</span></div>' +
            '<section class="card" style="margin-top:18px"><div class="card-head"><div><h2 class="card-title">Daftar penunggak</h2><p class="card-sub">Anggota yang melewati tanggal jatuh tempo.</p></div></div>' +
            (pen.length ? '<div class="pen-list">' + pen.map((p) => '<div class="pen-card">' + KK.avatar(p.nama) + '<div><div class="name">' + esc(p.nama) + '</div><div class="sub">' + esc(p.periode.join(', ')) + ' · terlambat ' + p.hariTerlambat + ' hari</div></div><div class="pen-total">' + rp(p.total) + '</div></div>').join('') + '</div>' : KK.empty('Tidak ada penunggak', 'Semua iuran dibayar tepat waktu.')) + '</section>';
    };

    // ======================================================================
    // ADMIN: KELOLA IURAN
    // ======================================================================
    function pencatatOptions(sel) {
        return KK.state.meta.pencatat.map((n) => '<option' + (n === sel ? ' selected' : '') + '>' + esc(n) + '</option>').join('');
    }

    KK.pages.kelolaIuran = async (view, ctx) => {
        let periodes = await api('/api/iuran/periode');
        const st = { periode: (ctx && ctx.periode) || (periodes.find((p) => p.aktif) || periodes[0]).value };
        const draw = async () => {
            periodes = await api('/api/iuran/periode');
            const cur = periodes.find((p) => p.value === st.periode) || periodes[0];
            st.periode = cur.value;
            const data = cur.dibuat ? await api('/api/iuran?periode=' + cur.value) : [];
            const lunas = data.filter((d) => d.status === 'LUNAS').length;
            view.innerHTML = '<div class="intro"><span>Buat tagihan periode dan catat pembayaran anggota.</span><button type="button" class="btn btn-primary" id="ki-new">' + icon('receipt') + ' Buat periode baru</button></div>' +
                '<div class="card period-bar"><div><p class="card-sub">Periode aktif</p><select id="ki-periode" aria-label="Pilih periode">' +
                periodes.map((p) => '<option value="' + p.value + '"' + (p.value === cur.value ? ' selected' : '') + '>' + esc(p.label) + (p.dibuat ? '' : ' (belum dibuat)') + '</option>').join('') + '</select></div>' +
                (cur.dibuat ? '<div class="counts"><div><strong class="c-ok">' + lunas + '</strong><span>Lunas</span></div><div><strong class="c-wait">' + (data.length - lunas) + '</strong><span>Belum lunas</span></div></div>' : '') + '</div>' +
                '<div class="card table">' + (cur.dibuat
                    ? '<div class="row-head cols-5"><span>Anggota</span><span>Status</span><span>Tanggal bayar</span><span style="text-align:right">Aksi</span></div>' +
                      data.map((d) => '<div class="row cols-5"><div class="cell cell-name">' + KK.avatar(d.nama) + '<div><div class="name">' + esc(d.nama) + '</div><div class="sub">' + esc(d.nim) + '</div></div></div>' +
                          '<div class="cell cell-chip">' + KK.statusChip(d.status) + '</div>' +
                          '<div class="cell" data-label="Tanggal bayar">' + tgl(d.tanggalBayar) + (d.dicatatOleh ? ' · ' + esc(d.dicatatOleh) : '') + '</div>' +
                          '<div class="cell cell-actions">' + (d.status === 'LUNAS' ? '<span class="sub">Sudah lunas</span>' : '<button type="button" class="btn btn-soft btn-sm" data-lunas="' + d.id + '">' + icon('check', 18) + ' Tandai lunas</button>') + '</div></div>').join('')
                    : KK.empty('Tagihan ' + cur.label + ' belum dibuat', 'Buat tagihan agar setiap anggota aktif tercatat dan bisa dipantau.', '<button type="button" class="btn btn-primary" data-buat="' + cur.value + '">Buat tagihan ' + esc(cur.label) + '</button>')) + '</div>';

            $('#ki-periode').addEventListener('change', (e) => { st.periode = e.target.value; draw().catch(KK.showPageError); });
            $('#ki-new').addEventListener('click', () => bukaBuatPeriode(periodes, draw, st));
            $$('[data-buat]', view).forEach((b) => b.addEventListener('click', () => buatPeriode(b.dataset.buat, draw, st, b)));
            $$('[data-lunas]', view).forEach((b) => b.addEventListener('click', () => {
                const d = data.find((x) => String(x.id) === b.dataset.lunas);
                bukaLunas(d, draw);
            }));
        };
        await draw();
    };

    async function buatPeriode(value, draw, st, btn) {
        try {
            if (btn) KK.setBusy(btn, true);
            const res = await api('/api/iuran/periode', { method: 'POST', body: { periode: value } });
            KK.toast('Tagihan ' + res.label + ' berhasil dibuat.');
            st.periode = res.value;
            await draw();
            return true;
        } catch (e) {
            if (btn) KK.setBusy(btn, false);
            KK.toast(e.message, 'error');
            return false;
        }
    }

    function bukaBuatPeriode(periodes, draw, st) {
        const now = KK.parseIso(KK.state.meta.hariIni);
        const tahun = [now.y - 1, now.y, now.y + 1];
        const dibuat = new Set(periodes.filter((p) => p.dibuat).map((p) => p.value));
        let bulanDefault = now.m, tahunDefault = now.y;
        for (let i = 0; i < 4; i++) {
            const m = ((now.m - 1 + i) % 12) + 1, y = now.y + Math.floor((now.m - 1 + i) / 12);
            if (!dibuat.has(y + '-' + String(m).padStart(2, '0'))) { bulanDefault = m; tahunDefault = y; break; }
        }
        const namaBulan = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
        const sh = KK.sheet('Buat periode iuran',
            '<form id="bp-form" novalidate><p class="muted" style="margin-bottom:16px">Tagihan ' + KK.rp(KK.state.meta.nominalIuran) + ' akan dibuat untuk setiap anggota aktif. Jatuh tempo tanggal ' + KK.state.meta.jatuhTempoHari + '.</p>' +
            '<div class="grid-fields"><div class="field"><label for="bp-bulan">Bulan</label><select id="bp-bulan">' + namaBulan.map((n, i) => '<option value="' + (i + 1) + '"' + (i + 1 === bulanDefault ? ' selected' : '') + '>' + n + '</option>').join('') + '</select></div>' +
            '<div class="field"><label for="bp-tahun">Tahun</label><select id="bp-tahun">' + tahun.map((y) => '<option' + (y === tahunDefault ? ' selected' : '') + '>' + y + '</option>').join('') + '</select></div></div>' +
            '<div class="sheet-actions"><button type="button" class="btn btn-ghost" data-close>Batal</button><button type="submit" class="btn btn-primary">Buat tagihan</button></div></form>');
        $('#bp-form', sh.el).addEventListener('submit', async (e) => {
            e.preventDefault();
            const value = $('#bp-tahun', sh.el).value + '-' + String($('#bp-bulan', sh.el).value).padStart(2, '0');
            const btn = $('button[type=submit]', sh.el);
            KK.setBusy(btn, true);
            if (await buatPeriode(value, draw, st, null)) sh.close(); else KK.setBusy(btn, false);
        });
    }

    function bukaLunas(d, draw) {
        const meta = KK.state.meta;
        const sh = KK.sheet('Tandai lunas',
            '<form id="lunas-form" novalidate><div class="sheet-summary"><strong>' + esc(d.nama) + '</strong><span class="muted">' + esc(d.periodeLabel) + ' · ' + KK.rp(d.nominal) + '</span></div>' +
            '<div class="field"><label for="ln-tgl">Tanggal bayar</label><input id="ln-tgl" type="date" max="' + meta.hariIni + '" value="' + meta.hariIni + '"></div>' +
            '<div class="field"><label for="ln-oleh">Dicatat oleh</label><select id="ln-oleh">' + pencatatOptions() + '</select></div>' +
            '<p id="ln-err" class="form-error" role="alert" hidden></p>' +
            '<div class="sheet-actions"><button type="button" class="btn btn-ghost" data-close>Batal</button><button type="submit" class="btn btn-primary">Tandai lunas</button></div></form>');
        $('#lunas-form', sh.el).addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = $('button[type=submit]', sh.el), err = $('#ln-err', sh.el);
            err.hidden = true;
            KK.setBusy(btn, true);
            try {
                await api('/api/iuran/' + d.id + '/lunas', { method: 'POST', body: { tanggalBayar: $('#ln-tgl', sh.el).value, dicatatOleh: $('#ln-oleh', sh.el).value } });
                sh.close();
                KK.toast('Iuran ' + d.nama + ' ditandai lunas. Saldo kas bertambah.');
                await draw();
            } catch (ex) { err.textContent = ex.message; err.hidden = false; KK.setBusy(btn, false); }
        });
    }

    // ======================================================================
    // ADMIN: CATAT TRANSAKSI
    // ======================================================================
    KK.pages.catatTransaksi = async (view) => {
        const meta = KK.state.meta;
        let saldo = (await api('/api/saldo')).saldo;
        let tab = 'MASUK';
        const draw = () => {
            const masuk = tab === 'MASUK';
            view.innerHTML = '<p class="intro"><span>Tambahkan donasi atau pengeluaran baru ke kas.</span></p>' +
                '<div class="money-hero"><small>Saldo tersedia</small><strong id="ct-saldo">' + KK.rp(saldo) + '</strong></div>' +
                '<div class="card form-card"><div class="segmented" role="tablist" aria-label="Jenis transaksi">' +
                '<button type="button" role="tab" aria-selected="' + masuk + '" data-tab="MASUK">Pemasukan (Donasi)</button>' +
                '<button type="button" role="tab" aria-selected="' + !masuk + '" data-tab="KELUAR">Pengeluaran</button></div>' +
                '<form id="ct-form" novalidate>' +
                (masuk
                    ? '<div class="field"><label for="ct-ket">Nama donatur</label><input id="ct-ket" type="text" placeholder="Contoh: Kak Andi (Alumni 2020)" maxlength="150" autocomplete="off"></div>'
                    : '<div class="grid-fields"><div class="field"><label for="ct-kat">Kategori</label><select id="ct-kat">' + meta.kategoriPengeluaran.map((k) => '<option>' + esc(k) + '</option>').join('') + '</select></div>' +
                      '<div class="field"><label for="ct-ket">Keperluan</label><input id="ct-ket" type="text" placeholder="Contoh: Konsumsi rapat" maxlength="150" autocomplete="off"></div></div>') +
                '<div class="grid-fields"><div class="field"><label for="ct-nom">Nominal</label><input id="ct-nom" type="text" inputmode="numeric" placeholder="Rp0" autocomplete="off" aria-describedby="ct-nom-err"><p id="ct-nom-err" class="form-error" role="alert" hidden></p></div>' +
                '<div class="field"><label for="ct-tgl">Tanggal</label><input id="ct-tgl" type="date" max="' + meta.hariIni + '" value="' + meta.hariIni + '"></div></div>' +
                '<div class="grid-fields"><div class="field"><label for="ct-oleh">Dicatat oleh</label><select id="ct-oleh">' + pencatatOptions() + '</select></div>' +
                '<div class="field"><label for="ct-bukti">Bukti / tautan nota</label><input id="ct-bukti" type="text" placeholder="Tulis catatan atau tempel tautan" maxlength="400" autocomplete="off"></div></div>' +
                '<p id="ct-err" class="form-error" role="alert" hidden></p>' +
                '<div class="form-actions"><button type="submit" class="btn btn-primary" id="ct-save">' + icon('check', 20) + ' Simpan transaksi</button></div></form></div>';

            const nom = $('#ct-nom'), errNom = $('#ct-nom-err'), save = $('#ct-save');
            const cekSaldo = (v) => {
                const lebih = !masuk && v > saldo;
                nom.classList.toggle('invalid', lebih);
                errNom.hidden = !lebih;
                if (lebih) errNom.textContent = 'Pengeluaran melebihi saldo kas (' + KK.rp(saldo) + '). Transaksi ditolak.';
                save.disabled = lebih;
            };
            KK.bindMoneyInput(nom, cekSaldo);
            $$('[data-tab]', view).forEach((b) => b.addEventListener('click', () => { tab = b.dataset.tab; draw(); }));
            $('#ct-form').addEventListener('submit', async (e) => {
                e.preventDefault();
                const err = $('#ct-err');
                err.hidden = true;
                const nominal = Number(nom.dataset.value);
                const body = {
                    jenis: tab, kategori: masuk ? null : $('#ct-kat').value, nominal: nominal,
                    tanggal: $('#ct-tgl').value, keterangan: $('#ct-ket').value, dicatatOleh: $('#ct-oleh').value, bukti: $('#ct-bukti').value
                };
                KK.setBusy(save, true);
                try {
                    const t = await api('/api/transaksi', { method: 'POST', body: body });
                    saldo = (await api('/api/saldo')).saldo;
                    KK.toast((masuk ? 'Donasi' : 'Pengeluaran') + ' ' + KK.rp(t.nominal) + ' berhasil dicatat.');
                    draw();
                } catch (ex) {
                    KK.setBusy(save, false);
                    err.textContent = ex.message;
                    err.hidden = false;
                    if (ex.status === 400) saldo = (await api('/api/saldo').catch(() => ({ saldo: saldo }))).saldo;
                }
            });
        };
        draw();
    };

    // ======================================================================
    // ADMIN: KELOLA ANGGOTA
    // ======================================================================
    KK.pages.kelolaAnggota = async (view) => {
        const draw = async () => {
            const list = await api('/api/anggota');
            const aktif = list.filter((m) => m.active).length;
            view.innerHTML = '<div class="intro"><span>' + aktif + ' anggota aktif terdaftar' + (list.length > aktif ? ' · ' + (list.length - aktif) + ' nonaktif' : '') + '</span><button type="button" class="btn btn-primary" id="ka-add">' + icon('user-plus') + ' Tambah anggota</button></div>' +
                '<div class="card table">' + (list.length ? list.map((m) => '<div class="row cols-ang"><div class="cell cell-name">' + KK.avatar(m.nama, m.active ? '' : '') + '<div><div class="name">' + esc(m.nama) + '</div><div class="sub">' + esc(m.nim) + ' · ' + (m.active ? 'Aktif' : 'Nonaktif') + '</div></div></div>' +
                    '<div class="cell cell-actions"><button type="button" class="btn btn-ghost btn-sm" data-edit="' + m.id + '">Ubah</button>' +
                    '<button type="button" class="btn ' + (m.active ? 'btn-danger' : 'btn-soft') + ' btn-sm" data-toggle="' + m.id + '">' + (m.active ? 'Nonaktifkan' : 'Aktifkan') + '</button></div></div>').join('')
                    : KK.empty('Belum ada anggota', 'Tambahkan anggota pertama untuk mulai membuat tagihan iuran.')) + '</div>';
            $('#ka-add').addEventListener('click', () => bukaAnggota(null, draw));
            $$('[data-edit]', view).forEach((b) => b.addEventListener('click', () => bukaAnggota(list.find((m) => String(m.id) === b.dataset.edit), draw)));
            $$('[data-toggle]', view).forEach((b) => b.addEventListener('click', async () => {
                const m = list.find((x) => String(x.id) === b.dataset.toggle);
                if (m.active && !window.confirm('Nonaktifkan ' + m.nama + '? Anggota tidak akan ditagih iuran baru dan akunnya tidak bisa masuk.')) return;
                try {
                    await api('/api/anggota/' + m.id + '/status', { method: 'PATCH', body: { active: !m.active } });
                    KK.toast(m.nama + (m.active ? ' dinonaktifkan.' : ' diaktifkan kembali.'));
                    await draw();
                } catch (ex) { KK.toast(ex.message, 'error'); }
            }));
        };
        await draw();
    };

    function bukaAnggota(m, draw) {
        const sh = KK.sheet(m ? 'Ubah anggota' : 'Tambah anggota',
            '<form id="ag-form" novalidate><div class="field"><label for="ag-nama">Nama lengkap</label><input id="ag-nama" type="text" maxlength="120" value="' + esc(m ? m.nama : '') + '" autocomplete="off"></div>' +
            '<div class="field"><label for="ag-nim">NIM</label><input id="ag-nim" type="text" inputmode="numeric" maxlength="40" value="' + esc(m ? m.nim : '') + '" autocomplete="off">' +
            (m ? '' : '<p class="hint">Akun login anggota dibuat otomatis: username = NIM.</p>') + '</div>' +
            '<p id="ag-err" class="form-error" role="alert" hidden></p>' +
            '<div class="sheet-actions"><button type="button" class="btn btn-ghost" data-close>Batal</button><button type="submit" class="btn btn-primary">Simpan</button></div></form>');
        $('#ag-form', sh.el).addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = $('button[type=submit]', sh.el), err = $('#ag-err', sh.el);
            err.hidden = true;
            KK.setBusy(btn, true);
            try {
                const body = { nama: $('#ag-nama', sh.el).value, nim: $('#ag-nim', sh.el).value };
                await api(m ? '/api/anggota/' + m.id : '/api/anggota', { method: m ? 'PUT' : 'POST', body: body });
                sh.close();
                KK.toast(m ? 'Data anggota diperbarui.' : 'Anggota berhasil ditambahkan.');
                await draw();
            } catch (ex) { err.textContent = ex.message; err.hidden = false; KK.setBusy(btn, false); }
        });
    }

    // ======================================================================
    // ADMIN: LOG AKTIVITAS
    // ======================================================================
    KK.pages.logAktivitas = async (view) => {
        const list = await api('/api/log');
        view.innerHTML = '<p class="intro"><span>Jejak perubahan data untuk akuntabilitas.</span></p><div class="card">' +
            (list.length ? '<ul class="timeline">' + list.map((l) => '<li class="tl-item"><span class="tl-ic">' + icon('check', 20) + '</span><div><div class="tl-head">' + esc(l.aksi) + ' <span class="tl-tag">' + esc(l.oleh) + '</span></div><div class="tl-detail">' + esc(l.detail) + '</div><div class="tl-time">' + esc(KK.waktu(l.waktu)) + '</div></div></li>').join('') + '</ul>'
                : KK.empty('Belum ada aktivitas', 'Perubahan data akan tercatat di sini.')) + '</div>';
    };
})();

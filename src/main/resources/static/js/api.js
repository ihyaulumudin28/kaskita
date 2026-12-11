/* api.js - pemanggil API backend (same-origin, sesi lewat cookie) */
(function () {
    const KK = window.KK;

    class ApiError extends Error {
        constructor(message, status) { super(message); this.status = status; }
    }
    KK.ApiError = ApiError;

    KK.api = async function (path, opts) {
        opts = opts || {};
        const init = { method: opts.method || 'GET', credentials: 'same-origin', headers: { Accept: 'application/json' } };
        if (opts.form) {
            init.headers['Content-Type'] = 'application/x-www-form-urlencoded';
            init.body = new URLSearchParams(opts.form).toString();
        } else if (opts.body !== undefined) {
            init.headers['Content-Type'] = 'application/json';
            init.body = JSON.stringify(opts.body);
        }
        let res;
        try {
            res = await fetch(path, init);
        } catch (e) {
            throw new ApiError('Tidak dapat terhubung ke server. Periksa koneksi atau pastikan aplikasi berjalan.', 0);
        }
        const text = await res.text();
        let data = null;
        if (text) { try { data = JSON.parse(text); } catch (e) { data = null; } }
        if (!res.ok) {
            if (res.status === 401 && !path.startsWith('/api/auth/login') && KK.onUnauthorized) KK.onUnauthorized();
            throw new ApiError((data && data.message) || 'Terjadi kesalahan (kode ' + res.status + ').', res.status);
        }
        return data;
    };
})();

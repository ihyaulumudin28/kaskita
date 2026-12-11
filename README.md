# KasKita - Website Kas Organisasi Mahasiswa

Website pengelolaan kas organisasi yang **transparan**: anggota dapat melihat saldo, riwayat kas, donasi, dan status iuran semua anggota secara langsung, sedangkan admin (bendahara) mencatat iuran, donasi, dan pengeluaran.

**Teknologi:** Java 17 + Spring Boot 3 (Spring Web, Spring Data JPA, Spring Security), database H2 (file), frontend HTML + CSS + JavaScript (tanpa framework) yang disajikan oleh Spring Boot sendiri, sehingga cukup **satu aplikasi** dan **satu alamat**.

---

## 1. Cara menjalankan di VS Code (dari nol)

### a. Pasang yang dibutuhkan (sekali saja)
1. **JDK 17** (disarankan Temurin dari adoptium.net). Cek di terminal: `java -version` harus menampilkan versi 17 atau lebih baru.
2. **Visual Studio Code**, lalu pasang ekstensi **Extension Pack for Java** (Microsoft) dan **Spring Boot Extension Pack** (VMware).
3. Maven **tidak perlu dipasang manual**: proyek ini membawa `mvnw` yang mengunduh Maven sendiri saat pertama kali dipakai.

### b. Buka proyek
1. Ekstrak ZIP. Di VS Code pilih **File > Open Folder** lalu pilih folder **`kaskita`** (yang berisi `pom.xml`, bukan folder di atasnya).
2. Tunggu VS Code selesai memuat proyek Java (indikator di pojok kiri bawah). Jika muncul pertanyaan *"Trust the authors?"* pilih **Yes**.

### c. Jalankan
Buka terminal VS Code (**Terminal > New Terminal**), lalu:

- **Windows:** `.\mvnw.cmd spring-boot:run`
- **macOS / Linux:** `sh mvnw spring-boot:run` (atau `./mvnw spring-boot:run` bila file sudah executable)

Pertama kali akan mengunduh Maven dan semua dependensi (butuh internet, beberapa menit). Tunggu sampai muncul tulisan seperti `Started KasKitaApplication in ... seconds`.

Alternatif lewat tombol: buka `src/main/java/com/kaskita/KasKitaApplication.java`, klik **Run** di atas `main`.

### d. Buka di browser
Alamat: **http://localhost:8080**

| Peran | Username | Password |
|---|---|---|
| Admin (bendahara + partner, satu akun bersama) | `admin` | `admin123` |
| Anggota (contoh) | `anggota` | `anggota123` |

Di halaman login, kotak **Akun demo** menampilkan akun ini dan bisa diketuk untuk mengisi otomatis.
Berhenti: tekan **Ctrl+C** di terminal.

### e. Masalah yang sering muncul
| Masalah | Solusi |
|---|---|
| `Port 8080 was already in use` | Jalankan dengan port lain: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` lalu buka `localhost:8081` |
| `release version 17 not supported` / `invalid target release` | JDK Anda lebih lama dari 17. Pasang JDK 17+ dan pastikan `java -version` benar |
| Gagal mengunduh Maven/dependensi | Periksa internet. Jika kampus memblokir, gunakan hotspot sekali saja untuk unduhan awal |
| Ingin mengulang dari data awal | Hentikan aplikasi, hapus folder `data/` (database), jalankan lagi |
| Mengubah file di `static/` tidak terlihat | Tekan **Ctrl+F5** di browser |

---

## 2. Memakai data sendiri (bukan data contoh)

Semua pengaturan ada di `src/main/resources/application.properties`:

| Pengaturan | Fungsi |
|---|---|
| `kaskita.pencatat=Raka,Nadia` | Nama pilihan pada kolom **Dicatat oleh**. Ganti dengan nama asli bendahara dan partner |
| `kaskita.admin-display-name` | Nama yang tampil untuk akun admin |
| `kaskita.admin-username` / `kaskita.admin-password` | Akun admin. **Wajib diganti sebelum hosting** |
| `kaskita.nominal-iuran=10000` | Iuran per anggota per bulan |
| `kaskita.jatuh-tempo-hari=28` | Batas bayar setiap bulan (setelahnya berstatus Terlambat) |
| `kaskita.seed-demo-data=false` | Mulai **kosong** (tanpa 12 anggota dan transaksi contoh) |
| `kaskita.demo-mode=false` | Sembunyikan kotak akun demo di halaman login (wajib untuk hosting publik) |

Langkah memulai data asli: set `seed-demo-data=false` dan `demo-mode=false`, hapus folder `data/`, jalankan, masuk sebagai admin, lalu **Kelola Anggota > Tambah anggota** (akun login anggota otomatis dibuat: username = NIM, password awal `kaskita123`), kemudian **Kelola Iuran > Buat periode baru**.

---

## 3. Fitur

**Semua pengguna (hanya lihat):** Beranda (saldo, ringkasan bulan ini dengan perbandingan bulan lalu, grafik arus kas 4 bulan, donat status iuran, transaksi terbaru), Status Iuran (cari, filter status dan periode), Riwayat Kas (filter jenis, kategori, periode, termasuk bukti), Laporan Bulanan (+ daftar penunggak).

**Admin:** Kelola Iuran (buat periode, tandai lunas), Catat Transaksi (donasi dan pengeluaran), Kelola Anggota (tambah, ubah, nonaktifkan), Log Aktivitas.

**Tampilan:** responsif; di HP memakai navigasi bawah, tabel menjadi kartu, filter berupa panel dari bawah.

## 4. Proses bisnis dan aturan

1. **Iuran:** admin membuat periode (misal Desember 2026) -> sistem membuat tagihan Rp10.000 untuk setiap anggota aktif (status *Belum bayar*) -> anggota membayar ke bendahara -> admin **Tandai lunas** -> sistem otomatis mencatat **pemasukan "Iuran"** dan saldo bertambah.
2. **Donasi:** admin mencatat nama donatur, nominal, tanggal -> pemasukan "Donasi", langsung terlihat semua anggota.
3. **Pengeluaran:** admin mencatat kategori, keperluan, nominal, bukti -> **ditolak jika melebihi saldo kas**.
4. **Status iuran:** *Lunas* (ada tanggal bayar); *Belum bayar* (belum lewat tanggal 28); *Terlambat* (lewat tanggal 28 dan belum bayar), dihitung otomatis dari tanggal hari ini, tanpa denda.
5. **Saldo** tidak disimpan, melainkan dihitung dari seluruh transaksi (pemasukan dikurangi pengeluaran), sehingga selalu konsisten.
6. Setiap perubahan tercatat di **Log Aktivitas**; setiap transaksi punya kolom **Dicatat oleh**.

## 5. Struktur proyek

```
kaskita/
  pom.xml, mvnw, mvnw.cmd, Dockerfile
  src/main/java/com/kaskita/
    KasKitaApplication.java
    config/       KasKitaProperties, AppConfig (jam WIB), DataSeeder (data awal)
    security/     SecurityConfig (login sesi, aturan akses), UserDetailsServiceImpl
    model/        AppUser, Member, Due (tagihan), CashTransaction, ActivityLog + enum
    repository/   antarmuka Spring Data JPA
    service/      TransactionService, DueService, MemberService, ReportService, IuranRules, ...
    controller/   REST: Auth, Meta, Report, Due, Transaction, Member, Log
    dto/          bentuk data JSON (record)
    exception/    BusinessException, ResourceNotFoundException, GlobalExceptionHandler
  src/main/resources/
    application.properties
    static/       index.html, css/style.css, js/{utils,api,ui,pages,app}.js
  screenshot/     pratinjau tampilan desktop dan HP
```

## 6. Daftar API (semua di bawah `/api`)

| Method | Alamat | Akses |
|---|---|---|
| POST | `/auth/login` (form: username, password) | publik |
| POST | `/auth/logout`, GET `/auth/me`, GET `/auth/info` | login / publik |
| GET | `/meta`, `/dashboard`, `/saldo` | login |
| GET | `/iuran?periode=yyyy-MM`, `/iuran/periode` | login |
| POST | `/iuran/periode`, `/iuran/{id}/lunas` | **admin** |
| GET | `/transaksi?jenis=&kategori=&periode=` | login |
| POST | `/transaksi` | **admin** |
| GET | `/laporan/bulanan`, `/laporan/penunggak` | login |
| GET/POST/PUT/PATCH | `/anggota`, `/anggota/{id}`, `/anggota/{id}/status` | **admin** |
| GET | `/log` | **admin** |

## 7. Hosting
Proyek siap dikemas: `mvn clean package` menghasilkan `target/kaskita.jar` (jalankan `java -jar target/kaskita.jar`), dan tersedia `Dockerfile` untuk layanan yang mendukung Docker. Perhatikan: database H2 berupa file; sebagian hosting gratis menghapus file lokal saat aplikasi restart, jadi periksa dukungan penyimpanan layanan yang dipilih. Sebelum online: ganti password admin, set `kaskita.demo-mode=false`, dan pertimbangkan mengaktifkan kembali proteksi CSRF (lihat komentar di `SecurityConfig`).

## 8. Catatan pengujian
Kode diperiksa dengan: kompilasi seluruh kelas Java; uji logika service (angka sama dengan desain: saldo Rp1.550.000, arus kas 4 bulan, status iuran 7/5/0, aturan saldo dan status Terlambat); dan uji end-to-end di browser (login, semua halaman, fitur admin, pembatasan peran, tampilan HP).

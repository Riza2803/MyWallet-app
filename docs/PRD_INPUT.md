# My Wallet 2.0: PRD Input Document

Dokumen ini disiapkan sebagai bahan input untuk PRD Generator guna menghasilkan PRD final, flowchart, diagram sistem, ERD, dan rancangan UI/UX. Seluruh keputusan produk dan prioritas (`P0`, `P1`, `P2`) telah disepakati bersama pemilik produk dengan pendekatan Ponytail (fokus pada alur pencatatan harian tercepat tanpa fitur berlebih di fase awal).

---

## 1. Product Overview

**My Wallet 2.0** adalah aplikasi pencatatan keuangan pribadi dan bisnis skala kecil (`RZ Group`) berbasis Android native (Kotlin + Jetpack Compose + Material 3). Aplikasi ini merupakan full rewrite dari MyWallet 1.0 (React Native / Expo) dengan tetap mempertahankan nama aplikasi dan repository GitHub yang sama.

Fokus utama My Wallet 2.0 adalah memangkas gesekan pencatatan transaksi harian melalui deteksi otomatis notifikasi bank/e-wallet (`NotificationListenerService`) dan input suara bahasa Indonesia on-device (`SpeechRecognizer`), sambil tetap menjaga seluruh pemrosesan data 100% lokal tanpa server atau API berbayar.

---

## 2. Existing Application Analysis

Ringkasan lengkap tersedia pada [LEGACY_AUDIT.md](docs/LEGACY_AUDIT.md). Poin utama dari source code lama:

- **Stack lama**: React Native `0.88.1`, Expo SDK `58`, TypeScript, SQLite lokal (`wallet_riza.db`), dan `localStorage` untuk web.
- **Arsitektur lama**: satu layar utama (`App.tsx`) dengan 5 modal (`AddTransactionModal`, `ManageAccountsModal`, `EditProfileModal`, `NotificationModal`, `OnboardingModal`).
- **Fitur yang berjalan**: ringkasan saldo dan net cashflow, filter periode (`Hari`, `Minggu`, `Bulan`, `Tahun`), transaksi `EXPENSE`/`INCOME`, multi-akun, kategori kustom (ikon + warna), dan pengingat tagihan dengan notifikasi lokal.
- **Celah dan bug kritis versi lama**:
  1. Bug instalasi baru pada `src/db/database.ts` menyebabkan 9 `DEFAULT_CATEGORIES` terlewati dan tidak masuk ke SQLite.
  2. `updateAccount` SQLite mengabaikan pembaruan warna dan ikon.
  3. Pengambilan tanggal memakai `toISOString().split('T')[0]` (UTC) sehingga transaksi pukul 00:00 sampai 06:59 WIB tercatat ke tanggal kemarin.
  4. Tidak ada `FOREIGN KEY`, fitur edit transaksi, `TRANSFER` antar-wallet, maupun fitur backup/ekspor.
  5. Mengetuk item transaksi langsung memicu dialog hapus.
  6. Notifikasi pengingat yang sudah dijadwalkan tidak bisa dibatalkan saat item dihapus atau diselesaikan.
  7. Tidak ada atribut aksesibilitas dan beberapa kombinasi warna gagal rasio kontras WCAG AA 4.5:1.
  8. Akses native Android seperti `NotificationListenerService` untuk auto-tracking tidak didukung secara stabil di workflow Expo terkelola tanpa kode native.

---

## 3. Problem Statement

Pencatatan keuangan manual yang membutuhkan banyak ketukan membuat pengguna mudah lupa atau malas mencatat transaksi kecil sehari-hari. Akibatnya, saldo tercatat cepat tidak sinkron dengan saldo nyata di rekening, e-wallet, dan uang tunai. Selain itu, pengguna membutuhkan pemisahan yang jelas antara pengeluaran pribadi dan keuangan bisnis `RZ Group` tanpa harus memasang dua aplikasi berbeda atau mengirim data finansial sensitif ke server pihak ketiga.

---

## 4. Product Objectives

1. Mengurangi langkah pencatatan transaksi harian lewat deteksi notifikasi bank/e-wallet dan input suara bahasa Indonesia on-device.
2. Menyediakan satu tempat pencatatan offline untuk keuangan pribadi dan bisnis `RZ Group` dengan saldo masing-masing wallet yang akurat.
3. Memperbaiki seluruh celah integritas data dari versi 1.0 (waktu lokal, relasi data yang ketat, edit transaksi, transfer internal, serta backup dan restore).
4. Memastikan aplikasi dapat dikompilasi lokal secara gratis di macOS Intel dan diuji langsung di Google Pixel 6 Pro.

---

## 5. Target User

- **Pengguna utama**: pemilik aplikasi (penggunaan personal harian dan pengelola keuangan `RZ Group`) pada perangkat Android pribadi (Google Pixel 6 Pro).
- **Karakteristik**: melakukan banyak transaksi mikro harian (tunai, QRIS, transfer bank, e-wallet), ingin pencatatan selesai dalam hitungan detik, peduli privasi data lokal, dan tidak ingin bergantung pada langganan cloud atau login akun.

---

## 6. Functional Requirements

### FR-1: Automatic Transaction Tracking (`P0`)
- Aplikasi mendengarkan notifikasi masuk melalui `NotificationListenerService` untuk aplikasi bank dan e-wallet target yang diaktifkan pengguna: **blu by BCA Digital**, **Superbank**, **SeaBank**, **Bank Jago**, **DANA**, dan **ShopeePay**.
- Parser lokal mengekstrak nominal, jenis transaksi (`INCOME` / `EXPENSE` / indikasi `TRANSFER`), sumber dana, deskripsi singkat/merchant, dan timestamp lokal.
- Sistem wajib menyaring dan mengabaikan notifikasi OTP, kode verifikasi, login alert, iklan/promo, dan saldo informasi non-transaksi.
- Sistem mendeteksi duplikasi berdasarkan kombinasi paket aplikasi, nominal, waktu berdekatan, dan teks inti notifikasi.
- **Aturan penyimpanan otomatis**: apabila parser berhasil mengekstrak nominal, jenis transaksi, dan sumber dana dengan jelas, transaksi **langsung disimpan dan memperbarui saldo wallet secara otomatis** (disertai notifikasi lokal ringkas agar pengguna bisa mengoreksi cepat jika perlu). Antrean/bottom sheet konfirmasi hanya ditampilkan apabila informasi transaksi belum jelas atau ambigu.

### FR-2: Voice Transaction Input (`P0`)
- Pengguna dapat menekan tombol suara untuk merekam kalimat transaksi bahasa Indonesia sehari-hari (contoh: `"Gue tadi beli bakso 15 ribu pakai cash."`).
- Pengenalan suara memakai Android `SpeechRecognizer` dengan prioritas mode on-device tanpa API berbayar.
- Tersedia input teks dengan parser yang sama sebagai fallback ketika suara tidak memungkinkan (tempat ramai atau pengenalan suara tidak tersedia).
- Parser mengekstrak: Jenis (`EXPENSE` / `INCOME` / `TRANSFER`), Nominal (mendukung pola `"15 ribu"`, `"15rb"`, `"2,5 juta"`, `"15000"`), Kategori, Deskripsi, dan Sumber Dana (`Cash`, nama bank, atau e-wallet).
- Sebelum menyimpan, aplikasi menampilkan confirmation bottom sheet berisi seluruh hasil ekstraksi yang dapat dikoreksi pengguna secara langsung.

### FR-3: Manual Transaction Input & Management (`P0`)
- Formulir tambah transaksi cepat untuk Pemasukan (`INCOME`) dan Pengeluaran (`EXPENSE`) dengan pemilihan tanggal dan waktu lokal, nominal, wallet, kategori, scope (`Personal` / `RZ Group`), dan catatan opsional.
- Pengguna dapat membuka detail, mengedit semua field transaksi, dan menghapus transaksi dengan konfirmasi.

### FR-4: Multiple Wallet (`P0`)
- Mendukung pembuatan, edit, dan nonaktifkan/hapus wallet dengan kategori tipe: `Cash`, `Bank`, `E-Wallet`, `Tabungan`, dan `Modal Bisnis`.
- Setiap wallet memiliki nama, saldo awal/berjalan, warna, ikon, dan **terikat pada satu scope** (`Personal` atau `RZ Group`) sehingga saldo serta arus kas pribadi dan bisnis terpisah bersih.

### FR-5: Internal Transfer (`P0`)
- Pengguna dapat mencatat perpindahan saldo dari satu wallet ke wallet lain (misal tarik tunai ATM ke Cash, atau top-up e-wallet dari rekening bank), opsional dengan biaya admin.
- Saldo wallet asal berkurang dan wallet tujuan bertambah dalam satu transaksi database atomik.
- Transaksi `TRANSFER` tidak dihitung ke total Pemasukan maupun Pengeluaran pada dashboard dan laporan.

### FR-6: Personal & Business Finance (`P0`)
- Aplikasi memisahkan transaksi dan saldo `Personal` dengan `RZ Group`.
- Tersedia switcher filter global pada dashboard (`Semua`, `Personal`, `RZ Group`) sehingga pengguna dapat melihat kondisi pribadi, bisnis, atau gabungan.

### FR-7: Dashboard & Analytics (`P0` Ringkas, `P1` Grafik)
- **P0**: Bagian atas dashboard menampilkan saldo `Personal` dan saldo `RZ Group` secara terpisah (serta total gabungan dan arus kas periode ketika mode `Semua` dipilih), total pemasukan, total pengeluaran, daftar riwayat transaksi, serta filter berdasarkan periode (`Hari`, `Minggu`, `Bulan`, `Tahun`), kategori, dan wallet.
- **P1**: Grafik pengeluaran per kategori dan tren arus kas periode.

### FR-8: Backup, Restore & Export (`P0`)
- Backup dan restore database lokal (format JSON terstruktur atau snapshot Room `.db`) menggunakan Android Storage Access Framework (`SAF`) agar file dapat disimpan ke penyimpanan lokal atau Google Drive milik pengguna secara manual.
- Ekspor riwayat transaksi ke file CSV (bermanfaat untuk rekap pribadi maupun laporan `RZ Group`).

### FR-9: Bill Reminders & Local Notifications (`P1`)
- Pencatatan pengingat tagihan (judul, nominal opsional, tanggal dan jam lokal, status selesai).
- Penjadwalan notifikasi lokal Android dan pembatalan otomatis alarm OS saat pengingat ditandai selesai atau dihapus.

### FR-10: Budgeting Bulanan (`P1`)
- Penetapan batas pengeluaran bulanan per kategori (terutama untuk pos pengeluaran harian) dengan indikator progres pemakaian.

---

## 7. Non-Functional Requirements

- **Arsitektur & Performa**: 100% offline-first; waktu buka layar utama dan simpan transaksi manual/suara terasa instan (target < 1 detik untuk query lokal Room).
- **Kompatibilitas**: berjalan lancar di Google Pixel 6 Pro (Android modern) serta target minSdk yang relevan untuk `NotificationListenerService` dan `SpeechRecognizer` on-device.
- **Keamanan & Aksesibilitas**: semua elemen interaktif memenuhi standar target sentuh minimal 48dp, memiliki `contentDescription` / semantics Compose yang jelas, dan rasio kontras warna Material 3 minimal 4.5:1 untuk teks normal.
- **Kemandirian**: zero biaya API bulanan, zero backend wajib, dapat dikompilasi lokal menggunakan Gradle dan JDK 17 di macOS Intel.
- **Reliabilitas Data**: seluruh operasi saldo (tambah, edit, hapus, transfer, restore) wajib berjalan dalam transaksi database atomik (`@Transaction` Room) dan memakai waktu lokal perangkat.

---

## 8. Existing Features to Retain

1. **Identitas visual hangat + Dark Mode**: palet utama kuning hangat (`#F9D938`), latar canvas alabaster (`#F6F5EE`), kartu putih bersih (`#FFFFFF`), dan aksen pastel kategori (`coral`, `lavender`, `mint`) yang diadaptasi ke Material 3 Light Mode dan Dark Mode dengan rasio kontras memenuhi WCAG AA.
2. **Filter multi-periode cepat**: navigasi `Hari`, `Minggu`, `Bulan`, `Tahun` dengan stepper mundur/maju dan reset ke periode saat ini.
3. **Multi-wallet dan kategori kustom**: manajemen akun beserta pilihan warna/ikon, serta tambah/hapus kategori kustom.
4. **Haptic feedback**: umpan balik taktil ringan pada aksi konfirmasi dan navigasi penting.
5. **Pengingat tagihan lokal** (`P1`): daftar tagihan jatuh tempo dengan penjadwalan notifikasi lokal yang diperbaiki bug pembatalannya.

---

## 9. New Features

1. **Automatic Transaction Tracking (`P0`)**: pembaca notifikasi bank dan e-wallet lokal via `NotificationListenerService` dengan filter anti-OTP dan anti-duplikat.
2. **Voice Transaction Input (`P0`)**: pencatatan bahasa Indonesia sehari-hari on-device (`SpeechRecognizer`) + fallback teks + confirmation bottom sheet.
3. **Internal Transfer (`P0`)**: pemindahan dana antar-wallet tanpa mendistorsi pemasukan dan pengeluaran.
4. **Personal & Business (`RZ Group`) Separation (`P0`)**: pemisahan ruang saldo dan transaksi pribadi vs bisnis.
5. **Edit Transaksi & Filter Lanjutan (`P0`)**: ubah transaksi yang sudah tercatat serta filter per wallet dan kategori.
6. **Backup, Restore & Export CSV (`P0`)**: ekspor/impor data lokal via SAF.
7. **Grafik Pengeluaran (`P1`)** dan **Budgeting Bulanan (`P1`)**.

---

## 10. User Stories

- **US-01**: Sebagai pengguna, saya ingin transaksi dari notifikasi bank dan e-wallet terdeteksi otomatis sehingga saya tidak perlu mengetik ulang setiap habis bayar.
- **US-02**: Sebagai pengguna, saya ingin notifikasi OTP dan promosi diabaikan agar riwayat transaksi tetap bersih.
- **US-03**: Sebagai pengguna, saya ingin menyebutkan transaksi dengan suara seperti `"Gue tadi beli bakso 15 ribu pakai cash"` lalu mengoreksinya di bottom sheet sebelum disimpan.
- **US-04**: Sebagai pengguna, saya ingin mencatat pemindahan saldo dari rekening bank ke e-wallet atau cash tanpa menambah angka pemasukan atau pengeluaran.
- **US-05**: Sebagai pemilik `RZ Group`, saya ingin memisahkan dompet dan transaksi bisnis dari keuangan pribadi agar arus kas usaha terlihat jelas.
- **US-06**: Sebagai pengguna, saya ingin mengetuk transaksi untuk mengedit nominal, kategori, tanggal, atau wallet tanpa berisiko langsung menghapusnya.
- **US-07**: Sebagai pengguna, saya ingin membuat backup data lokal dan memulihkannya jika ganti ponsel atau reset aplikasi.
- **US-08**: Sebagai pengguna, saya ingin melihat grafik pengeluaran per kategori dalam periode tertentu untuk mengevaluasi pos boros (`P1`).

---

## 11. Business Rules

1. **Perhitungan Saldo**:
   - `INCOME` menambah saldo `account_id`.
   - `EXPENSE` mengurangi saldo `account_id`.
   - `TRANSFER` mengurangi saldo `source_account_id` (ditambah `admin_fee` jika ada) dan menambah saldo `destination_account_id`; tidak masuk agregasi total Pemasukan atau Pengeluaran.
2. **Integritas Relasi**:
   - Akun atau kategori yang masih memiliki transaksi tidak boleh dihapus paksa tanpa memindahkan transaksi atau menonaktifkan (`is_archived = true`) akun/kategori tersebut agar tidak muncul transaksi yatim.
3. **Aturan Deduplikasi Notifikasi**:
   - Notifikasi yang berasal dari paket aplikasi sama dengan nominal, arah transaksi, dan rentang waktu singkat yang identik ditandai sebagai duplikat dan tidak membuat catatan ganda.
4. **Aturan Filter OTP / Auth**:
   - Notifikasi yang mengandung kata kunci autentikasi (`OTP`, `kode rahasia`, `PIN`, `verifikasi`, `password`, `CVV`, `login`) wajib dilewati sebelum tahap pembuatan transaksi.
5. **Zona Waktu**:
   - Seluruh pencatatan waktu (`timestamp` epoch millis + zona waktu lokal perangkat) dihitung menurut waktu lokal perangkat, bukan UTC.
6. **Pemisahan Scope**:
   - Wallet bertipe `Modal Bisnis` otomatis memiliki scope `RZ Group`; wallet lain dapat dipilih `Personal` atau `RZ Group` saat pembuatan.

---

## 12. Acceptance Criteria

- **AC-01 (Auto-Tracking)**: Ketika notifikasi transaksi valid dari salah satu dari 6 aplikasi target (`blu by BCA Digital`, `Superbank`, `SeaBank`, `Bank Jago`, `DANA`, `ShopeePay`) diterima dengan nominal, jenis, dan sumber dana jelas, transaksi langsung tersimpan dan memperbarui saldo wallet; jika informasi ambigu, transaksi masuk ke antrean konfirmasi; notifikasi OTP diabaikan dan notifikasi duplikat tidak dicatat dua kali.
- **AC-02 (Voice Input)**: Input suara atau teks `"Gue tadi beli bakso 15 ribu pakai cash."` menghasilkan `EXPENSE`, `15000`, kategori makanan/minuman, deskripsi `"Beli bakso"`, dan wallet `Cash` pada confirmation bottom sheet, dan pengguna dapat mengubah setiap field sebelum menekan Simpan.
- **AC-03 (Internal Transfer)**: Transfer Rp100.000 dari Bank ke Cash mengurangi saldo Bank Rp100.000, menambah saldo Cash Rp100.000, dan tidak mengubah angka Pemasukan maupun Pengeluaran periode berjalan.
- **AC-04 (Personal vs RZ Group)**: Memilih filter `RZ Group` hanya menampilkan wallet, saldo total, pemasukan, pengeluaran, dan riwayat milik `RZ Group`.
- **AC-05 (Edit & Delete Transaksi)**: Mengubah nominal atau memindahkan wallet pada transaksi yang ada memperbarui saldo wallet lama dan baru secara akurat dalam satu transaksi database.
- **AC-06 (Backup & Restore)**: File backup yang diekspor melalui SAF dapat di-restore kembali ke database kosong dengan seluruh saldo, wallet, kategori, dan transaksi kembali identik.
- **AC-07 (Offline & Privasi)**: Mematikan Wi-Fi dan data seluler tidak mengganggu pencatatan manual, auto-tracking notifikasi, voice input on-device (jika model bahasa perangkat tersedia), maupun dashboard.

---

## 13. Tech Stack

- **Bahasa**: Kotlin.
- **UI**: Jetpack Compose + Material 3.
- **Database**: Room Database (SQLite lokal dengan migrasi skema dan relasi `FOREIGN KEY`).
- **Preferensi**: Jetpack DataStore (pengaturan aplikasi, mode konfirmasi auto-tracking, daftar aplikasi notifikasi aktif, scope aktif).
- **Auto-Tracking**: Android `NotificationListenerService`.
- **Voice Input**: Android `SpeechRecognizer` (on-device priority) + parser teks lokal.
- **Build & Lingkungan**: Gradle, JDK 17 (`Temurin 17`), Android SDK (`ANDROID_HOME`), pengembangan di macOS Intel, pengujian langsung pada Google Pixel 6 Pro.
- **Navigasi**: 4 tab utama (`Beranda`, `Transaksi`, `Analitik`, `Dompet / Pengaturan`) dengan tombol aksi cepat untuk tambah manual dan suara.

---

## 14. Privacy Requirements

1. Seluruh data transaksi, saldo, riwayat notifikasi bank, dan hasil transkrip suara diproses dan disimpan hanya di perangkat pengguna.
2. Aplikasi tidak menggunakan backend server wajib, tidak memerlukan login akun, dan tidak memanggil API berbayar pihak ketiga.
3. Teks mentah notifikasi perbankan tidak pernah dikirim ke internet atau layanan analitik eksternal; jika disimpan sementara untuk debugging/deduplikasi lokal, data ikut terhapus saat transaksi dibersihkan atau di-reset.
4. Izin `NotificationListenerService` dan mikrofon (`RECORD_AUDIO`) dijelaskan secara transparan dan hanya dipakai sesuai fungsinya.

---

## 15. Migration Strategy

- **Mulai Bersih (Clean Start)**: pengguna memilih tidak memigrasikan data transaksi lama (`wallet_riza.db`) dari MyWallet 1.0 ke My Wallet 2.0.
- Aplikasi v2.0 dimulai dengan skema Room database kosong yang sudah membawa preset kategori Indonesia lengkap (memperbaiki bug hilangnya 9 kategori bawaan pada v1.0) dan wizard/setup awal wallet (misal `Cash`, `blu`, `Superbank`, `SeaBank`, `Bank Jago`, `DANA`, `ShopeePay`, dan wallet bisnis `RZ Group`).

---

## 16. MVP Scope (`P0`)

- Setup proyek Android Kotlin + Jetpack Compose + Material 3 + Room + DataStore.
- Manajemen Wallet (`Cash`, `Bank`, `E-Wallet`, `Tabungan`, `Modal Bisnis`) + pemisahan scope `Personal` vs `RZ Group`.
- Kategori default lengkap + kategori kustom.
- Pencatatan manual (`INCOME`, `EXPENSE`), edit, dan hapus transaksi dengan waktu lokal.
- `Internal Transfer` antar-wallet.
- Tema Material 3 (Light Mode dan Dark Mode) adaptasi palet hangat.
- `Automatic Transaction Tracking` via `NotificationListenerService` untuk `blu by BCA Digital`, `Superbank`, `SeaBank`, `Bank Jago`, `DANA`, dan `ShopeePay` (auto-save langsung ke saldo, anti-OTP, anti-duplikat, fallback konfirmasi bila ambigu).
- `Voice Transaction Input` via `SpeechRecognizer` on-device + fallback input teks + confirmation bottom sheet.
- Dashboard ringkas (saldo per scope, pemasukan, pengeluaran, riwayat, filter periode/kategori/wallet).
- Backup & Restore lokal (SAF) + ekspor CSV dasar.

---

## 17. Out of Scope (Tidak Masuk `P0` / Ditunda)

- Sinkronisasi cloud, multi-device sync, login akun, atau API Open Banking berbayar.
- Integrasi LLM cloud berbayar untuk parsing suara atau notifikasi.
- Migrasi database lama `wallet_riza.db` dari v1.0 (diputuskan mulai bersih).
- Target tabungan otomatis dengan progress tracker (`P2`, sementara memakai wallet tipe `Tabungan`).
- Modul utang dan piutang terpisah (`P2`).
- Fitur akuntansi kompleks (neraca, pajak otomatis, multi-cabang, multi-mata uang kurs real-time).
- Target iOS / Web (fokus penuh pada Android native untuk Pixel 6 Pro).
- **P1 Pasca-MVP**: Grafik pengeluaran/arus kas, pengingat tagihan & alarm OS, serta budgeting bulanan per kategori.

---

## 18. Development Roadmap

- **Fase 1 (Pondasi & Data Layer)**: setup proyek Kotlin/Compose/Room/DataStore, tema Material 3 adaptasi palet `design.md`, skema entitas (`Wallet`, `Category`, `Transaction`, `NotificationLog/Dedup`), serta unit test logika saldo dan transfer.
- **Fase 2 (Core Pencatatan & Dashboard P0)**: CRUD wallet (`Personal` & `RZ Group`), pencatatan manual, edit/hapus transaksi, internal transfer, dan layar Dashboard + filter periode/kategori/wallet.
- **Fase 3 (Input Cepat & Otomatisasi P0)**: `Voice Transaction Input` (`SpeechRecognizer` + parser Indonesia + fallback teks + confirmation bottom sheet) dan `NotificationListenerService` (parser khusus `blu by BCA Digital`, `Superbank`, `SeaBank`, `Bank Jago`, `DANA`, `ShopeePay`, anti-OTP, deduplikasi, auto-save ke saldo + fallback konfirmasi) dengan uji langsung di Pixel 6 Pro.
- **Fase 4 (Backup & Polish)**: fitur Backup & Restore lokal via SAF, ekspor CSV, Light/Dark Mode polish, serta audit kontras/aksesibilitas.
- **Fase 5 (Iterasi P1)**: grafik pengeluaran, pengingat tagihan dengan pembatalan alarm OS, dan budgeting bulanan per kategori.

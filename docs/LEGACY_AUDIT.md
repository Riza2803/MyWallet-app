# Legacy Repository Audit: MyWallet 1.0 (React Native / Expo)

Audit ini merangkum arsitektur, skema data, fitur aktif, dan temuan teknis pada source code lama di branch `main`. Seluruh fakta berasal dari pembacaan langsung file di repository tanpa menjalankan aplikasi karena `node_modules` belum terinstal.

## 1. Identitas & Stack Aplikasi Lama

- **Nama & Package**: `MyWallet` (`slug: mywallet`, `android.package: com.riza.mywallet`, `ios.bundleIdentifier: com.riza.mywallet`, `version: 1.0.0`) pada [app.json](file:///Users/rizaadtya/Documents/MyWallet-app/app.json).
- **Framework**: Expo SDK 58 (`expo ~58.0.23`), React `19.3.0`, React Native `0.88.1`, TypeScript `~6.0.3` pada [package.json](file:///Users/rizaadtya/Documents/MyWallet-app/package.json).
- **Dependensi Utama**: `expo-sqlite` (`^58.0.15`), `expo-notifications` (`~58.1.8`), `expo-haptics` (`~58.0.7`), `@react-native-community/datetimepicker` (`9.2.1`), `@expo/vector-icons` (`^15.1.1`), `react-native-web` (`^0.21.4`).
- **Entry Point & Navigasi**: [index.ts](file:///Users/rizaadtya/Documents/MyWallet-app/index.ts) memuat [App.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/App.tsx) sebagai satu halaman utama berbasis scroll dengan 5 modal (`AddTransactionModal`, `ManageAccountsModal`, `EditProfileModal`, `NotificationModal`, `OnboardingModal`). Tidak menggunakan `expo-router` maupun folder `src/app/` meskipun tertulis di [AGENTS.md](file:///Users/rizaadtya/Documents/MyWallet-app/AGENTS.md).

## 2. Arsitektur & Skema Penyimpanan Data

Aplikasi bekerja offline penuh dengan dua jalur penyimpanan di [src/db/database.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/db/database.ts):
- **Native (Android / iOS)**: SQLite (`expo-sqlite`, file `wallet_riza.db`, mode `WAL`).
- **Web**: `window.localStorage` dengan key `wallet_riza_accounts`, `wallet_riza_categories`, `wallet_riza_transactions`, `mywallet_user_name`, `mywallet_onboarded`, `mywallet_reminders`.

Tabel SQLite pada `wallet_riza.db`:
1. `accounts`: `id TEXT PK`, `name TEXT`, `balance REAL`, `currency TEXT DEFAULT 'IDR'`, `color TEXT`, `icon TEXT`, `account_number TEXT`, `expiry_date TEXT`.
2. `categories`: `id TEXT PK`, `name TEXT`, `type TEXT`, `icon TEXT`, `color TEXT`, `bg_color TEXT`.
3. `transactions`: `id TEXT PK`, `type TEXT`, `amount REAL`, `category_id TEXT`, `account_id TEXT`, `date TEXT` (`YYYY-MM-DD`), `note TEXT`.
4. `budgets`: `id TEXT PK`, `category_id TEXT`, `monthly_limit REAL`, `month_year TEXT` (`YYYY-MM`). Tabel dibuat di DDL, tetapi belum memiliki query maupun UI.
5. `settings`: `key TEXT PK`, `value TEXT` (menyimpan `user_name`, `is_onboarded`, dan flag migrasi `has_cleaned_initial_data_v3`).
6. `reminders`: `id TEXT PK`, `title TEXT`, `amount REAL`, `due_date TEXT`, `is_completed INTEGER DEFAULT 0`.

Catatan tipe data di [src/types/index.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/types/index.ts): `TransactionType` mendefinisikan `'EXPENSE' | 'INCOME' | 'TRANSFER'`, namun `'TRANSFER'` belum didukung UI maupun logika saldo di `addTransaction()`.

## 3. Inventaris Fitur Saat Ini

### Fitur Aktif
- **Onboarding & Profil**: input nama pengguna saat pertama kali buka ([OnboardingModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/OnboardingModal.tsx)) dan ubah nama ([EditProfileModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/EditProfileModal.tsx)).
- **Kartu Saldo & Arus Kas**: menampilkan saldo sesuai periode yang dipilih (`Total Saldo` atau `Saldo Akhir` historis), net cashflow, badge periode, dan jumlah akun ([BalanceCard.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/BalanceCard.tsx)).
- **Filter Multi-Periode**: filter `Hari`, `Minggu`, `Bulan`, `Tahun`, stepper mundur/maju, tombol reset ke periode saat ini, dan pemilih bulan cepat ([MonthNavigator.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/MonthNavigator.tsx)).
- **Ringkasan Cepat**: kartu pengeluaran dan pemasukan periode terpilih ([QuickStatsDuo.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/QuickStatsDuo.tsx)).
- **Pencatatan Transaksi Manual**: modal pilih tipe (`EXPENSE` / `INCOME`), nominal terformat ribuan (`Rp`), pilihan dompet/akun, pilihan kategori, tambah/hapus kategori kustom (ikon + warna), dan catatan ([AddTransactionModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/AddTransactionModal.tsx)).
- **Manajemen Dompet / Akun**: tambah akun baru (nama, saldo awal, ikon, warna), edit nama dan saldo, serta hapus akun minimal menyisakan 1 akun ([ManageAccountsModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/ManageAccountsModal.tsx)).
- **Pengingat Tagihan & Notifikasi**: daftar tagihan, centang selesai, hapus, preset jadwal, DateTimePicker Android/iOS, notifikasi lokal terjadwal, dan tombol tes notifikasi ([NotificationModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/NotificationModal.tsx), [notifications.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/utils/notifications.ts)).
- **Deep Link Parsial**: listener `Linking` di [App.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/App.tsx) untuk membuka modal tambah transaksi (`income` / `expense`).

### Fitur Belum Ada / Hanya di Dokumen atau Tipe
- Grafik pengeluaran (donut chart dan stacked bar chart pada [design.md](file:///Users/rizaadtya/Documents/MyWallet-app/design.md)) belum diimplementasikan.
- Fitur `TRANSFER` antar-dompet dan pemisahan pribadi vs bisnis belum ada.
- Fitur `budgets` belum memiliki logika maupun antarmuka.
- Fitur edit transaksi, pencarian/filter transaksi per kategori atau dompet, serta backup/restore/ekspor data belum tersedia.
- Komponen [SegmentedFilter.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/SegmentedFilter.tsx) tidak digunakan di mana pun.

## 4. Temuan Bug, Risiko Data & Kekurangan Teknis

### Kritis (Data & Fungsional)
1. **Kategori bawaan hilang pada instalasi baru SQLite**: pada `getNativeDb()` ([database.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/db/database.ts#L132-L169)), blok `has_cleaned_initial_data_v3` langsung mengisi 1 akun bawaan (`DEFAULT_ACCOUNTS`), sehingga `accountCount.count` menjadi `1`. Pengecekan berikutnya (`accountCount.count === 0`) tidak pernah terpenuhi dan `DEFAULT_CATEGORIES` (9 kategori utama seperti Shopping, Makanan, Transportasi, Tagihan, Gaji) terlewati seluruhnya. Instalasi baru hanya mendapat 2 kategori `motorbike` dari `fetchCategories()`.
2. **`updateAccount` SQLite mengabaikan `color` dan `icon`**: jalur web memperbarui `color` dan `icon`, sedangkan query SQLite ([database.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/db/database.ts#L468-L471)) hanya memperbarui `name` dan `balance`.
3. **Pergeseran tanggal UTC vs waktu lokal**: `App.tsx` dan `AddTransactionModal.tsx` mengambil tanggal menggunakan `toISOString().split('T')[0]`. Pada WIB (UTC+7), transaksi antara pukul 00:00 hingga 06:59 tercatat ke tanggal kemarin. Selain itu `setMonth(monthIdx)` pada pemilih bulan ([App.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/App.tsx#L537-L541)) dapat melompat bulan jika tanggal `anchorDate` bernilai 29, 30, atau 31.
4. **Transaksi yatim & inkonsistensi saldo historis**: SQLite tidak mendefinisikan `FOREIGN KEY`. Menghapus akun atau kategori tidak memvalidasi transaksi terkait; transaksi menjadi yatim dan hitungan `periodBalance` di `App.tsx` (yang menghitung mundur dari `liveTotalBalance` akun aktif) bergeser dari total riwayat transaksi.
5. **Notifikasi terjadwal tidak dapat dibatalkan**: `scheduleReminderNotification()` ([notifications.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/utils/notifications.ts#L68-L111)) tidak menyimpan atau mengembalikan notification ID ke tabel `reminders`. Menandai selesai atau menghapus pengingat tidak membatalkan alarm OS yang sudah terjadwal. Label jam juga di-hardcode `WIB`, dan tombol tanggal/jam di web tidak berfungsi.
6. **Risiko salah hapus transaksi**: `TransactionItem` memicu dialog hapus pada `onPress` maupun `onLongPress` ([App.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/App.tsx#L574-L575)), dan `handleDeleteTransaction` tidak dibungkus `try/catch`.

### Konfigurasi, UI/UX & Keamanan
7. **Konfigurasi Expo tidak sinkron**: [app.json](file:///Users/rizaadtya/Documents/MyWallet-app/app.json) belum mendaftarkan plugin `"expo-notifications"`, dan `scheme` `"mywallet"` tidak cocok dengan komentar `walletriza://` di `App.tsx`. `SafeAreaView` masih diimpor dari `react-native` (terdepresiasi; SDK 58 memakai `react-native-safe-area-context`).
8. **Aksesibilitas & target sentuh**: seluruh komponen UI tidak memiliki `accessibilityLabel`, `accessibilityRole`, atau `accessibilityState`. Beberapa kontrol berada di bawah 44x44pt/48x48dp tanpa `hitSlop` (`closeBtn` 28x28, `arrowButton` 32x32, `deleteRemBtn` 32x32, `actionBtn` 34x34, `Header` `actionButton` 40x40).
9. **Kontras warna gagal WCAG AA 4.5:1**: `textMuted` (`#949492`) di atas `#FFFFFF` (`3.04:1`) dan `#F3F3ED` (`2.73:1`), `expenseCoral` di `#FCEBE9` (`3.21:1`), `incomeLavender` di `#EFEBFE` (`3.20:1`), `primaryYellowDark` di `#F3F3ED` (`1.64:1`), serta ikon `#FFFFFF` di atas `#F9D938` (`1.40:1`).
10. **Komponen besar & duplikasi**: `NotificationModal.tsx` (982 baris), `AddTransactionModal.tsx` (804 baris), `App.tsx` (767 baris), dan `ManageAccountsModal.tsx` (579 baris) mencampur state modal dan tampilan; `formatCurrency` diduplikasi di 5 file dan `formatThousand` di 3 file.
11. **Klaim keamanan & dokumen repo**: [README.md](file:///Users/rizaadtya/Documents/MyWallet-app/README.md) dan [OnboardingModal.tsx](file:///Users/rizaadtya/Documents/MyWallet-app/src/components/OnboardingModal.tsx) mengklaim "100% aman offline", padahal SQLite dan `localStorage` menyimpan data plaintext tanpa enkripsi atau kunci perangkat. [CONTRIBUTING.md](file:///Users/rizaadtya/Documents/MyWallet-app/CONTRIBUTING.md) berisi sisa template Ivy Wallet (GPL-3.0 dan link rusak `docs/Guidelines.md`), [LICENSE](file:///Users/rizaadtya/Documents/MyWallet-app/LICENSE) memakai MIT milik Expo, [CODE_OF_CONDUCT.md](file:///Users/rizaadtya/Documents/MyWallet-app/CODE_OF_CONDUCT.md) memiliki kontak kosong, dan [design_system_ui_spec.md](file:///Users/rizaadtya/Documents/MyWallet-app/design_system_ui_spec.md) identik dengan [design.md](file:///Users/rizaadtya/Documents/MyWallet-app/design.md).
12. **Belum ada automated test & verifikasi build**: repo tidak memiliki test suite maupun `node_modules` terinstal sehingga typecheck (`tsc --noEmit`) dan lint (`expo lint`) belum berjalan.

## 5. Implikasi untuk Rewrite My Wallet 2.0 (Kotlin Native)

- **Identitas & Desain yang Layak Dipertahankan**: palet *Warm Organic Neomorphism / Soft Modernist FinTech* (`#F6F5EE` canvas, `#F9D938` primary yellow, `#FFFFFF` card, kategori coral/lavender/mint) di [src/theme/tokens.ts](file:///Users/rizaadtya/Documents/MyWallet-app/src/theme/tokens.ts) dan [design.md](file:///Users/rizaadtya/Documents/MyWallet-app/design.md) sudah jelas dan tinggal disesuaikan kontrasnya ke Material 3.
- **Kebutuhan Skema Data Baru (Room)**: perlu menambahkan entitas/relasi `FOREIGN KEY` yang ketat, dukungan transaksi `TRANSFER` (`source_account_id`, `destination_account_id`), pemisahan scope pribadi vs bisnis (`RZ Group`), penyimpanan metadata parsing sumber otomatis (notifikasi/suara/manual) + deduplikasi, serta penyimpanan ID notifikasi untuk pembatalan alarm.
- **Pertimbangan Migrasi dari `wallet_riza.db`**: aplikasi lama belum memiliki fitur ekspor JSON/CSV. Jika pengguna masih memiliki data aktif di build lama dengan `applicationId` `com.riza.mywallet`, migrasi langsung hanya dimungkinkan bila build Kotlin memakai `applicationId` yang sama dan membaca file `wallet_riza.db` lokal (atau melalui ekspor dari app lama bila disiapkan).

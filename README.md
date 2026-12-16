![MyWallet Banner](docs/github-banner.png)

# MyWallet 2.0

Aplikasi pelacak keuangan pribadi dan bisnis yang berjalan 100% lokal (*offline-first*) di Android. Dibangun ulang dengan **Kotlin Native** dan **Jetpack Compose** agar pencatatan transaksi harian berjalan otomatis dan cepat tanpa server atau API berbayar.

## Fitur Utama

- **Auto-Tracking Notifikasi**: Mendeteksi notifikasi transaksi masuk dan keluar dari **blu by BCA Digital**, **Superbank**, **SeaBank**, **Bank Jago**, **DANA**, dan **ShopeePay** secara lokal lewat `NotificationListenerService`, lengkap dengan pencegahan duplikat, pengabaian OTP, dan notifikasi saldo terbaru.
- **Catat Dengan Suara**: Input transaksi memakai bahasa Indonesia sehari-hari lewat Android `SpeechRecognizer` (misalnya *"saya beli baso 15rb pakai Superbank"*), lalu tampilkan sheet konfirmasi yang bisa dikoreksi sebelum disimpan.
- **Ruang Keuangan Dinamis**: Pisahkan keuangan (seperti *Personal*, *Bisnis*, atau ruang baru buatan sendiri). Pengguna bisa menambah, mengubah nama, dan menghapus ruang keuangan langsung dari menu dashboard.
- **Multi-Dompet & Transfer Internal**: Kelola saldo *Cash*, *Bank*, *E-Wallet*, *Tabungan*, dan *Modal Bisnis* dengan pilihan warna kartu custom, geser kartu atas/bawah di beranda, serta transfer antar-dompet tanpa terhitung sebagai pemasukan atau pengeluaran baru.
- **Analitik Pengeluaran**: Grafik donut interaktif per kategori dengan rincian persentase serta filter periode (Hari, Minggu, Bulan, Tahun).
- **Light & Dark Mode + Profil**: Transisi tema terang/gelap yang halus, plus kustomisasi nama sapaan, warna avatar, dan foto profil lokal.

## Tech Stack

- **Bahasa**: Kotlin
- **UI**: Jetpack Compose + Material 3 (gaya Liquid Glass)
- **Database Lokal**: Room Database (`mywallet_v2.db`)
- **Preferensi**: Jetpack DataStore
- **Otomasi**: `NotificationListenerService` & Android `SpeechRecognizer`
- **Build System**: Gradle (`android-app/`)

## Menjalankan & Build APK

Pastikan **JDK 17** dan **Android SDK** sudah terpasang:

```bash
cd android-app

# Jalankan unit test
./gradlew testDebugUnitTest --no-daemon

# Build Debug APK
./gradlew assembleDebug --no-daemon

# Install ke perangkat Android via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

File APK hasil build tersedia di `android-app/app/build/outputs/apk/debug/app-debug.apk`.

## Struktur Repository

- `android-app/` : Source code utama MyWallet 2.0 (Kotlin Native + Jetpack Compose)
- `docs/` : Dokumen audit legacy, PRD input, dan aset banner GitHub
- `src/` & `app.json` : Source code versi lama (React Native / Expo) sebagai arsip referensi

# AiCamera Android v4 — Repository Baru

Paket repository GitHub yang siap diunggah sebagai repository baru. Paket ini mencakup proyek Android lengkap, sumber kamera HTML v4, logo yang diberikan pengguna, AndroidManifest.xml, izin kamera/mikrofon, dan workflow GitHub Actions untuk membangun APK debug.

## Isi utama

- `app/src/main/AndroidManifest.xml` — manifest Android (sudah disertakan; jangan dihapus).
- `app/src/main/assets/index.html` — UI AiCamera portrait v4, tanpa scene kamera simulasi, dengan pemberitahuan awal dan tombol **Mengerti**, layar izin kamera, dan tombol yang diperbesar.
- `app/src/main/assets/aicamera-logo.webp` — logo AiCamera yang diberikan pengguna.
- `app/src/main/java/id/aicamera/android/MainActivity.java` — WebView Android, penanganan izin kamera/mikrofon, dan jembatan simpan foto.
- `.github/workflows/build-apk.yml` — workflow compile APK otomatis.
- `gradlew` — launcher Gradle bootstrap untuk Gradle 8.9.

## Membuat repository GitHub baru

1. Ekstrak ZIP ini di komputer.
2. Di GitHub, pilih **New repository** dan beri nama misalnya `AiCamera-Android-v4`.
3. Pilih Private atau Public sesuai keinginan. Agar upload mudah, buat repository kosong: jangan centang README, license, atau .gitignore saat membuatnya.
4. Masuk ke repository baru, pilih **Add file → Upload files**.
5. Upload semua isi folder `AiCamera-Android-v4` ke root repository, bukan folder luarnya. Pastikan folder `app`, `gradle`, dan file build Gradle ikut masuk.
6. Pastikan `app/src/main/AndroidManifest.xml` ada di repository.
7. Folder `.github` bisa dianggap tersembunyi oleh pemilih file. Jika tidak bisa diunggah, buat workflow secara manual:
   - Pilih **Add file → Create new file**.
   - Nama file: `.github/workflows/build-apk.yml`
   - Salin isi workflow dari file tersebut di ZIP (buka lewat Notepad).
8. Klik **Commit changes** ke branch `main`.
9. Buka tab **Actions**. Workflow `Build AiCamera APK` berjalan otomatis setelah commit. Jika tidak, pilih workflow tersebut lalu tekan **Run workflow**.
10. Setelah hijau, buka run terbaru, scroll ke **Artifacts**, lalu unduh `AiCamera-v4-debug-APK`. Ekstrak ZIP artifact untuk mendapatkan `app-debug.apk`.

## Build lokal dengan Android Studio

1. Buka Android Studio → **Open** → pilih folder repository yang berisi `settings.gradle.kts`.
2. Gunakan JDK 17.
3. Pastikan Android SDK Platform 35 terpasang.
4. Tunggu Gradle sync, lalu pilih **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan penting

- Minimum Android: API 23 (Android 6.0). Target/compile SDK: 35. Java: 17. Android Gradle Plugin: 8.7.3. Gradle: 8.9.
- Pada pembukaan awal, halaman **Pemberitahuan Resmi** ditampilkan dengan tombol **Mengerti**. Sesudah disetujui, aplikasi menampilkan UI izin dan meminta izin native kamera/mikrofon ketika diminta pengguna.
- `AndroidManifest.xml` sudah disertakan di `app/src/main/AndroidManifest.xml`. File ini wajib untuk build.
- Pratinjau memakai kamera perangkat melalui WebView; tidak ada adegan kamera simulasi pada halaman awal.
- Mode PHOTO/PORTRAIT mengambil foto. Mode VIDEO/CINEMATIC pada sumber HTML ini masih mengubah status/timer UI dan belum mengenkode serta menyimpan video asli. Jangan menganggap mode tersebut sudah menjadi perekam video penuh.
- Build GitHub Actions menghasilkan APK debug untuk pengujian, bukan APK release bertanda tangan untuk Play Store.
- Aplikasi memerlukan izin kamera; izin mikrofon hanya dibutuhkan untuk fitur audio yang memakainya. Koneksi internet digunakan untuk Tailwind CDN/Google Fonts yang masih dipakai oleh halaman HTML.

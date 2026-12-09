# AiCamera v4 — Responsiveness, Logo, dan Notice

Perubahan:
- Pratinjau kamera memakai elemen video langsung, bukan menggambar ulang video ke canvas setiap frame.
- Pengambilan foto membuat snapshot canvas hanya saat tombol shutter ditekan.
- Mengurangi blur/backdrop filter dan memperhalus transisi tombol.
- Menambahkan logo AiCamera yang diberikan pengguna ke layar notice dan toolbar.
- Menampilkan pemberitahuan saat pertama dibuka dengan tombol “Mengerti”. Setelah ditekan, aplikasi meminta izin kamera/mikrofon Android.
- Permintaan izin native tidak lagi berjalan otomatis sebelum notice disetujui.

Build melalui GitHub Actions seperti sebelumnya. Upload isi folder proyek ini ke repository, lalu jalankan workflow build-apk.yml.

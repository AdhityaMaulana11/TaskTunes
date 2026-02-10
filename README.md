# 🎵 TaskTunes: Tune In, Focus Up, Get It Done! 🚀

**TaskTunes** adalah aplikasi produktivitas Android modern yang menggabungkan **Teknik Pomodoro** dengan pengalaman musik personal. Didesain dengan estetika **Neo-Brutalism (Retro)** yang berani, aplikasi ini bertujuan untuk membuat sesi fokus menjadi lebih menyenangkan dan tidak membosankan.

---

## ✨ Fitur Unggulan

### 👤 Sistem Multi-User (Tanpa Database)
*   **Privasi Terjamin**: Mendukung banyak akun dalam satu perangkat tanpa memerlukan database eksternal.
*   **Isolasi Data**: Setiap pengguna memiliki daftar tugas, riwayat, foto profil, dan statistik produktivitasnya sendiri menggunakan `SharedPreferences` dan `GSON`.

### 🎧 Pemutar Musik Kustom
*   **Gunakan Lagu Sendiri**: Pilih dan gunakan file `.mp3` asli dari perangkat kamu untuk setiap tugas.
*   **Home Player**: Akses musik fokus kamu langsung dari halaman utama dengan kontrol *Next/Prev*.
*   **Sync Waveform**: Visualizer musik real-time yang berjalan sinkron dengan durasi lagu kamu.
*   **UI Bersih**: Secara otomatis menghilangkan ekstensi file untuk tampilan yang lebih rapi.

### ⏲️ Timer Pomodoro Canggih
*   **Transisi Otomatis**: Perpindahan mulus antara sesi **Fokus (25m)** dan sesi **Istirahat (5m)**.
*   **Indikator Visual**: Tema warna kontras (**Kuning** untuk Fokus dan **Hijau Vibrant** untuk Istirahat).
*   **Haptic Feedback**: Fitur getar otomatis sebagai notifikasi fisik saat sesi berakhir.
*   **Simpan Otomatis**: Progres menit tetap tersimpan meskipun kamu keluar di tengah sesi.

### 📊 Pelacakan Produktivitas
*   **Riwayat Sesi**: Catatan lengkap setiap siklus yang berhasil diselesaikan.
*   **Statistik Pengguna**: Pantau total sesi dan akumulasi menit fokus yang telah kamu capai.
*   **Fitur Replay**: Jalankan kembali tugas lama dari riwayat dengan satu klik.

---

## 🎨 Filosofi Desain
TaskTunes mengusung gaya **Neo-Brutalism**, yang ditandai dengan:
*   Warna kontras tinggi (**Coral**, **Teal**, **Yellow**, **Green**).
*   Border hitam tebal dan *Hard drop shadows*.
*   Tipografi yang tegas dan mudah dibaca.
*   Komponen UI kustom (Badge, Tombol, dan Dialog) yang unik.

---

## 🛠️ Teknologi yang Digunakan
*   **Bahasa**: Kotlin
*   **Arsitektur**: Single Activity dengan Fragments (Navigasi mulus).
*   **UI Framework**: ViewBinding & ConstraintLayout.
*   **Penyimpanan**: Local Storage berbasis JSON (`SharedPreferences` + `GSON`).
*   **Media**: Android MediaPlayer API.
*   **Interaksi**: Android Vibrator Service.

---

## 📸 Cuplikan Aplikasi
| Onboarding | Login | Home | Timer |
|---|---|---|---|
| ![Onboarding](https://via.placeholder.com/150) | ![Login](https://via.placeholder.com/150) | ![Home](https://via.placeholder.com/150) | ![Timer](https://via.placeholder.com/150) |

---

## 🚀 Cara Menjalankan
1.  **Clone** repository ini.
2.  Buka project di **Android Studio (Hedgehog atau yang lebih baru)**.
3.  Pastikan file logo bernama `ic_logo` sudah ada di folder `drawable`.
4.  Lakukan **Gradle Sync** dan tunggu hingga selesai.
5.  Jalankan di **Emulator** atau **Perangkat Fisik** (Rekomendasi API 28+).

---

## 👨‍💻 Pembuat
**Adhitya Maulana Wijaya**
*   Mahasiswa di Universitas Kuningan
*   Antusias dalam Pengembangan Android & UI Design

---

*TaskTunes - Productivity in Harmony.* 🎵🔥

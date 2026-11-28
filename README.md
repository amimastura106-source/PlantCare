# PlantCare

Aplikasi Android untuk perawatan tanaman dan pengingat penyiraman.
UAS Mobile Programming - Kotlin, XML, Material Design 3, MVVM sederhana, Firebase.

## Fitur

| Syarat UAS | Implementasi |
| --- | --- |
| Autentikasi | Firebase Auth (email/kata sandi): registrasi, login, sesi tersimpan, logout, pesan error jelas |
| CRUD + persisten | Firestore `users/{uid}/plants/{plantId}`, tampil di RecyclerView, hapus dengan dialog konfirmasi |
| Pencarian / filter | SearchView (nama/lokasi) + filter jenis (ChipGroup), ada pesan "tidak ditemukan" |
| Detail + navigasi | Login, Registrasi, Daftar, Detail, Form; BottomNavigationView (Tanaman, Hari Ini, Profil) |
| Integrasi (min. 1) | Notifikasi terjadwal (WorkManager) + kamera/galeri untuk foto tanaman; izin notifikasi dan kamera diminta saat runtime, jika ditolak aplikasi tetap normal |
| UI/UX | Material 3, tema hijau, font Poppins, loading/empty/error state, semua teks di strings.xml |
| Validasi & stabilitas | Semua form divalidasi, error jaringan ditangani, mode offline (cache Firestore) |
| Bonus | Lebih dari 1 integrasi, cache offline Firestore, notifikasi pengingat berulang, mode gelap, lupa kata sandi, progress penyiraman, data contoh dengan foto ilustrasi |

## Struktur data (ERD / koleksi Firestore)

```
users/{uid}
  nama: String, email: String, createdAt: Long

users/{uid}/plants/{plantId}
  nama: String
  jenis: String               // Hias | Sayur | Herbal | Buah
  lokasi: String
  intervalSiramHari: Number
  jamSiram: String            // "HH:mm"
  terakhirDisiram: Number     // epoch ms, 0 = belum pernah
  fotoPath: String            // path foto di penyimpanan aplikasi
  catatan: String
  createdAt: Number
```

## Cara menjalankan

1. Buka folder ini di Android Studio (Ladybug atau lebih baru), tunggu Gradle sync.
2. Di [Firebase Console](https://console.firebase.google.com) buat project, lalu **Add app > Android**
   dengan package name `com.example.plantcare`.
3. Unduh `google-services.json` dan letakkan di folder `app/` (sejajar `app/build.gradle.kts`).
   **Tanpa file ini build akan gagal.**
4. Firebase Console > **Authentication > Sign-in method** > aktifkan **Email/Password**.
5. Firebase Console > **Firestore Database > Create database**, lalu di tab **Rules** tempel:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

6. Jalankan di emulator atau HP (minSdk 24).

## Build signed APK

1. **Build > Generate Signed App Bundle / APK > APK > Create new...** (simpan file `.jks`, jangan di-commit).
2. Pilih build variant **release**, centang V1 dan V2, lalu Finish.
3. Hasil: `app/release/app-release.apk`.

## Distribusi

- **Firebase App Distribution:** Console > Release & Monitor > App Distribution > Get started >
  upload APK > tambahkan email penguji > Distribute. Salin link undangan.
- **GitHub Releases:** repo > Releases > Draft a new release > lampirkan `app-release.apk` > Publish.

## Fitur tambahan

- **Isi data contoh:** tombol di layar kosong dan di tab Profil menambahkan 9 tanaman beserta foto
  ilustrasi (ID tetap, jadi aman ditekan berulang). Pengingat tidak dijadwalkan untuk data contoh.
- **Kartu tanaman:** pil status (Siram hari ini / besok / terlambat) dan progress bar menuju jadwal
  siram berikutnya. Daftar diurutkan dari yang paling mendesak.
- **Tab Hari Ini:** ringkasan jumlah tanaman yang perlu disiram.
- **Tab Profil:** statistik (total, hari ini, terlambat) dan saklar **Mode gelap**.
- **Login:** tautan **Lupa kata sandi?** (Firebase mengirim email reset).

## Catatan teknis

- Foto disimpan di penyimpanan internal aplikasi (path-nya disimpan di Firestore), jadi foto tidak
  ikut berpindah ke perangkat lain. Data teks tetap sinkron lewat Firestore.
- Pengingat memakai WorkManager sehingga tetap berjalan setelah HP restart. Jika tanaman belum
  ditandai "Sudah disiram", pengingat diulang setiap 24 jam.
- Izin kamera diminta saat tombol Kamera ditekan, dan izin notifikasi (Android 13+) saat aplikasi dibuka.
  Jika ditolak, aplikasi tetap berjalan normal (foto bisa dipilih dari Galeri).
- Ubah warna tema di `res/values/colors.xml` dan `themes.xml`.

# Lybraria

### Aplikasi Pengelolaan Perpustakaan Kampus Berbasis Android

## 1. Deskripsi Project

**Lybraria** merupakan aplikasi mobile berbasis Android yang dirancang untuk membantu pengelolaan operasional dan sirkulasi perpustakaan kampus secara digital.

Aplikasi ini memiliki dua jenis pengguna, yaitu **Admin** dan **Anggota**. Admin berperan sebagai petugas perpustakaan yang mengelola data buku, kategori, anggota, peminjaman, pengembalian, serta denda keterlambatan. Sementara itu, Anggota merupakan mahasiswa terdaftar yang dapat melihat katalog buku, mencari buku, mengajukan peminjaman, dan memantau status serta riwayat peminjaman.

Lybraria dikembangkan untuk lingkup satu perpustakaan kampus dengan NIM sebagai identitas keanggotaan mahasiswa. Pengajuan peminjaman dilakukan melalui aplikasi, sedangkan pengambilan dan pengembalian buku dilaksanakan secara langsung di perpustakaan.

Project ini dikembangkan menggunakan **Kotlin, Jetpack Compose, REST API, dan PostgreSQL** untuk memenuhi kebutuhan Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026.

## 2. Informasi Project

| Keterangan | Informasi |
|---|---|
| Nama Project | Lybraria |
| Tema | Pendidikan |
| Lingkup | Perpustakaan Kampus |
| Platform | Android |
| Bahasa Pemrograman | Kotlin |
| UI Framework | Jetpack Compose |
| Navigasi | Navigation Compose |
| Arsitektur Mobile | MVVM |
| Backend | REST API |
| Database | PostgreSQL |
| Autentikasi | JWT & Refresh Token |

## 3. Identitas Mahasiswa

| Keterangan | Informasi |
|---|---|
| Nama | Sukma Hawa Iza Ghazali |
| NIM | 20240140148 |
| Mata Kuliah | Pengembangan Aplikasi Mobile (PAM) |

## 4. Repository Project

Pengembangan Lybraria dipisahkan menjadi dua repository agar pengelolaan aplikasi mobile dan layanan backend lebih terstruktur.

| Repository | Fungsi | Link |
|---|---|---|
| Lybraria Mobile | Aplikasi Android berbasis Kotlin dan Jetpack Compose | [0148_Lybraria](https://github.com/iizaghz/0148_Lybraria) |
| Lybraria API | Backend REST API, autentikasi, pengelolaan data, dan PostgreSQL | [0148_API_Lybraria](https://github.com/iizaghz/0148_API_Lybraria) |

**Catatan:** Repository ini (`0148_Lybraria`) digunakan untuk pengembangan aplikasi mobile dan dokumentasi progress project. Riwayat pengembangan backend dicatat pada repository API yang terpisah.

## 5. Teknologi Project

- **Kotlin** — Bahasa pemrograman aplikasi Android.
- **Jetpack Compose** — Pengembangan antarmuka aplikasi mobile.
- **Navigation Compose** — Navigasi antarlayar aplikasi.
- **MVVM & StateFlow** — Pengelolaan state dan pemisahan logika aplikasi.
- **REST API & JSON** — Komunikasi antara aplikasi dan backend.
- **PostgreSQL** — Penyimpanan data relasional pada server.
- **JWT & Refresh Token** — Autentikasi dan pengelolaan sesi pengguna.
- **Local File Storage** — Penyimpanan dan pembacaan berkas lokal Android.

## 6. Fitur Utama & Status Implementasi

### Admin

| Fitur | Keterangan | Status |
|---|---|---|
| Autentikasi & Sesi | Login, logout, JWT Access + Refresh Token, pengaturan Base URL | ✅ Selesai |
| Kelola Buku (CRUDS) | Tambah (auto-kode buku, stepper stok, picker rak), lihat, ubah, soft-delete, cari & filter kategori | ✅ Selesai |
| Kelola Kategori (CRUDS) | Tambah, lihat, ubah, soft-delete, cari kategori | ✅ Selesai |
| Kelola Anggota (CRUDS) | Daftarkan anggota (NIM 11 digit, Fakultas–Prodi), ubah, reset sandi, soft-delete, cari & filter | ✅ Selesai |
| Peminjaman & Pengembalian (CRUDS) | Pinjam langsung, verifikasi/tolak pengajuan, proses pengembalian, cari & filter status | ✅ Selesai |
| Denda Keterlambatan (CRUDS) | Denda otomatis keterlambatan, catat denda korektif, pelunasan tunai, hapus korektif, cari & filter | ✅ Selesai |
| Dashboard Admin | Ringkasan 6 statistik operasional perpustakaan | ✅ Selesai |
| Arsip & Laporan Lokal | Simpan, baca, dan hapus laporan/bukti `.txt` & `.json` secara luring | ✅ Selesai |

### Anggota

| Fitur | Keterangan | Status |
|---|---|---|
| Autentikasi & Sesi | Login (NIM/Email), logout, JWT Access + Refresh Token | ✅ Selesai |
| Katalog & Detail Buku | Lihat katalog, detail buku, pencarian, dan filter kategori | ✅ Selesai |
| Pengajuan Peminjaman | Ajukan peminjaman buku, batalkan pengajuan, pantau status & riwayat | ✅ Selesai |
| Informasi Denda Pribadi | Pantau rincian denda belum lunas & lunas beserta petunjuk bayar tunai | ✅ Selesai |
| Profil Keanggotaan | Lihat identitas mahasiswa (NIM, email, Fakultas–Prodi, telepon) & tanggungan aktif | ✅ Selesai |
| Arsip Lokal | Simpan, baca, dan hapus bukti transaksi `.txt` & `.json` secara luring | ✅ Selesai |

## 7. Progress Mingguan (Weekly Progress)

Berikut merupakan dokumentasi perkembangan project Lybraria berdasarkan kegiatan penyusunan SRS serta riwayat commit pengembangan backend pada GitHub.

### 📅 Minggu 1 (12–19 November 2026)

**Fokus: Analisis Kebutuhan dan Penyusunan SRS Lybraria**

- **Penentuan Konsep Project:** Menetapkan nama Lybraria, tema pendidikan, lingkup perpustakaan kampus, tujuan aplikasi, serta dua peran pengguna, yaitu Admin dan Anggota.
- **Identifikasi Kebutuhan Sistem:** Menentukan fitur pengelolaan buku, kategori, anggota, peminjaman, pengembalian, denda keterlambatan, serta layanan katalog bagi Anggota.
- **Perancangan Teknologi:** Menentukan Kotlin, Jetpack Compose, Navigation Compose, MVVM, REST API, PostgreSQL, serta JWT dan Refresh Token.
- **Penyusunan Dokumen SRS:** Menyusun Introduction, Overall Description, System Features, External Interface Requirements, Other Nonfunctional Requirements, dan Other Requirements.
- **Analisis Entitas Data:** Mengidentifikasi lima entitas utama, yaitu `kategori`, `buku`, `anggota`, `peminjaman`, dan `denda`.

**Hasil:** Draf awal Software Requirements Specification (SRS) Lybraria.

**Status: Completed**

### 📅 Minggu 2 (19–26 November 2026)

**Fokus: Penyempurnaan SRS dan Pemodelan Sistem**

- **Penyusunan Use Case Diagram:** Menggambarkan interaksi Admin dan Anggota dengan fitur utama aplikasi Lybraria.
- **Penyusunan Activity Diagram:** Melengkapi alur login, logout, pengelolaan buku, kategori, anggota, peminjaman, pengembalian, serta pengelolaan denda.
- **Pemodelan Alur CRUDS:** Menggambarkan operasi Create, Read, Update, Delete, dan Search beserta validasi dan respons kegagalan.
- **Penyusunan ERD:** Merancang hubungan lima entitas utama dengan Primary Key, Foreign Key, Unique Constraint, dan kardinalitas relasi.
- **Penyusunan RAT:** Mendefinisikan atribut, tipe data PostgreSQL, batasan nilai, dan integritas referensial.
- **Sinkronisasi Dokumen:** Menyesuaikan kebutuhan fungsional, diagram, aturan soft-delete, serta rancangan PostgreSQL agar konsisten.
- **Finalisasi SRS:** Melengkapi spesifikasi sebagai acuan implementasi backend dan aplikasi mobile.

**Hasil:** Dokumen SRS Lybraria beserta Use Case Diagram, Activity Diagram, ERD, dan RAT.

**Status: Completed**

### 📅 Minggu 3 (26 November – 2 Desember 2026)

**Fokus: Pengembangan Backend REST API dan Inisiasi Fondasi UI Frontend Lybraria**

#### Bagian 1 — Backend REST API (`0148_API_Lybraria`)

Pengembangan backend pada minggu ini dilakukan melalui repository **[0148_API_Lybraria](https://github.com/iizaghz/0148_API_Lybraria)**. Rincian berikut mengacu pada riwayat commit backend.

- **Fondasi Backend dan PostgreSQL** (`ee0624d`): Penambahan domain enum, response helper, dan penanganan kesalahan PostgreSQL untuk membangun struktur dasar layanan API.

- **Keamanan dan Autentikasi JWT** (`b1bb48f`, `85ad264`, `12a0f99`): Implementasi hashing kata sandi menggunakan bcrypt, utilitas JWT, middleware autentikasi dan otorisasi berbasis peran, serta endpoint login, refresh token, profil pengguna, dan logout.

- **Data Awal dan Pengujian Autentikasi** (`3ac6089`, `346e7f3`): Penambahan script seeder akun Admin dan contoh Anggota serta integration test untuk autentikasi dan Role-Based Access Control (RBAC).

- **Category Management CRUDS** (`23d19f6`, `bf31912`, `32a970d`): Implementasi repository, validasi input, service, controller, route berbasis RBAC, dan integration test pengelolaan kategori.

- **Book Management CRUDS** (`59a9420`, `906e0e8`, `4e88d8d`): Pengembangan pengelolaan buku, validasi data, stok, soft-delete, endpoint API, dan integration test.

- **Member Management CRUDS** (`a51816`, `518a76a`, `44806f2`): Implementasi pengelolaan anggota, validasi input, otorisasi Admin, pemeriksaan tanggungan, soft-delete, dan pengujian integrasi.

- **Borrowing & Return Management** (`7b8d905`, `128248c`, `8222f7d`): Implementasi repository, service transaksi, controller, route RBAC, peminjaman dan pengembalian buku, serta pengujian transaksi.

- **Late Fine Management CRUDS** (`02dbd75`, `a5838e0`, `d4ed210`): Implementasi pengelolaan denda, validasi input, service, controller, endpoint API, serta pengujian integrasi dengan dashboard Admin.

- **Admin Dashboard** (`a809cc4`): Penambahan endpoint ringkasan statistik dashboard untuk mendukung tampilan informasi operasional perpustakaan.

- **Dokumentasi REST API** (`e3bf8f9`, `3272195`, `646fd45`): Penyusunan README backend, dokumentasi endpoint dan konfigurasi lokal, spesifikasi OpenAPI 3.0, serta antarmuka Swagger UI pada `/api/docs`.

- **Penyempurnaan Keamanan dan Validasi** (`321f819`, `44e6252`, `494141d`, `d913ff9`): Penguatan revokasi sesi logout, validasi JSON, pencegahan duplikasi denda otomatis, validasi tipe angka PostgreSQL, serta pengamanan perubahan akun anggota.

- **Perbaikan Transaksi dan Konsistensi Data** (`2f8ed30`, `5f0c8f5`, `150960d`): Penambahan transaksi ACID dan row locking pada pembaruan/penghapusan buku, perbaikan pencarian menggunakan ILIKE, normalisasi nilai NUMERIC JSON, serta penguatan konsistensi transaksi peminjaman dan denda.

- **Pengujian Regresi Keamanan** (`01a726c`, `f889e6a`, `f5878d8`): Penambahan pengujian keamanan lanjutan, penguatan validasi JWT HS256, pembaruan Refresh Token secara atomik, pembatasan panjang password, dan pengujian regresi terhadap kasus ekstrem.


**Riwayat commit backend:** [Lihat seluruh commit API Lybraria](https://github.com/iizaghz/0148_API_Lybraria/commits/main/)

#### Bagian 2 — Inisiasi Project Android & Fondasi UI Frontend (`0148_Lybraria`)

Pengembangan aplikasi Android dimulai pada repository **[0148_Lybraria](https://github.com/iizaghz/0148_Lybraria)** dengan membangun fondasi antarmuka Jetpack Compose terlebih dahulu.

- **Inisiasi Project Android** (`9b27aae`, `4f9cc36`): Pembuatan template project Android Jetpack Compose (`com.izaya.lybraria`) dan sinkronisasi dengan dokumentasi repository utama.

- **Konfigurasi Gradle UI & JDK Toolchain** (`a61cce8`): Penambahan dependensi Jetpack Compose (`material-icons-extended`, `navigation-compose`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`), penyesuaian `minSdk = 26`, serta konfigurasi JDK 25 Gradle toolchain.

- **Tema Material 3** (`76725cb`): Pendefinisian palet warna Lybraria, warna indikator status sirkulasi, serta dukungan tema terang dan gelap pada `Color.kt` dan `Theme.kt`.

- **Resource Dasar UI** (`d8453fd`): Penambahan `dimens.xml`, drawable `loading_img.xml`, dan `strings.xml` tahap awal (label umum, navigasi dasar, dan status badge) tanpa teks hardcode.

- **Komponen UI Reusable Dasar** (`35798f0`): Pembuatan `LybrariaTopAppBar` dan komponen umum pada `KomponenUmum.kt` (`LoadingStateView`, `EmptyStateView`, `ErrorStateView`, `SearchBarField`, `StatusBadge`, dan `DialogKonfirmasi`).

**Hasil:** Backend REST API lengkap beserta dokumentasi & pengujian, serta fondasi project Android dan komponen UI dasar yang siap digunakan untuk tahap slicing layar pada Minggu 4.

**Status: Completed**

### 📅 Minggu 4 (3–11 Desember 2026)

**Fokus: Slicing Antarmuka Jetpack Compose, User Input, dan Navigasi Awal Frontend Lybraria**

Pengembangan pada minggu ini berfokus pada perancangan layar antarmuka, validasi input formulir pengguna, serta navigasi awal antarlayar menggunakan Jetpack Compose dan Navigation Compose pada repository **[0148_Lybraria](https://github.com/iizaghz/0148_Lybraria)**.

- **Resource String Modul Awal** (`9740ea0`): Penambahan string resource pada `strings.xml` untuk layar Login, Dasbor Admin, Master Data, Katalog/Kelola Buku, dan Kategori tanpa teks hardcode.

- **Kontrak & Daftar Rute Navigasi** (`ecc08ab`): Pendefinisian antarmuka `DestinasiNavigasi` serta objek rute seluruh layar Admin dan Anggota pada `DestinasiLybraria.kt`.

- **Layar Login & Validasi Form** (`2f0ec63`): Implementasi `HalamanLogin.kt` dengan form input Email/NIM, kata sandi dengan toggle visibilitas, validasi input klien, serta dialog pengaturan Base URL server backend.

- **Layar Dasbor Admin** (`9090306`): Implementasi `HalamanDasborAdmin.kt` yang menampilkan 6 kartu ringkasan operasional perpustakaan, bagian arsip laporan luring, dan dialog konfirmasi logout.

- **Layar Kelola Kategori** (`53fb442`): Implementasi `HalamanKategori.kt` mencakup daftar kategori, fitur pencarian, dialog tambah/ubah kategori dengan validasi, serta dialog konfirmasi hapus.

- **Layar Katalog & Kelola Buku** (`41f82ec`): Implementasi `HalamanBuku.kt` mencakup daftar kartu buku, pencarian, filter kategori berbasis `FilterChip`, dialog detail buku & pengajuan pinjam, dialog formulir tambah/ubah buku, serta konfirmasi soft-delete.

- **Menu Master Data & Navigasi Preview** (`3447f52`): Pembuatan `HalamanMasterAdmin.kt` (tab Buku & Kategori) serta penghubungan `NavHost` dan `NavigationBar` awal pada `MainActivity.kt` sehingga aplikasi dapat dijalankan mulai dari Login menuju Dasbor dan Master Data.

**Hasil:** Antarmuka awal Lybraria (Login, Dasbor Admin, Master Data Buku & Kategori) telah lolos kompilasi dan dapat dijalankan sebagai alur navigasi preview sebelum masuk ke slicing modul lanjutan (Minggu 5), MVVM (Minggu 6), dan integrasi REST API (Minggu 7).

**Status: Completed**

### 📅 Minggu 5 (11–17 Desember 2026)

**Fokus: Penyelesaian Slicing UI Modul Lanjutan dan Navigasi Preview Dua Peran (Admin & Anggota)**

Pengembangan pada minggu ini melengkapi seluruh sisa antarmuka pengguna dan formulir interaksi pada repository **[0148_Lybraria](https://github.com/iizaghz/0148_Lybraria)** untuk peran Admin maupun Anggota.

- **Resource String Modul Lanjutan** (`11d4ebf`): Penambahan teks UI pada `strings.xml` untuk pengelolaan Anggota, Profil Keanggotaan, Sirkulasi Peminjaman & Pengembalian, Denda Keterlambatan, serta Arsip Lokal tanpa teks hardcode.

- **Layar Kelola Anggota (Admin)** (`580ebc2`): Implementasi `HalamanAnggota.kt` mencakup daftar anggota, pencarian berdasarkan NIM/nama/email/program studi, filter status `AKTIF`/`NONAKTIF`, dialog pendaftaran & ubah data anggota beserta reset kata sandi, serta konfirmasi soft-delete.

- **Layar Profil Keanggotaan (Anggota)** (`24576bc`): Implementasi `HalamanProfilAnggota.kt` menampilkan identitas mahasiswa (NIM, email, program studi, nomor telepon), ringkasan tanggungan aktif, serta tombol keluar dengan dialog konfirmasi.

- **Layar Sirkulasi Peminjaman & Pengembalian** (`d8f854b`): Implementasi `HalamanPeminjaman.kt` berbasis peran (Admin & Anggota) dengan pencarian, filter 6 status sirkulasi, dialog pinjam langsung, aksi verifikasi/tolak/pengembalian/batal, serta opsi simpan bukti dan laporan.

- **Layar Denda Keterlambatan** (`b3338d1`): Implementasi `HalamanDenda.kt` mencakup daftar denda, filter `Belum Lunas`/`Lunas`, informasi pembayaran tunai perpustakaan untuk Anggota, form denda korektif, serta konfirmasi pelunasan tunai dan penghapusan korektif untuk Admin.

- **Layar Arsip Lokal Luring** (`0c20f8f`): Implementasi `HalamanArsipLokal.kt` untuk menampilkan daftar berkas arsip `.txt`/`.json`, dialog pratinjau isi berkas monospace, dan dialog konfirmasi hapus berkas.

- **Aktivasi Tab Anggota & Navigasi Preview 2 Peran** (`562f1ce`): Penambahan tab `Anggota` pada `HalamanMasterAdmin.kt` serta perluasan `NavHost` dan `NavigationBar` di `MainActivity.kt` untuk navigasi 5 menu **Admin** (`Dasbor`, `Kelola`, `Sirkulasi`, `Denda`, `Arsip`) dan 5 menu **Anggota** (`Katalog`, `Pinjam`, `Denda`, `Arsip`, `Profil`).

**Hasil:** Seluruh layar antarmuka Lybraria untuk peran Admin dan Anggota telah selesai dirancang, lolos kompilasi (`:app:assembleDebug`), dan dapat diuji alurnya secara interaktif sebelum penerapan arsitektur MVVM pada Minggu 6.

**Status: Completed**

### 📅 Minggu 6 (18–24 Desember 2026)

**Fokus: Penyelesaian Arsitektur MVVM, Local File Storage, Integrasi Penuh REST API, dan Penguatan Validasi Input**

Pengembangan pada minggu ini menyelesaikan integrasi utuh aplikasi mobile Lybraria pada repository **[0148_Lybraria](https://github.com/iizaghz/0148_Lybraria)** dengan backend **[0148_API_Lybraria](https://github.com/iizaghz/0148_API_Lybraria)** beserta penyempurnaan kontrol input di seluruh formulir.

- **Konfigurasi Dependensi REST API & String Validasi** (`e9b82d0`): Penambahan Retrofit, OkHttp, `kotlinx-serialization-json`, `DEFAULT_BASE_URL`, serta string fallback error jaringan/HTTP dan pesan validasi formulir di `strings.xml`.

- **Penyimpanan Lokal Terenkripsi & Arsip Luring** (`3cd113a`): Implementasi `SessionManager.kt` (Android Keystore AES-256-GCM untuk JWT & Base URL) serta `LocalArchiveManager.kt` untuk simpan/baca/hapus berkas arsip `.txt`/`.json` pada penyimpanan internal perangkat (tanpa Room Database).

- **Model DTO & Layanan REST API** (`2558ea2`): Implementasi DTO `@Serializable` beserta wrapper `UiText` pada `DataLybraria.kt` dan seluruh endpoint REST API pada `ServiceApiLybraria.kt`.

- **Repository, DI Container & Auto Refresh Token** (`ddef82b`): Implementasi `RepositoryLybraria.kt`, `ContainerApp.kt` (OkHttp `DynamicBaseUrlInterceptor`, `AuthHeaderInterceptor`, dan `TokenRefreshAuthenticator`), `AplikasiLybraria.kt`, serta pembaruan `AndroidManifest.xml`.

- **Utilitas Validasi Input & Kontrol Picker Material 3** (`bc13750`): Penambahan `UiState`, objek `InputFilter` (pembatasan karakter sesuai tipe kolom), komponen `LybrariaDatePickerField` (`DatePickerDialog` Material 3), `QuantityStepperField`, dan formatter arsip di `KomponenUmum.kt`.

- **Implementasi Seluruh ViewModel & Factory** (`45c9800`, `51cf21a`): Implementasi `LoginViewModel`, `DashboardViewModel`, `BukuViewModel`, `KategoriViewModel`, `AnggotaViewModel`, `PeminjamanViewModel`, `DendaViewModel` (termasuk daftar transaksi peminjaman yang memenuhi syarat denda korektif), `ArsipViewModel`, dan `PenyediaViewModel`.

- **Integrasi Penuh Seluruh Layar & Validasi Ketat** (`23e6d9e`, `d8b4fab`, `5fb9757`): Menghubungkan seluruh layar ke ViewModel dan REST API nyata dengan pembatasan input di setiap form (huruf-spasi untuk Nama & Prodi, angka untuk NIM/Telepon/Tahun/Stok/Denda, validasi format email & Base URL, `QuantityStepperField` untuk jumlah pinjam, `DatePickerDialog` untuk tanggal pinjam/jatuh tempo/kembali/bayar tunai, serta dropdown transaksi untuk denda korektif).

- **Navigasi Role-Based Penuh** (`3cfb01b`): Implementasi `PetaNavigasi.kt` (`LybrariaApp`, `HostNavigasiAdmin`, `HostNavigasiAnggota`) dan entry point bersih pada `MainActivity.kt`.

### 📅 Minggu 7 (25 Desember 2026 – 1 Januari 2027)

**Fokus: Evaluasi Pengujian Emulator, Penyempurnaan UX Formulir, dan Perbaikan Bug Menyeluruh**

Pengembangan pada minggu ini berfokus pada pengujian langsung aplikasi di emulator bersama backend PostgreSQL serta perbaikan seluruh temuan bug tata letak, validasi formulir, pencarian, dan penyegaran data pada repository **[0148_Lybraria](https://github.com/iizaghz/0148_Lybraria)**.

- **Penguatan Enkripsi Sesi, Resource Fakultas-Prodi & String Validasi** (`59445fd`): Perbaikan fallback enkripsi/dekripsi `SessionManager` dengan prefix eksplisit (`enc:`/`b64:`), perbaikan target anotasi `@param:StringRes` pada `DataLybraria.kt` (0 compiler warning), penambahan daftar 10 Fakultas dan 26 Program Studi di `arrays.xml`, serta pembaruan resource string validasi NIM 11 digit dan picker.

- **Komponen UI Lanjutan & Anti-Getar** (`cd23fcc`): Penambahan `LybrariaFormDialog` (dialog formulir ber-viewport stabil untuk mengatasi scroll bergetar saat keyboard aktif + tap di luar kolom untuk menutup keyboard), `LybrariaNoteTextField` (`ImeAction.Done` tombol `✓` di keyboard untuk kolom deskripsi/catatan), `SearchablePickerField`, `LybrariaPullToRefreshBox`, `FakultasProdiDropdowns`, serta pembatasan tanggal lampau (`minIsoDate`) pada `LybrariaDatePickerField`.

- **Debounce Pencarian & Jumlah Data pada Filter** (`d04e6f5`): Pembatalan request lama (`Job.cancel()`) dengan debounce 180 ms pada seluruh ViewModel pencarian untuk mencegah *race condition*, serta penghitungan jumlah item secara akurat untuk setiap chip filter status.

- **Perbaikan Nested Scaffold Insets, Pull-to-Refresh & Alur Keyboard** (`eb9b13b`): Penghapusan *double `WindowInsets`* pada `PetaNavigasi.kt` dan seluruh layar tab agar daftar tidak terpotong di atas *NavigationBar*, penggantian tombol refresh dengan *swipe-down* (`PullToRefreshBox`), auto-refresh saat berpindah tab (`LaunchedEffect`), serta alur keyboard `Next`/`Done` di `HalamanLogin.kt`.

- **Penyempurnaan Validasi Buku, Kategori & Anggota** (`4ca0929`): Penegakan NIM tepat **11 digit angka** dengan counter `0/11`, penerapan dropdown berjenjang **Fakultas → Program Studi** di Tambah/Ubah Anggota dan Profil, tombol submit otomatis *disabled* bila kolom wajib kosong atau belum ada perubahan (`hasChanges`), validasi stok tidak kurang dari jumlah sedang dipinjam, serta angka jumlah pada chip filter Buku & Anggota.

- **Penyempurnaan Sirkulasi Peminjaman & Denda** (`0b5abb4`): Penonaktifan tanggal lampau pada *DatePicker* Tanggal Pinjam, Jatuh Tempo, Tanggal Kembali, dan Tanggal Bayar Tunai, penggantian pilihan Anggota, Buku, dan Transaksi Peminjaman dengan `SearchablePickerField` yang mendukung pencarian real-time, serta penggantian seluruh tombol refresh dengan *swipe-down*.

- **Penyempurnaan Form Buku: Auto Kode Buku, Stepper Stok & Picker Lokasi Rak** (`4a92d75`): Penambahan pembuatan kode buku otomatis berbasis inisial kategori dan nomor urut (`BK-<KATEGORI>-<NNN>`), komponen `StockStepperField` terpadu (`-` / input angka / `+`, anti-minus) berdampingan dengan `Tahun*`, validasi dinamis tahun terbit maksimal tahun berjalan (`LocalDate.now().year`), serta dropdown pencarian lokasi rak kampus (`RAK-A1`–`RAK-E5` berdasarkan Lantai & Zona).

# Dompet Deadline
**Dompet Deadline** adalah aplikasi desktop berbasis Java Swing dan SQLite untuk membantu mahasiswa mengelola keuangan pribadi sekaligus mengatur tugas kuliah dan tenggat waktunya dalam satu aplikasi.

## Identitas Project
| Informasi | Keterangan |
|---|---|
| Nama | As-Sajadah Khaira |
| NPM | 250810701100005 |
| Praktikum | Pemrograman Berorientasi Objek |
| Kelas | A |
| Pengerjaan | Individu |
| Lisensi | MIT License |

## Latar Belakang
Mahasiswa memiliki dua kebutuhan yang perlu dikelola secara bersamaan, yaitu mengatur keuangan pribadi dan menyelesaikan tugas kuliah sesuai tenggat waktu. Dompet Deadline menggabungkan pencatatan transaksi keuangan dan pengelolaan tugas dalam satu aplikasi desktop agar keduanya lebih mudah dipantau.

## Fitur Aplikasi
### Dashboard
- Menampilkan sisa uang pada bulan berjalan, yaitu total pemasukan dikurangi total pengeluaran.
- Menampilkan total pengeluaran aktual yang terhubung ke tugas aktif.
- Menampilkan grafik pengeluaran berdasarkan kategori.
- Menampilkan hingga tiga tugas aktif dengan tenggat terdekat.

### Transaksi
- Menambah, mengubah, dan menghapus transaksi pemasukan maupun pengeluaran.
- Menyimpan tanggal, jumlah rupiah, kategori, catatan, serta relasi tugas yang bersifat opsional.
- Menampilkan riwayat transaksi dalam tabel.
- Mengekspor transaksi ke CSV.

### Tugas
- Menambah, mengubah, dan menghapus tugas.
- Menyimpan judul, mata kuliah, tenggat, prioritas, dan status penyelesaian.
- Menghubungkan transaksi pengeluaran ke tugas untuk menghitung pengeluaran aktual per tugas.

### Kategori
- Menambah dan menampilkan kategori pemasukan serta pengeluaran secara terpisah.

### Pengingat Tenggat
- Memeriksa tugas aktif yang tenggatnya berada pada hari ini sampai satu hari ke depan.
- Mengirim notifikasi melalui `SystemTray` jika didukung sistem operasi.
- Menggunakan dialog Swing sebagai alternatif jika `SystemTray` tidak tersedia.

> **Catatan:** Biaya tugas dihitung dari transaksi pengeluaran yang dihubungkan ke tugas. Versi kode ini belum memiliki kolom estimasi biaya pada tabel tugas.

### Fitur Bonus
Selain fitur utama, Dompet Deadline juga dilengkapi dengan fitur bonus berupa dashboard visual yang menampilkan ringkasan kondisi keuangan dan grafik kategori transaksi, pengingat tenggat tugas untuk membantu pengguna menyelesaikan tugas tepat waktu, serta fitur ekspor data transaksi ke format CSV agar data keuangan dapat disimpan dan diolah kembali menggunakan aplikasi spreadsheet.

## Demo Aplikasi
### Dashboard
![Dashboard Dompet Deadline](Output/Dashboard.png)

### Transaksi
![Transaksi Dompet Deadline](Output/Transaksi.png)

### Daftar Tugas
![Daftar Tugas Dompet Deadline](Output/DaftarTugas.png)

### Kategori
![Kategori Dompet Deadline](Output/Kategori.png)

## Teknologi
| Teknologi | Kegunaan |
|---|---|
| Java JDK 21 | Bahasa dan runtime aplikasi |
| Java Swing | Antarmuka desktop |
| SQLite | Penyimpanan data lokal |
| SQLite JDBC | Koneksi Java ke SQLite |
| Apache Maven | Pengelolaan dependency, pengujian, dan build |
| JUnit 5 | Unit testing |
| Git dan GitHub | Version control dan penyimpanan repository |

## Persyaratan Sistem
- JDK 21 atau lebih baru.
- Apache Maven 3.8 atau lebih baru.
- Koneksi internet saat pertama kali build agar Maven dapat mengunduh dependency.

Periksa instalasi melalui terminal:

```bash
java -version
mvn -version
```

Extension Java dan Maven di Visual Studio Code membantu navigasi dan integrasi IDE. Extension tersebut tidak menggantikan instalasi JDK atau Maven.

## Mengunduh dan Membuka Project
Clone repository:

```bash
git clone https://github.com/Saa69S/DompetDeadline_Tugas3-2505.git
```

Masuk ke folder project:

```bash
cd DompetDeadline_Tugas3-2505
```

Buka folder tersebut di Visual Studio Code melalui **File → Open Folder**. Pastikan folder yang dibuka adalah folder yang berisi `pom.xml`, bukan folder `src` atau subfolder lainnya.

## Menjalankan Aplikasi dari Source Code
Compile source code:

```bash
mvn clean compile
```

Jalankan aplikasi:

```bash
mvn exec:java
```

Maven dikonfigurasi untuk menjalankan kelas utama `com.dompetdeadline.Main`.

## Pengujian Otomatis (JUnit)
Project menggunakan JUnit 5 untuk menguji fungsi utilitas yang tidak bergantung pada tampilan Swing maupun database.

Unit test yang tersedia:
- `FormatTest`: menguji format angka rupiah, termasuk nilai nol.
- `DateUtilTest`: menguji parsing tanggal valid, penolakan tanggal tidak valid, dan konversi tanggal ISO ke format tampilan.

Jalankan unit test:

```bash
mvn clean test
```

Jalankan pemeriksaan build lengkap beserta pengujian:

```bash
mvn clean verify
```

Hasil yang diharapkan adalah `BUILD SUCCESS` dan lima pengujian berhasil tanpa kegagalan. Hasil aktual harus dikonfirmasi dengan menjalankan perintah tersebut di komputer masing-masing.

## Membuat Executable JAR
Build aplikasi beserta dependency ke dalam JAR:

```bash
mvn clean package
```

File hasil build:

```text
target/dompet-deadline-1.0.0.jar
```

Jalankan JAR:

```bash
java -jar target/dompet-deadline-1.0.0.jar
```

## Struktur Project
```text
DompetDeadline_Tugas3-2505/
├── .github/
│   └── workflows/
│       └── maven.yml
├── .vscode/
│   └── extensions.json
├── Output/
│   ├── Dashboard.png
│   ├── Transaksi.png
│   ├── DaftarTugas.png
│   └── Kategori.png
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/dompetdeadline/
│   │           ├── Main.java
│   │           ├── model/
│   │           │   ├── Category.java
│   │           │   ├── Task.java
│   │           │   └── Transaction.java
│   │           ├── repository/
│   │           │   ├── Database.java
│   │           │   └── FinanceRepository.java
│   │           ├── service/
│   │           │   ├── CsvExporter.java
│   │           │   ├── DashboardService.java
│   │           │   └── ReminderService.java
│   │           ├── util/
│   │           │   ├── DateUtil.java
│   │           │   └── Format.java
│   │           └── view/
│   │               ├── ChartPanel.java
│   │               └── MainFrame.java
│   └── test/
│       └── java/
│           └── com/dompetdeadline/util/
│               ├── DateUtilTest.java
│               └── FormatTest.java
├── .gitignore
├── LICENSE
├── README.md
└── pom.xml
```

## Database dan Penyimpanan Data
Aplikasi membuat folder database secara otomatis pada direktori home pengguna:
- **Windows:** `%USERPROFILE%\.dompetdeadline\dompetdeadline.db`
- **Linux/macOS:** `~/.dompetdeadline/dompetdeadline.db`

Database tidak disimpan di dalam repository. File database lokal dikecualikan oleh `.gitignore`.

Tabel utama:
- `kategori`: `id`, `nama`, `jenis`.
- `tugas`: `id`, `judul`, `mata_kuliah`, `tenggat`, `prioritas`, `selesai`.
- `transaksi`: `id`, `tanggal`, `jumlah`, `kategori_id`, `jenis`, `tugas_id` (opsional), `catatan`.

Relasi `transaksi.tugas_id` menggunakan `ON DELETE SET NULL`, sehingga transaksi tetap tersimpan ketika tugas terkait dihapus.

## Format Data
- Tanggal pada form menggunakan format **DD-MM-YYYY**.
- Tanggal disimpan ke database dalam format ISO **YYYY-MM-DD**.
- Nilai uang menggunakan bilangan bulat rupiah (`long` di Java dan `INTEGER` di SQLite).
- Query yang menerima input menggunakan `PreparedStatement`.
- Grafik kategori digambar melalui `paintComponent()` pada `ChartPanel`, tanpa pustaka grafik eksternal.

## Continuous Integration
GitHub Actions menjalankan workflow pada `.github/workflows/maven.yml` ketika ada push atau pull request ke branch `main`. Workflow menggunakan JDK 21 dan menjalankan:

```bash
mvn --batch-mode clean verify
```

Dengan demikian, proses CI memeriksa kompilasi dan menjalankan unit test secara otomatis.

## Catatan Pengembangan
- Letakkan kode aplikasi pada `src/main/java/com/dompetdeadline/` sesuai package.
- Letakkan unit test pada `src/test/java/` dengan struktur package yang sesuai.
- Pertahankan query SQL di package `repository`.
- Letakkan logika bisnis di package `service`.
- Jangan commit folder `target/`, file database lokal, atau konfigurasi pribadi.
- Periksa perubahan sebelum commit menggunakan `git status`.

## Lisensi
Project ini menggunakan **MIT License**. Lihat file `LICENSE` untuk ketentuan penggunaan, penyalinan, modifikasi, dan distribusi.
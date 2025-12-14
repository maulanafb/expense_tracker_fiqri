# 💰 Catatan Keuangan - Aplikasi Pencatat Pengeluaran & Pemasukan

<div align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Java-orange.svg" alt="Language">
  <img src="https://img.shields.io/badge/MinSDK-24-blue.svg" alt="Min SDK">
  <img src="https://img.shields.io/badge/TargetSDK-35-blue.svg" alt="Target SDK">
</div>

## 📱 Tentang Aplikasi

**Catatan Keuangan** adalah aplikasi Android untuk mencatat dan mengelola keuangan pribadi (income & expense tracker). Aplikasi ini membantu pengguna untuk:
- 📊 Memantau pemasukan dan pengeluaran harian
- 💵 Mengetahui saldo keuangan secara real-time
- 📁 Mengkategorikan transaksi (Makanan, Transportasi, Belanja, dll)
- 📅 Melihat riwayat transaksi berdasarkan periode waktu
- ✏️ Mengelola transaksi dengan fitur CRUD lengkap

**Design Inspiration:** Mengadopsi UI style **iOS Minimalist** dengan tampilan clean, modern, dan user-friendly.

---

## ✨ Fitur Utama

### 1. 📋 Daftar Transaksi (RecyclerView)
- Menampilkan semua transaksi dalam bentuk list dengan CardView
- Setiap card menampilkan: Icon kategori, Keterangan, Kategori & Tanggal, Jumlah uang
- Warna berbeda untuk pemasukan (hijau) dan pengeluaran (merah)
- Click card untuk edit transaksi
- Long-press card untuk hapus transaksi

### 2. ➕ Tambah & Edit Transaksi (CRUD Operations)
**Input Controls yang tersedia:**
- ✏️ **EditText** untuk Jumlah dan Keterangan
- 🔘 **RadioButton** untuk Jenis Transaksi (Pemasukan/Pengeluaran)
- 🔘 **RadioButton** untuk Kategori (6 pilihan dengan icon emoji)
- ☑️ **Checkbox** untuk menandai transaksi berulang
- 📅 **DatePicker** untuk memilih tanggal transaksi
- 💾 **Button** Simpan dan Batal

**Kategori tersedia:**
- 🍔 Makanan & Minuman
- 🚗 Transportasi
- 🛍️ Belanja
- 🎮 Hiburan
- 💊 Kesehatan
- 📦 Lainnya

### 3. 📅 Date Picker
- Memilih tanggal transaksi dengan Calendar Dialog
- Format tampilan cerdas:
  - "Hari Ini" untuk transaksi hari ini
  - "Kemarin" untuk transaksi kemarin
  - "14 Des 2024" untuk tanggal lainnya (format Indonesia)

### 4. 💾 SQLite Database
- Penyimpanan data lokal dengan SQLite
- Data persisten dan tidak hilang saat:
  - Aplikasi ditutup dan dibuka kembali
  - Device dirotasi (portrait ↔ landscape)
  - Aplikasi di-force stop
- Query efisien untuk filter dan kalkulasi

### 5. 🎨 Modern UI Design (iOS Minimalist)
**Warna Palette:**
- Primary Blue: `#007AFF` (iOS style)
- Income Green: `#34C759`
- Expense Red: `#FF3B30`
- Background: `#F2F2F7` (light gray)

**UI Features:**
- 💳 Summary card menampilkan Total Pemasukan, Total Pengeluaran, dan Saldo
- 🔍 Filter chip untuk memfilter transaksi (Semua, Hari Ini, Minggu Ini, Bulan Ini)
- 📊 Empty state dengan icon dan pesan saat belum ada transaksi
- ➕ Floating Action Button untuk tambah transaksi baru
- 🎯 Status bar transparan dengan proper padding
- 📱 Clean card-based layout tanpa shadow berlebihan

---

## 🛠️ Teknologi yang Digunakan

- **Bahasa:** Java
- **Platform:** Android (Min SDK 24 - Android 7.0)
- **Database:** SQLite
- **UI Components:**
  - RecyclerView & CardView
  - Material Design 3
  - ConstraintLayout & CoordinatorLayout
  - FloatingActionButton
  - Chip & ChipGroup untuk filter
- **Architecture:** MVC (Model-View-Controller)

---

## 📁 Struktur Project

```
app/src/main/
├── java/com/fiqri/uas/
│   ├── MainActivity.java                 # Activity utama dengan RecyclerView
│   ├── AddEditTransactionActivity.java   # Activity form tambah/edit transaksi
│   ├── Transaction.java                  # Model class untuk transaksi
│   ├── TransactionAdapter.java           # Adapter RecyclerView
│   └── DatabaseHelper.java               # SQLite database helper
│
├── res/
│   ├── layout/
│   │   ├── activity_main.xml            # Layout main screen
│   │   ├── activity_add_edit.xml        # Layout form
│   │   └── item_transaction.xml         # Layout item RecyclerView
│   │
│   ├── values/
│   │   ├── colors.xml                   # iOS minimalist color palette
│   │   ├── strings.xml                  # Semua string dalam bahasa Indonesia
│   │   └── themes.xml                   # App theme & styles
│   │
│   └── mipmap/                          # App launcher icon
│
└── AndroidManifest.xml                  # App configuration
```

---

## 🗄️ Database Schema

**Tabel: `transactions`**

| Column | Type | Description |
|--------|------|-------------|
| `id` | INTEGER | Primary key (auto increment) |
| `type` | TEXT | Jenis transaksi: "Income" atau "Expense" |
| `category` | TEXT | Kategori: Food, Transport, Shopping, Entertainment, Health, Other |
| `amount` | INTEGER | Jumlah uang dalam Rupiah |
| `description` | TEXT | Keterangan transaksi (max 100 karakter) |
| `transaction_date` | TEXT | Tanggal transaksi (format: yyyy-MM-dd) |
| `is_recurring` | INTEGER | 0 = sekali, 1 = berulang |
| `created_at` | TEXT | Timestamp pembuatan record |

**Sample Query:**
```sql
-- Get all transactions
SELECT * FROM transactions ORDER BY transaction_date DESC, id DESC;

-- Get total income
SELECT SUM(amount) FROM transactions WHERE type = 'Income';

-- Get total expense
SELECT SUM(amount) FROM transactions WHERE type = 'Expense';

-- Get balance
SELECT 
  (SELECT SUM(amount) FROM transactions WHERE type = 'Income') - 
  (SELECT SUM(amount) FROM transactions WHERE type = 'Expense') 
AS balance;
```

---

## 🚀 Cara Instalasi

### Prasyarat
- Android Studio Arctic Fox atau lebih baru
- JDK 11 atau lebih tinggi
- Android SDK dengan Min API Level 24

### Langkah Instalasi

1. **Clone repository**
   ```bash
   git clone https://github.com/username/CatatanPengeluaranFiqri.git
   cd CatatanPengeluaranFiqri
   ```

2. **Buka project di Android Studio**
   - File → Open → Pilih folder project
   - Tunggu Gradle sync selesai

3. **Build project**
   ```bash
   ./gradlew assembleDebug
   ```
   atau
   ```bash
   gradlew.bat assembleDebug  # Windows
   ```

4. **Run aplikasi**
   - Connect device atau jalankan emulator
   - Klik tombol Run (▶️) di Android Studio
   - Atau gunakan command:
     ```bash
     ./gradlew installDebug
     ```

---

## 📖 Cara Menggunakan Aplikasi

### 1️⃣ Tambah Transaksi Baru
1. Tekan tombol **+** (FAB) di kanan bawah
2. Pilih **Jenis Transaksi**: Pengeluaran atau Pemasukan
3. Masukkan **Jumlah** uang (dalam Rupiah)
4. Masukkan **Keterangan** transaksi
5. Pilih **Kategori** yang sesuai
6. Pilih **Tanggal** transaksi (default: Hari Ini)
7. Centang **Transaksi berulang** jika diperlukan
8. Tekan tombol **Simpan**

### 2️⃣ Edit Transaksi
1. **Tap** pada card transaksi yang ingin diedit
2. Ubah data yang diperlukan
3. Tekan tombol **Simpan**

### 3️⃣ Hapus Transaksi
1. **Long-press** (tekan lama) pada card transaksi
2. Konfirmasi penghapusan dengan tekan **Ya**

### 4️⃣ Filter Transaksi
Gunakan chip filter di bawah summary card:
- **Semua**: Tampilkan semua transaksi
- **Hari Ini**: Tampilkan transaksi hari ini saja
- **Minggu Ini**: Tampilkan transaksi 7 hari terakhir
- **Bulan Ini**: Tampilkan transaksi bulan ini saja

### 5️⃣ Lihat Summary
Summary card di bagian atas menampilkan:
- 💵 **Total Pemasukan**: Jumlah semua pemasukan
- 💸 **Total Pengeluaran**: Jumlah semua pengeluaran
- 💰 **Saldo**: Selisih pemasukan - pengeluaran

---

## 🧪 Testing

### Fungsionalitas yang Ditest
- ✅ Create: Tambah transaksi baru
- ✅ Read: Load dan tampilkan transaksi
- ✅ Update: Edit transaksi existing
- ✅ Delete: Hapus transaksi dengan konfirmasi
- ✅ Data persistence setelah app restart
- ✅ Data persistence setelah device rotation
- ✅ Filter transaksi by date range
- ✅ Kalkulasi total income, expense, balance
- ✅ Format currency Indonesia (Rp)
- ✅ Format tanggal Indonesia
- ✅ Validasi input (amount > 0, description not empty)

### Test Scenario
```
1. Install aplikasi
2. Tambah 5 transaksi (3 pengeluaran, 2 pemasukan)
3. Verifikasi summary card menampilkan total yang benar
4. Filter "Hari Ini" → harus tampil transaksi hari ini
5. Click 1 transaksi → form edit terbuka dengan data pre-filled
6. Edit amount → save → verifikasi perubahan
7. Long-press 1 transaksi → delete → konfirmasi Ya → transaksi hilang
8. Close dan reopen app → semua data masih ada ✅
9. Rotate device → semua data tetap tampil ✅
10. Force stop app → buka lagi → data persist ✅
```

---

## 📸 Screenshots

### Main Screen
- Summary card dengan total pemasukan, pengeluaran, dan saldo
- Filter chips (Semua, Hari Ini, Minggu Ini, Bulan Ini)
- List transaksi dengan icon kategori dan warna berbeda untuk income/expense
- FAB button untuk tambah transaksi

### Add/Edit Transaction Screen
- Form input lengkap dengan semua controls
- RadioButton untuk jenis transaksi dan kategori
- DatePicker untuk pilih tanggal
- Checkbox untuk transaksi berulang
- Button simpan dan batal

### Empty State
- Icon dan pesan ketika belum ada transaksi
- Ajakan untuk menambah transaksi pertama

---

## 🎯 Fitur yang Memenuhi Requirements

### Penilaian UAS (Total: 80 Poin)

✅ **RecyclerView Display (20 Poin)**
- RecyclerView dengan CardView
- Icon kategori (emoji)
- Text: keterangan, kategori, tanggal, jumlah
- Click to edit, long-press to delete

✅ **CRUD Operations (15 Poin)**
- Create: Tambah transaksi baru
- Read: Load semua transaksi
- Update: Edit transaksi
- Delete: Hapus dengan konfirmasi
- Input controls: EditText (2), RadioButton (8), Checkbox (1), Button (2)

✅ **Date Picker (5 Poin)**
- DatePickerDialog untuk pilih tanggal
- Format display: Hari Ini, Kemarin, atau tanggal lengkap

✅ **SQLite Database (20 Poin)**
- DatabaseHelper extends SQLiteOpenHelper
- CRUD methods lengkap
- Data persistence terjamin
- Query untuk filter dan kalkulasi

✅ **Modern UI Design (20 Poin)**
- iOS Minimalist style
- Clean color palette
- Summary card dengan gradient
- Material Design 3 components
- Smooth animations
- Status bar integration

---

## 🔮 Future Improvements

Fitur yang bisa ditambahkan di versi mendatang:
- 📊 Grafik pie chart untuk breakdown pengeluaran per kategori
- 🔍 Search transaksi by description
- 📤 Export data ke CSV/Excel
- 💾 Backup & restore data
- 🎨 Dark mode support
- 🔔 Reminder untuk catat transaksi
- 📈 Laporan bulanan/tahunan
- 💱 Multi-currency support
- 🔒 Lock app dengan PIN/fingerprint
- ☁️ Cloud sync (Firebase)

---

## 👨‍💻 Developer

**Fiqri**
- 📧 Email: [your-email@example.com]
- 🐙 GitHub: [@yourusername]
- 🎓 Project: Tugas UAS Pemrograman Mobile

---

## 📄 License

```
Copyright (c) 2024 Fiqri

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 🙏 Acknowledgments

- Desain UI terinspirasi dari aplikasi Spendee & Wallet di Google Play Store
- Icon emoji menggunakan Unicode standard
- Material Design 3 guidelines dari Google
- Color palette mengadopsi iOS Human Interface Guidelines

---

## 📞 Support

Jika ada pertanyaan atau issue, silakan:
1. Buka issue di GitHub repository
2. Hubungi via email
3. Diskusi di bagian Discussions

---

<div align="center">
  <p>Made with ❤️ by Fiqri</p>
  <p>⭐ Star this repo if you find it useful!</p>
</div>

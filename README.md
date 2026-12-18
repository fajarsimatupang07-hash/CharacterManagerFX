## TP19 — Character Manager Sprint #8 (Event Handling: Mouse, Key, Listener & Analisis MVC)

Branch: `sprint-8-layout`  
Dokumen Analisis (Bagian D): [JavaVisual_TP19_253303621268_Royson Fajar Simatupang](https://docs.google.com/document/d/1QJZBpqDVb7P6-QXjymdBs7EYXBWPUNdYwMm-b4wYcTA/edit?usp=sharing)

### Ringkasan Implementasi
- **FXML & Event Binding (`CharacterView.fxml`)**: Memuat `filterCombo` (`#handleFilter`), `nameCounter` (`0/20`), `saveButton` (`#handleSave`), `resetButton` (`#handleReset`), `deleteButton` (`#handleDelete`), serta `nameField` (`onAction="#handleSave"`, `onKeyPressed="#handleNameKey"`).
- **ChangeListener (`nameField.textProperty()`)**: Memperbarui counter `n/20`, menonaktifkan `saveButton` saat nama kosong, dan membersihkan pesan error saat pengguna mengetik. `resetForm()` dipanggil dari `handleSave()` dan `handleNameKey()`.
- **Interaksi Kartu**: Hover (`setOnMouseEntered`, `setOnMouseExited`), klik pilih/batal pilih (`setOnMouseClicked`), dan klik ganda untuk menyalin nama ke `nameField` + pindah fokus tanpa merusak status pemilihan kartu serta tanpa menimpa warna kartu terpilih.
- **Shortcut Keyboard**: Tekan `Esc` pada `nameField` (`onKeyPressed` + `KeyCode.ESCAPE`) mengosongkan form.
- **Filter & Hapus via Model**: `handleFilter()` memakai `findByType()` milik Model (dengan *guard* null dan header `"n dari total"`). Tombol Hapus aktif hanya saat ada kartu terpilih dan memanggil `removeCharacter(String)` dari Model.

### Perilaku Buatan Sendiri (Mini-Challenge)
- **Nama Fitur**: Shortcut `Ctrl + F` untuk Fokus & Membuka Filter Role
- **Event yang Digunakan**: `KeyEvent` (`onKeyPressed` pada `nameField`, mengecek `event.isControlDown()` dan `KeyCode.F`)
- **Pembagian Lapisan**:
  - **View/FXML**: `nameField` (sumber `KeyEvent`) dan `filterCombo` (target fokus & dropdown role).
  - **Controller**: Memeriksa kombinasi tombol di `handleNameKey()`, memanggil `requestFocus()` dan `show()` pada `filterCombo`, lalu memanggil `event.consume()`.
  - **Model**: Tidak terlibat; penyaringan data tetap dilakukan oleh `manager.findByType()` saat `handleFilter()` berjalan.

### Screenshot TP19
1. **Counter nama aktif**:  
   ![Counter Nama Aktif](docs/tp19-counter.png)
2. **Kartu hover**:  
   ![Kartu Hover](docs/tp19-hover.png)
3. **Kartu terpilih dengan status detail**:  
   ![Kartu Terpilih](docs/tp19-selected.png)
4. **Filter aktif dengan header "n dari total"**:  
   ![Filter Aktif](docs/tp19-filter.png)

### Tabel Uji (15 Kasus)

| No | Aksi | Hasil Diharapkan | Hasil Nyata | Konsep Event yang Diuji |
| :- | :--- | :--- | :--- | :--- |
| 1 | Ketik nama di `nameField` | Counter berubah `n/20`, error hilang, tombol Simpan aktif | Lulus | `ChangeListener` (`textProperty`) |
| 2 | Kosongkan `nameField` | Counter `0/20`, tombol Simpan nonaktif | Lulus | `ChangeListener` + guard validasi |
| 3 | Klik Simpan dengan nama valid | Karakter tersimpan, kartu muncul, form ter-reset | Lulus | `ActionEvent` (`onAction`) |
| 4 | Tekan `Enter` di `nameField` | Memicu simpan seperti klik tombol Simpan | Lulus | `ActionEvent` (`onAction`) |
| 5 | Tekan `Esc` di `nameField` | Form kosong/ter-reset, `resetForm()` terpanggil | Lulus | `KeyEvent` (`onKeyPressed`, `KeyCode.ESCAPE`) |
| 6 | Hover kartu biasa | Warna/efek hover muncul | Lulus | `MouseEvent` (`setOnMouseEntered`) |
| 7 | Unhover kartu biasa | Kembali ke gaya normal | Lulus | `MouseEvent` (`setOnMouseExited`) |
| 8 | Klik kartu | Kartu terpilih, tombol Hapus aktif, status detail tampil | Lulus | `MouseEvent` (`setOnMouseClicked`) |
| 9 | Hover kartu yang sedang terpilih | Warna kartu terpilih tidak tertimpa hover | Lulus | State guard pada `MouseEvent` |
| 10 | Klik ulang kartu terpilih | Pilihan batal, tombol Hapus nonaktif | Lulus | Toggle selection (`MouseEvent`) |
| 11 | Klik ganda pada kartu | Nama tersalin ke `nameField`, fokus pindah, seleksi tetap | Lulus | `MouseEvent` (`clickCount == 2`) |
| 12 | Klik Hapus saat kartu terpilih | Karakter terhapus lewat `removeCharacter(String)` di Model | Lulus | `ActionEvent` + delegasi Model |
| 13 | Pilih role di `filterCombo` | Daftar tersaring via `findByType()`, header `"n dari total"` | Lulus | `ActionEvent` + null guard |
| 14 | Tekan `Ctrl + F` di `nameField` | Fokus berpindah ke `filterCombo` dan dropdown terbuka | Lulus | `KeyEvent` (`isControlDown()` + `KeyCode.F`, `consume()`) |
| 15 | Pilih filter role yang belum ada karakternya | Muncul teks *"Tidak ada karakter pada filter ini"* dan header `0 dari total` | Lulus | `ActionEvent` + `findByType()` + empty state |

### Regresi Matriks v0.7
| Fitur v0.7 | Status | Perbaikan / Catatan |
| :--- | :--- | :--- |
| Tambah karakter & validasi level (1–99) | Lulus | Berjalan sesuai aturan v0.7; input non-angka dan di luar 1–99 tertahan validasi |
| Cegah nama karakter duplikat | Lulus | Pengecekan `manager.isNameTaken(name)` di `validateName()` tetap berjalan |
| Render daftar kartu & reset form | Lulus | Deklarasi XML `CharacterView.fxml` dipastikan bersih di baris 1 agar lolos parsing `FXMLLoader` |

### Peta Handler

| Event | Node | Cara Mendaftar | Method / Listener |
| :--- | :--- | :--- | :--- |
| `ActionEvent` | `saveButton`, `nameField` | FXML (`onAction`) | `handleSave()` |
| `KeyEvent` | `nameField` | FXML (`onKeyPressed`) | `handleNameKey(KeyEvent)` (`Esc` reset form, `Ctrl + F` buka `filterCombo`) |
| `ActionEvent` | `resetButton` | FXML (`onAction`) | `handleReset()` |
| `ActionEvent` | `deleteButton` | FXML (`onAction`) | `handleDelete()` |
| `ActionEvent` | `filterCombo` | FXML (`onAction`) | `handleFilter()` |
| `ChangeListener` | `nameField.textProperty()` | Java (`addListener`) | Listener counter `n/20`, disable `saveButton`, `clearMessage()` |
| `MouseEvent` | Card (`Label`) | Java (`setOnMouseEntered`) | Hover masuk (menjaga warna kartu terpilih) |
| `MouseEvent` | Card (`Label`) | Java (`setOnMouseExited`) | Hover keluar (menjaga warna kartu terpilih) |
| `MouseEvent` | Card (`Label`) | Java (`setOnMouseClicked`) | Pilih/batal pilih & klik ganda (`clickCount == 2`) |
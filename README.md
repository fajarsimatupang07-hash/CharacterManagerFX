# CharacterManagerFX

Aplikasi manajemen karakter berbasis JavaFX dengan pemisahan arsitektur **MVC (Model-View-Controller)**.

## Verifikasi Package Model

- Package `model` (`Character.java`, `CharacterManager.java`, `CharacterType.java`) tetap mempertahankan aturan bisnis dan data inti tanpa menyisipkan logika tampilan JavaFX ke dalam model.
- Perhitungan rata-rata level (`getAverageLevel()`) ditempatkan di `CharacterManager` (Model) dengan nilai `0.0` saat daftar kosong, sedangkan `CharacterController` hanya memanggil method tersebut untuk ditampilkan pada bar status.

## Pengujian & Verifikasi MVC

| Skenario Uji | Ekspektasi / Pesan | Lapisan Penangkap | Hasil nyata |
| :--- | :--- | :--- | :--- |
| Nama `"Gandalf"`, level diketik `"0"` | `"Level harus 1-99"` | Model (`IllegalArgumentException`) | *(isi hasil percobaanmu)* |
| Nama `"Gandalf"`, role `MAGE`, level `10` | `"Tersimpan: Gandalf"`, kartu muncul, penghitung jadi `4 karakter`, rata-rata level terbarui | Lolos semua lapisan (View/Controller -> Model -> View) | *(isi hasil percobaanmu)* |
| Nama dikosongkan (`""`), level `1` | `"Nama wajib diisi"` | View / Controller (`validateName`) | *(isi hasil percobaanmu)* |
| Nama `"Gandalf2"`, role `MAGE`, level `65` | `"Role MAGE maksimal level 60"` | Model (`IllegalArgumentException`) | *(isi hasil percobaanmu)* |

## Mini-Challenge

1. **Tombol Reset**: Menambahkan tombol `Reset` pada `CharacterView.fxml` (`onAction="#handleReset"`) dan handler `handleReset()` di `CharacterController` untuk mengosongkan input form serta pesan tanpa menyimpan data.
2. **Rata-rata Level di Bar Status**: `CharacterManager.getAverageLevel()` menghitung rata-rata level di lapisan Model (`0.0` jika kosong), lalu `CharacterController` menampilkannya pada `statusLabel`.
3. **Fitur Tambahan — Pesan Daftar Kosong**: Menampilkan label `"Belum ada karakter tersimpan"` di `cardsBox` saat daftar karakter kosong. Penanganan ini diletakkan di `CharacterController.refreshList()` (View/Controller) karena mengatur tampilan/presentasi UI saat list kosong, sementara `CharacterManager` tetap fokus menyediakan data karakter.
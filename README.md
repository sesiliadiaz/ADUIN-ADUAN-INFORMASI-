# ADUIN

## Setup database lokal

Konfigurasi lokal bawaan memakai MySQL Laragon di `127.0.0.1`, database
`aduin_db`, user `root`, dan password kosong. Sesuaikan `config/database.php`
jika konfigurasi MySQL berbeda.

Untuk instalasi baru:

1. Buat database `aduin_db`.
2. Impor `database/schema.sql` ke database tersebut.
3. Setelah skema dasar berhasil dibuat, jalankan
   `database/migrations/20261229_add_regions.sql` satu kali.
4. Jalankan aplikasi dan daftarkan akun pertama lewat halaman registrasi.
   Registrasi publik membuat akun `Citizen`. Untuk menjadikannya admin awal,
   ubah role akun tersebut di HeidiSQL/phpMyAdmin:

   ```sql
   UPDATE users
   SET role = 'Admin'
   WHERE email = 'email-yang-didaftarkan';
   ```

5. Login sebagai admin, lalu buat kategori dan instansi sebelum mengirim
   pengaduan.

Database baru tidak menyertakan akun, kategori, atau instansi contoh.
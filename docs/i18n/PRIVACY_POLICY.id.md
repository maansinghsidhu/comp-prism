# Kebijakan Privasi — CompPrism

**Pengembang:** Northfield Software LTD (Maani Singh)  
**Kontak:** support@northfieldsoftware.co.uk  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**ID Paket:** `com.northfield.compprism`

## 1. Arsitektur Offline-First & Data Lokal
CompPrism menyimpan penawaran pekerjaan, jadwal RSU, asumsi pajak, dan preferensi Anda **secara lokal di perangkat Anda** menggunakan Android Room dan DataStore. Anda dapat menggunakan semua fitur perbandingan inti, pemodelan sensitivitas, ekspor PNG/CSV/Markdown, dan penguraian penawaran offline tanpa membuat akun atau menyambungkan ke internet.

## 2. Masuk Google Opsional & Cadangan Cloud (Pro)
Jika Anda memilih untuk masuk dengan Google Credential Manager di **Pengaturan**, CompPrism melakukan otentikasi terhadap penyewa terisolasi (`comp-prism-0e1u6`) di Firebase Authentication dan menyimpan cadangan penawaran yang disinkronkan di catatan Cloud Firestore berlingkup pemilik Anda (`/users/{uid}/...`). Kami tidak menjual, menyewakan, atau membagikan data kompensasi Anda kepada pihak ketiga atau pengiklan.

## 3. Ekstraksi Penawaran Gemini 2.5 Flash (Pro)
Saat Anda secara eksplisit memanggil ekstraksi AI pada teks yang ditempel, PDF, atau gambar penawaran sebagai pengguna Pro, konten dokumen tersebut dikirimkan dengan aman ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak syarat kompensasi terstruktur. Kami tidak menggunakan surat penawaran Anda untuk penargetan iklan.

## 4. Penagihan Google Play
Langganan dan pembelian seumur hidup diproses secara eksklusif oleh Google Play Billing. CompPrism tidak pernah mengumpulkan atau menyimpan detail kartu pembayaran Anda.

## 5. Penghapusan Data
Anda dapat menghapus penawaran apa pun di dalam aplikasi kapan saja atau keluar dan menghapus penyimpanan aplikasi untuk menghapus semua data lokal. Untuk meminta penghapusan catatan cadangan cloud opsional, kirim email ke `support@northfieldsoftware.co.uk`.

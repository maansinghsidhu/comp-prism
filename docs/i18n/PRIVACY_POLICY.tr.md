# Gizlilik Politikası — CompPrism

**Geliştirici:** Northfield Software LTD (Maani Singh)  
**İletişim:** support@northfieldsoftware.co.uk  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Paket ID:** `com.northfield.compprism`

## 1. Çevrimdışı Öncelikli Mimari & Yerel Veriler
CompPrism; iş tekliflerinizi, RSU programlarınızı, vergi varsayımlarınızı ve tercihlerinizi Android Room ve DataStore kullanarak **doğrudan cihazınızda yerel olarak** saklar. Tüm temel karşılaştırma, duyarlılık modellemesi, PNG/CSV/Markdown dışa aktarma ve çevrimdışı teklif analizi özelliklerini bir hesap oluşturmadan veya internete bağlanmadan kullanabilirsiniz.

## 2. İsteğe Bağlı Google Girişi & Bulut Yedekleme (Pro)
**Ayarlar** bölümünde Google Credential Manager ile giriş yapmayı seçerseniz, CompPrism Firebase Authentication içindeki izole bir kirpide (`comp-prism-0e1u6`) kimlik doğrular ve senkronize edilmiş teklif yedeklerinizi size özel Cloud Firestore kayıtlarınızda (`/users/{uid}/...`) saklar. Tazminat verilerinizi asla üçüncü taraflara veya reklamverenlere satmaz, kiralamaz veya paylaşmayız.

## 3. Gemini 2.5 Flash Teklif Ayıklama (Pro)
Pro kullanıcı olarak yapıştırılan metinler, PDF'ler veya teklif görselleri üzerinde yapay zeka destekli ayıklama işlemini açıkça başlattığınızda, belge içeriği yapılandırılmış tazminat koşullarını çıkarmak amacıyla güvenli bir şekilde Firebase AI Logic'e (`gemini-2.5-flash`) iletilir. Teklif mektuplarınızı reklam hedeflemesi için asla kullanmayız.

## 4. Google Play Faturalandırma
Abonelikler ve ömür boyu satın alımlar yalnızca Google Play Faturalandırma üzerinden gerçekleştirilir. CompPrism ödeme kartı detaylarınızı asla toplamaz veya saklamaz.

## 5. Veri Silme
Uygulama içindeki herhangi bir teklifi istatistiklerinizden dilediğiniz zaman silebilir veya tüm yerel verileri kaldırmak için oturumu kapatıp uygulama depolama alanını temizleyebilirsiniz. İsteğe bağlı bulut yedekleme kayıtlarının silinmesini talep etmek için `support@northfieldsoftware.co.uk` adresine e-posta gönderebilirsiniz.

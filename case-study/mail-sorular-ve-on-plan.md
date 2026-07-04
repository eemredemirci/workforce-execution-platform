# Workforce Execution Platform — Netleştirme soruları ve ön plan

Merhaba, ben Emre Demirci.

Verdiğiniz senaryo hakkında geliştirmeye başlamadan önce netleştirmem gereken soruları ve anlayışıma göre hazırladığım ön planı aşağıda iletiyorum. Her soru için uygun şıkkı işaretleyerek veya kısa not ekleyerek dönüş yapabilir misiniz?

---

## Sorular

### 1. ZZZ / Detay alanı

Günlük plan ve gerçekleşen kayıtlarındaki ZZZ alanı için hangisi geçerlidir?

- **A)** Detay kodu seçildikten sonra, ilgili detay metninin veya belgenin ekranda gösterilmesi
- **B)** Detay koduna ek olarak serbest metin veya dosya eklenebilmesi
- **C)** Diğer (kısaca belirtiniz)

---

### 2. Comment alanı

İş başlamadı veya bitmedi durumunda girilen comment için hangisi geçerlidir?

- **A)** Tek satırlık kısa metin
- **B)** Çok satırlı açıklama metni
- **C)** Hazır seçeneklerden biri
- **D)** Kayıt altında mesajlaşma veya not geçmişi
- **E)** Diğer (kısaca belirtiniz)

---

### 3. Personel ataması

Usta Başı’nın personel ataması nasıl yapılmalıdır?

- **A)** Sistemde tanımlı personel listesinden seçim
- **B)** Yalnızca işçi tipi ve kişi sayısı
- **C)** Serbest isim veya metin girişi
- **D)** Case study kapsamında personel detayı yok; yalnızca işçi tipi yeterli
- **E)** Diğer (kısaca belirtiniz)

---

### 4. Aylık üretim planı ile Daily Plan ilişkisi

Aylık üretim planı ile Daily Plan ilişkisi hangisidir?

- **A)** Aylık plan bu platformda; Daily Plan oradan seçilerek oluşur
- **B)** Aylık plan harici sistem veya Excel; burada referans veya import
- **C)** Case study’de aylık plan kapsam dışı; Daily Plan doğrudan WBS/ToW seçimiyle oluşur
- **D)** Diğer (kısaca belirtiniz)

---

### 5. Daily Plan – Fact – Report ilişkisi

- **A)** Her plan satırına tek bir gün sonu Fact kaydı; onay Fact üzerinde
- **B)** Plan ve Fact aynı kayıt üzerinde
- **C)** Bir plan satırına birden fazla Fact mümkün
- **D)** Daily Report sistem tarafından otomatik üretilir
- **E)** Diğer (kısaca belirtiniz)

---

### 6. Fact Quantity özel değerler

Fact Quantity alanında -1 veya 0 gibi değerler ne anlama gelir?

- **A)** İş yapılmadı veya uygulanamaz
- **B)** Geçici değer; sonra güncellenecek
- **C)** Örnek veri; üretimde kullanılmaz
- **D)** Diğer (kısaca belirtiniz)

---

### 7. Excel Sütun1–Sütun24 alanları

WBS_V3.xlsx içindeki Sütun1–Sütun24 (ve Sütun19–21) alanları için hangisi geçerlidir?

- **A)** İş alanıdır; veri modeline dahil edilmeli
- **B)** Excel artığıdır; modele dahil edilmeyecek
- **C)** Diğer (kısaca belirtiniz)

---

## Ön Plan

Sorularınıza vereceğiniz yanıtlarla birlikte aşağıdaki anlayışımız için **ön onayınızı** rica ederiz. Eksik veya farklı gördüğünüz noktayı yazmanız yeterlidir.

---

### Modüller

1. Giriş ve rol bazlı yetkilendirme  
2. Tanım verileri (lokasyon, iş paketi, iş kalemleri, işçi tipleri, detay kodları)  
3. Günlük planlama (taslak, yayın, atama)  
4. Saha yürütme (ekip ve personel atama)  
5. Gün sonu gerçekleşen girişi  
6. Onay akışı  
7. Raporlama ve verimlilik  
8. Bildirimler  
9. Offline çalışma (mobil, tasarım açıklaması)

---

### İşleyiş

1. Teknik Ofis günlük planı oluşturur, yayınlar, Usta Başı’na atar.  
2. Usta Başı atanan işi görür, ekip kurar, personel atar, sahada yürütür.  
3. Gün sonu gerçekleşen değerleri, gerekirse yorum ve detay bilgisini girer, onaya gönderir.  
4. Saha Şefi onaylar → Proje Müdürü son onaylar. *(Usta Başı’nın gönderen, ilk onayın Saha Şefi’nde başladığı varsayımımız — farklıysa belirtiniz.)*  
5. Onaylanan kayıtlar raporlanır; plan / gerçekleşen karşılaştırması ve KPI çıktısı üretilir.

---

### Ekranlar ve işlemler

**Teknik Ofis (masaüstü)**  
Plan listesi · Plan oluştur / düzenle / sil (taslak) · Yayınla · Tanım verilerinden seçim yaparak plan satırı girme

**Usta Başı (mobil)**  
Atanan işler · İş detayı · Ekip ve personel atama · Gün sonu gerçekleşen formu · Onaya gönder

**Saha Şefi (web)**  
Onay bekleyenler listesi · Plan / gerçekleşen karşılaştırma · Onayla / reddet · Bölge özeti

**Proje Müdürü (web)**  
Son onay kuyruğu · Onayla / reddet · Proje raporu özeti

---

### Case study teslimi

Mimari doküman, veri modeli, API tasarımı, çalışan demo, GitHub/zip ve kısa sunum.

---

**Bu planı onaylıyor musunuz?** Onayınız halinde bu kapsamda geliştirmeye geçeceğiz.

Teşekkürler,  
Emre Demirci

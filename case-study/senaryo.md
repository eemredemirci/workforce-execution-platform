# Senaryo — Workforce Execution Platform

> ICN_ Case_Study.docs word belgesinin içeriğini buraya yapıştırıldı.  
> Bölümler: Senaryo, Roller, İş akışları, Beklenen çıktı, Paylaşılan belgeler, Notlar, Teknoloji kararları tablosu şablonu.

# Workforce Execution Platform

**Senaryo**  
Şirketimiz günlük saha operasyonlarını dijitalleştirmek istemektedir. Mevcut süreçler Excel, manuel onaylar ve kağıt formlar üzerinden yürütülmektedir. Amaç; günlük iş planlama, ekip oluşturma, gerçekleşen işlerin raporlanması ve onay süreçlerinin tek bir platform üzerinden yönetilmesidir.  

**Roller**

·         Teknik Ofis Mühendisi

·         Head of Master

·         Site Chief

·         Project Manager

## İş Akışı

**T-1:** Teknik Ofis (submitted by) aylık üretim planından yararlanarak Daily Plan oluşturur (Desktop) ve her project ile ilgili ToW -> SToW -> ve SSToW seçerek planlanan işe göre uygun Quantity, Man Day girer ilgili Head of Master'lara atanır.

**T0:** Head of Master’lar kendilerine atanan işleri görüntüler (mobile app, notification vs), crew oluşturur (worker type), personeli işe atar ve işi alır ve yürütür.

**Gün Sonu:** Gerçekleşen Quantity, Man-Day ve Overtime bilgileri girilir ve kayıt onaya gönderilir. Eğer iş hiç başlamamışsa ya da bitmemişse “comment” girer. ZZZ detay bilgisi girer

**Onay:** Head of Master → Site Chief → Project Manager.

**Authentication:** Her Lokasyona (KKK) bir “Head of Master” atanır, her bölge’nin (crew region) bir tech office (submitted by) vardır, her bölgenin bir “site chief” vardır, tüm projenin bir “PM”i vardır.

**Raporlama:** Onaylanan kayıtlar otomatik olarak Daily Report'ta konsolide edilir ve Power BI üzerinden Plan/Gerçekleşen, Verimlilik, Man-Day ve Overtime KPI'ları raporlanır.

## Beklenen Çalışma

·         Çözüm Mimarisi

·         Katmanlı Mimari

·         Veri Modeli (ER Diagram)

·         REST API Tasarımı

·         UI Yaklaşımı (Desktop/Mobile)

·         Offline Senaryosu

·         Güvenlik Yaklaşımı

·         Teknoloji Seçimi ve Gerekçeleri

## Paylaşılan Dokümanlar

ICN_Case_Study.docx

WBS_V3.xlsx

## Not

Hazırlayacağınız çözümün, minimum uygulanabilir ürün (MVP) yaklaşımını desteklemesi, aynı zamanda gelecekte ölçeklenebilir ve genişletilebilir bir platform mimarisi sunması beklenmektedir. Varsayımlarınızı açıkça belirtmeniz ve çözümünüzü teknik gerekçelerle desteklemeniz önemlidir.

Çözümünüzde kullanmayı önerdiğiniz teknoloji yığınını (Frontend, Backend, Database, Workflow, Authentication, Deployment vb.) ve bu seçimlerin gerekçelerini açıklayınız. Gerekli gördüğünüz durumlarda alternatif teknolojileri de değerlendiriniz.


|                |            |                |             |
| -------------- | ---------- | -------------- | ----------- |
| **Katman**     | **Tercih** | **Alternatif** | **Gerekçe** |
| Frontend       |            |                |             |
| Backend        |            |                |             |
| Database       |            |                |             |
| Cache          |            |                |             |
| Workflow       |            |                |             |
| Authentication |            |                |             |
| Deployment     |            |                |             |




## Mail'deki Sorular ve Cevaplar



### 1. ZZZ / Detay alanı

Günlük plan ve gerçekleşen kayıtlarındaki ZZZ alanı için hangisi geçerlidir?

- **C)** Diğer (kısaca belirtiniz) Wot, SToW ve SStoW birbiri ile ilişkili, SSToW ile ZZZ Detay map,li İlk WoT Seçilmeli sonra ilişkili STowW lar gelmeli, StoW seçildikten sonra yinme ilişkili SSToW lar gelmeli, SSToW da seçildikten sonra inactive olarak ZZZ Detay kodu gözükebilir

---



### 2. Comment alanı

İş başlamadı veya bitmedi durumunda girilen comment için hangisi geçerlidir?

- **E)** Diğer (kısaca belirtiniz) Obstacle 1 Obstacle 2 Obstacle 3 Obastacle 4 Obstacle 5 olarak çoktan seçmeli olabilir

---



### 3. Personel ataması

Usta Başı’nın personel ataması nasıl yapılmalıdır?

- **D)** Case study kapsamında personel detayı yok; yalnızca işçi tipi yeterli, worker type için havuz oluşturulabilir örn (3 operator, 5 slinger vs) buradan seçilebilir, birkere atanan worker diğer ekip başı tarafında atanamaz (allocated gösterilebilir)

 

---



### 4. Aylık üretim planı ile Daily Plan ilişkisi

Aylık üretim planı ile Daily Plan ilişkisi hangisidir?

- **B)** Aylık plan harici sistem veya Excel; burada referans veya import; dış kaynaktan upload edilerek ayrı bir master ekran olabilir, aylık planda detay olmaz (WoT, SToW, SSToW vb) sadece ilgili proje ve ayın günlük hedefleri olur

---



### 5. Daily Plan – Fact – Report ilişkisi

- **D)** Daily Report sistem tarafından otomatik üretilir; Plan t-1 de aylık plana göre oluşturulur, atanan plandan t0 da fact oluşur, factler ve planlar t1’de Daily report ta konsolide olur

***t timeline**

---



### 6. Fact Quantity özel değerler

Fact Quantity alanında -1 veya 0 gibi değerler ne anlama gelir?

- **C)** Örnek veri; üretimde kullanılmaz

---



### 7. Excel Sütun1–Sütun24 alanları

WBS_V3.xlsx içindeki Sütun1–Sütun24 (ve Sütun19–21) alanları için hangisi geçerlidir?

- **B)** Excel artığıdır; modele dahil edilmeyecek

---



### 8. Fazla Mesayi (T0 notu):

***t0 da progress sonrası ilgili günde FM (fazla mesai) oluşacaksa bu aşamada atanan worker type lara fm girer PM onaylar, facvt ve Daily report ta owertime man hour kolonunda konsolide olur***

## Ön Plan (biz yapacaklarımızı onaya sunmak için yazdık)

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


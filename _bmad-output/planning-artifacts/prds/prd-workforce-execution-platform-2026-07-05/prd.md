---
title: Workforce Execution Platform
status: complete
created: 2026-07-05
updated: 2026-07-05
audience: case-study reviewers, downstream architecture/UX
sources:
  - case-study/senaryo.md
  - case-study/veri-modeli/*.csv
  - mail cevapları (senaryo.md içinde)
related:
  - ../../../../case-study/senaryo.md
  - ../../../../case-study/veri-modeli/veri-sozlugu.md
  - ../../mimari-neden-belgesi.md
  - ../../architecture/architecture-Workforce Execution Platform-2026-07-05/ARCHITECTURE-SPINE.md
  - ../../er-diagram-workforce-execution-platform.md
  - ../../openapi/workforce-api.yaml
  - ../../ux/ux-design-workforce-execution-platform.md
  - addendum.md
---

# PRD: Workforce Execution Platform

## 0. Document Purpose

Bu PRD, ICN case study kapsamında geliştirilecek **Workforce Execution Platform** için ürün gereksinimlerini tanımlar. Okuyucu: case study değerlendiricileri, mimari ve UX aşamasındaki geliştiriciler. Terimler **Sözlük** bölümüne sabitlenmiştir; ekran etiketleri Türkçedir.

**Yapı:**
- **§4 Features** — senaryo, mail cevapları ve CSV tablo yapısından türeyen gereksinimler; kaynak dışı çıkarımlar satır içi `[ASSUMPTION]` ile işaretli.
- **§10 Case Study Ekleri** — belgede olmayan, konuşularak netleşen geliştirmeler (zaman kalırsa genişletilir).
- Teknik mimari kararlar ve yığın: [`mimari-neden-belgesi.md`](../../mimari-neden-belgesi.md). Ölçek notları: `addendum.md`.
- UX ekran ve akışlar: [`ux-design-workforce-execution-platform.md`](../../ux/ux-design-workforce-execution-platform.md).

## 1. Vision

Şantiye günlük operasyonları (planlama, ekip atama, gerçekleşen girişi, onay, raporlama) Excel ve kağıt formlardan tek platforma taşınır. Teknik Ofis günlük planı hazırlar; Usta Başı sahada işi yürütür ve gün sonu gerçekleşeni girer; Saha Şefi ve Proje Müdürü onaylar; onaylı kayıtlar otomatik günlük raporda konsolide edilir.

Platform MVP odaklıdır; case study tesliminde çalışan demo, mimari, ER, REST API ve rol bazlı arayüzler beklenir. Örnek CSV değerleri (-1 vb.) üretim verisi değildir; demo ve testler **anlamlı birimler ve pozitif örnek verilerle** yapılır.

## 2. Target User

### 2.1 Jobs To Be Done

- **Teknik Ofis:** Aylık hedefe uygun günlük plan oluşturmak, iş kırılımı ve miktar/adam-gün girmek, ustabaşına atamak.
- **Usta Başı:** Atanan işleri görmek, işçi tipi havuzundan ekip kurmak, ilerleme ve gün sonu gerçekleşeni girmek, engel durumunda engel seçmek, onaya göndermek.
- **Saha Şefi:** Bölge bazında gerçekleşen kayıtları inceleyip onaylamak veya reddetmek.
- **Proje Müdürü:** Son onay; fazla mesai taleplerini onaylamak; KPI raporlarını tüketmek.

### 2.2 Non-Users (v1)

- İsimli işçi / HR personel kaydı (yalnızca işçi tipi ve adet).
- Power BI lisanslı canlı entegrasyon (yerine REST API / JSON export).

### 2.3 Key User Journeys

**UJ-1. Ayşe (Teknik Ofis) yarınki günlük planı yayınlar**
- Giriş: masaüstü, bölge yetkisi.
- Aylık plandan proje ve günlük hedefi referans alır; yeni plan satırları ekler (İş Türü → Alt İş Türü → Alt Alt İş Türü cascade; Detay Kodu pasif görünür).
- Her satıra planlanan miktar, birim, planlanan adam-gün ve Usta Başı atar; yayınlar.
- Usta Başı bildirim alır.

**UJ-2. Mehmet (Usta Başı) sahada işi yürütür**
- Mobil: atanan satırları listeler.
- Satırda işçi tipi + adet seçer (havuzdan; allocated düşer).
- İş uzarsa (T0, progress sonrası) atanan işçi tipleri için fazla mesai saati girer → PM onayına düşer (mail 8).
- Gün sonu: gerçekleşen miktar ve gerçekleşen adam-gün girer; onaylı FM saatleri pakete dahildir; iş bitmediyse Engel seçer; onaya gönderir (senaryo gün sonu).

**UJ-3. Selin (Saha Şefi) gün sonu onaylar**
- Bekleyen gerçekleşen listesini görür; satır detayında plan vs gerçekleşen, Kaydı Oluşturan (Teknik Ofis), Gönderen (Usta Başı); onaylar veya reddeder — onayında adı ve zaman kayda işlenir.

**UJ-4. Can (PM) son onay ve rapor**
- Saha Şefi onaylı kayıtları son onaylar; bekleyen FM taleplerini onaylar.
- Günlük rapor API’sinden Plan/Gerçekleşen, Verimlilik, Adam-Gün ve Fazla Mesai KPI’larını görür.

## 3. Glossary

| Terim | Tanım |
|--------|--------|
| **Günlük Plan Satırı** | Bir iş gününde tek bir iş kalemi: proje + iş kırılımı (İş/Alt/Alt Alt İş Türü) + İş Kalemi Kodu. Plan ve gerçekleşen bu satıra bağlanır. |
| **İş Türü (ToW)** | `Type of Work` — üst iş sınıfı (ör. TOW-02). |
| **Alt İş Türü (SToW)** | `Sub Type of Work`. |
| **Alt Alt İş Türü (SSToW)** | `Sub Sub Type of Work`. |
| **İş Kalemi Kodu** | `Type of Code` — satırın teknik anahtarı. |
| **Detay Kodu (ZZZ)** | SSToW ile eşleşen kod. **T-1:** SSToW seçiminden sonra master eşlemesinden varsayılan gösterilir (salt okunur). **Gün sonu:** Usta Başı SSToW'ye bağlı enum listeden seçer (0/N/A geçerli; senaryo + mail 1 + tablolar). |
| **Planlanan Miktar** | Fiziksel iş miktarı + birim (m², t, m³…). |
| **Planlanan Adam-Gün** | İş için planlanan iş gücü (manday). |
| **Gerçekleşen Miktar / Adam-Gün** | Gün sonu girilen fact değerleri. |
| **İşçi Tipi** | Operator, Slinger vb.; isimli personel yok. |
| **Havuz** | Bölge/gün bazında işçi tipi başına toplam ve allocated adet. |
| **Fazla Mesai (FM)** | İşçi tipi bazında girilen ek çalışma süresi; birim: **saat** (overtime man hour). |
| **Günlük Rapor** | Onaylı plan + gerçekleşen konsolidasyonu; KPI alanları hesaplanır. |
| **KPI** | Key Performance Indicator — raporlarda ölçülen gösterge; bu PRD’de dört aile: Plan/Gerçekleşen, Verimlilik, Adam-Gün, Fazla Mesai. |
| **T-1 / T0 / T1** | Plan oluşturma / saha yürütme+fact / rapor konsolidasyon günleri. |
| **Kaydı Oluşturan (Submitted By)** | Günlük planı sisteme kaydeden **Teknik Ofis** kullanıcısı (senaryo: submitted by; CSV kolonu `Submitted By`). Onaylayan rol değildir. |
| **Rapor Tarihi (Report Date)** | Günlük raporun ilişkili olduğu iş günü (CSV’de örnekte boş; uygulama doldurur). |
| **Onay İzi** | Kayıt yaşam döngüsünde kim hangi işlemi yaptı: gönderen Usta Başı, onaylayan Saha Şefi, onaylayan PM (ve FM onayında PM); kullanıcı kimliği + zaman damgası. |
| **Engel (Obstacle)** | Gün sonu: iş hiç başlamamış veya bitmemişse **zorunlu** çoktan seçmeli alan. `senaryo.md` “comment” ifadesi = mail 2 Obstacle 1–5 enum; serbest metin değil. Onay **red gerekçesi** ile karıştırılmaz. |

### 3.1 Veri Sözlüğü — Türkçe UI Etiketleri

| İngilizce (kaynak) | Türkçe UI |
|--------------------|-----------|
| Type of Work | İş Türü |
| Sub Type of Work | Alt İş Türü |
| Sub Sub Type of Work | Alt Alt İş Türü |
| Type of Code | İş Kalemi Kodu |
| Planned Quantity | Planlanan Miktar |
| Planned Manday | Planlanan Adam-Gün |
| Fact Quantity | Gerçekleşen Miktar |
| Fact Manday | Gerçekleşen Adam-Gün |
| Unit | Birim |
| Crew | İşçi Tipi (Atama) |
| Head of Masters | Usta Başı |
| Site Chief | Saha Şefi |
| Project Manager | Proje Müdürü |
| Crew Region | Ekip Bölgesi |
| KKK | Lokasyon |
| Project | Proje |
| Efficiency | Verimlilik |
| Overtime Man Hour | Fazla Mesai (Saat) |
| Obstacle | Engel |
| Submitted By | Kaydı Oluşturan |
| Report Date | Rapor Tarihi |

### 3.2 CSV Satır Alanları (Plan / Fact / Report)

Kaynak tablolarda her iş satırında (Sütun1–24 hariç) şu alanlar bulunur ve modele alınır:

| Alan | Türkçe UI | Anlam |
|------|-----------|--------|
| KKK | Lokasyon | Lokasyon kodu (`Lokasyon.csv`) |
| Project | Proje | WBS proje kodu |
| Type of Work … Type of Code | İş kırılımı + İş Kalemi Kodu | Plan/fact/report ortak anahtar |
| Unit | Birim | Master `Sub_Type` birimi |
| Planned / Fact Quantity & Manday | Planlanan / Gerçekleşen | Tabloya göre |
| Submitted By | Kaydı Oluşturan | Planı kaydeden Teknik Ofis |
| Crew | İşçi Tipi | Fact/report’ta dolu; planda boş |
| Head of Masters | Usta Başı | Atanan ustabaşı |
| Crew Region | Ekip Bölgesi | Bölge kodu |
| Site Chief | Saha Şefi | Bölge saha şefi referansı |
| Project Manager | Proje Müdürü | Proje PM referansı |
| ZZZ | Detay Kodu | SSToW eşlemesi |
| Effiency | Verimlilik | Report’ta hesaplanan KPI alanı |

İş tanımı açıklamaları (ör. seramik zemin kaplama) master `Sub_Type`’ta **görünen ad** olarak gösterilir; kodlar değişmez.

## 4. Features

### 4.1 Kimlik ve Yetkilendirme

**Description:** Rol bazlı giriş. Lokasyon–Usta Başı, bölge–Teknik Ofis/Saha Şefi, proje–PM eşlemesi. Realizes UJ-1–4.

#### FR-1: Rol bazlı oturum

Kullanıcı rolüne göre senaryodaki dört role (Teknik Ofis, Usta Başı, Saha Şefi, PM) yalnızca yetkili ekranlara erişir.

**Consequences:**
- Yetkisiz API/ekran 403 döner.
- Oturum süresi yapılandırılabilir.
- Senaryo eşlemesi: her Lokasyon (KKK) → bir Usta Başı; her Ekip Bölgesi (Crew Region) → bir Teknik Ofis ve bir Saha Şefi; proje → bir PM.
- `[ASSUMPTION: Admin — case study demo/seed kolaylığı; kullanıcı seed, engel CRUD, master import. Senaryo otoritesinde beşinci rol değildir; bkz. spine AD-16.]`

---

### 4.2 Tanım Verileri ve İçe Aktarma

**Description:** Lokasyon, iş kırılımı master (Sub_Type), işçi tipleri, detay kodları, engel listesi. Excel/CSV upload ile yüklenir; manuel seed zorunlu değil. Realizes UJ-1.

#### FR-2: Master veri içe aktarma

Teknik Ofis Excel/CSV yükleyerek iş kırılımı, birim, iş kalemi kodu, detay kodu eşlemesi ve iş tanımı görünen adlarını içe aktarır. `[ASSUMPTION: Admin rolü demo ortamında aynı import yetkisine sahip olabilir.]`

**Consequences:**
- Hatalı satırlar raporlanır; geçerli satırlar kaydedilir.
- Sütun1–Sütun24 gibi Excel artığı kolonlar modele alınmaz.
- Lokasyon, işçi tipi ve iş kırılımı MVP’de **admin form CRUD ile değil**, içe aktarma ile güncellenir; UI’da W-11–W-13 salt okunur liste (UX §0.2).

#### FR-3: Engel seçimi (gün sonu — senaryo “comment”)

İş hiç başlamamışsa veya bitmemişse Usta Başı **engel** seçer. Kaynak: `senaryo.md` gün sonu satırı (“comment” girer) + mail cevabı 2 (Obstacle 1–5 **çoktan seçmeli**). Anlamlı Türkçe etiketler; **admin CRUD** (FR-22a, UX W-10).

**Consequences:**
- Gün sonu iş başlamadı/bitmedi durumunda engel seçimi **zorunludur**; onaya gönderilemez (validasyon hatası).
- Senaryodaki “comment” = mail 2 engel enum’u; **serbest metin comment alanı yok**.
- Engel listesi W-10 / `GET /api/master/obstacles` kaynağından gelir.

---

### 4.3 Aylık Plan

**Description:** Harici Excel upload; proje + ayın günlük hedefleri (adam-gün veya üretim hedefi); WoT detayı yok. Master ekrandan görüntülenir. Günlük plan oluştururken referans. Realizes UJ-1.

#### FR-4: Aylık plan yükleme, listeleme ve düzenleme

Kullanıcı aylık plan dosyası yükler; proje ve tarih bazında günlük hedefler listelenir; master ekrandan ekleme, düzenleme ve silme yapılabilir (mail 4: harici upload + master ekran).

**Consequences:**
- İçe aktarılan aylık planda iş kırılımı detayı bulunmaz (WoT/SToW/SSToW yok).
- Aylık plan görünümünde ilgili ayın **günlük hedefleri liste halinde** gösterilir; günlük hedef satırına tıklanınca o güne ait günlük plan ekranına gidilir (varsa).
- Günlük plan oluştururken ilgili günün aylık hedefi referans olarak gösterilir.

`[ASSUMPTION: Aylık plan Excel şeması: ProjeKodu, Tarih, GunlukHedefMiktar veya GunlukHedefAdamGun — case study demo dosyası ekip tarafından üretilir.]`

---

### 4.4 Günlük Planlama

**Description:** T-1 Teknik Ofis günlük plan satırları oluşturur: cascade İş Türü seçimi, planlanan miktar/adam-gün, Usta Başı ataması, Detay Kodu pasif. Bir gün = çok satırlı liste. Realizes UJ-1.

#### FR-5: Günlük plan satırı oluşturma

Teknik Ofis proje, lokasyon (KKK), iş kırılımı, planlanan miktar, birim (masterdan), planlanan adam-gün ve Usta Başı seçerek satır ekler.

**Consequences:**
- İş Türü → Alt → Alt Alt cascade; yalnızca geçerli kombinasyonlar seçilir.
- SSToW seçilince Detay Kodu master eşlemesinden varsayılan doldurulur; planda salt okunur (mail 1, T-1).
- Aynı projede farklı iş kırılımları ayrı satırlardır (CSV: örn. aynı proje, farklı STOW/SSToW).
- Kayıt oluşturulduğunda **Kaydı Oluşturan** alanı oturumdaki Teknik Ofis kullanıcısı ile doldurulur (`Submitted By`).
- Satırda **Usta Başı, Ekip Bölgesi, Saha Şefi, Proje Müdürü** referansları senaryo Authentication eşlemesine göre otomatik veya seçimle set edilir (CSV kolonları).

#### FR-6: Günlük plan yayınlama

Plan taslak → yayınlandığında ilgili Usta Başı bildirim alır.

**Consequences:**
- Yayınlanmamış plan Usta Başı’nda görünmez.
- Yayınlanan her plan satırı için gerçekleşen (fact) kaydı oluşturulur; başlangıçta boş (mail 5: T0’da atanan plandan fact oluşur). CSV’de Plan’da `Crew` boş, Fact’te dolu — işçi tipi ataması plan sonrasıdır.

---

### 4.5 Saha Yürütme ve İşçi Tipi Havuzu

**Description:** T0 Usta Başı atanan satırlarda işçi tipi + adet atar. Havuzda allocated güncellenir; başka ustabaşı aynı adedi seçemez. Birden fazla işçi tipi aynı satıra atanabilir. Realizes UJ-2.

#### FR-7: İşçi tipi ataması

Usta Başı plan satırına bir veya birden fazla işçi tipi ve adet ekler; havuzdan düşülür (allocated). `[ASSUMPTION: Örnek CSV’de satır başına tek Crew değeri var; mail havuz örneği ve case study kararıyla çoklu tip+adet aynı satırda.]`

**Consequences:**
- Adet müsaitlikten fazla olamaz.
- İşçi tipi ile iş kırılımı arasında sabit eşleme yoktur (CSV’de aynı SSToW farklı projelerde farklı Crew).

#### FR-8: Havuz görünürlüğü

Usta Başı havuzda toplam, allocated ve müsait adedi görür.

**Consequences:**
- Müsait = toplam − allocated.
- Havuzda müsait adet **0** olan işçi tipi seçimde **devre dışı (disabled)** gösterilir.

**Allocated serbest bırakma (işçi adedi havuza dönüş):** `senaryo.md` mail 3 allocated kuralını tanımlar; serbest bırakma zamanı onay sonuçlarına bağlıdır — allocated düşülür: **(1)** Saha Şefi reddettiğinde, **(2)** Proje Müdürü reddettiğinde, **(3)** iş günü sonunda Proje Müdürü **son onay** verdiğinde. Saha Şefi onayı tek başına release tetiklemez.

#### FR-8b: Usta Başı geçmiş ve filtre

Usta Başı atanan işler listesinde **Bugün**, **Bu Hafta**, **Bu Ay** filtreleri ile geçmiş kayıtları (onaylanan ve reddedilen dahil) görüntüler.

**Consequences:**
- Liste varsayılan: bugünün atanan/yürütülen işleri.
- Filtre değişince API sorgusu tarih aralığına göre güncellenir.

---

### 4.6 Fazla Mesai

**Description:** T0 progress sonrası atanan işçi tipleri için saat bazında FM girilir; PM onaylar; onaylı saatler fact ve günlük raporda Fazla Mesai (Saat) olarak toplanır. Realizes UJ-2, UJ-4.

#### FR-9: Fazla mesai talebi

Usta Başı plan satırındaki her işçi tipi için fazla mesai saati girebilir (ör. Operator 2 saat, Slinger 3 saat).

**Consequences:**
- Talep PM onay kuyruğuna düşer.
- Onaylanmadan rapora konsolide edilmez.

#### FR-10: PM fazla mesai onayı

PM talebi onaylar veya reddeder.

**Consequences:**
- Onaylı saatler satırın toplam `Fazla Mesai (Saat)` alanına yazılır (tiplerin toplamı).
- **FM Onayı** alanı: onaylayan PM kullanıcısı + zaman damgası.

---

### 4.7 Gün Sonu Gerçekleşen

**Description:** Usta Başı gerçekleşen miktar, gerçekleşen adam-gün girer; iş bitmediyse engel seçer; onaya gönderir. Fact -1/0 örnek veridir, üretimde kullanılmaz. Realizes UJ-2.

#### FR-11: Gerçekleşen girişi

Usta Başı plan satırı için gerçekleşen miktar, gerçekleşen adam-gün ve Detay Kodu (ZZZ) girer; negatif değer kabul edilmez.

**Consequences:**
- Plan satırı ile fact bire bir ilişkilidir (İş Kalemi Kodu); rapor satırı da 1:1 (mail 5, CSV yapısı).
- İş başlamadı/bitmedi ise engel **zorunlu** (`senaryo.md` gün sonu + mail 2); miktar 0 olabilir.
- Detay Kodu gün sonu SSToW'ye bağlı enum listeden seçilir; 0/N/A geçerlidir (senaryo gün sonu, spine AD-13).
- Gün sonu onay paketinde PM onaylı FM saatleri yer alır; FM girişi T0’dadır (mail 8), senaryo gün sonu overtime ifadesi bu paketin parçasıdır.

#### FR-12: Onaya gönderme

Usta Başı tamamlanan satırları onay akışına gönderir (kendisi onaylamaz).

**Consequences:**
- Durum: Beklemede → Saha Şefi incelemesinde.
- **Gönderen** alanı: oturumdaki Usta Başı kullanıcısı + gönderim zamanı (onay izi).

---

### 4.8 Onay Akışı

**Description:** Gerçekleşen kayıt: Usta Başı gönderir → Saha Şefi → PM (senaryo satır 29; ön plan satır 167: gönderen Usta Başı, onay SC→PM). FM onayı yalnızca PM (mail 8). Realizes UJ-3, UJ-4.

#### FR-13: Saha Şefi onayı

Saha Şefi bölgesindeki bekleyen gerçekleşen kayıtları onaylar veya reddeder.

**Consequences:**
- Onaylı kayıt PM kuyruğuna geçer.
- **Saha Şefi Onayı** alanı: onaylayan kullanıcı adı + zaman damgası; kayıt detayında ve raporda görünür.

#### FR-14: PM son onay

PM Saha Şefi onaylı kayıtları son onaylar.

**Consequences:**
- Son onay sonrası kayıt raporlamaya aday olur.
- **PM Onayı** alanı: onaylayan kullanıcı adı + zaman damgası; kayıt detayında ve raporda görünür.

#### FR-14b: Kayıt ve raporda kimlik alanları

Plan, fact ve günlük rapor satırlarında şu kimlik alanları **okunur** ve detay ekranında gösterilir:

- **Kaydı Oluşturan** (`Submitted By`) — planı kaydeden Teknik Ofis
- **Gönderen** — gerçekleşeni onaya gönderen Usta Başı
- **Saha Şefi Onayı** — onaylayan + zaman
- **PM Onayı** — onaylayan + zaman
- **Usta Başı, Ekip Bölgesi, Saha Şefi, Proje Müdürü** — CSV’deki atama referansları

**Consequences:**
- `Submitted By` onaylayan değildir; onaylayanlar ayrı iz alanlarındadır.
- Günlük rapor API yanıtında bu alanlar JSON property olarak döner.

---

### 4.9 Günlük Rapor ve KPI

**Description:** T1 onaylı plan + fact otomatik konsolide edilir. Dört KPI ailesi hesaplanır ve API/ekranda sunulur. Demo verisi anlamlı birimlerle girilir. Realizes UJ-4.

#### FR-15: Günlük rapor üretimi

Sistem onaylı satırlar için Günlük Rapor kaydı oluşturur: plan alanları + gerçekleşen alanları + hesaplanan KPI’lar.

**Consequences:**
- Rapor satırı plan satırı ile 1:1.
- `Report Date` iş gününü taşır.
- Rapor satırında CSV ile uyumlu kimlik alanları: Kaydı Oluşturan, Usta Başı, Ekip Bölgesi, Saha Şefi, PM, Gönderen, onay izleri (FR-14b).

#### FR-16: KPI — Plan / Gerçekleşen (sapma ve oran)

Her satır için:

| Gösterge | Formül | Birim |
|----------|--------|-------|
| Miktar sapması | Gerçekleşen Miktar − Planlanan Miktar | iş birimi |
| Miktar tamamlanma oranı | (Gerçekleşen Miktar ÷ Planlanan Miktar) × 100 | % |
| Adam-gün sapması | Gerçekleşen Adam-Gün − Planlanan Adam-Gün | adam-gün |
| Adam-gün tamamlanma oranı | (Gerçekleşen Adam-Gün ÷ Planlanan Adam-Gün) × 100 | % |

**Consequences:**
- Planlanan değer 0 ise oran gösterilmez (N/A); sapma gösterilir.
- Hem **fark** hem **oran** sunulur; KPI burada “karşılaştırma göstergesi”dir.

#### FR-17: KPI — Verimlilik (üretkenlik)

Verimlilik, planlanan ile gerçekleşen **birim başına adam-gün üretkenliğinin** karşılaştırmasıdır (inşaat/saha üretkenlik pratiği).

| Gösterge | Formül | Birim |
|----------|--------|-------|
| Plan üretkenliği | Planlanan Miktar ÷ Planlanan Adam-Gün | birim / adam-gün |
| Gerçekleşen üretkenliği | Gerçekleşen Miktar ÷ Gerçekleşen Adam-Gün | birim / adam-gün |
| Verimlilik oranı | (Gerçekleşen üretkenliği ÷ Plan üretkenliği) × 100 | % |

**Consequences:**
- Gerçekleşen Adam-Gün = 0 ise verimlilik N/A.
- Verimlilik > 100%: aynı iş gücüyle planlandığından fazla çıktı.
- Verimlilik < 100%: planlandığından az çıktı veya fazla adam-gün harcandı.
- Bu metrik sapma değildir; **Verimlilik** KPI ailesinin konusudur.

`[ASSUMPTION: Kaynak CSV'de Efficiency kolonu boş; formül case study için yukarıdaki üretkenlik oranı olarak tanımlandı.]`

#### FR-18: KPI — Adam-Gün özetleri

Gün / proje / bölge / ustabaşı düzeyinde toplamlar:

| Gösterge | Formül |
|----------|--------|
| Toplam planlanan adam-gün | Σ Planlanan Adam-Gün |
| Toplam gerçekleşen adam-gün | Σ Gerçekleşen Adam-Gün |
| Net adam-gün sapması | Toplam gerçekleşen − Toplam planlanan |

**Consequences:**
- Özet ekran ve API’de gruplanabilir.

#### FR-19: KPI — Fazla mesai

| Gösterge | Formül | Birim |
|----------|--------|-------|
| Satır fazla mesai | Σ (onaylı işçi tipi FM saatleri) | saat |
| Toplam fazla mesai | Σ satır fazla mesai | saat |
| Fazla mesai / adam-gün oranı | Toplam fazla mesai ÷ (Toplam gerçekleşen adam-gün × 8) × 100 | % |

**Consequences:**
- Yalnızca PM onaylı FM saatleri sayılır.
- 8 saat/adam-gün `[ASSUMPTION]` — standart iş günü; yapılandırılabilir.

#### FR-20: Rapor API

REST `GET /api/daily-reports` tarih, proje, bölge filtreleriyle Günlük Rapor ve KPI alanlarını JSON döner (Power BI yerine case study tüketicisi).

**Consequences:**
- Onaylanmamış kayıtlar raporda yok.

---

### 4.10 Bildirimler

#### FR-21: Olay bildirimleri

Plan ataması, onay bekleme, onay/red sonucu, FM onay talebi için bildirim (in-app; push tasarım düzeyinde).

**Consequences:**
- MVP’de in-app yeterli; push mimari notu addendum’da.
- Bildirime tıklanınca ilgili ekran açılır: Usta Başı → M-03 (iş detayı); Saha Şefi/PM → W-06/W-07 (onay) veya W-08 (FM); plan ataması → M-02/M-03.

---

### 4.11 Tanım Verileri Yönetimi (Engel)

#### FR-22a: Engel listesi yönetimi

Yetkili kullanıcı (engel CRUD ekranı; `[ASSUMPTION: Admin — demo seed rolü]`) engel seçeneklerini oluşturur, günceller, listeler. Mail minimum: çoktan seçmeli 5 seçenek; etiketler anlamlı Türkçe (literal “Obstacle 1” değil).

**Consequences:**
- Gün sonu engel seçimi bu listeden yapılır.

---

### 4.12 Güvenlik (senaryo beklenen çıktı)

#### FR-22b: Güvenlik yaklaşımı

Sistem rol bazlı erişim, oturum yönetimi ve API yetkilendirmesi sağlar (senaryo: Güvenlik Yaklaşımı teslim maddesi).

**Consequences:**
- Kullanıcı yalnızca kendi KKK / bölge / proje kapsamındaki kayıtları görür.
- Onay ve gönderim işlemleri kimlik doğrulanmış oturum gerektirir.
- Detaylı teknoloji seçimi: [`mimari-neden-belgesi.md`](../../mimari-neden-belgesi.md).

---

### 4.13 Mobil Offline (tasarım)

#### FR-22: Offline tasarım açıklaması

Mobil istemci bağlantı koptuğunda atanan iş listesi ve taslak gerçekleşen girişi yerel tutulur; bağlantı gelince senkronize edilir.

**Consequences:**
- Case study’de tam offline implementasyon `[NON-GOAL for MVP]` olabilir; akış ve çakışma stratejisi dokümante edilir.

## 5. Non-Goals (Explicit)

- İsimli işçi / puantaj entegrasyonu
- Power BI canlı bağlantı (API yeterli)
- CSV örnek değerlerinin (-1) üretim validasyonu olarak kullanılması
- Excel Sütun1–24 model alanları
- Saha Şefi’nin FM onayı (FM yalnızca PM)

## 6. MVP Scope

### 6.1 In Scope

- 4 senaryo rolü + auth (KKK / bölge / proje eşlemesi); `[ASSUMPTION: Admin — demo seed]`
- Master import (iş kırılımı, işçi tipi, lokasyon, detay, engel)
- Aylık plan upload + CRUD + günlük hedef listesi; günlük plan CRUD/yayın
- CSV satır alanları: Submitted By, rol referansları, onay izi (FR-14b)
- Usta Başı: atama, havuz (0=disabled), filtre bugün/hafta/ay, gerçekleşen, FM
- Onay: SC → PM; FM: PM
- Günlük rapor + dört KPI ailesi (formüller §4.9)
- REST rapor API
- Desktop (Teknik Ofis) + mobil/web (Usta Başı)
- Güvenlik yaklaşımı (FR-22b)
- Case study: mimari, ER, tech stack tablosu (mimari aşama)
- §10 ek geliştirmeler (zaman kalırsa)

### 6.2 Out of Scope for MVP

- Tam offline senkron implementasyonu — akış dokümantasyonu yeterli
- Gerçek Power BI dashboard
- Çoklu dil (yalnızca Türkçe UI)

## 7. Success Metrics

**SM-1:** Case study değerlendiricisi uçtan uca akışı (plan → atama → fact → onay → rapor KPI) demo’da izleyebilir. Validates FR-5–FR-20.

**SM-2:** Günlük raporda dört KPI ailesi anlamlı demo verisiyle doğru hesaplanır. Validates FR-16–FR-19.

**SM-C1:** Örnek CSV’deki -1 değerleri kopyalanmaz; veri kalitesi hedeflenmez (örnek veri tuzağı).

## 8. Open Questions

1. ~~Onay zinciri~~ — **Kapalı:** Senaryo “HoM → SC → PM”; uygulama gönderen Usta Başı, onaylayan SC → PM (ön plan satır 167). Bkz. FR-12–FR-14, spine AD-12.
2. Standart iş günü saati (8 saat) kurumsal sabit mi?
3. ~~ZZZ T-1 vs gün sonu~~ — **Kapalı:** T-1 planda master varsayılanı salt okunur; gün sonu Usta Başı enum seçer (senaryo + mail 1 + spine AD-13). Bkz. FR-11, Sözlük.

**Bilinçli kapsam dışı:** Onay red gerekçesi zorunluluğu — `senaryo.md` onay akışında (satır 29) ve mail cevaplarında tanımlı değil; yalnızca Onayla/Reddet yeterli. `[ASSUMPTION: İsteğe bağlı kısa red nedeni alanı UX/OpenAPI'de sunulabilir.]`

## 9. Assumptions Index (kaynak dışı çıkarımlar)

- Aylık plan Excel şeması — FR-4
- Havuz release (onay sonucu) — FR-8; senaryo mail 3 + onay zinciri
- Çoklu işçi tipi aynı satır — FR-7 (CSV tek `Crew` string)
- Verimlilik = üretkenlik oranı — FR-17 (Efficiency kolonu boş)
- 8 saat / adam-gün — FR-19
- Admin rolü (demo seed) — FR-1, FR-22a; spine AD-16
- Engel anlamlı Türkçe etiketler — FR-3, FR-22a (mail: Obstacle 1–5)
- FM girişi T0, gün sonu pakette konsolide — FR-9, FR-11
- UX onay red gerekçesi — §8 kapsam dışı; `senaryo.md` zorunlu kılmaz; isteğe bağlı `[ASSUMPTION]`

## 10. Case Study Ekleri (konuşulan; belge dışı veya zayıf)

Zaman kalırsa genişletilir; MVP’de temel FR’ler karşılanır.

| Ek | Durum | İlgili FR |
|----|--------|-----------|
| Usta Başı tarih filtreleri (bugün/hafta/ay) | Eklendi | FR-8b |
| Havuzda 0 adet → disabled | Eklendi | FR-8 |
| Aylık planda günlük hedef listesi, tıklanınca günlük plan | Eklendi | FR-4 |
| Engel admin CRUD | Eklendi | FR-22a |
| Master tanım (lokasyon, işçi tipi, kırılım): import, liste salt okunur; genel parametre editörü yok | Eklendi | FR-2, UX §0.2 |
| Çoklu işçi tipi + yan yana seçim UI | `[ASSUMPTION]` | FR-7 |
| Anlık bildirim / WebSocket | Mimari karar | [mimari-neden-belgesi.md](../../mimari-neden-belgesi.md) Karar 21–22 |
| Redis, RabbitMQ, rapor kuyruğu | Mimari karar | [mimari-neden-belgesi.md](../../mimari-neden-belgesi.md) Karar 19–20 |
| Tam offline senkron | Tasarım only | FR-22 |
| Onay red gerekçesi | **Eklenmedi** | — |

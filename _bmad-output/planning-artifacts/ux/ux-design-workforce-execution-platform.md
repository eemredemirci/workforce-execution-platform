---
title: Workforce Execution Platform — UX Tasarım Belgesi
status: complete
created: 2026-07-05
updated: 2026-07-05
audience: case-study reviewers, implementation, mülakat demo
sources:
  - prds/prd-workforce-execution-platform-2026-07-05/prd.md
  - ../../mimari-neden-belgesi.md
  - case-study/senaryo.md
related:
  - ../prds/prd-workforce-execution-platform-2026-07-05/prd.md
  - ../mimari-neden-belgesi.md
---

# UX Tasarım Belgesi — Workforce Execution Platform

## 0. Belge amacı

Bu belge, PRD’deki kullanıcı ihtiyaçlarını **ekran, akış ve etkileşim** düzeyinde tanımlar. Okuyucu: geliştiriciler (Razor Pages web, Jetpack Compose mobil), case study değerlendiricileri, demo hazırlığı.

**Kapsam dışı:** Görsel marka kiti, piksel-perfect mockup, Power BI dashboard tasarımı (KPI özeti web’de özet kart; asıl grafik Power BI / API tüketicisi). **Açık kayıt (self-service üye ol)** — senaryoda yok; kullanıcılar yönetici veya seed ile oluşturulur.

**Platform ayrımı:**

| Yüzey | Kullanıcılar | Teknoloji |
|-------|--------------|-----------|
| Masaüstü web | Teknik Ofis, Saha Şefi, Proje Müdürü | Razor Pages, multi-page |
| Mobil (Android) | Usta Başı | Jetpack Compose, Material 3 |

Tüm etiketler **Türkçe** (PRD §3.1). Terimler sözlükle sabitlenmiştir.

### 0.1 Tam ekran envanteri

Belgede **iş akışı ekranları** (plan → saha → onay → rapor) önceliklidir. Aşağıdaki tablo projedeki **tüm yüzeyleri** listeler; eksik detay olanlar bu güncellemede tamamlandı.

| Kategori | ID | Ekran | Rol | MVP | Belgede |
|----------|-----|-------|-----|-----|---------|
| Ortak | C-01 | Giriş (web) | Tümü | Evet | W-01 |
| Ortak | C-02 | Giriş (mobil) | Usta Başı | Evet | M-01 |
| Ortak | C-03 | Oturum sonu / Çıkış | Tümü | Evet | §4.6 |
| Ortak | C-04 | Yetkisiz (403) | Tümü | Evet | §4.6 |
| Ortak | C-05 | Uygulama kabuğu (nav, başlık, kullanıcı menüsü) | Web roller | Evet | §4.6 |
| Yönetim | A-01 | Yönetim ana sayfa | Admin | Evet | §5 A |
| Yönetim | A-02 | Kullanıcı listesi | Admin | Evet | A-02 |
| Yönetim | A-03 | Kullanıcı oluştur / düzenle | Admin | Evet | A-03 |
| Yönetim | A-04 | Kapsam ataması (KKK / bölge / proje) | Admin | Evet | A-03 |
| Tanım | W-02 | Master toplu içe aktarma | Admin, Teknik Ofis | Evet | W-02 |
| Tanım | W-11 | Lokasyon listesi | Admin, Teknik Ofis | Evet | W-11 |
| Tanım | W-12 | İşçi tipi listesi | Admin, Teknik Ofis | Evet | W-12 |
| Tanım | W-13 | İş kırılımı gözat (ToW ağacı) | Admin, Teknik Ofis | Evet | W-13 |
| Tanım | W-10 | Engel (obstacle) CRUD | Admin | Evet | W-10 |
| Planlama | W-03–W-05 | Aylık / günlük plan | Teknik Ofis | Evet | W-03–05 |
| Saha | M-02–M-05 | İşler, detay, havuz, bildirim | Usta Başı | Evet | M-02–05 |
| Onay | W-06–W-08 | Onay + FM | Şef, PM | Evet | W-06–08 |
| Rapor | W-09 | Günlük rapor + KPI özet | PM | Evet | W-09 |
| — | — | Şifremi unuttum / e-posta doğrulama | — | Hayır | Kapsam dışı |
| — | — | Son kullanıcı kayıt (sign-up) | — | Hayır | Kapsam dışı |
| — | — | Tam HR personel modülü | — | Hayır | PRD non-goal |

`[ASSUMPTION: Admin ayrı rol; demo’da tek admin seed kullanıcı. Teknik Ofis yalnızca import + tanım listelerini görür, kullanıcı CRUD görmez.]`

### 0.2 Parametre ve enum yönetimi — kapsam

Admin paneli **genel anahtar–değer parametre editörü değildir**. Aşağıdaki tablo, kullanıcının gördüğü “seçenek listelerinin” nereden yönetildiğini netleştirir.

| Veri / davranış | UI’da enum gibi görünür | Admin’den düzenleme | Yöntem | Ekran |
|-----------------|-------------------------|---------------------|--------|-------|
| Engel (Obstacle) | Evet — gün sonu dropdown | **Evet — tam CRUD** | Form | W-10 |
| Kullanıcı rolleri | Evet — atama dropdown | **Hayır** (liste sabit) | Kod: Teknik Ofis, Usta Başı, Saha Şefi, PM, Admin | A-03 |
| KKK / Lokasyon | Evet — plan formu | **Hayır** (satır CRUD yok) | Excel içe aktarma + liste | W-02, W-11 |
| Ekip bölgesi, Proje | Evet — kapsam / plan | **Hayır** | Import veya seed; kapsam A-03’te kullanıcıya bağlanır | W-02, A-03 |
| İşçi tipi (Operator, Slinger…) | Evet — havuz / atama | **Hayır** (satır CRUD yok) | Excel içe aktarma + liste | W-02, W-12 |
| İş Türü → Alt → Alt Alt → Detay Kodu | Evet — cascade | **Hayır** | Excel içe aktarma; gözat W-13 | W-02, W-13 |
| Birim (m², t, m³…) | Evet — plan/fact | **Hayır** | Master import (`Sub_Type`) | W-02 |
| Onay / plan durumları | Evet — rozet | **Hayır** | İş kuralları (state machine) | — |
| Havuz poll süresi, JWT süresi, FM 8 saat/adam-gün | Hayır | **Hayır** | `appsettings` / kod | — |
| Aylık plan günlük hedefleri | Evet — referans | **Evet** (iş verisi) | Teknik Ofis CRUD | W-03 |

**Özet:** Admin’de form ile yönetilen “enum”lar esas olarak **engel listesi** ve **kullanıcı/kapsam**. Master tanımlar **toplu import**; tek tek admin CRUD MVP dışı. İleride lokasyon/işçi tipi satır düzenleme istenirse ayrı faz.

---

## 1. Tasarım ilkeleri

1. **Rol netliği** — Her kullanıcı girişte yalnızca kendi işini görür; menü karmaşası yok.
2. **Saha önceliği (mobil)** — Büyük dokunma hedefleri, tek elle kullanım, günışığında okunur kontrast; liste → detay → kaydet akışı kısa.
3. **Ofis verimliliği (web)** — Form + tablo; cascade seçimlerde hata önleme; yayın/onay işlemlerinde onay diyaloğu.
4. **Anlık doğruluk (havuz)** — Müsait adet 0 ise seçim devre dışı; sayfa yenileme butonu yok; arka planda güncelleme (poll + push).
5. **İzlenebilirlik** — Onay ve kimlik alanları detayda görünür; kim ne zaman onayladı şeffaf.
6. **MVP sadeliği** — Grafik yok; KPI özet kartları ve tablo yeterli. Offline: bağlantı kopunca mesaj + yeniden dene (tam offline-first değil).

---

## 2. Personalar

| Persona | Rol | Cihaz | Ana acı | Başarı anı |
|---------|-----|-------|---------|------------|
| **Ayşe** | Teknik Ofis | Web | Excel’den plana geçiş; cascade hatası korkusu | Yarının planını yayınlar, Usta Başı bildirim alır |
| **Mehmet** | Usta Başı | Mobil | Havuzda başkası adeti kapmış; sahada eldivenle telefon | İşi atar, gün sonu gerçekleşeni gönderir |
| **Selin** | Saha Şefi | Web | Çok satır; plan vs gerçekleşen karşılaştırması | Bekleyenleri hızlı onaylar |
| **Can** | Proje Müdürü | Web | FM + son onay + KPI özeti | Günü kapatır, raporu görür |

---

## 3. Bilgi mimarisi

### 3.1 Web — Teknik Ofis

```
Giriş
└── Ana menü
    ├── Tanım verileri (içe aktarma)
    ├── Aylık plan
    ├── Günlük planlar
    │   ├── Liste (tarih / durum)
    │   ├── Yeni plan / Düzenle (çok satırlı form)
    │   └── Satır ekle (cascade + miktar + Usta Başı)
    └── Tanım verileri → içe aktarma (W-02) ve listeler (W-11–13); engel CRUD yalnızca Admin (W-10)
```

### 3.2 Web — Saha Şefi

```
Giriş
└── Ana menü
    └── Onaylar
        ├── Bekleyen gerçekleşen listesi
        └── Detay → Onayla / Reddet
```

### 3.3 Web — Proje Müdürü

```
Giriş
└── Ana menü
    ├── Onaylar (son onay kuyruğu)
    ├── Fazla mesai onayları
    └── Günlük raporlar
        ├── Liste (tarih)
        └── Detay + KPI özet kartları
```

### 3.4 Mobil — Usta Başı

```
Giriş (M-01)
└── Ana kabuk
    ├── İşlerim (varsayılan)
    │   ├── Filtre: Bugün | Bu Hafta | Bu Ay
    │   └── Satır → İş detayı (M-03)
    │       ├── İşçi tipi atama (havuz)
    │       ├── Fazla mesai
    │       └── Gün sonu gerçekleşen → Onaya gönder
    ├── Havuz (M-04)
    ├── Bildirimler (M-05)
    └── Profil → Çıkış (M-06)
```

### 3.5 Web — Admin (Yönetim)

```
Giriş
└── Yönetim
    ├── Kullanıcılar (liste → oluştur / düzenle / pasifleştir)
    ├── Kapsam eşlemesi (KKK ↔ Usta Başı, Bölge ↔ Teknik Ofis & Şef, Proje ↔ PM)
    ├── Tanım verileri
    │   ├── Toplu içe aktarma (W-02)
    │   ├── Lokasyonlar (W-11)
    │   ├── İşçi tipleri (W-12)
    │   ├── İş kırılımı (W-13)
    │   └── Engeller (W-10)
    └── (Teknik Ofis kullanıcısı: yalnızca Tanım verileri alt kümesi + plan menüsü)
```

---

## 4. Ortak etkileşim kalıpları

### 4.1 İş kırılımı cascade (web — plan satırı)

1. **İş Türü** seçilir → API ile Alt İş Türü listesi yüklenir.
2. **Alt İş Türü** seçilir → Alt Alt İş Türü listesi yüklenir.
3. **Alt Alt İş Türü** seçilince **Detay Kodu** otomatik dolar, **salt okunur** (gri arka plan, kilit ikonu).
4. Önceki seçim değişirse alt seviyeler sıfırlanır.

**Hata:** Geçersiz kombinasyon API’den gelmez; boş liste → “Bu seçim için alt kırılım yok” yardım metni.

### 4.2 İşçi tipi havuzu (mobil)

- Her işçi tipi satırı: `Tip adı | Toplam: N | Ayrılan: M | Müsait: K`
- **Müsait = 0** → satır veya “+” butonu **disabled**; tooltip: “Bu tipte müsait işçi kalmadı”.
- Atama: tip seç → adet sayısı (stepper veya numeric); **Kaydet** → anında havuz güncellenir (push/poll).
- Aynı satırda **birden fazla işçi tipi** yan yana chip veya alt liste olarak gösterilir `[ASSUMPTION: PRD FR-7]`.

### 4.3 Onay akışı durumları

| Durum | Web listesinde rozet | Mobil (Usta Başı) |
|-------|----------------------|-------------------|
| Taslak | Gri | — |
| Yayınlandı | Mavi | Yeni iş |
| Saha yürütmede | — | Devam ediyor |
| Onay bekliyor (Şef) | Turuncu | Gönderildi |
| Onay bekliyor (PM) | Turuncu | Onayda |
| Onaylandı | Yeşil | Onaylandı |
| Reddedildi | Kırmızı | Reddedildi — düzelt |

Reddetme: **Onayla** / **Reddet** yeterli. `senaryo.md` onay akışında red gerekçesi tanımlamaz; `[ASSUMPTION]` isteğe bağlı kısa red nedeni alanı gösterilebilir (boş bırakılabilir; OpenAPI `rejectReason` nullable).

### 4.4 Gün sonu gerçekleşen formu (mobil)

- **Gerçekleşen Miktar**, **Gerçekleşen Adam-Gün** (sayı, min 0).
- İş **hiç başlamamışsa** veya **bitmemişse** → **Engel** seçimi **zorunlu** (`senaryo.md` gün sonu: “comment” girer; mail 2: Obstacle 1–5 çoktan seçmeli). Dropdown/radio; anlamlı Türkçe etiket; serbest metin yok.
- Engel seçilmeden **Onaya Gönder** devre dışı; hata: “İş tamamlanmadıysa engel seçmelisiniz.” (§7).
- **Onaya Gönder** öncesi özet sheet: plan vs girilen değerler.
- Gönderildikten sonra alanlar salt okunur; düzeltme için red beklenir.

### 4.6 Oturum, kabuk ve yönetim erişimi

**Web kabuk (C-05):** Üst bar — logo, rol menüsü, kullanıcı adı, **Çıkış**. Onay bekleyen sayısı badge (Şef/PM). Yetkisiz menü öğesi gösterilmez (DOM’da da yok).

**Giriş (W-01 / M-01):** Kullanıcı adı + şifre. **Kayıt ol** linki yok. Başarısız giriş: genel hata mesajı. Oturum süresi dolunca login’e yönlendir + “Oturumunuz sona erdi”.

**Çıkış (C-03):** Onay gerekmez; token/cookie temizlenir.

**403 (C-04):** “Bu sayfaya erişim yetkiniz yok” + ana sayfaya dön.

**Admin vs Teknik Ofis:** Admin tüm Yönetim menüsünü görür. Teknik Ofis: planlama + tanım import/liste; kullanıcı CRUD görmez.

### 4.7 Bildirimler

- Mobil: sistem bildirimi (FCM) + uygulama içi liste (M-05).
- Olaylar: yeni atanan iş, onay sonucu (onay/red), FM onay sonucu; havuz değişimi (opsiyonel toast).
- **Bildirim tıklanınca** ilgili ekrana gider: iş ataması / onay sonucu → **M-03** (ilgili plan satırı); bekleyen onay (Şef/PM web) → **W-06/W-07** veya **W-08**.
- Web: onay kuyruğu badge (nav); badge veya bildirim satırı tıklanınca ilgili onay/FM listesine gider.

---

## 5. Web ekranları

### 5.1 Ortak ve giriş

#### W-01 Giriş

- Alanlar: Kullanıcı adı, şifre, **Giriş**.
- **Kayıt ol / şifremi unuttum yok** (senaryo: kullanıcılar önceden tanımlı).
- Hata: “Kullanıcı adı veya şifre hatalı” (genel mesaj).
- Başarılı giriş → role göre varsayılan: Teknik Ofis → Günlük planlar; Şef/PM → Onaylar; Admin → Yönetim (A-01).

### 5.2 Yönetim ve tanım verileri (Admin)

#### A-01 Yönetim ana sayfa

- Kart veya liste menü: Kullanıcılar, Kapsam eşlemesi, Tanım verileri (alt linkler W-02, W-11–13, W-10).
- Demo için hızlı erişim: “Son içe aktarma özeti”.

#### A-02 Kullanıcı listesi

- Tablo: kullanıcı adı, ad soyad, rol, aktif/pasif, son giriş.
- **Yeni kullanıcı**, satır → düzenle, **Pasifleştir** (silme yerine soft-delete).
- Filtre: role göre.

#### A-03 Kullanıcı oluştur / düzenle

- Alanlar: kullanıcı adı, ad soyad, e-posta (opsiyonel), rol (Teknik Ofis / Usta Başı / Saha Şefi / PM / Admin), şifre (oluşturmada zorunlu; düzenlemede “şifre sıfırla”).
- **Kapsam** (rol’e göre dinamik):
  - Usta Başı → **Lokasyon (KKK)** (tek veya çoklu `[ASSUMPTION: senaryo her KKK’ya bir HoM]`).
  - Teknik Ofis / Saha Şefi → **Ekip Bölgesi**.
  - PM → **Proje**.
- Kaydet → liste (A-02).

#### A-04 Kapsam eşlemesi (özet ekran)

- Okunabilir matris veya üç liste: KKK–Usta Başı, Bölge–Teknik Ofis & Şef, Proje–PM.
- Çakışma uyarısı: aynı KKK’ya iki Usta Başı atanmışsa kırmızı işaret (senaryo kuralı).
- Düzenleme A-03 üzerinden; bu ekran denetim/doğrulama için.

#### W-02 Tanım verileri toplu içe aktarma

- **Dosya seç** (Excel/CSV), **Yükle**, sonuç özeti: başarılı satır / hatalı satır tablosu.
- Hatalı satırlar: satır no + hata mesajı; geçerli satırlar kaydedilir.

#### W-11 Lokasyon listesi

- Tablo: kod, ad, aktif. Filtre + sayfalama.
- **Salt okunur** (MVP): değişiklik **yalnızca W-02 içe aktarma** ile; satır ekle/düzenle/sil yok (§0.2).
- Günlük planda lokasyon seçicide bu liste kullanılır.

#### W-12 İşçi tipi listesi

- Tablo: tip adı, varsayılan birim (varsa), aktif.
- **Salt okunur** (MVP): havuz/atama dropdown kaynağı; güncelleme W-02 import ile (§0.2).

#### W-13 İş kırılımı gözat

- Ağaç veya üç seviyeli filtreli tablo: İş Türü → Alt → Alt Alt; Detay Kodu kolonu.
- **Salt okunur**: plan cascade (§4.1) aynı veriyi kullanır; güncelleme W-02 import ile (§0.2).
- Arama: iş kalemi kodu veya görünen ad.

#### W-10 Engel yönetimi

- CRUD tablo: kod, Türkçe etiket, aktif/pasif, sıra.
- En az 5 anlamlı etiket (mail 2 / FR-22a). Mobil gün sonu formu bu listeyi çeker.

### 5.3 Planlama (Teknik Ofis)

#### W-03 Aylık plan

- Üst: Proje seçici, ay seçici.
- Orta: **Günlük hedefler** tablosu (tarih, hedef miktar veya adam-gün).
- Satıra tık → o günün **günlük plan** ekranına git (varsa aç, yoksa “Yeni plan oluştur”).
- **Excel yükle**, **Satır ekle/düzenle/sil** (master CRUD).

#### W-04 Günlük plan listesi

- Filtre: tarih aralığı, durum (taslak / yayınlandı).
- Sütunlar: Tarih, Proje, satır sayısı, durum, Kaydı Oluşturan.
- **Yeni günlük plan** → W-05.

#### W-05 Günlük plan düzenleme (çok satırlı)

**Üst bilgi:** Plan tarihi, proje, referans aylık hedef (FR-4).

**Satır tablosu** (her satır bir plan kalemi):

| İş Türü | Alt | Alt Alt | Detay Kodu | Plan. Miktar | Birim | Plan. Adam-Gün | Usta Başı | İşlem |
|---------|-----|---------|------------|--------------|-------|----------------|-----------|-------|

- **Satır ekle** → modal veya inline form (cascade §4.1).
- **Kaydet (taslak)** / **Yayınla** — yayın öncesi onay: “N satır Usta Başı’na atanacak. Emin misiniz?”
- Yayın sonrası sayfa salt okunur; düzeltme için yeni revizyon veya taslak kuralı `[ASSUMPTION: MVP’de yayınlanan plan düzenlenmez]`.

### 5.4 Onay ve rapor

#### W-06 Onay listesi (Saha Şefi / PM)

- Sekmeler veya filtre: **Bekleyen** | Tamamlanan.
- Sütunlar: Tarih, Proje, İş kalemi özeti, Gönderen (Usta Başı), durum.
- Satır tık → W-07.

#### W-07 Onay detayı

**Sol / üst — kimlik şeridi:** Kaydı Oluşturan, Gönderen, Usta Başı, Ekip Bölgesi.

**Karşılaştırma bloğu:**

| | Plan | Gerçekleşen |
|--|------|-------------|
| Miktar | … | … |
| Adam-Gün | … | … |
| Fazla Mesai (Saat) | — | … |

- Engel varsa vurgulu kutu.
- Onay izi (Şef/PM) önceki adımlarda doluysa gösterilir.
- **Onayla** / **Reddet** (Şef veya PM yetkisine göre tek aktif set). Red gerekçesi zorunlu değil — `[ASSUMPTION]` isteğe bağlı kısa metin (bkz. §4.3).

#### W-08 Fazla mesai onayları (PM)

- Liste: iş, Usta Başı, işçi tipi, talep edilen saat, tarih.
- **Onayla** / **Reddet** → FM onay izi kaydı.

#### W-09 Günlük rapor listesi ve KPI özeti (PM)

- Liste: Rapor tarihi, proje, satır sayısı.
- Detay: satır tablosu (plan + fact + KPI kolonları).
- **Üst özet kartları** (dört aile — FR-16–19):
  - Plan / Gerçekleşen sapma
  - Verimlilik %
  - Adam-Gün toplam / sapma
  - Fazla mesai saat toplamı

Kartlar sayı + kısa etiket; trend grafiği yok (MVP).

---

## 6. Mobil ekranları

### M-01 Giriş

- Material 3: outlined text fields, primary **Giriş** butonu tam genişlik.
- Biyometri yok (MVP).

### M-02 İşlerim listesi

- Üst: **Bugün | Bu Hafta | Bu Ay** segmented control.
- Kart liste: proje, iş özeti (SToW/SSToW kısaltılmış), durum rozeti, lokasyon.
- Pull-to-refresh (poll tetikler).
- Boş durum: “Bugün atanmış iş yok” + son senkron zamanı.

### M-03 İş detayı

**Bölümler (yukarıdan aşağı):**

1. **Başlık** — iş kalemi, proje, lokasyon.
2. **Plan özeti** — planlanan miktar, adam-gün (salt okunur).
3. **İşçi atamaları** — §4.2 havuz; mevcut atamalar listesi, **Ekle**.
4. **Fazla mesai** — tip başına saat girişi; “PM onayına gönderildi” durumu.
5. **Gün sonu** — gerçekleşen alanları + engel §4.4.
6. Sabit alt bar: **Onaya Gönder** (validasyon geçince aktif).

### M-04 Havuz (tam ekran alternatif)

- Tüm işçi tipleri bölge/gün için; canlı güncelleme.
- Bağlantı kopuk: sarı banner “Bağlantı yok — yeniden deneniyor…”.

### M-05 Bildirimler

- Liste: başlık, zaman, okundu/okunmadı.
- Tık → ilgili hedef ekran: **M-03** (iş detayı / plan satırı); deep link `planLineId` ile doğru satır açılır.

### M-06 Profil ve çıkış

- Görüntüle: kullanıcı adı, rol, bağlı lokasyon (KKK).
- **Çıkış** butonu; oturum sonlandırma.
- Şifre değiştirme MVP’de opsiyonel (admin sıfırlar).

---

## 7. Doğrulama ve hata mesajları

| Durum | Mesaj (örnek) |
|-------|----------------|
| Havuz yetersiz | “Seçilen adet müsait işçi sayısını aşıyor.” |
| Engel eksik | “İş tamamlanmadıysa engel seçmelisiniz.” |
| Negatif miktar | “Gerçekleşen miktar 0 veya pozitif olmalıdır.” |
| Yetkisiz | “Bu işleme yetkiniz yok.” |
| Yayınlanmamış plan | (Usta Başı) görünmez — API 404/boş liste |

Sunucu validation mesajları kullanıcı dilinde (Türkçe) gösterilir; teknik detay log’da.

---

## 8. Erişilebilirlik ve saha bağlamı

- Mobil: minimum dokunma hedefi 48dp; form alanları arası yeterli boşluk.
- Web: tablo satırları klavye ile seçilebilir; form label’ları explicit.
- Yüksek kontrast modu: MVP’de sistem varsayılanı; özel tema sonraki faz.
- Kapalı şantiye ağı: yavaş yanıtta loading skeleton; kritik işlemde disable + spinner.

---

## 9. PRD izlenebilirlik

| UX bölümü | PRD |
|-----------|-----|
| W-01, M-01, C-03–05, §4.6 | FR-1, FR-22b |
| A-02, A-03, A-04 | FR-1 (kapsam eşlemesi), senaryo Authentication |
| §0.2 (enum/parametre kapsamı) | FR-2, FR-3, FR-22a |
| W-02, W-11–W-13 | FR-2, modül 2 tanım verileri |
| W-10, M-03 engel | FR-3, FR-22a |
| W-03 | FR-4 |
| W-05 | FR-5, FR-6 |
| M-03 atama, M-04 | FR-7, FR-8 |
| M-02 filtre | FR-8b |
| M-03 FM | FR-9, FR-10 |
| M-03 gün sonu | FR-11, FR-12 |
| W-06, W-07 | FR-13, FR-14, FR-14b |
| W-09 | FR-15–FR-20 |
| M-05, badge | FR-21 |
| Bağlantı banner | FR-22 (tasarım açıklaması) |

---

## 10. Sonraki adımlar (implementasyon)

1. Seed + Admin: A-02/A-03 (demo kullanıcılar), W-02 import.
2. Razor Pages: W-01 → W-05 öncelik (demo T-1 akışı).
3. Compose: M-01 → M-03 (demo T0 + gün sonu).
4. Onay ve rapor web ekranları (UJ-3, UJ-4).

---

*Bu belge PRD ve mimari neden belgesi ile uyumludur; çelişki durumunda PRD (ürün) önceliklidir, teknik kısıt için mimari belge.*

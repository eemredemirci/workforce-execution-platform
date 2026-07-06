---
title: Workforce Execution Platform — Epic Breakdown
status: complete
created: 2026-07-05
updated: 2026-07-05
stepsCompleted:
  - step-01
  - step-02
  - step-03
  - step-04
inputDocuments:
  - prds/prd-workforce-execution-platform-2026-07-05/prd.md
  - architecture/architecture-Workforce Execution Platform-2026-07-05/ARCHITECTURE-SPINE.md
  - ux/ux-design-workforce-execution-platform.md
  - ../../case-study/senaryo.md
  - ../../case-study/veri-modeli/veri-sozlugu.md
  - mimari-neden-belgesi.md
  - openapi/workforce-api.yaml
  - er-diagram-workforce-execution-platform.md
  - prds/prd-workforce-execution-platform-2026-07-05/addendum.md
---

# Workforce Execution Platform - Epic Breakdown

## Overview

Bu belge, PRD, UX Tasarım ve ARCHITECTURE-SPINE gereksinimlerini uygulanabilir epic ve story'lere ayırır. Otorite sırası: `case-study/senaryo.md` → PRD → spine → OpenAPI. `[ASSUMPTION]` etiketli maddeler senaryo dışı ekip çıkarımıdır.

**Hedef:** Case study MVP — plan → atama → fact → onay → rapor KPI uçtan uca demo (SM-1, SM-2).

## Requirements Inventory

### Functional Requirements

FR-1: Kullanıcı rolüne göre senaryodaki dört role (Teknik Ofis, Usta Başı, Saha Şefi, PM) yalnızca yetkili ekranlara erişir; yetkisiz API/ekran 403 döner; KKK/bölge/proje kapsam eşlemesi uygulanır. `[ASSUMPTION: Admin — demo seed; senaryo beşinci rol değil.]`

FR-2: Teknik Ofis (veya Admin demo) Excel/CSV ile iş kırılımı, birim, iş kalemi kodu, detay kodu eşlemesi ve görünen adları içe aktarır; hatalı satırlar raporlanır; Sütun1–24 modele alınmaz; lokasyon ve işçi tipi MVP'de import ile güncellenir.

FR-3: İş hiç başlamamışsa veya bitmemişse Usta Başı **engel** seçer — **zorunlu** (`senaryo.md` gün sonu “comment” + mail 2 Obstacle 1–5 çoktan seçmeli). Anlamlı Türkçe etiketler; serbest metin yok; admin CRUD (FR-22a).

FR-4: Aylık plan dosyası yüklenir; proje ve tarih bazında günlük hedefler listelenir; master ekrandan CRUD; günlük hedef satırına tıklanınca ilgili günlük plana gidilir; günlük plan oluştururken aylık hedef referans gösterilir.

FR-5: Teknik Ofis günlük plan satırı ekler: proje, KKK, iş kırılımı cascade, planlanan miktar, birim (master), planlanan adam-gün, Usta Başı; SSToW seçilince Detay Kodu master varsayılanı salt okunur (T-1); Kaydı Oluşturan ve rol referansları otomatik set edilir.

FR-6: Plan taslaktan yayınlandığında ilgili Usta Başı bildirim alır; yayınlanmamış plan Usta Başı'nda görünmez; her yayınlanan satır için boş fact kaydı oluşturulur.

FR-7: Usta Başı plan satırına bir veya birden fazla işçi tipi ve adet ekler; havuzdan allocated düşülür; adet müsaitlikten fazla olamaz.

FR-8: Usta Başı havuzda toplam, allocated ve müsait adedi görür; müsait 0 → disabled. Mail 3: allocated iken başka Usta Başı seçemez. **Allocated düşümü:** Saha Şefi red, PM red veya iş günü sonunda PM son onay — SC onayı tek başına release tetiklemez.

FR-8b: Usta Başı atanan işler listesinde Bugün, Bu Hafta, Bu Ay filtreleri ile geçmiş kayıtları (onaylı ve reddedilen dahil) görüntüler.

FR-9: Usta Başı plan satırındaki her işçi tipi için fazla mesai saati girebilir; talep PM onay kuyruğuna düşer; onaylanmadan rapora konsolide edilmez.

FR-10: PM fazla mesai talebini onaylar veya reddeder; onaylı saatler satır toplam Fazla Mesai alanına yazılır; FM Onayı kimlik + zaman damgası kaydedilir.

FR-11: Usta Başı gerçekleşen miktar, gerçekleşen adam-gün ve Detay Kodu (ZZZ) girer; negatif değer kabul edilmez; iş bitmediyse engel zorunlu; gün sonu ZZZ enum seçimi (0/N/A geçerli); onay paketinde PM onaylı FM saatleri yer alır.

FR-12: Usta Başı tamamlanan satırları onay akışına gönderir (kendisi onaylamaz); durum Beklemede → Saha Şefi incelemesinde; Gönderen alanı Usta Başı + zaman damgası.

FR-13: Saha Şefi bölgesindeki bekleyen gerçekleşen kayıtları onaylar veya reddeder; onaylı kayıt PM kuyruğuna geçer; Saha Şefi Onayı kimlik + zaman.

FR-14: PM Saha Şefi onaylı kayıtları son onaylar; son onay sonrası raporlamaya aday; PM Onayı kimlik + zaman.

FR-14b: Plan, fact ve rapor satırlarında Kaydı Oluşturan, Gönderen, Saha Şefi Onayı, PM Onayı, Usta Başı, Ekip Bölgesi, Saha Şefi, PM referansları okunur ve detay/API'de döner.

FR-15: Onaylı satırlar için Günlük Rapor kaydı oluşturulur (plan + fact + KPI); rapor satırı plan ile 1:1; Report Date iş gününü taşır.

FR-16: KPI Plan/Gerçekleşen — miktar ve adam-gün sapması ile tamamlanma oranları; plan 0 ise oran N/A.

FR-17: KPI Verimlilik — plan ve gerçekleşen birim/adam-gün üretkenliği ve verimlilik oranı; gerçekleşen adam-gün 0 ise N/A.

FR-18: KPI Adam-Gün özetleri — gün/proje/bölge/ustabaşı düzeyinde toplam plan, toplam gerçekleşen, net sapma.

FR-19: KPI Fazla mesai — satır ve toplam FM saatleri; yalnızca PM onaylı saatler; FM/adam-gün oranı (8 saat/adam-gün `[ASSUMPTION]`).

FR-20: REST `GET /api/daily-reports` tarih, proje, bölge filtreleriyle rapor ve KPI JSON döner; onaylanmamış kayıtlar yok.

FR-21: Plan ataması, onay bekleme, onay/red sonucu, FM talebi için in-app bildirim; tıklanınca ilgili ekrana deep link (M-03, W-06/07/08).

FR-22a: Yetkili kullanıcı (Admin `[ASSUMPTION]`) engel seçeneklerini CRUD yönetir; en az 5 anlamlı Türkçe etiket.

FR-22b: Rol bazlı erişim, oturum yönetimi ve API yetkilendirmesi; kullanıcı yalnız kendi KKK/bölge/proje kapsamındaki kayıtları görür.

FR-22: Mobil offline tasarım açıklaması — yerel taslak + senkron stratejisi dokümante; tam implementasyon MVP dışı.

### NonFunctional Requirements

NFR-1: Uçtan uca demo akışı (plan → atama → fact → onay → rapor KPI) case study değerlendiricisine gösterilebilir olmalıdır (SM-1).

NFR-2: Günlük raporda dört KPI ailesi anlamlı demo verisiyle doğru hesaplanmalıdır (SM-2).

NFR-3: Örnek CSV'deki -1 değerleri üretim validasyonu olarak kullanılmaz; demo anlamlı pozitif birimlerle yapılır (SM-C1).

NFR-4: Türkçe UI; çoklu dil MVP dışı.

NFR-5: Oturum süresi yapılandırılabilir; web HttpOnly cookie JWT, mobil Bearer token (AD-15).

NFR-6: Havuz ve onay kuyruğu ~1 sn poll + SignalR hub `/hubs/workforce` yedek güncelleme (AD-10, AD-11, AD-17).

NFR-7: Onay ve rapor üretimi API yanıt süresini bloke etmemeli — rapor Worker async outbox ile (AD-4, AD-7).

NFR-8: Eşzamanlılık — PostgreSQL RowVersion ile optimistic concurrency (AD-9).

NFR-9: OpenAPI `workforce-api.yaml` REST sözleşmesi ile uyum (spine Seed).

NFR-10: Kapalı şantiye ağı — sürekli bağlantı varsayımı; bağlantı kopunca kullanıcıya mesaj + yeniden dene (FR-22 tasarım).

NFR-11: Mobil minimum 48dp dokunma hedefi; web tablo klavye erişimi (UX §8).

NFR-12: Power BI canlı entegrasyon MVP dışı; REST API yeterli.

### Additional Requirements

- **AD-1:** Modüler monolit — `Workforce.Api` + `Workforce.Worker` tek solution, tek deploy.
- **AD-2:** Modüller: Identity, MasterData, Planning, Field, Fact, Overtime, Approval, Reporting, Notification.
- **AD-3:** Clean Architecture — Domain → Application → Infrastructure; handler'da DbContext yok.
- **AD-4:** API senkron; Worker async rapor ve outbox tüketimi.
- **AD-5:** MediatR command/query (hafif CQRS).
- **AD-6:** `DailyPlanLine` aggregate; `WorkerPool` domain service; durum geçişleri aggregate metotlarında.
- **AD-7:** Domain event + OutboxMessages aynı transaction; Worker idempotent tüketir.
- **AD-8:** Plan–Fact–Report 1:1 grain; T-1/T0/T1.
- **AD-9:** PostgreSQL + EF Core tek şema.
- **AD-10:** Redis havuz `pool:{crewRegion}:{workDate}:{workerType}`; Field modülü yazar.
- **AD-11:** Onay durum makinesi `Published → Submitted → SiteChiefApproved → PmApproved`; red → yeniden submit.
- **AD-12:** Gönderen Usta Başı; onaylayan SC → PM; FM ayrı makine (PM).
- **AD-13:** ZZZ T-1 salt okunur master varsayılan; gün sonu Usta Başı enum seçer.
- **AD-14:** Razor Pages web + Jetpack Compose Android; REST ortak sözleşme.
- **AD-15:** JWT + rol/kapsam; `ICurrentUser` tüm modüllerde.
- **AD-16:** Admin `[ASSUMPTION]` — demo seed, engel CRUD, master import; senaryo rolü değil.
- **AD-17:** Offline-first MVP dışı; poll + SignalR + reconnect yeterli.
- **Seed:** .NET 10, Aspire AppHost, RabbitMQ, Redis, PostgreSQL.
- **Starter:** Greenfield Aspire solution — Epic 1 Story 1.1'de kurulur.
- **ER/OpenAPI:** `er-diagram-workforce-execution-platform.md` ve `openapi/workforce-api.yaml` implementasyon referansı.
- **Veri sözlüğü:** `case-study/veri-modeli/veri-sozlugu.md` alan adları ve FK kuralları.
- **Red gerekçesi:** Senaryoda zorunlu değil; OpenAPI/UX isteğe bağlı `[ASSUMPTION]`.

### UX Design Requirements

UX-DR1: W-01 web giriş — kullanıcı adı + şifre; kayıt ol / şifremi unuttum yok; genel hata mesajı; rol bazlı yönlendirme.

UX-DR2: M-01 mobil giriş — Material 3 outlined fields, tam genişlik Giriş butonu.

UX-DR3: C-05 web kabuk — üst bar logo, rol menüsü, kullanıcı adı, Çıkış; yetkisiz menü DOM'da yok; Şef/PM onay badge.

UX-DR4: C-03 çıkış ve C-04 403 sayfası — "Bu sayfaya erişim yetkiniz yok" + ana sayfaya dön.

UX-DR5: §4.1 iş kırılımı cascade — ToW→SToW→SSToW; SSToW sonrası Detay Kodu otomatik gri/kilitli salt okunur; üst seviye değişince alt sıfırlanır.

UX-DR6: §4.2 havuz UI — Toplam/Ayrılan/Müsait satırı; müsait 0 → disabled + tooltip; çoklu işçi tipi chip/liste.

UX-DR7: §4.3 durum rozetleri — Taslak/Yayınlandı/Onay bekliyor/Onaylandı/Reddedildi web ve mobil renk kodları.

UX-DR8: §4.4 gün sonu — iş başlamadı/bitmedi ise engel **zorunlu** (senaryo comment + mail 2); Onaya Gönder engel olmadan kapalı.

UX-DR9: A-01–A-04 Admin yönetim — kullanıcı listesi, oluştur/düzenle, kapsam (KKK/bölge/proje), çakışma uyarısı matrisi.

UX-DR10: W-02 toplu içe aktarma — dosya seç, yükle, başarılı/hatalı satır özeti tablosu.

UX-DR11: W-11, W-12, W-13 salt okunur tanım listeleri — değişiklik yalnızca W-02 import ile.

UX-DR12: W-10 engel CRUD — kod, Türkçe etiket, aktif, sıra.

UX-DR13: W-03 aylık plan — proje/ay seçici, günlük hedef tablosu, satır tık → günlük plan, Excel yükle + CRUD.

UX-DR14: W-04 günlük plan listesi; W-05 çok satırlı düzenleme — yayın onay diyaloğu; yayın sonrası salt okunur `[ASSUMPTION]`.

UX-DR15: W-06 onay listesi; W-07 detay — kimlik şeridi, plan vs gerçekleşen karşılaştırma, engel vurgusu, Onayla/Reddet.

UX-DR16: W-08 PM fazla mesai onay listesi — tip başına saat, Onayla/Reddet.

UX-DR17: W-09 günlük rapor — satır tablosu + dört KPI özet kartı (grafik yok).

UX-DR18: M-02 İşlerim — Bugün/Bu Hafta/Bu Ay segmented control; pull-to-refresh; boş durum mesajı.

UX-DR19: M-03 iş detayı — plan özeti, atamalar, FM, gün sonu bölümleri; sabit alt Onaya Gönder.

UX-DR20: M-04 tam ekran havuz — canlı güncelleme; bağlantı kopuk sarı banner.

UX-DR21: M-05 bildirim — tıklanınca M-03 ilgili `planLineId`; web badge → W-06/W-07/W-08.

UX-DR22: M-06 profil ve çıkış — KKK gösterimi.

UX-DR23: §7 Türkçe doğrulama mesajları — havuz yetersiz, engel eksik, negatif miktar, yetkisiz.

UX-DR24: §8 erişilebilirlik — 48dp dokunma, explicit label, loading skeleton yavaş ağda.

UX-DR25: Onay Reddet — isteğe bağlı kısa red nedeni `[ASSUMPTION]`; senaryo onay akışında zorunlu değil (gün sonu engel ile karıştırılmaz).

### FR Coverage Map

| FR | Epic | Açıklama |
|----|------|----------|
| FR-1 | Epic 1 | Rol bazlı oturum ve kapsam |
| FR-22b | Epic 1 | Güvenlik ve yetkilendirme |
| FR-2 | Epic 2 | Master içe aktarma |
| FR-3 | Epic 2 | Engel seçimi veri kaynağı |
| FR-22a | Epic 2 | Engel CRUD |
| FR-4 | Epic 3 | Aylık plan |
| FR-5 | Epic 3 | Günlük plan satırı |
| FR-6 | Epic 3 | Yayınlama + fact oluşturma |
| FR-7 | Epic 4 | İşçi tipi ataması |
| FR-8 | Epic 4 | Havuz görünürlüğü |
| FR-8b | Epic 4 | Tarih filtreleri |
| FR-9 | Epic 4 | FM talebi |
| FR-11 | Epic 4 | Gerçekleşen girişi |
| FR-12 | Epic 4 | Onaya gönderme |
| FR-10 | Epic 5 | PM FM onayı |
| FR-13 | Epic 5 | Saha Şefi onayı |
| FR-14 | Epic 5 | PM son onay |
| FR-14b | Epic 5 | Kimlik alanları |
| FR-15 | Epic 6 | Günlük rapor üretimi |
| FR-16 | Epic 6 | KPI Plan/Gerçekleşen |
| FR-17 | Epic 6 | KPI Verimlilik |
| FR-18 | Epic 6 | KPI Adam-Gün |
| FR-19 | Epic 6 | KPI Fazla mesai |
| FR-20 | Epic 6 | Rapor API |
| FR-21 | Epic 3, 4, 6 | Bildirimler (plan, onay, FM) |
| FR-22 | Epic 7 | Offline tasarım dokümantasyonu |

## Epic List

### Epic 1: Kimlik, Oturum ve Demo Altyapısı
Kullanıcılar güvenli giriş yapar; roller ve KKK/bölge/proje kapsamları uygulanır; Admin demo kullanıcıları ve case study seed verisi yüklenir; web/mobil kabuk hazırdır.
**FRs covered:** FR-1, FR-22b (+ SM-1 demo seed)

### Epic 2: Tanım Verileri ve Engel Yönetimi
Teknik Ofis/Admin master veriyi import eder; tanım listeleri görüntülenir; engeller yönetilir; plan cascade API'si hazırdır.
**FRs covered:** FR-2, FR-3, FR-22a

### Epic 3: Planlama — Aylık ve Günlük Plan
Teknik Ofis aylık hedefleri yükler; günlük plan satırları oluşturur ve yayınlar; Usta Başı atama bildirimi alır.
**FRs covered:** FR-4, FR-5, FR-6, FR-21 (kısmi)

### Epic 4: Saha Yürütme — Usta Başı Mobil
Usta Başı atanan işleri görür; işçi tipi atar; havuzu izler; fazla mesai ve gün sonu gerçekleşen girer; onaya gönderir.
**FRs covered:** FR-7, FR-8, FR-8b, FR-9, FR-11, FR-12, FR-21 (kısmi)

### Epic 5: Onay Zinciri ve Fazla Mesai Onayı
Saha Şefi ve PM gerçekleşen kayıtları sırayla onaylar; PM fazla mesai taleplerini onaylar; kimlik izleri kaydedilir.
**FRs covered:** FR-10, FR-13, FR-14, FR-14b

### Epic 6: Günlük Rapor, KPI ve Bildirimler
Onaylı kayıtlar Worker ile rapora dönüşür; dört KPI hesaplanır; REST API ve PM ekranı sunulur; bildirimler tamamlanır.
**FRs covered:** FR-15, FR-16, FR-17, FR-18, FR-19, FR-20, FR-21 (kısmi)

### Epic 7: Offline Tasarım Dokümantasyonu
Mobil offline senkron stratejisi dokümante edilir; MVP'de tam sync implementasyonu yapılmaz.
**FRs covered:** FR-22

---

## Epic 1: Kimlik, Oturum ve Demo Altyapısı

Kullanıcılar güvenli giriş yapar; roller ve kapsamlar uygulanır; case study demo ortamı çalışır durumda başlar.

### Story 1.1: Aspire Solution ve Modül İskeleti

As a geliştirici,
I want .NET 10 Aspire AppHost ile Workforce solution iskeletini kurmak,
So that modüler monolit (AD-1, AD-2) üzerinde tutarlı geliştirme yapılabilir.

**Acceptance Criteria:**

**Given** boş bir repo veya planlama tamamlanmış durum
**When** solution oluşturulur
**Then** `Workforce.AppHost`, `Workforce.Api`, `Workforce.Worker`, `Workforce.Web`, `Workforce.Mobile` projeleri ve modül klasörleri (Identity, MasterData, Planning, Field, Fact, Overtime, Approval, Reporting, Notification) mevcuttur
**And** PostgreSQL, Redis, RabbitMQ Aspire referansları AppHost'ta tanımlıdır
**And** Clean Architecture katman yapısı (Domain/Application/Infrastructure) her modülde başlatılmıştır (AD-3)

### Story 1.2: Kimlik Varlıkları ve Kapsam Modeli

As a sistem,
I want kullanıcı, rol ve KKK/bölge/proje kapsam varlıklarını saklamak,
So that senaryo Authentication eşlemesi (FR-1) veri modelinde temsil edilir.

**Acceptance Criteria:**

**Given** PostgreSQL ve EF Core yapılandırılmış
**When** Identity modülü migration çalıştırılır
**Then** Users, Roles (Teknik Ofis, Usta Başı, Saha Şefi, PM, Admin `[ASSUMPTION]`), UserScopes (KKK, CrewRegion, Project) tabloları oluşturulur
**And** ER diyagramı ve veri sözlüğü ile uyumludur
**And** Admin rolü yalnızca demo seed amaçlıdır (AD-16)

### Story 1.3: Oturum Açma API ve JWT Politikaları

As a kullanıcı,
I want web ve mobil istemciden güvenli oturum açmak,
So that yetkili API'lere erişebilirim (FR-1, FR-22b).

**Acceptance Criteria:**

**Given** seed kullanıcılar mevcut
**When** `POST /api/auth/login` çağrılır
**Then** web istemcisi HttpOnly cookie JWT alır; mobil istemci Bearer token alır (AD-15)
**And** hatalı kimlik bilgisinde 401 ve genel hata mesajı döner (UX-DR1, UX-DR2)
**And** oturum süresi yapılandırılabilir (NFR-5)
**And** `ICurrentUser` handler'larda rol ve kapsam bilgisini sağlar

### Story 1.4: Rol ve Kapsam Yetkilendirme

As a sistem,
I want her API isteğinde rol ve KKK/bölge/proje filtresini uygulamak,
So that kullanıcı yalnız yetkili kayıtları görür (FR-1, FR-22b).

**Acceptance Criteria:**

**Given** oturum açmış kullanıcı
**When** yetkisiz endpoint veya kapsam dışı kayıt istenir
**Then** 403 döner (UX-DR4)
**And** query/command handler'lar `ICurrentUser` ile otomatik kapsam filtresi uygular
**And** onay/gönderim işlemleri kimlik doğrulanmış oturum gerektirir

### Story 1.5: Admin Kullanıcı ve Kapsam Yönetimi

As a Admin `[ASSUMPTION]`,
I want demo kullanıcıları oluşturmak ve KKK/bölge/proje kapsamı atamak,
So that case study rolleri demo'da temsil edilir (FR-1, UX-DR9).

**Acceptance Criteria:**

**Given** Admin oturumu
**When** A-02/A-03 ekranları kullanılır
**Then** kullanıcı oluşturma, düzenleme, pasifleştirme yapılabilir
**And** rol'e göre KKK, Ekip Bölgesi veya Proje kapsamı atanır
**And** aynı KKK'ya iki Usta Başı atanmışsa A-04'te çakışma uyarısı gösterilir
**And** Teknik Ofis kullanıcı CRUD ekranlarını görmez

### Story 1.6: Web Giriş ve Uygulama Kabuğu

As a web kullanıcısı,
I want giriş yapıp rolüme uygun menüyü görmek,
So that ofis işlerime hızlı başlarım (UX-DR1, UX-DR3, UX-DR4).

**Acceptance Criteria:**

**Given** W-01 giriş sayfası
**When** geçerli kimlik bilgisi girilir
**Then** role göre varsayılan sayfaya yönlendirilir (Teknik Ofis → günlük planlar; Şef/PM → onaylar; Admin → yönetim)
**And** C-05 kabukta yalnız yetkili menü öğeleri render edilir
**And** Çıkış (C-03) token/cookie temizler
**And** kayıt ol linki yoktur

### Story 1.7: Mobil Giriş ve Profil Kabuğu

As a Usta Başı,
I want mobilde giriş yapıp profilimden çıkış yapmak,
So that sahada güvenli oturum kullanırım (UX-DR2, UX-DR21).

**Acceptance Criteria:**

**Given** M-01 giriş ekranı (Material 3)
**When** başarılı giriş
**Then** ana kabuk (İşlerim varsayılan) açılır
**And** M-06'da kullanıcı adı, rol ve bağlı KKK görüntülenir
**And** Çıkış oturumu sonlandırır

### Story 1.8: Case Study Demo Seed Verisi

As a case study değerlendiricisi,
I want anlamlı demo verisiyle uçtan uca akışı izlemek,
So that SM-1 ve SM-2 başarı kriterleri karşılanır (`senaryo.md` + addendum demo stratejisi).

**Acceptance Criteria:**

**Given** Aspire ortamı ve Admin/Teknik Ofis kullanıcıları (Story 1.5)
**When** demo seed komutu veya migration seed çalıştırılır
**Then** dört senaryo rolü + `[ASSUMPTION]` Admin kullanıcıları, KKK/bölge/proje kapsamları ve örnek master veri yüklenir
**And** demo değerleri anlamlı birimlerle pozitiftir (m², t, m³, adam-gün); CSV örnek -1/0 değerleri kopyalanmaz (NFR-3, `senaryo.md` mail 6)
**And** en az bir fazla mesai senaryosu ve verimliliğin >100% ve <100% görülebileceği satırlar seed'de vardır (addendum)
**And** engel listesinde en az 5 anlamlı Türkçe etiket bulunur (`senaryo.md` mail 2)
**And** UJ-1 → UJ-4 smoke testi ek manuel veri girişi olmadan başlatılabilir

---

## Epic 2: Tanım Verileri ve Engel Yönetimi

Master veriler import edilir; tanım listeleri görüntülenir; engeller yönetilir.

### Story 2.1: Master Veri İçe Aktarma API

As a Teknik Ofis veya Admin,
I want Excel/CSV ile master veriyi yüklemek,
So that iş kırılımı, lokasyon, işçi tipi ve detay kodları sisteme girilir (FR-2).

**Acceptance Criteria:**

**Given** geçerli import dosyası
**When** `POST /api/master/import` çağrılır
**Then** geçerli satırlar kaydedilir; hatalı satırlar satır no ve mesajla raporlanır
**And** Sütun1–Sütun24 modele alınmaz
**And** OpenAPI sözleşmesi ile uyumludur

### Story 2.2: Master İçe Aktarma Web Arayüzü

As a Teknik Ofis,
I want W-02 ekranından dosya yükleyip sonuç özetini görmek,
So that import hatalarını düzeltebilirim (UX-DR10).

**Acceptance Criteria:**

**Given** W-02 ekranı
**When** dosya seçilip yüklenir
**Then** başarılı ve hatalı satır sayıları tablo halinde gösterilir
**And** hatalı satırlarda satır no ve Türkçe hata mesajı listelenir

### Story 2.3: Salt Okunur Tanım Listeleri

As a Teknik Ofis,
I want lokasyon, işçi tipi ve iş kırılımını gözatmak,
So that plan oluştururken veriyi doğrularım (FR-2, UX-DR11).

**Acceptance Criteria:**

**Given** W-11, W-12, W-13 ekranları
**When** listeler açılır
**Then** tablo/ağaç görünümünde veriler salt okunur gösterilir
**And** satır ekle/düzenle/sil butonu yoktur (§0.2)
**And** W-13'te iş kalemi kodu veya görünen ad ile arama yapılabilir

### Story 2.4: Engel CRUD

As a Admin `[ASSUMPTION]`,
I want engel seçeneklerini yönetmek,
So that gün sonu formları anlamlı Türkçe etiketlerden seçim yapar (FR-3, FR-22a, UX-DR12).

**Acceptance Criteria:**

**Given** W-10 engel yönetimi
**When** engel oluşturulur, güncellenir veya pasifleştirilir
**Then** kod, Türkçe etiket, aktif ve sıra alanları kaydedilir
**And** en az 5 anlamlı etiket seed'de mevcuttur (literal "Obstacle 1" değil)
**And** `GET /api/master/obstacles` aktif engelleri mobil/web formlara sunar

### Story 2.5: İş Kırılımı Cascade API

As a Teknik Ofis,
I want ToW→SToW→SSToW cascade verisini API'den almak,
So that plan formunda yalnız geçerli kombinasyonlar seçilir (FR-5, UX-DR5, AD-13).

**Acceptance Criteria:**

**Given** master veri yüklü
**When** ToW seçilip alt seviye API çağrılır
**Then** yalnız geçerli Alt ve Alt Alt iş türleri döner
**And** SSToW seçilince Detay Kodu master varsayılanı döner (T-1 salt okunur)
**And** geçersiz kombinasyon boş liste ve yardım metni üretir

---

## Epic 3: Planlama — Aylık ve Günlük Plan

Teknik Ofis aylık ve günlük planları hazırlar; yayınlayınca Usta Başı bilgilendirilir.

### Story 3.1: Aylık Plan API ve Varlıklar

As a Teknik Ofis,
I want aylık plan dosyası yükleyip günlük hedefleri yönetmek,
So that günlük planlama referans hedefe sahip olur (FR-4).

**Acceptance Criteria:**

**Given** aylık plan Excel/CSV `[ASSUMPTION: ProjeKodu, Tarih, hedef alanları]`
**When** upload ve CRUD API kullanılır
**Then** proje ve tarih bazında günlük hedefler saklanır
**And** iş kırılımı detayı (WoT/SToW/SSToW) aylık planda yoktur
**And** ilgili günün hedefi günlük plan API'sinde referans olarak döner

### Story 3.2: Aylık Plan Web Ekranı

As a Teknik Ofis,
I want W-03'te aylık hedefleri görüp günlük plana geçmek,
So that T-1 planlamaya hızlı başlarım (UX-DR13).

**Acceptance Criteria:**

**Given** W-03 proje ve ay seçili
**When** günlük hedef satırına tıklanır
**Then** o günün günlük plan ekranına gidilir (varsa aç, yoksa yeni oluştur)
**And** Excel yükle ve satır ekle/düzenle/sil çalışır

### Story 3.3: Günlük Plan Satırı Oluşturma

As a Teknik Ofis,
I want günlük plan satırları eklemek,
So that yarının işleri Usta Başı'na atanabilir (FR-5, AD-6, AD-8).

**Acceptance Criteria:**

**Given** taslak günlük plan
**When** satır eklenir
**Then** proje, KKK, cascade iş kırılımı, planlanan miktar, birim, planlanan adam-gün ve Usta Başı kaydedilir
**And** Detay Kodu T-1'de master varsayılanı salt okunurdur
**And** Kaydı Oluşturan oturumdaki Teknik Ofis kullanıcısıdır
**And** Usta Başı, Ekip Bölgesi, Saha Şefi, PM referansları senaryo eşlemesine göre set edilir
**And** `DailyPlanLine` aggregate kuralları geçersiz durum geçişini engeller
**And** `RowVersion` ile eşzamanlı düzenlemede optimistic concurrency uygulanır; çakışmada 409 ve Türkçe mesaj döner (NFR-8, AD-9)

### Story 3.4: Günlük Plan Web Arayüzü

As a Teknik Ofis,
I want W-04 listesi ve W-05 çok satırlı düzenleme,
So that planı görsel olarak yönetirim (UX-DR5, UX-DR14).

**Acceptance Criteria:**

**Given** W-04 ve W-05
**When** plan düzenlenir
**Then** cascade §4.1 davranışı (alt seviye sıfırlama, kilitli Detay Kodu) uygulanır
**And** referans aylık hedef üst bilgide gösterilir
**And** Kaydet (taslak) ve Yayınla ayrı aksiyonlardır
**And** yayın öncesi onay diyaloğu gösterilir

### Story 3.5: Plan Yayınlama ve Fact Oluşturma

As a Teknik Ofis,
I want planı yayınlamak,
So that Usta Başı atanan işleri görür ve fact kayıtları hazırlanır (FR-6, FR-21).

**Acceptance Criteria:**

**Given** taslak plan en az bir satır içerir
**When** yayınlanır
**Then** plan durumu Yayınlandı olur; Usta Başı mobilde satırları görür
**And** her yayınlanan satır için boş `DailyFact` 1:1 oluşturulur (AD-8)
**And** Usta Başı'na in-app bildirim gider (FR-21)
**And** yayınlanmamış plan Usta Başı API'sinde görünmez

---

## Epic 4: Saha Yürütme — Usta Başı Mobil

Usta Başı sahada işi yürütür: atama, havuz, FM, gün sonu gerçekleşen.

### Story 4.1: Redis Havuz ve Atama API

As a Usta Başı,
I want işçi tipi ataması yapmak,
So that ekip kurulur ve havuz güncellenir (FR-7, FR-8, AD-10).

**Acceptance Criteria:**

**Given** yayınlanmış plan satırı ve Redis havuz
**When** `POST` atama ile tip+adet eklenir
**Then** `pool:{crewRegion}:{workDate}:{workerType}` allocated atomik artar
**And** adet > müsait ise işlem reddedilir ve Türkçe hata döner (UX-DR22)
**And** aynı satıra birden fazla işçi tipi atanabilir
**And** Field modülü havuzun tek yazarıdır
**And** senaryo mail 3: allocated adet başka Usta Başı atamasında müsaitlikten düşer
**And** allocated düşümü (Redis serbest bırakma): Saha Şefi red, PM red veya iş günü sonunda PM son onay; Saha Şefi onayı tek başına release tetiklemez (FR-8)
**And** eşzamanlı atamada `RowVersion`/atomik Redis ile çakışma güvenliği sağlanır (NFR-8)

### Story 4.2: İşlerim Listesi ve Tarih Filtreleri

As a Usta Başı,
I want atanan işleri Bugün/Hafta/Ay filtreleriyle görmek,
So that geçmiş kayıtları da takip ederim (FR-8b, UX-DR18).

**Acceptance Criteria:**

**Given** M-02 ekranı
**When** filtre değiştirilir
**Then** API tarih aralığına göre liste güncellenir
**And** varsayılan filtre Bugün'dür
**And** onaylı ve reddedilen kayıtlar dahil edilir
**And** pull-to-refresh poll tetikler; boş durum mesajı gösterilir

### Story 4.3: İş Detayı ve İşçi Atama UI

As a Usta Başı,
I want iş detayında havuzdan işçi tipi atamak,
So that sahada ekibi kurarım (FR-7, UX-DR6, UX-DR19).

**Acceptance Criteria:**

**Given** M-03 iş detayı
**When** işçi tipi ve adet seçilir
**Then** müsait 0 olan tipler disabled ve tooltip gösterilir
**And** mevcut atamalar chip/liste olarak görünür
**And** plan özeti salt okunur bölümde gösterilir

### Story 4.4: Havuz Ekranı ve Canlı Güncelleme

As a Usta Başı,
I want tam ekran havuzu canlı izlemek,
So that müsaitlik değişimini anında görürüm (FR-8, UX-DR20, NFR-6).

**Acceptance Criteria:**

**Given** M-04 havuz ekranı
**When** başka Usta Başı atama yapar veya SignalR/poll günceller
**Then** Toplam/Ayrılan/Müsait değerleri güncellenir (~1 sn poll)
**And** bağlantı kopunca sarı banner "Bağlantı yok — yeniden deneniyor…" gösterilir (NFR-10)

### Story 4.5: Gün Sonu Gerçekleşen Girişi

As a Usta Başı,
I want gerçekleşen miktar, adam-gün ve Detay Kodu girmek,
So that gün sonu kaydı tamamlanır (FR-11, UX-DR8, AD-13).

**Acceptance Criteria:**

**Given** M-03 gün sonu bölümü
**When** gerçekleşen değerler girilir
**Then** negatif değer kabul edilmez
**And** iş hiç başlamamış veya bitmemişse engel seçimi **zorunludur** — `senaryo.md` gün sonu “comment” + mail 2; seçilmeden submit reddedilir (FR-3)
**And** Detay Kodu gün sonu SSToW enum listesinden seçilir (0/N/A geçerli)
**And** Onaya Gönder öncesi özet sheet plan vs girilen değerleri gösterir

### Story 4.6: Fazla Mesai Talebi

As a Usta Başı,
I want işçi tipi başına fazla mesai saati girmek,
So that PM onayına sunulur (FR-9, UX-DR19).

**Acceptance Criteria:**

**Given** atanmış işçi tipleri
**When** FM saati girilir
**Then** talep PM onay kuyruğuna düşer
**And** onaylanmadan rapora dahil edilmez
**And** M-03'te "PM onayına gönderildi" durumu gösterilir

### Story 4.7: Onaya Gönderme

As a Usta Başı,
I want tamamlanan satırı onay akışına göndermek,
So that Saha Şefi inceleyebilir (FR-12, AD-11, AD-12).

**Acceptance Criteria:**

**Given** gerçekleşen girişi validasyonu geçmiş
**When** Onaya Gönder tıklanır
**Then** durum Submitted (Saha Şefi incelemesinde) olur
**And** Gönderen Usta Başı kimliği ve zaman damgası kaydedilir
**And** Usta Başı kendi kaydını onaylayamaz
**And** gönderim sonrası alanlar salt okunur; red sonrası düzeltme mümkün

---

## Epic 5: Onay Zinciri ve Fazla Mesai Onayı

Saha Şefi ve PM onaylar; kimlik izleri ve FM onayı tamamlanır.

### Story 5.1: Onay Durum Makinesi

As a sistem,
I want onay geçişlerini aggregate kurallarıyla yönetmek,
So that geçersiz durum geçişi olmaz (AD-11, AD-12).

**Acceptance Criteria:**

**Given** Submitted kayıt
**When** onay/red komutları çalışır
**Then** geçişler `Published → Submitted → SiteChiefApproved → PmApproved` veya red → yeniden submit izlenir
**And** Saha Şefi veya PM red sonrası ilgili satırın işçi tipi allocated adetleri havuza düşer (FR-8)
**And** PM son onay sonrası allocated düşülür; Saha Şefi onayı tek başına allocated release yapmaz
**And** dağınık boolean bayraklar kullanılmaz
**And** onay + outbox aynı transaction'da commit edilir (AD-7)

### Story 5.2: Saha Şefi Onay Ekranları

As a Saha Şefi,
I want bekleyen gerçekleşenleri inceleyip onaylamak veya reddetmek,
So that bölgemdeki işler kontrol altında olur (FR-13, UX-DR7, UX-DR15).

**Acceptance Criteria:**

**Given** W-06 bekleyen liste ve W-07 detay
**When** kayıt açılır
**Then** kimlik şeridi (Kaydı Oluşturan, Gönderen, Usta Başı, Ekip Bölgesi) görünür
**And** plan vs gerçekleşen karşılaştırma tablosu ve engel vurgusu gösterilir
**And** Onayla kaydı PM kuyruğuna taşır; Saha Şefi Onayı kimlik+zaman yazılır
**And** Reddet durumda kayıt Usta Başı'na düzeltme için döner; `senaryo.md` red gerekçesi zorunlu kılmaz — `[ASSUMPTION]` isteğe bağlı kısa `rejectReason` (UX §4.3, OpenAPI nullable)

### Story 5.3: PM Son Onay ve Kimlik Alanları

As a Proje Müdürü,
I want Saha Şefi onaylı kayıtları son onaylamak,
So that raporlamaya aday olurlar (FR-14, FR-14b).

**Acceptance Criteria:**

**Given** SiteChiefApproved kayıt
**When** PM onaylar veya reddeder
**Then** onayda durum PmApproved olur ve PM Onayı kimlik+zaman kaydedilir
**And** redde kayıt Usta Başı düzeltme kuyruğuna döner; red gerekçesi isteğe bağlı `[ASSUMPTION]` (`senaryo.md` tanımlamaz)
**And** plan, fact ve rapor detayında FR-14b alanları okunur
**And** `PlanFullyApproved` domain event outbox'a yazılır

### Story 5.4: PM Fazla Mesai Onayı

As a Proje Müdürü,
I want fazla mesai taleplerini onaylamak,
So that onaylı saatler fact ve rapora yansır (FR-10, UX-DR16).

**Acceptance Criteria:**

**Given** W-08 FM onay listesi
**When** PM Onayla/Reddet seçer
**Then** onaylı saatler satır toplam Fazla Mesai alanına yazılır
**And** FM Onayı kimlik+zaman kaydedilir
**And** yalnızca PM FM onaylar (Saha Şefi değil)

---

## Epic 6: Günlük Rapor, KPI ve Bildirimler

Onaylı veriler rapora dönüşür; KPI'lar hesaplanır; API ve ekranlar sunulur.

### Story 6.1: Rapor Üretimi Worker ve Outbox

As a sistem,
I want onay sonrası günlük rapor satırlarını async üretmek,
So that API yanıt süresi bloke olmaz (FR-15, AD-4, AD-7, NFR-7).

**Acceptance Criteria:**

**Given** PmApproved plan/fact satırı
**When** Worker outbox event tüketir
**Then** `DailyReportLine` 1:1 oluşturulur veya güncellenir
**And** Report Date iş gününü taşır
**And** Worker idempotent çalışır

### Story 6.2: KPI Hesaplama

As a Proje Müdürü,
I want dört KPI ailesinin doğru hesaplanmasını,
So that performansı ölçebilirim (FR-16, FR-17, FR-18, FR-19, SM-2).

**Acceptance Criteria:**

**Given** onaylı rapor satırları anlamlı demo verisiyle
**When** KPI hesaplanır
**Then** miktar/adam-gün sapma ve oranları doğrudur; plan 0 ise oran N/A
**And** verimlilik üretkenlik formülü uygulanır; gerçekleşen adam-gün 0 ise N/A
**And** adam-gün özetleri gruplanabilir
**And** yalnızca PM onaylı FM saatleri FM KPI'ya dahildir

### Story 6.3: Günlük Rapor REST API

As a case study tüketicisi,
I want filtreli rapor API'si,
So that Power BI yerine JSON tüketirim (FR-20, NFR-9).

**Acceptance Criteria:**

**Given** `GET /api/daily-reports`
**When** tarih, proje, bölge filtreleri uygulanır
**Then** rapor satırları ve KPI alanları JSON döner
**And** onaylanmamış kayıtlar dahil edilmez
**And** OpenAPI şeması ile uyumludur

### Story 6.4: Günlük Rapor Web Ekranı

As a Proje Müdürü,
I want W-09'da rapor ve KPI özet kartlarını görmek,
So that günü kapatırım (UX-DR17).

**Acceptance Criteria:**

**Given** W-09 liste ve detay
**When** rapor açılır
**Then** satır tablosu plan+fact+KPI kolonlarını gösterir
**And** üstte dört KPI özet kartı (sapma, verimlilik, adam-gün, FM) trend grafiği olmadan sunulur

### Story 6.5: Bildirimler ve Onay Badge

As a kullanıcı,
I want plan, onay ve FM olaylarında bildirim almak,
So that bekleyen işleri kaçırmam (FR-21, UX-DR3, UX-DR21, NFR-6).

**Acceptance Criteria:**

**Given** plan yayını, onay sonucu (onay/red) veya FM talebi
**When** olay oluşur
**Then** in-app bildirim kaydı oluşur; M-05 listesinde görünür
**And** bildirim veya web badge tıklanınca ilgili ekran açılır: Usta Başı → M-03 (`planLineId`); Şef/PM → W-06/W-07 veya W-08 (FR-21, UX-DR21)
**And** Usta Başı onay/red sonucu bildirimi alır
**And** web nav'da Şef/PM onay kuyruğu badge sayısı güncellenir
**And** SignalR veya poll ile güncelleme sağlanır

---

## Epic 7: Offline Tasarım Dokümantasyonu

Mobil offline stratejisi dokümante edilir; MVP'de tam sync yapılmaz.

### Story 7.1: Offline Senkron Tasarım Belgesi

As a case study değerlendiricisi,
I want mobil offline akış ve çakışma stratejisini görmek,
So that gelecek faz için tasarım kararı anlaşılır (FR-22, AD-17, NFR-10).

**Acceptance Criteria:**

**Given** FR-22 ve UX bağlantı banner gereksinimleri
**When** tasarım belgesi (repo `docs/` veya mobil README) yazılır
**Then** yerel tutulacak veriler (atanan iş listesi, taslak fact) tanımlanır
**And** reconnect senkron ve çakışma çözümü açıklanır
**And** tam offline-first implementasyonun MVP dışı olduğu belirtilir
**And** M-04 bağlantı kopuk banner davranışı bu tasarıma referans verir

---

## Final Validation Summary

### FR Coverage
Tüm FR-1 … FR-22b (FR-8b, FR-14b, FR-22a dahil) en az bir story ile kapsanmıştır.

### Architecture Compliance
- Epic 1 Story 1.1: Aspire starter template kurulumu ✓
- Tablolar/entity'ler story ihtiyacına göre kademeli oluşturulur ✓
- Modüler monolit, outbox, Redis havuz, onay makinesi story'lerde referanslı ✓

### Story Quality
- 29 story; Given/When/Then AC mevcut
- Story 1.8 demo seed (SM-1); RowVersion ve havuz release AC'lerde
- İleri bağımlılık yok — story sırası önceki çıktılara dayanır

### Epic Independence
- Epic 2 MasterData, Epic 1 Identity'ye dayanır; Epic 3+ sırayla değer katar
- Epic 5, Epic 4 submit çıktısı olmadan anlamlı değil; Epic 6 Epic 5 onayına dayanır — doğal kullanıcı akışı sırası

### UX-DR Coverage
UX-DR1–UX-DR25 ilgili web/mobil story'lerde adreslenmiştir.

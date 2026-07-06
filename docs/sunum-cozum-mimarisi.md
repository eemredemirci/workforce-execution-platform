---
title: Workforce Execution Platform — Case Study Teslim Özeti
status: final
created: 2026-07-06
updated: 2026-07-06
audience: case-study değerlendiricileri
author: Emre Demirci
related:
  - case-study/senaryo.md
  - _bmad-output/planning-artifacts/mimari-neden-belgesi.md
  - _bmad-output/planning-artifacts/architecture/architecture-Workforce Execution Platform-2026-07-05/ARCHITECTURE-SPINE.md
  - _bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md
  - _bmad-output/planning-artifacts/openapi/workforce-api.yaml
  - _bmad-output/planning-artifacts/ux/ux-design-workforce-execution-platform.md
---

# Workforce Execution Platform — Case Study Teslim Özeti

Bu belge senaryodaki **Beklenen Çalışma** maddelerine verdiğim cevaplardır; karar gerekçeleri ve derinlemesine analiz için [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md)'e bakınız.

---

## Yaklaşımım

ICN senaryosu günlük planlamadan onaya ve Power BI raporlamasına kadar saha operasyonunu tek platformda toplamayı hedefliyor. Ben önce senaryoyu, WBS verisini ve paylaşılan Excel yapısını okudum; domain’de net olmayan noktalar için soru listesi gönderdim. İşverenin yazılı cevaplarını — atama modeli, onay sırası, plan–gerçekleşen–rapor ilişkisi, ZZZ cascade, engel listesi — mimari ve veri modelinin temeline koydum. Tasarım böylece tahmine değil, senaryo + onaylanmış netleştirmelere dayanıyor.

Çalışma ortamı **şantiye içi kapalı ağ**: uygulama internete açık değil; sunucu şirket içinde, kullanıcılar yerel ağ (Wi‑Fi / kablolu) üzerinden web ve mobil istemciye erişir. Deployment, güvenlik ve iletişim kararlarını bu modele göre verdim.

Senaryonun istediği çift hedefe uygun ilerledim: önce uçtan uca işleyen **uygulanabilir bir çekirdek (MVP)**, ardından modül sınırlarıyla **büyüyebilir** bir platform. Çözüm mimarisi, katmanlar, ER, API, arayüz, offline, güvenlik ve teknoloji seçimleri aşağıdaki bölümlerde; burada yalnızca probleme nasıl yaklaştığım ve hangi varsayımlarla yürüdüğüm yer alıyor.

**Varsayımlarım**

| Konu | Varsayım |
|------|----------|
| Saha ataması | Usta Başı işe **işçi tipi ve adet** seçer; isimli personel kaydı yok. Seçilen adet başka Usta Başı tarafından kullanılamaz (allocated). |
| Onay | Gün sonu kaydını Usta Başı gönderir; onay sırası **Saha Şefi → Proje Müdürü**. |
| Raporlama | Onaylanan satırlar **Daily Report**’ta otomatik konsolide edilir; KPI tüketimi Power BI üzerinden. |
| Kurumsal entegrasyon | SSO (OIDC) ve üretim secret yönetimi şirket IT politikasına göre tamamlanır `[ASSUMPTION]`. |

---

## Beklenen çalışma — cevaplarım

### 1. Çözüm mimarisi

**Tercihim:** modüler monolit — tek backend deploy birimi, dokuz işlevsel modül, iki çalışma zamanı (`Workforce.Api` + `Workforce.Worker`).

Senaryo planlama, saha yürütme, gerçekleşen, onay ve otomatik raporlamayı aynı platformda birleştiriyor. Günlük plan satırı, işçi tipi ataması, gerçekleşen kaydı ve onay durumu tek iş grain’inde ilerliyor; bu yüzden erken aşamada mikroservise bölmek dağıtık transaction ve veri eşleme yükü getirir. Modül sınırları net; yoğunlaşan veya bağımsız büyüyecek parçalar için çıkarma noktalarını şimdiden tanımladım.

**Mimari görünüm**

```
                    .NET Aspire AppHost (geliştirme)
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
  PostgreSQL 17          Redis 7              RabbitMQ 4
  (container)            (container)          (container)
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              ▼
Web (Razor) ──┐         Workforce.Api  ◄── REST, SignalR, JWT
              ├────────►  Workforce.Worker ──► Daily Report, outbox
Mobil (Compose)┘
                              │
                              ▼
                    Power BI (REST tüketici)
```

Üretimde API, Worker ve Web şirket içi container olarak çalışır; PostgreSQL, Redis ve RabbitMQ aynı kapalı ağda. Geliştirmede .NET Aspire AppHost tüm bileşenleri birlikte ayağa kaldırır.

**Platform bileşenleri**

| Bileşen | Rol |
|---------|-----|
| `Workforce.Api` | Senkron HTTP, REST, SignalR hub, kimlik doğrulama |
| `Workforce.Worker` | Arka plan: Daily Report üretimi, outbox tüketimi |
| `Workforce.Web` | Teknik Ofis, Saha Şefi, Proje Müdürü — Razor Pages |
| `Workforce.Mobile` | Usta Başı — Android, Jetpack Compose |
| `Workforce.AppHost` | .NET Aspire 9 — geliştirme orchestration |
| `Workforce.Composition` | Modül DI kayıtları |
| `Workforce.ServiceDefaults` | Health check, OpenTelemetry |
| PostgreSQL 17 + EF Core | Operasyonel veri; tek şema |
| Redis 7 | İşçi tipi müsaitlik sayacı; eşzamanlı atama |
| RabbitMQ 4 | Domain event + transactional outbox |
| OpenAPI 3 | Web, mobil ve Power BI için ortak sözleşme |

**Modüller**

| Modül | Sorumluluk |
|-------|------------|
| Identity | Giriş, JWT, rol ve kapsam (KKK / bölge / proje) |
| MasterData | Tanım verileri, ToW→SToW→SSToW cascade, Excel import |
| Planning | Günlük plan oluşturma, yayın, Usta Başı ataması |
| Field | İşçi tipi ve adet ataması; allocated müsaitlik kontrolü |
| Fact | Gün sonu gerçekleşen; engel ve detay; onaya gönderme |
| Overtime | Fazla mesai girişi; Proje Müdürü onayı |
| Approval | Saha Şefi ve Proje Müdürü onay/red; durum makinesi |
| Reporting | Onay sonrası Daily Report satırı ve KPI hesabı |
| Notification | Plan atandı, onay bekliyor, müsaitlik değişti — SignalR push |

Modüller yalnızca application portları ve domain event/outbox üzerinden konuşur; çapraz repository erişimi yok.

**Uçtan uca akış**

| Zaman | Aktör | Mimari karşılık |
|-------|-------|-----------------|
| T-1 | Teknik Ofis | Planning: günlük plan satırı oluşturur, yayınlar, Usta Başı’na atar → Notification |
| T0 | Usta Başı | Field: işçi tipi ve adet atar (Redis allocated) → Fact kaydı açılır; gerekirse Overtime |
| Gün sonu | Usta Başı | Fact: gerçekleşen miktar/adam-gün, engel, ZZZ detay → submit → Approval kuyruğu |
| Onay | Saha Şefi → Proje Müdürü | Approval: durum makinesi; son onayda domain event + outbox |
| T+1 | Sistem | Worker: `DailyReportLine` üretir → Power BI KPI’ları REST ile tüketir |

Proje Müdürü son onayı sonrası rapor konsolidasyonu kullanıcıyı bekletmemeli; bu adımı senkron HTTP’de değil, **Worker + transactional outbox** ile async çözdüm. Onay commit’i ile kuyruk mesajı aynı transaction’da kalır; Worker idempotent tüketir.

**Değerlendirdiğim alternatif:** mikroservis mimarisi — plan, fact ve onay ayrı servislerde dağıtık tutarlılık ve operasyonel maliyet getirir. Dokümante ettim; seçmedim. Gerekirse modül sınırından Strangler ile çıkarım yapılabilir.

**Ek doküman:** [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) · [`ARCHITECTURE-SPINE.md`](../_bmad-output/planning-artifacts/architecture/architecture-Workforce%20Execution%20Platform-2026-07-05/ARCHITECTURE-SPINE.md)

---

### 2. Katmanlı mimari

**Tercihim:** Clean Architecture — her işlevsel modülde **Domain → Application → Infrastructure**; `Workforce.Api`, `Workforce.Web` ve `Workforce.Worker` ince kabuk.

Case study katmanlı mimariyi açıkça istiyor. Klasik üç katman (controller → service → repository) da teknik olarak “katmanlı” sayılır; ancak iş kuralları veri erişimiyle karışır, günlük plan satırı ve onay durumu gibi domain kavramları merkeze alınmaz. Ben **Clean Architecture** seçtim: iş kuralları framework ve veritabanından bağımsız, merkezde; dış dünya adaptörlerle bağlanır. Dokuz modülün her birinde aynı üç katman tekrarlanır — Identity, Planning, Field, Approval ve diğerleri kendi aggregate’lerini ve use case’lerini taşır; modüller arası geçiş application portları ve domain event’lerle yapılır, çapraz repository erişimi yok.

**Katman sorumlulukları**

| Katman | Sorumluluk | Örnek içerik |
|--------|------------|--------------|
| **Domain** | İş kuralları, tutarlılık sınırları | `DailyPlanLine` aggregate, value object’ler (`PlannedQuantity`, `ApprovalStatus`, `WorkerTypeAllocation`), domain event’ler, onay durum makinesi, işçi tipi müsaitlik domain service |
| **Application** | Use case orkestrasyonu | MediatR command/query handler’lar, `IPlanLineRepository` / `IUnitOfWork` portları, FluentValidation pipeline |
| **Infrastructure** | Teknik adaptörler | EF Core persistence, Redis müsaitlik sayaçları, outbox tablosu, RabbitMQ consumer, JWT ve endpoint kayıtları |
| **Api / Web / Worker** | İnce kabuk | HTTP routing, Razor Pages, SignalR hub, arka plan job host — yalnızca application katmanını çağırır |

`Workforce.Api` HTTP endpoint’leri ve SignalR hub’ını, `Workforce.Web` Razor sayfalarını, `Workforce.Worker` arka plan tüketicilerini barındırır; hiçbirinde iş kuralı yoktur. Teknik Ofis web’den plan yayınlar, Usta Başı mobilde işçi tipi atar, Saha Şefi ve Proje Müdürü onaylar — hepsi aynı REST API’yi çağırır ve aynı MediatR handler’larına düşer. Cascade iş kırılımı, engel zorunluluğu, işçi tipi allocated kuralı, onay sırası (Saha Şefi → Proje Müdürü) ve rapor tetikleme koşulları yalnızca domain ve application katmanında yaşar; Razor sayfasına, mobil ekrana veya controller’a kural yazmadım.

**Tasarım kalıpları**

Application katmanında **hafif CQRS** uyguladım: yazma işlemleri command (`PublishDailyPlan`, `AssignWorkerTypes`, `SubmitFact`, `ApproveBySiteChief`…), okuma işlemleri query (`GetPendingApprovals`, `GetDailyReports`…); MediatR her use case’i tek handler’a yönlendirir. Ayrı read veritabanı veya event sourcing yok — senaryonun kapsamı için gereksiz ağırlık. **Taktik DDD** ile günlük plan satırı aggregate köküdür; geçersiz kombinasyonlar value object düzeyinde reddedilir; bölge ve gün bazlı işçi tipi müsaitliği domain service olarak modellenir. Onay zinciri ve fazla mesai talebi **durum makinesi** ile ifade edilir — geçersiz geçişler domain seviyesinde engellenir, dağınık onay bayrakları kullanılmaz. Modüller arası yan etkiler **domain event** ile tetiklenir (`PlanLinePublished`, `WorkersAllocated`, `FactSubmitted`, `PlanFullyApproved`); rapor üretimi ve bildirim gibi async işler **transactional outbox** ile aynı veritabanı commit’inde kayda geçer, Worker güvenilir tüketir. Veri erişimi repository portları ve `IUnitOfWork` üzerinden yapılır — handler’lar doğrudan `DbContext` veya Redis client görmez; atama ve onay+outbox gibi çoklu yazmalar tek transaction sınırında commit edilir. Power BI da arayüz katmanına değil, onaylanmış rapor ve KPI verisini **REST API** üzerinden tüketir; OpenAPI sözleşmesi web, mobil ve raporlama için ortaktır.

**Ek doküman:** [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) — Karar 2–11

---

### 3. Veri modeli (ER diyagram)

Operasyonel verinin omurgasını **günlük plan satırı** oluşturur: bir iş gününde, bir projede, ToW → SToW → SSToW kırılımı ve iş kalemi kodu (`type_of_code`) için tek satır. İşverenin mail cevapları ve CSV örnekleri aynı boyutları taşıyor; grain değişmiyor, yalnızca yaşam döngüsü aşaması değişiyor. Bu yüzden **Daily Plan**, **Daily Fact** ve **Daily Report** aynı satıra **1:1:1** bağlandı — rapor için ayrı surrogate anahtar tanımlamadım; KPI’lar plan ve gerçekleşen değerlerin aynı satırda karşılaştırılmasına dayanıyor.

**Plan – Fact – Report zinciri ve zaman modeli**

Senaryo ve mail 5’teki T-1 / T0 / T1 timeline’ını tablolara şöyle yansıttım:

```
DailyPlanLine (T-1) ──1:1── DailyFact (T0) ──onay──► DailyReportLine (T1)
```

| Faz | Takvim | Aktör | Veri nesnesi | Ne kaydedilir |
|-----|--------|-------|--------------|---------------|
| **T-1** | D-1 | Teknik Ofis | `DailyPlanLine` | Planlanan miktar/adam-gün, KKK, proje, iş kırılımı, ZZZ detay, Usta Başı ataması; aylık plandan referans |
| **T0** | D | Usta Başı | `DailyFact` + `PlanLineWorkerAssignment` | İşçi tipi ve adet ataması; gün sonu gerçekleşen miktar/adam-gün, engel, ZZZ detay; gerekirse fazla mesai talebi |
| **Gün sonu** | D | Usta Başı | `DailyFact` (submit) | Fact doldurulur → onay kuyruğu |
| **Onay** | D / D+1 | Saha Şefi → Proje Müdürü | `DailyPlanLine.approval_status` | Satır bazlı onay/red; durum makinesi |
| **T1** | Onay sonrası | Sistem (Worker) | `DailyReportLine` | Plan + gerçekleşen + verimlilik + fazla mesai saatleri konsolide; Power BI tüketir |

**Tanım (master) varlıkları**

| Varlık | Rol |
|--------|-----|
| `Locations` | KKK kodu — saha lokasyonu; kullanıcı kapsamı ve plan satırı boyutu |
| `WorkTypes` → `SubWorkTypes` → `SubSubWorkTypes` | ToW → SToW → SSToW hiyerarşisi; cascade seçim kaynağı |
| `WorkItems` | İş kalemi (`type_of_code`), birim, varsayılan ZZZ detay |
| `DetailCodes` | ZZZ detay kodları; SSToW başına izinli liste (çoktan-çoğa) |
| `WorkerTypes` | İşçi tipleri (Operator, Slinger vb.) — isimli personel yok |
| `Obstacles` | Engel 1–5 çoktan seçmeli liste; iş bitmediyse zorunlu |
| `Projects` | Proje kodu; plan satırı, aylık hedef ve kullanıcı kapsamı boyutu |

**Operasyonel varlıklar**

| Varlık | İlişki | Açıklama |
|--------|--------|----------|
| `MonthlyPlans` | `Projects` | Harici Excel import; proje + `target_date` günlük hedef miktar/adam-gün — WoT/SToW detayı yok (*mail 4*) |
| `DailyPlans` | `MonthlyPlans` (opsiyonel FK) | Bir iş gününün plan başlığı; `work_date`, oluşturan Teknik Ofis |
| `DailyPlanLines` | `DailyPlans` | Çekirdek grain; `planned_qty`, `planned_manday`, `detail_code`, `hom_user_id`, `approval_status`, `RowVersion` |
| `DailyFacts` | `DailyPlanLines` 1:1 | `fact_qty`, `fact_manday`, `detail_code`, `obstacle_id`, submit bilgisi |
| `DailyReportLines` | `DailyPlanLines` 1:1 | `planned_qty`, `fact_qty`, `efficiency`, `overtime_hours`, detay ve engel kopyası |
| `PlanLineWorkerAssignments` | `DailyPlanLines` | İşçi tipi + `quantity` — plan satırına bağlı atama kaydı |
| `OvertimeRequests` | `DailyPlanLines` + `WorkerTypes` | T0’da işçi tipi bazında saat; Proje Müdürü onayı; raporda `overtime_hours` |

**İşçi tipi ve adet ataması** (*mail 3*)

Case study kapsamında isimli personel kaydı yok; Usta Başı plan satırına **işçi tipi + adet** seçer (ör. 3 Operator, 2 Slinger). Seçilen adet bölge ve iş günü bazında **allocated** olarak işaretlenir; başka Usta Başı aynı işçi tipinden müsait olmayan adedi kullanamaz. Atama `PlanLineWorkerAssignments` tablosunda plan satırına FK ile kalıcıdır; eşzamanlı müsaitlik kontrolü Redis sayacıyla atomik yürütülür — ilişkisel ER’de ayrı tablo değil, çalışma zamanı katmanı.

**Kimlik ve kapsam**

| Varlık | İçerik |
|--------|--------|
| `Users` | Giriş kimliği, rol |
| `Roles` | Head of Master, Teknik Ofis, Saha Şefi, Proje Müdürü |
| `UserScopes` | KKK (`Locations`), crew region (bölge), proje (`Projects`) — senaryodaki authentication modeli |

**ZZZ / detay cascade** (*mail 1*)

Detay alanı bağımsız serbest metin değil: önce ToW, ardından ilişkili SToW, sonra SSToW seçilir; SSToW seçildikten sonra yalnızca o kırılıma izinli `DetailCodes` listelenir. `WorkItems` varsayılan detay taşıyabilir; plan (`DailyPlanLines`), gün sonu (`DailyFacts`) ve rapor (`DailyReportLines`) aynı detay kodunu yaşam döngüsü boyunca taşır.

**Engel (obstacle)** (*mail 2*)

İş başlamadı veya bitmedi durumunda serbest yorum yerine `Obstacles` master listesinden çoktan seçmeli kayıt (`obstacle_id` FK). Fact’te zorunlu; onay sonrası `DailyReportLines`’a kopyalanır.

**Aylık plan import ve Excel sınırları**

| Konu | Model kararı |
|------|--------------|
| Aylık üretim planı | Harici Excel upload; `MonthlyPlans` — proje + günlük hedef; günlük plan oluştururken referans (*mail 4*) |
| WBS `Sütun1–24` (ve `Sütun19–21`) | Excel artığı; import sırasında filtrelenir, modele alınmaz (*mail 7*) |
| `fact_qty` = -1 veya 0 | Örnek CSV verisi; üretim iş kuralı tanımlamaz (*mail 6*) |
| Fazla mesai | T0’da atanan işçi tipleri için saat girişi; PM onayı; `DailyReportLines.overtime_hours`’a konsolide (*mail 8*) |

Plan satırında `RowVersion` concurrency token tuttum: Teknik Ofis aynı satırı eşzamanlı düzenlerse ikinci kayıt reddedilir; sessiz üzerine yazma yok.

**Ek doküman:** [`er-diagram-workforce-execution-platform.md`](../_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md)

---

### 4. REST API tasarımı

Teknik Ofis web’i, Usta Başı mobil uygulaması ve Power BI aynı HTTP sözleşmesine bağlanmalı; iş kurallarını istemci başına tekrar yazmamak için API’yi **REST + JSON** olarak tasarladım ve sözleşmeyi **OpenAPI 3** ile dokümante ettim. URL’ler kaynak odaklı (`/api/daily-plans`, `/api/facts/{planLineId}`); gövde ve yanıtlar JSON. Kimlik doğrulama JWT Bearer (mobil) veya HttpOnly cookie (web); her istekte rol ve kapsam (KKK / bölge / proje) sunucu tarafında filtrelenir — ayrı gizli endpoint veya istemciye özel BFF yok. Sözleşme sürümü `1.0.0-mvp`; URL’de sürüm prefix’i kullanmadım, kırılma gerektiğinde OpenAPI `info.version` ile yönetilir. Hata yanıtları standart HTTP kodlarıyla: `401` kimlik, `404` kayıt yok, `409` iş kuralı çakışması (ör. yayınlanmış plan düzenlenemez). Güncelleme isteklerinde `rowVersion` ile iyimser eşzamanlılık korunur.

**Endpoint alanları**

| Alan | Sorumluluk | Örnek endpoint’ler |
|------|------------|-------------------|
| Kimlik | Oturum açma, oturum bilgisi, çıkış | `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` |
| Master | Tanım verileri, Excel import, ToW→SToW→SSToW cascade, ZZZ detay kodları, engel listesi | `POST /api/master/import`, `GET /api/master/work-types`, `GET /api/master/worker-types`, `GET /api/master/detail-codes`, `GET /api/master/obstacles` |
| Planlama | Aylık hedefler, günlük plan oluşturma/yayınlama, Usta Başı ataması | `GET/POST /api/monthly-plans`, `GET/POST /api/daily-plans`, `POST /api/daily-plans/{planLineId}/publish` |
| Saha — işçi tipi atama | Bölge/gün bazında müsaitlik sorgusu; plan satırına tip+adet atama (allocated) | `GET /api/field/pool`, `GET/POST /api/field/assignments` |
| Gerçekleşen | Gün içi ve gün sonu miktar/adam-gün, engel, ZZZ; onaya gönderme | `GET/PUT /api/facts/{planLineId}`, `POST /api/facts/{planLineId}/submit` |
| Fazla mesai | İşçi tipi + saat girişi; Proje Müdürü onay/red | `GET/POST /api/overtime-requests`, `POST .../{id}/approve`, `POST .../{id}/reject` |
| Onay | Saha Şefi → Proje Müdürü kuyruğu; onay/red | `GET /api/approvals/pending`, `POST /api/approvals/{planLineId}/approve`, `POST .../reject` |
| Rapor | Onay sonrası Daily Report satırları ve KPI (üretim Worker’da; sorgu API’de) | `GET /api/daily-reports` |
| Bildirim | In-app bildirim listesi (SignalR yedek kanalı) | `GET /api/notifications` |
| Canlı güncelleme | Anlık push — REST dışı | SignalR hub `/hubs/workforce` (`PoolUpdated`, `InboxItemAdded`, `ApprovalStatusChanged`) |

İşçi tipi müsaitlik ve onay ekranlarında SignalR birincil kanal; bağlantı kopmalarında ~1 sn REST poll yedek olarak çalışır. Rapor konsolidasyonu (`DailyReportLine` üretimi) onay commit’inden sonra Worker’da async işlenir; Power BI ve ofis ekranları hazır satırları `GET /api/daily-reports` ile tüketir.

**Ek doküman:** [`openapi/workforce-api.yaml`](../_bmad-output/planning-artifacts/openapi/workforce-api.yaml)

---

### 5. UI yaklaşımı (masaüstü / mobil)

Senaryodaki roller farklı cihaz ve etkileşim ihtiyacı getiriyor: Teknik Ofis, Saha Şefi ve Proje Müdürü masaüstünde çok satırlı form ve tablo ağırlıklı ofis işleri yapıyor; Usta Başı ise şantiyede tek elle, bildirimle ve anlık müsaitlik bilgisiyle çalışıyor. Bu ayrımı tek teknolojiye sığdırmak yerine her kanalı rolün işine uygun seçtim — web ve mobil **aynı REST API** sözleşmesine bağlanır, iş kuralları sunucuda kalır; istemciler yalnızca sunum ve etkileşim katmanıdır.

**Rol, kanal ve ekranlar**

| Rol | Kanal | Teknoloji | Ekranlar |
|-----|-------|-----------|----------|
| Teknik Ofis | Masaüstü web | ASP.NET Core **Razor Pages** (multi-page) | Aylık/günlük plan listesi ve formu, ToW→SToW→SSToW cascade, yayın ve Usta Başı ataması, master Excel içe aktarma |
| Saha Şefi, Proje Müdürü | Masaüstü web | Razor Pages (multi-page) | Onay kuyruğu ve detay, plan–gerçekleşen karşılaştırması, fazla mesai onayı, günlük rapor özeti (kart/tablo) |
| Usta Başı | Mobil (Android) | **Jetpack Compose** (native) | Atanan işler listesi, işçi tipi ve adet ataması, gün sonu gerçekleşen formu, engel seçimi, bildirimler |

**Razor Pages — ofis ekranları**

Ofis ekranlarının doğası bu tercihi belirliyor: plan oluşturma, onay listesi ve rapor görünümleri klasik form-post ve model binding ile verimli çözülür; ağır tek sayfa uygulama gerektirmez (Karar 23). Her ekran ayrı Razor sayfasıdır — SPA değil, multi-page panel modeli. `Workforce.Web`, `Workforce.Api` REST endpoint’lerine `HttpClient` ile bağlanır; iş kuralları API’de kalır, Razor yalnızca sunum ve form doğrulaması taşır. Backend ile aynı solution’da çalışması kapalı ağdaki kurumsal panel beklentisiyle örtüşüyor; React veya Blazor yerine bu yolu seçtim çünkü senaryo form, onay ve rapor özetinden ibaret — istemci tarafı grafik çizmiyorum.

**Jetpack Compose — saha ekranları**

Usta Başı için Android native saha deneyimini seçtim: senaryo mobil uygulama, bildirim ve cihaz entegrasyonu öngörüyor — büyük dokunma hedefleri, günışığında okunur arayüz, atanan iş listesi ve gün sonu girişi tek elle kısa akışlarla ilerliyor (Karar 24). Web ile mobil farklı roller ve ekran setleri taşıdığı için tek codebase kazancı sınırlı; native Compose bu rolde Material 3 ve push bildirim kanalını en doğrudan sunuyor. Mobil istemci de aynı JWT ve REST sözleşmesini kullanır; atama ve gerçekleşen gönderimi API’ye düşer.

**SignalR — canlı güncelleme**

İşçi tipi müsaitlik ve onay ekranlarında anlık güncelleme **SignalR** ile çözülüyor (`/hubs/workforce`): Usta Başı atama ekranında başka bir atama olduğunda müsait adet anında yenilenir; Saha Şefi ve Proje Müdürü onay kuyruğu yeni gönderim geldiğinde sayfa yenilemesi olmadan güncellenir (Karar 21). Bağlantı dalgalanması için istemci tarafında REST ile periyodik yedek sorgulama da açık tutulur — push ve poll birlikte çalışır (Karar 22). Hub sunucu tarafında (`Workforce.Api`); Razor ve Compose resmi istemci kütüphaneleriyle aynı hub’a bağlanır.

**Power BI — KPI raporlama**

Verimlilik, plan–gerçekleşen, adam-gün ve fazla mesai KPI grafiklerini web’de çizmek yerine **Power BI**’da tuttum (Karar 25). Ofis ekranları planlama, onay ve rapor özet tablosuna odaklanır; grafik ve drill-down Power BI tarafında, onaylanmış `DailyReportLine` verisini `GET /api/daily-reports` REST endpoint’inden tüketerek çizer. Böylece web arayüzü sade kalır, raporlama senaryonun istediği BI aracına devredilir.

Razor ve Compose ekranlarının bilgi mimarisi, akışları ve etkileşim kalıplarını ayrı UX tasarım belgesinde ekran kimlikleriyle tanımladım; geliştirme o belgeye göre ilerliyor.

**Ek doküman:** [`ux-design-workforce-execution-platform.md`](../_bmad-output/planning-artifacts/ux/ux-design-workforce-execution-platform.md)

---

### 6. Offline senaryosu

**Kapalı ağ** ile **bağlantı kopması** iki ayrı kavramdır; teslim metninde bunları bilinçli olarak ayırıyorum. Şantiye içi kapalı ağ, platformun **normal çalışma ortamıdır**: sunucu şirket içinde, istemciler dış internete çıkmadan şantiye Wi‑Fi veya kablolu ağ üzerinden yerel API ve SignalR hub’ına bağlanır. Nükleer ve büyük inşa sahalarında internete açık olmayıp saha ağıyla veri merkezine erişmek tipik operasyondur; bu model ayrı bir faz veya istisna değil, mimarinin temel varsayımıdır.

**Offline senaryosu** ise kullanıcının şantiye sunucusuna erişiminin **geçici olarak** kesilmesini tanımlar — tünel, betonarme bodrum, kule kapsama boşluğu gibi fiziksel nedenlerle bağlantının düşmesi. Dış dünyaya kapalı olmak, cihazın yerel sunucudan kopuk çalışması anlamına gelmez. Senaryonun ön planındaki 9. modül (offline çalışma, mobil tasarım açıklaması) bu ikinci durumu ele alır; kapalı ağı offline-first mobil ile eşdeğer saymıyorum.

Normal operasyonda Usta Başı mobil uygulaması ve ofis web istemcileri yerel sunucuya sürekli bağlıdır. İşçi tipi atamasında seçilen adet **allocated** olarak sunucu tarafında (Redis sayaç) tutulur; aynı işçi tipinin başka Usta Başı’na atanması anında engellenir. Onay akışı da durum makinesiyle sunucuda ilerler — bu kuralların doğruluğu için atama ve onay adımlarında canlı bağlantı esastır.

| Durum | Davranış |
|-------|----------|
| Normal kullanım (kapalı ağ) | İstemci şantiye ağı üzerinden yerel sunucuya sürekli erişir; plan, işçi tipi ataması, gerçekleşen girişi ve onay REST + SignalR ile anlık işler |
| Kısa kopma (tünel, kapsama) | İstemci kopmayı gösterir; yeniden bağlanınca SignalR oturumu kurulur. Saha atama ve onay ekranlarında SignalR push ile birlikte REST periyodik sorgulama yedek kanal olarak çalışır — push gecikirse poll güncel durumu yakalar |
| Uzun süreli kopma | Mobil tarafta yerel taslak kuyruğu ve bağlantı dönüşünde senkronizasyon tasarımı tanımlıdır. REST merkezli katmanlı mimari, gün sonu gerçekleşen formunun cihazda taslak olarak tutulup sunucuya iletilmesine izin verir. İşçi tipi allocated ve çok adımlı onay sunucu merkezli kaldığı için kopma süresince atama ve onay işlemleri canlı bağlantı bekler; kullanıcı taslak veriyi biriktirip bağlantı gelince gönderir |

Platform offline-first değildir: sunucu merkezli allocated ve onay kuralları bilinçli tercihimdir. Kapsama boşluğunda yeniden bağlanma, SignalR ve REST poll birlikte güvenilir güncelleme sağlar; saatlerce süren kopmada mobil senkron tasarımı operasyonel sürekliliği tamamlar.

**Ek doküman:** [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) — Karar 27

---

### 7. Güvenlik yaklaşımı

Platformu şantiye içi kapalı ağda, şirket kontrolündeki sunucuda çalışacak şekilde tasarladım: dış internete açık değil, tüm istemci–sunucu trafiği yerel ağ üzerinden geçiyor. Bu dağıtım modeli güvenlik kararlarının temelidir — savunmayı katmanlı kuruyorum: kimlik doğrulama, yetkilendirme ve veri filtreleme birbirini tamamlayan üç halkadır; güvenlik duvarı arkasında bile rol ve kapsam ihlali engellenmelidir.

| Konu | Yaklaşım |
|------|----------|
| Dağıtım | On-prem, şirket içi kapalı ağ; API, Worker, Web ve altyapı (PostgreSQL, Redis, RabbitMQ) aynı ağda; dış internete açık değil |
| Kimlik doğrulama | **JWT Bearer** — web (Razor) ve mobil (Compose) ortak token; `POST /api/auth/login` ile oturum, `Authorization: Bearer` ile her istek |
| Yetkilendirme | **Rol + kapsam (RBAC)** — ASP.NET Core authorization policy’leri; token claim’lerinde `role`, `kkk`, `crew_region`, `project` |
| Veri erişimi | Sunucu tarafı filtre — query ve command handler’lar `IScopeAuthorizer` ile kapsam doğrular; yetki kararı istemcide değil API’de verilir |
| İletişim | İç ağda **HTTPS** — geliştirmede HTTP kabul edilir; üretimde TLS zorunlu |
| Üretim hijyeni `[ASSUMPTION]` | Kurumsal **SSO (OIDC)** federation ve **secret vault** — JWT imza anahtarı, connection string ve diğer sırlar repoda değil; şirket IT politikasına göre tamamlanır |

Senaryodaki Authentication bloğunu doğrudan claim ve policy modeline taşıdım. Her **KKK** (lokasyon) için bir **Usta Başı** tanımlı — `UstaBasi` rolü ve `kkk` claim’i ile yalnızca kendi lokasyonunun plan satırları, atamaları ve gün sonu kayıtlarına erişir. Her **crew region** (bölge) için bir **Teknik Ofis** ve bir **Saha Şefi** vardır — `TeknikOfis` ve `SahaSefi` rolleri `crew_region` claim’i ile bölge kapsamında planlama, onay kuyruğu ve gerçekleşen görünürlüğünü sınırlar. Tüm proje için bir **Proje Müdürü (PM)** tanımlı — `ProjeMuduru` rolü ve `project` claim’i ile son onay, fazla mesai onayı ve proje geneli rapor erişimi bu kapsamda kalır. Admin rolü operasyonel bypass içindir; normal akışta dört rol senaryodaki iş ayrımını korur.

JWT üretiminde rol ve kapsam claim’leri gömülür; her API isteğinde policy handler bu claim’leri doğrular ve repository sorguları kapsam filtresiyle daraltılır — istemci hangi endpoint’i çağırırsa çağırsın, yetkisiz satır sunucudan dönmez. Razor ve Compose istemcileri aynı token modelini paylaşır; güvenlik farkı kanal bazlı değil, claim bazlıdır. Üretimde SSO ve vault entegrasyonu şirket IT standartlarına göre JWT kaynağını ve sırların saklanmasını tamamlar; MVP aşamasında geliştirme seed kullanıcıları ve konfigürasyon dosyası yeterlidir, ancak kapalı ağ operasyonunda TLS ve vault olmadan canlıya çıkılmaz (Karar 29).

**Ek doküman:** [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) — Karar 26, 29

---

### 8. Teknoloji seçimi ve gerekçeleri

Şantiye içi kapalı ağda çalışan modüler monolit için teknoloji yığınını tek dil ve tek deploy ailesinde tuttum: ofis ve saha aynı `Workforce.Api` sözleşmesine bağlanır; senkron iş `Workforce.Api`, onay sonrası rapor ve outbox tüketimi `Workforce.Worker` üzerinde ilerler; PostgreSQL operasyonel grain’i, Redis eşzamanlı işçi tipi atamasını, RabbitMQ güvenilir arka plan iletimini taşır. Geliştirmede `.NET Aspire` tüm süreç ve altyapı container’larını birlikte ayağa kaldırır; üretimde API, Worker, Web ve veri katmanı bileşenleri şirket içi container olarak dağıtılır — dış SaaS veya internet bağımlılığı yok.

| Katman | Tercih | Alternatif | Gerekçe |
|--------|--------|------------|---------|
| Frontend (web) | ASP.NET Core **Razor Pages** — `Workforce.Web` | React SPA, Blazor WASM | Teknik Ofis, Saha Şefi ve Proje Müdürü formları; sunucu tarafı render, JWT/cookie oturumu ve kapsam filtresiyle aynı .NET solution’da |
| Frontend (mobil) | **Jetpack Compose**, Android — `Workforce.Mobile` | Flutter, React Native | Usta Başı saha UX’i; native performans, bildirim ve kısa kopmalarda yeniden bağlanma; web ayrı Razor kanalı olduğu için çapraz platform birleştirme zorunlu değil |
| Backend (senkron) | **.NET 9**, ASP.NET Core — `Workforce.Api` | Spring Boot, Node.js | REST, JWT doğrulama, SignalR hub, modül DI; tek transaction sınırında plan–fact–onay kuralları |
| Backend (arka plan) | **.NET 9** generic host — `Workforce.Worker` | Hangfire tek process, API içi `BackgroundService` | Onay commit’i sonrası `DailyReportLine` üretimi ve transactional outbox tüketimi kullanıcıyı bekletmez; API’den ayrı ölçeklenebilir process |
| Veri erişimi | **EF Core 9** (Code First, migration) | Dapper, ham SQL | Modül başına aggregate ve ilişkisel grain; `RowVersion` ile iyimser eşzamanlılık; PostgreSQL provider olgun |
| Database | **PostgreSQL 17** (container / on-prem) | SQL Server, MongoDB | Günlük plan satırı 1:1 fact ve report zinciri; ACID, JSON desteği, kapalı ağda lisans maliyeti düşük |
| Cache | **Redis 7** (container) | PostgreSQL advisory lock, process içi sözlük | Bölge/gün/işçi tipi bazında **allocated** adet sayacı; atomik artır/azalt ile eşzamanlı atama çakışmasını önler |
| Workflow | Domain **durum makinesi** — Approval modülü | Camunda, Elsa, Temporal | Saha Şefi → Proje Müdürü lineer onay; harici BPM motoru operasyon yükü gereksiz |
| Message queue | **RabbitMQ 4** + transactional outbox | Kafka, Hangfire-only | Onay domain event’i ile kuyruk mesajı aynı DB transaction’da; Worker idempotent tüketir; şantiye ölçeğinde yeterli throughput |
| Realtime | **SignalR** — `/hubs/workforce` (`Workforce.Api`) | SSE, yalnızca REST poll | İşçi tipi müsaitlik, onay kuyruğu ve inbox anlık güncellemesi; Razor ve Compose istemcileri aynı hub’a bağlanır |
| Authentication | **JWT Bearer** + rol ve kapsam policy (KKK, bölge, proje) | Yalnızca cookie, API key | Mobil Bearer; web HttpOnly cookie varyantı; senaryo authentication modeli claim’lere map edilir |
| API sözleşmesi | **OpenAPI 3** — `workforce-api.yaml` | GraphQL, gRPC (public) | `Workforce.Web`, `Workforce.Mobile` ve Power BI aynı REST+JSON sözleşmesini tüketir; sürüm `info.version` ile yönetilir |
| Geliştirme orchestration | **.NET Aspire 9** — `Workforce.AppHost` | Elle Docker Compose, ayrı terminal süreçleri | PostgreSQL, Redis, RabbitMQ container’ları ile Api, Worker, Web ve `Workforce.ServiceDefaults` health/telemetry tek komutla |
| Deployment (üretim) | **Docker container**, şirket içi on-prem | Bulut SaaS, yönetilen K8s | Kapalı ağ; iç container registry; API, Worker, Web ayrı image; PostgreSQL, Redis, RabbitMQ altyapı container veya VM |

> Tüm C# projeleri **`net9.0`** hedefler; üretim runtime .NET **LTS** sürümüyle uyumludur (major upgrade planlı yapılır). `Workforce.Composition` modül kayıtlarını, `Workforce.ServiceDefaults` ortak health check ve OpenTelemetry’yi Api ve Worker’a enjekte eder.

**Ek doküman:** [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) — 32 karar

---

## Ek dokümantasyon

Bu sunum özeti (`docs/sunum-cozum-mimarisi.md`) senaryodaki sekiz maddeye kısa cevap verir; aşağıdaki klasör ve dosyalar derin gerekçe, sözleşme, veri kaynağı ve uygulama kanıtını içerir.

### `case-study/` — ICN kaynakları ve örnek veri

| Dosya / klasör | İçerik |
|----------------|--------|
| [`senaryo.md`](../case-study/senaryo.md) | ICN case study metni: roller, T-1/T0/gün sonu/onay iş akışı, authentication modeli, raporlama (Power BI), **Beklenen Çalışma** listesi, paylaşılan belgeler, MVP/ölçeklenebilirlik notu; işverenin mail cevapları (ZZZ cascade, engel listesi, işçi tipi+adet, aylık plan, Plan–Fact–Report, Excel sütunları, fazla mesai) |
| [`mail-sorular-ve-on-plan.md`](../case-study/mail-sorular-ve-on-plan.md) | İşverene gönderilen netleştirme soruları ve modül/akış ön planı (onay talebi) |
| [`README.md`](../case-study/README.md) | Case study çalışma alanı rehberi; klasör yapısı ve kullanım notları |
| [`veri-modeli/veri-sozlugu.md`](../case-study/veri-modeli/veri-sozlugu.md) | Paylaşılan CSV’lerin sütun açıklamaları, grain tanımı, tablolar arası ilişkiler, mail/netleştirme kararlarına referans |
| [`veri-modeli/Lokasyon.csv`](../case-study/veri-modeli/Lokasyon.csv) | Örnek lokasyon (KKK) master verisi |
| [`veri-modeli/Worker.csv`](../case-study/veri-modeli/Worker.csv) | Örnek işçi tipi tanımları |
| [`veri-modeli/Sub_Type.csv`](../case-study/veri-modeli/Sub_Type.csv) | Örnek ToW / SToW / SSToW hiyerarşisi |
| [`veri-modeli/Detay.csv`](../case-study/veri-modeli/Detay.csv) | Örnek ZZZ detay kodları |
| [`veri-modeli/Daily_Plan.csv`](../case-study/veri-modeli/Daily_Plan.csv) | Örnek günlük plan satırları (T-1) |
| [`veri-modeli/Daily_Fact.csv`](../case-study/veri-modeli/Daily_Fact.csv) | Örnek gerçekleşen kayıtları (T0 / gün sonu) |
| [`veri-modeli/Daily_Report.csv`](../case-study/veri-modeli/Daily_Report.csv) | Örnek konsolide rapor satırları (T1) |

### `_bmad-output/planning-artifacts/` — mimari ve ürün planlama

| Dosya / klasör | İçerik |
|----------------|--------|
| [`mimari-neden-belgesi.md`](../_bmad-output/planning-artifacts/mimari-neden-belgesi.md) | **32 mimari karar**: her biri için açıklama, değerlendirilen alternatifler, senaryo/mail bağlantısı, savunma notları; modül envanteri, uçtan uca akış, teknoloji özeti |
| [`architecture/.../ARCHITECTURE-SPINE.md`](../_bmad-output/planning-artifacts/architecture/architecture-Workforce%20Execution%20Platform-2026-07-05/ARCHITECTURE-SPINE.md) | Mimari omurga: AD-1… kararları, sistem diyagramı, modül kuralları, operasyonel grain, teknoloji seed listesi |
| [`architecture/.../.memlog.md`](../_bmad-output/planning-artifacts/architecture/architecture-Workforce%20Execution%20Platform-2026-07-05/.memlog.md) | Mimari oturum çalışma günlüğü (karar süreci notları) |
| [`er-diagram-workforce-execution-platform.md`](../_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md) | ER diyagramı: master ve operasyonel varlıklar, Plan–Fact–Report 1:1:1, kimlik/kapsam, atama ve onay ilişkileri |
| [`openapi/workforce-api.yaml`](../_bmad-output/planning-artifacts/openapi/workforce-api.yaml) | OpenAPI 3 sözleşmesi: auth, master, planlama, saha atama, fact, fazla mesai, onay, rapor, bildirim endpoint’leri; şema ve hata kodları |
| [`ux/ux-design-workforce-execution-platform.md`](../_bmad-output/planning-artifacts/ux/ux-design-workforce-execution-platform.md) | UX tasarımı: rol bazlı ekran akışları (Teknik Ofis, Usta Başı mobil, Şef/PM onay), wireframe mantığı, SignalR etkileşimleri |
| [`prds/.../prd.md`](../_bmad-output/planning-artifacts/prds/prd-workforce-execution-platform-2026-07-05/prd.md) | Ürün gereksinim belgesi (PRD): kullanıcı hikâyeleri, fonksiyonel gereksinimler, kabul ölçütleri, senaryo izlenebilirliği |
| [`prds/.../addendum.md`](../_bmad-output/planning-artifacts/prds/prd-workforce-execution-platform-2026-07-05/addendum.md) | PRD eki: ölçek bağlamı (~5000–7000 saha), on-prem beklentisi, PRD dışı teknik notlar |
| [`prds/.../.memlog.md`](../_bmad-output/planning-artifacts/prds/prd-workforce-execution-platform-2026-07-05/.memlog.md) | PRD hazırlık çalışma günlüğü |
| [`epics.md`](../_bmad-output/planning-artifacts/epics.md) | Epic ve user story kırılımı: modül bazlı teslim sırası, kabul kriterleri, PRD/mimari/UX/OpenAPI izleri |
| [`implementation-readiness-report-2026-07-05.md`](../_bmad-output/planning-artifacts/implementation-readiness-report-2026-07-05.md) | Uygulama hazırlık denetimi: PRD, epic, UX, mimari ve ER hizalama raporu (READY) |

### `_bmad-output/implementation-artifacts/` — sprint ve story kanıtları

| Dosya / klasör | İçerik |
|----------------|--------|
| [`sprint-status.yaml`](../_bmad-output/implementation-artifacts/sprint-status.yaml) | Epic/story durum takibi: backlog → done geçişleri, aktif sprint görünümü |
| [`1-1-aspire-solution-ve-modul-iskeleti.md`](../_bmad-output/implementation-artifacts/1-1-aspire-solution-ve-modul-iskeleti.md) | Story 1.1: Aspire AppHost, solution iskeleti, dokuz modül projeleri — kabul kriterleri ve smoke kanıtı |
| [`1-2-kimlik-varliklari-ve-kapsam-modeli.md`](../_bmad-output/implementation-artifacts/1-2-kimlik-varliklari-ve-kapsam-modeli.md) | Story 1.2: User, Role, UserScope varlıkları; EF migration; dev seed |
| [`1-3-oturum-acma-api-ve-jwt-politikalari.md`](../_bmad-output/implementation-artifacts/1-3-oturum-acma-api-ve-jwt-politikalari.md) | Story 1.3: `POST /api/auth/login`, JWT üretimi, auth endpoint’leri |
| [`1-4-rol-ve-kapsam-yetkilendirme.md`](../_bmad-output/implementation-artifacts/1-4-rol-ve-kapsam-yetkilendirme.md) | Story 1.4: Rol + kapsam policy’leri, `IScopeAuthorizer`, forbidden yanıtları |
| [`deferred-work.md`](../_bmad-output/implementation-artifacts/deferred-work.md) | Code review sonrası ertelenen teknik borç maddeleri (ileriki story’lere not) |

### `docs/` — teslim ve geliştirme bağlamı

| Dosya | İçerik |
|-------|--------|
| [`sunum-cozum-mimarisi.md`](sunum-cozum-mimarisi.md) | **Bu belge** — senaryo Beklenen Çalışma 1–8 özeti, yaklaşım ve varsayımlar |
| [`Workforce Sunum.docx`](Workforce%20Sunum.docx) | Sunum Word taslağı (slayt/PDF üretim kaynağı) |
| [`project-context.md`](project-context.md) | Teknoloji yığını, mimari kurallar ve yerel geliştirme notları (agent/geliştirici bağlamı) |
| [`story-delivery-loop.md`](story-delivery-loop.md) | Story teslim döngüsü: validate, verify, smoke, code review akışı |
| [`story-format.md`](story-format.md) | Story dosyası şablonu ve yazım kuralları |
| [`ai-cozum-altyapisi.md`](ai-cozum-altyapisi.md) | AI destekli geliştirme altyapısı: script’ler, hook’lar, BMAD özelleştirmeleri |
| [`AI_ile_iş_Yürütme_Sorunları.md`](AI_ile_iş_Yürütme_Sorunları.md) | AI ile iş yürütmede karşılaşılan sorunlar ve çözüm notları |

### `src/` — kod tabanı (özet)

| Klasör / proje | İçerik |
|----------------|--------|
| `Workforce.AppHost/` | .NET Aspire 9 — PostgreSQL, Redis, RabbitMQ container’ları; Api, Worker, Web orchestration |
| `Workforce.Api/` | REST API, SignalR hub, JWT middleware, modül endpoint map |
| `Workforce.Worker/` | Arka plan: outbox tüketimi, Daily Report üretimi |
| `Workforce.Web/` | Razor Pages — Teknik Ofis, Saha Şefi, Proje Müdürü arayüzleri |
| `Workforce.Mobile/` | Jetpack Compose Android — Usta Başı mobil uygulaması |
| `Workforce.Composition/` | Modül DI ve servis kayıtları |
| `Workforce.ServiceDefaults/` | Health check, OpenTelemetry, Aspire service defaults |
| `Modules/{Identity,MasterData,Planning,Field,Fact,Overtime,Approval,Reporting,Notification}/` | Her modül: `Domain` → `Application` → `Infrastructure` katmanları |
| `scripts/aspire-dev.ps1` | Yerel geliştirme: preflight, start/stop, connection string ve URL çıktısı |

### `teslim/ICN-Workforce-Execution-Platform/` — mail eki paketi (zip kaynağı)

Tüm yukarıdaki klasörlerin tek zip için toplandığı **teslim paketi**. `bin/`, `obj/`, `.vs/` ve derleme artıkları hariç tutulur.

| Dosya / klasör | İçerik |
|----------------|--------|
| [`README-TESLIM.md`](../teslim/ICN-Workforce-Execution-Platform/README-TESLIM.md) | Paket rehberi: nereden başlanır, klasör özeti, `Workforce.sln` yolu |
| `docs/` | Bu belge dahil `docs/` altındaki tüm dosyaların kopyası |
| `case-study/` | Senaryo, mail soruları, CSV örnek veri — tam kopya |
| `_bmad-output/planning-artifacts/` | Mimari, ER, OpenAPI, UX, PRD, epic, hazırlık raporu — tam kopya |
| `_bmad-output/implementation-artifacts/` | `sprint-status.yaml`, story 1.1–1.4, `deferred-work.md` — tam kopya |
| `src/` | `Workforce.sln`, AppHost, Api, Worker, Web, Mobile, Composition, ServiceDefaults, `Modules/`, `scripts/` — kaynak kod (derleme çıktısı yok) |

Zip: `teslim/ICN-Workforce-Execution-Platform` klasörünü sıkıştırıp mail ekinde gönderin.

---

*Emre Demirci — 6 Temmuz 2026*

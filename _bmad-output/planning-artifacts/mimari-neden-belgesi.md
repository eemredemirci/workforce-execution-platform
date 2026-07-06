---
title: Workforce Execution Platform — Mimari Neden Belgesi
status: complete
created: 2026-07-05
updated: 2026-07-05
audience: case-study reviewers, mülakat, downstream implementation
sources:
  - case-study/senaryo.md
  - case-study/veri-modeli/*.csv
  - case-study/veri-modeli/veri-sozlugu.md
  - mail cevapları (senaryo.md içinde)
related:
  - prds/prd-workforce-execution-platform-2026-07-05/prd.md
  - prds/prd-workforce-execution-platform-2026-07-05/addendum.md
  - architecture/architecture-Workforce Execution Platform-2026-07-05/ARCHITECTURE-SPINE.md
  - er-diagram-workforce-execution-platform.md
  - openapi/workforce-api.yaml
  - ux/ux-design-workforce-execution-platform.md
  - ../../case-study/senaryo.md
  - case-study/README.md
---

# Mimari Neden Belgesi — Workforce Execution Platform

## 0. Belge amacı

Bu belge, ICN case study kapsamındaki **Workforce Execution Platform** için mimari kararların gerekçelerini ve yapısal görünümünü tanımlar. Okuyucu: case study değerlendiricileri, mülakat savunması, implementasyon ekibi. **32 mimari karar** tamamlandı (Bölüm IV).

**Kaynak ayrımı:** Ürün gereksinimleri [`prd.md`](prds/prd-workforce-execution-platform-2026-07-05/prd.md) içindedir; bu belge teknik mimariyi kilitler. Gerekçeler öncelikle `sources` listesindeki senaryo ve CSV’ye dayanır.

**İstemci kilidi:** Web — ASP.NET Core Razor Pages (`Workforce.Web`); mobil — Jetpack Compose (`Workforce.Mobile`); ortak sözleşme — REST + OpenAPI (`Workforce.Api`). Backend domain ve modüller istemci seçiminden bağımsızdır.

**Karar 29–32:** Üretim ortamı ve şirket içi operasyon (güvenlik hijyeni, test, kalite, dağıtım) — **case study MVP teslimi değil**; *ileride şirket içinde* hedef mimari. Zorunlu olmayan maddeler `[ASSUMPTION]` veya MVP dışı olarak işaretlenir.

**Yapı:**
- **Bölüm I** — Modüler monolit diyagram, Identity/JWT, modül envanteri, uçtan uca akış
- **Bölüm II** — Mikroservis alternatif görünüm (seçim değil)
- **Bölüm III** — Karşılaştırma; §3.1 istemci yığını (Razor vs React, Compose vs RN)
- **Bölüm IV** — Karar 1–32 (açıklama, sebep, sınır, mülakat savunması, alternatif)

---

# Bölüm I — Mimari görünüm (seçilen çözüm: modüler monolit)

## 1.1 Genel yapı

```
┌──────────────────────────────────────────────────────────────────────────┐
│                         İSTEMCİLER                                       │
│  ┌─────────────────────┐               ┌─────────────────────┐           │
│  │ ASP.NET Core        │               │ Android Jetpack     │           │
│  │ Razor Pages (web)   │               │ Compose (mobil)     │           │
│  │ (Teknik Ofis,       │               │ (Usta Başı)         │           │
│  │  Saha Şefi, PM      │               │                     │           │
│  │  masaüstü web)      │               │                     │           │
│  └──────────┬──────────┘               └──────────┬──────────┘           │
│             │  HTTPS REST + JWT                   │                      │
│             │  SignalR (canlı bildirim)           │                      │
└─────────────┼─────────────────────────────────────┼──────────────────────┘
              │                                     │
              ▼                                     ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                    Workforce.Api  —  tek deploy birimi                   │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐  │
│  │ GİRİŞ KATMANI                                                      │  │
│  │ JWT doğrulama · rol/policy · lokasyon/bölge/proje kapsam filtresi  │  │
│  └────────────────────────────────────────────────────────────────────┘  │
│                                                                          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐        │
│  │ Master   │ │ Planning │ │ Field    │ │ Fact     │ │ Overtime │        │
│  │ Data     │ │          │ │ (havuz)  │ │          │ │          │        │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘        │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐                                  │
│  │ Approval │ │Reporting │ │ Notify   │                                  │
│  │          │ │ (sorgu)  │ │ SignalR  │                                  │
│  └──────────┘ └──────────┘ └──────────┘                                  │
│                                                                          │
│  Katmanlar (her modülde): Domain → Application → Infrastructure          │
└──────────────────────────────┬───────────────────────────────────────────┘
                               │
         ┌─────────────────────┼─────────────────────┐
         ▼                     ▼                     ▼
   ┌───────────┐        ┌───────────┐        ┌───────────┐
   │PostgreSQL │        │   Redis   │        │ RabbitMQ  │
   │ tek DB    │        │ havuz     │        │ async iş  │
   │ Plan/Fact │        │ sayaçları │        │ kuyruğu   │
   │ /Report   │        │           │        │           │
   └─────▲─────┘        └───────────┘        └─────▲─────┘
         │                                         │
         │         ┌───────────────────────────────┘
         │         │
         │    ┌────┴──────────────────────────────────────────┐
         │    │ Workforce.Worker — ikinci process (aynı repo) │
         │    │ · Daily Report satırı üretimi (T1)            │
         │    │ · KPI hesaplama                               │
         │    │ · E-posta bildirimi (isteğe bağlı)            │
         │    │ · Kuyruk tüketicileri                         │
         │    └───────────────────────────────────────────────┘
         └──────────────────────────────────────────────────────
```

**Deploy birimleri:** 2 process (API + Worker), 1 veritabanı, 1 Redis, 1 RabbitMQ.

---

## 1.2 Giriş katmanı — Identity ve JWT

Tüm istekler modüllere girmeden önce bu katmandan geçer.

```
┌──────────────────────────────────────────────────────────────────────────┐
│                         İSTEMCİ İSTEĞİ                                    │
│   Authorization: Bearer <JWT>                                            │
└──────────────────────────────────┬───────────────────────────────────────┘
                                   ▼
┌──────────────────────────────────────────────────────────────────────────┐
│  ASP.NET Core Middleware pipeline                                        │
│                                                                          │
│  1. HTTPS / CORS                                                         │
│  2. JWT Bearer Authentication  ← token imza ve süre kontrolü             │
│  3. Authorization (Policy)     ← rol + kapsam kontrolü                   │
│  4. Controller / Hub           ← modül endpoint’ine yönlendirme          │
└──────────────────────────────────┬───────────────────────────────────────┘
                                   ▼
┌──────────────────────────────────────────────────────────────────────────┐
│  Identity modülü                                                         │
│                                                                          │
│  POST /api/auth/login                                                    │
│    → kullanıcı adı/şifre doğrula                                         │
│    → JWT üret (içinde: userId, rol, KKK, crewRegionId, projectId)       │
│                                                                          │
│  Tablolar: Users · Roles · UserScopes                                   │
│                                                                          │
│  Roller (senaryo):                                                       │
│    Teknik Ofis Mühendisi  → bölge kapsamı, plan oluşturur               │
│    Usta Başı (Head of Master) → lokasyon (KKK) kapsamı, saha işlemleri  │
│    Saha Şefi (Site Chief) → bölge kapsamı, onay                        │
│    Proje Müdürü (PM)      → proje kapsamı, son onay, fazla mesai, rapor │
└──────────────────────────────────┬───────────────────────────────────────┘
                                   ▼
                    Her modül ICurrentUser ile kapsam filtresi uygular
                    (ör. Usta Başı yalnızca kendi lokasyonundaki işleri görür)
```


| Bileşen               | Görev                               | Teknoloji                                       |
| --------------------- | ----------------------------------- | ----------------------------------------------- |
| Login endpoint        | Kimlik doğrulama, token üretimi     | ASP.NET Core Identity + JWT                     |
| JWT Bearer middleware | Her istekte token doğrulama         | `Microsoft.AspNetCore.Authentication.JwtBearer` |
| Policy handler        | Rol + KKK/bölge/proje kapsamı       | ASP.NET Authorization policies                  |
| `ICurrentUser`        | Modüllere taşınan kullanıcı bağlamı | Application katmanı port                        |


---

## 1.3 Modül envanteri — modüler monolit

Her modül: **sorumluluk · senaryo karşılığı · API · veri · teknoloji**.

### Identity


|                |                                                                                        |
| -------------- | -------------------------------------------------------------------------------------- |
| **Sorumluluk** | Giriş, JWT, rol ve kapsam (lokasyon, bölge, proje)                                     |
| **Senaryo**    | Authentication: her KKK’ya Usta Başı, her bölgeye Teknik Ofis ve Saha Şefi, projeye PM |
| **API**        | `POST /api/auth/login`, `GET /api/auth/me`                                             |
| **Veri**       | `Users`, `Roles`, `UserScopes`                                                         |
| **Teknoloji**  | ASP.NET Identity, EF Core, JWT Bearer                                                  |


### Master Data


|                |                                                                                             |
| -------------- | ------------------------------------------------------------------------------------------- |
| **Sorumluluk** | Tanım verileri; iş kırılımı cascade; Excel import                                           |
| **Senaryo**    | Mail 1 (ToW→SToW→SSToW→ZZZ), mail 4 (aylık plan Excel), mail 7 (Sütun1–24 hariç)            |
| **API**        | `POST /api/master/import`, `GET /api/master/work-types`, `GET /api/master/locations`, …     |
| **Veri**       | `WorkTypeHierarchy`, `Locations`, `WorkerTypes`, `DetailCodes`, `Obstacles`, `MonthlyPlans` |
| **Teknoloji**  | EF Core, Excel parse                                                                        |


### Planning


|                |                                                                                       |
| -------------- | ------------------------------------------------------------------------------------- |
| **Sorumluluk** | Günlük plan oluşturma, yayın, Usta Başı atama                                         |
| **Senaryo**    | T-1: Teknik Ofis plan oluşturur, miktar/adam-gün girer, Usta Başı’na atar             |
| **API**        | `POST /api/daily-plans`, `POST /api/daily-plans/{id}/publish`, `GET /api/daily-plans` |
| **Veri**       | `DailyPlans`, `DailyPlanLines`                                                        |
| **Teknoloji**  | EF Core, MediatR command, FluentValidation                                            |


### Field (saha / havuz)


|                |                                                                         |
| -------------- | ----------------------------------------------------------------------- |
| **Sorumluluk** | İşçi tipi havuzu; atama; allocated kontrolü; canlı havuz ekranı         |
| **Senaryo**    | T0: crew oluşturma; mail 3 (havuz, allocated, tekrar atanamaz)          |
| **API**        | `GET /api/field/pool`, `POST /api/field/assignments`                    |
| **Veri**       | `PlanLineWorkerAssignments` + Redis `pool:{region}:{date}:{workerType}` |
| **Teknoloji**  | Redis atomik artır/azalt, EF Core, SignalR `PoolUpdated`                |


### Fact (gerçekleşen)


|                |                                                                          |
| -------------- | ------------------------------------------------------------------------ |
| **Sorumluluk** | T0’da gerçekleşen kaydı; gün sonu miktar/adam-gün; engel; onaya gönderme |
| **Senaryo**    | Mail 5 (T0’da fact oluşur), mail 2 (engel), gün sonu akışı               |
| **API**        | `PUT /api/facts/{planLineId}`, `POST /api/facts/{planLineId}/submit`     |
| **Veri**       | `DailyFacts` (plan satırı ile 1:1)                                       |
| **Teknoloji**  | EF Core, durum geçişi                                                    |


### Overtime (fazla mesai)


|                |                                                                           |
| -------------- | ------------------------------------------------------------------------- |
| **Sorumluluk** | T0 fazla mesai girişi; Proje Müdürü onayı                                 |
| **Senaryo**    | Mail 8: işçi tipi bazında saat, PM onaylar, raporda overtime man hour     |
| **API**        | `POST /api/overtime-requests`, `POST /api/overtime-requests/{id}/approve` |
| **Veri**       | `OvertimeRequests`                                                        |
| **Teknoloji**  | EF Core, bildirim event                                                   |


### Approval (onay)


|                |                                                                              |
| -------------- | ---------------------------------------------------------------------------- |
| **Sorumluluk** | Saha Şefi ve Proje Müdürü onay/red; onay izi (kim, ne zaman)                 |
| **Senaryo**    | Onay: Usta Başı gönderir → Saha Şefi → Proje Müdürü                          |
| **API**        | `GET /api/approvals/pending`, `POST /api/approvals/{id}/approve`, `…/reject` |
| **Veri**       | Onay durumu `DailyPlanLines` veya `ApprovalRecords`                          |
| **Teknoloji**  | Durum makinesi, EF Core transaction                                          |


### Reporting (raporlama)


|                |                                                                                               |
| -------------- | --------------------------------------------------------------------------------------------- |
| **Sorumluluk** | Proje Müdürü onayı sonrası Daily Report satırı; KPI hesabı                                    |
| **Senaryo**    | Mail 5 (T1 konsolidasyon), raporlama KPI: Plan/Gerçekleşen, Verimlilik, Adam-Gün, Fazla Mesai |
| **API**        | `GET /api/daily-reports` (sorgu API’de; üretim Worker’da)                                     |
| **Veri**       | `DailyReportLines` (plan satırı ile 1:1)                                                      |
| **Teknoloji**  | Worker consumer, EF Core, RabbitMQ kuyruk                                                     |


### Notification (bildirim)


|                |                                                                 |
| -------------- | --------------------------------------------------------------- |
| **Sorumluluk** | Plan atandı, onay bekliyor, havuz değişti, fazla mesai bekliyor |
| **Senaryo**    | T0 mobil bildirim; ön plan modül 8                              |
| **API**        | SignalR hub `/hubs/workforce`; `GET` ile inbox yedek poll       |
| **Veri**       | İsteğe bağlı `Notifications` tablosu                            |
| **Teknoloji**  | SignalR, RabbitMQ, isteğe bağlı SMTP                            |


---

## 1.4 Uçtan uca akış — modüler monolit

```
T-1  Teknik Ofis ──► Planning: plan satırı + publish + HoM atama
                      └──► Notify: "yeni iş atandı"

T0   Usta Başı ────► Field: havuzdan işçi tipi atama (Redis allocated++)
                      Fact: gerçekleşen kaydı açılır (mail 5)
                      Overtime: fazla mesai talebi → PM kuyruğu

Gün  Usta Başı ────► Fact: gerçekleşen miktar/adam-gün, engel, submit
sonu                  └──► Approval: durum = onay bekliyor
                      └──► Notify: Saha Şefi inbox

Onay Saha Şefi ────► Approval: onayla
     Proje Müdürü ─► Approval: son onay
                      └──► Outbox → RabbitMQ → Worker
                      └──► Reporting: Daily Report satırı + KPI
                      └──► Notify: rapor hazır

T1   Proje Müdürü ─► Reporting API: KPI listesi (Power BI bu API’yi tüketebilir)
```

---

# Bölüm II — Alternatif görünüm (mikroservis — case study seçimi değil)

Aynı MVP kapsamı mikroservis ile kurulsaydı yapı aşağıdaki gibi olurdu. Karşılaştırma ve seçim gerekçesi Bölüm III’te.

## 2.1 Genel yapı

```
┌──────────────────────────────────────────────────────────────────────────┐
│  Razor Pages (Teknik Ofis, Şef, PM)   Jetpack Compose (Usta Başı)        │
└────────────────────────────┬─────────────────────────────────────────────┘
                             ▼
                    ┌─────────────────┐
                    │   API Gateway   │  ← JWT doğrulama (veya Identity’ye introspection)
                    │   + isteğe      │
                    │   bağlı BFF     │  ← mobil: plan listesi + havuz tek yanıtta
                    └────────┬────────┘
         ┌───────────────────┼───────────────────┬──────────────────┐
         ▼                   ▼                   ▼                  ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│ Identity    │    │ Master Data │    │ Planning    │    │ Field       │
│ Service     │    │ Service     │    │ Service     │    │ Service     │
│ DB: identity│    │ DB: master  │    │ DB: plans   │    │ DB: assign  │
└─────────────┘    └─────────────┘    └──────┬──────┘    │ Redis: pool │
                                             │           └──────┬──────┘
                              DailyPlanPublished / PlanAssigned │
         ┌───────────────────────────────────┼───────────────────┘
         ▼                   ▼               ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│ Fact        │    │ Overtime    │    │ Approval    │
│ Service     │    │ Service     │    │ Service     │
│ DB: facts   │    │ DB: overtime│    │ DB: approval│
└──────┬──────┘    └─────────────┘    └──────┬──────┘
       │                                      │ PlanFullyApproved
       └──────────────────┬───────────────────┘
                          ▼
                 ┌─────────────────┐
                 │ Reporting       │
                 │ Service         │
                 │ DB: reports     │
                 │ (+ read model)  │
                 └────────┬────────┘
                          │
┌─────────────┐           │
│ Notification│◄──────────┴── tüm servisler RabbitMQ/Kafka event publish
│ Service     │
│ SignalR hub │
└─────────────┘

Ortak: RabbitMQ/Kafka · OpenTelemetry · merkezi log · K8s veya container orchestration
```

**Deploy birimleri:** 9 servis + gateway (+ BFF) + message bus + 9 veritabanı (veya şema) + Redis.

---

## 2.2 Giriş katmanı — mikroservis

```
İstemci → API Gateway
            │
            ├─ /api/auth/*     → Identity Service (login, token üretimi)
            │
            └─ /api/**         → Gateway JWT doğrular (public key / Identity introspection)
                                 → ilgili servise route eder
                                 → servis kendi içinde kapsam kontrolü (defense in depth)

Identity Service:
  · Users, Roles, Scopes (KKK, crewRegion, project)
  · JWT üretir; diğer servisler yalnızca doğrular
  · Servisler arası çağrı: mTLS veya service account token (ek karmaşıklık)
```

---

## 2.3 Servis envanteri — mikroservis

### Identity Service


|                       |                                                     |
| --------------------- | --------------------------------------------------- |
| **Sorumluluk**        | Kullanıcı, rol, kapsam, JWT üretimi                 |
| **DB**                | `users`, `roles`, `user_scopes`                     |
| **API**               | `POST /auth/login`, `GET /auth/me`                  |
| **Diğer servislerle** | Tüm servisler JWT claim’lerini okur; merkezi kimlik |


### Master Data Service


|                       |                                                                        |
| --------------------- | ---------------------------------------------------------------------- |
| **Sorumluluk**        | ToW cascade, lokasyon, işçi tipi, engel, aylık plan import             |
| **DB**                | Master tablolar                                                        |
| **API**               | `GET /work-types`, `POST /import`                                      |
| **Diğer servislerle** | Planning ve Field master veriyi HTTP veya önbellekli replika ile çeker |


### Planning Service


|                       |                                                          |
| --------------------- | -------------------------------------------------------- |
| **Sorumluluk**        | Günlük plan CRUD, yayın, HoM atama                       |
| **DB**                | `daily_plan_lines`                                       |
| **Event**             | `DailyPlanPublished`, `PlanAssignedToHoM`                |
| **Diğer servislerle** | Fact Service T0’da fact açar; Notification bilgilendirir |


### Field Service


|                       |                                                                    |
| --------------------- | ------------------------------------------------------------------ |
| **Sorumluluk**        | Havuz, atama, allocated                                            |
| **DB**                | `assignments` + Redis                                              |
| **Event**             | `WorkersAllocated`, `PoolUpdated`                                  |
| **Diğer servislerle** | Planning’den planLineId; Fact ile atama bilgisi senkron veya event |


### Fact Service


|                       |                                                  |
| --------------------- | ------------------------------------------------ |
| **Sorumluluk**        | Gerçekleşen kaydı, gün sonu girişi, submit       |
| **DB**                | `daily_facts`                                    |
| **Event**             | `FactSubmitted`                                  |
| **Diğer servislerle** | Planning’den plan referansı; Approval tetiklenir |


### Overtime Service


|                       |                                         |
| --------------------- | --------------------------------------- |
| **Sorumluluk**        | Fazla mesai talebi ve PM onayı          |
| **DB**                | `overtime_requests`                     |
| **Event**             | `OvertimeRequested`, `OvertimeApproved` |
| **Diğer servislerle** | Reporting read model günceller          |


### Approval Service


|                       |                                                                    |
| --------------------- | ------------------------------------------------------------------ |
| **Sorumluluk**        | Saha Şefi / PM onay zinciri                                        |
| **DB**                | `approval_state`                                                   |
| **Event**             | `PlanFullyApproved`, `Rejected`                                    |
| **Diğer servislerle** | Onay ekranı için BFF: Planning + Fact + Field verisini birleştirir |


### Reporting Service


|                       |                                                               |
| --------------------- | ------------------------------------------------------------- |
| **Sorumluluk**        | Daily Report + KPI                                            |
| **DB**                | `daily_report_lines` + event’lerle beslenen read model        |
| **Event tüketir**     | `PlanFullyApproved`, `OvertimeApproved`                       |
| **Diğer servislerle** | Tüm operasyonel servislerden veri (event veya REST aggregate) |


### Notification Service


|                       |                                                  |
| --------------------- | ------------------------------------------------ |
| **Sorumluluk**        | SignalR, e-posta, push                           |
| **Event tüketir**     | Tüm domain event’leri                            |
| **Diğer servislerle** | Üretici servisler bus’a yazar; bu servis tüketir |


### Ek bileşenler (monolitte yok)


| Bileşen               | Neden gerekli                                            |
| --------------------- | -------------------------------------------------------- |
| API Gateway           | Tek giriş, routing, auth                                 |
| BFF                   | Mobil ekranlar için çoklu servis birleştirme             |
| Message bus           | Servisler arası event                                    |
| Outbox (her serviste) | DB + event atomik yazımı                                 |
| Read model / Saga     | Onay ekranı ve rapor için çapraz servis veri birleştirme |
| Dağıtık izleme        | Hata ayıklama                                            |


---

## 2.4 Uçtan uca akış — mikroservis

```
T-1  Planning Svc: publish → event DailyPlanPublished
                      → Notification Svc: HoM’a bildirim
                      → (Fact Svc henüz fact açmaz; T0’da PlanAssignedToHoM ile açar)

T0   Field Svc: allocate → Redis + assignments DB
                      → event WorkersAllocated
     Fact Svc: PlanAssignedToHoM / ilk saha aksiyonu → fact kaydı
     Overtime Svc: talep → event → PM inbox (Notification)

Gün  Fact Svc: submit → event FactSubmitted → Approval Svc
sonu

Onay Approval Svc: Şef onay → PM onay → event PlanFullyApproved
                      → Reporting Svc: rapor satırı + KPI (read model veya çoklu REST çağrısı)
                      → Notification Svc

T1   Reporting Svc API → PM / Power BI
```

---

# Bölüm III — Karşılaştırma özeti


| Kriter                 | Modüler monolit (seçilen)                    | Mikroservis (alternatif)                  |
| ---------------------- | -------------------------------------------- | ----------------------------------------- |
| Deploy sayısı          | 2 process (API + Worker)                     | 9+ servis + gateway + BFF                 |
| Veritabanı             | 1 PostgreSQL; FK; tek transaction            | 9 DB/şema; çapraz join yok                |
| Plan–Fact–Report 1:1   | Doğal FK, tek şema                           | Correlation ID + event sync               |
| Havuz allocated kuralı | Redis + EF, tek kod yolu                     | Field Svc; diğerleri event ile            |
| Onay ekranı verisi     | Tek DB join                                  | BFF veya read model projeksiyonu          |
| T0 fact oluşumu        | Fact modülü, plan satırına bağlı             | Fact Svc, Planning event’i dinler         |
| Kimlik                 | Identity modülü, JWT middleware              | Identity Svc + gateway auth               |
| Canlı havuz            | SignalR + poll, tek hub                      | Notification Svc + Field event            |
| Rapor üretimi          | Worker, aynı DB’den okur                     | Reporting Svc, aggregate veya read model  |
| Case study teslimi     | Mimari + ER + API tutarlı                    | Aynı teslim + dağıtım/entegrasyon belgesi |
| Senaryo ile uyum       | Tek platform tanımına doğrudan uygun         | Metinde ayrı ekip/servis tanımı yok       |
| Gelecek genişleme      | Modül sınırından servise çıkarma (Strangler) | Baştan dağıtık; organizasyon gerekir      |


## 3.1 İstemci yığını — kilit seçimler

**Önemli:** Web veya mobil teknolojisi değişse bile **`Workforce.Api` (domain, PostgreSQL, modüller) aynı kalır**. Değişen yalnızca istemci projeleri ve onların `Workforce.Api` REST endpoint’lerine nasıl bağlandığıdır.

| Katman | Seçim | Proje |
|--------|-------|-------|
| Masaüstü web | ASP.NET Core **Razor Pages** (multi-page) | `Workforce.Web` |
| Saha mobil | **Jetpack Compose** (Android native) | `Workforce.Mobile` (Android) |
| Ortak sözleşme | **REST + OpenAPI 3** | `Workforce.Api` |

### Web: Razor Pages mi, React mi?

Senaryo web ekranları: günlük plan formu (cascade), onay listesi/detay, rapor listesi — **form + liste + onay**. KPI grafikleri Power BI’da; web’de ağır SPA veya özel veri görselleştirme yok.


| Kriter | Razor Pages (seçilen) | React |
|--------|----------------------|-------|
| Ekran tipi | Sunucu HTML, form post, model binding | Tarayıcıda JS; API’den JSON çekip UI çizersin |
| Backend uyumu | Aynı solution, C# | Backend .NET kalır; web ayrı JS/TS stack |
| İlk yükleme | Hafif HTML | JS bundle + hydrate |
| Case study anlatısı | Katmanlı .NET + REST + web UI | .NET backend + React frontend (ek gerekçe) |
| Canlı havuz | Web’de gerekmez (saha mobilde) | Aynı |


**Sonuç:** Bu proje için **Razor Pages** — Karar 23.

### Mobil: Compose mi, React Native / Flutter mi?

Senaryoda **web ve mobil farklı roller ve farklı ekranlar** (Teknik Ofis planı web’de; Usta Başı işleri mobilde). “Tek codebase” ile paylaşılan çoğunlukla API client ve validasyon; UI’nin büyük kısmı zaten ayrı.


| Kriter | Compose (seçilen) | React Native (+ Web) | Flutter |
|--------|-------------------|----------------------|---------|
| Hedef | Android (senaryo) | Android + isteğe bağlı iOS/web | Android + web + iOS |
| Saha ekranları | Native Material, FCM doğrudan | RN native view + JS runtime | Dart, tek UI modeli |
| Web plan formu | Ayrı Razor projesi | RN Web ile aynı repo (masaüstü için ek iş) | Web hedefi var |
| iOS sonradan | Yeni stack veya geçiş | Mobil kod taşınır | Mobil kod taşınır |


**Sonuç:** Android tek mobil hedef, web ayrı Razor — **Compose** — Karar 24. RN/Flutter, iOS veya tek frontend dili öncelik olursa alternatif.

### SignalR — frontend seçimi değil

SignalR **backend** özelliğidir (`Workforce.Api` içinde hub). Havuz ve onay inbox’ında anlık güncelleme için kullanılır (Karar 21–22). İstemci hangi teknoloji olursa olsun hub’a bağlanır: Razor’da `@microsoft/signalr`, Compose’da Java/Kotlin client. Frontend framework seçiminin gerekçesi değildir.

---

# Bölüm IV — Karar listesi ve gerekçeler

## Karar listesi (tam)

Liste **mimari stil → desenler → veri → mesajlaşma → istemci → güvenlik ve dağıtım → şirket içi operasyon (ileride)** sırasındadır.

### A — Mimari stil ve yapı


| #   | Karar                                                                   | Durum     |
| --- | ----------------------------------------------------------------------- | --------- |
| 1   | Modüler monolit                                                         | ✅ Yazıldı |
| 2   | İşlevsel modül sınırları (Planlama, Saha, Gerçekleşen, Onay, Raporlama) | ✅ Yazıldı |
| 3   | Clean Architecture katmanlaması                                         | ✅ Yazıldı |
| 4   | Backend platformu: .NET 10 LTS                                          | ✅ Yazıldı |
| 5   | İki çalışma zamanı: API Host ve Worker Host (aynı codebase)             | ✅ Yazıldı |


### B — Uygulama desenleri


| #   | Karar                                                           | Durum    |
| --- | --------------------------------------------------------------- | -------- |
| 6   | CQRS — komut ve sorgu ayrımı                                    | ✅ Yazıldı |
| 7   | Taktik Domain-Driven Design (DDD)                               | ✅ Yazıldı |
| 8   | Event-driven entegrasyon (domain events + asenkron tüketiciler) | ✅ Yazıldı |
| 9   | Repository ve Unit of Work                                      | ✅ Yazıldı |
| 10  | Onay akışı için durum makinesi                                  | ✅ Yazıldı |
| 11  | Outbox deseni (güvenilir yan etki yayını)                       | ✅ Yazıldı |


### C — Veri ve iş modeli


| #   | Karar                                                            | Durum    |
| --- | ---------------------------------------------------------------- | -------- |
| 12  | PostgreSQL ilişkisel veritabanı                                  | ✅ Yazıldı |
| 13  | Entity Framework Core ORM                                        | ✅ Yazıldı |
| 14  | Günlük plan satırı grain: Plan — Gerçekleşen — Rapor 1:1         | ✅ Yazıldı |
| 15  | T-1 / T0 / T1 zaman modeli                                       | ✅ Yazıldı |
| 16  | İşçi atama modeli: işçi tipi + adet havuzu (isimli personel yok) | ✅ Yazıldı |
| 17  | İyimser eşzamanlılık (RowVersion)                                | ✅ Yazıldı |
| 18  | Tanım ve aylık plan verisinin Excel’den içe aktarılması          | ✅ Yazıldı |


### D — Önbellek, kuyruk ve canlı güncelleme


| #   | Karar                                                          | Durum    |
| --- | -------------------------------------------------------------- | -------- |
| 19  | Redis ile işçi havuzu sayaçları ve atomik atama                | ✅ Yazıldı |
| 20  | RabbitMQ ile asenkron iş kuyruğu                               | ✅ Yazıldı |
| 21  | SignalR ile sunucudan istemciye anlık bildirim                 | ✅ Yazıldı |
| 22  | Havuz ve onay ekranlarında periyodik sorgulama + push birlikte | ✅ Yazıldı |


### E — İstemci ve API


| #   | Karar                                       | Durum    |
| --- | ------------------------------------------- | -------- |
| 23  | Masaüstü web: ASP.NET Core Razor Pages (multi-page) | ✅ Yazıldı |
| 24  | Saha mobil arayüzü: Android Jetpack Compose | ✅ Yazıldı |
| 25  | REST API ve OpenAPI sözleşmesi              | ✅ Yazıldı |


### F — Güvenlik ve dağıtım


| #   | Karar                                                                    | Durum    |
| --- | ------------------------------------------------------------------------ | -------- |
| 26  | JWT ve rol bazlı yetkilendirme                                           | ✅ Yazıldı |
| 27  | Kapalı şantiye ağı: sürekli bağlantı; çevrimdışı öncelikli tasarım değil | ✅ Yazıldı |
| 28  | Geliştirme orchestration: .NET Aspire AppHost | ✅ Yazıldı |


### G — Şirket içi operasyon (ileride; MVP teslimi değil)


| #   | Karar | Durum    |
| --- | ----- | -------- |
| 29  | Üretim güvenlik hijyeni (JWT ötesi) | ✅ Yazıldı |
| 30  | Test stratejisi | ✅ Yazıldı |
| 31  | Kod kalitesi: SonarQube Server (on-prem) | ✅ Yazıldı |
| 32  | Şirket içi dağıtım ve DevOps | ✅ Yazıldı |


**Toplam: 32 ana mimari karar.**

---

## Karar 1 — Modüler monolit

**Açıklama:** Platform tek backend uygulaması olarak geliştirilir ve deploy edilir. Planlama, saha, gerçekleşen, onay ve raporlama aynı uygulama içinde modüllere ayrılır; ayrı deploy edilen mikroservis yoktur.

**Sebepler:**

- Senaryo, günlük planlama → saha → gerçekleşen → onay → raporlama akışının **tek platformda** yönetilmesini ister.
- Mail 5 ve CSV’ler: plan (T-1), gerçekleşen (T0, atanan plandan), rapor (T1) **aynı iş satırı** üzerinde; bu zincir tek ürün akışıdır.
- Mail 3: havuzdan atanan işçi tipi başka Usta Başı’na verilemez — plan, havuz ve saha kuralları birbirine bağlıdır.
- Senaryo notu: MVP + **gelecekte genişletilebilir** mimari. Modüler monolit bunu modül sınırları ve çıkarma noktalarıyla karşılar; erken servis bölünmesi şart değildir.

**Mülakatta savunma:** *“Çekirdek operasyonu modüler monolit olarak tasarladım; plan–gerçekleşen–onay–rapor aynı iş satırı yaşam döngüsü. Modül sınırları net; yoğun veya bağımsız büyüyecek parçalar için çıkarma noktalarını şimdiden tanımladım. Genişletilebilir mimari, baştan mikroservis demek değil.”*

**Yoğun trafikli parçalar — şimdiden mikroservis mi?**

Case study kapsamında çekirdek akış servislere bölünmez. Yoğunluk, ayrı servis yerine doğru teknik seçimle çözülür:

| Parça | Yoğunluk | Şimdi mikroservis? | Karar |
|--------|----------|-------------------|--------|
| Field (işçi havuzu) | Yüksek — çok Usta Başı aynı havuza bakar | Hayır | **Redis + atomik atama** (monolit içinde) |
| Planning + Fact + Approval | Orta — aynı gün, aynı satır | Hayır | Tek transaction sınırı; bölünürse dağıtık monolit |
| Reporting | Düşük yazma; okuma/Power BI artabilir | Hayır (şimdi) | Monolit içinde **Worker**; **ilk çıkarılabilir modül** |
| Notification | Orta push trafiği | Hayır (şimdi) | SignalR hub monolit içinde; ikinci çıkarma adayı |
| Identity | Düşük | Hayır | Modül yeter; erken ayırmak tüm sistemi zorlaştırır |
| Master Data | Düşük | Hayır | Nadiren değişir; önbellek yeter |

**Şimdi monolit içinde yapılanlar (ölçek için):** Redis havuz · Worker ile async rapor · modüller arası domain event + outbox (ileride Strangler’a hazırlık).

**Şimdi yapılmayanlar:** Planning / Field / Approval’ı “trafik için” ayırmak — domain parçalanır, ölçek kazancı getirmez.

**Alternatif:** Mikroservis — Bölüm II’deki 9 servisli yapı.

**Alternatif neden seçilmedi:** Mikroservis, bağımsız ekip ve bağımsız ölçek ihtiyacı net olduğunda doğru seçimdir. Senaryo ayrı ekip veya servis sahipliği tanımlamaz; aynı işi daha fazla deploy ve entegrasyon bileşeniyle çözer. Çekirdeği bölmek yerine havuz için Redis, rapor için Worker kullanılır; Reporting ve Notification modül sınırında tutulup gerektiğinde servise çıkarılır.

**Alternatif seçilmesi için sebepler — ölçümle ne zaman anlaşılır?**

7.000 kayıtlı kullanıcı veya ~1.000 eşzamanlı oturum tek başına mikroservis gerektirmez; önce monolitin **nerede** daraldığı ölçülür. Mikroservise geçiş kararı “kullanıcı sayısı” değil, **ölçülen dar boğaz + organizasyon ihtiyacı** ile verilir.

#### İzleme yapısı (monolit backend)

| Katman | Araç (örnek) | Ne izlenir |
|--------|----------------|------------|
| Uygulama (API + Worker) | **OpenTelemetry** + **Application Insights** veya **Prometheus** | İstek süresi, hata oranı, endpoint bazlı gecikme |
| Görselleştirme | **Grafana** veya Application Insights panosu | Dashboard, alarm, trend |
| Altyapı | **node_exporter** / sunucu metrikleri | CPU, RAM, disk I/O, ağ |
| Veritabanı | **pg_stat_statements** (PostgreSQL) | Yavaş sorgular, lock bekleme, bağlantı sayısı |
| Önbellek | **Redis INFO** / Redis exporter | Bellek, komut/saniye, gecikme |
| Kuyruk | **RabbitMQ management** | Kuyruk derinliği, tüketim gecikmesi |

Her HTTP isteği ve Worker işi `traceId` ile işaretlenir; Teknik Ofis plan yayınlama ile Usta Başı havuz sorgusu aynı trace’de modül bazlı süre görülür.

#### Takip edilecek somut metrikler ve örnek eşikler

Eşikler ortama göre ayarlanır; aşağıdakiler **alarm tetikleme örneği**dir — üretimde önce 1–2 hafta baseline (normal değer) toplanır, sonra eşik baseline’ın üstüne konur.

| Metrik | Nereden | Örnek eşik (alarm) | Dar boğaz ne diyor? |
|--------|---------|-------------------|---------------------|
| **p95 API yanıt süresi** | APM / OpenTelemetry | > 500 ms (havuz/okuma), > 2 s (yazma) | API process veya DB yavaş |
| **p99 API yanıt süresi** | Aynı | > 3 s | Ciddi gecikme; modül bazlı trace açılır |
| **HTTP 5xx oranı** | API log / APM | > %1, 5 dk üst üste | Uygulama veya DB hatası |
| **CPU kullanımı** (API host) | Sunucu metrik | > %75, 15 dk | Dikey ölçek veya yatay replica |
| **CPU kullanımı** (Worker host) | Sunucu metrik | > %75 sürekli | Worker replica artır |
| **API thread pool kuyruğu** | .NET counters | Kuyruk > 0 sürekli | İstek birikiyor; ölçek gerek |
| **PostgreSQL aktif bağlantı** | pg_stat_activity | > max_connections’ın %80’i | Connection pool veya DB ölçek |
| **PostgreSQL slow query** | pg_stat_statements | Ortalama > 200 ms, sık tekrar | İndeks / sorgu optimizasyonu |
| **DB lock wait süresi** | PostgreSQL | > 100 ms ortalama | Transaction çakışması; monolit içi kural |
| **Redis gecikme p99** | Redis exporter | > 5 ms | Ağ veya Redis kapasitesi |
| **RabbitMQ kuyruk derinliği** | RabbitMQ | > 1000 mesaj, 10 dk | Worker yetmiyor; Worker ölçekle |
| **SignalR bağlı istemci** | Uygulama metrik | Planlanan kapasiteye yakın | Hub ölçek / backplane (Redis) |

#### Dar boğazı somut bulma yöntemi (adım adım)

1. **Alarm:** p95 gecikme veya 5xx eşiği aşılır (Grafana / Application Insights).
2. **Trace:** Yavaş isteğin `traceId`’si açılır → süre hangi span’de: `Planning`, `Field`, `PostgreSQL`, `Redis`?
3. **Modül payı:** Endpoint etiketi `GET /api/field/pool` toplam gecikmenin %60’ı ise → Field + Redis incelenir; `POST /api/approvals` ise → Approval + DB.
4. **DB doğrulama:** Aynı dakikada `pg_stat_statements` → en pahalı 5 sorgu listelenir.
5. **Karar ağacı:**

```
p95 yüksek + CPU düşük + DB slow query yüksek
  → Mikroservis DEĞİL: indeks, sorgu, read replica

p95 yüksek + CPU yüksek + DB normal
  → Mikroservis DEĞİL (önce): API yatay ölçek (2+ instance), load balancer

p95 yüksek yalnızca Reporting/Worker endpoint’lerinde
  → Reporting modülünü Worker’da izole ölçekle; gerekirse Reporting servise çıkar (Strangler)

p95 yüksek + Field havuz + Redis normal + CPU normal
  → Poll sıklığı / SignalR; gerekirse Redis cluster

Ekip bağımsız deploy istiyor + metrikler modül bazında ayrışmış + ölçek ihtiyacı modül bazında
  → Mikroservis adayı (Reporting, Notification önce)
```

#### Örnek senaryo: ~1.000 eşzamanlı Usta Başı, havuz ekranı

- **Beklenen yük:** ~1.000 istemci, ~1 sn poll → saniyede ~1.000 `GET /api/field/pool` (cache’li, hafif sorgu).
- **İzleme:** `field.pool.get` için RPS, p95, Redis hit oranı.
- **Eşik aşılırsa:** Önce Redis ve API instance sayısı artırılır; PostgreSQL’e her poll’da ağır join gitmediği doğrulanır.
- **Mikroservis gerekir mi?** Hayır — ölçüm “Field API + Redis” gösterirse çözüm ölçekleme ve önbellektir; Planning/Approval’ı servise bölmek bu yükü çözmez.

#### Power BI / veri ambarı / büyük SQL — mikroservis şart mı?

Hayır, otomatik değil. Senaryo: operasyonel veri PostgreSQL’de; Power BI raporları **REST API veya read replica / veri ambarına** ETL ile gider.

| Durum | Ölçüm | İlk adım | Mikroservis ne zaman? |
|--------|--------|----------|------------------------|
| PM ekranı yavaş | Reporting query p95 yüksek | Worker async, indeks, materialized view | Reporting modülü ayrı servis + read DB |
| Power BI doğrudan OLTP DB’ye bağlanıyor | DB CPU rapor saatlerinde %90 | **Read replica** veya ETL → warehouse | Analytics servisi (OLTP’den ayrı) |
| Milyonlarca satır tarihsel arşiv | OLTP tabloları şişkin | Eski veriyi arşiv DB / warehouse taşı | Reporting/Analytics servisi |

Operasyonel monolit kalır; **analitik yük OLTP’den fiziksel olarak ayrılır** — bu mikroservis değil, veri katmanı ayrımıdır. Mikroservis, bu ayrımı deploy ve ekip sınırıyla tamamlamak istendiğinde devreye girer.

#### Özet: mikroservise ne zaman dönülür?

Ölçüm + organizasyon birlikte:

1. **Modül bazlı metrik** (Reporting, Field, …) sürekli farklı ölçek ihtiyacı gösteriyor.
2. **Bağımsız ekip** o modülü ayrı release etmek istiyor.
3. **Monolit içi optimizasyon** (ölçek, cache, replica, Worker) tükendi — trace hâlâ tek modülde dar boğaz.
4. **Çıkarma adayı:** Reporting → Notification → (çekirdek dokunulmaz: Planning, Field, Approval).

**Mülakatta savunma:** *“1.000 eşzamanlı kullanıcıda önce Redis ve API ölçeği yeter; mikroservise geçişi kullanıcı sayısına değil Grafana’daki p95, DB slow query ve modül trace’ine bağlarım. Power BI yükünü OLTP’den replica veya warehouse ile ayırırım; bu operasyonel monoliti bozmaz.”*

---

## Karar 2 — Clean Architecture katmanlaması

**Açıklama:** Kod **Domain → Application → Infrastructure → Api** katmanlarına ayrılır. İş kuralları framework veya veritabanına bağımlı değildir.

**Sebepler:**

- Case study çıktıları arasında **katmanlı mimari** açıkça istenir.
- Senaryo ve maillerde kurallar çoklu kanaldan (masaüstü Teknik Ofis, mobil Usta Başı, onay ekranları) aynı REST API üzerinden çalışır; kurallar tek yerde olmalıdır: cascade iş kırılımı (mail 1), engel zorunluluğu (mail 2), havuz kuralı (mail 3), fazla mesai onayı (mail 8), onay sırası Saha Şefi → Proje Müdürü.
- KPI ve Daily Report üretimi senaryoda tanımlı; hesaplama sunum katmanında değil domain/application’da yaşar.

**Mülakatta savunma:** *“Katmanlı mimari beklentisini Clean Architecture ile somutlaştırdım: iş kuralları merkezde, REST ve bildirim aynı use case’leri çağırıyor. Controller’a kural yazmadım; böylece masaüstü ve mobil aynı davranışı garanti eder.”*

**Alternatif:** Klasik üç katmanlı mimari (Controller → Service → Repository).

**Alternatif neden seçilmedi:** Üç katman da ‘katmanlı’ sayılır; ancak kurallar service sınıflarında veri erişimiyle karışır. Clean Architecture, günlük plan satırı ve onay durumu gibi domain kavramlarını merkeze alır; case study tesliminde iş mantığı–altyapı ayrımı daha net görünür.

---

## Karar 3 — Backend platformu: .NET 10 LTS

**Açıklama:** Sunucu tarafı **.NET 10 LTS** ile yazılır. REST API, iş kuralları, veritabanı erişimi ve kimlik doğrulama bu platformdadır.

**Sebepler:**

- Case study teknoloji yığınını ve **gerekçesini** tablo halinde ister.
- CSV’ler ve senaryo ilişkisel veri modeli tanımlar (plan, gerçekleşen, rapor, master tablolar); Entity Framework Core bu model için olgun ORM sağlar.
- REST API zorunlu teslim maddesi; ASP.NET Core OpenAPI ve middleware desteği sunar.
- Roller ve kapsam (lokasyon, bölge, proje) sunucuda kontrol edilir; ASP.NET Core kimlik ve yetkilendirme standart uygular.
- LTS = kurumsal destek ve güvenlik güncellemeleri için net taahhüt.
- Senaryo Power BI’dan bahseder; REST API bu entegrasyonun doğal tüketim noktasıdır.

**Mülakatta savunma:** *“.NET 10 LTS’yi üretim yığını olarak seçtim: ilişkisel model, REST teslimi, rol bazlı yetki ve kurumsal destek penceresi tek ekosistemde. Spring de geçerli bir alternatif; bu projede .NET daha birebir oturuyor.”*

**Alternatif:** Java Spring Boot veya Node.js (NestJS).

**Alternatif neden seçilmedi:** Spring Boot aynı gereksinimleri karşılayabilir; geçerli alternatiftir. .NET 10 LTS; ilişkisel model, REST API, rol bazlı yetkilendirme ve LTS desteğini tek runtime’da topladığı için seçilmiştir. Diğer platformlar yanlış değil; bu proje profiline uygun üretim tercihidir.

---

## Karar 4 — İşlevsel modül sınırları

**Açıklama:** Monolit içinde kod, senaryodaki iş yeteneklerine göre ayrı modüllere bölünür: Identity, Master Data, Planning, Field, Fact, Overtime, Approval, Reporting, Notification. Her modül kendi use case’lerini ve veri sorumluluğunu taşır; modüller arası geçiş application arayüzleri ve domain event’lerle yapılır.

**Sebepler:**

- Senaryo ön planında 9 modül listelenir (yetkilendirme, tanım verileri, günlük planlama, saha yürütme, gün sonu gerçekleşen, onay, raporlama, bildirim, offline tasarım); modül sınırları bu listeyle örtüşür.
- Her rol farklı modüle girer: Teknik Ofis → Planning; Usta Başı → Field + Fact; Saha Şefi / Proje Müdürü → Approval; rapor tüketimi → Reporting.
- Mail 5: plan, gerçekleşen ve rapor aynı iş satırında birleşir; modüller bu satır etrafında organize olur ama her biri tek sorumluluk taşır (plan yazmaz Fact modülü, havuz yönetmez Planning).
- Karar 1’deki çıkarma noktaları modül sınırlarına dayanır: Reporting ve Notification gevşek bağlı; Planning–Field–Approval sıkı bağlı kalır.

**Modül–sorumluluk özeti:**

| Modül | Sahiplik |
|--------|----------|
| Identity | Giriş, JWT, rol, kapsam |
| Master Data | ToW cascade, lokasyon, işçi tipi, engel, Excel import |
| Planning | T-1 günlük plan, yayın, Usta Başı atama |
| Field | T0 havuz, işçi tipi atama, allocated |
| Fact | T0/gün sonu gerçekleşen, engel, submit |
| Overtime | T0 fazla mesai, Proje Müdürü onayı |
| Approval | Saha Şefi → Proje Müdürü onay zinciri |
| Reporting | T1 Daily Report + KPI |
| Notification | Bildirim, SignalR |

**Mülakatta savunma:** *“Monolit dedim ama modülsüz tek blob değil. Senaryodaki 9 yetenek ayrı modül; sıkı bağlı olanlar (plan–saha–onay) birlikte, gevşek bağlı olanlar (rapor, bildirim) ileride ayrılabilecek sınırda tutuldu.”*

**Alternatif:** Tek büyük “WorkforceService” — tüm iş kuralları tek namespace veya god-class içinde.

**Alternatif neden seçilmedi:** Senaryo modüler ürün tanımlar; tek sınıfta toplamak modül haritasını belgeleyemez, test ve sahiplik zorlaşır. Ayrı mikroservis da değil — modül sınırı kod ve namespace düzeyinde, deploy tek birimde kalır.

---

## Karar 5 — İki çalışma zamanı: API Host ve Worker Host

**Açıklama:** Aynı codebase içinde iki process çalışır: **Workforce.Api** (senkron HTTP, SignalR) ve **Workforce.Worker** (arka plan işleri). İkisi aynı PostgreSQL ve aynı application katmanını paylaşır; ayrı mikroservis değildir.

**Sebepler:**

- Senaryo ve mail 5: onaylanan kayıtlar **otomatik** Daily Report’ta konsolide edilir; KPI hesabı (Plan/Gerçekleşen, Verimlilik, Adam-Gün, Fazla Mesai) rapor üretiminin parçasıdır — bu iş kullanıcı isteğini bekletmemeli.
- Proje Müdürü son onayı verdiğinde API hızlı yanıt döner; rapor satırı üretimi Worker’a devredilir.
- Saha tarafı (havuz, atama, gerçekleşen girişi) gün içinde sürekli API trafiği üretir; ağır rapor işi aynı process’te API thread’lerini tıkamamalı.
- Worker, RabbitMQ kuyruğundan mesaj tüketir; API ile Worker arasında outbox ile güvenilir iletim sağlanır.

**Api vs Worker ayrımı:**

| Process | Yaptığı iş | Örnek |
|---------|------------|--------|
| **Api** | Kullanıcı istekleri, anlık yanıt | Plan yayınla, havuzdan ata, onayla, havuz sorgula |
| **Worker** | Arka plan, async | Daily Report satırı + KPI, e-posta bildirimi |

**Mülakatta savunma:** *“İki process var ama bu mikroservis değil — aynı repo, aynı veritabanı, aynı domain. API saha operasyonuna odaklı; rapor üretimi onay sonrası Worker’da async. Kullanıcı onayda beklemiyor.”*

**Alternatif:** Her şey tek API process içinde — rapor üretimi onay endpoint’inde senkron çalışır.

**Alternatif neden seçilmedi:** Proje Müdürü onay isteği rapor hesabı bitene kadar bekler; gün sonu yoğunluğunda API yanıt süreleri uzar. Worker ayrımı senaryodaki “otomatik konsolidasyon”u performans riski olmadan karşılar. Tam mikroservis Reporting ise gereksiz dağıtım karmaşıklığı getirir.

---

## Karar 6 — CQRS (komut ve sorgu ayrımı)

**Açıklama:** Application katmanında yazma işlemleri **Command**, okuma işlemleri **Query** olarak ayrılır; MediatR ile her biri tek bir handler’a gider. Tam event sourcing veya ayrı read veritabanı yoktur — hafif (taktik) CQRS.

**Sebepler:**

- Senaryoda net use case’ler vardır; her biri tek handler ile modellenir:
  - **Command:** `PublishDailyPlan`, `AssignWorkerTypes`, `SubmitFact`, `ApproveBySiteChief`, `ApproveByProjectManager`, `SubmitOvertime`
  - **Query:** `GetWorkerPool`, `GetAssignedPlanLines`, `GetPendingApprovals`, `GetDailyReports`
- Havuz ekranı sık okuma (poll), atama nadir yazma — okuma ve yazma yollarının ayrılması Field modülünde netleşir.
- Onay ve plan kuralları command handler’da; listeleme ve filtreleme query handler’da — controller ince kalır, case study REST API’si okunabilir olur.
- FluentValidation command pipeline’a bağlanır; cascade, engel zorunluluğu, havuz üst sınırı girişte doğrulanır.

**Mülakatta savunma:** *“CQRS’i tam event sourcing ile değil, MediatR ile hafif uyguladım: her senaryo use case’i bir command veya query. Controller şişmedi; plan yayınlama ile havuz sorgusu ayrı handler’larda, test edilebilir.”*

**Alternatif:** Controller doğrudan service/repository çağırır — command/query ayrımı yok.

**Alternatif neden seçilmedi:** Az sayıda endpoint’te çalışır; ancak 9 modül ve çoklu rol ile service sınıfları büyür. MediatR CQRS, case study’deki her iş akışını (T-1 plan, T0 atama, gün sonu submit, onay) isimlendirilmiş use case olarak belgeler. Ayrı read DB veya event store bu proje kapsamında gereksiz ağırlıktır.

---

## Karar 7 — Taktik Domain-Driven Design (DDD)

**Açıklama:** İş kuralları **domain modeli** içinde ifade edilir: aggregate (köklü varlık), value object, domain event ve gerektiğinde domain service. Stratejik DDD (ayrı bounded context, ayrı deploy) uygulanmaz; modüler monolit içinde **taktik** DDD uygulanır.

**Sebepler:**

- Senaryonun merkez kavramı **günlük plan satırı**dır: proje + iş kırılımı (İş Türü / Alt / Alt Alt) + iş kalemi kodu. Plan, gerçekleşen ve rapor bu satıra bağlanır (mail 5, CSV’ler).
- Bu satır üzerinde korunması gereken kurallar vardır; dağınık if/else ile yönetilmemelidir:
  - Yayınlanmadan atama yapılamaz.
  - Onaylanmadan rapor üretilemez.
  - İş başlamadı veya bitmediyse engel seçimi zorunludur (mail 2).
  - Havuzda yeterli işçi tipi yoksa atama reddedilir (mail 3).
  - Onay sırası: gönderildi → Saha Şefi onayı → Proje Müdürü onayı.
- **Aggregate örneği — `DailyPlanLine`:** plan verisi, işçi tipi atamaları, gerçekleşen kaydı, onay durumu tek tutarlılık sınırında; dışarıdan doğrudan alt alan güncellenmez, aggregate metotları üzerinden değişir.
- **Value object örnekleri:** `PlannedQuantity` (miktar + birim), `ApprovalStatus`, `WorkerTypeAllocation` (tip + adet) — geçersiz kombinasyon constructor’da reddedilir.
- **Domain service örneği — `WorkerPool`:** havuz bölge/gün bazlıdır; allocated sayacı iş kuralı taşır; birden fazla plan satırını etkileyebilir, tek aggregate’a sığmayabilir.

**Aggregate sınırları (özet):**

| Aggregate / servis | İçerir | Dışarıdan değişmez kural |
|--------------------|--------|---------------------------|
| `DailyPlanLine` | Plan alanları, atamalar, fact, onay durumu | Geçersiz durum geçişi yasak |
| `WorkerPool` (domain service) | Bölge/gün/işçi tipi sayaçları | allocated > toplam olamaz |
| `OvertimeRequest` | Fazla mesai talebi | PM onayı olmadan rapora yazılmaz |

**Mülakatta savunma:** *“DDD’yi stratejik olarak değil taktik uyguladım: günlük plan satırı aggregate, havuz domain service. ‘Onaysız rapor üret’ veya ‘havuzdan fazla ata’ gibi kurallar entity metotlarında; controller’da değil. Bu, mail ve senaryodaki iş dilini koda yansıtır.”*

**Alternatif:** Anemic domain model — entity’ler yalnızca property taşır, tüm kurallar service katmanında.

**Alternatif neden seçilmedi:** Kurallar service’te toplanınca aynı kural farklı command handler’larda tekrarlanır; onay durumu ve havuz ihlalleri test etmek zorlaşır. Taktik DDD, senaryodaki iş kavramlarını (plan satırı, onay durumu, allocated) doğrudan kodda isimlendirir; case study ER diyagramı ile domain modeli örtüşür.

---

## Karar 8 — Event-driven entegrasyon (domain events + asenkron tüketiciler)

**Açıklama:** Aggregate içinde önemli iş olayları **domain event** olarak yayınlanır (`PlanLinePublished`, `WorkersAllocated`, `FactSubmitted`, `PlanFullyApproved`). Modüller arası gevşek bağ için event tüketicileri kullanılır; rapor üretimi ve bildirim gibi yan etkiler asenkron işlenir. Tam event sourcing yok — yalnızca “olay oldu → ilgili modül tepki verdi”.

**Sebepler:**

- Senaryo zincir halinde ilerler; her adım sonraki modülü tetikler:
  - Plan yayınlandı → Usta Başı bilgilendirilir (T0, bildirim).
  - İşçi atandı → havuz güncellenir; diğer Usta Başları allocated görür (mail 3).
  - Gerçekleşen onaya gönderildi → Saha Şefi kuyruğuna düşer.
  - Proje Müdürü son onay verdi → Daily Report otomatik üretilir (mail 5).
- Bu tetiklemeleri modüller arası doğrudan `new ReportingService().Build()` ile yapmak sıkı bağ yaratır; Planning, Reporting’i tanımak zorunda kalır.
- Domain event ile Planning yalnızca “plan onaylandı” der; Reporting ve Notification kendi handler’larında tepki verir — Karar 4 modül sınırları korunur.
- Proje Müdürü onayı senkron HTTP’de kalmalı; rapor üretimi Worker’a event + outbox + RabbitMQ ile gider (Karar 5 ile uyumlu).
- SignalR push (`PoolUpdated`, `InboxItemAdded`) Notification modülünde event handler olarak tetiklenir.

**Event akışı (özet):**

| Domain event | Üreten | Tüketen (örnek) |
|--------------|--------|------------------|
| `PlanLinePublished` | Planning | Notification → HoM bildirimi |
| `WorkersAllocated` | Field | Notification → SignalR `PoolUpdated` |
| `FactSubmitted` | Fact | Notification → Saha Şefi inbox |
| `OvertimeSubmitted` | Overtime | Notification → PM inbox |
| `PlanFullyApproved` | Approval | Outbox → Worker → Reporting (rapor + KPI) |

**Mülakatta savunma:** *“Modüller birbirinin sınıfını çağırmıyor; domain event ile konuşuyor. PM onayladığında API hemen döner, rapor event’i Worker’da işlenir. Event sourcing veya ayrı event DB yok — sadece gevşek bağlı modül entegrasyonu.”*

**Alternatif:** Senkron doğrudan çağrı — onay handler içinde rapor yaz, bildirim gönder, havuz güncelle.

**Alternatif neden seçilmedi:** Onay endpoint’i şişer; Notification ve Reporting Planning/Approval’a sıkı bağlanır. Hata durumunda “onay kaydedildi ama rapor üretilemedi” gibi kısmi başarı yönetimi zorlaşır. Event + outbox, aynı transaction’da outbox kaydı + onay commit; Worker güvenilir tüketir. Tam mesaj broker mimarisi (mikroservis) değil — monolit içi modül iletişimi.

---

## Karar 9 — Repository ve Unit of Work

**Açıklama:** Veri erişimi **application katmanına açık portlar** üzerinden yapılır (`IPlanLineRepository`, `IFactRepository`, `IApprovalRepository`, `IUnitOfWork`). Handler’lar doğrudan `DbContext` veya Redis client kullanmaz. Bir use case içindeki birden fazla yazma tek `UnitOfWork.SaveChanges` ile commit edilir.

**Sebepler:**

- Karar 2 (Clean Architecture) ve Karar 7 (DDD): domain ve application, EF Core ve Redis detayına bağımlı olmamalıdır.
- Senaryoda tek istekte birden fazla kaynak güncellenen işlemler vardır:
  - **Havuz ataması:** Redis allocated artar + `PlanLineWorkerAssignment` tablosuna insert (mail 3 — ikisi birlikte tutarlı olmalı).
  - **Proje Müdürü onayı:** onay durumu güncellenir + outbox mesajı yazılır (mail 5 — rapor tetiklenir).
  - **Plan yayını:** plan satırı yayınlanır + ilgili olaylar kayda geçer.
- Repository, aggregate köküne göre sorgu ve persist sağlar: `GetByIdWithAssignments`, `Add`, `Update` — genel `DbSet<T>` sızıntısı yok.
- **İstisna — `IWorkerPoolStore`:** havuz Redis’te tutulduğu için ayrı port; EF repository ile karıştırılmaz ama aynı command handler içinde Unit of Work ile koordine edilir.
- Unit test’te repository mock’lanır; “onaysız submit reddedilir” gibi kurallar veritabanı olmadan doğrulanır.

**Port örnekleri:**

| Port | Sorumluluk | Altyapı implementasyonu |
|------|------------|-------------------------|
| `IPlanLineRepository` | Günlük plan satırı aggregate yükle/kaydet | EF Core |
| `IFactRepository` | Gerçekleşen kaydı (plan satırı 1:1) | EF Core |
| `IApprovalRepository` | Onay bekleyen listeler, durum güncelleme | EF Core |
| `IWorkerPoolStore` | Havuz total/allocated/available, atomik atama | Redis |
| `IUnitOfWork` | Transaction sınırı, `SaveChanges` | EF `DbContext` |

**Mülakatta savunma:** *“Handler’da DbContext yok. Plan satırı repository üzerinden yüklenir; havuz Redis’e ayrı porttan gider ama aynı command’da koordine edilir. Onay + outbox tek Unit of Work commit’i — yarım kalan onay istemiyorum.”*

**Alternatif:** Handler içinde doğrudan `DbContext` ve `IDatabase` (Redis) enjeksiyonu.

**Alternatif neden seçilmedi:** Küçük projede hızlı başlar; ancak Field + Approval + Reporting büyüdükçe LINQ sorguları handler’a yayılır. Repository, “plan satırı ve atamaları getir” gibi sorguları tek yerde toplar; ER diyagramındaki aggregate sınırlarıyla örtüşür. Test edilebilirlik case study demo ve regresyon için önemlidir.

---

## Karar 10 — Onay akışı için durum makinesi

**Açıklama:** Günlük plan satırının onay yaşam döngüsü ve fazla mesai talebi, açık **durum (state)** ve **geçiş (transition)** kurallarıyla modellenir. Geçersiz geçişler domain seviyesinde reddedilir; rastgele boolean bayraklar (`IsApprovedBySc`, `IsApprovedByPm`…) ile dağınık kontrol yapılmaz.

**Sebepler:**

- Senaryo onay zincirini net tanımlar: Usta Başı gün sonu kaydı gönderir → **Saha Şefi** onaylar veya reddeder → **Proje Müdürü** son onay (ön plan ve senaryo).
- Mail 8: fazla mesai ayrı onay hattı — Proje Müdürü onaylar; onaylı saatler gerçekleşen ve raporda konsolide edilir.
- Her onay adımında **kim, ne zaman** kaydı tutulmalıdır (onay izi); durum makinesi geçişte `ApprovedByUserId` ve zaman damgasını zorunlu kılar.
- Geçersiz senaryolar reddedilmelidir — örnekler:
  - Taslak planda onay verilemez.
  - Saha Şefi onayı olmadan Proje Müdürü son onay veremez.
  - Reddedilmiş satırda tekrar onay akışı kurallara göre ya yeniden submit ya da kapalı kalır.
- Mail 5: Proje Müdürü onayı tamamlandığında rapor üretimi tetiklenir — bu yalnızca `PmApproved` (veya eşdeğer) durumundan geçişle mümkün olmalıdır.

**Plan satırı onay durumları (özet):**

```
Taslak → Gönderildi → SahaŞefiOnayladı → ProjeMüdürüOnayladı
              ↓              ↓
           Reddedildi    Reddedildi
```

| Durum | Kim görür / ne yapılır |
|--------|-------------------------|
| Taslak | Teknik Ofis düzenler; Usta Başı henüz göndermedi |
| Gönderildi | Saha Şefi bekleyen listesinde |
| Saha Şefi onayladı | Proje Müdürü bekleyen listesinde |
| Proje Müdürü onayladı | Reporting tetiklenir; rapor satırı üretilir |
| Reddedildi | Usta Başı düzeltip yeniden gönderebilir (iş kuralına göre) |

**Fazla mesai (ayrı makine):** `Bekliyor → Onaylandı / Reddedildi` — yalnızca Proje Müdürü geçiş yapar.

**Mülakatta savunma:** *“Onayı if/else bayrakla değil durum makinesiyle modelledim. PM onayı olmadan rapor event’i fırlamaz; Şef onayı olmadan PM sırası gelmez. Camunda gibi motor kullanmadım — senaryodaki zincir düz ve kısa; domain’de explicit state yeterli ve test edilebilir.”*

**Alternatif:** Harici workflow motoru (Camunda, Temporal, Elsa) veya veritabanında dağınık onay bayrakları.

**Alternatif neden seçilmedi:** Workflow motoru çok adımlı, dallanan, uzun süren süreçlerde değerlidir (paralel onay, SLA, geri alma). Bu senaryoda zincir lineer: gönder → şef → PM. Motor eklemek case study için operasyonel yük (ayrı servis, modelleme arayüzü) getirir; domain state machine aynı kuralları kodda açık gösterir. Dağınık bayraklar ise “PM önce onayladı, Şef sonra” gibi geçersiz sırayı yakalamaz.

---

## Karar 11 — Outbox deseni

**Açıklama:** Veritabanına yazılan iş ile dış dünyaya gidecek mesaj (RabbitMQ) **aynı transaction** içinde `OutboxMessages` tablosuna kaydedilir. API commit ettikten sonra Worker outbox kayıtlarını okur, kuyruğa publish eder ve işlenen kaydı işaretler. “Onay kaydedildi ama rapor mesajı gitmedi” veya “mesaj gitti ama onay rollback oldu” tutarsızlığı hedeflenmez.

**Sebepler:**

- Karar 5 ve 8 ile bağlantı: Proje Müdürü onayı API’de hızlı biter; `PlanFullyApproved` sonrası Daily Report üretimi Worker’da async çalışır (mail 5 — otomatik konsolidasyon).
- Onay kaydı ile rapor tetikleme mesajı **birlikte** başarılı veya birlikte başarısız olmalıdır:
  - Onay `SaveChanges` başarılı → outbox satırı da commit.
  - Onay rollback → outbox satırı da yok; kuyruğa yanlış mesaj gitmez.
- Handler içinde doğrudan `bus.Publish()` çağrısı risklidir: DB commit öncesi publish → işlem geri alınırsa tüketici hayalet mesaj görür; commit sonrası publish öncesi çökme → rapor hiç üretilmez.
- Outbox akışı:

```
API:  Onay transaction → DailyPlanLine güncelle + OutboxMessages insert → commit
Worker: Outbox poll → RabbitMQ publish → BuildDailyReportLine → outbox processed
```

**Outbox’a yazılan mesaj örnekleri:**

| Olay | Outbox payload | Tüketici |
|------|----------------|----------|
| `PlanFullyApproved` | planLineId | Reporting Worker → Daily Report + KPI |
| `PlanLinePublished` | planLineId, homUserId | Notification Worker (isteğe bağlı e-posta) |
| `FactSubmitted` | planLineId | Notification → Saha Şefi push |

**Mülakatta savunma:** *“PM onayı ile rapor kuyruğu mesajını outbox’ta aynı transaction’a aldım. Doğrudan RabbitMQ publish etmedim — DB ile kuyruk arasında çift yazım problemi olmasın. Worker outbox’tan okuyup idempotent tüketir; aynı planLineId için rapor zaten varsa tekrar üretmez.”*

**Alternatif:** Handler’da commit sonrası doğrudan RabbitMQ publish (transactional outbox yok).

**Alternatif neden seçilmedi:** Küçük hacimde çoğu zaman çalışır; gün sonu yoğunluğunda process çöküşü veya geçici broker hatasında mesaj kaybı veya mükerrer rapor satırı riski artar. Senaryo onaylı kayıtların **otomatik** raporda birleşmesini ister; bu güvenilirlik beklentisi outbox ile karşılanır. Tam event sourcing veya broker-native transaction (Kafka transactions) bu proje kapsamında gereksiz ağırdır.

---

## Karar 12 — PostgreSQL ilişkisel veritabanı

**Açıklama:** Operasyonel verinin tek kaynağı **PostgreSQL** ilişkisel veritabanıdır. Günlük plan, gerçekleşen, rapor, master tablolar ve kimlik verisi aynı şemada; foreign key ve transaction ile tutarlılık sağlanır.

**Sebepler:**

- Case study paylaşılan CSV’ler ilişkisel satır yapısıdır: `Daily_Plan`, `Daily_Fact`, `Daily_Report` aynı kolon setini taşır; master tablolar (`Lokasyon`, `Worker`, `Detay`, `Sub_Type`) referans verir.
- Mail 5: plan, gerçekleşen ve rapor **aynı iş satırı** üzerinde 1:1 ilişkilidir — bu doğal olarak FK ile modellenir (`plan_line_id`).
- Mail 1: İş Türü → Alt → Alt Alt cascade ve Detay Kodu eşlemesi — hiyerarşik master veri ilişkisel tabloda veya self-referans FK ile tutulur.
- Senaryo işlemleri transaction gerektirir: havuz ataması + kayıt, onay + outbox, plan yayını — ACID beklenir.
- Case study teknoloji tablosunda **Database** satırı ve gerekçesi istenir; PostgreSQL açık kaynak, kurumsal kullanım yaygın, .NET EF Core ile olgun destek.
- Power BI (senaryo) operasyonel DB’yi doğrudan yormamalı; ileride read replica veya warehouse’a ETL — OLTP PostgreSQL kalır (Karar 1 ölçüm bölümü).

**Şema grupları (özet):**

| Grup | Tablolar (örnek) | İlişki |
|------|------------------|--------|
| Master | work_types, locations, worker_types, obstacles, detail_codes | Plan satırına FK |
| Operasyon | daily_plan_lines, daily_facts, daily_report_lines | plan_line_id 1:1:1 |
| Atama | plan_line_worker_assignments | plan_line_id FK |
| Onay / FM | overtime_requests, outbox_messages | plan_line_id FK |
| Kimlik | users, roles, user_scopes | Kapsam filtresi |

**Mülakatta savunma:** *“Veri modeli CSV ve mail ile birebir: plan–fact–report aynı satır, FK ile bağlı. PostgreSQL OLTP için; MongoDB gibi doküman store bu grain ve join ihtiyacına uymaz. Power BI yükünü ileride replica veya warehouse ile ayırırım, operasyonel şema PostgreSQL’de kalır.”*

**Alternatif:** Microsoft SQL Server (kurumsal standart) veya MongoDB (doküman veritabanı).

**Alternatif neden seçilmedi:** SQL Server aynı ilişkisel modeli karşılar; kurum SQL Server zorunlu kılmadıkça PostgreSQL case study ve şantiye on-prem için yeterli ve maliyet-etkin. MongoDB, plan–fact–report 1:1 ve cascade master için join/transaction modelini zayıflatır; senaryo verisi tablo satırı mantığında gelir. İlişkisel OLTP bu proje için doğru veri paradigmıdır.

---

## Karar 13 — Entity Framework Core ORM

**Açıklama:** PostgreSQL erişimi **Entity Framework Core** ile yapılır. Entity sınıfları domain/infra sınırında map edilir; migration ile şema sürümü yönetilir. Repository implementasyonları `DbContext` kullanır; application katmanı yalnızca port arayüzlerini görür (Karar 9).

**Sebepler:**

- Karar 3 (.NET 10) ve Karar 12 (PostgreSQL) ile aynı ekosistem; ek ORM veya ham SQL katmanı gerektirmez.
- CSV ve senaryodaki model ilişkisel ve normalize: master FK’lar, plan–fact–report 1:1, çoklu atama (işçi tipi) one-to-many — EF Core ilişki modellemesi (1:1, 1:N) doğrudan uygulanır.
- Case study **ER diyagramı** teslim maddesidir; code-first migration, diyagram ile kodu senkron tutmayı kolaylaştırır.
- `RowVersion` / concurrency token (Karar 17 ile uyum) EF’de native desteklenir — Teknik Ofis aynı plan satırını eşzamanlı düzenlerse çakışma yakalanır.
- LINQ ile repository sorguları okunabilir kalır; onay bekleyen listesi, bölge filtresi gibi query’ler tip güvenli yazılır.
- Unit of Work = `DbContext.SaveChangesAsync`; transaction `BeginTransaction` ile havuz+DB koordinasyonunda kullanılabilir.

**EF Core kullanım sınırları (bilinçli):**

| Veri | EF Core | Neden |
|------|---------|--------|
| Plan, fact, report, master, onay | Evet | İlişkisel, transaction |
| Havuz allocated sayacı | Hayır — Redis | Atomik artır/azalt, EF uygun değil |
| Outbox poll | Evet | Aynı DB transaction |

**Mülakatta savunma:** *“EF Core’u repository arkasında kullandım; handler DbContext görmez. Migration ile ER diyagramı kodla aynı kaynak. Havuz Redis’te — ORM’e her şeyi zorlamadım. Concurrency için RowVersion kullandım.”*

**Alternatif:** Dapper veya ham Npgsql SQL (micro-ORM).

**Alternatif neden seçilmedi:** Dapper performans ve kontrol sağlar; ancak çok tablolu aggregate yükleme, migration yönetimi ve case study ER teslimi için ek el işi gerektirir. EF Core, master cascade ve 1:1 plan–fact–report için geliştirme hızı ve tutarlılık sağlar; bu case study OLTP’sinde ham SQL performans farkı kritik değildir. EF + Redis ayrımı zaten doğru sınırı çizer.

---

## Karar 14 — Günlük plan satırı grain (Plan — Gerçekleşen — Rapor 1:1)

**Açıklama:** Sistemin en küçük operasyonel birimi **günlük plan satırı**dır: bir iş gününde, bir projede, bir iş kırılımı (İş Türü / Alt / Alt Alt + iş kalemi kodu) için tek satır. **Daily Plan**, **Daily Fact** (gerçekleşen) ve **Daily Report** bu satıra **bire bir** bağlanır; rapor satırı ayrı grain tanımlamaz.

**Sebepler:**

- Mail 5 açıkça tanımlar: plan T-1’de oluşur → atanan plandan T0’da gerçekleşen oluşur → T1’de raporda konsolide edilir. Üçü aynı iş olayı; farklı satır anahtarları değil.
- CSV’ler (`Daily_Plan`, `Daily_Fact`, `Daily_Report`) aynı boyut kolonlarını taşır (KKK, proje, ToW/SToW/SSToW, Type of Code, miktarlar, adam-gün, crew, submitted by, …) — grain değişmez, yaşam döngüsü aşaması değişir.
- KPI’lar (Plan/Gerçekleşen sapma, Verimlilik, Adam-Gün, Fazla Mesai) **aynı satırda** plan ve gerçekleşen değerlerinin karşılaştırmasına dayanır; ayrı grain KPI’yı anlamsızlaştırır.
- Onay zinciri plan satırı düzeyinde işler: Usta Başı bir satırı gönderir, Saha Şefi ve Proje Müdürü o satırı onaylar — gün veya proje düzeyinde toplu onay senaryoda yok.
- ER diyagramında `plan_line_id` (veya eşdeğer PK) tüm operasyonel tabloların ortak anahtarıdır.

**Grain tanımı (tek cümle):**

> `work_date` + `project` + `type_of_work` + `sub_type` + `sub_sub_type` + `type_of_code` (+ atanan Usta Başı / bölge kapsamı)

**Yaşam döngüsü ve tablo eşlemesi:**

| Aşama | Zaman | Tablo | Satır sayısı (plan satırı başına) |
|--------|-------|-------|-----------------------------------|
| Plan | T-1 | `daily_plan_lines` | 1 |
| Gerçekleşen | T0 / gün sonu | `daily_facts` | 1 (FK: plan_line_id) |
| Rapor | T1 (onay sonrası) | `daily_report_lines` | 1 (FK: plan_line_id) |

**Mülakatta savunma:** *“Grain günlük plan satırı; mail ve CSV bunu söylüyor. Fact ve report ayrı iş kalemi değil, aynı satırın T0 ve T1 yüzü. KPI’lar bu 1:1 join üzerinden hesaplanıyor; rapor tablosuna ayrı surrogate grain koymadım.”*

**Alternatif:** Rapor veya gerçekleşen için bağımsız grain (ör. günlük proje özeti, ayrı rapor satırı anahtarı).

**Alternatif neden seçilmedi:** Senaryo ve mail satır bazlı operasyon tanımlar; toplu özet rapor Power BI katmanında türetilebilir ama operasyonel çekirdek satırdır. Ayrı grain, plan–fact eşlemesini zorlaştırır, onay ve havuz atamasını hangi anahtara bağlayacağını belirsizleştirir. Mail 5’teki T-1/T0/T1 modeli 1:1 grain’i doğrudan gerektirir.

---

## Karar 15 — T-1 / T0 / T1 zaman modeli

**Açıklama:** Platform iş günlerini **T-1 (plan günü)**, **T0 (yürütme günü)** ve **T1 (rapor günü)** olarak modeller. Her aşama farklı rol ve farklı veri girişi üretir; aynı günlük plan satırı bu günler boyunca yaşam döngüsünden geçer.

**Sebepler:**

- Senaryo iş akışı açıkça üç faza ayrılır:
  - **T-1:** Teknik Ofis aylık plandan yararlanarak günlük plan oluşturur, miktar/adam-gün girer, Usta Başı’na atar (masaüstü).
  - **T0:** Usta Başı atanan işleri görür, işçi tipi atar, işi yürütür; gerekirse fazla mesai girer (mobil, bildirim).
  - **Gün sonu (T0 içinde):** gerçekleşen miktar/adam-gün, engel, onaya gönderim.
  - **Onay sonrası → T1:** onaylı kayıtlar Daily Report’ta konsolide edilir.
- Mail 5 timeline’ı sabitler: plan T-1, atanan plandan T0’da gerçekleşen, T1’de rapor — uygulama bu sırayı bozmaz.
- Mail 8: fazla mesai **T0’da**, iş ilerledikten sonra, atanan işçi tipleri için girilir; Proje Müdürü onaylar — FM T-1 planına değil T0 yürütmesine bağlıdır.
- Zaman modeli hangi endpoint’in hangi günde açık olduğunu netleştirir: Teknik Ofis `work_date = yarın` planlar; Usta Başı `work_date = bugün` işler.

**Gün–rol–veri matrisi:**

| Faz | Takvim | Aktör | Sistemde oluşan / güncellenen |
|-----|--------|-------|-------------------------------|
| T-1 | D-1 | Teknik Ofis | `daily_plan_lines` — planlanan miktar, adam-gün, HoM atama |
| T0 | D | Usta Başı | `daily_facts` açılır; atama, FM talebi; gün sonu gerçekleşen |
| T0 gün sonu | D | Usta Başı | Fact doldurulur, submit → onay kuyruğu |
| Onay | D (veya D+1) | Saha Şefi → PM | Onay durumu, onay izi |
| T1 | D+1 (veya onay anı) | Sistem (Worker) | `daily_report_lines` + KPI |

**Mülakatta savunma:** *“T-1/T0/T1’i senaryo ve mail 5’ten aldım; rastgele ‘bugün plan yarın fact’ yok. Plan satırı T-1’de doğar, fact T0’da atanmış plandan, rapor onay sonrası T1 mantığıyla üretilir. FM yalnızca T0’da, işçi tipi bazında.”*

**Alternatif:** Tek gün modeli — plan, fact ve rapor aynı gün veya zaman damgası olmadan serbest giriş.

**Alternatif neden seçilmedi:** Senaryo ve mail açık faz ayrımı ister; Teknik Ofis bir gün önce planlar, saha ertesi gün yürütür. Tek gün modeli T-1 tanımını bozar, ‘submitted by’ ve iş günü KPI’larını (rapor tarihi) anlamsızlaştırır. Esnek tarih girişi demo kolaylığı sağlasa da senaryo timeline’ına aykırıdır.

---

## Karar 16 — İşçi atama modeli (işçi tipi + adet havuzu)

**Açıklama:** Case study kapsamında **isimli personel kaydı yoktur**. Usta Başı, plan satırına **işçi tipi + adet** atar (ör. 3 Operator, 2 Slinger). Bölge ve iş günü bazında **havuz** tanımlanır; atanan adet havuzdan düşer (`allocated`); başka Usta Başı aynı işçi tipinden havuzda kalan kadarını kullanabilir.

**Sebepler:**

- Mail 3 (personel ataması): *“personel detayı yok; yalnızca işçi tipi yeterli, worker type için havuz oluşturulabilir, buradan seçilebilir, bir kere atanan worker diğer ekip başı tarafında atanamaz (allocated gösterilebilir).”*
- Senaryo T0: Usta Başı *crew oluşturur (worker type)*, personeli işe atar — isim değil tip.
- CSV `Worker` tablosu işçi tiplerini listeler (Operator, Slinger vb.); `Crew` kolonu plan satırında atama özetini taşır.
- Havuz anahtarı: **ekip bölgesi (crew region) + iş günü + işçi tipi** → `total`, `allocated`, `available = total - allocated`.
- Atama plan satırına bağlanır (`plan_line_worker_assignments`); allocated artınca diğer Usta Başları havuz ekranında güncel `available` görür (mail 3).
- Mail 8: fazla mesai de **işçi tipi bazında** saat olarak girilir; isimli çalışan yok.

**Havuz ve atama kuralları:**

| Kural | Kaynak | Uygulama |
|--------|--------|----------|
| İsimli personel yok | Mail 3 | Yalnızca `worker_type_id` + `count` |
| Havuzdan seçim | Mail 3 | `available >= istenen adet` değilse red |
| Allocated görünür | Mail 3 | Redis sayaç + API yanıtı |
| Atama plan satırına bağlı | Senaryo T0 | FK `plan_line_id` |
| FM işçi tipi + saat | Mail 8 | `overtime_requests` |

**Mülakatta savunma:** *“HR entegrasyonu ve isimli işçi case study dışı; mail 3 bunu söylüyor. Havuz bölge/gün/tip bazında; allocated atomik — iki Usta Başı aynı slotu alamaz. Redis sıcak yol, atama kaydı PostgreSQL’de plan satırına bağlı.”*

**Alternatif:** İsimli personel modülü (HR entegrasyonu, sicil no, vardiya).

**Alternatif neden seçilmedi:** Senaryo ve mail açıkça *case study kapsamında personel detayı yok* der. İsimli personel HR, devam takibi ve KVKK kapsamını genişletir; case study teslim sınırını aşar. Havuz + işçi tipi modeli mail 3 ile birebir örtüşür ve Field modülünün test edilebilir çekirdeğini oluşturur.

---

## Karar 17 — İyimser eşzamanlılık (RowVersion)

**Açıklama:** `daily_plan_lines` (ve gerektiğinde diğer düzenlenebilir kayıtlar) üzerinde **RowVersion** concurrency token tutulur. İki kullanıcı aynı satırı güncellerse ikinci kayıt `DbUpdateConcurrencyException` alır; son yazanın sessizce üzerine yazması engellenir.

**Sebepler:**
- Teknik Ofis aynı günlük plan satırını eşzamanlı düzenleyebilir; Usta Başı gün sonu fact girerken plan meta verisi nadiren çakışır — çakışma olduğunda veri kaybı kabul edilmez.
- EF Core `RowVersion` ile native; ek kilit tablosu gerekmez.

**Sınır / ne zaman değişir:** Çakışma sık ve iş kritikse (ör. mali kilit, stok rezervasyonu) **pessimistic lock** veya satır kilidi düşünülür. Bu senaryoda plan satırı çakışması seyrek; ölçümde sürekli concurrency hatası görülürse UI’da yenile-yeniden dene akışı yeterli, mimari değişikliği gerektirmez.

**Mülakatta savunma:** *“Plan satırında RowVersion var; çift Teknik Ofis düzenlemesinde ikinci kayıt reddedilir, kullanıcıya çakışma mesajı gider. Last-write-wins kullanmadım.”*

**Alternatif:** Last-write-wins (sürüm kontrolü yok) veya veritabanı pessimistic lock.

**Alternatif ne zaman doğru:** Aynı kaynağa saniyede çoklu yazım ve kayıp güncelleme maliyeti yüksekse pessimistic lock; basit CRUD prototipte last-write-wins.

---

## Karar 18 — Tanım ve aylık plan verisinin Excel’den içe aktarılması

**Açıklama:** Master veri (iş kırılımı, lokasyon, işçi tipi, engel, detay kodları) ve **aylık üretim planı** harici **Excel** dosyasından yüklenir. Günlük plan ekranı aylık hedefe referans alır; aylık planda WoT/SToW detayı yoktur (mail 4). Sunucuda `.xlsx` okuma için **ClosedXML** (.NET Excel kütüphanesi) kullanılır — ayrı mimari karar değil, bu import özelliğinin implementasyon aracıdır.

**Sebepler:**
- Mail 4: aylık plan harici sistem/Excel; upload ile master ekran; yalnızca proje ve ayın günlük hedefleri.
- Mail 7: WBS `Sütun1–24` modele alınmaz — import sırasında filtrelenir.
- Senaryo: mevcut süreç Excel üzerinden; dijitalleşme mevcut dosya akışını koparmaz.
- ClosedXML: sunucuda Microsoft Excel kurulu olmadan `.xlsx` parse; Karar 3 (.NET) ile aynı stack.

**Sınır / ne zaman değişir:** Canlı ERP/PMIS entegrasyonu (SAP, Primavera vb.) zorunlu olduğunda scheduled **API/ETL** import veya event ile master senkronu eklenir; Excel manuel yol olarak kalabilir veya kaldırılır. Ölçüt: “dosya günde X’ten fazla kez ve Y kullanıcı tarafından yükleniyor, hata oranı Z” → entegrasyon ticket’ı.

**Mülakatta savunma:** *“Aylık plan ve master Excel’den; mail 4 ve 7’ye uygun. Günlük plan detayı sistemde cascade ile girilir; aylık dosyada WoT detayı yok. ERP canlı entegrasyonu case study kapsamı dışı, mimaride import endpoint’i genişletilebilir.”*

**Alternatif:** Tüm master verinin yalnızca UI’dan elle girilmesi, canlı ERP API veya başka Excel kütüphanesi (EPPlus, NPOI).

**Alternatif ne zaman doğru:** Master veri küçük ve sabitse UI yeterli; kurumsal tek kaynak ERP ise API/ETL birincil kanal olur. EPPlus/NPOI lisans veya performans gereksinimine göre ClosedXML yerine seçilebilir — import mimarisi değişmez.

---

## Karar 19 — Redis ile işçi havuzu sayaçları ve atomik atama

**Açıklama:** İşçi tipi havuzundaki `total`, `allocated`, `available` sayaçları **Redis**’te tutulur; atama komutu atomik artır/azalt ile çalışır (Lua script veya `INCRBY` + üst sınır kontrolü). Kalıcı atama kaydı PostgreSQL’de kalır (Karar 16).

**Sebepler:**
- Mail 3: çok Usta Başı aynı havuza bakar; `allocated` anında güncellenmeli — PostgreSQL satır kilidi her poll’da dar boğaz olur.
- `available < istenen adet` ise atama reddedilir; yarış durumunda iki Usta Başı aynı slotu alamaz.
- StackExchange.Redis — .NET istemcisi; Karar 3 ile uyumlu.

**Sınır / ne zaman değişir:** Tek API instance ve düşük trafikte geliştirme ortamında in-memory sayaç yeterli olabilir. Redis bellek veya gecikme eşiği aşılırsa (Karar 1 izleme: Redis p99 > 5 ms sürekli) cluster veya dedicated Redis node. Havuz kuralı değişmez; yalnızca depolama ölçeklenir.

**Mülakatta savunma:** *“Havuz sıcak yolu Redis; mail 3’teki allocated kuralı atomik. PostgreSQL’e her poll’da lock yok. Atama kaydı yine DB’de plan satırına bağlı — Redis ölçek, DB kaynak.”*

**Alternatif:** Havuz sayacını yalnızca PostgreSQL’de (`SELECT … FOR UPDATE`) veya tek sunucuda in-memory sözlük.

**Alternatif ne zaman doğru:** Tek Usta Başı, tek instance demo — PostgreSQL yeter. Çok instance API + yüksek eşzamanlılık → Redis (veya benzeri in-memory store: KeyDB, Valkey) gerekir.

---

## Karar 20 — RabbitMQ ile asenkron iş kuyruğu

**Açıklama:** API ile Worker arasında mesaj taşıyıcı **RabbitMQ** kullanılır. Outbox’tan publish edilen işler (rapor üretimi, bildirim) kuyruğa yazılır; Worker tüketir. .NET tarafında **MassTransit** (veya RabbitMQ.Client) consumer implementasyonu.

**Sebepler:**
- Karar 11 (outbox) + Karar 5 (Worker): Proje Müdürü onayı API’de biter; `BuildDailyReportLine` Worker’da — kuyruk arada.
- Mail 5: onay sonrası otomatik rapor — fire-and-forget güvenilir olmalı; senkron HTTP callback kırılgan.
- Bildirim ve rapor tüketicileri aynı bus üzerinde ayrı queue ile ölçeklenebilir.

**Sınır / ne zaman değişir:** Kuyruk derinliği sürekli yükseliyorsa (Karar 1: > 1000 mesaj, 10 dk) Worker replica artır — broker değiştirmek şart değil. Olay hacmi çok büyük, çoklu tüketici grupları ve uzun retention gerekiyorsa **Kafka** değerlendirilir. Tek process, düşük hacim POC’ta in-process channel yeterli.

**Mülakatta savunma:** *“RabbitMQ outbox ile birlikte: onay commit oldu, mesaj garanti kuyruğa gider, Worker rapor üretir. API thread’i rapor hesabına takılmaz. Broker seçimi hacim ve operasyon profiline göre; bu senaryo için RabbitMQ yeterli.”*

**Alternatif:** In-process `BackgroundService` / Hangfire (DB tabanlı job), Azure Service Bus, Kafka.

**Alternatif ne zaman doğru:** Hangfire — basit job, tek DB, broker operasyonu istemiyorsan. Kafka — yüksek throughput event stream, çok subscriber. Service Bus — Azure tam yönetilen ortam. Case study on-prem monolit + Worker için RabbitMQ dengeli seçim.

---

## Karar 21 — SignalR ile sunucudan istemciye anlık bildirim

**Açıklama:** Canlı güncellemeler için **ASP.NET Core SignalR** hub (`/hubs/workforce`) kullanılır. Sunucu, bağlı istemcilere olay yayınlar: `PoolUpdated`, `InboxItemAdded`, `ApprovalStatusChanged`. Gruplar rol ve kapsama göre: `crewRegion:{id}`, `user:{id}`.

**Sebepler:**
- Senaryo T0: Usta Başı mobil bildirim alır; havuzda başka atama olduğunda ekranın güncellenmesi gerekir (mail 3).
- Karar 8: `WorkersAllocated`, `FactSubmitted` event’leri Notification modülünde SignalR push tetikler.
- Hub **sunucu tarafında** (`Workforce.Api`); istemci teknolojisinden bağımsız — Razor ve Compose için resmi client kütüphaneleri vardır.

**Sınır / ne zaman değişir:** Çok API instance olduğunda **Redis backplane** (SignalR scale-out) eklenir — mimari değişmez, yapılandırma. Bağlantı sayısı planlanan kapasiteyi aşarsa hub grupları ve bağlantı başına payload küçültülür. Mobil push (FCM/APNs) offline bildirim için **ek** kanal olabilir; operasyonel ekran senkronu SignalR + poll ile kalır.

**Mülakatta savunma:** *“SignalR hub monolit içinde; havuz ve onay olayları gruba push. Çok instance’da Redis backplane. Mobil için anlık ekran SignalR; uygulama kapalıyken FCM ayrı konu.”*

**Alternatif:** SSE (Server-Sent Events), ham WebSocket, yalnızca FCM push.

**Alternatif ne zaman doğru:** SSE — tek yönlü, sadece web, düşük karmaşıklık. FCM — yalnızca mobil push, ekran açıkken poll yeterli diyorsan. Ham WebSocket — özel protokol ihtiyacı. SignalR — .NET + web + mobil tek çözüm için uygun.

---

## Karar 22 — Havuz ve onay ekranlarında periyodik sorgulama + push birlikte

**Açıklama:** Usta Başı havuz ekranı ve onay inbox’ı açıkken istemci **~1 saniye aralıkla** REST poll yapar (`GET /api/field/pool`, `GET /api/approvals/pending`) **ve** SignalR push dinler. Kullanıcıya “sayfayı yenileyin” denmez; `available = 0` ise atama butonu devre dışı.

**Sebepler:**
- Mail 3: birden fazla Usta Başı aynı havuzu görür; allocated değişimi gecikmeli kalırsa yanlış atama riski.
- Push tek başına yeterli değil: bağlantı kopması, mobil arka plan — poll yedek kanal.
- Poll tek başına yavaş hissettirir; push anlık güncelleme verir — ikisi birlikte güvenilir UX.

**Sınır / ne zaman değişir:** Poll aralığı yük testinde API’yi zorlarsa (Karar 1: `field.pool.get` RPS sürekli yüksek) aralık 2–3 sn’ye çıkarılır veya push ağırlık kazanır — önce Redis/cache, sonra poll sıklığı. Tam güvenilir push + reconnect varsa poll seyrekleştirilebilir; case study’de ikili kanal bilinçli tercih.

**Mülakatta savunma:** *“Havuz ekranı 1 sn poll + SignalR push; yenile butonu yok. Push kaçarsa poll yakalar. available sıfırken UI disable — mail 3’teki allocated kuralının yüzü.”*

**Alternatif:** Yalnızca poll (5–30 sn) veya yalnızca push.

**Alternatif ne zaman doğru:** Yalnızca poll — çok basit MVP, düşük eşzamanlılık. Yalnızca push — bağlantı kalitesi yüksek kapalı ağda ve reconnect sağlam ise. Bu senaryo (çok Usta Başı, aynı havuz) → ikili kanal daha güvenli.

---

## Karar 23 — Masaüstü web: ASP.NET Core Razor Pages (multi-page)

**Açıklama:** Teknik Ofis, Saha Şefi ve Proje Müdürü **masaüstü web** arayüzü **ASP.NET Core Razor Pages** ile geliştirilir — **multi-page** (her ekran ayrı sayfa, klasik post/redirect; SPA değil). Veri: `Workforce.Api` REST endpoint’lerine `HttpClient` ile istek (case study API teslimi ayrı kalır). Senaryodaki ekranlar: plan oluşturma (cascade seçim, miktar, adam-gün), onay listesi/detay, rapor listesi — form ve liste; KPI özeti Power BI / rapor API’sinde.

**Sebepler:**
- Senaryo ekranları **form + liste + onay**; sunucu tarafı render ve model binding yeterli.
- Multi-page kurumsal panellerde yaygın; SPA zorunlu değil.
- Backend ile aynı dil (C#), aynı solution; JWT cookie veya bearer ile API çağrısı.
- **React seçilmedi:** Aynı basit ekranlar için ayrı JS stack ve client-side state gerekir; case study .NET katmanlı mimari + REST teslimi ile Razor daha doğrudan örtüşür (Bölüm III §3.1).

**Sınır / ne zaman değişir:** Canlı havuz güncellemesi web’de gerekmez — saha mobilde (Karar 22). Web’de Blazor Server veya HTMX ile kısmi yenileme eklenebilir; mimari API aynı. Ekip tamamen React ağırlıklıysa veya ileride web’de ağır tek sayfa deneyimi planlanırsa React değerlendirilir.

**Mülakatta savunma:** *“Web ön yüz Razor Pages multi-page; API ayrı proje, OpenAPI teslim. React/SPA seçmedik — senaryo form/onay akışı, ofis paneli. Backend seçimden bağımsız.”*

**Alternatif:** Blazor Server, Blazor WASM, React/Vue/Angular.

**Alternatif ne zaman doğru:** Blazor Server — tek C#, zengin component, kapalı ağda az kullanıcı. Blazor WASM — tarayıcıda SPA istenirse. React/Vue — frontend ekibi JS ağırlıklıysa veya şirket standardı JS ise.

---

## Karar 24 — Saha mobil: Android Jetpack Compose (native)

**Açıklama:** Usta Başı uygulaması **Android native**, **Jetpack Compose** + **Material 3**. Ekranlar (senaryo): atanan iş listesi, işçi tipi havuzu ve atama, gerçekleşen girişi, engel seçimi, fazla mesai, onaya gönderme. REST API + periyodik poll (Karar 22); bildirim için Android push kanalı.

**Sebepler:**
- Senaryo T0: **mobile app** — saha rolü.
- Mail 3: havuz ve atama mobilde.
- Tek kod (Flutter/RN) yerine native: bildirim, arka plan, cihaz entegrasyonu en doğrudan yol; case study tek mobil hedef Android.
- Web (Razor) ile mobil (Compose) **farklı roller ve ekranlar** — RN “tek codebase” kazancı bu senaryoda sınırlı (Bölüm III §3.1).

**Sınır / ne zaman değişir:** iOS veya tek frontend dili (TypeScript/Dart) şart olursa Flutter / React Native — Bölüm III §3.1 karşılaştırması.

**Mülakatta savunma:** *“Mobil native Compose; senaryodaki saha ekranları form/liste. Web ayrı Razor Pages; ikisi aynı REST API — backend değişmez.”*

**Alternatif:** Flutter, React Native (Expo), .NET MAUI.

**Alternatif ne zaman doğru:** Flutter/RN — iOS eklenir veya tek mobil+web frontend dili istenir. MAUI — C# ile Android+Windows, web ayrı kalır.

---

## Karar 25 — REST API ve OpenAPI sözleşmesi

**Açıklama:** Backend istemcilere ve gelecekteki tüketicilere (Power BI, rapor araçları) **REST** üzerinden açılır. Sözleşme **OpenAPI 3** (Swagger) ile dokümante edilir; case study zorunlu teslim maddesi.

**OpenAPI nedir?** API’nin **yazılı sözleşmesi**: hangi URL’ler var (`GET /api/daily-plans`), hangi alanlar gönderilir/alınır, hata kodları ne — standart YAML/JSON formatta. ASP.NET Core’da Swashbuckle ile otomatik üretilir; `/swagger` sayfasında görülür. Web (Razor), mobil (Compose) ve Power BI **aynı sözleşmeye** uyar; istemci kodu OpenAPI’den üretilebilir.

**Sebepler:**
- Case study beklenen çıktılar: **REST API Tasarımı** açıkça listelenir.
- Razor Pages (web), Compose (mobil) ve Power BI aynı HTTP sözleşmesini paylaşır — `/api/daily-plans`, `/api/field/pool`, `/api/approvals`, `/api/daily-reports`.
- OpenAPI, mülakat ve teslimde endpoint, request/response ve hata kodlarını somut gösterir.

**Sınır / ne zaman değişir:** Dahili yüksek hacimli servisler arası iletişimde gRPC düşünülebilir — dışarıya REST kalır. GraphQL, mobil için aşırı esnek aggregate istenirse BFF katmanında — case study REST teslimi değişmez.

**Mülakatta savunma:** *“Tüm istemciler REST; OpenAPI case study tesliminin parçası. Power BI ve ilerideki entegrasyonlar aynı API’yi tüketir — ayrı gizli endpoint yok.”*

**Alternatif:** GraphQL, gRPC-only, OData.

**Alternatif ne zaman doğru:** GraphQL — çok farklı istemci sorgu ihtiyacı, tek BFF. gRPC — mikroservis içi performans. REST — case study, çoklu istemci (web+mobil+BI), basit dokümantasyon için standart seçim.

---

## Karar 26 — JWT ve rol bazlı yetkilendirme

**Açıklama:** Kimlik doğrulama **JWT Bearer** token ile yapılır. Yetkilendirme **rol + kapsam** (RBAC): Teknik Ofis (bölge), Usta Başı (lokasyon/KKK), Saha Şefi (bölge), Proje Müdürü (proje). Token claim’leri ve policy handler her istekte filtre uygular.

**Sebepler:**
- Senaryo Authentication: her KKK’ya Usta Başı, her bölgeye Teknik Ofis ve Saha Şefi, projeye PM — bu kapsam modeli JWT claim + policy ile taşınır.
- Web (Razor) ve mobil (Compose) JWT kullanır; Razor login sonrası token veya cookie policy.
- ASP.NET Core `JwtBearer` + authorization policies — Karar 3 ile uyumlu.

**Sınır / ne zaman değişir:** Kurumsal **Active Directory / Entra ID** zorunlu olursa OAuth2/OIDC federation eklenir — istemci yine bearer token alır, login kaynağı değişir. Çok ince taneli izin (tek endpoint bazlı) artarsa policy sayısı veya permission tablosu genişletilir; mimari JWT+RBAC kalır.

**Mülakatta savunma:** *“JWT ile rol ve kapsam: Usta Başı yalnızca kendi lokasyonunun işlerini görür, PM proje genelinde. Senaryodaki Authentication bloğu policy’lere map edildi. Kurumsal SSO gelirse OIDC üstüne oturur.”*

**Alternatif:** Sunucu tarafı session (cookie), API key, her istekte DB’den rol sorgusu.

**Alternatif ne zaman doğru:** Cookie session — yalnızca web, same-site, basit intranet. API key — makine-makine, kullanıcı rolü yok. JWT — web + mobil + stateless API için uygun; case study çoklu istemci profiline oturur.

---

## Karar 27 — Kapalı şantiye ağı (sürekli bağlantı)

**Açıklama:** Platform **şantiye içi kapalı ağda** (Wi‑Fi / VPN) çalışır; istemciler API ve SignalR’a **sürekli erişebilir** varsayılır. MVP mimarisi **çevrimdışı öncelikli (offline-first)** değildir — mobil taslak kayıt ve senkron kuyruğu case study kod kapsamında zorunlu değil. Case study “Offline Senaryosu” teslimi **tasarım açıklaması** olarak sunulur (ön plan modül 9).

**Sebepler:**
- Senaryo beklenen çıktılar arasında Offline Senaryosu vardır; ön planda *“mobil, tasarım açıklaması”* denir — tam sync motoru şartı yok.
- Karar 22: havuz poll + push, Karar 19: Redis allocated — bağlantı yokken anlamlı çalışmaz; mail 3 anlık havuz kuralı sunucu gerektirir.
- Nükleer/büyük şantiye: internet açık değil ama saha Wi‑Fi ile veri merkezine erişim vardır; “offline” = dış dünyaya kapalı, cihazın sunucuya bağlantısız çalışması değil.

**Tasarım açıklaması (teslim metni özü):** Tünel, betonarme bodrum vb. kısa süreli kapsama kaybında istemci bağlantı kopması gösterir, yeniden bağlanınca poll devam eder; kalıcı offline için ileride yerel kuyruk + conflict resolution eklenebilir — MVP dışı.

**Sınır / ne zaman değişir:** Saha gerçekten saatlerce bağlantısız çalışacaksa mobilde **offline-first** (Room/SQLite taslak, background sync, çakışma çözümü) mimariye geçilir. Ölçüt: kullanıcıların >%X işlem süresi bağlantısız veya sync hata oranı kabul edilemez.

**Mülakatta savunma:** *“Offline senaryoyu tasarım olarak dokümante ettim; MVP sürekli şantiye ağı varsayımıyla. Havuz allocated sunucuda — offline-first olsaydı mail 3 kuralını cihazda çözemezdik. Kapsama boşluğu için reconnect + poll yeterli; tam offline ayrı faz.”*

**Alternatif:** Offline-first mobil (yerel DB, sync engine, CRDT/last-write-wins).

**Alternatif ne zaman doğru:** Uzun süreli bağlantısız saha, uydu gecikmesi, veya sync zorunlu regülasyon. Kapalı ama sürekli Wi‑Fi olan şantiye → sunucu merkezli model (bu karar) doğru.

---

## Karar 28 — Geliştirme orchestration: .NET Aspire

**Açıklama:** Local geliştirme ve demo için **.NET Aspire AppHost** kullanılır. `Workforce.Api`, `Workforce.Worker`, PostgreSQL, Redis ve RabbitMQ tek komutla ayağa kalkar; Api/Worker projelerine `Aspire.ServiceDefaults` (health, OpenTelemetry, resilience) eklenir. **Domain ve API kodu değişmez** — ek proje ve NuGet paketleridir.

**Sebepler:**
- Modüler monolit + Worker + 3 altyapı bileşeni; manuel connection string ve container yönetimi yerine referans wiring.
- Aspire Dashboard: trace/log/metrik — Karar 1 izleme anlatımıyla uyumlu.
- Case study demo ve mülakatta “modern .NET operasyon” gösterimi.

**Sınır / ne zaman değişir:** Production deploy Aspire Dashboard olmadan yapılır (K8s, VM, Docker Compose). Sadece `docker-compose.yml` yeterli görülürse Aspire opsiyonel kalır — işlev aynı.

**Mülakatta savunma:** *“Aspire backend’i değiştirmiyor; AppHost local orchestration. Production’da compose veya K8s; ServiceDefaults telemetry kalabilir.”*

**Alternatif:** Yalnızca Docker Compose, manuel `dotnet run` + kurulu Postgres.

**Alternatif ne zaman doğru:** Compose — minimal bağımlılık, CI basit. Aspire — çok servisli local dev ve observability demo isteniyorsa (bu proje).

---

## Karar 29 — Üretim güvenlik hijyeni (JWT ötesi)

**Açıklama:** Kimlik doğrulama ve yetkilendirme **Karar 26** (JWT + rol/kapsam) ile karşılanır; bu karar yalnızca **ileride şirket içi üretimde** ek hijyen maddelerini tanımlar. Case study MVP’sinde JWT yeterlidir.

**Sebepler (üretim / şirket içi):**
- HTTPS zorunlu; HTTP yalnızca geliştirme.
- JWT imza anahtarı ve connection string’ler repoda değil — User Secrets (dev), ortam değişkeni veya şirket vault (test/prod).
- API giriş doğrulaması FluentValidation ile (mevcut application katmanı).

**MVP dışı / `[ASSUMPTION]`:**
- İş audit log tablosu (onay/red izi FR-14b alanları yeterli; ayrı SIEM entegrasyonu şart değil).
- Security headers middleware, rate limiting, WAF — ihtiyaç doğunca.
- Kurumsal **Entra ID / AD** federation — Karar 26 sınırında.

**Sınır / ne zaman değişir:** Regülasyon veya iç denetim ayrı audit/SIEM isterse log kanalı genişletilir; JWT+RBAC mimarisi kalır.

**Mülakatta savunma:** *“Giriş ve yetki JWT ile — Karar 26. Üretimde secret’lar vault’ta, HTTPS zorunlu. Ağır güvenlik paketi case study MVP’sinde değil; şirkete girince iç politika ile tamamlanır.”*

**Alternatif:** Cookie session (yalnızca web), API gateway’de merkezi auth.

**Alternatif ne zaman doğru:** Tek intranet web, same-site cookie yeterliyse. Çoklu istemci (web+mobil) → JWT (mevcut karar).

---

## Karar 30 — Test stratejisi

**Açıklama:** **İleride şirket içinde** kalite güvencesi için test katmanları tanımlanır. Case study MVP’sinde otomatik test paketi **zorunlu teslim değildir**; kritik iş kuralları için birim test önerilir.

**Sebepler:**
- Onay durum makinesi, havuz/allocated, plan–fact 1:1 — hatalı deploy maliyeti yüksek; domain/application birim testi en yüksek ROI.
- OpenAPI sözleşmesi (Karar 25) entegrasyon testlerinin hedefini netleştirir.

**MVP / case study:** `[ASSUMPTION]` — en az birkaç domain handler testi (xUnit + FluentAssertions) yeterli gösterim.

**MVP dışı (ileride şirket içi):**
- Entegrasyon: `WebApplicationFactory` + Testcontainers (PostgreSQL, Redis, RabbitMQ); image’lar **iç container registry**’den.
- E2E: tek uçtan uca akış (plan → onay → rapor) — Playwright veya API tabanlı.
- Mobil Compose UI test — düşük öncelik.

**Sınır / ne zaman değişir:** Ekip büyüdükçe veya CI (Karar 32) devreye girince entegrasyon testleri zorunlu hale getirilebilir.

**Mülakatta savunma:** *“Test piramidi biliyorum: önce domain kuralları birim test, sonra iç ağda entegrasyon. Case study’de JWT ve akış demo yeterli; şirkette Testcontainers ve pipeline’a bağlarım.”*

**Alternatif:** Yalnızca manuel test.

**Alternatif ne zaman doğru:** Çok kısa POC. Operasyonel platformda yetersiz.

---

## Karar 31 — Kod kalitesi: SonarQube Server (on-prem)

**Açıklama:** **İleride şirket içinde** statik kod analizi ve kalite kapısı için **SonarQube Server** (Docker veya ZIP + PostgreSQL) kurulur. Analiz ve rapor **kurumsal ağda kalır**; SonarCloud (kaynak dışarı) kullanılmaz.

**Sebepler:**
- Tek repo (.NET + Android): tek kalite panosu, güvenlik hotspot’ları, teknik borç trendi.
- `SonarScanner for .NET` CI agent’tan **iç URL**’ye bağlanır.

**MVP dışı:** Case study kod tesliminde SonarQube kurulumu **zorunlu değil**. `[ASSUMPTION]` — geliştirme sırasında yalnızca .NET analyzers + EditorConfig yeterli.

**MVP dışı (ileride):** Quality gate (yeni kodda Blocker/Critical sıfır); Android için detekt/ktlint ayrı job.

**Sınır / ne zaman değişir:** Community Build yeterli olmazsa (LDAP, branch protection) Developer/Enterprise lisans — maliyet onayı.

**Mülakatta savunma:** *“SonarQube’yi şirket sunucusuna kurarım; kod dışarı çıkmaz. Case study’de şart değil; işe girince pipeline’a scanner eklerim.”*

**Alternatif:** Yalnızca Roslyn analyzers, `[ASSUMPTION]` CodeQL self-hosted.

**Alternatif ne zaman doğru:** Küçük ekip, Sonar operasyonu istenmiyorsa. Kurumsal .NET shop’ta SonarQube yaygın.

---

## Karar 32 — Şirket içi dağıtım ve DevOps

**Açıklama:** **İleride şirket içinde** test ve üretim ortamlarına dağıtım modeli. Kaynak kod, build artefaktları ve iş verisi **dış SaaS’e gönderilmez** (Azure DevOps Services, GitHub.com, SonarCloud yok). İnternet olabilir; **egress politikası** kontrollüdür (iç NuGet/Docker mirror).

**Sebepler:**
- Test sunucusu ve prod publish kurumsal ağda gerekir (mülakat / operasyonel gerçek).
- Modüler monolit: `Workforce.Api`, `Workforce.Worker`, `Workforce.Web` container image’ları; PostgreSQL, Redis, RabbitMQ aynı compose veya iç K8s.
- EF Core migrations deploy öncesi uygulanır.
- Health endpoint’leri (`/health`, `/ready`) — Karar 28 ServiceDefaults ile uyumlu.

**Önerilen şirket içi yığın `[ASSUMPTION]`:**
- Sürüm kontrol + iş takibi + pipeline: **Azure DevOps Server** (TFS devamı) veya eşdeğer on-prem Git platformu.
- Build/deploy: **self-hosted agent** (şirket VM).
- Registry: **Harbor** veya Nexus (iç Docker image).
- İzleme: Prometheus + Grafana (Karar 1) — bulut zorunlu değil.

**MVP / case study:** Tam CI/CD pipeline **zorunlu değil**. Manuel `docker compose` ile test ortamına publish yeterli demo. Aspire (Karar 28) yalnızca geliştirici makinesi / iç lab.

**MVP dışı (ileride):** Otomatik pipeline (build → test → Sonar → image push → test deploy → onaylı prod); mavi/yeşil deploy.

**Sınır / ne zaman değişir:** Ekip ve release sıklığı arttıkça manuel deploy pipeline’a taşınır; mimari (modüler monolit, container) değişmez.

**Mülakatta savunma:** *“CI şart değil ama test ve prod sunucusu şirket içinde. DevOps Server + self-hosted agent, image’lar iç registry’de. Bulut pipeline kullanmam — veri egress yok. Case study’de compose ile test’e alırım; otomasyonu sonra eklerim.”*

**Alternatif:** GitLab Self-Managed, GitHub Enterprise Server + self-hosted runner, Jenkins.

**Alternatif ne zaman doğru:** Şirket standardı farklıysa araç değişir; ilke aynı: agent ve artefakt içerde.

---

*32 mimari karar tamamlandı.*
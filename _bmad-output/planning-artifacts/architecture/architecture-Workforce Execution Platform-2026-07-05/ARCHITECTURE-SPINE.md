---
title: ARCHITECTURE-SPINE — Workforce Execution Platform
status: final
updated: 2026-07-05
altitude: initiative
scope: ICN case study MVP
rationale: ../mimari-neden-belgesi.md
related:
  - ../mimari-neden-belgesi.md
  - ../prds/prd-workforce-execution-platform-2026-07-05/prd.md
  - ../ux/ux-design-workforce-execution-platform.md
  - ../er-diagram-workforce-execution-platform.md
  - ../openapi/workforce-api.yaml
  - ../../../case-study/senaryo.md
  - ../../../case-study/veri-modeli/veri-sozlugu.md
---

# ARCHITECTURE-SPINE — Workforce Execution Platform

**Paradigma:** Modüler monolit — tek deploy birimi, işlevsel modül sınırları, taktik DDD, hafif CQRS, event + transactional outbox.

Gerekçeler: [`mimari-neden-belgesi.md`](../mimari-neden-belgesi.md).

## Seed (cold-start)

| Bileşen | Proje / teknoloji |
|---------|-------------------|
| API | `Workforce.Api` — .NET 10, ASP.NET Core |
| Worker | `Workforce.Worker` — aynı codebase |
| Web | `Workforce.Web` — Razor Pages → REST |
| Mobil | `Workforce.Mobile` — Jetpack Compose → REST |
| DB | PostgreSQL + EF Core |
| Cache | Redis (havuz) |
| Queue | RabbitMQ + outbox |
| Push | SignalR hub `/hubs/workforce` + havuz/onay ~1sn poll yedek |
| Local dev | .NET Aspire AppHost |
| Sözleşme | `openapi/workforce-api.yaml` |

## Sistem görünümü

```mermaid
flowchart TB
  subgraph clients [İstemciler]
    Web[Razor Pages]
    Mob[Compose Android]
  end
  subgraph runtime [Deploy]
    Api[Workforce.Api]
    Wkr[Workforce.Worker]
  end
  subgraph data [Altyapı]
    PG[(PostgreSQL)]
    RD[(Redis)]
    MQ[RabbitMQ]
  end
  Web -->|REST cookie JWT| Api
  Mob -->|REST Bearer| Api
  Web & Mob -->|SignalR| Api
  Api --> PG & RD & MQ
  Wkr --> PG & MQ
```

## Architecture Decisions

### AD-1 — Modüler monolit [ADOPTED]

- **Binds:** Tek backend deploy; modüller namespace/application sınırında.
- **Prevents:** Erken mikroservis bölünmesi; çapraz DB dağıtımı.
- **Rule:** `Workforce.Api` + `Workforce.Worker` aynı solution; ayrı servis deploy yok.

### AD-2 — İşlevsel modül sınırları [ADOPTED]

- **Binds:** Identity, MasterData, Planning, Field, Fact, Overtime, Approval, Reporting, Notification.
- **Prevents:** God-service; modüller arası doğrudan repository erişimi.
- **Rule:** Modüller yalnızca application port + domain event/outbox ile konuşur.

### AD-3 — Clean Architecture katmanları [ADOPTED]

- **Binds:** Domain → Application → Infrastructure; repository portları + `IUnitOfWork`.
- **Prevents:** Handler’da `DbContext`/Redis; controller’da iş kuralı.
- **Rule:** Aggregate repository üzerinden; onay+outbox ve atama+Redis tek commit (Karar 9).

### AD-4 — İki çalışma zamanı [ADOPTED]

- **Binds:** API senkron; Worker async (rapor, outbox tüketimi).
- **Prevents:** Onay endpoint’inde ağır rapor hesabı.
- **Rule:** `PlanFullyApproved` → outbox → Worker → `DailyReportLines`.

### AD-5 — Hafif CQRS [ADOPTED]

- **Binds:** Command/Query + MediatR; ayrı read DB yok.
- **Prevents:** Şişkin controller/service sınıfları.
- **Rule:** Her use case isimlendirilmiş command veya query handler.

### AD-6 — Taktik DDD [ADOPTED]

- **Binds:** `DailyPlanLine` aggregate; `WorkerPool` domain service.
- **Prevents:** Dağınık onay boolean’ları; geçersiz durum geçişleri.
- **Rule:** İş kuralları aggregate metotlarında; dışarıdan alt alan patch yok.

### AD-7 — Event + outbox [ADOPTED]

- **Binds:** Domain event + `OutboxMessages` aynı transaction.
- **Prevents:** Onay commit / kuyruk tutarsızlığı.
- **Rule:** Handler doğrudan `bus.Publish` yapmaz; Worker idempotent tüketir.

### AD-8 — Operasyonel grain [ADOPTED]

- **Binds:** Plan–Fact–Report **1:1** günlük plan satırı; T-1 / T0 / T1.
- **Prevents:** Ayrı rapor grain; toplu onay satırı.
- **Rule:** Grain = iş günü + proje + iş kırılımı + type_of_code (+ HoM kapsamı).

### AD-9 — Veri store [ADOPTED]

- **Binds:** PostgreSQL tek şema; EF Core; RowVersion eşzamanlılık.
- **Prevents:** Mongo/document store; çoklu operasyonel DB.
- **Rule:** Master, plan, fact, rapor, kimlik aynı PostgreSQL.

### AD-10 — Havuz [ADOPTED]

- **Binds:** Redis atomik sayaç; Field modülü yazar.
- **Prevents:** Planning’in allocated yönetmesi; çift sahiplik.
- **Rule:** `pool:{crewRegion}:{workDate}:{workerType}`; allocated > total reddedilir; isimli personel yok (tip+adet). Havuz ~1sn poll + SignalR. **Allocated düşümü:** SC red, PM red veya PM son onay; SC onay tek başına release değil.

### AD-11 — Onay durum makinesi [ADOPTED]

- **Binds:** Durum `DailyPlanLine` üzerinde; Approval modülü geçiş uygular.
- **Prevents:** `IsApprovedBySc` tarzı dağınık bayraklar; PM önce onay.
- **Rule:** `Published → Submitted → SiteChiefApproved → PmApproved`; red → yeniden submit. FM ayrı makine (PM). Onay inbox ~1sn poll + SignalR. Red gerekçesi senaryoda zorunlu değil; UX/OpenAPI isteğe bağlı `[ASSUMPTION]`.

### AD-12 — Onay zinciri [ADOPTED]

- **Binds:** Gönderen Usta Başı; onaylayan Saha Şefi → Proje Müdürü.
- **Prevents:** HoM onay adımı.
- **Rule:** Submit command yalnızca Usta Başı; SC/PM approve commands rol policy ile.

### AD-13 — Detay Kodu (ZZZ) [ADOPTED]

- **Binds:** Master enum (`Sub_Type.ZZZ`, `DetailCodes`); T-1 salt okunur varsayılan; gün sonu Usta Başı seçer.
- **Prevents:** Serbest metin detay; plan/fact farklı grain.
- **Rule:** Fact submit’te `detailCode` zorunlu alan (0/N/A geçerli); rapor satırına kopyalanır.

### AD-14 — İstemci yığını [ADOPTED]

- **Binds:** Razor multi-page web; Compose Android; REST + OpenAPI ortak sözleşme.
- **Prevents:** React SPA; RN mobil; backend’e gömülü UI.
- **Rule:** Domain değişmez; yalnızca istemci projeleri değişebilir.

### AD-15 — Kimlik [ADOPTED]

- **Binds:** JWT + rol/kapsam (KKK, crewRegion, project); `ICurrentUser` her modülde.
- **Prevents:** İstemci tarafı yetki; API key.
- **Rule:** Web HttpOnly cookie; mobil `Authorization: Bearer` (AD-web-auth).

### AD-16 — Admin rolü [ADOPTED] `[ASSUMPTION]`

- **Binds:** Case study demo/seed kolaylığı — kullanıcı/kapsam seed, engel CRUD, master import. Senaryo dört rol tanımlar; Admin bağlayıcı senaryo gereksinimi değildir.
- **Prevents:** Self-registration; genel parametre editörü.
- **Rule:** Senaryo rolleri (PRD FR-1) dört adet; Admin yalnızca demo operasyonel seed için beşinci enum. Master satır CRUD MVP dışı (import + liste).

### AD-17 — Bağlantı modeli [ADOPTED]

- **Binds:** Kapalı şantiye ağı; sürekli bağlantı; poll + SignalR.
- **Prevents:** Offline-first MVP; yerel sync motoru.
- **Rule:** Offline yalnızca tasarım açıklaması teslimi; reconnect + poll yeterli.

## Modül veri sahipliği

| Modül | Yazar | Okur |
|-------|-------|------|
| Identity | Users, Scopes | Tümü `ICurrentUser` |
| MasterData | Import, Obstacles (Admin) | Planning, Fact |
| Planning | DailyPlanLines (plan) | Field, Fact |
| Field | Assignments, Redis pool | — |
| Fact | DailyFacts, submit | Approval |
| Overtime | OvertimeRequests | Reporting |
| Approval | approval_status geçişi | Reporting (event) |
| Reporting | DailyReportLines | — |
| Notification | SignalR, optional Notifications | — |

## Deferred

| Konu | Revisit |
|------|---------|
| Karar 29–32 üretim/DevOps/Sonar/test | Şirket içi dağıtım |
| Power BI canlı dashboard | REST tüketicisi yeterli MVP |
| Offline-first mobil | Saha saatlerce bağlantısız olursa |
| Mikroservis / read replica | Ölçüm eşiği (mimari neden §ölçüm) |
| GraphQL / BFF | İstemci sorgu karmaşıklığı artarsa |
| Master satır admin CRUD | Import yetersiz kalırsa |

## Open Questions

Yok — spine kilidi için blokaj kalmadı.

## Downstream

- ER: [`er-diagram-workforce-execution-platform.md`](../er-diagram-workforce-execution-platform.md)
- OpenAPI: [`openapi/workforce-api.yaml`](../openapi/workforce-api.yaml)
- Veri sözlüğü: [`case-study/veri-modeli/veri-sozlugu.md`](../../../case-study/veri-modeli/veri-sozlugu.md)

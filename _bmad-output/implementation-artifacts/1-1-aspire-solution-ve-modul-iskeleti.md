---
baseline_commit: b4429cbb35a9642874d9958031043ad0bc373e3d
---

# Story 1.1: Aspire Solution ve Modül İskeleti

Status: done

## Story

As a geliştirici,
I want Aspire AppHost ile Workforce solution iskeletini kurmak,
so that modüler monolit (AD-1, AD-2) üzerinde tutarlı geliştirme yapılabilir.

## Acceptance Criteria

1. **Given** planlama tamamlanmış bir repo  
   **When** solution oluşturulur  
   **Then** `src/Workforce.sln` altında şu host projeleri vardır: `Workforce.AppHost`, `Workforce.ServiceDefaults`, `Workforce.Composition`, `Workforce.Api`, `Workforce.Worker`, `Workforce.Web`  
   **And** `src/Workforce.Mobile/` Android Gradle kökü vardır (solution dışı; Compose Story 1.7)

2. **Given** modüler monolit yapısı (AD-2, AD-3)  
   **When** modül iskeletleri oluşturulur  
   **Then** Identity, MasterData, Planning, Field, Fact, Overtime, Approval, Reporting, Notification için Domain / Application / Infrastructure class library'leri vardır (9 × 3 = 27 proje)  
   **And** bağımlılık yönü Infrastructure → Application → Domain'dir; modüller arası doğrudan Infrastructure referansı yoktur

3. **Given** Aspire local orchestration (Karar 28)  
   **When** `Workforce.AppHost/Program.cs` incelenir  
   **Then** PostgreSQL (`postgres` / `workforce`), Redis (`redis`), RabbitMQ (`rabbitmq`) kaynakları tanımlıdır  
   **And** `workforce-api` ve `workforce-worker` bu kaynaklara `WithReference` + `WaitFor` ile bağlıdır  
   **And** `workforce-web` `workforce-api`'ye referanslıdır

4. **Given** ServiceDefaults şablonu  
   **When** Api ve Worker başlatılır  
   **Then** her ikisi `AddServiceDefaults()` çağırır  
   **And** Api `MapDefaultEndpoints()` ile Development ortamında `/health` ve `/alive` sunar

5. **Given** kompozisyon kökü (`docs/project-context.md`)  
   **When** Api veya Worker DI kaydı yapılır  
   **Then** `Workforce.Composition.AddWorkforceModules()` tüm modül `ModuleRegistration` / `InfrastructureModuleRegistration` çağrılarını toplar; host Program.cs'de iş kuralı yazılmaz

6. **Given** iskelet tamamlanmış  
   **When** `dotnet build src/Workforce.sln` çalıştırılır  
   **Then** exit code 0 ve 33 .NET projesi derlenir

7. **Given** Docker Desktop açık ve AppHost `http` profiliyle çalışıyor  
   **When** Aspire Dashboard açılır  
   **Then** postgres, redis, rabbitmq, workforce-api, workforce-worker, workforce-web kaynakları listede görünür (iş mantığı gerekmez)

## Tasks / Subtasks

- [x] Solution ve host projeleri (AC: #1, #5)
  - [x] `src/Workforce.sln` — 33 .NET projesi
  - [x] `Workforce.AppHost`, `Workforce.ServiceDefaults`, `Workforce.Composition`
  - [x] `Workforce.Api`, `Workforce.Worker`, `Workforce.Web` — ince kabuk; `AddWorkforceModules()`
- [x] Aspire altyapı wiring (AC: #3)
  - [x] Aspire 9.0 + `Aspire.AppHost.Sdk` 9.0.0 (`net9.0` — spine .NET 10 hedefi, ortam SDK 9.0)
  - [x] Postgres/workforce, Redis, RabbitMQ + Api/Worker/Web `WaitFor`
- [x] Modül katman iskeletleri (AC: #2)
  - [x] 9 modül × 3 katman; `AssemblyMarker` + `ModuleRegistration` placeholder
  - [x] `Workforce.Composition` modül DI toplayıcısı (Api/Worker doğrudan Infrastructure referansı taşımaz)
- [x] ServiceDefaults entegrasyonu (AC: #4)
  - [x] Api: `AddServiceDefaults` + `MapDefaultEndpoints` + minimal `GET /`
  - [x] Worker: `Host` + `WorkerStub` BackgroundService
  - [x] Web: Razor Pages + HttpClient `https+http://workforce-api`
- [x] Android mobil kök (AC: #1)
  - [x] `src/Workforce.Mobile/` Gradle + boş MainActivity; README Story 1.7 notu
- [x] Doğrulama — build ve Api health (AC: #6)
  - [x] `dotnet build src/Workforce.sln` — exit 0
  - [x] Api standalone `http` profil: `GET /health` ve `GET /alive` → 200 (port 5115)
- [x] Doğrulama — AppHost dashboard (AC: #7)
  - [x] Docker açık, AppHost `http` profil; dashboard kaynakları healthy; yapılandırılmış günlüklerde api/worker/web

## Dev Notes

### Kapsam sınırı

| Bu story'de YAP | Bu story'de YAPMA |
|-----------------|-------------------|
| Solution, AppHost, ServiceDefaults, Composition | EF entity, migration, DbContext |
| Modül class library iskeletleri | MediatR handler, domain aggregate |
| Aspire PG/Redis/RabbitMQ wiring | JWT, login (Story 1.2–1.4) |
| Minimal Api/Worker/Web Program.cs | OpenAPI endpoint implementasyonu |
| Android boş proje kökü | Compose ekranları (Story 1.7) |
| `dotnet build` + health smoke | Demo seed (Story 1.8) |

**Otorite:** `case-study/senaryo.md` > mail > veri sözlüğü > PRD. Bu story yalnızca teknik iskelet.

### Dizin yapısı (hedef)

```
src/
  Workforce.sln
  Workforce.AppHost/Program.cs
  Workforce.ServiceDefaults/Extensions.cs
  Workforce.Composition/DependencyInjection.cs   # AddWorkforceModules()
  Workforce.Api/Program.cs
  Workforce.Worker/Program.cs
  Workforce.Web/
  Modules/{Identity,MasterData,Planning,Field,Fact,Overtime,Approval,Reporting,Notification}/
    Workforce.Modules.{Name}.Domain/
    Workforce.Modules.{Name}.Application/
    Workforce.Modules.{Name}.Infrastructure/
  Workforce.Mobile/          # .sln dışı
```

**Namespace:** `Workforce.Modules.{ModuleName}.{Layer}`

### Mimari kararlar (Story 1.1 uygulaması)

| Karar | Uygulama |
|-------|----------|
| AD-1 Modüler monolit | Tek solution; Api + Worker aynı modül DLL'lerini Composition üzerinden paylaşır |
| AD-2 Modül sınırları | Her modül ayrı üç katman; çapraz Infrastructure referansı yasak |
| AD-3 Clean Architecture | Domain sıfır dış bağımlılık; Infrastructure yalnızca Application + adapter'lar (Story 1.2+) |
| AD-4 İki runtime | Api ve Worker ayrı executable; AppHost'ta ayrı proje kaynakları |
| Karar 28 Aspire | AppHost local orchestration; connection string'ler `WithReference` ile enjekte — manuel `appsettings` yazma |
| Spine Seed | .NET 10 hedef; **bu ortamda `net9.0` + Aspire 9.0.0** |

### AppHost kaynak adları (sonraki story'ler için sabit)

| Kaynak | Connection / discovery adı |
|--------|---------------------------|
| PostgreSQL sunucu | `postgres` |
| Uygulama veritabanı | `workforce` → `ConnectionStrings__workforce` |
| Redis | `redis` |
| RabbitMQ | `rabbitmq` |
| API proje | `workforce-api` |
| Worker proje | `workforce-worker` |
| Web proje | `workforce-web` |

### Cross-story bağımlılıklar

| Story | Bu story'den ne alır |
|-------|---------------------|
| 1.2 Kimlik varlıkları | Identity Infrastructure + Aspire `workforce` connection |
| 1.3 Login API | Api pipeline, modül DI |
| 1.6 Web giriş | Workforce.Web host |
| 1.7 Mobil giriş | Workforce.Mobile Gradle kökü |
| 1.8 Demo seed | Aspire ortamı + modül iskeletleri |

### Open questions

- **.NET sürümü:** Spine .NET 10; makinede SDK 9.0.203 → tüm projeler `net9.0`. .NET 10 SDK gelince toplu TFM yükseltmesi ayrı story veya Epic 1 retrospective maddesi olabilir.
- **AppHost AC #7:** Container'lar Docker kapalı veya unhealthy ortamda başlamaz; build + Api standalone health yine de geçerli iskelet kanıtıdır.
- **Dashboard `workforce` console:** `workforce` = Postgres veritabanı kaynağı; console log beklenmez. İzleme sekmesi DB için boş olabilir; ölçümler ve api/worker/web günlükleri yeterli smoke kanıtıdır.

## Local dev önkoşulları

- Docker Desktop çalışır durumda (AC #7 için zorunlu)
- Launch profile: **`http`** (`ASPIRE_ALLOW_UNSECURED_TRANSPORT=true`)
- Container: `workforce-postgres` / `workforce-redis` / `workforce-rabbitmq`; dev şifre `workforce.1234`; postgres port **5433** — `src/scripts/aspire-dev.ps1 -Action Status`
- AppHost: `dotnet run --project src/Workforce.AppHost --launch-profile http`
- Dashboard: terminaldeki `Login to the dashboard at http://localhost:.../login?t=...` URL'sini aç (çıplak kök yetmez)
- Dashboard kaynakları (AC #7): postgres, redis, rabbitmq, workforce-api, workforce-worker, workforce-web — **Healthy** veya çalışır durumda
- `workforce` console logs boş olabilir — bu PostgreSQL **veritabanı** kaynağıdır, process değil; api/worker/web logları Yapılandırılmış/Günlükler'de
- Api standalone (`http` profil): **port 5115** — `GET /health` ve `GET /alive` → 200 (yalnız Development)

## Verification

**Test politikası:** yok

| Komut | Beklenen |
|-------|----------|
| `dotnet build src/Workforce.sln` | exit 0 |
| `dotnet run --project src/Workforce.AppHost --launch-profile http` | manual: dashboard'da postgres, redis, rabbitmq, workforce-api, workforce-worker, workforce-web görünür; login URL Smoke Evidence'da |

Api standalone health doğrulaması Verification tablosunda değil — Api'yi ayrı çalıştırıp Smoke Evidence'da kanıtlanır (`http` profil, port 5115).

## Dev Agent Record

### Agent Model Used

Composer

### Debug Log References

- TFM: spine .NET 10; ortam SDK 9.0.203 → `net9.0`, Aspire 9.0.0
- `Workforce.Composition` eklendi — Api/Worker modül referansları burada toplanır (`project-context.md`)
- Eski Debug Log port 5188 hatalıydı; doğru Api `http` portu **5115** (`launchSettings.json`)

### Smoke Evidence

```
# 2026-07-06 — dotnet build
> dotnet build src/Workforce.sln
Oluşturma başarılı oldu.
    0 Uyarı
    0 Hata
exit code: 0

# 2026-07-06 — Api standalone health (http profil, port 5115)
> Invoke-WebRequest http://localhost:5115/health
StatusCode=200
> Invoke-WebRequest http://localhost:5115/alive
StatusCode=200

# 2026-07-06 — AppHost dashboard (AC #7, kullanici)
> dotnet run --project src/Workforce.AppHost --launch-profile http
Dashboard: http://localhost:15043/... (login URL terminalden)
Kaynaklar: postgres (postgres_check Healthy), redis, rabbitmq, workforce-api, workforce-worker, workforce-web — sorun yok
Yapilandirilmis gunlukler: workforce-api, workforce-worker, workforce-web loglari listede
Olculer: veri gorunuyor
Not: /consolelogs/resource/workforce bos — normal (workforce = Postgres DB, process degil)

# 2026-07-06 — AppHost yerel dev ergonomisi (persistent + sabit ad/sifre)
> docker ps --format "{{.Names}}" | findstr workforce
workforce-postgres
workforce-redis
workforce-rabbitmq
> docker inspect workforce-postgres --format "..." | findstr POSTGRES_PASSWORD
POSTGRES_PASSWORD=workforce.1234
> netstat | findstr ":5433 :6379 :5672"
Aspire proxy portlari dinliyor (5433/6379/5672)
```

### Completion Notes List

- 33 .NET projesi: 6 host (AppHost, ServiceDefaults, Composition, Api, Worker, Web) + 27 modül katmanı
- `Workforce.Composition.AddWorkforceModules()` — modüler monolit DI kökü
- Aspire AppHost: PostgreSQL/workforce, Redis, RabbitMQ + WaitFor wiring
- AppHost yerel dev: `WithContainerName`, `ContainerLifetime.Persistent`, `WithDataVolume`, sabit dev şifre `workforce.1234`, proxy port 5433/6379/5672
- Android Gradle kökü `src/Workforce.Mobile/` (solution dışı)
- Otomatik test yok (Karar 30); build + Api health + AppHost dashboard smoke (kullanici 2026-07-06) tamam

### File List

- `src/Directory.Build.props`
- `src/Workforce.sln`
- `src/Workforce.AppHost/` (Program.cs, csproj, launchSettings.json, appsettings.Development.json)
- `src/Workforce.ServiceDefaults/` (Extensions.cs, csproj)
- `src/Workforce.Composition/` (DependencyInjection.cs, csproj)
- `src/Workforce.Api/` (Program.cs, csproj, launchSettings.json)
- `src/Workforce.Worker/` (Program.cs, WorkerStub.cs, csproj)
- `src/Workforce.Web/` (Program.cs, Pages/, csproj)
- `src/Modules/{Identity,MasterData,Planning,Field,Fact,Overtime,Approval,Reporting,Notification}/` — Domain, Application, Infrastructure
- `src/Workforce.Mobile/` — Gradle iskelet, README.md, MainActivity.kt

## Change Log

- 2026-07-05: Story 1.1 — Aspire solution iskeleti, modül katmanları, Android kök, build doğrulandı
- 2026-07-06: AppHost dashboard kullanici smoke; workforce console bos notu; task AC #7 tamam
- 2026-07-06: AppHost persistent container, sabit ad/sifre/port; story done (1.2 ile birlikte dogrulandi)
